package com.socialapp.android.core.network.storage;

import androidx.annotation.NonNull;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Thread-safe event bus broadcasting HTTP 401 session expiration events.
 */
public final class SessionEventBus {

    public interface SessionExpiredListener {
        void onSessionExpired();
    }

    private final Set<SessionExpiredListener> listeners = new CopyOnWriteArraySet<>();

    public void addListener(@NonNull SessionExpiredListener listener) {
        listeners.add(listener);
    }

    public void removeListener(@NonNull SessionExpiredListener listener) {
        listeners.remove(listener);
    }

    public void notifySessionExpired() {
        for (SessionExpiredListener listener : listeners) {
            listener.onSessionExpired();
        }
    }
}
