package com.socialapp.android.feature.profile.viewmodel;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.ProfileRepository;
import com.socialapp.android.core.model.User;
import com.socialapp.android.core.model.UserProfile;

public final class EditProfileViewModel extends ViewModel {

    private final ProfileRepository profileRepository;
    private final AuthRepository authRepository;

    public EditProfileViewModel(
            @NonNull ProfileRepository profileRepository,
            @NonNull AuthRepository authRepository
    ) {
        this.profileRepository = profileRepository;
        this.authRepository = authRepository;
    }

    @NonNull
    public LiveData<Result<UserProfile>> loadOwnProfile() {
        return profileRepository.fetchProfile(authRepository.getCachedUserId());
    }

    @NonNull
    public LiveData<Result<User>> updateName(@NonNull String name) {
        return profileRepository.updateProfileName(name);
    }

    @NonNull
    public LiveData<Result<String>> updatePassword(
            @NonNull String currentPassword,
            @NonNull String newPassword,
            @NonNull String confirmation
    ) {
        return profileRepository.updatePassword(currentPassword, newPassword, confirmation);
    }

    @NonNull
    public LiveData<Result<User>> updateAvatar(@NonNull Context context, @NonNull Uri uri) {
        return profileRepository.updateAvatar(context, uri);
    }

    @NonNull
    public LiveData<Result<User>> updateCover(@NonNull Context context, @NonNull Uri uri) {
        return profileRepository.updateCoverPhoto(context, uri);
    }

    @NonNull
    public LiveData<Result<String>> deleteAccount() {
        MutableLiveData<Result<String>> resultLiveData = new MutableLiveData<>(Result.loading(null));
        LiveData<Result<String>> call = profileRepository.deleteAccount();
        call.observeForever(new Observer<Result<String>>() {
            @Override
            public void onChanged(Result<String> result) {
                if (result == null || result.isLoading()) {
                    return;
                }
                call.removeObserver(this);
                if (result.isSuccess()) {
                    authRepository.clearLocalSession();
                }
                resultLiveData.setValue(result);
            }
        });
        return resultLiveData;
    }
}
