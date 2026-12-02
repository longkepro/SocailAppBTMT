package com.socialapp.android.feature.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.socialapp.android.feature.auth.validation.AuthValidator;

import org.junit.Test;

public class AuthValidatorTest {

    @Test
    public void validateEmail_checksBlankAndFormat() {
        assertNotNull(AuthValidator.validateEmail(null));
        assertNotNull(AuthValidator.validateEmail("  "));
        assertNotNull(AuthValidator.validateEmail("invalid-email"));
        assertNull(AuthValidator.validateEmail("long.dev@example.com"));
    }

    @Test
    public void validatePassword_enforcesMinLength8() {
        assertNotNull(AuthValidator.validatePassword(""));
        assertNotNull(AuthValidator.validatePassword("1234567"));
        assertNull(AuthValidator.validatePassword("12345678"));
    }

    @Test
    public void validateName_enforcesLengthBounds() {
        assertNotNull(AuthValidator.validateName(" "));
        assertNotNull(AuthValidator.validateName("A"));
        assertNull(AuthValidator.validateName("Nguyễn Văn Long"));
    }

    @Test
    public void validatePasswordConfirmation_mustMatch() {
        assertNotNull(AuthValidator.validatePasswordConfirmation("12345678", ""));
        assertEquals("Mật khẩu xác nhận không khớp.",
                AuthValidator.validatePasswordConfirmation("12345678", "87654321"));
        assertNull(AuthValidator.validatePasswordConfirmation("12345678", "12345678"));
    }
}
