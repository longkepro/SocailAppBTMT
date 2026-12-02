package com.socialapp.android.core.network.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class RegisterRequest {

    @NonNull
    @SerializedName("name")
    public final String name;

    @NonNull
    @SerializedName("email")
    public final String email;

    @NonNull
    @SerializedName("password")
    public final String password;

    @NonNull
    @SerializedName("password_confirmation")
    public final String passwordConfirmation;

    public RegisterRequest(
            @NonNull String name,
            @NonNull String email,
            @NonNull String password,
            @NonNull String passwordConfirmation
    ) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.passwordConfirmation = passwordConfirmation;
    }
}
