package com.socialapp.android.feature.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.socialapp.android.core.common.DateTimeUtils;
import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.model.UserProfile;
import com.socialapp.android.core.ui.base.BaseFragment;
import com.socialapp.android.core.ui.base.SimpleViewModelFactory;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.profile.adapter.UserPostAdapter;
import com.socialapp.android.feature.profile.databinding.FragmentProfileBinding;
import com.socialapp.android.feature.profile.viewmodel.FollowListViewModel;
import com.socialapp.android.feature.profile.viewmodel.ProfileViewModel;

public class ProfileFragment extends BaseFragment<FragmentProfileBinding> {

    private ProfileViewModel viewModel;
    private UserPostAdapter postAdapter;

    @NonNull
    public static ProfileFragment newInstance() {
        return new ProfileFragment();
    }

    @NonNull
    @Override
    protected FragmentProfileBinding inflateBinding(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container
    ) {
        return FragmentProfileBinding.inflate(inflater, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RepositoryProvider provider = (RepositoryProvider) requireActivity().getApplication();
        long selfId = provider.getAuthRepository().getCachedUserId();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() -> new ProfileViewModel(
                        selfId,
                        provider.getProfileRepository(),
                        provider.getPostRepository(),
                        provider.getAuthRepository()
                ))
        ).get(ProfileViewModel.class);

        setupRecycler();
        setupActions();
        setupObservers();
        updateAuthState();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateAuthState();
        if (viewModel.isLoggedIn()) {
            long selfId = viewModel.getCurrentUserId();
            viewModel.setTargetUserId(selfId);
            viewModel.refresh();
        }
    }

    private void setupRecycler() {
        postAdapter = new UserPostAdapter(post ->
                getNavigator().openPostDetail(requireContext(), post.getId()));
        getBinding().recyclerPosts.setLayoutManager(new LinearLayoutManager(requireContext()));
        getBinding().recyclerPosts.setNestedScrollingEnabled(false);
        getBinding().recyclerPosts.setAdapter(postAdapter);
    }

    private void setupActions() {
        getBinding().btnGoToLogin.setOnClickListener(v -> getNavigator().openLogin(requireContext()));
        getBinding().swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
        getBinding().btnEditProfile.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        getBinding().btnLogout.setOnClickListener(v -> confirmLogout());
        getBinding().btnLoadMorePosts.setOnClickListener(v -> viewModel.loadMorePosts());

        getBinding().layoutFollowers.setOnClickListener(v -> openFollowList(FollowListViewModel.MODE_FOLLOWERS));
        getBinding().layoutFollowing.setOnClickListener(v -> openFollowList(FollowListViewModel.MODE_FOLLOWING));
    }

    private void setupObservers() {
        viewModel.getProfile().observe(getViewLifecycleOwner(), result -> {
            if (result != null && result.getData() != null) {
                renderProfile(result.getData());
            } else if (result != null && result.isError() && result.getMessage() != null) {
                showSnackbar(result.getMessage());
            }
        });

        viewModel.getPosts().observe(getViewLifecycleOwner(), posts -> {
            postAdapter.submitList(posts);
            boolean empty = posts == null || posts.isEmpty();
            getBinding().tvEmptyPosts.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        viewModel.getHasMorePosts().observe(getViewLifecycleOwner(), hasMore ->
                getBinding().btnLoadMorePosts.setVisibility(Boolean.TRUE.equals(hasMore) ? View.VISIBLE : View.GONE));

        viewModel.getRefreshing().observe(getViewLifecycleOwner(), refreshing ->
                getBinding().swipeRefresh.setRefreshing(Boolean.TRUE.equals(refreshing)));

        viewModel.getFeedback().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                showSnackbar(msg);
            }
        });
    }

    private void renderProfile(@NonNull UserProfile profile) {
        FragmentProfileBinding binding = getBinding();
        ImageLoader.loadCover(binding.ivCover, profile.getCoverPhotoUrl());
        ImageLoader.loadAvatar(binding.ivAvatar, profile.getAvatarUrl());
        binding.tvName.setText(profile.getName());
        binding.tvRole.setText(profile.getRole() != null ? profile.getRole().toUpperCase() : "USER");

        String joined = DateTimeUtils.formatRelativeTime(profile.getCreatedAt());
        binding.tvJoinedAt.setText(joined.isEmpty() ? "" : getString(R.string.profile_joined_at, joined));

        binding.tvPostsCount.setText(String.valueOf(profile.getPostsCount()));
        binding.tvFollowersCount.setText(String.valueOf(profile.getFollowersCount()));
        binding.tvFollowingCount.setText(String.valueOf(profile.getFollowingCount()));
    }

    private void openFollowList(@NonNull String mode) {
        long userId = viewModel.getTargetUserId();
        if (userId <= 0L) {
            return;
        }
        Intent intent = new Intent(requireContext(), FollowListActivity.class);
        intent.putExtra(FollowListActivity.EXTRA_USER_ID, userId);
        intent.putExtra(FollowListActivity.EXTRA_MODE, mode);
        startActivity(intent);
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_logout)
                .setMessage(R.string.profile_logout_confirm)
                .setNegativeButton(R.string.profile_cancel, null)
                .setPositiveButton(R.string.profile_logout, (d, w) -> {
                    getBinding().btnLogout.setEnabled(false);
                    viewModel.logout().observe(getViewLifecycleOwner(), res -> {
                        if (res != null && !res.isLoading()) {
                            getNavigator().openLogin(requireContext());
                        }
                    });
                })
                .show();
    }

    private void updateAuthState() {
        boolean loggedIn = viewModel.isLoggedIn();
        getBinding().layoutGuestState.setVisibility(loggedIn ? View.GONE : View.VISIBLE);
        getBinding().swipeRefresh.setVisibility(loggedIn ? View.VISIBLE : View.GONE);
    }
}
