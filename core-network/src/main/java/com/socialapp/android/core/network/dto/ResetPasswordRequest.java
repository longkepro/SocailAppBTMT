package com.socialapp.android.core.network.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class ResetPasswordRequest {

    @NonNull
    @SerializedName("token")
    public final String token;

    @NonNull
    @SerializedName("email")
    public final String email;

    @NonNull
    @SerializedName("password")
    public final String password;

    @NonNull
    @SerializedName("password_confirmation")
    public final String passwordConfirmation;

    public ResetPasswordRequest(
            @NonNull String token,
            @NonNull String email,
            @NonNull String password,
            @NonNull String passwordConfirmation
    ) {
        this.token = token;
        this.email = email;
        this.password = password;
        this.passwordConfirmation = passwordConfirmation;
    }
}
