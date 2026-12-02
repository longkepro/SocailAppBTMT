package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class MessageDto {

    @SerializedName("id")
    public long id;

    @SerializedName("sender_id")
    public long senderId;

    @SerializedName("receiver_id")
    public long receiverId;

    @Nullable
    @SerializedName("content")
    public String content;

    @Nullable
    @SerializedName("image_url")
    public String imageUrl;

    @Nullable
    @SerializedName("created_at")
    public String createdAt;
}
