package com.socialapp.android.core.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

public final class UserProfile {

    private final long id;
    @NonNull
    private final String name;
    @Nullable
    private final String avatarUrl;
    @Nullable
    private final String coverPhotoUrl;
    @Nullable
    private final String role;
    @Nullable
    private final String createdAt;
    private final int followersCount;
    private final int followingCount;
    private final int postsCount;
    private final boolean following;

    public UserProfile(
            long id,
            @NonNull String name,
            @Nullable String avatarUrl,
            @Nullable String coverPhotoUrl,
            @Nullable String role,
            @Nullable String createdAt,
            int followersCount,
            int followingCount,
            int postsCount,
            boolean following
    ) {
        this.id = id;
        this.name = name;
        this.avatarUrl = avatarUrl;
        this.coverPhotoUrl = coverPhotoUrl;
        this.role = role;
        this.createdAt = createdAt;
        this.followersCount = followersCount;
        this.followingCount = followingCount;
        this.postsCount = postsCount;
        this.following = following;
    }

    public long getId() {
        return id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    @Nullable
    public String getAvatarUrl() {
        return avatarUrl;
    }

    @Nullable
    public String getCoverPhotoUrl() {
        return coverPhotoUrl;
    }

    @Nullable
    public String getRole() {
        return role;
    }

    @Nullable
    public String getCreatedAt() {
        return createdAt;
    }

    public int getFollowersCount() {
        return followersCount;
    }

    public int getFollowingCount() {
        return followingCount;
    }

    public int getPostsCount() {
        return postsCount;
    }

    public boolean isFollowing() {
        return following;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserProfile)) return false;
        UserProfile that = (UserProfile) o;
        return id == that.id
                && followersCount == that.followersCount
                && followingCount == that.followingCount
                && postsCount == that.postsCount
                && following == that.following
                && Objects.equals(name, that.name)
                && Objects.equals(avatarUrl, that.avatarUrl)
                && Objects.equals(coverPhotoUrl, that.coverPhotoUrl)
                && Objects.equals(role, that.role)
                && Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, avatarUrl, coverPhotoUrl, role, createdAt, followersCount, followingCount, postsCount, following);
    }
}
