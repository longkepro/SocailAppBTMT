package com.socialapp.android.feature.chat.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.ChatRepository;
import com.socialapp.android.core.model.Conversation;
import com.socialapp.android.core.model.PaginatedResult;

import java.util.List;

public final class ConversationListViewModel extends ViewModel {

    private static final int PAGE_SIZE = 20;

    private final ChatRepository chatRepository;
    private final AuthRepository authRepository;

    private final MutableLiveData<Boolean> refreshingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> loadingMoreLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> emailUnverifiedLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    private int currentPage = 1;
    private boolean hasMore = true;
    private boolean isFetching = false;

    public ConversationListViewModel(
            @NonNull ChatRepository chatRepository,
            @NonNull AuthRepository authRepository
    ) {
        this.chatRepository = chatRepository;
        this.authRepository = authRepository;

        emailUnverifiedLiveData.setValue(authRepository.isLoggedIn() && !authRepository.isCachedEmailVerified());
        if (authRepository.isLoggedIn() && authRepository.isCachedEmailVerified()) {
            refresh();
        }
    }

    @NonNull
    public LiveData<List<Conversation>> observeConversations() {
        return chatRepository.observeConversations();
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
    public LiveData<Boolean> getEmailUnverified() {
        return emailUnverifiedLiveData;
    }

    @NonNull
    public LiveData<String> getError() {
        return errorLiveData;
    }

    public boolean isLoggedIn() {
        return authRepository.isLoggedIn();
    }

    public boolean isEmailVerified() {
        return authRepository.isCachedEmailVerified();
    }

    public long getCurrentUserId() {
        return authRepository.getCachedUserId();
    }

    public void refresh() {
        if (!authRepository.isLoggedIn()) {
            return;
        }
        emailUnverifiedLiveData.setValue(!authRepository.isCachedEmailVerified());
        if (!authRepository.isCachedEmailVerified()) {
            refreshingLiveData.setValue(false);
            return;
        }

        currentPage = 1;
        hasMore = true;
        errorLiveData.setValue(null);
        refreshingLiveData.setValue(true);
        fetchPage(1);
    }

    public void loadNextPage() {
        if (!authRepository.isLoggedIn() || !authRepository.isCachedEmailVerified() || isFetching || !hasMore) {
            return;
        }
        loadingMoreLiveData.setValue(true);
        fetchPage(currentPage + 1);
    }

    @NonNull
    public LiveData<Result<String>> resendVerificationEmail() {
        return authRepository.resendVerificationEmail();
    }

    public void recheckVerification() {
        if (!authRepository.isLoggedIn()) {
            return;
        }
        refreshingLiveData.setValue(true);
        observeOnce(authRepository.fetchCurrentUser(), result -> {
            refreshingLiveData.setValue(false);
            if (result.isSuccess() && result.getData() != null) {
                boolean verified = result.getData().isEmailVerified();
                emailUnverifiedLiveData.setValue(!verified);
                if (verified) {
                    refresh();
                } else {
                    errorLiveData.setValue("Email vẫn chưa được xác thực.");
                }
            } else if (result.isError() && result.getMessage() != null) {
                errorLiveData.setValue(result.getMessage());
            }
        });
    }

    private void fetchPage(int page) {
        isFetching = true;
        observeOnce(chatRepository.refreshConversations(page, PAGE_SIZE), result -> {
            isFetching = false;
            refreshingLiveData.setValue(false);
            loadingMoreLiveData.setValue(false);

            if (result.isSuccess() && result.getData() != null) {
                PaginatedResult<Conversation> pageData = result.getData();
                currentPage = pageData.getMeta().getCurrentPage();
                hasMore = pageData.getMeta().hasMore();
                emailUnverifiedLiveData.setValue(false);
            } else if (result.isError()) {
                if (result.getHttpCode() == 403) {
                    emailUnverifiedLiveData.setValue(true);
                } else if (result.getMessage() != null) {
                    errorLiveData.setValue(result.getMessage());
                }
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
