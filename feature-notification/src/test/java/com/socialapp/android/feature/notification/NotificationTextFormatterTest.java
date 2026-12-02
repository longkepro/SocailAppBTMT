package com.socialapp.android.feature.notification;

import static org.junit.Assert.assertEquals;

import com.socialapp.android.core.model.User;
import com.socialapp.android.core.model.UserNotification;
import com.socialapp.android.feature.notification.util.NotificationTextFormatter;

import org.junit.Test;

public class NotificationTextFormatterTest {

    @Test
    public void formatMessage_formatsAllNotificationTypesAndFallbackSender() {
        User sender = new User(2L, "Lan", null, null, null, null, true, null, null);

        assertEquals("Lan đã bình luận về bài viết của bạn.",
                NotificationTextFormatter.formatMessage(new UserNotification(1L, "comment", 10L, 5L, null, null, sender)));

        assertEquals("Lan đã phản hồi bình luận của bạn.",
                NotificationTextFormatter.formatMessage(new UserNotification(2L, "reply_comment", 10L, 6L, null, null, sender)));

        assertEquals("Lan đã bình chọn bài viết của bạn.",
                NotificationTextFormatter.formatMessage(new UserNotification(3L, "vote", 10L, null, null, null, sender)));

        assertEquals("Lan đã bắt đầu theo dõi bạn.",
                NotificationTextFormatter.formatMessage(new UserNotification(4L, "follow", null, null, null, null, sender)));

        assertEquals("Lan vừa đăng một bài viết mới.",
                NotificationTextFormatter.formatMessage(new UserNotification(5L, "post", 11L, null, null, null, sender)));

        assertEquals("Ai đó đã có tương tác mới với bạn.",
                NotificationTextFormatter.formatMessage(new UserNotification(6L, "other", null, null, null, null, null)));
    }
}
