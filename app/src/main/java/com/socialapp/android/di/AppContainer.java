package com.socialapp.android.di;

import android.content.Context;

import androidx.annotation.NonNull;

import com.socialapp.android.core.common.AppExecutors;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.ChatRepository;
import com.socialapp.android.core.data.repository.CommentRepository;
import com.socialapp.android.core.data.repository.NotificationRepository;
import com.socialapp.android.core.data.repository.PostRepository;
import com.socialapp.android.core.data.repository.ProfileRepository;
import com.socialapp.android.core.data.repository.UploadRepository;
import com.socialapp.android.core.database.AppDatabase;
import com.socialapp.android.core.model.AppEnvironmentConfig;
import com.socialapp.android.core.network.ApiClient;
import com.socialapp.android.core.network.storage.SessionEventBus;
import com.socialapp.android.core.network.storage.TokenManager;
import com.socialapp.android.core.realtime.PusherManager;
import com.socialapp.android.core.ui.navigation.AppNavigator;
import com.socialapp.android.navigation.AppNavigatorImpl;

/**
 * Application-scoped dependency container (manual DI graph) wiring network, database, realtime, and repositories.
 */
public final class AppContainer {

    @NonNull
    private final AppEnvironmentConfig environmentConfig;
    @NonNull
    private final AppExecutors executors;
    @NonNull
    private final TokenManager tokenManager;
    @NonNull
    private final SessionEventBus sessionEventBus;
    @NonNull
    private final ApiClient apiClient;
    @NonNull
    private final AppDatabase database;
    @NonNull
    private final PusherManager pusherManager;
    @NonNull
    private final AppNavigator appNavigator;

    @NonNull
    private final AuthRepository authRepository;
    @NonNull
    private final PostRepository postRepository;
    @NonNull
    private final CommentRepository commentRepository;
    @NonNull
    private final ChatRepository chatRepository;
    @NonNull
    private final NotificationRepository notificationRepository;
    @NonNull
    private final ProfileRepository profileRepository;
    @NonNull
    private final UploadRepository uploadRepository;

    public AppContainer(
            @NonNull Context applicationContext,
            @NonNull AppEnvironmentConfig environmentConfig
    ) {
        Context appContext = applicationContext.getApplicationContext();
        this.environmentConfig = environmentConfig;
        this.executors = new AppExecutors();
        this.tokenManager = new TokenManager(appContext);
        this.sessionEventBus = new SessionEventBus();
        this.apiClient = new ApiClient(environmentConfig, tokenManager, sessionEventBus);
        this.database = AppDatabase.create(appContext);
        this.pusherManager = new PusherManager(environmentConfig, tokenManager::getBearerToken);
        this.appNavigator = new AppNavigatorImpl();

        this.authRepository = new AuthRepository(
                apiClient.authApi(),
                tokenManager,
                database,
                pusherManager,
                executors
        );
        this.postRepository = new PostRepository(
                apiClient.postApi(),
                database,
                executors
        );
        this.commentRepository = new CommentRepository(apiClient.commentApi());
        this.chatRepository = new ChatRepository(
                apiClient.chatApi(),
                database,
                tokenManager,
                pusherManager,
                executors
        );
        this.notificationRepository = new NotificationRepository(
                apiClient.notificationApi(),
                pusherManager
        );
        this.profileRepository = new ProfileRepository(
                apiClient.profileApi(),
                tokenManager,
                executors
        );
        this.uploadRepository = new UploadRepository(apiClient.uploadApi(), executors);

        this.pusherManager.attachProcessLifecycle();
        if (tokenManager.isLoggedIn()) {
            this.pusherManager.startSession(tokenManager.getUserId());
        }
    }

    @NonNull
    public AppEnvironmentConfig getEnvironmentConfig() {
        return environmentConfig;
    }

    @NonNull
    public AppExecutors getExecutors() {
        return executors;
    }

    @NonNull
    public TokenManager getTokenManager() {
        return tokenManager;
    }

    @NonNull
    public SessionEventBus getSessionEventBus() {
        return sessionEventBus;
    }

    @NonNull
    public PusherManager getPusherManager() {
        return pusherManager;
    }

    @NonNull
    public AppNavigator getAppNavigator() {
        return appNavigator;
    }

    @NonNull
    public AuthRepository getAuthRepository() {
        return authRepository;
    }

    @NonNull
    public PostRepository getPostRepository() {
        return postRepository;
    }

    @NonNull
    public CommentRepository getCommentRepository() {
        return commentRepository;
    }

    @NonNull
    public ChatRepository getChatRepository() {
        return chatRepository;
    }

    @NonNull
    public NotificationRepository getNotificationRepository() {
        return notificationRepository;
    }

    @NonNull
    public ProfileRepository getProfileRepository() {
        return profileRepository;
    }

    @NonNull
    public UploadRepository getUploadRepository() {
        return uploadRepository;
    }
}
