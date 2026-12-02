package com.socialapp.android.core.realtime.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class PusherEventDtos {

    public static class MessageSentEventDto {
        @SerializedName("SenderId")
        public long senderId;

        @Nullable
        @SerializedName("SenderName")
        public String senderName;

        @SerializedName("RecieverId")
        public long receiverId;

        @Nullable
        @SerializedName("MessageText")
        public String messageText;

        @SerializedName("MessageId")
        public long messageId;

        @Nullable
        @SerializedName("imageUrl")
        public String imageUrl;

        @Nullable
        @SerializedName("createAt")
        public String createdAt;
    }

    public static class ConversationChangeEventDto {
        @SerializedName("conversationId")
        public long conversationId;

        @SerializedName("senderId")
        public long senderId;

        @Nullable
        @SerializedName("SenderName")
        public String senderName;

        @Nullable
        @SerializedName("SenderAvatar")
        public String senderAvatar;

        @SerializedName("receiverId")
        public long receiverId;

        @SerializedName("lastMessageId")
        public long lastMessageId;

        @Nullable
        @SerializedName("lastMessageContent")
        public String lastMessageContent;

        @Nullable
        @SerializedName("lastReadId")
        public Long lastReadId;
    }

    public static class UserTypingEventDto {
        @SerializedName("sender_id")
        public long senderId;

        @Nullable
        @SerializedName("name")
        public String name;

        @SerializedName("typing")
        public boolean typing;
    }

    public static class EventSenderDto {
        @SerializedName("id")
        public long id;

        @Nullable
        @SerializedName("name")
        public String name;

        @Nullable
        @SerializedName("avatar")
        public String avatar;
    }

    public static class CommentSentEventDto {
        @SerializedName("id")
        public long id;

        @SerializedName("post_id")
        public long postId;

        @Nullable
        @SerializedName("parent_id")
        public Long parentId;

        @Nullable
        @SerializedName("content")
        public String content;

        @Nullable
        @SerializedName("created_at")
        public String createdAt;

        @Nullable
        @SerializedName("sender")
        public EventSenderDto sender;
    }

    public static class NotificationEventDto {
        @Nullable
        @SerializedName("id")
        public Long id;

        @Nullable
        @SerializedName("post_id")
        public Long postId;

        @Nullable
        @SerializedName("comment_id")
        public Long commentId;

        @Nullable
        @SerializedName("type")
        public String type;

        @Nullable
        @SerializedName("created_at")
        public String createdAt;

        @Nullable
        @SerializedName("sender")
        public EventSenderDto sender;
    }
}
