package com.socialapp.android.core.realtime;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.google.gson.Gson;
import com.pusher.client.Pusher;
import com.pusher.client.PusherOptions;
import com.pusher.client.channel.PresenceChannelEventListener;
import com.pusher.client.channel.PrivateChannelEventListener;
import com.pusher.client.channel.PusherEvent;
import com.pusher.client.connection.ConnectionEventListener;
import com.pusher.client.connection.ConnectionState;
import com.pusher.client.connection.ConnectionStateChange;
import com.socialapp.android.core.model.AppEnvironmentConfig;
import com.socialapp.android.core.model.ChatMessage;
import com.socialapp.android.core.model.Comment;
import com.socialapp.android.core.model.TypingEvent;
import com.socialapp.android.core.model.UserNotification;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Lifecycle-aware Pusher Channels manager handling private/presence subscriptions for Laravel Broadcasting.
 */
public final class PusherManager implements DefaultLifecycleObserver {

    private static final long BACKGROUND_DISCONNECT_DELAY_MS = 30_000L;

    private final AppEnvironmentConfig config;
    private final AuthTokenProvider tokenProvider;
    private final RealtimePayloadParser payloadParser;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Set<RealtimeEventListener> listeners = new CopyOnWriteArraySet<>();
    private final Set<Long> onlineUserIds = Collections.synchronizedSet(new HashSet<>());
    private final Set<String> subscribedChannels = new HashSet<>();

    @Nullable
    private Pusher pusher;
    private long activeUserId = 0L;
    private boolean appInForeground = true;

    private final Runnable delayedDisconnectRunnable = new Runnable() {
        @Override
        public void run() {
            if (!appInForeground) {
                disconnectInternal();
            }
        }
    };

    public PusherManager(
            @NonNull AppEnvironmentConfig config,
            @NonNull AuthTokenProvider tokenProvider
    ) {
        this.config = config;
        this.tokenProvider = tokenProvider;
        this.payloadParser = new RealtimePayloadParser(new Gson());
    }

    public void attachProcessLifecycle() {
        mainHandler.post(() -> ProcessLifecycleOwner.get().getLifecycle().addObserver(this));
    }

    public void addListener(@NonNull RealtimeEventListener listener) {
        listeners.add(listener);
        synchronized (onlineUserIds) {
            listener.onOnlineUsersUpdated(new HashSet<>(onlineUserIds));
        }
    }

    public void removeListener(@NonNull RealtimeEventListener listener) {
        listeners.remove(listener);
    }

    public boolean isConfigured() {
        return !config.getPusherAppKey().trim().isEmpty();
    }

    public synchronized void startSession(long userId) {
        if (!isConfigured() || userId <= 0L) {
            return;
        }
        mainHandler.removeCallbacks(delayedDisconnectRunnable);

        if (activeUserId == userId && pusher != null && !subscribedChannels.isEmpty()) {
            pusher.connect();
            return;
        }

        if (activeUserId != 0L && activeUserId != userId) {
            stopSession();
        }

        activeUserId = userId;
        ensureClientCreated();
        if (pusher != null) {
            pusher.connect(new ConnectionEventListener() {
                @Override
                public void onConnectionStateChange(ConnectionStateChange change) {
                    // Handled gracefully by Pusher client auto-reconnect
                }

                @Override
                public void onError(String message, String code, Exception e) {
                    // No-op: Pusher retries automatically; REST fallback stays available
                }
            }, ConnectionState.ALL);

            subscribeUserChannels(userId);
        }
    }

    public synchronized void stopSession() {
        mainHandler.removeCallbacks(delayedDisconnectRunnable);
        activeUserId = 0L;
        disconnectInternal();
        synchronized (onlineUserIds) {
            onlineUserIds.clear();
        }
        notifyOnlineUsers();
    }

    public synchronized void subscribePostComments(long postId) {
        if (!isConfigured() || postId <= 0L || pusher == null) {
            return;
        }
        String channelName = "private-comment." + postId;
        if (subscribedChannels.contains(channelName)) {
            return;
        }
        subscribedChannels.add(channelName);
        pusher.subscribePrivate(channelName, new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
            }

            @Override
            public void onSubscriptionSucceeded(String name) {
            }

            @Override
            public void onEvent(PusherEvent event) {
                Comment comment = payloadParser.parseCommentSent(event.getData());
                if (comment != null) {
                    for (RealtimeEventListener listener : listeners) {
                        listener.onCommentSent(comment);
                    }
                }
            }
        }, "App\\Events\\CommentSent", "CommentSent");
    }

    public synchronized void unsubscribePostComments(long postId) {
        String channelName = "private-comment." + postId;
        if (pusher != null && subscribedChannels.remove(channelName)) {
            pusher.unsubscribe(channelName);
        }
    }

    @Override
    public void onStart(@NonNull LifecycleOwner owner) {
        appInForeground = true;
        mainHandler.removeCallbacks(delayedDisconnectRunnable);
        if (activeUserId > 0L && tokenProvider.getBearerToken() != null) {
            startSession(activeUserId);
        }
    }

    @Override
    public void onStop(@NonNull LifecycleOwner owner) {
        appInForeground = false;
        mainHandler.removeCallbacks(delayedDisconnectRunnable);
        mainHandler.postDelayed(delayedDisconnectRunnable, BACKGROUND_DISCONNECT_DELAY_MS);
    }

    private synchronized void ensureClientCreated() {
        if (pusher != null) {
            return;
        }
        SanctumHttpAuthorizer authorizer = new SanctumHttpAuthorizer(
                config.getBaseUrl(),
                tokenProvider
        );
        PusherOptions options = new PusherOptions()
                .setCluster(config.getPusherAppCluster())
                .setUseTLS(true)
                .setAuthorizer(authorizer);
        pusher = new Pusher(config.getPusherAppKey(), options);
    }

    private synchronized void disconnectInternal() {
        if (pusher == null) {
            return;
        }
        for (String channelName : new HashSet<>(subscribedChannels)) {
            pusher.unsubscribe(channelName);
        }
        subscribedChannels.clear();
        pusher.disconnect();
    }

    private void subscribeUserChannels(long userId) {
        if (pusher == null) {
            return;
        }

        String userChannel = "private-App.Models.User." + userId;
        if (subscribedChannels.add(userChannel)) {
            pusher.subscribePrivate(userChannel, new PrivateChannelEventListener() {
                @Override
                public void onAuthenticationFailure(String message, Exception e) {
                }

                @Override
                public void onSubscriptionSucceeded(String channelName) {
                }

                @Override
                public void onEvent(PusherEvent event) {
                    String eventName = event.getEventName();
                    if ("MessageSent".equals(eventName)) {
                        ChatMessage msg = payloadParser.parseMessageSent(event.getData());
                        if (msg != null) {
                            for (RealtimeEventListener listener : listeners) {
                                listener.onMessageSent(msg);
                            }
                        }
                    } else if ("typing".equals(eventName)) {
                        TypingEvent typing = payloadParser.parseTyping(event.getData());
                        if (typing != null) {
                            for (RealtimeEventListener listener : listeners) {
                                listener.onUserTyping(typing);
                            }
                        }
                    }
                }
            }, "MessageSent", "typing");
        }

        String convChannel = "private-conversation.change." + userId;
        if (subscribedChannels.add(convChannel)) {
            pusher.subscribePrivate(convChannel, new PrivateChannelEventListener() {
                @Override
                public void onAuthenticationFailure(String message, Exception e) {
                }

                @Override
                public void onSubscriptionSucceeded(String channelName) {
                }

                @Override
                public void onEvent(PusherEvent event) {
                    ConversationChangeEvent change = payloadParser.parseConversationChange(event.getData());
                    if (change != null) {
                        for (RealtimeEventListener listener : listeners) {
                            listener.onConversationChanged(change);
                        }
                    }
                }
            }, "ConversationChange");
        }

        String notifChannel = "private-notifications." + userId;
        if (subscribedChannels.add(notifChannel)) {
            pusher.subscribePrivate(notifChannel, new PrivateChannelEventListener() {
                @Override
                public void onAuthenticationFailure(String message, Exception e) {
                }

                @Override
                public void onSubscriptionSucceeded(String channelName) {
                }

                @Override
                public void onEvent(PusherEvent event) {
                    UserNotification notif = payloadParser.parseNotification(event.getData(), event.getEventName());
                    if (notif != null) {
                        for (RealtimeEventListener listener : listeners) {
                            listener.onNotificationReceived(notif);
                        }
                    }
                }
            },
                    "App\\Events\\CommentNotification",
                    "App\\Events\\VoteNotification",
                    "App\\Events\\FollowedNotification",
                    "App\\Events\\PostCreatedNotification",
                    "App\\Events\\replyCommentNotification");
        }

        String presenceChannel = "presence-online";
        if (subscribedChannels.add(presenceChannel)) {
            pusher.subscribePresence(presenceChannel, new PresenceChannelEventListener() {
                @Override
                public void onUsersInformationReceived(String channelName, Set<com.pusher.client.channel.User> users) {
                    synchronized (onlineUserIds) {
                        onlineUserIds.clear();
                        for (com.pusher.client.channel.User u : users) {
                            Long parsed = parseUserId(u.getId());
                            if (parsed != null) {
                                onlineUserIds.add(parsed);
                            }
                        }
                    }
                    notifyOnlineUsers();
                }

                @Override
                public void userSubscribed(String channelName, com.pusher.client.channel.User user) {
                    Long parsed = parseUserId(user.getId());
                    if (parsed != null) {
                        onlineUserIds.add(parsed);
                        notifyOnlineUsers();
                    }
                }

                @Override
                public void userUnsubscribed(String channelName, com.pusher.client.channel.User user) {
                    Long parsed = parseUserId(user.getId());
                    if (parsed != null) {
                        onlineUserIds.remove(parsed);
                        notifyOnlineUsers();
                    }
                }

                @Override
                public void onAuthenticationFailure(String message, Exception e) {
                }

                @Override
                public void onSubscriptionSucceeded(String channelName) {
                }

                @Override
                public void onEvent(PusherEvent event) {
                }
            });
        }
    }

    private void notifyOnlineUsers() {
        Set<Long> snapshot;
        synchronized (onlineUserIds) {
            snapshot = new HashSet<>(onlineUserIds);
        }
        for (RealtimeEventListener listener : listeners) {
            listener.onOnlineUsersUpdated(snapshot);
        }
    }

    @Nullable
    private static Long parseUserId(@Nullable String rawId) {
        if (rawId == null || rawId.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(rawId.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
