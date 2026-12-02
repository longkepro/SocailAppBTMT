package com.socialapp.android.core.network.api;

import com.socialapp.android.core.network.dto.ImageUploadResponseDto;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface UploadApi {

    @Multipart
    @POST("api/image-upload")
    Call<ImageUploadResponseDto> uploadImage(@Part MultipartBody.Part file);
}
