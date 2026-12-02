package com.socialapp.android.core.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.socialapp.android.core.model.Conversation;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.model.UserNotification;
import com.socialapp.android.core.network.dto.ConversationDto;
import com.socialapp.android.core.network.dto.NotificationPaginatedResponseDto;
import com.socialapp.android.core.network.dto.PaginatedResponseDto;
import com.socialapp.android.core.network.dto.PostDto;
import com.socialapp.android.core.network.mapper.DomainMappers;

import org.junit.Test;

import java.lang.reflect.Type;

public class DomainMappersTest {

    private final Gson gson = new Gson();

    @Test
    public void mapsPostPaginatedResponseWithOptionalFieldsMissing() {
        String json = "{"
                + "\"data\":[{"
                + "\"id\":12,"
                + "\"title\":\"Tin mới\","
                + "\"thumbnail_url\":null,"
                + "\"category\":{\"id\":3,\"name\":\"Công nghệ\",\"slug\":\"cong-nghe\"},"
                + "\"author\":{\"id\":5,\"name\":\"Long\",\"avatar\":\"https://cdn.test/a.jpg\"},"
                + "\"comments_count\":4,"
                + "\"vote_score\":9,"
                + "\"user_vote\":1,"
                + "\"is_following_author\":true"
                + "}],"
                + "\"meta\":{\"current_page\":1,\"per_page\":10,\"total\":25,\"last_page\":3}"
                + "}";

        Type type = new TypeToken<PaginatedResponseDto<PostDto>>() {}.getType();
        PaginatedResponseDto<PostDto> dto = gson.fromJson(json, type);
        PaginatedResult<Post> result = DomainMappers.toPaginatedResult(dto, DomainMappers::toPost);

        assertEquals(1, result.getItems().size());
        Post post = result.getItems().get(0);
        assertEquals(12L, post.getId());
        assertEquals("Tin mới", post.getTitle());
        assertNull(post.getContentHtml());
        assertNotNull(post.getCategory());
        assertEquals("Công nghệ", post.getCategory().getName());
        assertTrue(post.isFollowingAuthor());
        assertTrue(result.getMeta().hasMore());
        assertEquals(3, result.getMeta().getLastPage());
    }

    @Test
    public void mapsConversationListAndUnreadCalculation() {
        String json = "{"
                + "\"data\":[{"
                + "\"conversation_id\":9,"
                + "\"user\":{\"id\":2,\"name\":\"Lan\",\"avatar\":null},"
                + "\"last_message\":{\"id\":50,\"sender_id\":2,\"receiver_id\":1,\"content\":\"Hi\",\"image_url\":null,\"created_at\":\"2026-12-02T08:00:00.000000Z\"},"
                + "\"last_read_message_id\":40"
                + "}],"
                + "\"meta\":{\"current_page\":1,\"per_page\":20,\"total\":1,\"last_page\":1,\"has_more\":false}"
                + "}";

        Type type = new TypeToken<PaginatedResponseDto<ConversationDto>>() {}.getType();
        PaginatedResponseDto<ConversationDto> dto = gson.fromJson(json, type);
        PaginatedResult<Conversation> result = DomainMappers.toPaginatedResult(dto, DomainMappers::toConversation);

        assertEquals(1, result.getItems().size());
        Conversation conv = result.getItems().get(0);
        assertEquals(9L, conv.getId());
        assertEquals("Lan", conv.getOtherUser().getName());
        assertTrue(conv.hasUnread(1L));
        assertFalse(conv.hasUnread(2L));
        assertFalse(result.getMeta().hasMore());
    }

    @Test
    public void mapsNotificationPaginationAndUnreadCount() {
        String json = "{"
                + "\"current_page\":1,"
                + "\"last_page\":2,"
                + "\"per_page\":20,"
                + "\"total\":22,"
                + "\"unread_count\":5,"
                + "\"data\":[{"
                + "\"id\":101,"
                + "\"user_id\":1,"
                + "\"notification_id\":99,"
                + "\"sender_id\":4,"
                + "\"post_id\":12,"
                + "\"comment_id\":null,"
                + "\"type\":\"vote\","
                + "\"read_at\":null,"
                + "\"created_at\":\"2026-12-02T08:00:00.000000Z\","
                + "\"sender\":{\"id\":4,\"name\":\"Minh\",\"avatar\":null}"
                + "}]}";

        NotificationPaginatedResponseDto dto = gson.fromJson(json, NotificationPaginatedResponseDto.class);
        PaginatedResult<UserNotification> page = DomainMappers.toNotificationPage(dto);

        assertEquals(5, page.getUnreadCount());
        assertTrue(page.getMeta().hasMore());
        assertEquals(1, page.getItems().size());
        assertFalse(page.getItems().get(0).isRead());
        assertEquals("vote", page.getItems().get(0).getType());
    }
}
