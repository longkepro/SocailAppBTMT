package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class UserDto {

    @SerializedName("id")
    public long id;

    @Nullable
    @SerializedName("name")
    public String name;

    @Nullable
    @SerializedName("email")
    public String email;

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
    @SerializedName("email_verified_at")
    public String emailVerifiedAt;

    @Nullable
    @SerializedName("banned_until")
    public String bannedUntil;

    @Nullable
    @SerializedName("created_at")
    public String createdAt;
}
