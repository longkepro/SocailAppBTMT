package com.socialapp.android.feature.chat;

import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.socialapp.android.core.data.di.RepositoryProvider;
import com.socialapp.android.core.ui.base.BaseActivity;
import com.socialapp.android.core.ui.base.SimpleViewModelFactory;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.chat.adapter.MessageAdapter;
import com.socialapp.android.feature.chat.databinding.ActivityChatRoomBinding;
import com.socialapp.android.feature.chat.viewmodel.ChatRoomViewModel;

public class ChatRoomActivity extends BaseActivity<ActivityChatRoomBinding> {

    public static final String EXTRA_RECEIVER_ID = "extra_receiver_id";
    public static final String EXTRA_RECEIVER_NAME = "extra_receiver_name";

    private long peerUserId;
    private ChatRoomViewModel viewModel;
    private MessageAdapter adapter;
    private LinearLayoutManager layoutManager;
    @Nullable
    private Uri pendingImageUri;
    private int lastMessageCount = 0;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;
                pendingImageUri = uri;
                getBinding().layoutPendingImage.setVisibility(View.VISIBLE);
                ImageLoader.loadImage(getBinding().ivPendingImage, uri.toString());
            });

    @NonNull
    @Override
    protected ActivityChatRoomBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityChatRoomBinding.inflate(inflater);
    }

    @Override
    protected void onViewReady(@Nullable Bundle savedInstanceState) {
        peerUserId = getIntent().getLongExtra(EXTRA_RECEIVER_ID, 0L);
        String peerName = getIntent().getStringExtra(EXTRA_RECEIVER_NAME);
        if (peerUserId <= 0L) {
            finish();
            return;
        }

        RepositoryProvider provider = (RepositoryProvider) getApplication();
        viewModel = new ViewModelProvider(
                this,
                new SimpleViewModelFactory<>(() -> new ChatRoomViewModel(
                        peerUserId,
                        provider.getChatRepository(),
                        provider.getUploadRepository(),
                        provider.getAuthRepository()
                ))
        ).get(ChatRoomViewModel.class);

        setupToolbar(peerName != null ? peerName : getString(R.string.chat_room_default_title));
        setupMessagesRecycler();
        setupComposer();
        setupObservers();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (viewModel != null) {
            viewModel.stopTypingNow();
        }
    }

    private void setupToolbar(@NonNull String peerName) {
        getBinding().toolbar.setTitle(peerName);
        getBinding().toolbar.setNavigationOnClickListener(v -> finish());
        getBinding().toolbar.setOnClickListener(v ->
                getNavigator().openUserProfile(this, peerUserId));
    }

    private void setupMessagesRecycler() {
        adapter = new MessageAdapter(viewModel.getCurrentUserId(), this::showImagePreviewDialog);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);

        getBinding().recyclerMessages.setLayoutManager(layoutManager);
        getBinding().recyclerMessages.setAdapter(adapter);
        getBinding().recyclerMessages.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                int firstVisible = layoutManager.findFirstVisibleItemPosition();
                if (dy < 0 && firstVisible == 0 && adapter.getItemCount() > 0) {
                    viewModel.loadOlderMessages();
                }
                if (isNearBottom()) {
                    getBinding().btnNewMessages.setVisibility(View.GONE);
                }
            }
        });

        getBinding().btnNewMessages.setOnClickListener(v -> scrollToBottom());
    }

    private void setupComposer() {
        getBinding().btnPickImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        getBinding().btnRemoveImage.setOnClickListener(v -> clearPendingImage());

        getBinding().etMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.onTypingActivity(s != null && s.toString().trim().length() > 0);
            }
        });

        getBinding().btnSend.setOnClickListener(v -> {
            String text = getBinding().etMessage.getText() != null
                    ? getBinding().etMessage.getText().toString()
                    : "";
            viewModel.sendMessage(this, text, pendingImageUri, () -> {
                getBinding().etMessage.setText("");
                clearPendingImage();
                scrollToBottom();
            });
        });
    }

    private void setupObservers() {
        viewModel.observeMessages().observe(this, messages -> {
            if (messages == null) {
                return;
            }
            boolean wasNearBottom = lastMessageCount == 0 || isNearBottom();
            int prevCount = lastMessageCount;
            lastMessageCount = messages.size();

            adapter.submitList(messages, () -> {
                if (wasNearBottom) {
                    scrollToBottom();
                } else if (messages.size() > prevCount) {
                    getBinding().btnNewMessages.setVisibility(View.VISIBLE);
                }
            });
            viewModel.markIncomingReadIfNeeded(messages);
        });

        viewModel.observePeerOnline().observe(this, online -> updateSubtitle());
        viewModel.observePeerTyping().observe(this, typing -> updateSubtitle());

        viewModel.getLoadingHistory().observe(this, loading ->
                getBinding().progressHistory.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));

        viewModel.getSending().observe(this, sending -> {
            boolean busy = Boolean.TRUE.equals(sending);
            getBinding().btnSend.setEnabled(!busy);
            getBinding().btnPickImage.setEnabled(!busy);
            getBinding().progressSending.setVisibility(busy ? View.VISIBLE : View.GONE);
        });

        viewModel.getError().observe(this, err -> {
            if (err != null && !err.isEmpty()) {
                showSnackbar(err);
            }
        });
    }

    private void updateSubtitle() {
        boolean typing = Boolean.TRUE.equals(viewModel.observePeerTyping().getValue());
        boolean online = Boolean.TRUE.equals(viewModel.observePeerOnline().getValue());
        if (typing) {
            getBinding().toolbar.setSubtitle(R.string.chat_status_typing);
        } else if (online) {
            getBinding().toolbar.setSubtitle(R.string.chat_status_online);
        } else {
            getBinding().toolbar.setSubtitle(null);
        }
    }

    private boolean isNearBottom() {
        int total = adapter.getItemCount();
        if (total == 0) {
            return true;
        }
        int lastVisible = layoutManager.findLastVisibleItemPosition();
        return lastVisible >= total - 2;
    }

    private void scrollToBottom() {
        int count = adapter.getItemCount();
        if (count > 0) {
            getBinding().recyclerMessages.scrollToPosition(count - 1);
        }
        getBinding().btnNewMessages.setVisibility(View.GONE);
    }

    private void clearPendingImage() {
        pendingImageUri = null;
        getBinding().layoutPendingImage.setVisibility(View.GONE);
        getBinding().ivPendingImage.setImageDrawable(null);
    }

    private void showImagePreviewDialog(@NonNull String imageUrl) {
        ImageView preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setPadding(16, 16, 16, 16);
        Glide.with(this).load(imageUrl).fitCenter().into(preview);
        new MaterialAlertDialogBuilder(this)
                .setView(preview)
                .setPositiveButton(R.string.chat_close, null)
                .show();
    }
}
