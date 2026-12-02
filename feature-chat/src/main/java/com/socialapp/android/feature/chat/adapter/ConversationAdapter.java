package com.socialapp.android.feature.chat.adapter;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.socialapp.android.core.common.DateTimeUtils;
import com.socialapp.android.core.model.ChatMessage;
import com.socialapp.android.core.model.Conversation;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.chat.databinding.ItemConversationBinding;
import com.socialapp.android.feature.chat.util.ChatPreviewFormatter;

public final class ConversationAdapter extends ListAdapter<Conversation, ConversationAdapter.ConversationViewHolder> {

    public interface OnConversationClickListener {
        void onConversationClick(@NonNull Conversation conversation);
    }

    private static final DiffUtil.ItemCallback<Conversation> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Conversation>() {
                @Override
                public boolean areItemsTheSame(@NonNull Conversation oldItem, @NonNull Conversation newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Conversation oldItem, @NonNull Conversation newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final long currentUserId;
    private final OnConversationClickListener listener;

    public ConversationAdapter(long currentUserId, @NonNull OnConversationClickListener listener) {
        super(DIFF_CALLBACK);
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemConversationBinding binding = ItemConversationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ConversationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ConversationViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    final class ConversationViewHolder extends RecyclerView.ViewHolder {

        private final ItemConversationBinding binding;

        ConversationViewHolder(@NonNull ItemConversationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Conversation conv) {
            ImageLoader.loadAvatar(binding.ivAvatar, conv.getOtherUser().getAvatarUrl());
            binding.viewOnlineDot.setVisibility(conv.isOnline() ? View.VISIBLE : View.GONE);
            binding.tvUserName.setText(conv.getOtherUser().getName());

            ChatMessage lastMessage = conv.getLastMessage();
            binding.tvLastMessage.setText(ChatPreviewFormatter.formatLastMessagePreview(lastMessage, currentUserId));
            binding.tvTime.setText(lastMessage != null
                    ? DateTimeUtils.formatRelativeTime(lastMessage.getCreatedAt())
                    : "");

            boolean unread = conv.hasUnread(currentUserId);
            binding.viewUnreadDot.setVisibility(unread ? View.VISIBLE : View.GONE);
            binding.tvUserName.setTypeface(null, unread ? Typeface.BOLD : Typeface.NORMAL);
            binding.tvLastMessage.setTypeface(null, unread ? Typeface.BOLD : Typeface.NORMAL);

            binding.getRoot().setOnClickListener(v -> listener.onConversationClick(conv));
        }
    }
}
