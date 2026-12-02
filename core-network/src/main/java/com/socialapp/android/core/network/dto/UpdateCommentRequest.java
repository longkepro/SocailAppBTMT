package com.socialapp.android.core.network.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class UpdateCommentRequest {

    @NonNull
    @SerializedName("content")
    public final String content;

    public UpdateCommentRequest(@NonNull String content) {
        this.content = content;
    }
}
