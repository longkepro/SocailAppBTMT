package com.socialapp.android.core.network.api;

import com.socialapp.android.core.network.dto.CommentDto;
import com.socialapp.android.core.network.dto.CreateCommentRequest;
import com.socialapp.android.core.network.dto.DataWrapper;
import com.socialapp.android.core.network.dto.MessageResponseDto;
import com.socialapp.android.core.network.dto.PaginatedResponseDto;
import com.socialapp.android.core.network.dto.ReportRequest;
import com.socialapp.android.core.network.dto.UpdateCommentRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface CommentApi {

    @GET("api/posts/{post}/comments")
    Call<PaginatedResponseDto<CommentDto>> getComments(
            @Path("post") long postId,
            @Query("page") Integer page,
            @Query("limit") Integer limit
    );

    @GET("api/comments/{comment}/replies")
    Call<PaginatedResponseDto<CommentDto>> getReplies(
            @Path("comment") long commentId,
            @Query("page") Integer page
    );

    @POST("api/comments")
    Call<DataWrapper<CommentDto>> createComment(@Body CreateCommentRequest request);

    @PATCH("api/comments/{comment}")
    Call<DataWrapper<CommentDto>> updateComment(
            @Path("comment") long commentId,
            @Body UpdateCommentRequest request
    );

    @DELETE("api/comments/{comment}")
    Call<MessageResponseDto> deleteComment(@Path("comment") long commentId);

    @POST("api/comments/{comment}/report")
    Call<MessageResponseDto> reportComment(
            @Path("comment") long commentId,
            @Body ReportRequest request
    );
}
