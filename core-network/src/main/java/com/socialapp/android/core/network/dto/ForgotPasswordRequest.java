package com.socialapp.android.core.network.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class ForgotPasswordRequest {

    @NonNull
    @SerializedName("email")
    public final String email;

    public ForgotPasswordRequest(@NonNull String email) {
        this.email = email;
    }
}
