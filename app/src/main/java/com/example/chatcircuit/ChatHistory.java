package com.example.chatcircuit;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import java.util.List;

@Entity(tableName = "chat_history")
@TypeConverters(ChatMessageConverter.class)
public class ChatHistory {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private String title;
    private List<ChatMessage> messages;
    private long timestamp;

    public ChatHistory() {
    }

    @Ignore
    public ChatHistory(long id, String title, List<ChatMessage> messages, long timestamp) {
        this.id = id;
        this.title = title;
        this.messages = messages;
        this.timestamp = timestamp;
    }

    @Ignore
    public ChatHistory(String title, List<ChatMessage> messages) {
        this.id = 0;
        this.title = title;
        this.messages = messages;
        this.timestamp = System.currentTimeMillis();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<ChatMessage> messages) {
        this.messages = messages;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
