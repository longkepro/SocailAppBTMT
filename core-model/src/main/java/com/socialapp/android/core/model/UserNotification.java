package com.socialapp.android.core.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

public final class UserNotification {

    private final long id;
    @NonNull
    private final String type;
    @Nullable
    private final Long postId;
    @Nullable
    private final Long commentId;
    @Nullable
    private final String readAt;
    @Nullable
    private final String createdAt;
    @Nullable
    private final User sender;

    public UserNotification(
            long id,
            @NonNull String type,
            @Nullable Long postId,
            @Nullable Long commentId,
            @Nullable String readAt,
            @Nullable String createdAt,
            @Nullable User sender
    ) {
        this.id = id;
        this.type = type;
        this.postId = postId;
        this.commentId = commentId;
        this.readAt = readAt;
        this.createdAt = createdAt;
        this.sender = sender;
    }

    public long getId() {
        return id;
    }

    @NonNull
    public String getType() {
        return type;
    }

    @Nullable
    public Long getPostId() {
        return postId;
    }

    @Nullable
    public Long getCommentId() {
        return commentId;
    }

    @Nullable
    public String getReadAt() {
        return readAt;
    }

    @Nullable
    public String getCreatedAt() {
        return createdAt;
    }

    @Nullable
    public User getSender() {
        return sender;
    }

    public boolean isRead() {
        return readAt != null && !readAt.trim().isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserNotification)) return false;
        UserNotification that = (UserNotification) o;
        return id == that.id
                && Objects.equals(type, that.type)
                && Objects.equals(postId, that.postId)
                && Objects.equals(commentId, that.commentId)
                && Objects.equals(readAt, that.readAt)
                && Objects.equals(createdAt, that.createdAt)
                && Objects.equals(sender, that.sender);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, type, postId, commentId, readAt, createdAt, sender);
    }
}
