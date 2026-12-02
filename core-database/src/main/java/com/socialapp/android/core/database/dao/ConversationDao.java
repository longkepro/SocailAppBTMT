package com.socialapp.android.core.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.socialapp.android.core.database.entity.ConversationEntity;

import java.util.List;

@Dao
public interface ConversationDao {

    @Query("SELECT * FROM conversations ORDER BY COALESCE(last_message_id, 0) DESC, id DESC")
    LiveData<List<ConversationEntity>> observeAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<ConversationEntity> conversations);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(ConversationEntity conversation);

    @Query("SELECT * FROM conversations WHERE other_user_id = :otherUserId LIMIT 1")
    ConversationEntity findByOtherUserId(long otherUserId);

    @Query("UPDATE conversations SET last_read_message_id = :lastReadId " +
            "WHERE other_user_id = :otherUserId " +
            "AND (last_read_message_id IS NULL OR last_read_message_id < :lastReadId)")
    void updateLastReadMessageId(long otherUserId, long lastReadId);

    @Query("DELETE FROM conversations")
    void clearAll();
}
