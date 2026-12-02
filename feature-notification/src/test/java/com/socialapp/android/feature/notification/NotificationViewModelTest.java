package com.socialapp.android.feature.notification;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.NotificationRepository;
import com.socialapp.android.core.model.PageMeta;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.User;
import com.socialapp.android.core.model.UserNotification;
import com.socialapp.android.feature.notification.viewmodel.NotificationViewModel;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

public class NotificationViewModelTest {

    @Rule
    public final InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private NotificationRepository notificationRepository;
    private AuthRepository authRepository;
    private MutableLiveData<UserNotification> incomingLiveData;

    @Before
    public void setUp() {
        notificationRepository = mock(NotificationRepository.class);
        authRepository = mock(AuthRepository.class);
        incomingLiveData = new MutableLiveData<>();

        when(authRepository.isLoggedIn()).thenReturn(true);
        when(notificationRepository.observeIncomingNotifications()).thenReturn(incomingLiveData);
    }

    @Test
    public void incomingNotification_prependsAndIncrementsUnreadCount() {
        UserNotification existing = sampleNotification(1L, null);
        PaginatedResult<UserNotification> page = new PaginatedResult<>(
                Collections.singletonList(existing),
                new PageMeta(1, 20, 1, 1, false),
                1
        );
        when(notificationRepository.fetchNotifications(1))
                .thenReturn(new MutableLiveData<>(Result.success(page)));

        NotificationViewModel viewModel = new NotificationViewModel(notificationRepository, authRepository);

        UserNotification incoming = sampleNotification(2L, null);
        incomingLiveData.setValue(incoming);

        List<UserNotification> items = viewModel.getNotifications().getValue();
        assertNotNull(items);
        assertEquals(2, items.size());
        assertEquals(2L, items.get(0).getId());
        assertEquals(1L, items.get(1).getId());
        assertEquals(Integer.valueOf(2), viewModel.getUnreadCount().getValue());
    }

    @Test
    public void markAllRead_marksItemsReadAndResetsUnreadCount() {
        UserNotification existing = sampleNotification(1L, null);
        PaginatedResult<UserNotification> page = new PaginatedResult<>(
                Collections.singletonList(existing),
                new PageMeta(1, 20, 1, 1, false),
                1
        );
        when(notificationRepository.fetchNotifications(1))
                .thenReturn(new MutableLiveData<>(Result.success(page)));
        when(notificationRepository.markAllRead())
                .thenReturn(new MutableLiveData<>(Result.success("queued")));

        NotificationViewModel viewModel = new NotificationViewModel(notificationRepository, authRepository);
        viewModel.markAllRead();

        List<UserNotification> items = viewModel.getNotifications().getValue();
        assertNotNull(items);
        assertEquals(1, items.size());
        assertTrue(items.get(0).isRead());
        assertEquals(Integer.valueOf(0), viewModel.getUnreadCount().getValue());
        verify(notificationRepository).markAllRead();
    }

    private static UserNotification sampleNotification(long id, String readAt) {
        User sender = new User(2L, "Bob", "bob@example.com", null, null, "user", true, null, "2026-01-01T00:00:00Z");
        return new UserNotification(id, "comment", 10L, 20L, readAt, "2026-01-01T00:00:00Z", sender);
    }
}
