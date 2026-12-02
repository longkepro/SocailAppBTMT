package com.socialapp.android.core.network;

import androidx.annotation.NonNull;

import com.socialapp.android.core.network.storage.SessionEventBus;
import com.socialapp.android.core.network.storage.TokenManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Attaches Accept JSON and Sanctum Bearer token headers, and detects HTTP 401 session expiration.
 */
public final class AuthInterceptor implements Interceptor {

    private final TokenManager tokenManager;
    private final SessionEventBus sessionEventBus;

    public AuthInterceptor(
            @NonNull TokenManager tokenManager,
            @NonNull SessionEventBus sessionEventBus
    ) {
        this.tokenManager = tokenManager;
        this.sessionEventBus = sessionEventBus;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request original = chain.request();
        Request.Builder builder = original.newBuilder()
                .header("Accept", "application/json");

        String token = tokenManager.getBearerToken();
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        Response response = chain.proceed(builder.build());

        if (response.code() == 401) {
            String path = original.url().encodedPath();
            if (!path.endsWith("/login") && !path.endsWith("/register")) {
                sessionEventBus.notifySessionExpired();
            }
        }
        return response;
    }
}
