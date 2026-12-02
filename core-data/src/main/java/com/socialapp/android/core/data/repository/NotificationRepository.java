package com.socialapp.android.core.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.UserNotification;
import com.socialapp.android.core.network.api.NotificationApi;
import com.socialapp.android.core.network.mapper.DomainMappers;
import com.socialapp.android.core.realtime.PusherManager;
import com.socialapp.android.core.realtime.RealtimeEventListener;

public final class NotificationRepository implements RealtimeEventListener {

    private final NotificationApi notificationApi;
    private final MutableLiveData<UserNotification> incomingNotifications = new MutableLiveData<>();

    public NotificationRepository(
            @NonNull NotificationApi notificationApi,
            @NonNull PusherManager pusherManager
    ) {
        this.notificationApi = notificationApi;
        pusherManager.addListener(this);
    }

    @NonNull
    public LiveData<Result<PaginatedResult<UserNotification>>> fetchNotifications(int page) {
        return RepositoryHelper.enqueue(
                notificationApi.getNotifications(page),
                DomainMappers::toNotificationPage
        );
    }

    @NonNull
    public LiveData<Result<String>> markAllRead() {
        return RepositoryHelper.enqueue(
                notificationApi.markAllRead(),
                dto -> dto.status != null ? dto.status : "queued"
        );
    }

    @NonNull
    public LiveData<UserNotification> observeIncomingNotifications() {
        return incomingNotifications;
    }

    @Override
    public void onNotificationReceived(@NonNull UserNotification notification) {
        incomingNotifications.postValue(notification);
    }
}
