package com.socialapp.android.core.network;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.socialapp.android.core.model.AppEnvironmentConfig;
import com.socialapp.android.core.network.api.AuthApi;
import com.socialapp.android.core.network.api.ChatApi;
import com.socialapp.android.core.network.api.CommentApi;
import com.socialapp.android.core.network.api.NotificationApi;
import com.socialapp.android.core.network.api.PostApi;
import com.socialapp.android.core.network.api.ProfileApi;
import com.socialapp.android.core.network.api.UploadApi;
import com.socialapp.android.core.network.storage.SessionEventBus;
import com.socialapp.android.core.network.storage.TokenManager;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Central OkHttp + Retrofit + Gson client providing typed API interfaces.
 */
public final class ApiClient {

    private final Gson gson;
    private final OkHttpClient okHttpClient;
    private final Retrofit retrofit;

    private final AuthApi authApi;
    private final PostApi postApi;
    private final CommentApi commentApi;
    private final ProfileApi profileApi;
    private final ChatApi chatApi;
    private final NotificationApi notificationApi;
    private final UploadApi uploadApi;

    public ApiClient(
            @NonNull AppEnvironmentConfig config,
            @NonNull TokenManager tokenManager,
            @NonNull SessionEventBus sessionEventBus
    ) {
        this.gson = new GsonBuilder().create();

        OkHttpClient.Builder httpBuilder = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(45, TimeUnit.SECONDS)
                .writeTimeout(45, TimeUnit.SECONDS)
                .addInterceptor(new AuthInterceptor(tokenManager, sessionEventBus));

        if (config.isDebug()) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            httpBuilder.addInterceptor(logging);
        }

        this.okHttpClient = httpBuilder.build();
        this.retrofit = new Retrofit.Builder()
                .baseUrl(ensureTrailingSlash(config.getBaseUrl()))
                .client(this.okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(this.gson))
                .build();

        this.authApi = retrofit.create(AuthApi.class);
        this.postApi = retrofit.create(PostApi.class);
        this.commentApi = retrofit.create(CommentApi.class);
        this.profileApi = retrofit.create(ProfileApi.class);
        this.chatApi = retrofit.create(ChatApi.class);
        this.notificationApi = retrofit.create(NotificationApi.class);
        this.uploadApi = retrofit.create(UploadApi.class);
    }

    @NonNull
    private static String ensureTrailingSlash(@NonNull String url) {
        return url.endsWith("/") ? url : url + "/";
    }

    @NonNull
    public Gson getGson() {
        return gson;
    }

    @NonNull
    public OkHttpClient getOkHttpClient() {
        return okHttpClient;
    }

    @NonNull
    public AuthApi authApi() {
        return authApi;
    }

    @NonNull
    public PostApi postApi() {
        return postApi;
    }

    @NonNull
    public CommentApi commentApi() {
        return commentApi;
    }

    @NonNull
    public ProfileApi profileApi() {
        return profileApi;
    }

    @NonNull
    public ChatApi chatApi() {
        return chatApi;
    }

    @NonNull
    public NotificationApi notificationApi() {
        return notificationApi;
    }

    @NonNull
    public UploadApi uploadApi() {
        return uploadApi;
    }
}
