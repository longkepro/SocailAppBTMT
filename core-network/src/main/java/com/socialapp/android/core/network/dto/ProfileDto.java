package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class ProfileDto {

    @SerializedName("id")
    public long id;

    @Nullable
    @SerializedName("name")
    public String name;

    @Nullable
    @SerializedName("avatar")
    public String avatar;

    @Nullable
    @SerializedName("cover_photo_url")
    public String coverPhotoUrl;

    @Nullable
    @SerializedName("role")
    public String role;

    @Nullable
    @SerializedName("created_at")
    public String createdAt;

    @SerializedName("followers_count")
    public int followersCount;

    @SerializedName("following_count")
    public int followingCount;

    @SerializedName("posts_count")
    public int postsCount;

    @SerializedName("is_following")
    public boolean isFollowing;
}
