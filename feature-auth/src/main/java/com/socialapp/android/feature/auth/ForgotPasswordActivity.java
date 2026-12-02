package com.socialapp.android.feature.auth;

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
import com.socialapp.android.feature.auth.databinding.ActivityForgotPasswordBinding;
import com.socialapp.android.feature.auth.validation.AuthValidator;
import com.socialapp.android.feature.auth.viewmodel.AuthViewModel;

public class ForgotPasswordActivity extends BaseActivity<ActivityForgotPasswordBinding> {

    private AuthViewModel viewModel;

    @NonNull
    @Override
    protected ActivityForgotPasswordBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityForgotPasswordBinding.inflate(inflater);
    }

    @Override
    protected void onViewReady(@Nullable Bundle savedInstanceState) {
        AuthRepository authRepo = ((RepositoryProvider) getApplication()).getAuthRepository();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() -> new AuthViewModel(authRepo))
        ).get(AuthViewModel.class);

        getBinding().toolbar.setNavigationOnClickListener(v -> finish());
        getBinding().btnSendResetLink.setOnClickListener(v -> sendResetLink());
        getBinding().tvAlreadyHaveToken.setOnClickListener(v -> showResetCard());
        getBinding().btnResetPassword.setOnClickListener(v -> submitResetPassword());
    }

    private void sendResetLink() {
        ActivityForgotPasswordBinding binding = getBinding();
        binding.tilEmail.setError(null);

        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String emailErr = AuthValidator.validateEmail(email);
        if (emailErr != null) {
            binding.tilEmail.setError(emailErr);
            return;
        }

        viewModel.forgotPassword(email).observe(this, result -> {
            if (result == null) {
                return;
            }
            setLoading(result.isLoading());
            if (result.isSuccess()) {
                showSnackbar(result.getData() != null ? result.getData() : getString(R.string.auth_reset_link_sent));
                showResetCard();
            } else if (result.isError()) {
                String err = result.getFirstFieldError("email");
                if (err != null) {
                    binding.tilEmail.setError(err);
                } else if (result.getMessage() != null) {
                    showSnackbar(result.getMessage());
                }
            }
        });
    }

    private void submitResetPassword() {
        ActivityForgotPasswordBinding binding = getBinding();
        binding.tilEmail.setError(null);
        binding.tilToken.setError(null);
        binding.tilNewPassword.setError(null);
        binding.tilConfirmPassword.setError(null);

        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String token = binding.etToken.getText() != null ? binding.etToken.getText().toString().trim() : "";
        String newPwd = binding.etNewPassword.getText() != null ? binding.etNewPassword.getText().toString() : "";
        String confirm = binding.etConfirmPassword.getText() != null ? binding.etConfirmPassword.getText().toString() : "";

        String emailErr = AuthValidator.validateEmail(email);
        if (emailErr != null) {
            binding.tilEmail.setError(emailErr);
            return;
        }
        String tokenErr = AuthValidator.validateResetToken(token);
        if (tokenErr != null) {
            binding.tilToken.setError(tokenErr);
            return;
        }
        String pwdErr = AuthValidator.validatePassword(newPwd);
        if (pwdErr != null) {
            binding.tilNewPassword.setError(pwdErr);
            return;
        }
        String confirmErr = AuthValidator.validatePasswordConfirmation(newPwd, confirm);
        if (confirmErr != null) {
            binding.tilConfirmPassword.setError(confirmErr);
            return;
        }

        viewModel.resetPassword(token, email, newPwd, confirm).observe(this, result -> {
            if (result == null) {
                return;
            }
            setLoading(result.isLoading());
            if (result.isSuccess()) {
                showToast(result.getData() != null ? result.getData() : getString(R.string.auth_reset_success));
                finish();
            } else if (result.isError()) {
                applyResetServerErrors(result);
            }
        });
    }

    private void applyResetServerErrors(@NonNull Result<?> result) {
        ActivityForgotPasswordBinding binding = getBinding();
        String tokenErr = result.getFirstFieldError("token");
        String emailErr = result.getFirstFieldError("email");
        String pwdErr = result.getFirstFieldError("password");
        if (tokenErr != null) binding.tilToken.setError(tokenErr);
        if (emailErr != null) binding.tilEmail.setError(emailErr);
        if (pwdErr != null) binding.tilNewPassword.setError(pwdErr);
        if (tokenErr == null && emailErr == null && pwdErr == null && result.getMessage() != null) {
            showSnackbar(result.getMessage());
        }
    }

    private void showResetCard() {
        getBinding().cardResetStep.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        getBinding().btnSendResetLink.setEnabled(!loading);
        getBinding().btnResetPassword.setEnabled(!loading);
        getBinding().progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
