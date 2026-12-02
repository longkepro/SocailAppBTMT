package com.socialapp.android.core.network.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class CreatePostRequest {

    @NonNull
    @SerializedName("title")
    public final String title;

    @NonNull
    @SerializedName("content_html")
    public final String contentHtml;

    @SerializedName("category_id")
    public final long categoryId;

    @Nullable
    @SerializedName("thumbnail_url")
    public final String thumbnailUrl;

    public CreatePostRequest(
            @NonNull String title,
            @NonNull String contentHtml,
            long categoryId,
            @Nullable String thumbnailUrl
    ) {
        this.title = title;
        this.contentHtml = contentHtml;
        this.categoryId = categoryId;
        this.thumbnailUrl = thumbnailUrl;
    }
}
