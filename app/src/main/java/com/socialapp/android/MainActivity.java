package com.socialapp.android;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.badge.BadgeDrawable;
import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.ChatRepository;
import com.socialapp.android.core.data.repository.NotificationRepository;
import com.socialapp.android.core.model.Conversation;
import com.socialapp.android.core.network.storage.SessionEventBus;
import com.socialapp.android.core.ui.base.BaseActivity;
import com.socialapp.android.databinding.ActivityMainBinding;
import com.socialapp.android.feature.chat.ConversationListFragment;
import com.socialapp.android.feature.feed.FeedFragment;
import com.socialapp.android.feature.notification.NotificationFragment;
import com.socialapp.android.feature.profile.ProfileFragment;

/**
 * Main 4-tab application shell preserving fragment state and handling email verification, badges & 401 session expiry.
 */
public class MainActivity extends BaseActivity<ActivityMainBinding> implements SessionEventBus.SessionExpiredListener {

    private static final String STATE_ACTIVE_TAG = "state_active_tag";
    private static final String TAG_FEED = "tab_feed";
    private static final String TAG_CHAT = "tab_chat";
    private static final String TAG_NOTIFICATIONS = "tab_notifications";
    private static final String TAG_PROFILE = "tab_profile";

    private AuthRepository authRepository;
    private ChatRepository chatRepository;
    private NotificationRepository notificationRepository;
    private SessionEventBus sessionEventBus;
    private String activeTag = TAG_FEED;
    private int unreadNotificationCount = 0;
    private volatile boolean handlingSessionExpiry = false;

    @NonNull
    @Override
    protected ActivityMainBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityMainBinding.inflate(inflater);
    }

    @Override
    protected void onViewReady(@Nullable Bundle savedInstanceState) {
        RepositoryProvider provider = (RepositoryProvider) getApplication();
        authRepository = provider.getAuthRepository();
        chatRepository = provider.getChatRepository();
        notificationRepository = provider.getNotificationRepository();
        sessionEventBus = provider.getSessionEventBus();

        if (savedInstanceState != null) {
            activeTag = savedInstanceState.getString(STATE_ACTIVE_TAG, TAG_FEED);
        }

        setupTabs();
        setupVerifyBanner();
        observeUnreadChatBadge();
        observeUnreadNotificationBadge();
    }

    @Override
    protected void onStart() {
        super.onStart();
        sessionEventBus.addListener(this);
        updateVerifyBannerVisibility();
    }

    @Override
    protected void onStop() {
        super.onStop();
        sessionEventBus.removeListener(this);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_ACTIVE_TAG, activeTag);
    }

    private void setupTabs() {
        FragmentManager fm = getSupportFragmentManager();
        if (fm.findFragmentByTag(TAG_FEED) == null) {
            fm.beginTransaction()
                    .add(R.id.fragmentContainer, FeedFragment.newInstance(), TAG_FEED)
                    .add(R.id.fragmentContainer, ConversationListFragment.newInstance(), TAG_CHAT)
                    .add(R.id.fragmentContainer, NotificationFragment.newInstance(), TAG_NOTIFICATIONS)
                    .add(R.id.fragmentContainer, ProfileFragment.newInstance(), TAG_PROFILE)
                    .commitNow();
        }

        showTab(activeTag);
        getBinding().bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_feed) {
                showTab(TAG_FEED);
                return true;
            } else if (id == R.id.nav_chat) {
                showTab(TAG_CHAT);
                return true;
            } else if (id == R.id.nav_notifications) {
                showTab(TAG_NOTIFICATIONS);
                unreadNotificationCount = 0;
                updateNotificationBadge();
                return true;
            } else if (id == R.id.nav_profile) {
                showTab(TAG_PROFILE);
                return true;
            }
            return false;
        });
    }

    private void showTab(@NonNull String targetTag) {
        activeTag = targetTag;
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction tx = fm.beginTransaction();
        for (String tag : new String[]{TAG_FEED, TAG_CHAT, TAG_NOTIFICATIONS, TAG_PROFILE}) {
            Fragment fragment = fm.findFragmentByTag(tag);
            if (fragment != null) {
                if (tag.equals(targetTag)) {
                    tx.show(fragment);
                } else {
                    tx.hide(fragment);
                }
            }
        }
        tx.commit();
    }

    private void setupVerifyBanner() {
        getBinding().btnResendVerify.setOnClickListener(v -> {
            getBinding().btnResendVerify.setEnabled(false);
            authRepository.resendVerificationEmail().observe(this, result -> {
                if (result == null || result.isLoading()) {
                    return;
                }
                getBinding().btnResendVerify.setEnabled(true);
                if (result.isSuccess() && result.getData() != null) {
                    showSnackbar(result.getData());
                } else if (result.isError() && result.getMessage() != null) {
                    showSnackbar(result.getMessage());
                }
            });
        });

        getBinding().btnRecheckVerify.setOnClickListener(v -> {
            getBinding().btnRecheckVerify.setEnabled(false);
            authRepository.fetchCurrentUser().observe(this, result -> {
                if (result == null || result.isLoading()) {
                    return;
                }
                getBinding().btnRecheckVerify.setEnabled(true);
                updateVerifyBannerVisibility();
                if (result.isSuccess() && result.getData() != null) {
                    if (result.getData().isEmailVerified()) {
                        showSnackbar(getString(R.string.verify_email_done));
                    } else {
                        showSnackbar(getString(R.string.verify_email_still_pending));
                    }
                } else if (result.isError() && result.getMessage() != null) {
                    showSnackbar(result.getMessage());
                }
            });
        });
    }

    private void updateVerifyBannerVisibility() {
        boolean showBanner = authRepository.isLoggedIn() && !authRepository.isCachedEmailVerified();
        getBinding().bannerVerifyEmail.setVisibility(showBanner ? View.VISIBLE : View.GONE);
    }

    private void observeUnreadChatBadge() {
        if (!authRepository.isLoggedIn()) {
            return;
        }
        long currentUserId = authRepository.getCachedUserId();
        chatRepository.observeConversations().observe(this, conversations -> {
            if (conversations == null) {
                return;
            }
            int unreadCount = 0;
            for (Conversation conv : conversations) {
                if (conv.hasUnread(currentUserId)) {
                    unreadCount++;
                }
            }
            BadgeDrawable badge = getBinding().bottomNav.getOrCreateBadge(R.id.nav_chat);
            if (unreadCount > 0) {
                badge.setVisible(true);
                badge.setNumber(unreadCount);
            } else {
                badge.setVisible(false);
            }
        });
    }

    private void observeUnreadNotificationBadge() {
        if (!authRepository.isLoggedIn()) {
            return;
        }
        notificationRepository.fetchNotifications(1).observe(this, result -> {
            if (result != null && result.isSuccess() && result.getData() != null) {
                unreadNotificationCount = result.getData().getUnreadCount();
                updateNotificationBadge();
            }
        });

        notificationRepository.observeIncomingNotifications().observe(this, notif -> {
            if (notif != null && !TAG_NOTIFICATIONS.equals(activeTag)) {
                unreadNotificationCount++;
                updateNotificationBadge();
            }
        });
    }

    private void updateNotificationBadge() {
        BadgeDrawable badge = getBinding().bottomNav.getOrCreateBadge(R.id.nav_notifications);
        if (unreadNotificationCount > 0) {
            badge.setVisible(true);
            badge.setNumber(unreadNotificationCount);
        } else {
            badge.setVisible(false);
        }
    }

    @Override
    public void onSessionExpired() {
        if (handlingSessionExpiry) {
            return;
        }
        handlingSessionExpiry = true;
        runOnUiThread(() -> {
            authRepository.clearLocalSession();
            showToast(getString(R.string.session_expired_message));
            getNavigator().openLogin(this);
            finish();
        });
    }
}
