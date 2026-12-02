package com.socialapp.android.core.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.MutableLiveData;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.network.error.ApiError;
import com.socialapp.android.core.network.error.ApiErrorParser;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Shared Retrofit-to-LiveData execution helper eliminating callback boilerplate across repositories.
 */
final class RepositoryHelper {

    interface Mapper<D, M> {
        @Nullable
        M map(@NonNull D dto);
    }

    private RepositoryHelper() {
    }

    @NonNull
    static <D, M> MutableLiveData<Result<M>> enqueue(
            @NonNull Call<D> call,
            @NonNull Mapper<D, M> mapper
    ) {
        MutableLiveData<Result<M>> liveData = new MutableLiveData<>(Result.loading(null));
        call.enqueue(new Callback<D>() {
            @Override
            public void onResponse(@NonNull Call<D> c, @NonNull Response<D> response) {
                if (response.isSuccessful() && response.body() != null) {
                    M mapped = mapper.map(response.body());
                    if (mapped != null) {
                        liveData.postValue(Result.success(mapped));
                    } else {
                        liveData.postValue(Result.error("Dữ liệu phản hồi không hợp lệ.", response.code(), null));
                    }
                } else {
                    liveData.postValue(toErrorResult(ApiErrorParser.parse(response)));
                }
            }

            @Override
            public void onFailure(@NonNull Call<D> c, @NonNull Throwable t) {
                liveData.postValue(toErrorResult(ApiErrorParser.parseThrowable(t)));
            }
        });
        return liveData;
    }

    @NonNull
    static <T> Result<T> toErrorResult(@NonNull ApiError error) {
        return Result.error(error.getMessage(), error.getHttpCode(), error.getFieldErrors());
    }
}
