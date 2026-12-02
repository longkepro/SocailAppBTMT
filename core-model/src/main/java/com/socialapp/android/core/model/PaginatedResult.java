package com.socialapp.android.core.model;

import androidx.annotation.NonNull;

import java.util.Collections;
import java.util.List;

public final class PaginatedResult<T> {

    @NonNull
    private final List<T> items;
    @NonNull
    private final PageMeta meta;
    private final int unreadCount;

    public PaginatedResult(@NonNull List<T> items, @NonNull PageMeta meta) {
        this(items, meta, 0);
    }

    public PaginatedResult(@NonNull List<T> items, @NonNull PageMeta meta, int unreadCount) {
        this.items = Collections.unmodifiableList(items);
        this.meta = meta;
        this.unreadCount = unreadCount;
    }

    @NonNull
    public List<T> getItems() {
        return items;
    }

    @NonNull
    public PageMeta getMeta() {
        return meta;
    }

    public int getUnreadCount() {
        return unreadCount;
    }
}
