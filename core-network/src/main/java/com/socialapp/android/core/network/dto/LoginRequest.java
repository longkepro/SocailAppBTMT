package com.socialapp.android.core.network.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class LoginRequest {

    @NonNull
    @SerializedName("email")
    public final String email;

    @NonNull
    @SerializedName("password")
    public final String password;

    public LoginRequest(@NonNull String email, @NonNull String password) {
        this.email = email;
        this.password = password;
    }
}
