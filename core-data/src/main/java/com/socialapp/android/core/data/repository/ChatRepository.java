package com.socialapp.android.core.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.socialapp.android.core.common.AppExecutors;
import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.database.AppDatabase;
import com.socialapp.android.core.database.entity.ConversationEntity;
import com.socialapp.android.core.database.entity.MessageEntity;
import com.socialapp.android.core.database.mapper.EntityMappers;
import com.socialapp.android.core.model.ChatMessage;
import com.socialapp.android.core.model.Conversation;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.TypingEvent;
import com.socialapp.android.core.network.api.ChatApi;
import com.socialapp.android.core.network.dto.ConversationDto;
import com.socialapp.android.core.network.dto.MessageDto;
import com.socialapp.android.core.network.dto.PaginatedResponseDto;
import com.socialapp.android.core.network.dto.SendMessageRequest;
import com.socialapp.android.core.network.dto.TypingRequest;
import com.socialapp.android.core.network.dto.UpdateReadMessageRequest;
import com.socialapp.android.core.network.dto.UpdateReadResponseDto;
import com.socialapp.android.core.network.error.ApiErrorParser;
import com.socialapp.android.core.network.mapper.DomainMappers;
import com.socialapp.android.core.network.storage.TokenManager;
import com.socialapp.android.core.realtime.ConversationChangeEvent;
import com.socialapp.android.core.realtime.PusherManager;
import com.socialapp.android.core.realtime.RealtimeEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class ChatRepository implements RealtimeEventListener {

    private final ChatApi chatApi;
    private final AppDatabase database;
    private final TokenManager tokenManager;
    private final AppExecutors executors;

    private final MutableLiveData<Set<Long>> onlineUsersLiveData = new MutableLiveData<>(Collections.emptySet());
    private final MutableLiveData<TypingEvent> typingEventsLiveData = new MutableLiveData<>();

    public ChatRepository(
            @NonNull ChatApi chatApi,
            @NonNull AppDatabase database,
            @NonNull TokenManager tokenManager,
            @NonNull PusherManager pusherManager,
            @NonNull AppExecutors executors
    ) {
        this.chatApi = chatApi;
        this.database = database;
        this.tokenManager = tokenManager;
        this.executors = executors;
        pusherManager.addListener(this);
    }

    @NonNull
    public LiveData<List<Conversation>> observeConversations() {
        MediatorLiveData<List<Conversation>> combined = new MediatorLiveData<>();
        LiveData<List<ConversationEntity>> dbSource = database.conversationDao().observeAll();

        Runnable rebuild = () -> {
            List<ConversationEntity> entities = dbSource.getValue();
            Set<Long> onlineIds = onlineUsersLiveData.getValue();
            if (entities == null) {
                combined.setValue(Collections.emptyList());
                return;
            }
            Set<Long> safeOnline = onlineIds != null ? onlineIds : Collections.emptySet();
            List<Conversation> list = new ArrayList<>(entities.size());
            for (ConversationEntity entity : entities) {
                list.add(EntityMappers.toConversation(entity, safeOnline));
            }
            combined.setValue(list);
        };

        combined.addSource(dbSource, entities -> rebuild.run());
        combined.addSource(onlineUsersLiveData, ids -> rebuild.run());
        return combined;
    }

    @NonNull
    public LiveData<Result<PaginatedResult<Conversation>>> refreshConversations(int page, int perPage) {
        MutableLiveData<Result<PaginatedResult<Conversation>>> liveData = new MutableLiveData<>(Result.loading(null));
        chatApi.getConversations(page, perPage).enqueue(new Callback<PaginatedResponseDto<ConversationDto>>() {
            @Override
            public void onResponse(
                    @NonNull Call<PaginatedResponseDto<ConversationDto>> call,
                    @NonNull Response<PaginatedResponseDto<ConversationDto>> response
            ) {
                if (response.isSuccessful() && response.body() != null) {
                    PaginatedResult<Conversation> result = DomainMappers.toPaginatedResult(
                            response.body(),
                            DomainMappers::toConversation
                    );
                    executors.diskIO().execute(() -> {
                        List<ConversationEntity> entities = new ArrayList<>(result.getItems().size());
                        for (Conversation conv : result.getItems()) {
                            entities.add(EntityMappers.toConversationEntity(conv));
                        }
                        database.conversationDao().upsertAll(entities);
                    });
                    liveData.postValue(Result.success(result));
                } else {
                    liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parse(response)));
                }
            }

            @Override
            public void onFailure(@NonNull Call<PaginatedResponseDto<ConversationDto>> call, @NonNull Throwable t) {
                liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parseThrowable(t)));
            }
        });
        return liveData;
    }

    @NonNull
    public LiveData<List<ChatMessage>> observeMessages(long peerUserId) {
        MediatorLiveData<List<ChatMessage>> result = new MediatorLiveData<>();
        LiveData<List<MessageEntity>> source = database.messageDao().observeByPeerUser(peerUserId);
        result.addSource(source, entities -> {
            if (entities == null) {
                result.setValue(Collections.emptyList());
            } else {
                result.setValue(EntityMappers.toChatMessageList(entities));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Result<PaginatedResult<ChatMessage>>> fetchMessagesPage(
            long peerUserId,
            int page,
            int perPage
    ) {
        MutableLiveData<Result<PaginatedResult<ChatMessage>>> liveData = new MutableLiveData<>(Result.loading(null));
        chatApi.getMessages(peerUserId, page, perPage).enqueue(new Callback<PaginatedResponseDto<MessageDto>>() {
            @Override
            public void onResponse(
                    @NonNull Call<PaginatedResponseDto<MessageDto>> call,
                    @NonNull Response<PaginatedResponseDto<MessageDto>> response
            ) {
                if (response.isSuccessful() && response.body() != null) {
                    PaginatedResult<ChatMessage> pageResult = DomainMappers.toPaginatedResult(
                            response.body(),
                            dto -> DomainMappers.toChatMessage(dto, null)
                    );
                    executors.diskIO().execute(() -> {
                        List<ChatMessage> items = pageResult.getItems();
                        if (!items.isEmpty()) {
                            List<MessageEntity> entities = new ArrayList<>(items.size());
                            for (ChatMessage msg : items) {
                                entities.add(EntityMappers.toMessageEntity(msg, peerUserId));
                            }
                            database.messageDao().upsertAll(entities);

                            if (page == 1) {
                                ChatMessage newest = items.get(items.size() - 1);
                                database.conversationDao().updateLastReadMessageId(peerUserId, newest.getId());
                            }
                        }
                    });
                    liveData.postValue(Result.success(pageResult));
                } else {
                    liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parse(response)));
                }
            }

            @Override
            public void onFailure(@NonNull Call<PaginatedResponseDto<MessageDto>> call, @NonNull Throwable t) {
                liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parseThrowable(t)));
            }
        });
        return liveData;
    }

    @NonNull
    public LiveData<Result<ChatMessage>> sendMessage(
            long receiverId,
            @Nullable String content,
            @Nullable String imageUrl
    ) {
        MutableLiveData<Result<ChatMessage>> liveData = new MutableLiveData<>(Result.loading(null));
        chatApi.sendMessage(new SendMessageRequest(receiverId, content, imageUrl))
                .enqueue(new Callback<MessageDto>() {
                    @Override
                    public void onResponse(@NonNull Call<MessageDto> call, @NonNull Response<MessageDto> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            ChatMessage msg = DomainMappers.toChatMessage(
                                    response.body(),
                                    tokenManager.getUserName()
                            );
                            executors.diskIO().execute(() -> {
                                database.messageDao().upsert(EntityMappers.toMessageEntity(msg, receiverId));
                                database.conversationDao().updateLastReadMessageId(receiverId, msg.getId());
                            });
                            liveData.postValue(Result.success(msg));
                        } else {
                            liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parse(response)));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<MessageDto> call, @NonNull Throwable t) {
                        liveData.postValue(RepositoryHelper.toErrorResult(ApiErrorParser.parseThrowable(t)));
                    }
                });
        return liveData;
    }

    @NonNull
    public LiveData<Result<Long>> markAsRead(long senderId, long lastMessageId) {
        executors.diskIO().execute(() -> database.conversationDao().updateLastReadMessageId(senderId, lastMessageId));
        return RepositoryHelper.enqueue(
                chatApi.updateReadMessage(new UpdateReadMessageRequest(senderId, lastMessageId)),
                (UpdateReadResponseDto dto) -> dto.lastReadMessageId != null ? dto.lastReadMessageId : lastMessageId
        );
    }

    public void sendTyping(long receiverId, boolean typing) {
        chatApi.sendTyping(new TypingRequest(receiverId, typing)).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
            }
        });
    }

    @NonNull
    public LiveData<TypingEvent> observeTypingEvents() {
        return typingEventsLiveData;
    }

    @NonNull
    public LiveData<Set<Long>> observeOnlineUsers() {
        return onlineUsersLiveData;
    }

    @Override
    public void onMessageSent(@NonNull ChatMessage message) {
        long myId = tokenManager.getUserId();
        if (myId <= 0L) {
            return;
        }
        long peerId = message.getSenderId() == myId ? message.getReceiverId() : message.getSenderId();
        executors.diskIO().execute(() -> database.messageDao().upsert(EntityMappers.toMessageEntity(message, peerId)));
    }

    @Override
    public void onConversationChanged(@NonNull ConversationChangeEvent event) {
        long myId = tokenManager.getUserId();
        if (myId <= 0L) {
            return;
        }
        long otherUserId = event.getSenderId() == myId ? event.getReceiverId() : event.getSenderId();
        executors.diskIO().execute(() -> {
            ConversationEntity existing = database.conversationDao().findByOtherUserId(otherUserId);
            if (existing != null) {
                existing.lastMessageId = event.getLastMessageId();
                existing.lastMessageSenderId = event.getSenderId();
                existing.lastMessageReceiverId = event.getReceiverId();
                existing.lastMessageContent = event.getLastMessageContent();
                if (event.getLastReadId() != null) {
                    if (existing.lastReadMessageId == null || event.getLastReadId() > existing.lastReadMessageId) {
                        existing.lastReadMessageId = event.getLastReadId();
                    }
                }
                database.conversationDao().upsert(existing);
            } else if (event.getSenderId() != myId) {
                ConversationEntity created = new ConversationEntity();
                created.id = event.getConversationId();
                created.otherUserId = event.getSenderId();
                created.otherUserName = event.getSenderName();
                created.otherUserAvatar = event.getSenderAvatar();
                created.lastMessageId = event.getLastMessageId();
                created.lastMessageSenderId = event.getSenderId();
                created.lastMessageReceiverId = event.getReceiverId();
                created.lastMessageContent = event.getLastMessageContent();
                created.lastReadMessageId = event.getLastReadId();
                database.conversationDao().upsert(created);
            }
        });
    }

    @Override
    public void onUserTyping(@NonNull TypingEvent typingEvent) {
        typingEventsLiveData.postValue(typingEvent);
    }

    @Override
    public void onOnlineUsersUpdated(@NonNull Set<Long> onlineUserIds) {
        onlineUsersLiveData.postValue(new HashSet<>(onlineUserIds));
    }
}
