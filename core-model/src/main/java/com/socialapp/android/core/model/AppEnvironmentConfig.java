package com.socialapp.android.core.model;

import androidx.annotation.NonNull;

/**
 * Immutable environment configuration supplied by the host application module.
 */
public final class AppEnvironmentConfig {

    @NonNull
    private final String baseUrl;
    @NonNull
    private final String pusherAppKey;
    @NonNull
    private final String pusherAppCluster;
    private final boolean debug;

    public AppEnvironmentConfig(
            @NonNull String baseUrl,
            @NonNull String pusherAppKey,
            @NonNull String pusherAppCluster,
            boolean debug
    ) {
        this.baseUrl = baseUrl;
        this.pusherAppKey = pusherAppKey;
        this.pusherAppCluster = pusherAppCluster;
        this.debug = debug;
    }

    @NonNull
    public String getBaseUrl() {
        return baseUrl;
    }

    @NonNull
    public String getPusherAppKey() {
        return pusherAppKey;
    }

    @NonNull
    public String getPusherAppCluster() {
        return pusherAppCluster;
    }

    public boolean isDebug() {
        return debug;
    }
}
