package com.socialapp.android.core.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.socialapp.android.core.common.AppExecutors;
import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.database.AppDatabase;
import com.socialapp.android.core.model.AuthSession;
import com.socialapp.android.core.model.User;
import com.socialapp.android.core.network.api.AuthApi;
import com.socialapp.android.core.network.dto.AuthResponseDto;
import com.socialapp.android.core.network.dto.ForgotPasswordRequest;
import com.socialapp.android.core.network.dto.LoginRequest;
import com.socialapp.android.core.network.dto.MessageResponseDto;
import com.socialapp.android.core.network.dto.RegisterRequest;
import com.socialapp.android.core.network.dto.ResetPasswordRequest;
import com.socialapp.android.core.network.dto.UserDto;
import com.socialapp.android.core.network.error.ApiErrorParser;
import com.socialapp.android.core.network.mapper.DomainMappers;
import com.socialapp.android.core.network.storage.TokenManager;
import com.socialapp.android.core.realtime.PusherManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class AuthRepository {

    private final AuthApi authApi;
    private final TokenManager tokenManager;
    private final AppDatabase database;
    private final PusherManager pusherManager;
    private final AppExecutors executors;

    public AuthRepository(
            @NonNull AuthApi authApi,
            @NonNull TokenManager tokenManager,
            @NonNull AppDatabase database,
            @NonNull PusherManager pusherManager,
            @NonNull AppExecutors executors
    ) {
        this.authApi = authApi;
        this.tokenManager = tokenManager;
        this.database = database;
        this.pusherManager = pusherManager;
        this.executors = executors;
    }

    @NonNull
    public LiveData<Result<AuthSession>> login(@NonNull String email, @NonNull String password) {
        MutableLiveData<Result<AuthSession>> liveData = new MutableLiveData<>(Result.loading(null));
        authApi.login(new LoginRequest(email, password)).enqueue(new Callback<AuthResponseDto>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponseDto> call, @NonNull Response<AuthResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthSession session = DomainMappers.toAuthSession(response.body());
                    if (session == null) {
                        liveData.postValue(Result.error("Không nhận được token đăng nhập.", response.code(), null));
                        return;
                    }
                    tokenManager.saveAuthSession(session.getUser(), session.getToken());
                    syncCurrentUserAfterAuth(session, liveData);
                } else {
                    liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parse(response)));
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponseDto> call, @NonNull Throwable t) {
                liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parseThrowable(t)));
            }
        });
        return liveData;
    }

    @NonNull
    public LiveData<Result<AuthSession>> register(
            @NonNull String name,
            @NonNull String email,
            @NonNull String password,
            @NonNull String passwordConfirmation
    ) {
        MutableLiveData<Result<AuthSession>> liveData = new MutableLiveData<>(Result.loading(null));
        authApi.register(new RegisterRequest(name, email, password, passwordConfirmation))
                .enqueue(new Callback<AuthResponseDto>() {
                    @Override
                    public void onResponse(@NonNull Call<AuthResponseDto> call, @NonNull Response<AuthResponseDto> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            AuthSession session = DomainMappers.toAuthSession(response.body());
                            if (session == null) {
                                liveData.postValue(Result.error("Không nhận được token đăng ký.", response.code(), null));
                                return;
                            }
                            tokenManager.saveAuthSession(session.getUser(), session.getToken());
                            pusherManager.startSession(session.getUser().getId());
                            liveData.postValue(Result.success(session));
                        } else {
                            liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parse(response)));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<AuthResponseDto> call, @NonNull Throwable t) {
                        liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parseThrowable(t)));
                    }
                });
        return liveData;
    }

    private void syncCurrentUserAfterAuth(
            @NonNull AuthSession initialSession,
            @NonNull MutableLiveData<Result<AuthSession>> liveData
    ) {
        // GET /api/user provides full fields (email, email_verified_at, role) omitted by UserResource
        authApi.currentUser().enqueue(new Callback<UserDto>() {
            @Override
            public void onResponse(@NonNull Call<UserDto> call, @NonNull Response<UserDto> response) {
                User finalUser = initialSession.getUser();
                if (response.isSuccessful() && response.body() != null) {
                    finalUser = DomainMappers.toUser(response.body());
                    tokenManager.updateCachedUser(finalUser);
                }
                pusherManager.startSession(finalUser.getId());
                liveData.postValue(Result.success(new AuthSession(finalUser, initialSession.getToken())));
            }

            @Override
            public void onFailure(@NonNull Call<UserDto> call, @NonNull Throwable t) {
                pusherManager.startSession(initialSession.getUser().getId());
                liveData.postValue(Result.success(initialSession));
            }
        });
    }

    @NonNull
    public LiveData<Result<User>> fetchCurrentUser() {
        MutableLiveData<Result<User>> liveData = new MutableLiveData<>(Result.loading(null));
        authApi.currentUser().enqueue(new Callback<UserDto>() {
            @Override
            public void onResponse(@NonNull Call<UserDto> call, @NonNull Response<UserDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = DomainMappers.toUser(response.body());
                    tokenManager.updateCachedUser(user);
                    pusherManager.startSession(user.getId());
                    liveData.postValue(Result.success(user));
                } else {
                    liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parse(response)));
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserDto> call, @NonNull Throwable t) {
                liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parseThrowable(t)));
            }
        });
        return liveData;
    }

    @NonNull
    public LiveData<Result<String>> logout() {
        MutableLiveData<Result<String>> liveData = new MutableLiveData<>(Result.loading(null));
        authApi.logout().enqueue(new Callback<MessageResponseDto>() {
            @Override
            public void onResponse(@NonNull Call<MessageResponseDto> call, @NonNull Response<MessageResponseDto> response) {
                clearLocalSession();
                liveData.postValue(Result.success("Đã đăng xuất."));
            }

            @Override
            public void onFailure(@NonNull Call<MessageResponseDto> call, @NonNull Throwable t) {
                clearLocalSession();
                liveData.postValue(Result.success("Đã đăng xuất."));
            }
        });
        return liveData;
    }

    public void clearLocalSession() {
        tokenManager.clear();
        pusherManager.stopSession();
        executors.diskIO().execute(() -> {
            database.postDao().clearAll();
            database.conversationDao().clearAll();
            database.messageDao().clearAll();
        });
    }

    @NonNull
    public LiveData<Result<String>> forgotPassword(@NonNull String email) {
        return RepositoryHelper.enqueue(
                authApi.forgotPassword(new ForgotPasswordRequest(email)),
                dto -> dto.message != null ? dto.message : "Đã gửi email khôi phục mật khẩu."
        );
    }

    @NonNull
    public LiveData<Result<String>> resetPassword(
            @NonNull String token,
            @NonNull String email,
            @NonNull String password,
            @NonNull String passwordConfirmation
    ) {
        return RepositoryHelper.enqueue(
                authApi.resetPassword(new ResetPasswordRequest(token, email, password, passwordConfirmation)),
                dto -> dto.message != null ? dto.message : "Đặt lại mật khẩu thành công."
        );
    }

    @NonNull
    public LiveData<Result<String>> resendVerificationEmail() {
        return RepositoryHelper.enqueue(
                authApi.resendVerificationEmail(),
                dto -> dto.status != null ? dto.status : "Đã gửi lại email xác thực."
        );
    }

    public boolean isLoggedIn() {
        return tokenManager.isLoggedIn();
    }

    public long getCachedUserId() {
        return tokenManager.getUserId();
    }

    @NonNull
    public String getCachedUserName() {
        return tokenManager.getUserName();
    }

    @Nullable
    public String getCachedUserAvatar() {
        return tokenManager.getUserAvatar();
    }

    public boolean isCachedEmailVerified() {
        return tokenManager.isEmailVerified();
    }
}
