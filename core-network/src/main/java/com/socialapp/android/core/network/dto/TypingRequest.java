package com.socialapp.android.core.network.dto;

import com.google.gson.annotations.SerializedName;

public class TypingRequest {

    @SerializedName("receiver_id")
    public final long receiverId;

    @SerializedName("typing")
    public final boolean typing;

    public TypingRequest(long receiverId, boolean typing) {
        this.receiverId = receiverId;
        this.typing = typing;
    }
}
