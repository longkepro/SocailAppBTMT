package com.socialapp.android.core.network.api;

import com.socialapp.android.core.network.dto.AuthResponseDto;
import com.socialapp.android.core.network.dto.ForgotPasswordRequest;
import com.socialapp.android.core.network.dto.LoginRequest;
import com.socialapp.android.core.network.dto.MessageResponseDto;
import com.socialapp.android.core.network.dto.RegisterRequest;
import com.socialapp.android.core.network.dto.ResetPasswordRequest;
import com.socialapp.android.core.network.dto.UserDto;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface AuthApi {

    @POST("api/login")
    Call<AuthResponseDto> login(@Body LoginRequest request);

    @POST("api/register")
    Call<AuthResponseDto> register(@Body RegisterRequest request);

    @POST("api/logout")
    Call<MessageResponseDto> logout();

    @GET("api/user")
    Call<UserDto> currentUser();

    @POST("api/forgot-password")
    Call<MessageResponseDto> forgotPassword(@Body ForgotPasswordRequest request);

    @POST("api/reset-password")
    Call<MessageResponseDto> resetPassword(@Body ResetPasswordRequest request);

    @POST("api/email/verification-notification")
    Call<MessageResponseDto> resendVerificationEmail();
}
