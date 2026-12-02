package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class AuthResponseDto {

    @Nullable
    @SerializedName("user")
    public UserDto user;

    @Nullable
    @SerializedName("token")
    public String token;
}
