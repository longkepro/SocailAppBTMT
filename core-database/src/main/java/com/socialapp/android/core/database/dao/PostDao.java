package com.socialapp.android.core.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.socialapp.android.core.database.entity.PostCacheEntity;

import java.util.List;

@Dao
public interface PostDao {

    @Query("SELECT * FROM posts_cache WHERE feed_key = :feedKey ORDER BY order_index ASC, id DESC")
    LiveData<List<PostCacheEntity>> observeByFeedKey(String feedKey);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<PostCacheEntity> posts);

    @Query("DELETE FROM posts_cache WHERE feed_key = :feedKey")
    void deleteByFeedKey(String feedKey);

    @Query("DELETE FROM posts_cache")
    void clearAll();
}
