package com.socialapp.android.core.network.storage;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.socialapp.android.core.model.User;

import java.io.IOException;
import java.security.GeneralSecurityException;

/**
 * Persists Sanctum Bearer token and cached user metadata safely using Android Keystore.
 */
public final class TokenManager {

    private static final String PREF_NAME = "socialapp_secure_session";
    private static final String FALLBACK_PREF_NAME = "socialapp_session_fallback";

    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_AVATAR = "user_avatar";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_EMAIL_VERIFIED = "email_verified";

    private final SharedPreferences prefs;

    public TokenManager(@NonNull Context context) {
        Context appContext = context.getApplicationContext();
        SharedPreferences created;
        try {
            MasterKey masterKey = new MasterKey.Builder(appContext)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            created = EncryptedSharedPreferences.create(
                    appContext,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            created = appContext.getSharedPreferences(FALLBACK_PREF_NAME, Context.MODE_PRIVATE);
        }
        this.prefs = created;
    }

    public synchronized void saveAuthSession(@NonNull User user, @NonNull String token) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putLong(KEY_USER_ID, user.getId())
                .putString(KEY_USER_NAME, user.getName())
                .putString(KEY_USER_EMAIL, user.getEmail())
                .putString(KEY_USER_AVATAR, user.getAvatarUrl())
                .putString(KEY_USER_ROLE, user.getRole())
                .putBoolean(KEY_EMAIL_VERIFIED, user.isEmailVerified())
                .apply();
    }

    public synchronized void updateCachedUser(@NonNull User user) {
        prefs.edit()
                .putLong(KEY_USER_ID, user.getId())
                .putString(KEY_USER_NAME, user.getName())
                .putString(KEY_USER_EMAIL, user.getEmail())
                .putString(KEY_USER_AVATAR, user.getAvatarUrl())
                .putString(KEY_USER_ROLE, user.getRole())
                .putBoolean(KEY_EMAIL_VERIFIED, user.isEmailVerified())
                .apply();
    }

    public synchronized void clear() {
        prefs.edit().clear().apply();
    }

    @Nullable
    public String getBearerToken() {
        String token = prefs.getString(KEY_TOKEN, null);
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        return token;
    }

    public boolean isLoggedIn() {
        return getBearerToken() != null && getUserId() > 0L;
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, 0L);
    }

    @NonNull
    public String getUserName() {
        String name = prefs.getString(KEY_USER_NAME, "");
        return name != null ? name : "";
    }

    @Nullable
    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, null);
    }

    @Nullable
    public String getUserAvatar() {
        return prefs.getString(KEY_USER_AVATAR, null);
    }

    @Nullable
    public String getUserRole() {
        return prefs.getString(KEY_USER_ROLE, null);
    }

    public boolean isEmailVerified() {
        return prefs.getBoolean(KEY_EMAIL_VERIFIED, false);
    }
}
