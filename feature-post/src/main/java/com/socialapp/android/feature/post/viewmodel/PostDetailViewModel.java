package com.socialapp.android.feature.post.viewmodel;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.CommentRepository;
import com.socialapp.android.core.data.repository.PostRepository;
import com.socialapp.android.core.data.repository.ProfileRepository;
import com.socialapp.android.core.model.Comment;
import com.socialapp.android.core.model.FollowResult;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.model.VoteResult;
import com.socialapp.android.core.realtime.PusherManager;
import com.socialapp.android.core.realtime.RealtimeEventListener;
import com.socialapp.android.feature.post.adapter.CommentAdapter.CommentDisplayItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class PostDetailViewModel extends ViewModel implements RealtimeEventListener {

    private static final int COMMENTS_PAGE_SIZE = 10;

    private final long postId;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final ProfileRepository profileRepository;
    private final AuthRepository authRepository;
    private final PusherManager pusherManager;

    private final MutableLiveData<Result<Post>> postLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<CommentDisplayItem>> commentsLiveData = new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<Boolean> hasMoreCommentsLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> postDeletedLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> feedbackLiveData = new MutableLiveData<>();

    private final List<CommentDisplayItem> flatComments = new ArrayList<>();
    private final Set<Long> seenCommentIds = new HashSet<>();
    private int currentCommentPage = 1;

    public PostDetailViewModel(
            long postId,
            @NonNull PostRepository postRepository,
            @NonNull CommentRepository commentRepository,
            @NonNull ProfileRepository profileRepository,
            @NonNull AuthRepository authRepository,
            @NonNull PusherManager pusherManager
    ) {
        this.postId = postId;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.profileRepository = profileRepository;
        this.authRepository = authRepository;
        this.pusherManager = pusherManager;

        pusherManager.addListener(this);
        pusherManager.subscribePostComments(postId);

        loadPost();
        loadComments(1);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        pusherManager.unsubscribePostComments(postId);
        pusherManager.removeListener(this);
    }

    @NonNull
    public LiveData<Result<Post>> getPost() {
        return postLiveData;
    }

    @NonNull
    public LiveData<List<CommentDisplayItem>> getComments() {
        return commentsLiveData;
    }

    @NonNull
    public LiveData<Boolean> getHasMoreComments() {
        return hasMoreCommentsLiveData;
    }

    @NonNull
    public LiveData<Boolean> getPostDeleted() {
        return postDeletedLiveData;
    }

    @NonNull
    public LiveData<String> getFeedback() {
        return feedbackLiveData;
    }

    public boolean isLoggedIn() {
        return authRepository.isLoggedIn();
    }

    public long getCurrentUserId() {
        return authRepository.getCachedUserId();
    }

    public void loadPost() {
        postLiveData.setValue(Result.loading(getCurrentPostOrNull()));
        observeOnce(postRepository.fetchPostDetail(postId), postLiveData::setValue);
    }

    public void loadComments(int page) {
        observeOnce(commentRepository.fetchComments(postId, page, COMMENTS_PAGE_SIZE), result -> {
            if (result.isSuccess() && result.getData() != null) {
                PaginatedResult<Comment> pageData = result.getData();
                currentCommentPage = pageData.getMeta().getCurrentPage();
                hasMoreCommentsLiveData.setValue(pageData.getMeta().hasMore());

                if (page == 1) {
                    flatComments.clear();
                    seenCommentIds.clear();
                }
                for (Comment c : pageData.getItems()) {
                    if (seenCommentIds.add(c.getId())) {
                        flatComments.add(new CommentDisplayItem(c, false, false, false));
                    }
                }
                commentsLiveData.setValue(new ArrayList<>(flatComments));
            } else if (result.isError() && result.getMessage() != null) {
                feedbackLiveData.setValue(result.getMessage());
            }
        });
    }

    public void loadMoreComments() {
        loadComments(currentCommentPage + 1);
    }

    public void loadReplies(long parentCommentId) {
        setParentRepliesState(parentCommentId, false, true);
        observeOnce(commentRepository.fetchReplies(postId, parentCommentId, 1), result -> {
            if (result.isSuccess() && result.getData() != null) {
                setParentRepliesState(parentCommentId, true, false);
                insertRepliesAfterParent(parentCommentId, result.getData().getItems());
            } else {
                setParentRepliesState(parentCommentId, false, false);
                if (result.isError() && result.getMessage() != null) {
                    feedbackLiveData.setValue(result.getMessage());
                }
            }
        });
    }

    public void vote(boolean isUpvote) {
        Post current = getCurrentPostOrNull();
        if (current == null) {
            return;
        }
        if (!authRepository.isLoggedIn()) {
            feedbackLiveData.setValue("Vui lòng đăng nhập để bình chọn.");
            return;
        }

        int oldVote = current.getUserVote();
        int desired = isUpvote ? 1 : -1;
        int newVote = (oldVote == desired) ? 0 : desired;
        int newScore = current.getVoteScore() + (newVote - oldVote);

        postLiveData.setValue(Result.success(copyWithVote(current, newScore, newVote)));

        LiveData<Result<VoteResult>> call = isUpvote
                ? postRepository.upvote(postId)
                : postRepository.downvote(postId);

        observeOnce(call, result -> {
            if (result.isSuccess() && result.getData() != null) {
                VoteResult server = result.getData();
                Post latest = getCurrentPostOrNull();
                if (latest != null) {
                    postLiveData.setValue(Result.success(copyWithVote(latest, server.getVoteScore(), server.getUserVote())));
                }
            } else if (result.isError()) {
                postLiveData.setValue(Result.success(current));
                if (result.getMessage() != null) {
                    feedbackLiveData.setValue(result.getMessage());
                }
            }
        });
    }

    public void toggleFollowAuthor() {
        Post current = getCurrentPostOrNull();
        if (current == null || current.getAuthor() == null) {
            return;
        }
        if (!authRepository.isLoggedIn()) {
            feedbackLiveData.setValue("Vui lòng đăng nhập để theo dõi tác giả.");
            return;
        }

        boolean newFollowing = !current.isFollowingAuthor();
        postLiveData.setValue(Result.success(copyWithFollowing(current, newFollowing)));

        observeOnce(profileRepository.toggleFollow(current.getAuthor().getId()), result -> {
            if (result.isSuccess() && result.getData() != null) {
                FollowResult fr = result.getData();
                Post latest = getCurrentPostOrNull();
                if (latest != null) {
                    postLiveData.setValue(Result.success(copyWithFollowing(latest, fr.isFollowing())));
                }
            } else if (result.isError()) {
                postLiveData.setValue(Result.success(current));
                if (result.getMessage() != null) {
                    feedbackLiveData.setValue(result.getMessage());
                }
            }
        });
    }

    @NonNull
    public LiveData<Result<Comment>> createComment(@Nullable Long parentId, @NonNull String content) {
        MutableLiveData<Result<Comment>> opResult = new MutableLiveData<>(Result.loading(null));
        observeOnce(commentRepository.createComment(postId, parentId, content), result -> {
            if (result.isSuccess() && result.getData() != null) {
                addCommentToList(result.getData());
            }
            opResult.setValue(result);
        });
        return opResult;
    }

    public void updateComment(long commentId, @NonNull String content) {
        observeOnce(commentRepository.updateComment(postId, commentId, content), result -> {
            if (result.isSuccess() && result.getData() != null) {
                Comment updated = result.getData();
                for (int i = 0; i < flatComments.size(); i++) {
                    CommentDisplayItem item = flatComments.get(i);
                    if (item.comment.getId() == updated.getId()) {
                        flatComments.set(i, new CommentDisplayItem(
                                updated, item.isReply, item.repliesLoaded, item.loadingReplies));
                        commentsLiveData.setValue(new ArrayList<>(flatComments));
                        break;
                    }
                }
                feedbackLiveData.setValue("Đã cập nhật bình luận.");
            } else if (result.isError() && result.getMessage() != null) {
                feedbackLiveData.setValue(result.getMessage());
            }
        });
    }

    public void deleteComment(long commentId) {
        observeOnce(commentRepository.deleteComment(commentId), result -> {
            if (result.isSuccess()) {
                for (int i = flatComments.size() - 1; i >= 0; i--) {
                    Comment c = flatComments.get(i).comment;
                    if (c.getId() == commentId || Long.valueOf(commentId).equals(c.getParentId())) {
                        seenCommentIds.remove(c.getId());
                        flatComments.remove(i);
                    }
                }
                commentsLiveData.setValue(new ArrayList<>(flatComments));
                feedbackLiveData.setValue(result.getData() != null ? result.getData() : "Đã xóa bình luận.");
            } else if (result.isError() && result.getMessage() != null) {
                feedbackLiveData.setValue(result.getMessage());
            }
        });
    }

    public void deletePost() {
        observeOnce(postRepository.deletePost(postId), result -> {
            if (result.isSuccess()) {
                feedbackLiveData.setValue(result.getData() != null ? result.getData() : "Đã xóa bài viết.");
                postDeletedLiveData.setValue(true);
            } else if (result.isError() && result.getMessage() != null) {
                feedbackLiveData.setValue(result.getMessage());
            }
        });
    }

    public void reportPost(@NonNull String reason) {
        observeOnce(postRepository.reportPost(postId, reason), result -> {
            if (result.isSuccess()) {
                feedbackLiveData.setValue(result.getData() != null ? result.getData() : "Đã gửi báo cáo.");
            } else if (result.isError() && result.getMessage() != null) {
                feedbackLiveData.setValue(result.getMessage());
            }
        });
    }

    public void reportComment(long commentId, @NonNull String reason) {
        observeOnce(commentRepository.reportComment(commentId, reason), result -> {
            if (result.isSuccess()) {
                feedbackLiveData.setValue(result.getData() != null ? result.getData() : "Đã gửi báo cáo.");
            } else if (result.isError() && result.getMessage() != null) {
                feedbackLiveData.setValue(result.getMessage());
            }
        });
    }

    @Override
    public void onCommentSent(@NonNull Comment comment) {
        if (comment.getPostId() != postId) {
            return;
        }
        synchronized (this) {
            addCommentToList(comment);
        }
    }

    private synchronized void addCommentToList(@NonNull Comment comment) {
        if (!seenCommentIds.add(comment.getId())) {
            return;
        }
        Long parentId = comment.getParentId();
        if (parentId == null) {
            flatComments.add(0, new CommentDisplayItem(comment, false, false, false));
        } else {
            insertRepliesAfterParent(parentId, Collections.singletonList(comment));
            return;
        }
        commentsLiveData.postValue(new ArrayList<>(flatComments));
    }

    private void insertRepliesAfterParent(long parentId, @NonNull List<Comment> replies) {
        int parentIdx = -1;
        for (int i = 0; i < flatComments.size(); i++) {
            if (flatComments.get(i).comment.getId() == parentId) {
                parentIdx = i;
                break;
            }
        }
        if (parentIdx < 0) {
            for (Comment reply : replies) {
                if (seenCommentIds.add(reply.getId())) {
                    flatComments.add(new CommentDisplayItem(reply, true, true, false));
                }
            }
            commentsLiveData.postValue(new ArrayList<>(flatComments));
            return;
        }

        int insertAt = parentIdx + 1;
        while (insertAt < flatComments.size()
                && flatComments.get(insertAt).isReply
                && Long.valueOf(parentId).equals(flatComments.get(insertAt).comment.getParentId())) {
            insertAt++;
        }

        for (Comment reply : replies) {
            if (seenCommentIds.add(reply.getId())) {
                flatComments.add(insertAt++, new CommentDisplayItem(reply, true, true, false));
            }
        }
        commentsLiveData.postValue(new ArrayList<>(flatComments));
    }

    private void setParentRepliesState(long parentId, boolean loaded, boolean loading) {
        for (int i = 0; i < flatComments.size(); i++) {
            CommentDisplayItem item = flatComments.get(i);
            if (item.comment.getId() == parentId) {
                flatComments.set(i, new CommentDisplayItem(item.comment, item.isReply, loaded, loading));
                commentsLiveData.setValue(new ArrayList<>(flatComments));
                return;
            }
        }
    }

    @Nullable
    private Post getCurrentPostOrNull() {
        Result<Post> current = postLiveData.getValue();
        return current != null ? current.getData() : null;
    }

    @NonNull
    private static Post copyWithVote(@NonNull Post p, int voteScore, int userVote) {
        return new Post(
                p.getId(), p.getTitle(), p.getThumbnailUrl(), p.getContentHtml(),
                p.getCategory(), p.getSourceUrl(), p.getSourceName(),
                p.getCreatedAt(), p.getUpdatedAt(), p.getAuthor(),
                p.getCommentsCount(), voteScore, userVote, p.isFollowingAuthor()
        );
    }

    @NonNull
    private static Post copyWithFollowing(@NonNull Post p, boolean following) {
        return new Post(
                p.getId(), p.getTitle(), p.getThumbnailUrl(), p.getContentHtml(),
                p.getCategory(), p.getSourceUrl(), p.getSourceName(),
                p.getCreatedAt(), p.getUpdatedAt(), p.getAuthor(),
                p.getCommentsCount(), p.getVoteScore(), p.getUserVote(), following
        );
    }

    private <T> void observeOnce(
            @NonNull LiveData<Result<T>> source,
            @NonNull ResultCallback<T> callback
    ) {
        source.observeForever(new Observer<Result<T>>() {
            @Override
            public void onChanged(Result<T> result) {
                if (result == null || result.isLoading()) {
                    return;
                }
                source.removeObserver(this);
                callback.onComplete(result);
            }
        });
    }

    private interface ResultCallback<T> {
        void onComplete(@NonNull Result<T> result);
    }
}
