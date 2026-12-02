package com.socialapp.android.core.common;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Main-thread helper for debouncing rapid user input (e.g. search) and throttling events (e.g. typing).
 */
public final class Debouncer {

    private final Handler handler = new Handler(Looper.getMainLooper());
    @Nullable
    private Runnable pendingRunnable;
    private long lastThrottleTimeMs = 0L;

    public void debounce(@NonNull Runnable action, long delayMs) {
        cancel();
        pendingRunnable = action;
        handler.postDelayed(action, Math.max(0L, delayMs));
    }

    public boolean throttle(@NonNull Runnable action, long intervalMs) {
        long now = SystemClock.elapsedRealtime();
        if (now - lastThrottleTimeMs >= intervalMs) {
            lastThrottleTimeMs = now;
            action.run();
            return true;
        }
        return false;
    }

    public void resetThrottle() {
        lastThrottleTimeMs = 0L;
    }

    public void cancel() {
        if (pendingRunnable != null) {
            handler.removeCallbacks(pendingRunnable);
            pendingRunnable = null;
        }
    }
}
