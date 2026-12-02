package com.socialapp.android.core.model;

import androidx.annotation.Nullable;

import java.util.Objects;

public final class Advertisement {

    private final long id;
    @Nullable
    private final String imageUrl;
    @Nullable
    private final String linkUrl;
    @Nullable
    private final String position;

    public Advertisement(
            long id,
            @Nullable String imageUrl,
            @Nullable String linkUrl,
            @Nullable String position
    ) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.linkUrl = linkUrl;
        this.position = position;
    }

    public long getId() {
        return id;
    }

    @Nullable
    public String getImageUrl() {
        return imageUrl;
    }

    @Nullable
    public String getLinkUrl() {
        return linkUrl;
    }

    @Nullable
    public String getPosition() {
        return position;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Advertisement)) return false;
        Advertisement that = (Advertisement) o;
        return id == that.id
                && Objects.equals(imageUrl, that.imageUrl)
                && Objects.equals(linkUrl, that.linkUrl)
                && Objects.equals(position, that.position);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, imageUrl, linkUrl, position);
    }
}
