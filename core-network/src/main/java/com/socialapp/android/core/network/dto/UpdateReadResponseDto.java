package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class UpdateReadResponseDto {

    @Nullable
    @SerializedName("message")
    public String message;

    @Nullable
    @SerializedName("conversation_id")
    public Long conversationId;

    @Nullable
    @SerializedName("last_read_message_id")
    public Long lastReadMessageId;
}
