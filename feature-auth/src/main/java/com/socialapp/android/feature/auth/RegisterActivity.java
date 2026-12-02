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
import com.socialapp.android.feature.auth.databinding.ActivityRegisterBinding;
import com.socialapp.android.feature.auth.validation.AuthValidator;
import com.socialapp.android.feature.auth.viewmodel.AuthViewModel;

public class RegisterActivity extends BaseActivity<ActivityRegisterBinding> {

    private AuthViewModel viewModel;

    @NonNull
    @Override
    protected ActivityRegisterBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityRegisterBinding.inflate(inflater);
    }

    @Override
    protected void onViewReady(@Nullable Bundle savedInstanceState) {
        AuthRepository authRepo = ((RepositoryProvider) getApplication()).getAuthRepository();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() -> new AuthViewModel(authRepo))
        ).get(AuthViewModel.class);

        getBinding().toolbar.setNavigationOnClickListener(v -> finish());
        getBinding().btnRegister.setOnClickListener(v -> attemptRegister());
        getBinding().tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        ActivityRegisterBinding binding = getBinding();
        binding.tilName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        binding.tilPasswordConfirm.setError(null);

        String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";
        String confirm = binding.etPasswordConfirm.getText() != null ? binding.etPasswordConfirm.getText().toString() : "";

        String nameErr = AuthValidator.validateName(name);
        if (nameErr != null) {
            binding.tilName.setError(nameErr);
            return;
        }
        String emailErr = AuthValidator.validateEmail(email);
        if (emailErr != null) {
            binding.tilEmail.setError(emailErr);
            return;
        }
        String pwdErr = AuthValidator.validatePassword(password);
        if (pwdErr != null) {
            binding.tilPassword.setError(pwdErr);
            return;
        }
        String confirmErr = AuthValidator.validatePasswordConfirmation(password, confirm);
        if (confirmErr != null) {
            binding.tilPasswordConfirm.setError(confirmErr);
            return;
        }

        viewModel.register(name, email, password, confirm).observe(this, result -> {
            if (result == null) {
                return;
            }
            setLoading(result.isLoading());
            if (result.isSuccess()) {
                showToast(getString(R.string.auth_register_verify_hint));
                getNavigator().openMain(this);
                finish();
            } else if (result.isError()) {
                applyServerErrors(result);
            }
        });
    }

    private void applyServerErrors(@NonNull Result<?> result) {
        ActivityRegisterBinding binding = getBinding();
        String nameErr = result.getFirstFieldError("name");
        String emailErr = result.getFirstFieldError("email");
        String pwdErr = result.getFirstFieldError("password");

        if (nameErr != null) binding.tilName.setError(nameErr);
        if (emailErr != null) binding.tilEmail.setError(emailErr);
        if (pwdErr != null) binding.tilPassword.setError(pwdErr);

        if (nameErr == null && emailErr == null && pwdErr == null && result.getMessage() != null) {
            showSnackbar(result.getMessage());
        }
    }

    private void setLoading(boolean loading) {
        getBinding().btnRegister.setEnabled(!loading);
        getBinding().progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
