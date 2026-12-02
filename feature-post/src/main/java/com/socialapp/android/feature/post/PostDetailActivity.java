package com.socialapp.android.feature.post;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.socialapp.android.core.common.DateTimeUtils;
import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.model.Comment;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.model.User;
import com.socialapp.android.core.ui.base.BaseActivity;
import com.socialapp.android.core.ui.base.SimpleViewModelFactory;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.post.adapter.CommentAdapter;
import com.socialapp.android.feature.post.databinding.ActivityPostDetailBinding;
import com.socialapp.android.feature.post.html.HtmlContentFormatter;
import com.socialapp.android.feature.post.viewmodel.PostDetailViewModel;

public class PostDetailActivity extends BaseActivity<ActivityPostDetailBinding> {

    public static final String EXTRA_POST_ID = "extra_post_id";

    private PostDetailViewModel viewModel;
    private CommentAdapter commentAdapter;
    @Nullable
    private Post currentPost;
    @Nullable
    private Comment replyTarget;
    private String lastRenderedHtml;

    @NonNull
    @Override
    protected ActivityPostDetailBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityPostDetailBinding.inflate(inflater);
    }

    @Override
    protected void onViewReady(@Nullable Bundle savedInstanceState) {
        long postId = getIntent().getLongExtra(EXTRA_POST_ID, 0L);
        if (postId <= 0L) {
            finish();
            return;
        }

        RepositoryProvider provider = (RepositoryProvider) getApplication();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() -> new PostDetailViewModel(
                        postId,
                        provider.getPostRepository(),
                        provider.getCommentRepository(),
                        provider.getProfileRepository(),
                        provider.getAuthRepository(),
                        provider.getPusherManager()
                ))
        ).get(PostDetailViewModel.class);

        setupToolbar();
        setupWebView();
        setupCommentsList();
        setupInteractions();
        setupObservers();
    }

    private void setupToolbar() {
        getBinding().toolbar.setNavigationOnClickListener(v -> finish());
        getBinding().toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == 101 && currentPost != null) {
                getNavigator().openEditPost(this, currentPost.getId());
                return true;
            } else if (id == 102) {
                confirmDeletePost();
                return true;
            } else if (id == 103) {
                showReportDialog(reason -> viewModel.reportPost(reason));
                return true;
            }
            return false;
        });
    }

    private void setupWebView() {
        WebSettings settings = getBinding().webViewContent.getSettings();
        settings.setJavaScriptEnabled(false);
        settings.setLoadsImagesAutomatically(true);
        getBinding().webViewContent.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                openExternalUrl(request.getUrl().toString());
                return true;
            }
        });
    }

    private void setupCommentsList() {
        commentAdapter = new CommentAdapter(
                viewModel.getCurrentUserId(),
                viewModel.isLoggedIn(),
                new CommentAdapter.Listener() {
                    @Override
                    public void onAuthorClick(long userId) {
                        getNavigator().openUserProfile(PostDetailActivity.this, userId);
                    }

                    @Override
                    public void onReplyClick(@NonNull Comment comment) {
                        replyTarget = comment;
                        String authorName = comment.getAuthor() != null ? comment.getAuthor().getName() : "";
                        getBinding().layoutReplyBanner.setVisibility(View.VISIBLE);
                        getBinding().tvReplyingTo.setText(getString(R.string.post_replying_to, authorName));
                        getBinding().etComment.requestFocus();
                    }

                    @Override
                    public void onLoadRepliesClick(@NonNull Comment comment) {
                        viewModel.loadReplies(comment.getId());
                    }

                    @Override
                    public void onEditCommentClick(@NonNull Comment comment) {
                        showEditCommentDialog(comment);
                    }

                    @Override
                    public void onDeleteCommentClick(@NonNull Comment comment) {
                        confirmDeleteComment(comment);
                    }

                    @Override
                    public void onReportCommentClick(@NonNull Comment comment) {
                        showReportDialog(reason -> viewModel.reportComment(comment.getId(), reason));
                    }
                }
        );

        getBinding().recyclerComments.setLayoutManager(new LinearLayoutManager(this));
        getBinding().recyclerComments.setNestedScrollingEnabled(false);
        getBinding().recyclerComments.setAdapter(commentAdapter);
    }

    private void setupInteractions() {
        getBinding().btnUpvote.setOnClickListener(v -> viewModel.vote(true));
        getBinding().btnDownvote.setOnClickListener(v -> viewModel.vote(false));
        getBinding().btnFollow.setOnClickListener(v -> viewModel.toggleFollowAuthor());
        getBinding().btnLoadMoreComments.setOnClickListener(v -> viewModel.loadMoreComments());

        getBinding().btnCancelReply.setOnClickListener(v -> clearReplyTarget());
        getBinding().btnSendComment.setOnClickListener(v -> submitComment());

        if (!viewModel.isLoggedIn()) {
            getBinding().etComment.setEnabled(false);
            getBinding().etComment.setHint(R.string.post_login_to_comment);
            getBinding().btnSendComment.setEnabled(false);
        }
    }

    private void setupObservers() {
        viewModel.getPost().observe(this, result -> {
            if (result == null) {
                return;
            }
            getBinding().progressBar.setVisibility(result.isLoading() ? View.VISIBLE : View.GONE);
            if (result.getData() != null) {
                renderPost(result.getData());
            } else if (result.isError() && result.getMessage() != null) {
                showSnackbar(result.getMessage());
            }
        });

        viewModel.getComments().observe(this, items -> {
            commentAdapter.submitList(items);
            boolean empty = items == null || items.isEmpty();
            getBinding().tvEmptyComments.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        viewModel.getHasMoreComments().observe(this, hasMore ->
                getBinding().btnLoadMoreComments.setVisibility(Boolean.TRUE.equals(hasMore) ? View.VISIBLE : View.GONE));

        viewModel.getPostDeleted().observe(this, deleted -> {
            if (Boolean.TRUE.equals(deleted)) {
                finish();
            }
        });

        viewModel.getFeedback().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                showSnackbar(msg);
            }
        });
    }

    private void renderPost(@NonNull Post post) {
        currentPost = post;
        ActivityPostDetailBinding binding = getBinding();

        binding.tvTitle.setText(post.getTitle());
        binding.tvTime.setText(DateTimeUtils.formatRelativeTime(post.getCreatedAt()));

        if (post.getCategory() != null && !post.getCategory().getName().isEmpty()) {
            binding.tvCategory.setVisibility(View.VISIBLE);
            binding.tvCategory.setText(post.getCategory().getName());
        } else {
            binding.tvCategory.setVisibility(View.GONE);
        }

        User author = post.getAuthor();
        if (author != null) {
            binding.tvAuthorName.setText(author.getName());
            ImageLoader.loadAvatar(binding.ivAvatar, author.getAvatarUrl());
            View.OnClickListener profileClick = v -> getNavigator().openUserProfile(this, author.getId());
            binding.ivAvatar.setOnClickListener(profileClick);
            binding.tvAuthorName.setOnClickListener(profileClick);

            boolean showFollow = viewModel.getCurrentUserId() != author.getId();
            binding.btnFollow.setVisibility(showFollow ? View.VISIBLE : View.GONE);
            binding.btnFollow.setText(post.isFollowingAuthor()
                    ? R.string.post_following
                    : R.string.post_follow);
        } else {
            binding.btnFollow.setVisibility(View.GONE);
        }

        if (post.getSourceName() != null && !post.getSourceName().trim().isEmpty()) {
            binding.tvSourceLink.setVisibility(View.VISIBLE);
            binding.tvSourceLink.setText(getString(R.string.post_source_prefix, post.getSourceName()));
            binding.tvSourceLink.setOnClickListener(v -> {
                if (post.getSourceUrl() != null) {
                    openExternalUrl(post.getSourceUrl());
                }
            });
        } else {
            binding.tvSourceLink.setVisibility(View.GONE);
        }

        if (post.getThumbnailUrl() != null && !post.getThumbnailUrl().trim().isEmpty()) {
            binding.ivThumbnail.setVisibility(View.VISIBLE);
            ImageLoader.loadImage(binding.ivThumbnail, post.getThumbnailUrl());
        } else {
            binding.ivThumbnail.setVisibility(View.GONE);
        }

        String rawHtml = post.getContentHtml() != null ? post.getContentHtml() : "";
        if (!rawHtml.equals(lastRenderedHtml)) {
            lastRenderedHtml = rawHtml;
            boolean dark = (getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            String doc = HtmlContentFormatter.buildWebViewDocument(rawHtml, dark);
            binding.webViewContent.loadDataWithBaseURL(null, doc, "text/html", "UTF-8", null);
        }

        binding.tvScore.setText(String.valueOf(post.getVoteScore()));
        binding.tvCommentsHeader.setText(getString(R.string.post_comments_header, post.getCommentsCount()));

        int primary = ContextCompat.getColor(this, com.socialapp.android.core.ui.R.color.md_theme_primary);
        int error = ContextCompat.getColor(this, com.socialapp.android.core.ui.R.color.md_theme_error);
        int neutral = ContextCompat.getColor(this, com.socialapp.android.core.ui.R.color.md_theme_secondary);
        ImageViewCompat.setImageTintList(binding.btnUpvote,
                ColorStateList.valueOf(post.getUserVote() == 1 ? primary : neutral));
        ImageViewCompat.setImageTintList(binding.btnDownvote,
                ColorStateList.valueOf(post.getUserVote() == -1 ? error : neutral));

        updateToolbarMenu(post);
    }

    private void updateToolbarMenu(@NonNull Post post) {
        Menu menu = getBinding().toolbar.getMenu();
        menu.clear();
        if (!viewModel.isLoggedIn()) {
            return;
        }
        boolean isOwner = post.getAuthor() != null && post.getAuthor().getId() == viewModel.getCurrentUserId();
        if (isOwner) {
            menu.add(0, 101, 0, R.string.post_action_edit);
            menu.add(0, 102, 1, R.string.post_action_delete);
        } else {
            menu.add(0, 103, 0, R.string.post_action_report);
        }
    }

    private void submitComment() {
        String content = getBinding().etComment.getText() != null
                ? getBinding().etComment.getText().toString().trim()
                : "";
        if (content.isEmpty()) {
            return;
        }
        Long parentId = replyTarget != null ? replyTarget.getId() : null;
        getBinding().btnSendComment.setEnabled(false);

        viewModel.createComment(parentId, content).observe(this, result -> {
            if (result == null || result.isLoading()) {
                return;
            }
            getBinding().btnSendComment.setEnabled(true);
            if (result.isSuccess()) {
                getBinding().etComment.setText("");
                clearReplyTarget();
            } else if (result.isError() && result.getMessage() != null) {
                showSnackbar(result.getMessage());
            }
        });
    }

    private void clearReplyTarget() {
        replyTarget = null;
        getBinding().layoutReplyBanner.setVisibility(View.GONE);
    }

    private void showEditCommentDialog(@NonNull Comment comment) {
        EditText input = createDialogInput(comment.getContent(), getString(R.string.post_comment_hint));
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.post_edit_comment_title)
                .setView(wrapDialogInput(input))
                .setNegativeButton(R.string.post_cancel, null)
                .setPositiveButton(R.string.post_save, (d, w) -> {
                    String updated = input.getText().toString().trim();
                    if (!updated.isEmpty()) {
                        viewModel.updateComment(comment.getId(), updated);
                    }
                })
                .show();
    }

    private void confirmDeleteComment(@NonNull Comment comment) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.post_delete_comment_title)
                .setMessage(R.string.post_delete_confirm_message)
                .setNegativeButton(R.string.post_cancel, null)
                .setPositiveButton(R.string.post_action_delete, (d, w) -> viewModel.deleteComment(comment.getId()))
                .show();
    }

    private void confirmDeletePost() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.post_delete_post_title)
                .setMessage(R.string.post_delete_confirm_message)
                .setNegativeButton(R.string.post_cancel, null)
                .setPositiveButton(R.string.post_action_delete, (d, w) -> viewModel.deletePost())
                .show();
    }

    private void showReportDialog(@NonNull ReportReasonCallback callback) {
        EditText input = createDialogInput("", getString(R.string.post_report_reason_hint));
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.post_action_report)
                .setView(wrapDialogInput(input))
                .setNegativeButton(R.string.post_cancel, null)
                .setPositiveButton(R.string.post_send_report, (d, w) -> {
                    String reason = input.getText().toString().trim();
                    if (reason.length() < 10) {
                        showSnackbar(getString(R.string.post_report_min_length));
                        return;
                    }
                    callback.onReasonSubmitted(reason);
                })
                .show();
    }

    @NonNull
    private EditText createDialogInput(@NonNull String initialText, @NonNull String hint) {
        EditText editText = new EditText(this);
        editText.setText(initialText);
        editText.setHint(hint);
        return editText;
    }

    @NonNull
    private FrameLayout wrapDialogInput(@NonNull EditText editText) {
        FrameLayout container = new FrameLayout(this);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(editText);
        return container;
    }

    private void openExternalUrl(@NonNull String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (RuntimeException ignored) {
        }
    }

    private interface ReportReasonCallback {
        void onReasonSubmitted(@NonNull String reason);
    }
}
