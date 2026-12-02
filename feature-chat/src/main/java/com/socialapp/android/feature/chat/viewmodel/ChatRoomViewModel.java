package com.socialapp.android.feature.chat.viewmodel;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.socialapp.android.core.common.Debouncer;
import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.ChatRepository;
import com.socialapp.android.core.data.repository.UploadRepository;
import com.socialapp.android.core.model.ChatMessage;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.TypingEvent;
import com.socialapp.android.feature.chat.util.ChatPreviewFormatter;

import java.util.List;

public final class ChatRoomViewModel extends ViewModel {

    private static final int PAGE_SIZE = 20;
    private static final long TYPING_THROTTLE_MS = 4_000L;
    private static final long TYPING_INACTIVE_STOP_MS = 2_000L;
    private static final long PEER_TYPING_TIMEOUT_MS = 5_000L;

    private final long peerUserId;
    private final ChatRepository chatRepository;
    private final UploadRepository uploadRepository;
    private final AuthRepository authRepository;

    private final MediatorLiveData<Boolean> peerOnlineLiveData = new MediatorLiveData<>();
    private final MediatorLiveData<Boolean> peerTypingLiveData = new MediatorLiveData<>();
    private final MutableLiveData<Boolean> loadingHistoryLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> sendingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    private final Debouncer outgoingTypingDebouncer = new Debouncer();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable peerTypingResetRunnable = () -> peerTypingLiveData.setValue(false);

    private int currentPage = 1;
    private boolean hasMore = true;
    private boolean isFetchingHistory = false;
    private long lastMarkedReadId = 0L;
    private boolean sentTypingTrue = false;

    public ChatRoomViewModel(
            long peerUserId,
            @NonNull ChatRepository chatRepository,
            @NonNull UploadRepository uploadRepository,
            @NonNull AuthRepository authRepository
    ) {
        this.peerUserId = peerUserId;
        this.chatRepository = chatRepository;
        this.uploadRepository = uploadRepository;
        this.authRepository = authRepository;

        peerOnlineLiveData.setValue(false);
        peerTypingLiveData.setValue(false);

        peerOnlineLiveData.addSource(chatRepository.observeOnlineUsers(), onlineIds ->
                peerOnlineLiveData.setValue(onlineIds != null && onlineIds.contains(peerUserId)));

        peerTypingLiveData.addSource(chatRepository.observeTypingEvents(), event -> {
            if (event == null || event.getSenderId() != peerUserId) {
                return;
            }
            mainHandler.removeCallbacks(peerTypingResetRunnable);
            peerTypingLiveData.setValue(event.isTyping());
            if (event.isTyping()) {
                mainHandler.postDelayed(peerTypingResetRunnable, PEER_TYPING_TIMEOUT_MS);
            }
        });

        loadInitialMessages();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        mainHandler.removeCallbacks(peerTypingResetRunnable);
        stopTypingNow();
    }

    @NonNull
    public LiveData<List<ChatMessage>> observeMessages() {
        return chatRepository.observeMessages(peerUserId);
    }

    @NonNull
    public LiveData<Boolean> observePeerOnline() {
        return peerOnlineLiveData;
    }

    @NonNull
    public LiveData<Boolean> observePeerTyping() {
        return peerTypingLiveData;
    }

    @NonNull
    public LiveData<Boolean> getLoadingHistory() {
        return loadingHistoryLiveData;
    }

    @NonNull
    public LiveData<Boolean> getSending() {
        return sendingLiveData;
    }

    @NonNull
    public LiveData<String> getError() {
        return errorLiveData;
    }

    public long getCurrentUserId() {
        return authRepository.getCachedUserId();
    }

    public void loadInitialMessages() {
        currentPage = 1;
        hasMore = true;
        fetchPage(1);
    }

    public void loadOlderMessages() {
        if (isFetchingHistory || !hasMore) {
            return;
        }
        fetchPage(currentPage + 1);
    }

    private void fetchPage(int page) {
        isFetchingHistory = true;
        loadingHistoryLiveData.setValue(true);
        observeOnce(chatRepository.fetchMessagesPage(peerUserId, page, PAGE_SIZE), result -> {
            isFetchingHistory = false;
            loadingHistoryLiveData.setValue(false);
            if (result.isSuccess() && result.getData() != null) {
                PaginatedResult<ChatMessage> pageData = result.getData();
                currentPage = pageData.getMeta().getCurrentPage();
                hasMore = pageData.getMeta().hasMore();
            } else if (result.isError() && result.getMessage() != null) {
                errorLiveData.setValue(result.getMessage());
            }
        });
    }

    public void markIncomingReadIfNeeded(@Nullable List<ChatMessage> messages) {
        long newestIncoming = ChatPreviewFormatter.findNewestIncomingMessageId(
                messages, peerUserId, lastMarkedReadId);
        if (newestIncoming > 0L) {
            lastMarkedReadId = newestIncoming;
            observeOnce(chatRepository.markAsRead(peerUserId, newestIncoming), result -> {
                // Keep quiet on success; next incoming/fetch will retry if needed
            });
        }
    }

    public void sendMessage(
            @NonNull Context context,
            @Nullable String rawText,
            @Nullable Uri pendingImageUri,
            @NonNull Runnable onSentCleared
    ) {
        String text = rawText != null ? rawText.trim() : "";
        if (text.isEmpty() && pendingImageUri == null) {
            return;
        }
        if (Boolean.TRUE.equals(sendingLiveData.getValue())) {
            return;
        }

        stopTypingNow();
        sendingLiveData.setValue(true);

        if (pendingImageUri != null) {
            observeOnce(uploadRepository.uploadImage(context, pendingImageUri), uploadResult -> {
                if (uploadResult.isSuccess() && uploadResult.getData() != null) {
                    dispatchSendMessage(text.isEmpty() ? null : text, uploadResult.getData(), onSentCleared);
                } else {
                    sendingLiveData.setValue(false);
                    if (uploadResult.getMessage() != null) {
                        errorLiveData.setValue(uploadResult.getMessage());
                    }
                }
            });
        } else {
            dispatchSendMessage(text, null, onSentCleared);
        }
    }

    private void dispatchSendMessage(
            @Nullable String content,
            @Nullable String imageUrl,
            @NonNull Runnable onSentCleared
    ) {
        observeOnce(chatRepository.sendMessage(peerUserId, content, imageUrl), result -> {
            sendingLiveData.setValue(false);
            if (result.isSuccess()) {
                onSentCleared.run();
            } else if (result.isError() && result.getMessage() != null) {
                errorLiveData.setValue(result.getMessage());
            }
        });
    }

    public void onTypingActivity(boolean hasText) {
        if (!hasText) {
            stopTypingNow();
            return;
        }
        outgoingTypingDebouncer.throttle(() -> {
            sentTypingTrue = true;
            chatRepository.sendTyping(peerUserId, true);
        }, TYPING_THROTTLE_MS);

        outgoingTypingDebouncer.debounce(this::stopTypingNow, TYPING_INACTIVE_STOP_MS);
    }

    public void stopTypingNow() {
        outgoingTypingDebouncer.cancel();
        outgoingTypingDebouncer.resetThrottle();
        if (sentTypingTrue) {
            sentTypingTrue = false;
            chatRepository.sendTyping(peerUserId, false);
        }
    }

    private <T> void observeOnce(
            @NonNull LiveData<Result<T>> source,
            @NonNull ResultCallback<T> callback
    ) {
        source.observeForever(new Observer<Result<T>>() {
            @Override
            public void onChanged(Result<T> result) {
                if (result == null || result.isLoading()) {
                    return;
                }
                source.removeObserver(this);
                callback.onComplete(result);
            }
        });
    }

    private interface ResultCallback<T> {
        void onComplete(@NonNull Result<T> result);
    }
}
