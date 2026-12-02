package com.socialapp.android.feature.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.ui.base.BaseActivity;
import com.socialapp.android.core.ui.base.SimpleViewModelFactory;
import com.socialapp.android.feature.profile.adapter.FollowUserAdapter;
import com.socialapp.android.feature.profile.databinding.ActivityFollowListBinding;
import com.socialapp.android.feature.profile.viewmodel.FollowListViewModel;

public class FollowListActivity extends BaseActivity<ActivityFollowListBinding> {

    public static final String EXTRA_USER_ID = "extra_user_id";
    public static final String EXTRA_MODE = "extra_mode";

    private FollowListViewModel viewModel;
    private FollowUserAdapter adapter;

    @NonNull
    @Override
    protected ActivityFollowListBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityFollowListBinding.inflate(inflater);
    }

    @Override
    protected void onViewReady(@Nullable Bundle savedInstanceState) {
        long userId = getIntent().getLongExtra(EXTRA_USER_ID, 0L);
        String mode = getIntent().getStringExtra(EXTRA_MODE);
        if (userId <= 0L) {
            finish();
            return;
        }
        String safeMode = FollowListViewModel.MODE_FOLLOWING.equals(mode)
                ? FollowListViewModel.MODE_FOLLOWING
                : FollowListViewModel.MODE_FOLLOWERS;

        getBinding().toolbar.setTitle(FollowListViewModel.MODE_FOLLOWING.equals(safeMode)
                ? R.string.profile_following_title
                : R.string.profile_followers_title);
        getBinding().toolbar.setNavigationOnClickListener(v -> finish());

        RepositoryProvider provider = (RepositoryProvider) getApplication();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() ->
                        new FollowListViewModel(userId, safeMode, provider.getProfileRepository()))
        ).get(FollowListViewModel.class);

        adapter = new FollowUserAdapter(user -> getNavigator().openUserProfile(this, user.getId()));
        LinearLayoutManager lm = new LinearLayoutManager(this);
        getBinding().recyclerUsers.setLayoutManager(lm);
        getBinding().recyclerUsers.setAdapter(adapter);
        getBinding().recyclerUsers.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy <= 0) return;
                int total = lm.getItemCount();
                int last = lm.findLastVisibleItemPosition();
                if (total > 0 && last >= total - 3) {
                    viewModel.loadNextPage();
                }
            }
        });

        getBinding().swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());

        viewModel.getUsers().observe(this, users -> {
            adapter.submitList(users);
            boolean empty = users == null || users.isEmpty();
            boolean refreshing = Boolean.TRUE.equals(viewModel.getRefreshing().getValue());
            getBinding().tvEmpty.setVisibility(empty && !refreshing ? View.VISIBLE : View.GONE);
        });

        viewModel.getRefreshing().observe(this, refreshing ->
                getBinding().swipeRefresh.setRefreshing(Boolean.TRUE.equals(refreshing)));

        viewModel.getLoadingMore().observe(this, loading ->
                getBinding().progressLoadMore.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(this, err -> {
            if (err != null && !err.isEmpty()) {
                showSnackbar(err);
            }
        });
    }
}
