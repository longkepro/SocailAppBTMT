package com.socialapp.android.core.ui.image;

import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.socialapp.android.core.ui.R;

/**
 * Centralized Glide image loader ensuring consistent placeholders and circle-cropped avatars.
 */
public final class ImageLoader {

    private ImageLoader() {
    }

    public static void loadAvatar(@NonNull ImageView target, @Nullable String url) {
        Glide.with(target)
                .load(normalizeUrl(url))
                .placeholder(R.drawable.ic_avatar_placeholder)
                .error(R.drawable.ic_avatar_placeholder)
                .circleCrop()
                .transition(DrawableTransitionOptions.withCrossFade(150))
                .into(target);
    }

    public static void loadImage(@NonNull ImageView target, @Nullable String url) {
        Glide.with(target)
                .load(normalizeUrl(url))
                .placeholder(R.drawable.bg_image_placeholder)
                .error(R.drawable.bg_image_placeholder)
                .centerCrop()
                .transition(DrawableTransitionOptions.withCrossFade(150))
                .into(target);
    }

    public static void loadCover(@NonNull ImageView target, @Nullable String url) {
        Glide.with(target)
                .load(normalizeUrl(url))
                .placeholder(R.drawable.bg_image_placeholder)
                .error(R.drawable.bg_image_placeholder)
                .centerCrop()
                .into(target);
    }

    @Nullable
    private static String normalizeUrl(@Nullable String url) {
        if (url == null) {
            return null;
        }
        String trimmed = url.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
