package com.socialapp.android.core.database.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;

@Entity(
        tableName = "posts_cache",
        primaryKeys = {"id", "feed_key"}
)
public class PostCacheEntity {

    @ColumnInfo(name = "id")
    public long id;

    @NonNull
    @ColumnInfo(name = "feed_key")
    public String feedKey = "";

    @ColumnInfo(name = "order_index")
    public int orderIndex;

    @NonNull
    @ColumnInfo(name = "title")
    public String title = "";

    @Nullable
    @ColumnInfo(name = "thumbnail_url")
    public String thumbnailUrl;

    @Nullable
    @ColumnInfo(name = "category_id")
    public Long categoryId;

    @Nullable
    @ColumnInfo(name = "category_name")
    public String categoryName;

    @Nullable
    @ColumnInfo(name = "source_name")
    public String sourceName;

    @Nullable
    @ColumnInfo(name = "source_url")
    public String sourceUrl;

    @Nullable
    @ColumnInfo(name = "author_id")
    public Long authorId;

    @Nullable
    @ColumnInfo(name = "author_name")
    public String authorName;

    @Nullable
    @ColumnInfo(name = "author_avatar")
    public String authorAvatar;

    @ColumnInfo(name = "comments_count")
    public int commentsCount;

    @ColumnInfo(name = "vote_score")
    public int voteScore;

    @ColumnInfo(name = "user_vote")
    public int userVote;

    @ColumnInfo(name = "following_author")
    public boolean followingAuthor;

    @Nullable
    @ColumnInfo(name = "created_at")
    public String createdAt;

    @ColumnInfo(name = "cached_at")
    public long cachedAt;
}
