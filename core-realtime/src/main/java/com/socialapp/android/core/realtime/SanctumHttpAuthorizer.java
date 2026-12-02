package com.socialapp.android.core.realtime;

import androidx.annotation.NonNull;

import com.pusher.client.AuthorizationFailureException;
import com.pusher.client.Authorizer;
import com.pusher.client.util.HttpAuthorizer;

import java.util.HashMap;
import java.util.Map;

/**
 * Authorizes Pusher private/presence channels against Laravel /broadcasting/auth using Sanctum Bearer token.
 */
public final class SanctumHttpAuthorizer implements Authorizer {

    private final HttpAuthorizer delegate;
    private final AuthTokenProvider tokenProvider;

    public SanctumHttpAuthorizer(
            @NonNull String baseUrl,
            @NonNull AuthTokenProvider tokenProvider
    ) {
        String normalizedBase = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        this.delegate = new HttpAuthorizer(normalizedBase + "broadcasting/auth");
        this.tokenProvider = tokenProvider;
    }

    @Override
    public String authorize(String channelName, String socketId) throws AuthorizationFailureException {
        Map<String, String> headers = new HashMap<>();
        headers.put("Accept", "application/json");
        String token = tokenProvider.getBearerToken();
        if (token != null && !token.trim().isEmpty()) {
            headers.put("Authorization", "Bearer " + token);
        }
        delegate.setHeaders(headers);
        return delegate.authorize(channelName, socketId);
    }
}
