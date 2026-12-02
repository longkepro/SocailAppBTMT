package com.socialapp.android.core.network.mapper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.socialapp.android.core.common.DateTimeUtils;
import com.socialapp.android.core.model.Advertisement;
import com.socialapp.android.core.model.AuthSession;
import com.socialapp.android.core.model.Category;
import com.socialapp.android.core.model.ChatMessage;
import com.socialapp.android.core.model.Comment;
import com.socialapp.android.core.model.Conversation;
import com.socialapp.android.core.model.FollowResult;
import com.socialapp.android.core.model.PageMeta;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.model.User;
import com.socialapp.android.core.model.UserNotification;
import com.socialapp.android.core.model.UserProfile;
import com.socialapp.android.core.model.VoteResult;
import com.socialapp.android.core.network.dto.AdvertisementDto;
import com.socialapp.android.core.network.dto.AuthResponseDto;
import com.socialapp.android.core.network.dto.CategoryDto;
import com.socialapp.android.core.network.dto.CommentDto;
import com.socialapp.android.core.network.dto.ConversationDto;
import com.socialapp.android.core.network.dto.FollowResponseDto;
import com.socialapp.android.core.network.dto.MessageDto;
import com.socialapp.android.core.network.dto.NotificationDto;
import com.socialapp.android.core.network.dto.NotificationPaginatedResponseDto;
import com.socialapp.android.core.network.dto.PageMetaDto;
import com.socialapp.android.core.network.dto.PaginatedResponseDto;
import com.socialapp.android.core.network.dto.PostDto;
import com.socialapp.android.core.network.dto.ProfileDto;
import com.socialapp.android.core.network.dto.UserDto;
import com.socialapp.android.core.network.dto.VoteResponseDto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Null-safe pure-Java mappers converting network DTOs into clean core-model instances.
 */
public final class DomainMappers {

    private DomainMappers() {
    }

    @NonNull
    public static User toUser(@Nullable UserDto dto) {
        if (dto == null) {
            return new User(0L, "", null, null, null, null, false, null, null);
        }
        return new User(
                dto.id,
                dto.name != null ? dto.name : "",
                dto.email,
                dto.avatar,
                dto.coverPhotoUrl,
                dto.role,
                dto.emailVerifiedAt != null && !dto.emailVerifiedAt.trim().isEmpty(),
                dto.bannedUntil,
                dto.createdAt
        );
    }

    @Nullable
    public static AuthSession toAuthSession(@Nullable AuthResponseDto dto) {
        if (dto == null || dto.token == null || dto.token.trim().isEmpty() || dto.user == null) {
            return null;
        }
        return new AuthSession(toUser(dto.user), dto.token);
    }

    @NonNull
    public static UserProfile toUserProfile(@NonNull ProfileDto dto) {
        return new UserProfile(
                dto.id,
                dto.name != null ? dto.name : "",
                dto.avatar,
                dto.coverPhotoUrl,
                dto.role,
                dto.createdAt,
                dto.followersCount,
                dto.followingCount,
                dto.postsCount,
                dto.isFollowing
        );
    }

    @Nullable
    public static Category toCategory(@Nullable CategoryDto dto) {
        if (dto == null) {
            return null;
        }
        return new Category(
                dto.id,
                dto.name != null ? dto.name : "",
                dto.slug,
                dto.description
        );
    }

    @NonNull
    public static Advertisement toAdvertisement(@NonNull AdvertisementDto dto) {
        return new Advertisement(dto.id, dto.imageUrl, dto.linkUrl, dto.position);
    }

    @NonNull
    public static Post toPost(@NonNull PostDto dto) {
        return new Post(
                dto.id,
                dto.title != null ? dto.title : "",
                dto.thumbnailUrl,
                dto.contentHtml,
                toCategory(dto.category),
                dto.sourceUrl,
                dto.sourceName,
                dto.createdAt,
                dto.updatedAt,
                dto.author != null ? toUser(dto.author) : null,
                dto.commentsCount,
                dto.voteScore,
                dto.userVote,
                dto.isFollowingAuthor
        );
    }

    @NonNull
    public static Comment toComment(@NonNull CommentDto dto, long postId) {
        List<Comment> replies = Collections.emptyList();
        if (dto.replies != null && !dto.replies.isEmpty()) {
            replies = new ArrayList<>(dto.replies.size());
            for (CommentDto replyDto : dto.replies) {
                if (replyDto != null) {
                    replies.add(toComment(replyDto, postId));
                }
            }
        }
        return new Comment(
                dto.id,
                postId,
                dto.parentId,
                dto.content != null ? dto.content : "",
                dto.createdAt,
                dto.updatedAt,
                dto.author != null ? toUser(dto.author) : null,
                dto.repliesCount,
                replies
        );
    }

    @NonNull
    public static ChatMessage toChatMessage(@NonNull MessageDto dto, @Nullable String senderName) {
        long millis = DateTimeUtils.parseToEpochMillis(dto.createdAt);
        return new ChatMessage(
                dto.id,
                dto.senderId,
                dto.receiverId,
                senderName,
                dto.content,
                dto.imageUrl,
                dto.createdAt,
                millis,
                ChatMessage.LocalStatus.SENT
        );
    }

    @NonNull
    public static Conversation toConversation(@NonNull ConversationDto dto) {
        User otherUser = toUser(dto.user);
        ChatMessage lastMessage = dto.lastMessage != null
                ? toChatMessage(dto.lastMessage, null)
                : null;
        return new Conversation(
                dto.conversationId,
                otherUser,
                lastMessage,
                dto.lastReadMessageId,
                false
        );
    }

    @NonNull
    public static UserNotification toUserNotification(@NonNull NotificationDto dto) {
        return new UserNotification(
                dto.id,
                dto.type != null ? dto.type : "",
                dto.postId,
                dto.commentId,
                dto.readAt,
                dto.createdAt,
                dto.sender != null ? toUser(dto.sender) : null
        );
    }

    @NonNull
    public static PageMeta toPageMeta(@Nullable PageMetaDto dto) {
        if (dto == null) {
            return new PageMeta(1, 20, 0, 1, false);
        }
        boolean hasMore = dto.hasMore != null
                ? dto.hasMore
                : dto.currentPage < dto.lastPage;
        return new PageMeta(
                dto.currentPage,
                dto.perPage,
                dto.total,
                dto.lastPage,
                hasMore
        );
    }

    @NonNull
    public static <D, M> PaginatedResult<M> toPaginatedResult(
            @Nullable PaginatedResponseDto<D> response,
            @NonNull ItemMapper<D, M> itemMapper
    ) {
        if (response == null) {
            return new PaginatedResult<>(Collections.emptyList(), toPageMeta(null));
        }
        List<M> mapped = new ArrayList<>();
        if (response.data != null) {
            for (D dto : response.data) {
                if (dto != null) {
                    mapped.add(itemMapper.map(dto));
                }
            }
        }
        return new PaginatedResult<>(mapped, toPageMeta(response.meta));
    }

    @NonNull
    public static PaginatedResult<UserNotification> toNotificationPage(
            @Nullable NotificationPaginatedResponseDto response
    ) {
        if (response == null) {
            return new PaginatedResult<>(Collections.emptyList(), toPageMeta(null), 0);
        }
        List<UserNotification> mapped = new ArrayList<>();
        if (response.data != null) {
            for (NotificationDto dto : response.data) {
                if (dto != null) {
                    mapped.add(toUserNotification(dto));
                }
            }
        }
        PageMeta meta = new PageMeta(
                response.currentPage,
                response.perPage,
                response.total,
                response.lastPage,
                response.currentPage < response.lastPage
        );
        return new PaginatedResult<>(mapped, meta, response.unreadCount);
    }

    @NonNull
    public static VoteResult toVoteResult(@NonNull VoteResponseDto dto) {
        return new VoteResult(
                dto.voteScore,
                dto.userVote,
                dto.message != null ? dto.message : ""
        );
    }

    @NonNull
    public static FollowResult toFollowResult(@NonNull FollowResponseDto dto) {
        return new FollowResult(
                dto.isFollowing,
                dto.followersCount,
                dto.message != null ? dto.message : ""
        );
    }

    public interface ItemMapper<D, M> {
        @NonNull
        M map(@NonNull D dto);
    }
}
