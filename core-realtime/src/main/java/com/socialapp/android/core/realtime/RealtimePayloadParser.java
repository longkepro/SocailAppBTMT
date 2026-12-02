package com.socialapp.android.core.realtime;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.socialapp.android.core.common.DateTimeUtils;
import com.socialapp.android.core.model.ChatMessage;
import com.socialapp.android.core.model.Comment;
import com.socialapp.android.core.model.TypingEvent;
import com.socialapp.android.core.model.User;
import com.socialapp.android.core.model.UserNotification;
import com.socialapp.android.core.realtime.dto.PusherEventDtos;

import java.util.Collections;

/**
 * Pure-Java Gson parser turning Pusher raw JSON payloads into core-model objects.
 */
public final class RealtimePayloadParser {

    private final Gson gson;

    public RealtimePayloadParser(@NonNull Gson gson) {
        this.gson = gson;
    }

    @Nullable
    public ChatMessage parseMessageSent(@Nullable String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            PusherEventDtos.MessageSentEventDto dto =
                    gson.fromJson(json, PusherEventDtos.MessageSentEventDto.class);
            if (dto == null || dto.messageId <= 0L) {
                return null;
            }
            long millis = DateTimeUtils.parseToEpochMillis(dto.createdAt);
            if (millis <= 0L) {
                millis = System.currentTimeMillis();
            }
            return new ChatMessage(
                    dto.messageId,
                    dto.senderId,
                    dto.receiverId,
                    dto.senderName,
                    dto.messageText,
                    dto.imageUrl,
                    dto.createdAt,
                    millis,
                    ChatMessage.LocalStatus.SENT
            );
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Nullable
    public ConversationChangeEvent parseConversationChange(@Nullable String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            PusherEventDtos.ConversationChangeEventDto dto =
                    gson.fromJson(json, PusherEventDtos.ConversationChangeEventDto.class);
            if (dto == null || dto.conversationId <= 0L) {
                return null;
            }
            return new ConversationChangeEvent(
                    dto.conversationId,
                    dto.senderId,
                    dto.senderName != null ? dto.senderName : "",
                    dto.senderAvatar,
                    dto.receiverId,
                    dto.lastMessageId,
                    dto.lastMessageContent,
                    dto.lastReadId
            );
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Nullable
    public TypingEvent parseTyping(@Nullable String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            PusherEventDtos.UserTypingEventDto dto =
                    gson.fromJson(json, PusherEventDtos.UserTypingEventDto.class);
            if (dto == null || dto.senderId <= 0L) {
                return null;
            }
            return new TypingEvent(
                    dto.senderId,
                    dto.name != null ? dto.name : "",
                    dto.typing
            );
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Nullable
    public Comment parseCommentSent(@Nullable String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            PusherEventDtos.CommentSentEventDto dto =
                    gson.fromJson(json, PusherEventDtos.CommentSentEventDto.class);
            if (dto == null || dto.id <= 0L) {
                return null;
            }
            return new Comment(
                    dto.id,
                    dto.postId,
                    dto.parentId,
                    dto.content != null ? dto.content : "",
                    dto.createdAt,
                    dto.createdAt,
                    toSenderUser(dto.sender),
                    0,
                    Collections.emptyList()
            );
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Nullable
    public UserNotification parseNotification(@Nullable String json, @NonNull String fallbackType) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            PusherEventDtos.NotificationEventDto dto =
                    gson.fromJson(json, PusherEventDtos.NotificationEventDto.class);
            if (dto == null) {
                return null;
            }
            String type = dto.type != null && !dto.type.isEmpty() ? dto.type : fallbackType;
            long id = dto.id != null ? dto.id : System.currentTimeMillis();
            return new UserNotification(
                    id,
                    type,
                    dto.postId,
                    dto.commentId,
                    null,
                    dto.createdAt,
                    toSenderUser(dto.sender)
            );
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Nullable
    private static User toSenderUser(@Nullable PusherEventDtos.EventSenderDto sender) {
        if (sender == null) {
            return null;
        }
        return new User(
                sender.id,
                sender.name != null ? sender.name : "",
                null,
                sender.avatar,
                null,
                null,
                false,
                null,
                null
        );
    }
}
