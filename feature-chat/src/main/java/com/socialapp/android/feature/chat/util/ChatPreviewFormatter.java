package com.socialapp.android.feature.chat.util;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.socialapp.android.core.model.ChatMessage;

import java.util.List;

/**
 * Pure-Java formatting and read-pointer helpers for chat conversations and rooms.
 */
public final class ChatPreviewFormatter {

    private ChatPreviewFormatter() {
    }

    @NonNull
    public static String formatLastMessagePreview(
            @Nullable ChatMessage lastMessage,
            long currentUserId
    ) {
        if (lastMessage == null) {
            return "";
        }
        boolean isOutgoing = lastMessage.getSenderId() == currentUserId && currentUserId > 0L;
        String content = lastMessage.getContent() != null ? lastMessage.getContent().trim() : "";
        String imageUrl = lastMessage.getImageUrl() != null ? lastMessage.getImageUrl().trim() : "";

        if (content.isEmpty() && !imageUrl.isEmpty()) {
            return isOutgoing ? "Bạn đã gửi một hình ảnh" : "Đã gửi một hình ảnh";
        }
        if (content.isEmpty()) {
            return "";
        }
        return isOutgoing ? "Bạn: " + content : content;
    }

    public static long findNewestIncomingMessageId(
            @Nullable List<ChatMessage> messages,
            long peerUserId,
            long lastMarkedId
    ) {
        if (messages == null || messages.isEmpty() || peerUserId <= 0L) {
            return 0L;
        }
        long newest = 0L;
        for (int i = messages.size() - 1; i >= 0; i--) {
            ChatMessage msg = messages.get(i);
            if (msg != null && msg.getSenderId() == peerUserId && msg.getId() > lastMarkedId) {
                if (msg.getId() > newest) {
                    newest = msg.getId();
                }
            }
        }
        return newest;
    }
}
