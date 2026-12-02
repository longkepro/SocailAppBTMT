package com.socialapp.android.core.network.error;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Structured representation of an HTTP/network error returned from the Laravel BE.
 */
public final class ApiError {

    private final int httpCode;
    @NonNull
    private final String message;
    @NonNull
    private final Map<String, List<String>> fieldErrors;

    public ApiError(
            int httpCode,
            @NonNull String message,
            @Nullable Map<String, List<String>> fieldErrors
    ) {
        this.httpCode = httpCode;
        this.message = message;
        if (fieldErrors == null || fieldErrors.isEmpty()) {
            this.fieldErrors = Collections.emptyMap();
        } else {
            this.fieldErrors = Collections.unmodifiableMap(new HashMap<>(fieldErrors));
        }
    }

    public int getHttpCode() {
        return httpCode;
    }

    @NonNull
    public String getMessage() {
        return message;
    }

    @NonNull
    public Map<String, List<String>> getFieldErrors() {
        return fieldErrors;
    }

    public boolean isUnauthorized() {
        return httpCode == 401;
    }

    public boolean isEmailUnverified() {
        return httpCode == 403 && message.toLowerCase().contains("xác thực");
    }

    public boolean isRateLimited() {
        return httpCode == 429;
    }
}
