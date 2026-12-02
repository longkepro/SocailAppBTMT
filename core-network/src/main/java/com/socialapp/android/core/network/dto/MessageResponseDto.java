package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class MessageResponseDto {

    @Nullable
    @SerializedName("message")
    public String message;

    @Nullable
    @SerializedName("error")
    public String error;

    @Nullable
    @SerializedName("status")
    public String status;
}
