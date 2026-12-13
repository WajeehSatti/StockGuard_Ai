package com.example.stockguard_ai.activities.shopkeeper;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.stockguard_ai.databinding.ActivitySalesAnalyticsBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.utils.SessionManager;

import java.util.List;
import java.util.Locale;

public class SalesAnalyticsActivity extends AppCompatActivity {

    private ActivitySalesAnalyticsBinding binding;
    private FirestoreManager firestoreManager;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySalesAnalyticsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestoreManager = FirestoreManager.getInstance(this);
        sessionManager = new SessionManager(this);

        setupToolbar();
        loadAnalyticsData();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadAnalyticsData() {
        String shopId = sessionManager.getShopId();
        List<Order> orders = firestoreManager.getOrdersByShop(shopId);
        if (orders == null || orders.isEmpty()) {
            orders = firestoreManager.getOrders();
        }

        double totalSales = 0;
        int pending = 0;
        int accepted = 0;
        int ready = 0;
        int completed = 0;
        int totalCount = orders.size();

        for (Order o : orders) {
            String status = o.getStatus() != null ? o.getStatus().toUpperCase() : "PENDING";
            if (!"CANCELLED".equals(status)) {
                totalSales += o.getTotalAmount();
            }

            switch (status) {
                case "PENDING":
                    pending++;
                    break;
                case "ACCEPTED":
                    accepted++;
                    break;
                case "READY":
                    ready++;
                    break;
                case "COMPLETED":
                    completed++;
                    break;
            }
        }

        double avgOrderValue = totalCount > 0 ? (totalSales / totalCount) : 0;

        binding.tvTotalRevenue.setText(String.format(Locale.US, "PKR %.2f", totalSales));
        binding.tvTotalOrdersCount.setText(String.valueOf(totalCount));
        binding.tvAvgOrderValue.setText(String.format(Locale.US, "PKR %.2f", avgOrderValue));

        binding.tvPendingCount.setText(pending + (pending == 1 ? " Order" : " Orders"));
        binding.progressPending.setProgress(totalCount > 0 ? Math.max(10, (pending * 100 / totalCount)) : 0);

        binding.tvAcceptedCount.setText(accepted + (accepted == 1 ? " Order" : " Orders"));
        binding.progressAccepted.setProgress(totalCount > 0 ? (accepted * 100 / totalCount) : 0);

        binding.tvReadyCount.setText(ready + (ready == 1 ? " Order" : " Orders"));
        binding.progressReady.setProgress(totalCount > 0 ? (ready * 100 / totalCount) : 0);

        binding.tvCompletedCount.setText(completed + (completed == 1 ? " Order" : " Orders"));
        binding.progressCompleted.setProgress(totalCount > 0 ? (completed * 100 / totalCount) : 0);

        // Dynamic AI Forecast message
        if (totalCount > 0) {
            binding.tvAiSalesInsight.setText(String.format(Locale.US,
                    "• Current Revenue Trend: PKR %.2f generated across %d order(s).\n• Average Order Value: PKR %.2f.\n• AI Recommendation: Maintain healthy stock of top categories (Electronics & Grocery) to capture high weekend order volume.",
                    totalSales, totalCount, avgOrderValue));
        } else {
            binding.tvAiSalesInsight.setText("• No orders recorded yet.\n• AI Recommendation: Publish products to catalog and promote special deals to drive customer traffic.");
        }
    }
}
