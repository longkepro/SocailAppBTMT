package com.socialapp.android.feature.auth.validation;

import androidx.annotation.Nullable;

import java.util.regex.Pattern;

/**
 * Pure-Java input validator for authentication forms (JVM-testable without Android framework).
 */
public final class AuthValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private AuthValidator() {
    }

    @Nullable
    public static String validateEmail(@Nullable String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Vui lòng nhập email.";
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return "Email không đúng định dạng.";
        }
        return null;
    }

    @Nullable
    public static String validatePassword(@Nullable String password) {
        if (password == null || password.isEmpty()) {
            return "Vui lòng nhập mật khẩu.";
        }
        if (password.length() < 8) {
            return "Mật khẩu phải có ít nhất 8 ký tự.";
        }
        return null;
    }

    @Nullable
    public static String validateName(@Nullable String name) {
        if (name == null || name.trim().isEmpty()) {
            return "Vui lòng nhập tên hiển thị.";
        }
        int len = name.trim().length();
        if (len < 2 || len > 100) {
            return "Tên hiển thị phải từ 2 đến 100 ký tự.";
        }
        return null;
    }

    @Nullable
    public static String validatePasswordConfirmation(@Nullable String password, @Nullable String confirm) {
        if (confirm == null || confirm.isEmpty()) {
            return "Vui lòng xác nhận mật khẩu.";
        }
        if (!confirm.equals(password)) {
            return "Mật khẩu xác nhận không khớp.";
        }
        return null;
    }

    @Nullable
    public static String validateResetToken(@Nullable String token) {
        if (token == null || token.trim().isEmpty()) {
            return "Vui lòng nhập mã khôi phục từ email.";
        }
        return null;
    }
}
