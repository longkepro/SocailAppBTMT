package com.socialapp.android.core.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

public final class Post {

    private final long id;
    @NonNull
    private final String title;
    @Nullable
    private final String thumbnailUrl;
    @Nullable
    private final String contentHtml;
    @Nullable
    private final Category category;
    @Nullable
    private final String sourceUrl;
    @Nullable
    private final String sourceName;
    @Nullable
    private final String createdAt;
    @Nullable
    private final String updatedAt;
    @Nullable
    private final User author;
    private final int commentsCount;
    private final int voteScore;
    private final int userVote;
    private final boolean followingAuthor;

    public Post(
            long id,
            @NonNull String title,
            @Nullable String thumbnailUrl,
            @Nullable String contentHtml,
            @Nullable Category category,
            @Nullable String sourceUrl,
            @Nullable String sourceName,
            @Nullable String createdAt,
            @Nullable String updatedAt,
            @Nullable User author,
            int commentsCount,
            int voteScore,
            int userVote,
            boolean followingAuthor
    ) {
        this.id = id;
        this.title = title;
        this.thumbnailUrl = thumbnailUrl;
        this.contentHtml = contentHtml;
        this.category = category;
        this.sourceUrl = sourceUrl;
        this.sourceName = sourceName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.author = author;
        this.commentsCount = commentsCount;
        this.voteScore = voteScore;
        this.userVote = userVote;
        this.followingAuthor = followingAuthor;
    }

    public long getId() {
        return id;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    @Nullable
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    @Nullable
    public String getContentHtml() {
        return contentHtml;
    }

    @Nullable
    public Category getCategory() {
        return category;
    }

    @Nullable
    public String getSourceUrl() {
        return sourceUrl;
    }

    @Nullable
    public String getSourceName() {
        return sourceName;
    }

    @Nullable
    public String getCreatedAt() {
        return createdAt;
    }

    @Nullable
    public String getUpdatedAt() {
        return updatedAt;
    }

    @Nullable
    public User getAuthor() {
        return author;
    }

    public int getCommentsCount() {
        return commentsCount;
    }

    public int getVoteScore() {
        return voteScore;
    }

    public int getUserVote() {
        return userVote;
    }

    public boolean isFollowingAuthor() {
        return followingAuthor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Post)) return false;
        Post post = (Post) o;
        return id == post.id
                && commentsCount == post.commentsCount
                && voteScore == post.voteScore
                && userVote == post.userVote
                && followingAuthor == post.followingAuthor
                && Objects.equals(title, post.title)
                && Objects.equals(thumbnailUrl, post.thumbnailUrl)
                && Objects.equals(contentHtml, post.contentHtml)
                && Objects.equals(category, post.category)
                && Objects.equals(sourceUrl, post.sourceUrl)
                && Objects.equals(sourceName, post.sourceName)
                && Objects.equals(createdAt, post.createdAt)
                && Objects.equals(updatedAt, post.updatedAt)
                && Objects.equals(author, post.author);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, thumbnailUrl, contentHtml, category, sourceUrl, sourceName,
                createdAt, updatedAt, author, commentsCount, voteScore, userVote, followingAuthor);
    }
}
