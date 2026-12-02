package com.socialapp.android.feature.profile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.socialapp.android.core.common.DateTimeUtils;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.profile.R;
import com.socialapp.android.feature.profile.databinding.ItemProfilePostBinding;

public final class UserPostAdapter extends ListAdapter<Post, UserPostAdapter.PostViewHolder> {

    public interface OnPostClickListener {
        void onPostClick(@NonNull Post post);
    }

    private static final DiffUtil.ItemCallback<Post> DIFF_CALLBACK = new DiffUtil.ItemCallback<Post>() {
        @Override
        public boolean areItemsTheSame(@NonNull Post oldItem, @NonNull Post newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Post oldItem, @NonNull Post newItem) {
            return oldItem.equals(newItem);
        }
    };

    private final OnPostClickListener listener;

    public UserPostAdapter(@NonNull OnPostClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProfilePostBinding binding = ItemProfilePostBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PostViewHolder(binding, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static final class PostViewHolder extends RecyclerView.ViewHolder {

        private final ItemProfilePostBinding binding;
        private final OnPostClickListener listener;

        PostViewHolder(@NonNull ItemProfilePostBinding binding, @NonNull OnPostClickListener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        void bind(@NonNull Post post) {
            binding.tvTitle.setText(post.getTitle());
            binding.tvTime.setText(DateTimeUtils.formatRelativeTime(post.getCreatedAt()));

            if (post.getCategory() != null && !post.getCategory().getName().isEmpty()) {
                binding.tvCategory.setVisibility(View.VISIBLE);
                binding.tvCategory.setText(post.getCategory().getName());
            } else {
                binding.tvCategory.setVisibility(View.GONE);
            }

            if (post.getThumbnailUrl() != null && !post.getThumbnailUrl().trim().isEmpty()) {
                binding.ivThumbnail.setVisibility(View.VISIBLE);
                ImageLoader.loadImage(binding.ivThumbnail, post.getThumbnailUrl());
            } else {
                binding.ivThumbnail.setVisibility(View.GONE);
            }

            binding.tvStats.setText(itemView.getContext().getString(
                    R.string.profile_post_stats,
                    post.getVoteScore(),
                    post.getCommentsCount()
            ));
            binding.getRoot().setOnClickListener(v -> listener.onPostClick(post));
        }
    }
}
