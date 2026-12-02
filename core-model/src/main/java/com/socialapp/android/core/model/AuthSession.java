package com.socialapp.android.core.model;

import androidx.annotation.NonNull;

public final class AuthSession {

    @NonNull
    private final User user;
    @NonNull
    private final String token;

    public AuthSession(@NonNull User user, @NonNull String token) {
        this.user = user;
        this.token = token;
    }

    @NonNull
    public User getUser() {
        return user;
    }

    @NonNull
    public String getToken() {
        return token;
    }
}
