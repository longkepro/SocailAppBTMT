package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class SendMessageRequest {

    @SerializedName("receiver_id")
    public final long receiverId;

    @Nullable
    @SerializedName("content")
    public final String content;

    @Nullable
    @SerializedName("image_url")
    public final String imageUrl;

    public SendMessageRequest(
            long receiverId,
            @Nullable String content,
            @Nullable String imageUrl
    ) {
        this.receiverId = receiverId;
        this.content = content;
        this.imageUrl = imageUrl;
    }
}
