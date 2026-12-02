package com.socialapp.android.core.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

public final class ChatMessage {

    public enum LocalStatus {
        SENDING,
        SENT,
        FAILED
    }

    private final long id;
    private final long senderId;
    private final long receiverId;
    @Nullable
    private final String senderName;
    @Nullable
    private final String content;
    @Nullable
    private final String imageUrl;
    @Nullable
    private final String createdAt;
    private final long createdAtMillis;
    @NonNull
    private final LocalStatus localStatus;

    public ChatMessage(
            long id,
            long senderId,
            long receiverId,
            @Nullable String senderName,
            @Nullable String content,
            @Nullable String imageUrl,
            @Nullable String createdAt,
            long createdAtMillis,
            @NonNull LocalStatus localStatus
    ) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.senderName = senderName;
        this.content = content;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
        this.createdAtMillis = createdAtMillis;
        this.localStatus = localStatus;
    }

    public long getId() {
        return id;
    }

    public long getSenderId() {
        return senderId;
    }

    public long getReceiverId() {
        return receiverId;
    }

    @Nullable
    public String getSenderName() {
        return senderName;
    }

    @Nullable
    public String getContent() {
        return content;
    }

    @Nullable
    public String getImageUrl() {
        return imageUrl;
    }

    @Nullable
    public String getCreatedAt() {
        return createdAt;
    }

    public long getCreatedAtMillis() {
        return createdAtMillis;
    }

    @NonNull
    public LocalStatus getLocalStatus() {
        return localStatus;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChatMessage)) return false;
        ChatMessage that = (ChatMessage) o;
        return id == that.id
                && senderId == that.senderId
                && receiverId == that.receiverId
                && createdAtMillis == that.createdAtMillis
                && Objects.equals(senderName, that.senderName)
                && Objects.equals(content, that.content)
                && Objects.equals(imageUrl, that.imageUrl)
                && Objects.equals(createdAt, that.createdAt)
                && localStatus == that.localStatus;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, senderId, receiverId, senderName, content, imageUrl, createdAt, createdAtMillis, localStatus);
    }
}
