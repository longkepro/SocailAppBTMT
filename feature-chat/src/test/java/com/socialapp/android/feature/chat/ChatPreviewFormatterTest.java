package com.socialapp.android.feature.chat;

import static org.junit.Assert.assertEquals;

import com.socialapp.android.core.model.ChatMessage;
import com.socialapp.android.feature.chat.util.ChatPreviewFormatter;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ChatPreviewFormatterTest {

    @Test
    public void formatLastMessagePreview_handlesTextImageAndNull() {
        assertEquals("", ChatPreviewFormatter.formatLastMessagePreview(null, 1L));

        ChatMessage outgoingText = new ChatMessage(
                10L, 1L, 2L, "Long", "Chào bạn", null, null, 0L, ChatMessage.LocalStatus.SENT);
        assertEquals("Bạn: Chào bạn", ChatPreviewFormatter.formatLastMessagePreview(outgoingText, 1L));

        ChatMessage incomingText = new ChatMessage(
                11L, 2L, 1L, "Lan", "Hello", null, null, 0L, ChatMessage.LocalStatus.SENT);
        assertEquals("Hello", ChatPreviewFormatter.formatLastMessagePreview(incomingText, 1L));

        ChatMessage outgoingImage = new ChatMessage(
                12L, 1L, 2L, "Long", null, "https://cdn.test/img.jpg", null, 0L, ChatMessage.LocalStatus.SENT);
        assertEquals("Bạn đã gửi một hình ảnh", ChatPreviewFormatter.formatLastMessagePreview(outgoingImage, 1L));

        ChatMessage incomingImage = new ChatMessage(
                13L, 2L, 1L, "Lan", "  ", "https://cdn.test/img.jpg", null, 0L, ChatMessage.LocalStatus.SENT);
        assertEquals("Đã gửi một hình ảnh", ChatPreviewFormatter.formatLastMessagePreview(incomingImage, 1L));
    }

    @Test
    public void findNewestIncomingMessageId_isMonotonicAndFiltersOutgoing() {
        List<ChatMessage> messages = Arrays.asList(
                new ChatMessage(10L, 2L, 1L, "Lan", "Hi", null, null, 0L, ChatMessage.LocalStatus.SENT),
                new ChatMessage(11L, 1L, 2L, "Long", "Yo", null, null, 0L, ChatMessage.LocalStatus.SENT),
                new ChatMessage(15L, 2L, 1L, "Lan", "How are you", null, null, 0L, ChatMessage.LocalStatus.SENT),
                new ChatMessage(18L, 1L, 2L, "Long", "Good", null, null, 0L, ChatMessage.LocalStatus.SENT)
        );

        assertEquals(15L, ChatPreviewFormatter.findNewestIncomingMessageId(messages, 2L, 10L));
        assertEquals(0L, ChatPreviewFormatter.findNewestIncomingMessageId(messages, 2L, 15L));
        assertEquals(0L, ChatPreviewFormatter.findNewestIncomingMessageId(Collections.emptyList(), 2L, 0L));
    }
}
