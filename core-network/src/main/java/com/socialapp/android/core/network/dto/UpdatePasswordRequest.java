package com.socialapp.android.core.network.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class UpdatePasswordRequest {

    @NonNull
    @SerializedName("current_password")
    public final String currentPassword;

    @NonNull
    @SerializedName("password")
    public final String password;

    @NonNull
    @SerializedName("password_confirmation")
    public final String passwordConfirmation;

    public UpdatePasswordRequest(
            @NonNull String currentPassword,
            @NonNull String password,
            @NonNull String passwordConfirmation
    ) {
        this.currentPassword = currentPassword;
        this.password = password;
        this.passwordConfirmation = passwordConfirmation;
    }
}
