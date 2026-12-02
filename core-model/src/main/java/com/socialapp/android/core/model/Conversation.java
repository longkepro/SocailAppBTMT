package com.socialapp.android.core.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

public final class Conversation {

    private final long id;
    @NonNull
    private final User otherUser;
    @Nullable
    private final ChatMessage lastMessage;
    @Nullable
    private final Long lastReadMessageId;
    private final boolean online;

    public Conversation(
            long id,
            @NonNull User otherUser,
            @Nullable ChatMessage lastMessage,
            @Nullable Long lastReadMessageId,
            boolean online
    ) {
        this.id = id;
        this.otherUser = otherUser;
        this.lastMessage = lastMessage;
        this.lastReadMessageId = lastReadMessageId;
        this.online = online;
    }

    public long getId() {
        return id;
    }

    @NonNull
    public User getOtherUser() {
        return otherUser;
    }

    @Nullable
    public ChatMessage getLastMessage() {
        return lastMessage;
    }

    @Nullable
    public Long getLastReadMessageId() {
        return lastReadMessageId;
    }

    public boolean isOnline() {
        return online;
    }

    public boolean hasUnread(long currentUserId) {
        if (lastMessage == null) {
            return false;
        }
        if (lastMessage.getSenderId() == currentUserId) {
            return false;
        }
        return lastReadMessageId == null || lastMessage.getId() > lastReadMessageId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Conversation)) return false;
        Conversation that = (Conversation) o;
        return id == that.id
                && online == that.online
                && Objects.equals(otherUser, that.otherUser)
                && Objects.equals(lastMessage, that.lastMessage)
                && Objects.equals(lastReadMessageId, that.lastReadMessageId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, otherUser, lastMessage, lastReadMessageId, online);
    }
}
