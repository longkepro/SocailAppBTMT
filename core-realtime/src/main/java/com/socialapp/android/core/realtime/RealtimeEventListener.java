package com.socialapp.android.core.realtime;

import androidx.annotation.NonNull;

import com.socialapp.android.core.model.ChatMessage;
import com.socialapp.android.core.model.Comment;
import com.socialapp.android.core.model.TypingEvent;
import com.socialapp.android.core.model.UserNotification;

import java.util.Set;

/**
 * Listener for Pusher real-time events. Callbacks execute on Pusher background threads.
 */
public interface RealtimeEventListener {

    default void onMessageSent(@NonNull ChatMessage message) {
    }

    default void onConversationChanged(@NonNull ConversationChangeEvent event) {
    }

    default void onUserTyping(@NonNull TypingEvent typingEvent) {
    }

    default void onNotificationReceived(@NonNull UserNotification notification) {
    }

    default void onCommentSent(@NonNull Comment comment) {
    }

    default void onOnlineUsersUpdated(@NonNull Set<Long> onlineUserIds) {
    }
}
