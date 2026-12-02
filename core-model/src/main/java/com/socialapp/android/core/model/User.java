package com.socialapp.android.core.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

public final class User {

    private final long id;
    @NonNull
    private final String name;
    @Nullable
    private final String email;
    @Nullable
    private final String avatarUrl;
    @Nullable
    private final String coverPhotoUrl;
    @Nullable
    private final String role;
    private final boolean emailVerified;
    @Nullable
    private final String bannedUntil;
    @Nullable
    private final String createdAt;

    public User(
            long id,
            @NonNull String name,
            @Nullable String email,
            @Nullable String avatarUrl,
            @Nullable String coverPhotoUrl,
            @Nullable String role,
            boolean emailVerified,
            @Nullable String bannedUntil,
            @Nullable String createdAt
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.avatarUrl = avatarUrl;
        this.coverPhotoUrl = coverPhotoUrl;
        this.role = role;
        this.emailVerified = emailVerified;
        this.bannedUntil = bannedUntil;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    @Nullable
    public String getEmail() {
        return email;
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

    public boolean isEmailVerified() {
        return emailVerified;
    }

    @Nullable
    public String getBannedUntil() {
        return bannedUntil;
    }

    @Nullable
    public String getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return id == user.id
                && emailVerified == user.emailVerified
                && Objects.equals(name, user.name)
                && Objects.equals(email, user.email)
                && Objects.equals(avatarUrl, user.avatarUrl)
                && Objects.equals(coverPhotoUrl, user.coverPhotoUrl)
                && Objects.equals(role, user.role)
                && Objects.equals(bannedUntil, user.bannedUntil)
                && Objects.equals(createdAt, user.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, email, avatarUrl, coverPhotoUrl, role, emailVerified, bannedUntil, createdAt);
    }
}
