package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class ConversationDto {

    @SerializedName("conversation_id")
    public long conversationId;

    @Nullable
    @SerializedName("user")
    public UserDto user;

    @Nullable
    @SerializedName("last_message")
    public MessageDto lastMessage;

    @Nullable
    @SerializedName("last_read_message_id")
    public Long lastReadMessageId;
}
