package com.socialapp.android.feature.feed;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.tabs.TabLayout;
import com.socialapp.android.core.common.Debouncer;
import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.ui.base.BaseActivity;
import com.socialapp.android.core.ui.base.SimpleViewModelFactory;
import com.socialapp.android.feature.feed.adapter.PostAdapter;
import com.socialapp.android.feature.feed.adapter.UserSearchAdapter;
import com.socialapp.android.feature.feed.databinding.ActivitySearchBinding;
import com.socialapp.android.feature.feed.viewmodel.SearchViewModel;

public class SearchActivity extends BaseActivity<ActivitySearchBinding> {

    private static final long SEARCH_DEBOUNCE_MS = 400L;

    private SearchViewModel viewModel;
    private PostAdapter postAdapter;
    private UserSearchAdapter userAdapter;
    private final Debouncer debouncer = new Debouncer();
    private int currentTab = 0;

    @NonNull
    @Override
    protected ActivitySearchBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivitySearchBinding.inflate(inflater);
    }

    @Override
    protected void onViewReady(@Nullable Bundle savedInstanceState) {
        RepositoryProvider provider = (RepositoryProvider) getApplication();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() ->
                        new SearchViewModel(provider.getPostRepository(), provider.getProfileRepository()))
        ).get(SearchViewModel.class);

        getBinding().toolbar.setNavigationOnClickListener(v -> finish());
        setupAdapters();
        setupTabs();
        setupSearchInput();
        setupObservers();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        debouncer.cancel();
    }

    private void setupAdapters() {
        postAdapter = new PostAdapter(new PostAdapter.Listener() {
            @Override
            public void onPostClick(@NonNull Post post) {
                getNavigator().openPostDetail(SearchActivity.this, post.getId());
            }

            @Override
            public void onAuthorClick(long userId) {
                getNavigator().openUserProfile(SearchActivity.this, userId);
            }

            @Override
            public void onUpvoteClick(@NonNull Post post) {
                getNavigator().openPostDetail(SearchActivity.this, post.getId());
            }

            @Override
            public void onDownvoteClick(@NonNull Post post) {
                getNavigator().openPostDetail(SearchActivity.this, post.getId());
            }
        });

        userAdapter = new UserSearchAdapter(user ->
                getNavigator().openUserProfile(SearchActivity.this, user.getId()));

        getBinding().recyclerResults.setLayoutManager(new LinearLayoutManager(this));
        getBinding().recyclerResults.setAdapter(postAdapter);
    }

    private void setupTabs() {
        getBinding().tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                getBinding().recyclerResults.setAdapter(currentTab == 0 ? postAdapter : userAdapter);
                triggerSearchNow();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    private void setupSearchInput() {
        getBinding().etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                debouncer.debounce(SearchActivity.this::triggerSearchNow, SEARCH_DEBOUNCE_MS);
            }
        });
    }

    private void triggerSearchNow() {
        String query = getBinding().etSearch.getText() != null
                ? getBinding().etSearch.getText().toString()
                : "";
        viewModel.search(query, currentTab);
    }

    private void setupObservers() {
        viewModel.getLoading().observe(this, loading ->
                getBinding().progressBar.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));

        viewModel.getPostResults().observe(this, posts -> {
            postAdapter.submitList(posts);
            updateEmptyState();
        });

        viewModel.getUserResults().observe(this, users -> {
            userAdapter.submitList(users);
            updateEmptyState();
        });

        viewModel.getError().observe(this, err -> {
            if (err != null && !err.isEmpty()) {
                getBinding().tvStatus.setVisibility(View.VISIBLE);
                getBinding().tvStatus.setText(err);
            } else {
                updateEmptyState();
            }
        });
    }

    private void updateEmptyState() {
        String query = getBinding().etSearch.getText() != null
                ? getBinding().etSearch.getText().toString().trim()
                : "";
        if (query.isEmpty()) {
            getBinding().tvStatus.setVisibility(View.VISIBLE);
            getBinding().tvStatus.setText(R.string.search_hint_empty);
            return;
        }
        String err = viewModel.getError().getValue();
        if (err != null && !err.isEmpty()) {
            return;
        }
        boolean isEmpty = currentTab == 0
                ? postAdapter.getItemCount() == 0
                : userAdapter.getItemCount() == 0;
        boolean loading = Boolean.TRUE.equals(viewModel.getLoading().getValue());
        if (isEmpty && !loading) {
            getBinding().tvStatus.setVisibility(View.VISIBLE);
            getBinding().tvStatus.setText(R.string.search_no_results);
        } else {
            getBinding().tvStatus.setVisibility(View.GONE);
        }
    }
}
