package com.example.stockguard_ai.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stockguard_ai.databinding.ItemCartBinding;
import com.example.stockguard_ai.models.OrderItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnCartChangeListener {
        void onQuantityIncrease(OrderItem item, int position);
        void onQuantityDecrease(OrderItem item, int position);
        void onItemRemove(OrderItem item, int position);
    }

    private List<OrderItem> items;
    private OnCartChangeListener cartChangeListener;

    public CartAdapter() {
        this.items = new ArrayList<>();
    }

    public CartAdapter(List<OrderItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    public void setCartItems(List<OrderItem> newItems) {
        this.items = newItems != null ? new ArrayList<>(newItems) : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnCartChangeListener(OnCartChangeListener listener) {
        this.cartChangeListener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartBinding binding = ItemCartBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        OrderItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public class CartViewHolder extends RecyclerView.ViewHolder {
        private final ItemCartBinding binding;

        CartViewHolder(@NonNull ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(OrderItem item) {
            binding.tvProductName.setText(item.getProductName());
            binding.tvProductPrice.setText(String.format(Locale.US, "PKR %.2f each", item.getPricePerUnit()));
            binding.tvQuantity.setText(String.valueOf(item.getQuantity()));
            binding.tvSubtotal.setText(String.format(Locale.US, "Subtotal: PKR %.2f", item.getTotalPrice()));

            binding.btnIncrease.setOnClickListener(v -> {
                if (cartChangeListener != null) {
                    cartChangeListener.onQuantityIncrease(item, getAdapterPosition());
                }
            });

            binding.btnDecrease.setOnClickListener(v -> {
                if (cartChangeListener != null) {
                    cartChangeListener.onQuantityDecrease(item, getAdapterPosition());
                }
            });

            binding.btnDelete.setOnClickListener(v -> {
                if (cartChangeListener != null) {
                    cartChangeListener.onItemRemove(item, getAdapterPosition());
                }
            });
        }
    }
}
