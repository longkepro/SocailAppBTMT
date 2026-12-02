package com.socialapp.android.feature.profile.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.socialapp.android.core.model.User;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.profile.databinding.ItemFollowUserBinding;

public final class FollowUserAdapter extends ListAdapter<User, FollowUserAdapter.FollowUserViewHolder> {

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

    public FollowUserAdapter(@NonNull OnUserClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public FollowUserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFollowUserBinding binding = ItemFollowUserBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new FollowUserViewHolder(binding, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull FollowUserViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static final class FollowUserViewHolder extends RecyclerView.ViewHolder {

        private final ItemFollowUserBinding binding;
        private final OnUserClickListener listener;

        FollowUserViewHolder(@NonNull ItemFollowUserBinding binding, @NonNull OnUserClickListener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        void bind(@NonNull User user) {
            binding.tvName.setText(user.getName());
            ImageLoader.loadAvatar(binding.ivAvatar, user.getAvatarUrl());
            binding.getRoot().setOnClickListener(v -> listener.onUserClick(user));
        }
    }
}
