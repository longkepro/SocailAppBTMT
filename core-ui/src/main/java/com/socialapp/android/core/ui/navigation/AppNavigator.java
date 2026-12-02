package com.socialapp.android.core.ui.navigation;

import android.content.Context;

import androidx.annotation.NonNull;

/**
 * Cross-feature navigation contract implemented by the host :app module.
 */
public interface AppNavigator {

    void openMain(@NonNull Context context);

    void openLogin(@NonNull Context context);

    void openPostDetail(@NonNull Context context, long postId);

    void openChatRoom(@NonNull Context context, long receiverId, @NonNull String receiverName);

    void openUserProfile(@NonNull Context context, long userId);

    void openSearch(@NonNull Context context);

    void openCreatePost(@NonNull Context context);

    void openEditPost(@NonNull Context context, long postId);
}
