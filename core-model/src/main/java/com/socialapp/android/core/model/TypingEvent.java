package com.socialapp.android.core.model;

import androidx.annotation.NonNull;

public final class TypingEvent {

    private final long senderId;
    @NonNull
    private final String senderName;
    private final boolean typing;

    public TypingEvent(long senderId, @NonNull String senderName, boolean typing) {
        this.senderId = senderId;
        this.senderName = senderName;
        this.typing = typing;
    }

    public long getSenderId() {
        return senderId;
    }

    @NonNull
    public String getSenderName() {
        return senderName;
    }

    public boolean isTyping() {
        return typing;
    }
}
