package com.socialapp.android.feature.post.viewmodel;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.PostRepository;
import com.socialapp.android.core.data.repository.UploadRepository;
import com.socialapp.android.core.model.Category;
import com.socialapp.android.core.model.Post;

import java.util.List;

public final class CreatePostViewModel extends ViewModel {

    private final PostRepository postRepository;
    private final UploadRepository uploadRepository;
    private final MutableLiveData<List<Category>> categoriesLiveData = new MutableLiveData<>();

    public CreatePostViewModel(
            @NonNull PostRepository postRepository,
            @NonNull UploadRepository uploadRepository
    ) {
        this.postRepository = postRepository;
        this.uploadRepository = uploadRepository;
    }

    @NonNull
    public LiveData<Result<List<Category>>> loadCategories() {
        return postRepository.fetchCategories();
    }

    @NonNull
    public LiveData<Result<Post>> loadPostForEdit(long postId) {
        return postRepository.fetchPostDetail(postId);
    }

    @NonNull
    public LiveData<Result<String>> uploadImage(@NonNull Context context, @NonNull Uri uri) {
        return uploadRepository.uploadImage(context, uri);
    }

    @NonNull
    public LiveData<Result<Post>> submitPost(
            long editPostId,
            @NonNull String title,
            @NonNull String contentHtml,
            long categoryId,
            @Nullable String thumbnailUrl
    ) {
        if (editPostId > 0L) {
            return postRepository.updatePost(editPostId, title, contentHtml, categoryId, thumbnailUrl);
        }
        return postRepository.createPost(title, contentHtml, categoryId, thumbnailUrl);
    }
}
