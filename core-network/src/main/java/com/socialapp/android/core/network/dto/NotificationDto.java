package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class NotificationDto {

    @SerializedName("id")
    public long id;

    @SerializedName("user_id")
    public long userId;

    @SerializedName("notification_id")
    public long notificationId;

    @SerializedName("sender_id")
    public long senderId;

    @Nullable
    @SerializedName("post_id")
    public Long postId;

    @Nullable
    @SerializedName("comment_id")
    public Long commentId;

    @Nullable
    @SerializedName("type")
    public String type;

    @Nullable
    @SerializedName("read_at")
    public String readAt;

    @Nullable
    @SerializedName("created_at")
    public String createdAt;

    @Nullable
    @SerializedName("sender")
    public UserDto sender;
}
