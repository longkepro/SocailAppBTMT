package com.socialapp.android.feature.feed.viewmodel;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.PostRepository;
import com.socialapp.android.core.model.Advertisement;
import com.socialapp.android.core.model.Category;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.model.VoteResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FeedViewModel extends ViewModel {

    private static final int PAGE_SIZE = 10;

    private final PostRepository postRepository;
    private final AuthRepository authRepository;

    private final MediatorLiveData<List<Post>> postsLiveData = new MediatorLiveData<>();
    private final MutableLiveData<Boolean> refreshingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> loadingMoreLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> categoriesLiveData = new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<Advertisement> featuredAdLiveData = new MutableLiveData<>();

    private final List<Post> currentItems = new ArrayList<>();
    @Nullable
    private LiveData<List<Post>> activeCacheSource;
    private boolean hasNetworkDataForCurrentFilter = false;

    private String feedType = "all";
    private String sort = "newest";
    @Nullable
    private Long selectedCategoryId = null;
    private int currentPage = 1;
    private boolean hasMore = true;
    private boolean isFetching = false;

    public FeedViewModel(
            @NonNull PostRepository postRepository,
            @NonNull AuthRepository authRepository
    ) {
        this.postRepository = postRepository;
        this.authRepository = authRepository;
        postsLiveData.setValue(Collections.emptyList());
        loadCategoriesAndAds();
        attachCacheForCurrentFilter();
        refresh();
    }

    @NonNull
    public LiveData<List<Post>> getPosts() {
        return postsLiveData;
    }

    @NonNull
    public LiveData<Boolean> getRefreshing() {
        return refreshingLiveData;
    }

    @NonNull
    public LiveData<Boolean> getLoadingMore() {
        return loadingMoreLiveData;
    }

    @NonNull
    public LiveData<String> getError() {
        return errorLiveData;
    }

    @NonNull
    public LiveData<List<Category>> getCategories() {
        return categoriesLiveData;
    }

    @NonNull
    public LiveData<Advertisement> getFeaturedAd() {
        return featuredAdLiveData;
    }

    @NonNull
    public String getFeedType() {
        return feedType;
    }

    @NonNull
    public String getSort() {
        return sort;
    }

    @Nullable
    public Long getSelectedCategoryId() {
        return selectedCategoryId;
    }

    public boolean isLoggedIn() {
        return authRepository.isLoggedIn();
    }

    public void setFeedType(@NonNull String newFeedType) {
        if (feedType.equals(newFeedType)) {
            return;
        }
        feedType = newFeedType;
        reloadFromStart();
    }

    public void setSort(@NonNull String newSort) {
        if (sort.equals(newSort)) {
            return;
        }
        sort = newSort;
        reloadFromStart();
    }

    public void setSelectedCategoryId(@Nullable Long categoryId) {
        if ((selectedCategoryId == null && categoryId == null)
                || (selectedCategoryId != null && selectedCategoryId.equals(categoryId))) {
            return;
        }
        selectedCategoryId = categoryId;
        reloadFromStart();
    }

    public void refresh() {
        currentPage = 1;
        hasMore = true;
        errorLiveData.setValue(null);
        refreshingLiveData.setValue(true);
        fetchPage(1);
    }

    public void loadNextPage() {
        if (isFetching || !hasMore) {
            return;
        }
        loadingMoreLiveData.setValue(true);
        fetchPage(currentPage + 1);
    }

    public void votePost(@NonNull Post target, boolean isUpvote) {
        if (!authRepository.isLoggedIn()) {
            errorLiveData.setValue("Vui lòng đăng nhập để bình chọn bài viết.");
            return;
        }

        int oldVote = target.getUserVote();
        int desiredVote = isUpvote ? 1 : -1;
        int newVote = (oldVote == desiredVote) ? 0 : desiredVote;
        int newScore = target.getVoteScore() + (newVote - oldVote);

        Post optimistic = copyPostWithVote(target, newScore, newVote);
        replacePostInList(optimistic);

        LiveData<Result<VoteResult>> call = isUpvote
                ? postRepository.upvote(target.getId())
                : postRepository.downvote(target.getId());

        observeOnce(call, result -> {
            if (result.isSuccess() && result.getData() != null) {
                VoteResult server = result.getData();
                replacePostInList(copyPostWithVote(target, server.getVoteScore(), server.getUserVote()));
            } else if (result.isError()) {
                // Rollback optimistic update on failure
                replacePostInList(target);
                if (result.getMessage() != null) {
                    errorLiveData.setValue(result.getMessage());
                }
            }
        });
    }

    private void reloadFromStart() {
        hasNetworkDataForCurrentFilter = false;
        currentItems.clear();
        postsLiveData.setValue(Collections.emptyList());
        attachCacheForCurrentFilter();
        refresh();
    }

    private void attachCacheForCurrentFilter() {
        if (activeCacheSource != null) {
            postsLiveData.removeSource(activeCacheSource);
            activeCacheSource = null;
        }
        String key = buildFeedKey();
        activeCacheSource = postRepository.observeCachedFeed(key);
        postsLiveData.addSource(activeCacheSource, cached -> {
            if (!hasNetworkDataForCurrentFilter && cached != null && !cached.isEmpty()) {
                currentItems.clear();
                currentItems.addAll(cached);
                postsLiveData.setValue(new ArrayList<>(currentItems));
            }
        });
    }

    private void fetchPage(int page) {
        isFetching = true;
        String key = buildFeedKey();
        observeOnce(
                postRepository.fetchFeed(key, page, PAGE_SIZE, sort, selectedCategoryId, null, null, feedType),
                result -> {
                    isFetching = false;
                    refreshingLiveData.setValue(false);
                    loadingMoreLiveData.setValue(false);

                    if (result.isSuccess() && result.getData() != null) {
                        hasNetworkDataForCurrentFilter = true;
                        PaginatedResult<Post> pageData = result.getData();
                        currentPage = pageData.getMeta().getCurrentPage();
                        hasMore = pageData.getMeta().hasMore();

                        if (page == 1) {
                            currentItems.clear();
                            currentItems.addAll(pageData.getItems());
                        } else {
                            appendUnique(pageData.getItems());
                        }
                        postsLiveData.setValue(new ArrayList<>(currentItems));
                    } else if (result.isError()) {
                        errorLiveData.setValue(result.getMessage());
                    }
                }
        );
    }

    private void loadCategoriesAndAds() {
        observeOnce(postRepository.fetchCategories(), result -> {
            if (result.isSuccess() && result.getData() != null) {
                categoriesLiveData.setValue(result.getData());
            }
        });

        observeOnce(postRepository.fetchAdvertisements("feed"), result -> {
            if (result.isSuccess() && result.getData() != null && !result.getData().isEmpty()) {
                featuredAdLiveData.setValue(result.getData().get(0));
            }
        });
    }

    private void appendUnique(@NonNull List<Post> incoming) {
        Set<Long> existingIds = new HashSet<>();
        for (Post p : currentItems) {
            existingIds.add(p.getId());
        }
        for (Post p : incoming) {
            if (!existingIds.contains(p.getId())) {
                currentItems.add(p);
                existingIds.add(p.getId());
            }
        }
    }

    private void replacePostInList(@NonNull Post updated) {
        for (int i = 0; i < currentItems.size(); i++) {
            if (currentItems.get(i).getId() == updated.getId()) {
                currentItems.set(i, updated);
                postsLiveData.setValue(new ArrayList<>(currentItems));
                return;
            }
        }
    }

    @NonNull
    private static Post copyPostWithVote(@NonNull Post p, int voteScore, int userVote) {
        return new Post(
                p.getId(),
                p.getTitle(),
                p.getThumbnailUrl(),
                p.getContentHtml(),
                p.getCategory(),
                p.getSourceUrl(),
                p.getSourceName(),
                p.getCreatedAt(),
                p.getUpdatedAt(),
                p.getAuthor(),
                p.getCommentsCount(),
                voteScore,
                userVote,
                p.isFollowingAuthor()
        );
    }

    @NonNull
    private String buildFeedKey() {
        return feedType + "_" + sort + "_" + (selectedCategoryId != null ? selectedCategoryId : "all");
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
