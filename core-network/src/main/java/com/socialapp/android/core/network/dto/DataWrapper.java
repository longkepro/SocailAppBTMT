package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class DataWrapper<T> {

    @Nullable
    @SerializedName("data")
    public T data;

    @Nullable
    @SerializedName("message")
    public String message;
}
