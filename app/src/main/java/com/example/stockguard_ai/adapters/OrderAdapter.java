package com.example.stockguard_ai.adapters;

import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stockguard_ai.R;
import com.example.stockguard_ai.databinding.ItemOrderBinding;
import com.example.stockguard_ai.models.Order;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public interface OnOrderStatusActionListener {
        void onStatusActionClick(Order order);
    }

    private List<Order> orders;
    private OnOrderClickListener clickListener;
    private OnOrderStatusActionListener statusActionListener;

    public OrderAdapter() {
        this.orders = new ArrayList<>();
    }

    public OrderAdapter(List<Order> orders) {
        this.orders = orders != null ? orders : new ArrayList<>();
    }

    public void setOrders(List<Order> newOrders) {
        this.orders = newOrders != null ? new ArrayList<>(newOrders) : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnOrderClickListener(OnOrderClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnOrderStatusActionListener(OnOrderStatusActionListener listener) {
        this.statusActionListener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrderBinding binding = ItemOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public class OrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemOrderBinding binding;

        OrderViewHolder(@NonNull ItemOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Order order) {
            binding.tvOrderId.setText(String.format("Order #%s", order.getId()));

            String subtitle = "";
            if (order.getCustomerName() != null && !order.getCustomerName().isEmpty()) {
                subtitle = "Customer: " + order.getCustomerName();
            } else if (order.getShopName() != null && !order.getShopName().isEmpty()) {
                subtitle = "Shop: " + order.getShopName();
            }
            binding.tvCustomerOrShopName.setText(subtitle);

            binding.tvTotalPrice.setText(String.format(Locale.US, "PKR %.2f", order.getTotalAmount()));

            String formattedDate = DateFormat.format("MMM dd, yyyy HH:mm", new Date(order.getTimestamp())).toString();
            binding.tvOrderDate.setText(formattedDate);

            String status = order.getStatus() != null ? order.getStatus().toUpperCase() : "PENDING";
            binding.chipOrderStatus.setText(status);

            switch (status) {
                case "PENDING":
                    binding.chipOrderStatus.setChipBackgroundColorResource(R.color.status_pending);
                    binding.btnStatusAction.setText("Accept Order");
                    binding.btnStatusAction.setVisibility(View.VISIBLE);
                    break;
                case "ACCEPTED":
                    binding.chipOrderStatus.setChipBackgroundColorResource(R.color.status_accepted);
                    binding.btnStatusAction.setText("Mark Ready");
                    binding.btnStatusAction.setVisibility(View.VISIBLE);
                    break;
                case "READY":
                    binding.chipOrderStatus.setChipBackgroundColorResource(R.color.status_ready);
                    binding.btnStatusAction.setText("Complete Order");
                    binding.btnStatusAction.setVisibility(View.VISIBLE);
                    break;
                case "COMPLETED":
                    binding.chipOrderStatus.setChipBackgroundColorResource(R.color.status_completed);
                    binding.btnStatusAction.setVisibility(View.GONE);
                    break;
                case "CANCELLED":
                    binding.chipOrderStatus.setChipBackgroundColorResource(R.color.status_cancelled);
                    binding.btnStatusAction.setVisibility(View.GONE);
                    break;
                default:
                    binding.chipOrderStatus.setChipBackgroundColorResource(R.color.status_pending);
                    binding.btnStatusAction.setVisibility(View.GONE);
                    break;
            }

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onOrderClick(order);
                }
            });

            binding.btnStatusAction.setOnClickListener(v -> {
                if (statusActionListener != null) {
                    statusActionListener.onStatusActionClick(order);
                }
            });
        }
    }
}
