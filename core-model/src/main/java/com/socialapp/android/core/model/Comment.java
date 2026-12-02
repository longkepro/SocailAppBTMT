package com.socialapp.android.core.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Comment {

    private final long id;
    private final long postId;
    @Nullable
    private final Long parentId;
    @NonNull
    private final String content;
    @Nullable
    private final String createdAt;
    @Nullable
    private final String updatedAt;
    @Nullable
    private final User author;
    private final int repliesCount;
    @NonNull
    private final List<Comment> replies;

    public Comment(
            long id,
            long postId,
            @Nullable Long parentId,
            @NonNull String content,
            @Nullable String createdAt,
            @Nullable String updatedAt,
            @Nullable User author,
            int repliesCount,
            @Nullable List<Comment> replies
    ) {
        this.id = id;
        this.postId = postId;
        this.parentId = parentId;
        this.content = content;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.author = author;
        this.repliesCount = repliesCount;
        this.replies = replies == null ? Collections.emptyList() : Collections.unmodifiableList(replies);
    }

    public long getId() {
        return id;
    }

    public long getPostId() {
        return postId;
    }

    @Nullable
    public Long getParentId() {
        return parentId;
    }

    @NonNull
    public String getContent() {
        return content;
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

    public int getRepliesCount() {
        return repliesCount;
    }

    @NonNull
    public List<Comment> getReplies() {
        return replies;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Comment)) return false;
        Comment comment = (Comment) o;
        return id == comment.id
                && postId == comment.postId
                && repliesCount == comment.repliesCount
                && Objects.equals(parentId, comment.parentId)
                && Objects.equals(content, comment.content)
                && Objects.equals(createdAt, comment.createdAt)
                && Objects.equals(updatedAt, comment.updatedAt)
                && Objects.equals(author, comment.author)
                && Objects.equals(replies, comment.replies);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, postId, parentId, content, createdAt, updatedAt, author, repliesCount, replies);
    }
}
