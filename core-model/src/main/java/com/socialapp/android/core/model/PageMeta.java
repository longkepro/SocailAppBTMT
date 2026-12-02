package com.socialapp.android.core.model;

public final class PageMeta {

    private final int currentPage;
    private final int perPage;
    private final int total;
    private final int lastPage;
    private final boolean hasMore;

    public PageMeta(int currentPage, int perPage, int total, int lastPage, boolean hasMore) {
        this.currentPage = currentPage;
        this.perPage = perPage;
        this.total = total;
        this.lastPage = lastPage;
        this.hasMore = hasMore;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getPerPage() {
        return perPage;
    }

    public int getTotal() {
        return total;
    }

    public int getLastPage() {
        return lastPage;
    }

    public boolean hasMore() {
        return hasMore;
    }
}
