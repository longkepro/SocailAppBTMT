package com.socialapp.android.core.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.socialapp.android.core.database.dao.ConversationDao;
import com.socialapp.android.core.database.dao.MessageDao;
import com.socialapp.android.core.database.dao.PostDao;
import com.socialapp.android.core.database.entity.ConversationEntity;
import com.socialapp.android.core.database.entity.MessageEntity;
import com.socialapp.android.core.database.entity.PostCacheEntity;

@Database(
        entities = {
                PostCacheEntity.class,
                ConversationEntity.class,
                MessageEntity.class
        },
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DB_NAME = "socialapp_cache.db";

    public abstract PostDao postDao();

    public abstract ConversationDao conversationDao();

    public abstract MessageDao messageDao();

    @NonNull
    public static AppDatabase create(@NonNull Context context) {
        return Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        DB_NAME
                )
                .fallbackToDestructiveMigration()
                .build();
    }
}
