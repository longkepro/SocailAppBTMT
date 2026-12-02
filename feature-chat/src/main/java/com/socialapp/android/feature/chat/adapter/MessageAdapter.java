package com.socialapp.android.feature.chat.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.socialapp.android.core.common.DateTimeUtils;
import com.socialapp.android.core.model.ChatMessage;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.chat.databinding.ItemMessageIncomingBinding;
import com.socialapp.android.feature.chat.databinding.ItemMessageOutgoingBinding;

public final class MessageAdapter extends ListAdapter<ChatMessage, RecyclerView.ViewHolder> {

    public interface OnImageClickListener {
        void onImageClick(@NonNull String imageUrl);
    }

    private static final int VIEW_TYPE_OUTGOING = 1;
    private static final int VIEW_TYPE_INCOMING = 2;

    private static final DiffUtil.ItemCallback<ChatMessage> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<ChatMessage>() {
                @Override
                public boolean areItemsTheSame(@NonNull ChatMessage oldItem, @NonNull ChatMessage newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull ChatMessage oldItem, @NonNull ChatMessage newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final long currentUserId;
    private final OnImageClickListener imageClickListener;

    public MessageAdapter(long currentUserId, @NonNull OnImageClickListener imageClickListener) {
        super(DIFF_CALLBACK);
        this.currentUserId = currentUserId;
        this.imageClickListener = imageClickListener;
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage item = getItem(position);
        return item.getSenderId() == currentUserId ? VIEW_TYPE_OUTGOING : VIEW_TYPE_INCOMING;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_OUTGOING) {
            return new OutgoingViewHolder(ItemMessageOutgoingBinding.inflate(inflater, parent, false));
        }
        return new IncomingViewHolder(ItemMessageIncomingBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage msg = getItem(position);
        if (holder instanceof OutgoingViewHolder) {
            ((OutgoingViewHolder) holder).bind(msg, imageClickListener);
        } else if (holder instanceof IncomingViewHolder) {
            ((IncomingViewHolder) holder).bind(msg, imageClickListener);
        }
    }

    static void bindCommonFields(
            @NonNull ChatMessage msg,
            @NonNull TextView tvMessage,
            @NonNull ImageView ivImage,
            @NonNull TextView tvTime,
            @NonNull OnImageClickListener imageClickListener
    ) {
        String text = msg.getContent() != null ? msg.getContent().trim() : "";
        if (!text.isEmpty()) {
            tvMessage.setVisibility(View.VISIBLE);
            tvMessage.setText(text);
        } else {
            tvMessage.setVisibility(View.GONE);
        }

        String imageUrl = msg.getImageUrl() != null ? msg.getImageUrl().trim() : "";
        if (!imageUrl.isEmpty()) {
            ivImage.setVisibility(View.VISIBLE);
            ImageLoader.loadImage(ivImage, imageUrl);
            ivImage.setOnClickListener(v -> imageClickListener.onImageClick(imageUrl));
        } else {
            ivImage.setVisibility(View.GONE);
            ivImage.setOnClickListener(null);
        }

        tvTime.setText(DateTimeUtils.formatRelativeTime(msg.getCreatedAt()));
    }

    static final class OutgoingViewHolder extends RecyclerView.ViewHolder {
        private final ItemMessageOutgoingBinding binding;

        OutgoingViewHolder(@NonNull ItemMessageOutgoingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull ChatMessage msg, @NonNull OnImageClickListener listener) {
            bindCommonFields(msg, binding.tvMessage, binding.ivMessageImage, binding.tvTime, listener);
        }
    }

    static final class IncomingViewHolder extends RecyclerView.ViewHolder {
        private final ItemMessageIncomingBinding binding;

        IncomingViewHolder(@NonNull ItemMessageIncomingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull ChatMessage msg, @NonNull OnImageClickListener listener) {
            bindCommonFields(msg, binding.tvMessage, binding.ivMessageImage, binding.tvTime, listener);
        }
    }
}
