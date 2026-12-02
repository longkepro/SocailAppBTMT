package com.socialapp.android.core.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.socialapp.android.core.common.AppExecutors;
import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.database.AppDatabase;
import com.socialapp.android.core.database.entity.PostCacheEntity;
import com.socialapp.android.core.database.mapper.EntityMappers;
import com.socialapp.android.core.model.Advertisement;
import com.socialapp.android.core.model.Category;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.model.VoteResult;
import com.socialapp.android.core.network.api.PostApi;
import com.socialapp.android.core.network.dto.AdvertisementDto;
import com.socialapp.android.core.network.dto.CategoryDto;
import com.socialapp.android.core.network.dto.CreatePostRequest;
import com.socialapp.android.core.network.dto.DataWrapper;
import com.socialapp.android.core.network.dto.PaginatedResponseDto;
import com.socialapp.android.core.network.dto.PostDto;
import com.socialapp.android.core.network.dto.ReportRequest;
import com.socialapp.android.core.network.error.ApiErrorParser;
import com.socialapp.android.core.network.mapper.DomainMappers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class PostRepository {

    private final PostApi postApi;
    private final AppDatabase database;
    private final AppExecutors executors;

    public PostRepository(
            @NonNull PostApi postApi,
            @NonNull AppDatabase database,
            @NonNull AppExecutors executors
    ) {
        this.postApi = postApi;
        this.database = database;
        this.executors = executors;
    }

    @NonNull
    public LiveData<List<Post>> observeCachedFeed(@NonNull String feedKey) {
        MediatorLiveData<List<Post>> result = new MediatorLiveData<>();
        LiveData<List<PostCacheEntity>> source = database.postDao().observeByFeedKey(feedKey);
        result.addSource(source, entities -> {
            if (entities == null) {
                result.setValue(Collections.emptyList());
            } else {
                result.setValue(EntityMappers.toPostList(entities));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Result<PaginatedResult<Post>>> fetchFeed(
            @NonNull String feedKey,
            int page,
            int limit,
            @NonNull String sort,
            @Nullable Long categoryId,
            @Nullable String query,
            @Nullable Long userId,
            @NonNull String feedType
    ) {
        MutableLiveData<Result<PaginatedResult<Post>>> liveData = new MutableLiveData<>(Result.loading(null));
        postApi.getPosts(page, limit, sort, categoryId, query, userId, feedType)
                .enqueue(new Callback<PaginatedResponseDto<PostDto>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<PaginatedResponseDto<PostDto>> call,
                            @NonNull Response<PaginatedResponseDto<PostDto>> response
                    ) {
                        if (response.isSuccessful() && response.body() != null) {
                            PaginatedResult<Post> pageResult = DomainMappers.toPaginatedResult(
                                    response.body(),
                                    DomainMappers::toPost
                            );
                            if (page == 1 && (query == null || query.isEmpty()) && userId == null) {
                                cacheFeedPage(feedKey, pageResult.getItems());
                            }
                            liveData.postValue(Result.success(pageResult));
                        } else {
                            liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parse(response)));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<PaginatedResponseDto<PostDto>> call, @NonNull Throwable t) {
                        liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parseThrowable(t)));
                    }
                });
        return liveData;
    }

    private void cacheFeedPage(@NonNull String feedKey, @NonNull List<Post> posts) {
        executors.diskIO().execute(() -> {
            long now = System.currentTimeMillis();
            List<PostCacheEntity> entities = new ArrayList<>(posts.size());
            for (int i = 0; i < posts.size(); i++) {
                entities.add(EntityMappers.toPostEntity(posts.get(i), feedKey, i, now));
            }
            database.runInTransaction(() -> {
                database.postDao().deleteByFeedKey(feedKey);
                database.postDao().upsertAll(entities);
            });
        });
    }

    @NonNull
    public LiveData<Result<Post>> fetchPostDetail(long postId) {
        return RepositoryHelper.enqueue(
                postApi.getPostDetail(postId),
                wrapper -> wrapper.data != null ? DomainMappers.toPost(wrapper.data) : null
        );
    }

    @NonNull
    public LiveData<Result<Post>> createPost(
            @NonNull String title,
            @NonNull String contentHtml,
            long categoryId,
            @Nullable String thumbnailUrl
    ) {
        MutableLiveData<Result<Post>> liveData = new MutableLiveData<>(Result.loading(null));
        postApi.createPost(new CreatePostRequest(title, contentHtml, categoryId, thumbnailUrl))
                .enqueue(new Callback<DataWrapper<PostDto>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<DataWrapper<PostDto>> call,
                            @NonNull Response<DataWrapper<PostDto>> response
                    ) {
                        if (response.isSuccessful() && response.body() != null) {
                            DataWrapper<PostDto> body = response.body();
                            if (body.data != null) {
                                liveData.postValue(Result.success(DomainMappers.toPost(body.data)));
                            } else {
                                // BE returns HTTP 200 with { "message": "Bạn phải xác thực email..." }
                                String msg = body.message != null
                                        ? body.message
                                        : "Bạn phải xác thực email để đăng bài.";
                                liveData.postValue(Result.error(msg, 403, null));
                            }
                        } else {
                            liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parse(response)));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<DataWrapper<PostDto>> call, @NonNull Throwable t) {
                        liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parseThrowable(t)));
                    }
                });
        return liveData;
    }

    @NonNull
    public LiveData<Result<Post>> updatePost(
            long postId,
            @NonNull String title,
            @NonNull String contentHtml,
            long categoryId,
            @Nullable String thumbnailUrl
    ) {
        return RepositoryHelper.enqueue(
                postApi.updatePost(postId, new CreatePostRequest(title, contentHtml, categoryId, thumbnailUrl)),
                wrapper -> wrapper.data != null ? DomainMappers.toPost(wrapper.data) : null
        );
    }

    @NonNull
    public LiveData<Result<String>> deletePost(long postId) {
        return RepositoryHelper.enqueue(
                postApi.deletePost(postId),
                dto -> dto.message != null ? dto.message : "Đã xóa bài viết."
        );
    }

    @NonNull
    public LiveData<Result<VoteResult>> upvote(long postId) {
        return RepositoryHelper.enqueue(postApi.upvote(postId), DomainMappers::toVoteResult);
    }

    @NonNull
    public LiveData<Result<VoteResult>> downvote(long postId) {
        return RepositoryHelper.enqueue(postApi.downvote(postId), DomainMappers::toVoteResult);
    }

    @NonNull
    public LiveData<Result<List<Category>>> fetchCategories() {
        return RepositoryHelper.enqueue(postApi.getCategories(), wrapper -> {
            List<Category> list = new ArrayList<>();
            if (wrapper.data != null) {
                for (CategoryDto dto : wrapper.data) {
                    Category cat = DomainMappers.toCategory(dto);
                    if (cat != null) {
                        list.add(cat);
                    }
                }
            }
            return list;
        });
    }

    @NonNull
    public LiveData<Result<List<Advertisement>>> fetchAdvertisements(@NonNull String position) {
        return RepositoryHelper.enqueue(postApi.getAdvertisements(position), wrapper -> {
            List<Advertisement> list = new ArrayList<>();
            if (wrapper.data != null) {
                for (AdvertisementDto dto : wrapper.data) {
                    if (dto != null) {
                        list.add(DomainMappers.toAdvertisement(dto));
                    }
                }
            }
            return list;
        });
    }

    @NonNull
    public LiveData<Result<String>> reportPost(long postId, @NonNull String reason) {
        return RepositoryHelper.enqueue(
                postApi.reportPost(postId, new ReportRequest(reason)),
                dto -> dto.message != null ? dto.message : "Đã gửi báo cáo."
        );
    }
}
