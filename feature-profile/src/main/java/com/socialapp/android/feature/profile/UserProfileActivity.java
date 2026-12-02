package com.socialapp.android.feature.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.socialapp.android.core.common.DateTimeUtils;
import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.model.UserProfile;
import com.socialapp.android.core.ui.base.BaseActivity;
import com.socialapp.android.core.ui.base.SimpleViewModelFactory;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.profile.adapter.UserPostAdapter;
import com.socialapp.android.feature.profile.databinding.ActivityUserProfileBinding;
import com.socialapp.android.feature.profile.viewmodel.FollowListViewModel;
import com.socialapp.android.feature.profile.viewmodel.ProfileViewModel;

public class UserProfileActivity extends BaseActivity<ActivityUserProfileBinding> {

    public static final String EXTRA_USER_ID = "extra_user_id";

    private long targetUserId;
    private ProfileViewModel viewModel;
    private UserPostAdapter postAdapter;
    @Nullable
    private UserProfile loadedProfile;

    @NonNull
    @Override
    protected ActivityUserProfileBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityUserProfileBinding.inflate(inflater);
    }

    @Override
    protected void onViewReady(@Nullable Bundle savedInstanceState) {
        targetUserId = getIntent().getLongExtra(EXTRA_USER_ID, 0L);
        if (targetUserId <= 0L) {
            finish();
            return;
        }

        RepositoryProvider provider = (RepositoryProvider) getApplication();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() -> new ProfileViewModel(
                        targetUserId,
                        provider.getProfileRepository(),
                        provider.getPostRepository(),
                        provider.getAuthRepository()
                ))
        ).get(ProfileViewModel.class);

        setupToolbar();
        setupRecycler();
        setupActions();
        setupObservers();
    }

    private void setupToolbar() {
        getBinding().toolbar.setNavigationOnClickListener(v -> finish());
        getBinding().toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 201) {
                showReportDialog();
                return true;
            }
            return false;
        });

        boolean isSelf = viewModel.getCurrentUserId() == targetUserId;
        Menu menu = getBinding().toolbar.getMenu();
        menu.clear();
        if (!isSelf && viewModel.isLoggedIn()) {
            menu.add(0, 201, 0, R.string.profile_report_user);
        }
    }

    private void setupRecycler() {
        postAdapter = new UserPostAdapter(post -> getNavigator().openPostDetail(this, post.getId()));
        getBinding().recyclerPosts.setLayoutManager(new LinearLayoutManager(this));
        getBinding().recyclerPosts.setNestedScrollingEnabled(false);
        getBinding().recyclerPosts.setAdapter(postAdapter);
    }

    private void setupActions() {
        boolean isSelf = viewModel.getCurrentUserId() == targetUserId && viewModel.isLoggedIn();
        getBinding().btnEditProfile.setVisibility(isSelf ? View.VISIBLE : View.GONE);
        getBinding().btnFollow.setVisibility(isSelf ? View.GONE : View.VISIBLE);
        getBinding().btnMessage.setVisibility(isSelf ? View.GONE : View.VISIBLE);

        getBinding().btnEditProfile.setOnClickListener(v ->
                startActivity(new Intent(this, EditProfileActivity.class)));
        getBinding().btnFollow.setOnClickListener(v -> viewModel.toggleFollow());
        getBinding().btnMessage.setOnClickListener(v -> {
            if (!viewModel.isLoggedIn()) {
                showSnackbar(getString(R.string.profile_login_required));
                return;
            }
            String name = loadedProfile != null ? loadedProfile.getName() : "";
            getNavigator().openChatRoom(this, targetUserId, name);
        });

        getBinding().swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
        getBinding().btnLoadMorePosts.setOnClickListener(v -> viewModel.loadMorePosts());
        getBinding().layoutFollowers.setOnClickListener(v -> openFollowList(FollowListViewModel.MODE_FOLLOWERS));
        getBinding().layoutFollowing.setOnClickListener(v -> openFollowList(FollowListViewModel.MODE_FOLLOWING));
    }

    private void setupObservers() {
        viewModel.getProfile().observe(this, result -> {
            if (result != null && result.getData() != null) {
                renderProfile(result.getData());
            } else if (result != null && result.isError() && result.getMessage() != null) {
                showSnackbar(result.getMessage());
            }
        });

        viewModel.getPosts().observe(this, posts -> {
            postAdapter.submitList(posts);
            boolean empty = posts == null || posts.isEmpty();
            getBinding().tvEmptyPosts.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        viewModel.getHasMorePosts().observe(this, hasMore ->
                getBinding().btnLoadMorePosts.setVisibility(Boolean.TRUE.equals(hasMore) ? View.VISIBLE : View.GONE));

        viewModel.getRefreshing().observe(this, refreshing ->
                getBinding().swipeRefresh.setRefreshing(Boolean.TRUE.equals(refreshing)));

        viewModel.getFeedback().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                showSnackbar(msg);
            }
        });
    }

    private void renderProfile(@NonNull UserProfile profile) {
        loadedProfile = profile;
        ActivityUserProfileBinding binding = getBinding();
        binding.toolbar.setTitle(profile.getName());
        ImageLoader.loadCover(binding.ivCover, profile.getCoverPhotoUrl());
        ImageLoader.loadAvatar(binding.ivAvatar, profile.getAvatarUrl());
        binding.tvName.setText(profile.getName());
        binding.tvRole.setText(profile.getRole() != null ? profile.getRole().toUpperCase() : "USER");

        String joined = DateTimeUtils.formatRelativeTime(profile.getCreatedAt());
        binding.tvJoinedAt.setText(joined.isEmpty() ? "" : getString(R.string.profile_joined_at, joined));

        binding.tvPostsCount.setText(String.valueOf(profile.getPostsCount()));
        binding.tvFollowersCount.setText(String.valueOf(profile.getFollowersCount()));
        binding.tvFollowingCount.setText(String.valueOf(profile.getFollowingCount()));

        binding.btnFollow.setText(profile.isFollowing() ? R.string.profile_following_btn : R.string.profile_follow_btn);
    }

    private void openFollowList(@NonNull String mode) {
        Intent intent = new Intent(this, FollowListActivity.class);
        intent.putExtra(FollowListActivity.EXTRA_USER_ID, targetUserId);
        intent.putExtra(FollowListActivity.EXTRA_MODE, mode);
        startActivity(intent);
    }

    private void showReportDialog() {
        EditText input = new EditText(this);
        input.setHint(R.string.profile_report_hint);
        FrameLayout container = new FrameLayout(this);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(input);

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.profile_report_user)
                .setView(container)
                .setNegativeButton(R.string.profile_cancel, null)
                .setPositiveButton(R.string.profile_send_report, (d, w) -> {
                    String reason = input.getText().toString().trim();
                    if (reason.length() < 10) {
                        showSnackbar(getString(R.string.profile_report_min_length));
                        return;
                    }
                    viewModel.reportUser(reason);
                })
                .show();
    }
}
