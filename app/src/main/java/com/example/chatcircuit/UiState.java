package com.example.chatcircuit;

import androidx.annotation.NonNull;

import java.util.List;

public abstract class UiState {

    public static final class Loading extends UiState {
    }

    public static final class ModelNotSelected extends UiState {
    }

    public static final class Ready extends UiState {
        private final List<ChatMessage> messages;

        public Ready(@NonNull List<ChatMessage> messages) {
            this.messages = messages;
        }

        @NonNull
        public List<ChatMessage> getMessages() {
            return messages;
        }
    }

    public static final class Error extends UiState {
        private final String message;

        public Error(@NonNull String message) {
            this.message = message;
        }

        @NonNull
        public String getMessage() {
            return message;
        }
    }
}
