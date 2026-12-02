package com.socialapp.android.feature.notification.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.NotificationRepository;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.UserNotification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class NotificationViewModel extends ViewModel {

    private final NotificationRepository notificationRepository;
    private final AuthRepository authRepository;

    private final MutableLiveData<List<UserNotification>> notificationsLiveData =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<Integer> unreadCountLiveData = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> refreshingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> loadingMoreLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    private final List<UserNotification> currentItems = new ArrayList<>();
    private final Set<Long> seenIds = new HashSet<>();
    private int currentPage = 1;
    private boolean hasMore = true;
    private boolean isFetching = false;
    private final Observer<UserNotification> incomingObserver;

    public NotificationViewModel(
            @NonNull NotificationRepository notificationRepository,
            @NonNull AuthRepository authRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.authRepository = authRepository;
        this.incomingObserver = incoming -> {
            if (incoming == null || !this.authRepository.isLoggedIn()) {
                return;
            }
            if (seenIds.add(incoming.getId())) {
                currentItems.add(0, incoming);
                notificationsLiveData.setValue(new ArrayList<>(currentItems));
                Integer currUnread = unreadCountLiveData.getValue();
                unreadCountLiveData.setValue((currUnread != null ? currUnread : 0) + 1);
            }
        };
        notificationRepository.observeIncomingNotifications().observeForever(incomingObserver);

        if (authRepository.isLoggedIn()) {
            refresh();
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        notificationRepository.observeIncomingNotifications().removeObserver(incomingObserver);
    }

    @NonNull
    public LiveData<List<UserNotification>> getNotifications() {
        return notificationsLiveData;
    }

    @NonNull
    public LiveData<Integer> getUnreadCount() {
        return unreadCountLiveData;
    }

    @NonNull
    public LiveData<Boolean> getRefreshing() {
        return refreshingLiveData;
    }

    @NonNull
    public LiveData<Boolean> getLoadingMore() {
        return loadingMoreLiveData;
    }

    @NonNull
    public LiveData<String> getError() {
        return errorLiveData;
    }

    public boolean isLoggedIn() {
        return authRepository.isLoggedIn();
    }

    public void refresh() {
        if (!authRepository.isLoggedIn()) {
            return;
        }
        currentPage = 1;
        hasMore = true;
        errorLiveData.setValue(null);
        refreshingLiveData.setValue(true);
        fetchPage(1);
    }

    public void loadNextPage() {
        if (!authRepository.isLoggedIn() || isFetching || !hasMore) {
            return;
        }
        loadingMoreLiveData.setValue(true);
        fetchPage(currentPage + 1);
    }

    public void markAllRead() {
        if (!authRepository.isLoggedIn() || currentItems.isEmpty()) {
            return;
        }
        List<UserNotification> marked = new ArrayList<>(currentItems.size());
        for (UserNotification item : currentItems) {
            marked.add(new UserNotification(
                    item.getId(),
                    item.getType(),
                    item.getPostId(),
                    item.getCommentId(),
                    item.isRead() ? item.getReadAt() : "read",
                    item.getCreatedAt(),
                    item.getSender()
            ));
        }
        currentItems.clear();
        currentItems.addAll(marked);
        notificationsLiveData.setValue(new ArrayList<>(currentItems));
        unreadCountLiveData.setValue(0);

        observeOnce(notificationRepository.markAllRead(), result -> {
            if (result.isError() && result.getMessage() != null) {
                errorLiveData.setValue(result.getMessage());
            }
        });
    }

    private void fetchPage(int page) {
        isFetching = true;
        observeOnce(notificationRepository.fetchNotifications(page), result -> {
            isFetching = false;
            refreshingLiveData.setValue(false);
            loadingMoreLiveData.setValue(false);

            if (result.isSuccess() && result.getData() != null) {
                PaginatedResult<UserNotification> pageData = result.getData();
                currentPage = pageData.getMeta().getCurrentPage();
                hasMore = pageData.getMeta().hasMore();
                unreadCountLiveData.setValue(pageData.getUnreadCount());

                if (page == 1) {
                    currentItems.clear();
                    seenIds.clear();
                }
                for (UserNotification n : pageData.getItems()) {
                    if (seenIds.add(n.getId())) {
                        currentItems.add(n);
                    }
                }
                notificationsLiveData.setValue(new ArrayList<>(currentItems));
            } else if (result.isError() && result.getMessage() != null) {
                errorLiveData.setValue(result.getMessage());
            }
        });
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
