package com.socialapp.android.feature.auth.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.model.AuthSession;

public final class AuthViewModel extends ViewModel {

    private final AuthRepository authRepository;

    public AuthViewModel(@NonNull AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    @NonNull
    public LiveData<Result<AuthSession>> login(@NonNull String email, @NonNull String password) {
        return authRepository.login(email, password);
    }

    @NonNull
    public LiveData<Result<AuthSession>> register(
            @NonNull String name,
            @NonNull String email,
            @NonNull String password,
            @NonNull String passwordConfirmation
    ) {
        return authRepository.register(name, email, password, passwordConfirmation);
    }

    @NonNull
    public LiveData<Result<String>> forgotPassword(@NonNull String email) {
        return authRepository.forgotPassword(email);
    }

    @NonNull
    public LiveData<Result<String>> resetPassword(
            @NonNull String token,
            @NonNull String email,
            @NonNull String password,
            @NonNull String passwordConfirmation
    ) {
        return authRepository.resetPassword(token, email, password, passwordConfirmation);
    }
}
