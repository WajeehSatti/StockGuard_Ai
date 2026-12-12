package com.example.stockguard_ai.activities.customer;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.stockguard_ai.R;
import com.example.stockguard_ai.databinding.ActivityOrderTrackingBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.models.OrderItem;

import java.util.Locale;

public class OrderTrackingActivity extends AppCompatActivity {

    private ActivityOrderTrackingBinding binding;
    private FirestoreManager firestoreManager;
    private String orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderTrackingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestoreManager = FirestoreManager.getInstance(this);
        orderId = getIntent().getStringExtra("order_id");

        setupToolbar();
        loadOrderDetails();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadOrderDetails() {
        if (orderId == null) return;
        Order order = firestoreManager.getOrderById(orderId);
        if (order == null) return;

        binding.tvOrderId.setText(String.format("Order #%s", order.getId()));
        binding.tvShopName.setText("Shop: " + order.getShopName());
        binding.tvTotal.setText(String.format(Locale.US, "PKR %.2f", order.getTotalAmount()));

        String status = order.getStatus() != null ? order.getStatus().toUpperCase() : "PENDING";
        binding.chipStatus.setText(status);

        switch (status) {
            case "PENDING":
                binding.chipStatus.setChipBackgroundColorResource(R.color.status_pending);
                break;
            case "ACCEPTED":
                binding.chipStatus.setChipBackgroundColorResource(R.color.status_accepted);
                break;
            case "READY":
                binding.chipStatus.setChipBackgroundColorResource(R.color.status_ready);
                break;
            case "COMPLETED":
                binding.chipStatus.setChipBackgroundColorResource(R.color.status_completed);
                break;
            case "CANCELLED":
                binding.chipStatus.setChipBackgroundColorResource(R.color.status_cancelled);
                break;
            default:
                binding.chipStatus.setChipBackgroundColorResource(R.color.status_pending);
                break;
        }

        binding.layoutItems.removeAllViews();
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                TextView tv = new TextView(this);
                tv.setText(String.format(Locale.US, "• %s x%d @ PKR %.2f = PKR %.2f",
                        item.getProductName(), item.getQuantity(), item.getPricePerUnit(), item.getTotalPrice()));
                tv.setTextSize(14f);
                tv.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
                tv.setPadding(0, 4, 0, 4);
                binding.layoutItems.addView(tv);
            }
        }
    }
}
