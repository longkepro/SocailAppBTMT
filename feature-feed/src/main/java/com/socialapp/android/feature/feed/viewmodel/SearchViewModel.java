package com.socialapp.android.feature.feed.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.PostRepository;
import com.socialapp.android.core.data.repository.ProfileRepository;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.model.User;

import java.util.Collections;
import java.util.List;

public final class SearchViewModel extends ViewModel {

    private final PostRepository postRepository;
    private final ProfileRepository profileRepository;

    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Post>> postsLiveData = new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<List<User>> usersLiveData = new MutableLiveData<>(Collections.emptyList());

    public SearchViewModel(
            @NonNull PostRepository postRepository,
            @NonNull ProfileRepository profileRepository
    ) {
        this.postRepository = postRepository;
        this.profileRepository = profileRepository;
    }

    @NonNull
    public LiveData<Boolean> getLoading() {
        return loadingLiveData;
    }

    @NonNull
    public LiveData<String> getError() {
        return errorLiveData;
    }

    @NonNull
    public LiveData<List<Post>> getPostResults() {
        return postsLiveData;
    }

    @NonNull
    public LiveData<List<User>> getUserResults() {
        return usersLiveData;
    }

    public void search(@NonNull String rawQuery, int tabIndex) {
        String query = rawQuery.trim();
        errorLiveData.setValue(null);
        if (query.isEmpty()) {
            postsLiveData.setValue(Collections.emptyList());
            usersLiveData.setValue(Collections.emptyList());
            return;
        }

        if (tabIndex == 0) {
            searchPosts(query);
        } else {
            if (query.length() < 2) {
                usersLiveData.setValue(Collections.emptyList());
                errorLiveData.setValue("Nhập ít nhất 2 ký tự để tìm người dùng.");
                return;
            }
            searchUsers(query);
        }
    }

    private void searchPosts(@NonNull String query) {
        loadingLiveData.setValue(true);
        observeOnce(
                postRepository.fetchFeed("search", 1, 20, "newest", null, query, null, "all"),
                result -> {
                    loadingLiveData.setValue(false);
                    if (result.isSuccess() && result.getData() != null) {
                        PaginatedResult<Post> page = result.getData();
                        postsLiveData.setValue(page.getItems());
                    } else if (result.isError()) {
                        errorLiveData.setValue(result.getMessage());
                    }
                }
        );
    }

    private void searchUsers(@NonNull String query) {
        loadingLiveData.setValue(true);
        observeOnce(
                profileRepository.searchUsers(query, 20, 1),
                result -> {
                    loadingLiveData.setValue(false);
                    if (result.isSuccess() && result.getData() != null) {
                        usersLiveData.setValue(result.getData().getItems());
                    } else if (result.isError()) {
                        errorLiveData.setValue(result.getMessage());
                    }
                }
        );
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
