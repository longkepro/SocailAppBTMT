package com.socialapp.android.feature.profile;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.model.UserProfile;
import com.socialapp.android.core.ui.base.BaseActivity;
import com.socialapp.android.core.ui.base.SimpleViewModelFactory;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.profile.databinding.ActivityEditProfileBinding;
import com.socialapp.android.feature.profile.viewmodel.EditProfileViewModel;

public class EditProfileActivity extends BaseActivity<ActivityEditProfileBinding> {

    private EditProfileViewModel viewModel;

    private final ActivityResultLauncher<String> pickAvatarLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::uploadAvatar);

    private final ActivityResultLauncher<String> pickCoverLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::uploadCover);

    @NonNull
    @Override
    protected ActivityEditProfileBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityEditProfileBinding.inflate(inflater);
    }

    @Override
    protected void onViewReady(@Nullable Bundle savedInstanceState) {
        RepositoryProvider provider = (RepositoryProvider) getApplication();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() ->
                        new EditProfileViewModel(provider.getProfileRepository(), provider.getAuthRepository()))
        ).get(EditProfileViewModel.class);

        getBinding().toolbar.setNavigationOnClickListener(v -> finish());
        getBinding().btnChangeAvatar.setOnClickListener(v -> pickAvatarLauncher.launch("image/*"));
        getBinding().btnChangeCover.setOnClickListener(v -> pickCoverLauncher.launch("image/*"));
        getBinding().btnSaveName.setOnClickListener(v -> saveName());
        getBinding().btnChangePassword.setOnClickListener(v -> changePassword());
        getBinding().btnDeleteAccount.setOnClickListener(v -> confirmDeleteAccount());

        loadProfile();
    }

    private void loadProfile() {
        setBusy(true);
        viewModel.loadOwnProfile().observe(this, result -> {
            if (result == null || result.isLoading()) {
                return;
            }
            setBusy(false);
            if (result.isSuccess() && result.getData() != null) {
                UserProfile p = result.getData();
                getBinding().etName.setText(p.getName());
                ImageLoader.loadAvatar(getBinding().ivAvatar, p.getAvatarUrl());
                ImageLoader.loadCover(getBinding().ivCover, p.getCoverPhotoUrl());
            } else if (result.isError() && result.getMessage() != null) {
                showSnackbar(result.getMessage());
            }
        });
    }

    private void uploadAvatar(@Nullable Uri uri) {
        if (uri == null) return;
        setBusy(true);
        viewModel.updateAvatar(this, uri).observe(this, result -> {
            if (result == null || result.isLoading()) {
                return;
            }
            setBusy(false);
            if (result.isSuccess() && result.getData() != null) {
                ImageLoader.loadAvatar(getBinding().ivAvatar, result.getData().getAvatarUrl());
                showSnackbar(getString(R.string.profile_avatar_updated));
            } else if (result.isError() && result.getMessage() != null) {
                showSnackbar(result.getMessage());
            }
        });
    }

    private void uploadCover(@Nullable Uri uri) {
        if (uri == null) return;
        setBusy(true);
        viewModel.updateCover(this, uri).observe(this, result -> {
            if (result == null || result.isLoading()) {
                return;
            }
            setBusy(false);
            if (result.isSuccess() && result.getData() != null) {
                ImageLoader.loadCover(getBinding().ivCover, result.getData().getCoverPhotoUrl());
                showSnackbar(getString(R.string.profile_cover_updated));
            } else if (result.isError() && result.getMessage() != null) {
                showSnackbar(result.getMessage());
            }
        });
    }

    private void saveName() {
        getBinding().tilName.setError(null);
        String name = getBinding().etName.getText() != null
                ? getBinding().etName.getText().toString().trim()
                : "";
        if (name.length() < 2 || name.length() > 50) {
            getBinding().tilName.setError(getString(R.string.profile_error_name_length));
            return;
        }
        setBusy(true);
        viewModel.updateName(name).observe(this, result -> {
            if (result == null || result.isLoading()) {
                return;
            }
            setBusy(false);
            if (result.isSuccess()) {
                showSnackbar(getString(R.string.profile_name_updated));
            } else if (result.isError()) {
                String err = result.getFirstFieldError("name");
                if (err != null) {
                    getBinding().tilName.setError(err);
                } else if (result.getMessage() != null) {
                    showSnackbar(result.getMessage());
                }
            }
        });
    }

    private void changePassword() {
        ActivityEditProfileBinding binding = getBinding();
        binding.tilCurrentPassword.setError(null);
        binding.tilNewPassword.setError(null);
        binding.tilConfirmPassword.setError(null);

        String curr = binding.etCurrentPassword.getText() != null ? binding.etCurrentPassword.getText().toString() : "";
        String next = binding.etNewPassword.getText() != null ? binding.etNewPassword.getText().toString() : "";
        String confirm = binding.etConfirmPassword.getText() != null ? binding.etConfirmPassword.getText().toString() : "";

        if (curr.isEmpty()) {
            binding.tilCurrentPassword.setError(getString(R.string.profile_error_current_pwd));
            return;
        }
        if (next.length() < 8) {
            binding.tilNewPassword.setError(getString(R.string.profile_error_new_pwd_length));
            return;
        }
        if (!next.equals(confirm)) {
            binding.tilConfirmPassword.setError(getString(R.string.profile_error_pwd_mismatch));
            return;
        }

        setBusy(true);
        viewModel.updatePassword(curr, next, confirm).observe(this, result -> {
            if (result == null || result.isLoading()) {
                return;
            }
            setBusy(false);
            if (result.isSuccess()) {
                binding.etCurrentPassword.setText("");
                binding.etNewPassword.setText("");
                binding.etConfirmPassword.setText("");
                showSnackbar(result.getData() != null ? result.getData() : getString(R.string.profile_pwd_updated));
            } else if (result.isError()) {
                applyPasswordErrors(result);
            }
        });
    }

    private void applyPasswordErrors(@NonNull Result<String> result) {
        String currErr = result.getFirstFieldError("current_password");
        String pwdErr = result.getFirstFieldError("password");
        if (currErr != null) getBinding().tilCurrentPassword.setError(currErr);
        if (pwdErr != null) getBinding().tilNewPassword.setError(pwdErr);
        if (currErr == null && pwdErr == null && result.getMessage() != null) {
            showSnackbar(result.getMessage());
        }
    }

    private void confirmDeleteAccount() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.profile_delete_account_title)
                .setMessage(R.string.profile_delete_account_message)
                .setNegativeButton(R.string.profile_cancel, null)
                .setPositiveButton(R.string.profile_delete_account_btn, (d, w) -> {
                    setBusy(true);
                    viewModel.deleteAccount().observe(this, result -> {
                        if (result == null || result.isLoading()) {
                            return;
                        }
                        setBusy(false);
                        if (result.isSuccess()) {
                            showToast(getString(R.string.profile_account_deleted));
                            getNavigator().openLogin(this);
                            finish();
                        } else if (result.isError() && result.getMessage() != null) {
                            showSnackbar(result.getMessage());
                        }
                    });
                })
                .show();
    }

    private void setBusy(boolean busy) {
        getBinding().progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
        getBinding().btnChangeAvatar.setEnabled(!busy);
        getBinding().btnChangeCover.setEnabled(!busy);
        getBinding().btnSaveName.setEnabled(!busy);
        getBinding().btnChangePassword.setEnabled(!busy);
        getBinding().btnDeleteAccount.setEnabled(!busy);
    }
}
