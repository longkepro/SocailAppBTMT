package com.socialapp.android.feature.feed.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.socialapp.android.core.model.User;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.feed.databinding.ItemUserSearchBinding;

public final class UserSearchAdapter extends ListAdapter<User, UserSearchAdapter.UserViewHolder> {

    public interface OnUserClickListener {
        void onUserClick(@NonNull User user);
    }

    private static final DiffUtil.ItemCallback<User> DIFF_CALLBACK = new DiffUtil.ItemCallback<User>() {
        @Override
        public boolean areItemsTheSame(@NonNull User oldItem, @NonNull User newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull User oldItem, @NonNull User newItem) {
            return oldItem.equals(newItem);
        }
    };

    private final OnUserClickListener listener;

    public UserSearchAdapter(@NonNull OnUserClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemUserSearchBinding binding = ItemUserSearchBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new UserViewHolder(binding, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static final class UserViewHolder extends RecyclerView.ViewHolder {

        private final ItemUserSearchBinding binding;
        private final OnUserClickListener listener;

        UserViewHolder(@NonNull ItemUserSearchBinding binding, @NonNull OnUserClickListener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        void bind(@NonNull User user) {
            binding.tvUserName.setText(user.getName());
            ImageLoader.loadAvatar(binding.ivUserAvatar, user.getAvatarUrl());
            binding.getRoot().setOnClickListener(v -> listener.onUserClick(user));
        }
    }
}
