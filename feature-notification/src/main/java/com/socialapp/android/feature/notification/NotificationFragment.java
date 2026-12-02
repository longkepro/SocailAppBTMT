package com.socialapp.android.feature.notification;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.ui.base.BaseFragment;
import com.socialapp.android.core.ui.base.SimpleViewModelFactory;
import com.socialapp.android.feature.notification.adapter.NotificationAdapter;
import com.socialapp.android.feature.notification.databinding.FragmentNotificationBinding;
import com.socialapp.android.feature.notification.viewmodel.NotificationViewModel;

public class NotificationFragment extends BaseFragment<FragmentNotificationBinding> {

    private NotificationViewModel viewModel;
    private NotificationAdapter adapter;

    @NonNull
    public static NotificationFragment newInstance() {
        return new NotificationFragment();
    }

    @NonNull
    @Override
    protected FragmentNotificationBinding inflateBinding(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container
    ) {
        return FragmentNotificationBinding.inflate(inflater, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RepositoryProvider provider = (RepositoryProvider) requireActivity().getApplication();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() ->
                        new NotificationViewModel(provider.getNotificationRepository(), provider.getAuthRepository()))
        ).get(NotificationViewModel.class);

        setupToolbar();
        setupRecycler();
        setupObservers();

        getBinding().btnGoToLogin.setOnClickListener(v -> getNavigator().openLogin(requireContext()));
        updateAuthVisibility();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateAuthVisibility();
    }

    private void setupToolbar() {
        getBinding().toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_mark_all_read) {
                viewModel.markAllRead();
                return true;
            }
            return false;
        });
    }

    private void setupRecycler() {
        adapter = new NotificationAdapter(notif -> {
            if (notif.getPostId() != null && notif.getPostId() > 0L) {
                getNavigator().openPostDetail(requireContext(), notif.getPostId());
            } else if (notif.getSender() != null && notif.getSender().getId() > 0L) {
                getNavigator().openUserProfile(requireContext(), notif.getSender().getId());
            }
        });

        LinearLayoutManager lm = new LinearLayoutManager(requireContext());
        getBinding().recyclerNotifications.setLayoutManager(lm);
        getBinding().recyclerNotifications.setAdapter(adapter);
        getBinding().recyclerNotifications.addOnScrollListener(new RecyclerView.OnScrollListener() {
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

    private void setupObservers() {
        viewModel.getNotifications().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            boolean refreshing = Boolean.TRUE.equals(viewModel.getRefreshing().getValue());
            getBinding().tvEmpty.setVisibility(empty && !refreshing ? View.VISIBLE : View.GONE);
        });

        viewModel.getRefreshing().observe(getViewLifecycleOwner(), refreshing ->
                getBinding().swipeRefresh.setRefreshing(Boolean.TRUE.equals(refreshing)));

        viewModel.getLoadingMore().observe(getViewLifecycleOwner(), loading ->
                getBinding().progressLoadMore.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null && !err.isEmpty()) {
                showSnackbar(err);
            }
        });
    }

    private void updateAuthVisibility() {
        boolean loggedIn = viewModel.isLoggedIn();
        getBinding().layoutGuestState.setVisibility(loggedIn ? View.GONE : View.VISIBLE);
        getBinding().layoutContent.setVisibility(loggedIn ? View.VISIBLE : View.GONE);
        getBinding().toolbar.getMenu().setGroupVisible(0, loggedIn);
    }
}
