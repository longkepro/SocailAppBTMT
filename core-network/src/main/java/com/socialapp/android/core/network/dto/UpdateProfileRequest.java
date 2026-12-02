package com.socialapp.android.core.network.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class UpdateProfileRequest {

    @NonNull
    @SerializedName("name")
    public final String name;

    public UpdateProfileRequest(@NonNull String name) {
        this.name = name;
    }
}
