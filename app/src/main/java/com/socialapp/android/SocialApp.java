package com.socialapp.android;

import android.app.Application;

import androidx.annotation.NonNull;

import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.ChatRepository;
import com.socialapp.android.core.data.repository.CommentRepository;
import com.socialapp.android.core.data.repository.NotificationRepository;
import com.socialapp.android.core.data.repository.PostRepository;
import com.socialapp.android.core.data.repository.ProfileRepository;
import com.socialapp.android.core.data.repository.UploadRepository;
import com.socialapp.android.core.model.AppEnvironmentConfig;
import com.socialapp.android.core.network.storage.SessionEventBus;
import com.socialapp.android.core.realtime.PusherManager;
import com.socialapp.android.core.ui.navigation.AppNavigator;
import com.socialapp.android.core.ui.navigation.NavigatorProvider;
import com.socialapp.android.di.AppContainer;

/**
 * Application entrypoint holding the shared AppContainer and providing dependencies across feature modules.
 */
public class SocialApp extends Application implements RepositoryProvider, NavigatorProvider {

    private AppContainer appContainer;

    @Override
    public void onCreate() {
        super.onCreate();
        AppEnvironmentConfig config = new AppEnvironmentConfig(
                BuildConfig.BASE_URL,
                BuildConfig.PUSHER_APP_KEY,
                BuildConfig.PUSHER_APP_CLUSTER,
                BuildConfig.DEBUG
        );
        appContainer = new AppContainer(this, config);
    }

    @NonNull
    public AppContainer getAppContainer() {
        return appContainer;
    }

    @NonNull
    @Override
    public AuthRepository getAuthRepository() {
        return appContainer.getAuthRepository();
    }

    @NonNull
    @Override
    public PostRepository getPostRepository() {
        return appContainer.getPostRepository();
    }

    @NonNull
    @Override
    public CommentRepository getCommentRepository() {
        return appContainer.getCommentRepository();
    }

    @NonNull
    @Override
    public ChatRepository getChatRepository() {
        return appContainer.getChatRepository();
    }

    @NonNull
    @Override
    public NotificationRepository getNotificationRepository() {
        return appContainer.getNotificationRepository();
    }

    @NonNull
    @Override
    public ProfileRepository getProfileRepository() {
        return appContainer.getProfileRepository();
    }

    @NonNull
    @Override
    public UploadRepository getUploadRepository() {
        return appContainer.getUploadRepository();
    }

    @NonNull
    @Override
    public PusherManager getPusherManager() {
        return appContainer.getPusherManager();
    }

    @NonNull
    @Override
    public SessionEventBus getSessionEventBus() {
        return appContainer.getSessionEventBus();
    }

    @NonNull
    @Override
    public AppNavigator getAppNavigator() {
        return appContainer.getAppNavigator();
    }
}
