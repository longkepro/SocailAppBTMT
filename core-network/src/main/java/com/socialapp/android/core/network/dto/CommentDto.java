package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CommentDto {

    @SerializedName("id")
    public long id;

    @Nullable
    @SerializedName("content")
    public String content;

    @Nullable
    @SerializedName("created_at")
    public String createdAt;

    @Nullable
    @SerializedName("updated_at")
    public String updatedAt;

    @Nullable
    @SerializedName("status")
    public String status;

    @Nullable
    @SerializedName("parent_id")
    public Long parentId;

    @Nullable
    @SerializedName("author")
    public UserDto author;

    @SerializedName("replies_count")
    public int repliesCount;

    @Nullable
    @SerializedName("replies")
    public List<CommentDto> replies;
}
