package com.example.chatcircuit;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ChatMessage {

    private String text;
    private MessageAuthor author;
    private long timestamp;

    public ChatMessage() {
    }

    public ChatMessage(String text, MessageAuthor author) {
        this(text, author, System.currentTimeMillis());
    }

    public ChatMessage(String text, MessageAuthor author, long timestamp) {
        this.text = text;
        this.author = author;
        this.timestamp = timestamp;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public MessageAuthor getAuthor() {
        return author;
    }

    public void setAuthor(MessageAuthor author) {
        this.author = author;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getFormattedTimestamp() {
        return new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date(timestamp));
    }
}
