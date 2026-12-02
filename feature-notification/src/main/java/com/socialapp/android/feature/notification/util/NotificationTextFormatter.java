package com.socialapp.android.feature.notification.util;

import androidx.annotation.NonNull;

import com.socialapp.android.core.model.User;
import com.socialapp.android.core.model.UserNotification;

/**
 * Pure-Java Vietnamese notification message formatter.
 */
public final class NotificationTextFormatter {

    private NotificationTextFormatter() {
    }

    @NonNull
    public static String formatMessage(@NonNull UserNotification notification) {
        User sender = notification.getSender();
        String senderName = (sender != null && !sender.getName().trim().isEmpty())
                ? sender.getName().trim()
                : "Ai đó";

        switch (notification.getType()) {
            case "comment":
                return senderName + " đã bình luận về bài viết của bạn.";
            case "reply_comment":
                return senderName + " đã phản hồi bình luận của bạn.";
            case "vote":
                return senderName + " đã bình chọn bài viết của bạn.";
            case "follow":
                return senderName + " đã bắt đầu theo dõi bạn.";
            case "post":
                return senderName + " vừa đăng một bài viết mới.";
            default:
                return senderName + " đã có tương tác mới với bạn.";
        }
    }
}
