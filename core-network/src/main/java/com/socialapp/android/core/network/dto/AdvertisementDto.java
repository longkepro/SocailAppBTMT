package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class AdvertisementDto {

    @SerializedName("id")
    public long id;

    @Nullable
    @SerializedName("image_url")
    public String imageUrl;

    @Nullable
    @SerializedName("link_url")
    public String linkUrl;

    @Nullable
    @SerializedName("position")
    public String position;
}
