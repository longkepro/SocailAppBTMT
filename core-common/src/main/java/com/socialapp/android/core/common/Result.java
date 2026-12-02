package com.socialapp.android.core.common;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable generic state container representing Loading, Success, or Error outcomes.
 */
public final class Result<T> {

    public enum Status {
        LOADING,
        SUCCESS,
        ERROR
    }

    @NonNull
    private final Status status;
    @Nullable
    private final T data;
    @Nullable
    private final String message;
    private final int httpCode;
    @NonNull
    private final Map<String, List<String>> fieldErrors;

    private Result(
            @NonNull Status status,
            @Nullable T data,
            @Nullable String message,
            int httpCode,
            @Nullable Map<String, List<String>> fieldErrors
    ) {
        this.status = status;
        this.data = data;
        this.message = message;
        this.httpCode = httpCode;
        if (fieldErrors == null || fieldErrors.isEmpty()) {
            this.fieldErrors = Collections.emptyMap();
        } else {
            this.fieldErrors = Collections.unmodifiableMap(new HashMap<>(fieldErrors));
        }
    }

    @NonNull
    public static <T> Result<T> loading(@Nullable T data) {
        return new Result<>(Status.LOADING, data, null, 0, null);
    }

    @NonNull
    public static <T> Result<T> success(@Nullable T data) {
        return new Result<>(Status.SUCCESS, data, null, 200, null);
    }

    @NonNull
    public static <T> Result<T> error(
            @NonNull String message,
            int httpCode,
            @Nullable Map<String, List<String>> fieldErrors
    ) {
        return new Result<>(Status.ERROR, null, message, httpCode, fieldErrors);
    }

    @NonNull
    public Status getStatus() {
        return status;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @Nullable
    public String getMessage() {
        return message;
    }

    public int getHttpCode() {
        return httpCode;
    }

    @NonNull
    public Map<String, List<String>> getFieldErrors() {
        return fieldErrors;
    }

    public boolean isLoading() {
        return status == Status.LOADING;
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    public boolean isError() {
        return status == Status.ERROR;
    }

    @Nullable
    public String getFirstFieldError(@NonNull String field) {
        List<String> errors = fieldErrors.get(field);
        if (errors != null && !errors.isEmpty()) {
            return errors.get(0);
        }
        return null;
    }
}
