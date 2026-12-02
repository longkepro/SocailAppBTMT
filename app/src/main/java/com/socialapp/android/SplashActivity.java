package com.socialapp.android;

import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.ui.base.BaseActivity;
import com.socialapp.android.databinding.ActivitySplashBinding;

/**
 * Entry launcher validating persisted Sanctum session before routing to Main or Login.
 */
public class SplashActivity extends BaseActivity<ActivitySplashBinding> {

    @NonNull
    @Override
    protected ActivitySplashBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivitySplashBinding.inflate(inflater);
    }

    @Override
    protected void onViewReady(@Nullable Bundle savedInstanceState) {
        AuthRepository authRepo = ((RepositoryProvider) getApplication()).getAuthRepository();
        if (!authRepo.isLoggedIn()) {
            getNavigator().openLogin(this);
            finish();
            return;
        }

        authRepo.fetchCurrentUser().observe(this, result -> {
            if (result == null || result.isLoading()) {
                return;
            }
            if (result.isSuccess()) {
                getNavigator().openMain(this);
                finish();
            } else if (result.isError()) {
                if (result.getHttpCode() == 401) {
                    authRepo.clearLocalSession();
                    getNavigator().openLogin(this);
                } else {
                    // Offline or Render cold-start: proceed with cached session & Room data
                    getNavigator().openMain(this);
                }
                finish();
            }
        });
    }
}
