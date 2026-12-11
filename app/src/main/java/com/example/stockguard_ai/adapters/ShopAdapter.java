package com.example.stockguard_ai.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stockguard_ai.R;
import com.example.stockguard_ai.databinding.ItemShopBinding;
import com.example.stockguard_ai.models.Shop;

import java.util.ArrayList;
import java.util.List;

public class ShopAdapter extends RecyclerView.Adapter<ShopAdapter.ShopViewHolder> {

    public interface OnShopClickListener {
        void onShopClick(Shop shop);
    }

    private List<Shop> shops;
    private OnShopClickListener clickListener;

    public ShopAdapter() {
        this.shops = new ArrayList<>();
    }

    public ShopAdapter(List<Shop> shops) {
        this.shops = shops != null ? shops : new ArrayList<>();
    }

    public void setShops(List<Shop> newShops) {
        this.shops = newShops != null ? new ArrayList<>(newShops) : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnShopClickListener(OnShopClickListener listener) {
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public ShopViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemShopBinding binding = ItemShopBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ShopViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ShopViewHolder holder, int position) {
        Shop shop = shops.get(position);
        holder.bind(shop);
    }

    @Override
    public int getItemCount() {
        return shops.size();
    }

    public class ShopViewHolder extends RecyclerView.ViewHolder {
        private final ItemShopBinding binding;

        ShopViewHolder(@NonNull ItemShopBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Shop shop) {
            binding.tvShopName.setText(shop.getName());
            binding.tvShopAddress.setText(shop.getAddress() != null ? shop.getAddress() : "No address provided");
            binding.tvShopPhone.setText(shop.getPhone() != null ? shop.getPhone() : "No contact number");

            Context context = itemView.getContext();
            if (shop.isOpen()) {
                binding.tvShopStatus.setText("OPEN");
                binding.tvShopStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.status_completed));
            } else {
                binding.tvShopStatus.setText("CLOSED");
                binding.tvShopStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.status_cancelled));
            }

            View.OnClickListener clickHandler = v -> {
                if (clickListener != null) {
                    clickListener.onShopClick(shop);
                }
            };

            binding.getRoot().setOnClickListener(clickHandler);
            binding.btnViewProducts.setOnClickListener(clickHandler);
        }
    }
}
