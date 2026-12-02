package com.socialapp.android.feature.notification.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.socialapp.android.core.common.DateTimeUtils;
import com.socialapp.android.core.model.UserNotification;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.notification.databinding.ItemNotificationBinding;
import com.socialapp.android.feature.notification.util.NotificationTextFormatter;

public final class NotificationAdapter extends ListAdapter<UserNotification, NotificationAdapter.NotificationViewHolder> {

    public interface OnNotificationClickListener {
        void onNotificationClick(@NonNull UserNotification notification);
    }

    private static final DiffUtil.ItemCallback<UserNotification> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<UserNotification>() {
                @Override
                public boolean areItemsTheSame(@NonNull UserNotification oldItem, @NonNull UserNotification newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull UserNotification oldItem, @NonNull UserNotification newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final OnNotificationClickListener listener;

    public NotificationAdapter(@NonNull OnNotificationClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotificationBinding binding = ItemNotificationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new NotificationViewHolder(binding, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static final class NotificationViewHolder extends RecyclerView.ViewHolder {

        private final ItemNotificationBinding binding;
        private final OnNotificationClickListener listener;

        NotificationViewHolder(
                @NonNull ItemNotificationBinding binding,
                @NonNull OnNotificationClickListener listener
        ) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        void bind(@NonNull UserNotification item) {
            String avatar = item.getSender() != null ? item.getSender().getAvatarUrl() : null;
            ImageLoader.loadAvatar(binding.ivAvatar, avatar);
            binding.tvMessage.setText(NotificationTextFormatter.formatMessage(item));
            binding.tvTime.setText(DateTimeUtils.formatRelativeTime(item.getCreatedAt()));

            boolean unread = !item.isRead();
            binding.viewUnreadDot.setVisibility(unread ? View.VISIBLE : View.GONE);
            int bgColor = ContextCompat.getColor(
                    itemView.getContext(),
                    unread ? com.socialapp.android.core.ui.R.color.md_theme_primary_container
                           : com.socialapp.android.core.ui.R.color.md_theme_surface
            );
            binding.getRoot().setBackgroundColor(bgColor);
            binding.getRoot().setOnClickListener(v -> listener.onNotificationClick(item));
        }
    }
}
