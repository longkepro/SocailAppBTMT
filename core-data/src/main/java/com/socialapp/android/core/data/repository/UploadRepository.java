package com.socialapp.android.core.data.repository;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.socialapp.android.core.common.AppExecutors;
import com.socialapp.android.core.common.ImageCompressor;
import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.network.api.UploadApi;
import com.socialapp.android.core.network.dto.ImageUploadResponseDto;
import com.socialapp.android.core.network.error.ApiErrorParser;

import java.io.File;
import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Response;

public final class UploadRepository {

    private final UploadApi uploadApi;
    private final AppExecutors executors;

    public UploadRepository(@NonNull UploadApi uploadApi, @NonNull AppExecutors executors) {
        this.uploadApi = uploadApi;
        this.executors = executors;
    }

    @NonNull
    public LiveData<Result<String>> uploadImage(@NonNull Context context, @NonNull Uri imageUri) {
        Context appContext = context.getApplicationContext();
        MutableLiveData<Result<String>> liveData = new MutableLiveData<>(Result.loading(null));

        executors.networkIO().execute(() -> {
            File compressed = null;
            try {
                compressed = ImageCompressor.compressToTempFile(appContext, imageUri);
                RequestBody body = RequestBody.create(compressed, MediaType.parse("image/jpeg"));
                MultipartBody.Part part = MultipartBody.Part.createFormData("file", compressed.getName(), body);

                Response<ImageUploadResponseDto> response = uploadApi.uploadImage(part).execute();
                if (response.isSuccessful() && response.body() != null && response.body().location != null) {
                    liveData.postValue(Result.success(response.body().location));
                } else {
                    liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parse(response)));
                }
            } catch (IOException e) {
                liveData.postValue(Result.error("Không thể tải ảnh lên: " + e.getMessage(), 0, null));
            } catch (RuntimeException e) {
                liveData.postValue(Result.error("Đã xảy ra lỗi khi tải ảnh lên.", 0, null));
            } finally {
                if (compressed != null) {
                    //noinspection ResultOfMethodCallIgnored
                    compressed.delete();
                }
            }
        });

        return liveData;
    }
}
