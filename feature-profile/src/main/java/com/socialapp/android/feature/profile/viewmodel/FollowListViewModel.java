package com.socialapp.android.feature.profile.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.ProfileRepository;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FollowListViewModel extends ViewModel {

    public static final String MODE_FOLLOWERS = "followers";
    public static final String MODE_FOLLOWING = "following";

    private final long userId;
    private final String mode;
    private final ProfileRepository profileRepository;

    private final MutableLiveData<List<User>> usersLiveData = new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<Boolean> refreshingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> loadingMoreLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    private final List<User> currentUsers = new ArrayList<>();
    private final Set<Long> seenIds = new HashSet<>();
    private int currentPage = 1;
    private boolean hasMore = true;
    private boolean isFetching = false;

    public FollowListViewModel(
            long userId,
            @NonNull String mode,
            @NonNull ProfileRepository profileRepository
    ) {
        this.userId = userId;
        this.mode = mode;
        this.profileRepository = profileRepository;
        refresh();
    }

    @NonNull
    public LiveData<List<User>> getUsers() {
        return usersLiveData;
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

    public void refresh() {
        currentPage = 1;
        hasMore = true;
        refreshingLiveData.setValue(true);
        fetchPage(1);
    }

    public void loadNextPage() {
        if (isFetching || !hasMore) {
            return;
        }
        loadingMoreLiveData.setValue(true);
        fetchPage(currentPage + 1);
    }

    private void fetchPage(int page) {
        isFetching = true;
        LiveData<Result<PaginatedResult<User>>> call = MODE_FOLLOWING.equals(mode)
                ? profileRepository.fetchFollowing(userId, page)
                : profileRepository.fetchFollowers(userId, page);

        call.observeForever(new Observer<Result<PaginatedResult<User>>>() {
            @Override
            public void onChanged(Result<PaginatedResult<User>> result) {
                if (result == null || result.isLoading()) {
                    return;
                }
                call.removeObserver(this);
                isFetching = false;
                refreshingLiveData.setValue(false);
                loadingMoreLiveData.setValue(false);

                if (result.isSuccess() && result.getData() != null) {
                    PaginatedResult<User> pageData = result.getData();
                    currentPage = pageData.getMeta().getCurrentPage();
                    hasMore = pageData.getMeta().hasMore();
                    if (page == 1) {
                        currentUsers.clear();
                        seenIds.clear();
                    }
                    for (User u : pageData.getItems()) {
                        if (seenIds.add(u.getId())) {
                            currentUsers.add(u);
                        }
                    }
                    usersLiveData.setValue(new ArrayList<>(currentUsers));
                } else if (result.isError() && result.getMessage() != null) {
                    errorLiveData.setValue(result.getMessage());
                }
            }
        });
    }
}
