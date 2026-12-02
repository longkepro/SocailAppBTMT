package com.socialapp.android.feature.feed.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.socialapp.android.core.common.DateTimeUtils;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.model.User;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.feed.databinding.ItemPostBinding;

public final class PostAdapter extends ListAdapter<Post, PostAdapter.PostViewHolder> {

    public interface Listener {
        void onPostClick(@NonNull Post post);
        void onAuthorClick(long userId);
        void onUpvoteClick(@NonNull Post post);
        void onDownvoteClick(@NonNull Post post);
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

    private final Listener listener;

    public PostAdapter(@NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPostBinding binding = ItemPostBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PostViewHolder(binding, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static final class PostViewHolder extends RecyclerView.ViewHolder {

        private final ItemPostBinding binding;
        private final Listener listener;

        PostViewHolder(@NonNull ItemPostBinding binding, @NonNull Listener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        void bind(@NonNull Post post) {
            User author = post.getAuthor();
            if (author != null) {
                binding.tvAuthorName.setText(author.getName());
                ImageLoader.loadAvatar(binding.ivAvatar, author.getAvatarUrl());
                View.OnClickListener authorClick = v -> listener.onAuthorClick(author.getId());
                binding.ivAvatar.setOnClickListener(authorClick);
                binding.tvAuthorName.setOnClickListener(authorClick);
            } else {
                binding.tvAuthorName.setText("");
                ImageLoader.loadAvatar(binding.ivAvatar, null);
                binding.ivAvatar.setOnClickListener(null);
                binding.tvAuthorName.setOnClickListener(null);
            }

            binding.tvTime.setText(DateTimeUtils.formatRelativeTime(post.getCreatedAt()));

            if (post.getCategory() != null && !post.getCategory().getName().isEmpty()) {
                binding.tvCategory.setVisibility(View.VISIBLE);
                binding.tvCategory.setText(post.getCategory().getName());
            } else {
                binding.tvCategory.setVisibility(View.GONE);
            }

            if (post.getSourceName() != null && !post.getSourceName().trim().isEmpty()) {
                binding.tvSourceBadge.setVisibility(View.VISIBLE);
                binding.tvSourceBadge.setText(post.getSourceName());
            } else {
                binding.tvSourceBadge.setVisibility(View.GONE);
            }

            binding.tvTitle.setText(post.getTitle());

            String thumb = post.getThumbnailUrl();
            if (thumb != null && !thumb.trim().isEmpty()) {
                binding.ivThumbnail.setVisibility(View.VISIBLE);
                ImageLoader.loadImage(binding.ivThumbnail, thumb);
            } else {
                binding.ivThumbnail.setVisibility(View.GONE);
            }

            binding.tvScore.setText(String.valueOf(post.getVoteScore()));
            binding.tvCommentsCount.setText(String.valueOf(post.getCommentsCount()));

            int primary = ContextCompat.getColor(itemView.getContext(), com.socialapp.android.core.ui.R.color.md_theme_primary);
            int error = ContextCompat.getColor(itemView.getContext(), com.socialapp.android.core.ui.R.color.md_theme_error);
            int neutral = ContextCompat.getColor(itemView.getContext(), com.socialapp.android.core.ui.R.color.md_theme_secondary);

            int upvoteColor = post.getUserVote() == 1 ? primary : neutral;
            int downvoteColor = post.getUserVote() == -1 ? error : neutral;
            ImageViewCompat.setImageTintList(binding.btnUpvote, ColorStateList.valueOf(upvoteColor));
            ImageViewCompat.setImageTintList(binding.btnDownvote, ColorStateList.valueOf(downvoteColor));

            binding.getRoot().setOnClickListener(v -> listener.onPostClick(post));
            binding.btnUpvote.setOnClickListener(v -> listener.onUpvoteClick(post));
            binding.btnDownvote.setOnClickListener(v -> listener.onDownvoteClick(post));
        }
    }
}
