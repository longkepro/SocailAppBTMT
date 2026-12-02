package com.socialapp.android.core.data.di;

import androidx.annotation.NonNull;

import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.ChatRepository;
import com.socialapp.android.core.data.repository.CommentRepository;
import com.socialapp.android.core.data.repository.NotificationRepository;
import com.socialapp.android.core.data.repository.PostRepository;
import com.socialapp.android.core.data.repository.ProfileRepository;
import com.socialapp.android.core.data.repository.UploadRepository;
import com.socialapp.android.core.network.storage.SessionEventBus;
import com.socialapp.android.core.realtime.PusherManager;

/**
 * Contract implemented by Application class so feature modules access repositories cleanly without depending on :app.
 */
public interface RepositoryProvider {

    @NonNull
    AuthRepository getAuthRepository();

    @NonNull
    PostRepository getPostRepository();

    @NonNull
    CommentRepository getCommentRepository();

    @NonNull
    ChatRepository getChatRepository();

    @NonNull
    NotificationRepository getNotificationRepository();

    @NonNull
    ProfileRepository getProfileRepository();

    @NonNull
    UploadRepository getUploadRepository();

    @NonNull
    PusherManager getPusherManager();

    @NonNull
    SessionEventBus getSessionEventBus();
}
