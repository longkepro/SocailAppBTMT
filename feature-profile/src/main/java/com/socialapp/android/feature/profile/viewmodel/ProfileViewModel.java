package com.socialapp.android.feature.profile.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.PostRepository;
import com.socialapp.android.core.data.repository.ProfileRepository;
import com.socialapp.android.core.model.FollowResult;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.model.UserProfile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ProfileViewModel extends ViewModel {

    private static final int PAGE_SIZE = 10;

    private final ProfileRepository profileRepository;
    private final PostRepository postRepository;
    private final AuthRepository authRepository;

    private final MutableLiveData<Result<UserProfile>> profileLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Post>> postsLiveData = new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<Boolean> hasMorePostsLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> refreshingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> feedbackLiveData = new MutableLiveData<>();

    private final List<Post> currentPosts = new ArrayList<>();
    private final Set<Long> seenPostIds = new HashSet<>();
    private long targetUserId;
    private int currentPage = 1;

    public ProfileViewModel(
            long targetUserId,
            @NonNull ProfileRepository profileRepository,
            @NonNull PostRepository postRepository,
            @NonNull AuthRepository authRepository
    ) {
        this.targetUserId = targetUserId;
        this.profileRepository = profileRepository;
        this.postRepository = postRepository;
        this.authRepository = authRepository;

        if (targetUserId > 0L) {
            refresh();
        }
    }

    @NonNull
    public LiveData<Result<UserProfile>> getProfile() {
        return profileLiveData;
    }

    @NonNull
    public LiveData<List<Post>> getPosts() {
        return postsLiveData;
    }

    @NonNull
    public LiveData<Boolean> getHasMorePosts() {
        return hasMorePostsLiveData;
    }

    @NonNull
    public LiveData<Boolean> getRefreshing() {
        return refreshingLiveData;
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

    public long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(long userId) {
        if (userId > 0L && this.targetUserId != userId) {
            this.targetUserId = userId;
            refresh();
        }
    }

    public void refresh() {
        if (targetUserId <= 0L) {
            refreshingLiveData.setValue(false);
            return;
        }
        refreshingLiveData.setValue(true);
        currentPage = 1;

        observeOnce(profileRepository.fetchProfile(targetUserId), result -> {
            refreshingLiveData.setValue(false);
            profileLiveData.setValue(result);
        });
        loadPostsPage(1);
    }

    public void loadMorePosts() {
        loadPostsPage(currentPage + 1);
    }

    private void loadPostsPage(int page) {
        String key = "profile_" + targetUserId;
        observeOnce(
                postRepository.fetchFeed(key, page, PAGE_SIZE, "newest", null, null, targetUserId, "all"),
                result -> {
                    if (result.isSuccess() && result.getData() != null) {
                        PaginatedResult<Post> pageData = result.getData();
                        currentPage = pageData.getMeta().getCurrentPage();
                        hasMorePostsLiveData.setValue(pageData.getMeta().hasMore());
                        if (page == 1) {
                            currentPosts.clear();
                            seenPostIds.clear();
                        }
                        for (Post p : pageData.getItems()) {
                            if (seenPostIds.add(p.getId())) {
                                currentPosts.add(p);
                            }
                        }
                        postsLiveData.setValue(new ArrayList<>(currentPosts));
                    } else if (result.isError() && result.getMessage() != null) {
                        feedbackLiveData.setValue(result.getMessage());
                    }
                }
        );
    }

    public void toggleFollow() {
        if (!authRepository.isLoggedIn()) {
            feedbackLiveData.setValue("Vui lòng đăng nhập để theo dõi.");
            return;
        }
        Result<UserProfile> currRes = profileLiveData.getValue();
        UserProfile current = currRes != null ? currRes.getData() : null;
        if (current == null) {
            return;
        }

        boolean newFollowing = !current.isFollowing();
        int delta = newFollowing ? 1 : -1;
        profileLiveData.setValue(Result.success(copyProfileWithFollow(
                current, newFollowing, Math.max(0, current.getFollowersCount() + delta))));

        observeOnce(profileRepository.toggleFollow(targetUserId), result -> {
            if (result.isSuccess() && result.getData() != null) {
                FollowResult fr = result.getData();
                profileLiveData.setValue(Result.success(copyProfileWithFollow(
                        current, fr.isFollowing(), fr.getFollowersCount())));
            } else if (result.isError()) {
                profileLiveData.setValue(Result.success(current));
                if (result.getMessage() != null) {
                    feedbackLiveData.setValue(result.getMessage());
                }
            }
        });
    }

    public void reportUser(@NonNull String reason) {
        observeOnce(profileRepository.reportUser(targetUserId, reason), result -> {
            if (result.isSuccess()) {
                feedbackLiveData.setValue(result.getData() != null ? result.getData() : "Đã gửi báo cáo.");
            } else if (result.isError() && result.getMessage() != null) {
                feedbackLiveData.setValue(result.getMessage());
            }
        });
    }

    @NonNull
    public LiveData<Result<String>> logout() {
        return authRepository.logout();
    }

    @NonNull
    private static UserProfile copyProfileWithFollow(
            @NonNull UserProfile p,
            boolean following,
            int followersCount
    ) {
        return new UserProfile(
                p.getId(),
                p.getName(),
                p.getAvatarUrl(),
                p.getCoverPhotoUrl(),
                p.getRole(),
                p.getCreatedAt(),
                followersCount,
                p.getFollowingCount(),
                p.getPostsCount(),
                following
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
