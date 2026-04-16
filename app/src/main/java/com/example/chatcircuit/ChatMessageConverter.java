package com.example.chatcircuit;

import androidx.room.TypeConverter;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ChatMessageConverter {

    @TypeConverter
    public String fromChatMessageList(List<ChatMessage> value) {
        if (value == null) {
            return "[]";
        }
        Gson gson = new Gson();
        Type type = new TypeToken<List<ChatMessage>>() {}.getType();
        return gson.toJson(value, type);
    }

    @TypeConverter
    public List<ChatMessage> toChatMessageList(String value) {
        if (value == null || value.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<List<ChatMessage>>() {}.getType();
            List<ChatMessage> list = gson.fromJson(value, type);
            return list != null ? list : new ArrayList<>();
        } catch (JsonSyntaxException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
