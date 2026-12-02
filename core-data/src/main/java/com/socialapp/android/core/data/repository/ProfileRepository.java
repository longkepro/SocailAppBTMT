package com.socialapp.android.core.data.repository;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.socialapp.android.core.common.AppExecutors;
import com.socialapp.android.core.common.ImageCompressor;
import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.model.FollowResult;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.User;
import com.socialapp.android.core.model.UserProfile;
import com.socialapp.android.core.network.api.ProfileApi;
import com.socialapp.android.core.network.dto.DataWrapper;
import com.socialapp.android.core.network.dto.ReportRequest;
import com.socialapp.android.core.network.dto.UpdatePasswordRequest;
import com.socialapp.android.core.network.dto.UpdateProfileRequest;
import com.socialapp.android.core.network.dto.UserDto;
import com.socialapp.android.core.network.error.ApiErrorParser;
import com.socialapp.android.core.network.mapper.DomainMappers;
import com.socialapp.android.core.network.storage.TokenManager;

import java.io.File;
import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Response;

public final class ProfileRepository {

    private final ProfileApi profileApi;
    private final TokenManager tokenManager;
    private final AppExecutors executors;

    public ProfileRepository(
            @NonNull ProfileApi profileApi,
            @NonNull TokenManager tokenManager,
            @NonNull AppExecutors executors
    ) {
        this.profileApi = profileApi;
        this.tokenManager = tokenManager;
        this.executors = executors;
    }

    @NonNull
    public LiveData<Result<UserProfile>> fetchProfile(long userId) {
        return RepositoryHelper.enqueue(
                profileApi.getProfile(userId),
                wrapper -> wrapper.data != null ? DomainMappers.toUserProfile(wrapper.data) : null
        );
    }

    @NonNull
    public LiveData<Result<PaginatedResult<User>>> fetchFollowers(long userId, int page) {
        return RepositoryHelper.enqueue(
                profileApi.getFollowers(userId, page),
                res -> DomainMappers.toPaginatedResult(res, DomainMappers::toUser)
        );
    }

    @NonNull
    public LiveData<Result<PaginatedResult<User>>> fetchFollowing(long userId, int page) {
        return RepositoryHelper.enqueue(
                profileApi.getFollowing(userId, page),
                res -> DomainMappers.toPaginatedResult(res, DomainMappers::toUser)
        );
    }

    @NonNull
    public LiveData<Result<PaginatedResult<User>>> searchUsers(@NonNull String query, int limit, int page) {
        return RepositoryHelper.enqueue(
                profileApi.searchUsers(query, limit, page),
                res -> DomainMappers.toPaginatedResult(res, DomainMappers::toUser)
        );
    }

    @NonNull
    public LiveData<Result<FollowResult>> toggleFollow(long userId) {
        return RepositoryHelper.enqueue(profileApi.toggleFollow(userId), DomainMappers::toFollowResult);
    }

    @NonNull
    public LiveData<Result<User>> updateProfileName(@NonNull String name) {
        return RepositoryHelper.enqueue(
                profileApi.updateProfile(new UpdateProfileRequest(name)),
                wrapper -> {
                    if (wrapper.data == null) {
                        return null;
                    }
                    User updated = mergeWithCachedAuthFields(DomainMappers.toUser(wrapper.data));
                    tokenManager.updateCachedUser(updated);
                    return updated;
                }
        );
    }

    @NonNull
    public LiveData<Result<String>> updatePassword(
            @NonNull String currentPassword,
            @NonNull String newPassword,
            @NonNull String confirmation
    ) {
        return RepositoryHelper.enqueue(
                profileApi.updatePassword(new UpdatePasswordRequest(currentPassword, newPassword, confirmation)),
                dto -> dto.message != null ? dto.message : "Đã cập nhật mật khẩu."
        );
    }

    @NonNull
    public LiveData<Result<User>> updateAvatar(@NonNull Context context, @NonNull Uri uri) {
        return uploadProfileImage(context, uri, "avatar", true);
    }

    @NonNull
    public LiveData<Result<User>> updateCoverPhoto(@NonNull Context context, @NonNull Uri uri) {
        return uploadProfileImage(context, uri, "cover", false);
    }

    @NonNull
    private LiveData<Result<User>> uploadProfileImage(
            @NonNull Context context,
            @NonNull Uri uri,
            @NonNull String partName,
            boolean isAvatar
    ) {
        Context appContext = context.getApplicationContext();
        MutableLiveData<Result<User>> liveData = new MutableLiveData<>(Result.loading(null));

        executors.networkIO().execute(() -> {
            File compressed = null;
            try {
                compressed = ImageCompressor.compressToTempFile(appContext, uri);
                RequestBody body = RequestBody.create(compressed, MediaType.parse("image/jpeg"));
                MultipartBody.Part part = MultipartBody.Part.createFormData(partName, compressed.getName(), body);

                Response<DataWrapper<UserDto>> response = isAvatar
                        ? profileApi.updateAvatar(part).execute()
                        : profileApi.updateCoverPhoto(part).execute();

                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    User updated = mergeWithCachedAuthFields(DomainMappers.toUser(response.body().data));
                    tokenManager.updateCachedUser(updated);
                    liveData.postValue(Result.success(updated));
                } else {
                    liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parse(response)));
                }
            } catch (IOException e) {
                liveData.postValue(Result.error("Không thể tải ảnh lên: " + e.getMessage(), 0, null));
            } catch (RuntimeException e) {
                liveData.postValue(Result.error("Đã xảy ra lỗi khi cập nhật ảnh.", 0, null));
            } finally {
                if (compressed != null) {
                    //noinspection ResultOfMethodCallIgnored
                    compressed.delete();
                }
            }
        });

        return liveData;
    }

    @NonNull
    public LiveData<Result<String>> deleteAccount() {
        return RepositoryHelper.enqueue(
                profileApi.deleteAccount(),
                dto -> dto.message != null ? dto.message : "Đã xóa tài khoản."
        );
    }

    @NonNull
    public LiveData<Result<String>> reportUser(long userId, @NonNull String reason) {
        return RepositoryHelper.enqueue(
                profileApi.reportUser(userId, new ReportRequest(reason)),
                dto -> dto.message != null ? dto.message : "Đã gửi báo cáo."
        );
    }

    @NonNull
    private User mergeWithCachedAuthFields(@NonNull User userResource) {
        // UserResource omits email, role, and email_verified_at; preserve cached session values
        return new User(
                userResource.getId(),
                userResource.getName(),
                tokenManager.getUserEmail(),
                userResource.getAvatarUrl(),
                userResource.getCoverPhotoUrl(),
                tokenManager.getUserRole(),
                tokenManager.isEmailVerified(),
                userResource.getBannedUntil(),
                userResource.getCreatedAt()
        );
    }
}
