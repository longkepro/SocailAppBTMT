package com.socialapp.android.feature.post.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.socialapp.android.core.common.DateTimeUtils;
import com.socialapp.android.core.model.Comment;
import com.socialapp.android.core.model.User;
import com.socialapp.android.core.ui.image.ImageLoader;
import com.socialapp.android.feature.post.R;
import com.socialapp.android.feature.post.databinding.ItemCommentBinding;

import java.util.Objects;

public final class CommentAdapter extends ListAdapter<CommentAdapter.CommentDisplayItem, CommentAdapter.CommentViewHolder> {

    public static final class CommentDisplayItem {
        @NonNull
        public final Comment comment;
        public final boolean isReply;
        public final boolean repliesLoaded;
        public final boolean loadingReplies;

        public CommentDisplayItem(
                @NonNull Comment comment,
                boolean isReply,
                boolean repliesLoaded,
                boolean loadingReplies
        ) {
            this.comment = comment;
            this.isReply = isReply;
            this.repliesLoaded = repliesLoaded;
            this.loadingReplies = loadingReplies;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CommentDisplayItem)) return false;
            CommentDisplayItem that = (CommentDisplayItem) o;
            return isReply == that.isReply
                    && repliesLoaded == that.repliesLoaded
                    && loadingReplies == that.loadingReplies
                    && comment.equals(that.comment);
        }

        @Override
        public int hashCode() {
            return Objects.hash(comment, isReply, repliesLoaded, loadingReplies);
        }
    }

    public interface Listener {
        void onAuthorClick(long userId);
        void onReplyClick(@NonNull Comment comment);
        void onLoadRepliesClick(@NonNull Comment comment);
        void onEditCommentClick(@NonNull Comment comment);
        void onDeleteCommentClick(@NonNull Comment comment);
        void onReportCommentClick(@NonNull Comment comment);
    }

    private static final DiffUtil.ItemCallback<CommentDisplayItem> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<CommentDisplayItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull CommentDisplayItem oldItem, @NonNull CommentDisplayItem newItem) {
                    return oldItem.comment.getId() == newItem.comment.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull CommentDisplayItem oldItem, @NonNull CommentDisplayItem newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final long currentUserId;
    private final boolean loggedIn;
    private final Listener listener;

    public CommentAdapter(long currentUserId, boolean loggedIn, @NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.currentUserId = currentUserId;
        this.loggedIn = loggedIn;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCommentBinding binding = ItemCommentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CommentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    final class CommentViewHolder extends RecyclerView.ViewHolder {

        private final ItemCommentBinding binding;

        CommentViewHolder(@NonNull ItemCommentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull CommentDisplayItem item) {
            Comment comment = item.comment;
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) binding.cardComment.getLayoutParams();
            float density = itemView.getResources().getDisplayMetrics().density;
            lp.setMarginStart(item.isReply ? (int) (36 * density) : 0);
            binding.cardComment.setLayoutParams(lp);

            User author = comment.getAuthor();
            if (author != null) {
                binding.tvAuthor.setText(author.getName());
                ImageLoader.loadAvatar(binding.ivAvatar, author.getAvatarUrl());
                View.OnClickListener authorClick = v -> listener.onAuthorClick(author.getId());
                binding.ivAvatar.setOnClickListener(authorClick);
                binding.tvAuthor.setOnClickListener(authorClick);
            } else {
                binding.tvAuthor.setText("");
                ImageLoader.loadAvatar(binding.ivAvatar, null);
                binding.ivAvatar.setOnClickListener(null);
                binding.tvAuthor.setOnClickListener(null);
            }

            binding.tvTime.setText(DateTimeUtils.formatRelativeTime(comment.getCreatedAt()));
            binding.tvContent.setText(comment.getContent());

            binding.btnReply.setVisibility(!item.isReply && loggedIn ? View.VISIBLE : View.GONE);
            binding.btnReply.setOnClickListener(v -> listener.onReplyClick(comment));

            boolean showViewReplies = !item.isReply && comment.getRepliesCount() > 0 && !item.repliesLoaded;
            binding.btnViewReplies.setVisibility(showViewReplies ? View.VISIBLE : View.GONE);
            if (showViewReplies) {
                binding.btnViewReplies.setEnabled(!item.loadingReplies);
                binding.btnViewReplies.setText(item.loadingReplies
                        ? itemView.getContext().getString(R.string.post_loading_replies)
                        : itemView.getContext().getString(R.string.post_view_replies_count, comment.getRepliesCount()));
                binding.btnViewReplies.setOnClickListener(v -> listener.onLoadRepliesClick(comment));
            }

            boolean isOwner = author != null && author.getId() == currentUserId && currentUserId > 0L;
            binding.btnMore.setVisibility(loggedIn ? View.VISIBLE : View.GONE);
            binding.btnMore.setOnClickListener(v -> showPopupMenu(v, comment, isOwner));
        }

        private void showPopupMenu(@NonNull View anchor, @NonNull Comment comment, boolean isOwner) {
            PopupMenu menu = new PopupMenu(anchor.getContext(), anchor);
            if (isOwner) {
                menu.getMenu().add(0, 1, 0, R.string.post_action_edit);
                menu.getMenu().add(0, 2, 1, R.string.post_action_delete);
            } else {
                menu.getMenu().add(0, 3, 0, R.string.post_action_report);
            }
            menu.setOnMenuItemClickListener(menuItem -> {
                int id = menuItem.getItemId();
                if (id == 1) {
                    listener.onEditCommentClick(comment);
                    return true;
                } else if (id == 2) {
                    listener.onDeleteCommentClick(comment);
                    return true;
                } else if (id == 3) {
                    listener.onReportCommentClick(comment);
                    return true;
                }
                return false;
            });
            menu.show();
        }
    }
}
