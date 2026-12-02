package com.socialapp.android.feature.chat;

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
import com.socialapp.android.feature.chat.adapter.ConversationAdapter;
import com.socialapp.android.feature.chat.databinding.FragmentConversationListBinding;
import com.socialapp.android.feature.chat.viewmodel.ConversationListViewModel;

public class ConversationListFragment extends BaseFragment<FragmentConversationListBinding> {

    private ConversationListViewModel viewModel;
    private ConversationAdapter adapter;

    @NonNull
    public static ConversationListFragment newInstance() {
        return new ConversationListFragment();
    }

    @NonNull
    @Override
    protected FragmentConversationListBinding inflateBinding(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container
    ) {
        return FragmentConversationListBinding.inflate(inflater, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RepositoryProvider provider = (RepositoryProvider) requireActivity().getApplication();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() ->
                        new ConversationListViewModel(provider.getChatRepository(), provider.getAuthRepository()))
        ).get(ConversationListViewModel.class);

        setupToolbar();
        setupRecycler();
        setupAuthStates();
        setupObservers();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateStateContainers();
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

    private void setupRecycler() {
        adapter = new ConversationAdapter(viewModel.getCurrentUserId(), conv ->
                getNavigator().openChatRoom(
                        requireContext(),
                        conv.getOtherUser().getId(),
                        conv.getOtherUser().getName()
                ));

        LinearLayoutManager lm = new LinearLayoutManager(requireContext());
        getBinding().recyclerConversations.setLayoutManager(lm);
        getBinding().recyclerConversations.setAdapter(adapter);
        getBinding().recyclerConversations.addOnScrollListener(new RecyclerView.OnScrollListener() {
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

    private void setupAuthStates() {
        getBinding().btnGoToLogin.setOnClickListener(v -> getNavigator().openLogin(requireContext()));

        getBinding().btnResendVerify.setOnClickListener(v -> {
            getBinding().btnResendVerify.setEnabled(false);
            viewModel.resendVerificationEmail().observe(getViewLifecycleOwner(), res -> {
                if (res == null || res.isLoading()) {
                    return;
                }
                getBinding().btnResendVerify.setEnabled(true);
                if (res.isSuccess() && res.getData() != null) {
                    showSnackbar(res.getData());
                } else if (res.isError() && res.getMessage() != null) {
                    showSnackbar(res.getMessage());
                }
            });
        });

        getBinding().btnRecheckVerify.setOnClickListener(v -> viewModel.recheckVerification());
    }

    private void setupObservers() {
        viewModel.observeConversations().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            boolean refreshing = Boolean.TRUE.equals(viewModel.getRefreshing().getValue());
            getBinding().tvEmpty.setVisibility(empty && !refreshing ? View.VISIBLE : View.GONE);
        });

        viewModel.getRefreshing().observe(getViewLifecycleOwner(), refreshing ->
                getBinding().swipeRefresh.setRefreshing(Boolean.TRUE.equals(refreshing)));

        viewModel.getLoadingMore().observe(getViewLifecycleOwner(), loading ->
                getBinding().progressLoadMore.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));

        viewModel.getEmailUnverified().observe(getViewLifecycleOwner(), unverified -> updateStateContainers());

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null && !err.isEmpty()) {
                showSnackbar(err);
            }
        });
    }

    private void updateStateContainers() {
        if (!viewModel.isLoggedIn()) {
            getBinding().layoutGuestState.setVisibility(View.VISIBLE);
            getBinding().layoutUnverifiedState.setVisibility(View.GONE);
            getBinding().layoutVerifiedContent.setVisibility(View.GONE);
            return;
        }
        boolean unverified = Boolean.TRUE.equals(viewModel.getEmailUnverified().getValue())
                || !viewModel.isEmailVerified();
        getBinding().layoutGuestState.setVisibility(View.GONE);
        getBinding().layoutUnverifiedState.setVisibility(unverified ? View.VISIBLE : View.GONE);
        getBinding().layoutVerifiedContent.setVisibility(unverified ? View.GONE : View.VISIBLE);
    }
}
