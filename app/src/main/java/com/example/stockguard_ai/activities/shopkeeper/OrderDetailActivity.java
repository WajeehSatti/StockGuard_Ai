package com.example.stockguard_ai.activities.shopkeeper;

import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.stockguard_ai.R;
import com.example.stockguard_ai.databinding.ActivityOrderDetailBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.models.OrderItem;

import java.util.Date;
import java.util.Locale;

public class OrderDetailActivity extends AppCompatActivity {

    private ActivityOrderDetailBinding binding;
    private FirestoreManager firestoreManager;
    private String orderId;
    private Order currentOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderDetailBinding.inflate(getLayoutInflater());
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
        currentOrder = firestoreManager.getOrderById(orderId);
        if (currentOrder == null) return;

        binding.tvOrderIdHeader.setText(String.format("Order #%s", currentOrder.getId()));
        if (currentOrder.getCustomerName() != null && !currentOrder.getCustomerName().isEmpty()) {
            binding.tvCustomerOrShop.setText("Customer: " + currentOrder.getCustomerName());
        } else {
            binding.tvCustomerOrShop.setText("Shop: " + currentOrder.getShopName());
        }

        String formattedDate = DateFormat.format("MMM dd, yyyy HH:mm", new Date(currentOrder.getTimestamp())).toString();
        binding.tvDate.setText("Date: " + formattedDate);

        if (currentOrder.getDeliveryAddress() != null && !currentOrder.getDeliveryAddress().isEmpty()) {
            binding.tvDeliveryAddress.setText("Delivery & Contact Details:\n" + currentOrder.getDeliveryAddress());
            binding.tvDeliveryAddress.setVisibility(View.VISIBLE);
        } else {
            binding.tvDeliveryAddress.setVisibility(View.GONE);
        }

        binding.tvTotalAmount.setText(String.format(Locale.US, "PKR %.2f", currentOrder.getTotalAmount()));

        String status = currentOrder.getStatus() != null ? currentOrder.getStatus().toUpperCase() : "PENDING";
        binding.chipStatus.setText(status);

        binding.layoutOrderItems.removeAllViews();
        if (currentOrder.getItems() != null) {
            for (OrderItem item : currentOrder.getItems()) {
                TextView tv = new TextView(this);
                tv.setText(String.format(Locale.US, "• %s x%d @ PKR %.2f = PKR %.2f",
                        item.getProductName(), item.getQuantity(), item.getPricePerUnit(), item.getTotalPrice()));
                tv.setTextSize(14f);
                tv.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
                tv.setPadding(0, 4, 0, 4);
                binding.layoutOrderItems.addView(tv);
            }
        }

        updateActionButtons(status);
    }



    private void updateActionButtons(String status) {
        switch (status) {
            case "PENDING":
                binding.chipStatus.setChipBackgroundColorResource(R.color.status_pending);
                binding.btnNextAction.setText("Accept Order");
                binding.btnNextAction.setVisibility(View.VISIBLE);
                binding.btnCancelOrder.setVisibility(View.VISIBLE);
                binding.btnNextAction.setOnClickListener(v -> updateStatus("ACCEPTED"));
                binding.btnCancelOrder.setOnClickListener(v -> updateStatus("CANCELLED"));
                break;
            case "ACCEPTED":
                binding.chipStatus.setChipBackgroundColorResource(R.color.status_accepted);
                binding.btnNextAction.setText("Mark Ready for Pickup");
                binding.btnNextAction.setVisibility(View.VISIBLE);
                binding.btnCancelOrder.setVisibility(View.VISIBLE);
                binding.btnNextAction.setOnClickListener(v -> updateStatus("READY"));
                binding.btnCancelOrder.setOnClickListener(v -> updateStatus("CANCELLED"));
                break;
            case "READY":
                binding.chipStatus.setChipBackgroundColorResource(R.color.status_ready);
                binding.btnNextAction.setText("Complete Order");
                binding.btnNextAction.setVisibility(View.VISIBLE);
                binding.btnCancelOrder.setVisibility(View.GONE);
                binding.btnNextAction.setOnClickListener(v -> updateStatus("COMPLETED"));
                break;
            case "COMPLETED":
                binding.chipStatus.setChipBackgroundColorResource(R.color.status_completed);
                binding.btnNextAction.setVisibility(View.GONE);
                binding.btnCancelOrder.setVisibility(View.GONE);
                break;
            case "CANCELLED":
                binding.chipStatus.setChipBackgroundColorResource(R.color.status_cancelled);
                binding.btnNextAction.setVisibility(View.GONE);
                binding.btnCancelOrder.setVisibility(View.GONE);
                break;
            default:
                binding.btnNextAction.setVisibility(View.GONE);
                binding.btnCancelOrder.setVisibility(View.GONE);
                break;
        }
    }

    private void updateStatus(String newStatus) {
        if (currentOrder != null) {
            firestoreManager.updateOrderStatus(currentOrder.getId(), newStatus);
            Toast.makeText(this, "Order status updated to " + newStatus, Toast.LENGTH_SHORT).show();
            loadOrderDetails();
        }
    }
}
