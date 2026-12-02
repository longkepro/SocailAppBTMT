package com.socialapp.android.core.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.socialapp.android.core.network.error.ApiError;
import com.socialapp.android.core.network.error.ApiErrorParser;

import org.junit.Test;

import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

public class ApiErrorParserTest {

    @Test
    public void parseRaw_extractsLaravel422FieldErrors() {
        String json = "{\"message\":\"The given data was invalid.\",\"errors\":{\"email\":[\"Email đã được sử dụng.\"],\"password\":[\"Mật khẩu quá ngắn.\"]}}";
        ApiError error = ApiErrorParser.parseRaw(422, json);

        assertEquals(422, error.getHttpCode());
        assertEquals("Email đã được sử dụng.", error.getMessage());
        assertEquals(2, error.getFieldErrors().size());
        assertEquals("Mật khẩu quá ngắn.", error.getFieldErrors().get("password").get(0));
    }

    @Test
    public void parseRaw_extracts403ErrorKeyForUnverifiedChat() {
        String json = "{\"error\":\"Email chưa được xác thực. Vui lòng xác thực email để sử dụng chức năng chat.\"}";
        ApiError error = ApiErrorParser.parseRaw(403, json);

        assertEquals(403, error.getHttpCode());
        assertTrue(error.isEmailUnverified());
        assertTrue(error.getMessage().contains("chưa được xác thực"));
    }

    @Test
    public void parseRaw_handles429And500Safely() {
        ApiError rateLimited = ApiErrorParser.parseRaw(429, "{}");
        assertTrue(rateLimited.isRateLimited());
        assertTrue(rateLimited.getMessage().contains("quá nhanh"));

        ApiError serverError = ApiErrorParser.parseRaw(502, "<html>Bad Gateway</html>");
        assertEquals(502, serverError.getHttpCode());
        assertTrue(serverError.getMessage().contains("Máy chủ"));
    }

    @Test
    public void parseThrowable_mapsTimeoutAndOfflineErrors() {
        ApiError timeout = ApiErrorParser.parseThrowable(new SocketTimeoutException("timeout"));
        assertTrue(timeout.getMessage().contains("quá thời gian"));

        ApiError offline = ApiErrorParser.parseThrowable(new UnknownHostException("host"));
        assertTrue(offline.getMessage().contains("kết nối"));
    }
}
