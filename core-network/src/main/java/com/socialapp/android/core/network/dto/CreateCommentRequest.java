package com.socialapp.android.core.network.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class CreateCommentRequest {

    @NonNull
    @SerializedName("content")
    public final String content;

    @SerializedName("post_id")
    public final long postId;

    @Nullable
    @SerializedName("parent_id")
    public final Long parentId;

    public CreateCommentRequest(
            @NonNull String content,
            long postId,
            @Nullable Long parentId
    ) {
        this.content = content;
        this.postId = postId;
        this.parentId = parentId;
    }
}
