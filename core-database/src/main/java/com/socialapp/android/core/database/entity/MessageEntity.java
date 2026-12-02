package com.socialapp.android.core.database.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "messages",
        indices = {@Index(value = {"peer_user_id", "created_at_millis", "id"})}
)
public class MessageEntity {

    @PrimaryKey
    @ColumnInfo(name = "id")
    public long id;

    @ColumnInfo(name = "peer_user_id")
    public long peerUserId;

    @ColumnInfo(name = "sender_id")
    public long senderId;

    @ColumnInfo(name = "receiver_id")
    public long receiverId;

    @Nullable
    @ColumnInfo(name = "sender_name")
    public String senderName;

    @Nullable
    @ColumnInfo(name = "content")
    public String content;

    @Nullable
    @ColumnInfo(name = "image_url")
    public String imageUrl;

    @Nullable
    @ColumnInfo(name = "created_at")
    public String createdAt;

    @ColumnInfo(name = "created_at_millis")
    public long createdAtMillis;

    @NonNull
    @ColumnInfo(name = "local_status")
    public String localStatus = "SENT";
}
