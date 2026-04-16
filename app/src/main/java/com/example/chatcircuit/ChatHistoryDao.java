package com.example.chatcircuit;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ChatHistoryDao {

    @Query("SELECT * FROM chat_history ORDER BY timestamp DESC")
    LiveData<List<ChatHistory>> getAll();

    @Query("SELECT * FROM chat_history WHERE id = :id")
    ChatHistory getChatHistoryById(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ChatHistory chatHistory);

    @Update
    void update(ChatHistory chatHistory);

    @Query("DELETE FROM chat_history WHERE id = :id")
    void delete(long id);

    @Query("DELETE FROM chat_history")
    void deleteAll();
}
