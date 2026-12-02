package com.socialapp.android.feature.feed;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.model.Advertisement;
import com.socialapp.android.core.model.Category;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.ui.base.BaseFragment;
import com.socialapp.android.core.ui.base.SimpleViewModelFactory;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.feed.adapter.PostAdapter;
import com.socialapp.android.feature.feed.databinding.FragmentFeedBinding;
import com.socialapp.android.feature.feed.viewmodel.FeedViewModel;

import java.util.List;

public class FeedFragment extends BaseFragment<FragmentFeedBinding> {

    private FeedViewModel viewModel;
    private PostAdapter postAdapter;
    private boolean categoriesPopulated = false;

    @NonNull
    public static FeedFragment newInstance() {
        return new FeedFragment();
    }

    @NonNull
    @Override
    protected FragmentFeedBinding inflateBinding(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container
    ) {
        return FragmentFeedBinding.inflate(inflater, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RepositoryProvider provider = (RepositoryProvider) requireActivity().getApplication();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() ->
                        new FeedViewModel(provider.getPostRepository(), provider.getAuthRepository()))
        ).get(FeedViewModel.class);

        setupToolbar();
        setupRecyclerView();
        setupFilters();
        setupObservers();

        getBinding().fabCreatePost.setOnClickListener(v -> {
            if (!viewModel.isLoggedIn()) {
                showSnackbar(getString(R.string.feed_login_required));
                return;
            }
            getNavigator().openCreatePost(requireContext());
        });

        getBinding().btnRetry.setOnClickListener(v -> viewModel.refresh());
    }

    private void setupToolbar() {
        getBinding().toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_search) {
                getNavigator().openSearch(requireContext());
                return true;
            }
            return false;
        });
    }

    private void setupRecyclerView() {
        postAdapter = new PostAdapter(new PostAdapter.Listener() {
            @Override
            public void onPostClick(@NonNull Post post) {
                getNavigator().openPostDetail(requireContext(), post.getId());
            }

            @Override
            public void onAuthorClick(long userId) {
                getNavigator().openUserProfile(requireContext(), userId);
            }

            @Override
            public void onUpvoteClick(@NonNull Post post) {
                viewModel.votePost(post, true);
            }

            @Override
            public void onDownvoteClick(@NonNull Post post) {
                viewModel.votePost(post, false);
            }
        });

        LinearLayoutManager lm = new LinearLayoutManager(requireContext());
        getBinding().recyclerPosts.setLayoutManager(lm);
        getBinding().recyclerPosts.setAdapter(postAdapter);
        getBinding().recyclerPosts.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy <= 0) {
                    return;
                }
                int total = lm.getItemCount();
                int lastVisible = lm.findLastVisibleItemPosition();
                if (total > 0 && lastVisible >= total - 3) {
                    viewModel.loadNextPage();
                }
            }
        });

        getBinding().swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
    }

    private void setupFilters() {
        getBinding().chipAll.setOnClickListener(v -> viewModel.setFeedType("all"));
        getBinding().chipFollowing.setOnClickListener(v -> {
            if (!viewModel.isLoggedIn()) {
                getBinding().chipAll.setChecked(true);
                showSnackbar(getString(R.string.feed_login_required));
                return;
            }
            viewModel.setFeedType("following");
        });

        getBinding().chipNewest.setOnClickListener(v -> viewModel.setSort("newest"));
        getBinding().chipHot.setOnClickListener(v -> viewModel.setSort("hot"));
    }

    private void setupObservers() {
        viewModel.getPosts().observe(getViewLifecycleOwner(), posts -> {
            postAdapter.submitList(posts);
            boolean empty = posts == null || posts.isEmpty();
            boolean refreshing = Boolean.TRUE.equals(viewModel.getRefreshing().getValue());
            getBinding().tvEmpty.setVisibility(empty && !refreshing ? View.VISIBLE : View.GONE);
            if (!empty) {
                getBinding().layoutError.setVisibility(View.GONE);
            }
        });

        viewModel.getRefreshing().observe(getViewLifecycleOwner(), refreshing -> {
            getBinding().swipeRefresh.setRefreshing(Boolean.TRUE.equals(refreshing));
            if (Boolean.TRUE.equals(refreshing)) {
                getBinding().layoutError.setVisibility(View.GONE);
            }
        });

        viewModel.getLoadingMore().observe(getViewLifecycleOwner(), loading ->
                getBinding().progressLoadMore.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err == null || err.isEmpty()) {
                return;
            }
            if (postAdapter.getItemCount() == 0) {
                getBinding().layoutError.setVisibility(View.VISIBLE);
                getBinding().tvErrorMessage.setText(err);
                getBinding().tvEmpty.setVisibility(View.GONE);
            } else {
                showSnackbar(err);
            }
        });

        viewModel.getCategories().observe(getViewLifecycleOwner(), this::renderCategoryChips);
        viewModel.getFeaturedAd().observe(getViewLifecycleOwner(), this::renderAd);
    }

    private void renderCategoryChips(@Nullable List<Category> categories) {
        if (categoriesPopulated || categories == null || categories.isEmpty()) {
            return;
        }
        categoriesPopulated = true;
        getBinding().chipGroupCategories.removeAllViews();

        Chip allCatChip = new Chip(requireContext());
        allCatChip.setText(R.string.feed_all_categories);
        allCatChip.setCheckable(true);
        allCatChip.setChecked(viewModel.getSelectedCategoryId() == null);
        allCatChip.setOnClickListener(v -> viewModel.setSelectedCategoryId(null));
        getBinding().chipGroupCategories.addView(allCatChip);

        for (Category category : categories) {
            Chip chip = new Chip(requireContext());
            chip.setText(category.getName());
            chip.setCheckable(true);
            chip.setChecked(Long.valueOf(category.getId()).equals(viewModel.getSelectedCategoryId()));
            chip.setOnClickListener(v -> viewModel.setSelectedCategoryId(category.getId()));
            getBinding().chipGroupCategories.addView(chip);
        }
    }

    private void renderAd(@Nullable Advertisement ad) {
        if (ad == null || ad.getImageUrl() == null || ad.getImageUrl().trim().isEmpty()) {
            getBinding().cardAd.setVisibility(View.GONE);
            return;
        }
        getBinding().cardAd.setVisibility(View.VISIBLE);
        ImageLoader.loadImage(getBinding().ivAdBanner, ad.getImageUrl());
        getBinding().cardAd.setOnClickListener(v -> {
            String link = ad.getLinkUrl();
            if (link != null && !link.trim().isEmpty()) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link.trim())));
                } catch (RuntimeException ignored) {
                }
            }
        });
    }
}
