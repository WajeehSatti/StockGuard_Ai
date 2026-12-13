package com.example.stockguard_ai.activities.shopkeeper;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.stockguard_ai.adapters.ChatAdapter;
import com.example.stockguard_ai.databinding.ActivityAiInsightsBinding;
import com.example.stockguard_ai.firebase.GeminiAssistant;
import com.example.stockguard_ai.models.ChatMessage;
import com.example.stockguard_ai.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class AiInsightsActivity extends AppCompatActivity {

    private ActivityAiInsightsBinding binding;
    private ChatAdapter chatAdapter;
    private List<ChatMessage> messageList;
    private GeminiAssistant geminiAssistant;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAiInsightsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        geminiAssistant = GeminiAssistant.getInstance(this);
        sessionManager = new SessionManager(this);

        setupToolbar();
        setupRecyclerView();
        setupListeners();
        loadInitialGreeting();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        messageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        binding.rvChat.setLayoutManager(layoutManager);
        binding.rvChat.setAdapter(chatAdapter);
    }

    private void loadInitialGreeting() {
        String welcome = "Hello! I am your StockGuard AI Assistant. Ask me anything about your stock levels, fast-moving items, or inventory recommendations!";
        messageList.add(new ChatMessage(welcome, false, System.currentTimeMillis()));
        chatAdapter.notifyItemInserted(messageList.size() - 1);
    }

    private void setupListeners() {
        binding.btnSend.setOnClickListener(v -> {
            String query = binding.etMessage.getText() != null ? binding.etMessage.getText().toString().trim() : "";
            if (!query.isEmpty()) {
                messageList.add(new ChatMessage(query, true, System.currentTimeMillis()));
                chatAdapter.notifyItemInserted(messageList.size() - 1);
                binding.etMessage.setText("");

                String shopId = sessionManager.getShopId();
                String aiReply = geminiAssistant.askShopkeeperChat(shopId, query);
                messageList.add(new ChatMessage(aiReply, false, System.currentTimeMillis()));
                chatAdapter.notifyItemInserted(messageList.size() - 1);
                binding.rvChat.scrollToPosition(messageList.size() - 1);
            }
        });
    }
}
