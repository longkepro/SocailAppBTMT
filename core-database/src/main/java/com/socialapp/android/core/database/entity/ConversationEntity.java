package com.socialapp.android.core.database.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "conversations")
public class ConversationEntity {

    @PrimaryKey
    @ColumnInfo(name = "id")
    public long id;

    @ColumnInfo(name = "other_user_id")
    public long otherUserId;

    @NonNull
    @ColumnInfo(name = "other_user_name")
    public String otherUserName = "";

    @Nullable
    @ColumnInfo(name = "other_user_avatar")
    public String otherUserAvatar;

    @Nullable
    @ColumnInfo(name = "last_message_id")
    public Long lastMessageId;

    @Nullable
    @ColumnInfo(name = "last_message_sender_id")
    public Long lastMessageSenderId;

    @Nullable
    @ColumnInfo(name = "last_message_receiver_id")
    public Long lastMessageReceiverId;

    @Nullable
    @ColumnInfo(name = "last_message_content")
    public String lastMessageContent;

    @Nullable
    @ColumnInfo(name = "last_message_image_url")
    public String lastMessageImageUrl;

    @Nullable
    @ColumnInfo(name = "last_message_created_at")
    public String lastMessageCreatedAt;

    @Nullable
    @ColumnInfo(name = "last_read_message_id")
    public Long lastReadMessageId;
}
