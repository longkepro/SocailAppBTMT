package com.socialapp.android.core.realtime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.socialapp.android.core.model.ChatMessage;
import com.socialapp.android.core.model.TypingEvent;
import com.socialapp.android.core.model.UserNotification;

import org.junit.Test;

public class RealtimePayloadParserTest {

    private final RealtimePayloadParser parser = new RealtimePayloadParser(new Gson());

    @Test
    public void parseMessageSent_handlesExactLaravelFieldSpelling() {
        String json = "{"
                + "\"SenderId\":5,"
                + "\"SenderName\":\"Lan\","
                + "\"RecieverId\":1,"
                + "\"MessageText\":\"Hello!\","
                + "\"MessageId\":99,"
                + "\"imageUrl\":\"https://cdn.test/img.jpg\","
                + "\"createAt\":\"2026-12-02T08:15:00.000000Z\""
                + "}";

        ChatMessage msg = parser.parseMessageSent(json);
        assertNotNull(msg);
        assertEquals(99L, msg.getId());
        assertEquals(5L, msg.getSenderId());
        assertEquals(1L, msg.getReceiverId());
        assertEquals("Lan", msg.getSenderName());
        assertEquals("Hello!", msg.getContent());
        assertEquals("https://cdn.test/img.jpg", msg.getImageUrl());
        assertEquals(ChatMessage.LocalStatus.SENT, msg.getLocalStatus());
    }

    @Test
    public void parseConversationChange_handlesPascalAndCamelCaseMix() {
        String json = "{"
                + "\"conversationId\":7,"
                + "\"senderId\":5,"
                + "\"SenderName\":\"Lan\","
                + "\"SenderAvatar\":\"https://cdn.test/a.jpg\","
                + "\"receiverId\":1,"
                + "\"lastMessageId\":99,"
                + "\"lastMessageContent\":\"Hello!\","
                + "\"lastReadId\":90"
                + "}";

        ConversationChangeEvent event = parser.parseConversationChange(json);
        assertNotNull(event);
        assertEquals(7L, event.getConversationId());
        assertEquals(5L, event.getSenderId());
        assertEquals("Lan", event.getSenderName());
        assertEquals(99L, event.getLastMessageId());
        assertEquals(Long.valueOf(90L), event.getLastReadId());
    }

    @Test
    public void parseTypingAndNotification_parseGracefully() {
        TypingEvent typing = parser.parseTyping("{\"sender_id\":5,\"name\":\"Lan\",\"typing\":true}");
        assertNotNull(typing);
        assertTrue(typing.isTyping());
        assertEquals(5L, typing.getSenderId());

        UserNotification notif = parser.parseNotification(
                "{\"post_id\":12,\"type\":\"comment\",\"created_at\":\"2026-12-02 08:15:00\",\"sender\":{\"id\":5,\"name\":\"Lan\",\"avatar\":null}}",
                "App\\Events\\CommentNotification"
        );
        assertNotNull(notif);
        assertEquals("comment", notif.getType());
        assertEquals(Long.valueOf(12L), notif.getPostId());
        assertNotNull(notif.getSender());
        assertEquals("Lan", notif.getSender().getName());
    }
}
