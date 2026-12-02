package com.socialapp.android.core.realtime;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Clean parsed payload for BE's ConversationChange broadcast event.
 */
public final class ConversationChangeEvent {

    private final long conversationId;
    private final long senderId;
    @NonNull
    private final String senderName;
    @Nullable
    private final String senderAvatar;
    private final long receiverId;
    private final long lastMessageId;
    @Nullable
    private final String lastMessageContent;
    @Nullable
    private final Long lastReadId;

    public ConversationChangeEvent(
            long conversationId,
            long senderId,
            @NonNull String senderName,
            @Nullable String senderAvatar,
            long receiverId,
            long lastMessageId,
            @Nullable String lastMessageContent,
            @Nullable Long lastReadId
    ) {
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.senderAvatar = senderAvatar;
        this.receiverId = receiverId;
        this.lastMessageId = lastMessageId;
        this.lastMessageContent = lastMessageContent;
        this.lastReadId = lastReadId;
    }

    public long getConversationId() {
        return conversationId;
    }

    public long getSenderId() {
        return senderId;
    }

    @NonNull
    public String getSenderName() {
        return senderName;
    }

    @Nullable
    public String getSenderAvatar() {
        return senderAvatar;
    }

    public long getReceiverId() {
        return receiverId;
    }

    public long getLastMessageId() {
        return lastMessageId;
    }

    @Nullable
    public String getLastMessageContent() {
        return lastMessageContent;
    }

    @Nullable
    public Long getLastReadId() {
        return lastReadId;
    }
}
