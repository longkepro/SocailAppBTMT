package com.socialapp.android.core.network.error;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Response;

/**
 * Pure-Java parser turning Retrofit error responses and Throwables into readable Vietnamese ApiErrors.
 */
public final class ApiErrorParser {

    private ApiErrorParser() {
    }

    @NonNull
    public static ApiError parse(@NonNull Response<?> response) {
        int code = response.code();
        String rawBody = null;
        ResponseBody errorBody = response.errorBody();
        if (errorBody != null) {
            try {
                rawBody = errorBody.string();
            } catch (IOException ignored) {
                rawBody = null;
            }
        }
        return parseRaw(code, rawBody);
    }

    @NonNull
    public static ApiError parseRaw(int httpCode, @Nullable String rawBody) {
        String extractedMessage = null;
        Map<String, List<String>> fieldErrors = Collections.emptyMap();

        if (rawBody != null && !rawBody.trim().isEmpty()) {
            try {
                JsonElement rootEl = JsonParser.parseString(rawBody);
                if (rootEl.isJsonObject()) {
                    JsonObject obj = rootEl.getAsJsonObject();
                    fieldErrors = extractFieldErrors(obj.get("errors"));
                    extractedMessage = extractMessage(obj, fieldErrors);
                }
            } catch (RuntimeException ignored) {
                // Fallback to status code message when error body is non-JSON (e.g. HTML 502)
            }
        }

        String finalMessage = resolveMessage(httpCode, extractedMessage);
        return new ApiError(httpCode, finalMessage, fieldErrors);
    }

    @NonNull
    public static ApiError parseThrowable(@NonNull Throwable throwable) {
        if (throwable instanceof SocketTimeoutException) {
            return new ApiError(
                    0,
                    "Kết nối quá thời gian chờ. Nếu máy chủ đang khởi động lại, vui lòng thử lại sau vài giây.",
                    null
            );
        }
        if (throwable instanceof UnknownHostException || throwable instanceof ConnectException) {
            return new ApiError(
                    0,
                    "Không có kết nối mạng hoặc không thể kết nối tới máy chủ.",
                    null
            );
        }
        if (throwable instanceof IOException) {
            return new ApiError(
                    0,
                    "Lỗi kết nối mạng. Vui lòng kiểm tra Internet.",
                    null
            );
        }
        return new ApiError(0, "Đã xảy ra lỗi không xác định.", null);
    }

    @NonNull
    private static Map<String, List<String>> extractFieldErrors(@Nullable JsonElement errorsEl) {
        if (errorsEl == null || !errorsEl.isJsonObject()) {
            return Collections.emptyMap();
        }
        Map<String, List<String>> result = new LinkedHashMap<>();
        JsonObject errorsObj = errorsEl.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : errorsObj.entrySet()) {
            List<String> list = new ArrayList<>();
            JsonElement val = entry.getValue();
            if (val.isJsonArray()) {
                JsonArray arr = val.getAsJsonArray();
                for (JsonElement item : arr) {
                    if (item.isJsonPrimitive()) {
                        list.add(item.getAsString());
                    }
                }
            } else if (val.isJsonPrimitive()) {
                list.add(val.getAsString());
            }
            if (!list.isEmpty()) {
                result.put(entry.getKey(), Collections.unmodifiableList(list));
            }
        }
        return result;
    }

    @Nullable
    private static String extractMessage(
            @NonNull JsonObject obj,
            @NonNull Map<String, List<String>> fieldErrors
    ) {
        // Prefer first detailed field error if Laravel returns generic "The given data was invalid."
        String msg = getStringField(obj, "message");
        String err = getStringField(obj, "error");
        String firstFieldMsg = null;
        for (List<String> list : fieldErrors.values()) {
            if (!list.isEmpty()) {
                firstFieldMsg = list.get(0);
                break;
            }
        }

        if (firstFieldMsg != null && (msg == null || msg.isEmpty() || msg.contains("invalid") || msg.contains("and"))) {
            return firstFieldMsg;
        }
        if (msg != null && !msg.isEmpty()) {
            return msg;
        }
        if (err != null && !err.isEmpty()) {
            return err;
        }
        return firstFieldMsg;
    }

    @Nullable
    private static String getStringField(@NonNull JsonObject obj, @NonNull String key) {
        JsonElement el = obj.get(key);
        if (el != null && el.isJsonPrimitive()) {
            String value = el.getAsString();
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return null;
    }

    @NonNull
    private static String resolveMessage(int code, @Nullable String extracted) {
        if (code == 429) {
            return "Bạn thao tác quá nhanh. Vui lòng chờ một lát rồi thử lại.";
        }
        if (extracted != null && code < 500) {
            return extracted;
        }
        switch (code) {
            case 401:
                return "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.";
            case 403:
                return "Bạn chưa xác thực email hoặc không có quyền thực hiện.";
            case 404:
                return "Không tìm thấy dữ liệu yêu cầu.";
            case 409:
                return "Hành động bị xung đột hoặc đã tồn tại.";
            case 422:
                return "Dữ liệu nhập vào chưa hợp lệ.";
            default:
                if (code >= 500) {
                    return "Máy chủ đang bận hoặc đang khởi động. Vui lòng thử lại sau.";
                }
                return extracted != null ? extracted : "Đã xảy ra lỗi không xác định.";
        }
    }
}
