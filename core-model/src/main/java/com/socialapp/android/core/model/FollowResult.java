package com.socialapp.android.core.model;

import androidx.annotation.NonNull;

public final class FollowResult {

    private final boolean following;
    private final int followersCount;
    @NonNull
    private final String message;

    public FollowResult(boolean following, int followersCount, @NonNull String message) {
        this.following = following;
        this.followersCount = followersCount;
        this.message = message;
    }

    public boolean isFollowing() {
        return following;
    }

    public int getFollowersCount() {
        return followersCount;
    }

    @NonNull
    public String getMessage() {
        return message;
    }
}
