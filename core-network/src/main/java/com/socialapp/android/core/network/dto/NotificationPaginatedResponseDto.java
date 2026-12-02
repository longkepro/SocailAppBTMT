package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class NotificationPaginatedResponseDto {

    @SerializedName("current_page")
    public int currentPage = 1;

    @SerializedName("last_page")
    public int lastPage = 1;

    @SerializedName("per_page")
    public int perPage = 20;

    @SerializedName("total")
    public int total = 0;

    @SerializedName("unread_count")
    public int unreadCount = 0;

    @Nullable
    @SerializedName("data")
    public List<NotificationDto> data;
}
