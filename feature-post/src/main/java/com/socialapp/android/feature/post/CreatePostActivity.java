package com.socialapp.android.feature.post;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.model.Category;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.ui.base.BaseActivity;
import com.socialapp.android.core.ui.base.SimpleViewModelFactory;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.post.databinding.ActivityCreatePostBinding;
import com.socialapp.android.feature.post.html.HtmlContentFormatter;
import com.socialapp.android.feature.post.viewmodel.CreatePostViewModel;

import java.util.ArrayList;
import java.util.List;

public class CreatePostActivity extends BaseActivity<ActivityCreatePostBinding> {

    public static final String EXTRA_POST_ID = "extra_post_id";

    private CreatePostViewModel viewModel;
    private long editPostId = 0L;
    private final List<Category> categories = new ArrayList<>();
    private long selectedCategoryId = 0L;
    @Nullable
    private String uploadedThumbnailUrl;
    private final List<String> inlineImageUrls = new ArrayList<>();

    private final ActivityResultLauncher<String> pickThumbnailLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;
                uploadThumbnail(uri);
            });

    private final ActivityResultLauncher<String> pickInlineImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;
                uploadInlineImage(uri);
            });

    @NonNull
    @Override
    protected ActivityCreatePostBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityCreatePostBinding.inflate(inflater);
    }

    @Override
    protected void onViewReady(@Nullable Bundle savedInstanceState) {
        editPostId = getIntent().getLongExtra(EXTRA_POST_ID, 0L);

        RepositoryProvider provider = (RepositoryProvider) getApplication();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() ->
                        new CreatePostViewModel(provider.getPostRepository(), provider.getUploadRepository()))
        ).get(CreatePostViewModel.class);

        getBinding().toolbar.setTitle(editPostId > 0L ? R.string.post_edit_title : R.string.post_create_title);
        getBinding().toolbar.setNavigationOnClickListener(v -> finish());

        getBinding().btnPickThumbnail.setOnClickListener(v -> pickThumbnailLauncher.launch("image/*"));
        getBinding().btnClearThumbnail.setOnClickListener(v -> {
            uploadedThumbnailUrl = null;
            getBinding().ivThumbnailPreview.setVisibility(View.GONE);
            getBinding().btnClearThumbnail.setVisibility(View.GONE);
        });

        getBinding().btnAddInlineImage.setOnClickListener(v -> pickInlineImageLauncher.launch("image/*"));
        getBinding().btnClearInlineImages.setOnClickListener(v -> {
            inlineImageUrls.clear();
            updateInlineImagesUi();
        });

        getBinding().btnSubmit.setOnClickListener(v -> submit());

        loadCategories();
        if (editPostId > 0L) {
            loadPostForEdit();
        }
    }

    private void loadCategories() {
        viewModel.loadCategories().observe(this, result -> {
            if (result == null || !result.isSuccess() || result.getData() == null) {
                return;
            }
            categories.clear();
            categories.addAll(result.getData());

            List<String> names = new ArrayList<>(categories.size());
            for (Category c : categories) {
                names.add(c.getName());
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_dropdown_item_1line,
                    names
            );
            getBinding().actCategory.setAdapter(adapter);
            getBinding().actCategory.setOnItemClickListener((parent, view, position, id) -> {
                if (position >= 0 && position < categories.size()) {
                    selectedCategoryId = categories.get(position).getId();
                }
            });

            if (selectedCategoryId > 0L) {
                preselectCategoryName(selectedCategoryId);
            }
        });
    }

    private void loadPostForEdit() {
        setUploadingOrLoading(true);
        viewModel.loadPostForEdit(editPostId).observe(this, result -> {
            if (result == null || result.isLoading()) {
                return;
            }
            setUploadingOrLoading(false);
            if (result.isSuccess() && result.getData() != null) {
                Post post = result.getData();
                getBinding().etTitle.setText(post.getTitle());
                getBinding().etContent.setText(HtmlContentFormatter.extractPlainText(post.getContentHtml()));

                inlineImageUrls.clear();
                inlineImageUrls.addAll(HtmlContentFormatter.extractImageUrls(post.getContentHtml()));
                updateInlineImagesUi();

                if (post.getThumbnailUrl() != null && !post.getThumbnailUrl().isEmpty()) {
                    uploadedThumbnailUrl = post.getThumbnailUrl();
                    getBinding().ivThumbnailPreview.setVisibility(View.VISIBLE);
                    getBinding().btnClearThumbnail.setVisibility(View.VISIBLE);
                    ImageLoader.loadImage(getBinding().ivThumbnailPreview, uploadedThumbnailUrl);
                }
                if (post.getCategory() != null) {
                    selectedCategoryId = post.getCategory().getId();
                    preselectCategoryName(selectedCategoryId);
                }
            } else if (result.isError() && result.getMessage() != null) {
                showSnackbar(result.getMessage());
            }
        });
    }

    private void preselectCategoryName(long categoryId) {
        for (Category c : categories) {
            if (c.getId() == categoryId) {
                getBinding().actCategory.setText(c.getName(), false);
                return;
            }
        }
    }

    private void uploadThumbnail(@NonNull android.net.Uri uri) {
        setUploadingOrLoading(true);
        viewModel.uploadImage(this, uri).observe(this, result -> {
            if (result == null || result.isLoading()) {
                return;
            }
            setUploadingOrLoading(false);
            if (result.isSuccess() && result.getData() != null) {
                uploadedThumbnailUrl = result.getData();
                getBinding().ivThumbnailPreview.setVisibility(View.VISIBLE);
                getBinding().btnClearThumbnail.setVisibility(View.VISIBLE);
                ImageLoader.loadImage(getBinding().ivThumbnailPreview, uploadedThumbnailUrl);
            } else if (result.isError() && result.getMessage() != null) {
                showSnackbar(result.getMessage());
            }
        });
    }

    private void uploadInlineImage(@NonNull android.net.Uri uri) {
        setUploadingOrLoading(true);
        viewModel.uploadImage(this, uri).observe(this, result -> {
            if (result == null || result.isLoading()) {
                return;
            }
            setUploadingOrLoading(false);
            if (result.isSuccess() && result.getData() != null) {
                inlineImageUrls.add(result.getData());
                updateInlineImagesUi();
                showSnackbar(getString(R.string.post_image_added));
            } else if (result.isError() && result.getMessage() != null) {
                showSnackbar(result.getMessage());
            }
        });
    }

    private void updateInlineImagesUi() {
        if (inlineImageUrls.isEmpty()) {
            getBinding().tvInlineImagesCount.setVisibility(View.GONE);
            getBinding().btnClearInlineImages.setVisibility(View.GONE);
        } else {
            getBinding().tvInlineImagesCount.setVisibility(View.VISIBLE);
            getBinding().btnClearInlineImages.setVisibility(View.VISIBLE);
            getBinding().tvInlineImagesCount.setText(
                    getString(R.string.post_inline_images_count, inlineImageUrls.size()));
        }
    }

    private void submit() {
        ActivityCreatePostBinding binding = getBinding();
        binding.tilTitle.setError(null);
        binding.tilCategory.setError(null);
        binding.tilContent.setError(null);

        String title = binding.etTitle.getText() != null ? binding.etTitle.getText().toString().trim() : "";
        String content = binding.etContent.getText() != null ? binding.etContent.getText().toString().trim() : "";

        if (title.isEmpty()) {
            binding.tilTitle.setError(getString(R.string.post_error_title_required));
            return;
        }
        if (title.length() > 255) {
            binding.tilTitle.setError(getString(R.string.post_error_title_max));
            return;
        }
        if (selectedCategoryId <= 0L) {
            binding.tilCategory.setError(getString(R.string.post_error_category_required));
            return;
        }
        if (content.isEmpty() && inlineImageUrls.isEmpty()) {
            binding.tilContent.setError(getString(R.string.post_error_content_required));
            return;
        }

        String contentHtml = HtmlContentFormatter.buildHtmlFromPlainText(content, inlineImageUrls);
        setUploadingOrLoading(true);

        viewModel.submitPost(editPostId, title, contentHtml, selectedCategoryId, uploadedThumbnailUrl)
                .observe(this, result -> {
                    if (result == null || result.isLoading()) {
                        return;
                    }
                    setUploadingOrLoading(false);
                    if (result.isSuccess() && result.getData() != null) {
                        showToast(getString(editPostId > 0L
                                ? R.string.post_update_success
                                : R.string.post_create_success));
                        if (editPostId <= 0L) {
                            getNavigator().openPostDetail(this, result.getData().getId());
                        }
                        finish();
                    } else if (result.isError()) {
                        applyServerErrors(result);
                    }
                });
    }

    private void applyServerErrors(@NonNull Result<Post> result) {
        String titleErr = result.getFirstFieldError("title");
        String catErr = result.getFirstFieldError("category_id");
        String contentErr = result.getFirstFieldError("content_html");
        if (titleErr != null) getBinding().tilTitle.setError(titleErr);
        if (catErr != null) getBinding().tilCategory.setError(catErr);
        if (contentErr != null) getBinding().tilContent.setError(contentErr);
        if (titleErr == null && catErr == null && contentErr == null && result.getMessage() != null) {
            showSnackbar(result.getMessage());
        }
    }

    private void setUploadingOrLoading(boolean busy) {
        getBinding().progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
        getBinding().btnSubmit.setEnabled(!busy);
        getBinding().btnPickThumbnail.setEnabled(!busy);
        getBinding().btnAddInlineImage.setEnabled(!busy);
    }
}
