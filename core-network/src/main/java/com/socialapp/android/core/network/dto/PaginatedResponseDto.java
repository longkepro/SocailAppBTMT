package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class PaginatedResponseDto<T> {

    @Nullable
    @SerializedName("data")
    public List<T> data;

    @Nullable
    @SerializedName("meta")
    public PageMetaDto meta;
}
