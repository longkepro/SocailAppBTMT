package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class FollowResponseDto {

    @Nullable
    @SerializedName("message")
    public String message;

    @SerializedName("is_following")
    public boolean isFollowing;

    @SerializedName("followers_count")
    public int followersCount;
}
