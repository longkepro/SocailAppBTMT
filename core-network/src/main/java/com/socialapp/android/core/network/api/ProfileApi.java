package com.socialapp.android.core.network.api;

import com.socialapp.android.core.network.dto.DataWrapper;
import com.socialapp.android.core.network.dto.FollowResponseDto;
import com.socialapp.android.core.network.dto.MessageResponseDto;
import com.socialapp.android.core.network.dto.PaginatedResponseDto;
import com.socialapp.android.core.network.dto.ProfileDto;
import com.socialapp.android.core.network.dto.ReportRequest;
import com.socialapp.android.core.network.dto.UpdatePasswordRequest;
import com.socialapp.android.core.network.dto.UpdateProfileRequest;
import com.socialapp.android.core.network.dto.UserDto;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ProfileApi {

    @GET("api/profiles/{user}")
    Call<DataWrapper<ProfileDto>> getProfile(@Path("user") long userId);

    @GET("api/profiles/{user}/followers")
    Call<PaginatedResponseDto<UserDto>> getFollowers(
            @Path("user") long userId,
            @Query("page") Integer page
    );

    @GET("api/profiles/{user}/following")
    Call<PaginatedResponseDto<UserDto>> getFollowing(
            @Path("user") long userId,
            @Query("page") Integer page
    );

    @GET("api/users/search")
    Call<PaginatedResponseDto<UserDto>> searchUsers(
            @Query("q") String query,
            @Query("limit") Integer limit,
            @Query("page") Integer page
    );

    @POST("api/users/{user}/follow")
    Call<FollowResponseDto> toggleFollow(@Path("user") long userId);

    @POST("api/users/{user}/report")
    Call<MessageResponseDto> reportUser(
            @Path("user") long userId,
            @Body ReportRequest request
    );

    @PATCH("api/profile/details")
    Call<DataWrapper<UserDto>> updateProfile(@Body UpdateProfileRequest request);

    @PATCH("api/profile/password")
    Call<MessageResponseDto> updatePassword(@Body UpdatePasswordRequest request);

    @DELETE("api/profile/delete")
    Call<MessageResponseDto> deleteAccount();

    @Multipart
    @POST("api/user/avatar")
    Call<DataWrapper<UserDto>> updateAvatar(@Part MultipartBody.Part avatar);

    @Multipart
    @POST("api/user/cover-photo")
    Call<DataWrapper<UserDto>> updateCoverPhoto(@Part MultipartBody.Part cover);
}
