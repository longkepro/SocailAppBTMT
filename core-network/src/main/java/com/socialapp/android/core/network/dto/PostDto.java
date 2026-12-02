package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class PostDto {

    @SerializedName("id")
    public long id;

    @Nullable
    @SerializedName("title")
    public String title;

    @Nullable
    @SerializedName("thumbnail_url")
    public String thumbnailUrl;

    @Nullable
    @SerializedName("content_html")
    public String contentHtml;

    @Nullable
    @SerializedName("category")
    public CategoryDto category;

    @Nullable
    @SerializedName("source_url")
    public String sourceUrl;

    @Nullable
    @SerializedName("source_name")
    public String sourceName;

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
    @SerializedName("author")
    public UserDto author;

    @SerializedName("comments_count")
    public int commentsCount;

    @SerializedName("vote_score")
    public int voteScore;

    @SerializedName("user_vote")
    public int userVote;

    @SerializedName("is_following_author")
    public boolean isFollowingAuthor;
}
