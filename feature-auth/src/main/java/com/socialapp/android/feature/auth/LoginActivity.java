package com.socialapp.android.feature.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.ui.base.BaseActivity;
import com.socialapp.android.core.ui.base.SimpleViewModelFactory;
import com.socialapp.android.feature.auth.databinding.ActivityLoginBinding;
import com.socialapp.android.feature.auth.validation.AuthValidator;
import com.socialapp.android.feature.auth.viewmodel.AuthViewModel;

public class LoginActivity extends BaseActivity<ActivityLoginBinding> {

    private AuthViewModel viewModel;

    @NonNull
    @Override
    protected ActivityLoginBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityLoginBinding.inflate(inflater);
    }

    @Override
    protected void onViewReady(@Nullable Bundle savedInstanceState) {
        AuthRepository authRepo = ((RepositoryProvider) getApplication()).getAuthRepository();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() -> new AuthViewModel(authRepo))
        ).get(AuthViewModel.class);

        getBinding().btnLogin.setOnClickListener(v -> attemptLogin());
        getBinding().tvForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
        getBinding().tvGoToRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        getBinding().btnContinueAsGuest.setOnClickListener(v -> {
            getNavigator().openMain(this);
            finish();
        });
    }

    private void attemptLogin() {
        ActivityLoginBinding binding = getBinding();
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        String email = binding.etEmail.getText() != null
                ? binding.etEmail.getText().toString().trim()
                : "";
        String password = binding.etPassword.getText() != null
                ? binding.etPassword.getText().toString()
                : "";

        String emailErr = AuthValidator.validateEmail(email);
        String pwdErr = AuthValidator.validatePassword(password);
        if (emailErr != null) {
            binding.tilEmail.setError(emailErr);
            return;
        }
        if (pwdErr != null) {
            binding.tilPassword.setError(pwdErr);
            return;
        }

        viewModel.login(email, password).observe(this, result -> {
            if (result == null) {
                return;
            }
            setLoading(result.isLoading());
            if (result.isSuccess()) {
                getNavigator().openMain(this);
                finish();
            } else if (result.isError()) {
                applyServerErrors(result);
            }
        });
    }

    private void applyServerErrors(@NonNull Result<?> result) {
        String emailFieldErr = result.getFirstFieldError("email");
        String passwordFieldErr = result.getFirstFieldError("password");
        if (emailFieldErr != null) {
            getBinding().tilEmail.setError(emailFieldErr);
        }
        if (passwordFieldErr != null) {
            getBinding().tilPassword.setError(passwordFieldErr);
        }
        if (emailFieldErr == null && passwordFieldErr == null && result.getMessage() != null) {
            showSnackbar(result.getMessage());
        } else if (emailFieldErr != null) {
            showSnackbar(emailFieldErr);
        }
    }

    private void setLoading(boolean loading) {
        getBinding().btnLogin.setEnabled(!loading);
        getBinding().btnContinueAsGuest.setEnabled(!loading);
        getBinding().progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
