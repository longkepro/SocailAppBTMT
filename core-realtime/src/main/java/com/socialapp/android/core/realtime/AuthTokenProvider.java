package com.socialapp.android.core.realtime;

import androidx.annotation.Nullable;

/**
 * Provides the active Sanctum Bearer token without coupling :core-realtime to :core-network.
 */
public interface AuthTokenProvider {

    @Nullable
    String getBearerToken();
}
