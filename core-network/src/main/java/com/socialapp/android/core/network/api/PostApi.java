package com.socialapp.android.core.network.api;

import com.socialapp.android.core.network.dto.AdvertisementDto;
import com.socialapp.android.core.network.dto.CategoryDto;
import com.socialapp.android.core.network.dto.CreatePostRequest;
import com.socialapp.android.core.network.dto.DataWrapper;
import com.socialapp.android.core.network.dto.MessageResponseDto;
import com.socialapp.android.core.network.dto.PaginatedResponseDto;
import com.socialapp.android.core.network.dto.PostDto;
import com.socialapp.android.core.network.dto.ReportRequest;
import com.socialapp.android.core.network.dto.VoteResponseDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface PostApi {

    @GET("api/posts")
    Call<PaginatedResponseDto<PostDto>> getPosts(
            @Query("page") Integer page,
            @Query("limit") Integer limit,
            @Query("sort") String sort,
            @Query("category") Long categoryId,
            @Query("q") String query,
            @Query("user_id") Long userId,
            @Query("feed") String feed
    );

    @GET("api/posts/{post}")
    Call<DataWrapper<PostDto>> getPostDetail(@Path("post") long postId);

    @POST("api/posts")
    Call<DataWrapper<PostDto>> createPost(@Body CreatePostRequest request);

    @PUT("api/posts/{post}")
    Call<DataWrapper<PostDto>> updatePost(
            @Path("post") long postId,
            @Body CreatePostRequest request
    );

    @DELETE("api/posts/{post}")
    Call<MessageResponseDto> deletePost(@Path("post") long postId);

    @POST("api/posts/{post}/upvote")
    Call<VoteResponseDto> upvote(@Path("post") long postId);

    @POST("api/posts/{post}/downvote")
    Call<VoteResponseDto> downvote(@Path("post") long postId);

    @POST("api/posts/{post}/report")
    Call<MessageResponseDto> reportPost(
            @Path("post") long postId,
            @Body ReportRequest request
    );

    @GET("api/categories")
    Call<DataWrapper<List<CategoryDto>>> getCategories();

    @GET("api/advertisements")
    Call<DataWrapper<List<AdvertisementDto>>> getAdvertisements(@Query("position") String position);
}
