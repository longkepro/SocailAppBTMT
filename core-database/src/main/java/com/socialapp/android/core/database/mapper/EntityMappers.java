package com.socialapp.android.core.database.mapper;

import androidx.annotation.NonNull;

import com.socialapp.android.core.common.DateTimeUtils;
import com.socialapp.android.core.database.entity.ConversationEntity;
import com.socialapp.android.core.database.entity.MessageEntity;
import com.socialapp.android.core.database.entity.PostCacheEntity;
import com.socialapp.android.core.model.Category;
import com.socialapp.android.core.model.ChatMessage;
import com.socialapp.android.core.model.Conversation;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Bidirectional mapping between Room entities and core-model domain objects.
 */
public final class EntityMappers {

    private EntityMappers() {
    }

    @NonNull
    public static PostCacheEntity toPostEntity(
            @NonNull Post post,
            @NonNull String feedKey,
            int orderIndex,
            long cachedAt
    ) {
        PostCacheEntity entity = new PostCacheEntity();
        entity.id = post.getId();
        entity.feedKey = feedKey;
        entity.orderIndex = orderIndex;
        entity.title = post.getTitle();
        entity.thumbnailUrl = post.getThumbnailUrl();
        if (post.getCategory() != null) {
            entity.categoryId = post.getCategory().getId();
            entity.categoryName = post.getCategory().getName();
        }
        entity.sourceName = post.getSourceName();
        entity.sourceUrl = post.getSourceUrl();
        if (post.getAuthor() != null) {
            entity.authorId = post.getAuthor().getId();
            entity.authorName = post.getAuthor().getName();
            entity.authorAvatar = post.getAuthor().getAvatarUrl();
        }
        entity.commentsCount = post.getCommentsCount();
        entity.voteScore = post.getVoteScore();
        entity.userVote = post.getUserVote();
        entity.followingAuthor = post.isFollowingAuthor();
        entity.createdAt = post.getCreatedAt();
        entity.cachedAt = cachedAt;
        return entity;
    }

    @NonNull
    public static Post toPost(@NonNull PostCacheEntity entity) {
        Category category = entity.categoryId != null
                ? new Category(
                        entity.categoryId,
                        entity.categoryName != null ? entity.categoryName : "",
                        null,
                        null
                )
                : null;
        User author = entity.authorId != null
                ? new User(
                        entity.authorId,
                        entity.authorName != null ? entity.authorName : "",
                        null,
                        entity.authorAvatar,
                        null,
                        null,
                        false,
                        null,
                        null
                )
                : null;
        return new Post(
                entity.id,
                entity.title,
                entity.thumbnailUrl,
                null,
                category,
                entity.sourceUrl,
                entity.sourceName,
                entity.createdAt,
                null,
                author,
                entity.commentsCount,
                entity.voteScore,
                entity.userVote,
                entity.followingAuthor
        );
    }

    @NonNull
    public static List<Post> toPostList(@NonNull List<PostCacheEntity> entities) {
        List<Post> result = new ArrayList<>(entities.size());
        for (PostCacheEntity entity : entities) {
            result.add(toPost(entity));
        }
        return result;
    }

    @NonNull
    public static ConversationEntity toConversationEntity(@NonNull Conversation conversation) {
        ConversationEntity entity = new ConversationEntity();
        entity.id = conversation.getId();
        entity.otherUserId = conversation.getOtherUser().getId();
        entity.otherUserName = conversation.getOtherUser().getName();
        entity.otherUserAvatar = conversation.getOtherUser().getAvatarUrl();
        entity.lastReadMessageId = conversation.getLastReadMessageId();

        ChatMessage last = conversation.getLastMessage();
        if (last != null) {
            entity.lastMessageId = last.getId();
            entity.lastMessageSenderId = last.getSenderId();
            entity.lastMessageReceiverId = last.getReceiverId();
            entity.lastMessageContent = last.getContent();
            entity.lastMessageImageUrl = last.getImageUrl();
            entity.lastMessageCreatedAt = last.getCreatedAt();
        }
        return entity;
    }

    @NonNull
    public static Conversation toConversation(
            @NonNull ConversationEntity entity,
            @NonNull Set<Long> onlineUserIds
    ) {
        User otherUser = new User(
                entity.otherUserId,
                entity.otherUserName,
                null,
                entity.otherUserAvatar,
                null,
                null,
                false,
                null,
                null
        );
        ChatMessage lastMessage = null;
        if (entity.lastMessageId != null) {
            long millis = DateTimeUtils.parseToEpochMillis(entity.lastMessageCreatedAt);
            lastMessage = new ChatMessage(
                    entity.lastMessageId,
                    entity.lastMessageSenderId != null ? entity.lastMessageSenderId : 0L,
                    entity.lastMessageReceiverId != null ? entity.lastMessageReceiverId : 0L,
                    null,
                    entity.lastMessageContent,
                    entity.lastMessageImageUrl,
                    entity.lastMessageCreatedAt,
                    millis,
                    ChatMessage.LocalStatus.SENT
            );
        }
        return new Conversation(
                entity.id,
                otherUser,
                lastMessage,
                entity.lastReadMessageId,
                onlineUserIds.contains(entity.otherUserId)
        );
    }

    @NonNull
    public static MessageEntity toMessageEntity(@NonNull ChatMessage msg, long peerUserId) {
        MessageEntity entity = new MessageEntity();
        entity.id = msg.getId();
        entity.peerUserId = peerUserId;
        entity.senderId = msg.getSenderId();
        entity.receiverId = msg.getReceiverId();
        entity.senderName = msg.getSenderName();
        entity.content = msg.getContent();
        entity.imageUrl = msg.getImageUrl();
        entity.createdAt = msg.getCreatedAt();
        entity.createdAtMillis = msg.getCreatedAtMillis() > 0L
                ? msg.getCreatedAtMillis()
                : DateTimeUtils.parseToEpochMillis(msg.getCreatedAt());
        entity.localStatus = msg.getLocalStatus().name();
        return entity;
    }

    @NonNull
    public static ChatMessage toChatMessage(@NonNull MessageEntity entity) {
        ChatMessage.LocalStatus status;
        try {
            status = ChatMessage.LocalStatus.valueOf(entity.localStatus);
        } catch (IllegalArgumentException e) {
            status = ChatMessage.LocalStatus.SENT;
        }
        return new ChatMessage(
                entity.id,
                entity.senderId,
                entity.receiverId,
                entity.senderName,
                entity.content,
                entity.imageUrl,
                entity.createdAt,
                entity.createdAtMillis,
                status
        );
    }

    @NonNull
    public static List<ChatMessage> toChatMessageList(@NonNull List<MessageEntity> entities) {
        List<ChatMessage> result = new ArrayList<>(entities.size());
        for (MessageEntity entity : entities) {
            result.add(toChatMessage(entity));
        }
        return result;
    }
}
