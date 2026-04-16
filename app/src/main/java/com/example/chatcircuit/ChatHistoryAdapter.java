package com.example.chatcircuit;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.example.chatcircuit.databinding.ItemChatHistoryBinding;

public class ChatHistoryAdapter extends ListAdapter<ChatHistory, ChatHistoryAdapter.ChatHistoryViewHolder> {

    public interface OnItemClicked {
        void onItemClicked(ChatHistory chatHistory);
    }

    public interface OnDeleteClicked {
        void onDeleteClicked(ChatHistory chatHistory);
    }

    private final OnItemClicked onItemClicked;
    private final OnDeleteClicked onDeleteClicked;

    public ChatHistoryAdapter(@NonNull OnItemClicked onItemClicked, @NonNull OnDeleteClicked onDeleteClicked) {
        super(new ChatHistoryDiffCallback());
        this.onItemClicked = onItemClicked;
        this.onDeleteClicked = onDeleteClicked;
    }

    @NonNull
    @Override
    public ChatHistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChatHistoryBinding binding = ItemChatHistoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ChatHistoryViewHolder(binding, onItemClicked, onDeleteClicked);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatHistoryViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ChatHistoryViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {

        private final ItemChatHistoryBinding binding;
        private final OnItemClicked onItemClicked;
        private final OnDeleteClicked onDeleteClicked;

        ChatHistoryViewHolder(
                @NonNull ItemChatHistoryBinding binding,
                @NonNull OnItemClicked onItemClicked,
                @NonNull OnDeleteClicked onDeleteClicked) {
            super(binding.getRoot());
            this.binding = binding;
            this.onItemClicked = onItemClicked;
            this.onDeleteClicked = onDeleteClicked;
        }

        void bind(@NonNull ChatHistory chatHistory) {
            binding.chatHistoryTitle.setText(chatHistory.getTitle());
            binding.getRoot().setOnClickListener(v -> onItemClicked.onItemClicked(chatHistory));
            binding.deleteChatButton.setOnClickListener(v -> onDeleteClicked.onDeleteClicked(chatHistory));
        }
    }

    static class ChatHistoryDiffCallback extends DiffUtil.ItemCallback<ChatHistory> {
        @Override
        public boolean areItemsTheSame(@NonNull ChatHistory oldItem, @NonNull ChatHistory newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull ChatHistory oldItem, @NonNull ChatHistory newItem) {
            return oldItem.getId() == newItem.getId()
                    && (oldItem.getTitle() != null ? oldItem.getTitle().equals(newItem.getTitle()) : newItem.getTitle() == null)
                    && oldItem.getTimestamp() == newItem.getTimestamp()
                    && (oldItem.getMessages() != null ? oldItem.getMessages().equals(newItem.getMessages()) : newItem.getMessages() == null);
        }
    }
}
