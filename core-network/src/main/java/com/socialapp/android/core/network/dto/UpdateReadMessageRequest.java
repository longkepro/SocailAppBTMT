package com.socialapp.android.core.network.dto;

import com.google.gson.annotations.SerializedName;

public class UpdateReadMessageRequest {

    @SerializedName("senderId")
    public final long senderId;

    @SerializedName("lastMessageId")
    public final long lastMessageId;

    public UpdateReadMessageRequest(long senderId, long lastMessageId) {
        this.senderId = senderId;
        this.lastMessageId = lastMessageId;
    }
}
