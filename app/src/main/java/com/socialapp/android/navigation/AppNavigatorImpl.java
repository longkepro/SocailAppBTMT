package com.socialapp.android.navigation;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;

import com.socialapp.android.MainActivity;
import com.socialapp.android.core.ui.navigation.AppNavigator;
import com.socialapp.android.feature.auth.LoginActivity;
import com.socialapp.android.feature.chat.ChatRoomActivity;
import com.socialapp.android.feature.feed.SearchActivity;
import com.socialapp.android.feature.post.CreatePostActivity;
import com.socialapp.android.feature.post.PostDetailActivity;
import com.socialapp.android.feature.profile.UserProfileActivity;

/**
 * Concrete AppNavigator implementation wiring all feature modules cleanly without inter-feature dependencies.
 */
public final class AppNavigatorImpl implements AppNavigator {

    @Override
    public void openMain(@NonNull Context context) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    @Override
    public void openLogin(@NonNull Context context) {
        Intent intent = new Intent(context, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    @Override
    public void openPostDetail(@NonNull Context context, long postId) {
        Intent intent = new Intent(context, PostDetailActivity.class);
        intent.putExtra(PostDetailActivity.EXTRA_POST_ID, postId);
        context.startActivity(intent);
    }

    @Override
    public void openChatRoom(@NonNull Context context, long receiverId, @NonNull String receiverName) {
        Intent intent = new Intent(context, ChatRoomActivity.class);
        intent.putExtra(ChatRoomActivity.EXTRA_RECEIVER_ID, receiverId);
        intent.putExtra(ChatRoomActivity.EXTRA_RECEIVER_NAME, receiverName);
        context.startActivity(intent);
    }

    @Override
    public void openUserProfile(@NonNull Context context, long userId) {
        Intent intent = new Intent(context, UserProfileActivity.class);
        intent.putExtra(UserProfileActivity.EXTRA_USER_ID, userId);
        context.startActivity(intent);
    }

    @Override
    public void openSearch(@NonNull Context context) {
        context.startActivity(new Intent(context, SearchActivity.class));
    }

    @Override
    public void openCreatePost(@NonNull Context context) {
        context.startActivity(new Intent(context, CreatePostActivity.class));
    }

    @Override
    public void openEditPost(@NonNull Context context, long postId) {
        Intent intent = new Intent(context, CreatePostActivity.class);
        intent.putExtra(CreatePostActivity.EXTRA_POST_ID, postId);
        context.startActivity(intent);
    }
}
