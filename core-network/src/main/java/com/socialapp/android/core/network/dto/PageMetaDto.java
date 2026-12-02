package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class PageMetaDto {

    @SerializedName("current_page")
    public int currentPage = 1;

    @SerializedName("per_page")
    public int perPage = 20;

    @SerializedName("total")
    public int total = 0;

    @SerializedName("last_page")
    public int lastPage = 1;

    @Nullable
    @SerializedName("has_more")
    public Boolean hasMore;
}
