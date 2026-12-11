package com.example.stockguard_ai.adapters;

import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stockguard_ai.databinding.ItemChatMessageBinding;
import com.example.stockguard_ai.models.ChatMessage;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private List<ChatMessage> messages;

    public ChatAdapter() {
        this.messages = new ArrayList<>();
    }

    public ChatAdapter(List<ChatMessage> messages) {
        this.messages = messages != null ? messages : new ArrayList<>();
    }

    public void setMessages(List<ChatMessage> newMessages) {
        this.messages = newMessages != null ? new ArrayList<>(newMessages) : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void addMessage(ChatMessage message) {
        if (message != null) {
            this.messages.add(message);
            notifyItemInserted(this.messages.size() - 1);
        }
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChatMessageBinding binding = ItemChatMessageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ChatViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage message = messages.get(position);
        holder.bind(message);
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        private final ItemChatMessageBinding binding;

        ChatViewHolder(@NonNull ItemChatMessageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ChatMessage chatMessage) {
            String timeStr = DateFormat.format("hh:mm a", new Date(chatMessage.getTimestamp())).toString();

            if (chatMessage.isUser()) {
                binding.layoutUserBubble.setVisibility(View.VISIBLE);
                binding.layoutAiBubble.setVisibility(View.GONE);
                binding.tvUserMessage.setText(chatMessage.getMessage());
                binding.tvUserTimestamp.setText(timeStr);
            } else {
                binding.layoutUserBubble.setVisibility(View.GONE);
                binding.layoutAiBubble.setVisibility(View.VISIBLE);
                binding.tvAiMessage.setText(chatMessage.getMessage());
                binding.tvAiTimestamp.setText(timeStr);
            }
        }
    }
}
