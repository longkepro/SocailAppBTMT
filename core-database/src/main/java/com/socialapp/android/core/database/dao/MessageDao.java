package com.socialapp.android.core.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.socialapp.android.core.database.entity.MessageEntity;

import java.util.List;

@Dao
public interface MessageDao {

    @Query("SELECT * FROM messages WHERE peer_user_id = :peerUserId ORDER BY created_at_millis ASC, id ASC")
    LiveData<List<MessageEntity>> observeByPeerUser(long peerUserId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<MessageEntity> messages);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(MessageEntity message);

    @Query("DELETE FROM messages WHERE peer_user_id = :peerUserId")
    void deleteByPeerUser(long peerUserId);

    @Query("DELETE FROM messages")
    void clearAll();
}
