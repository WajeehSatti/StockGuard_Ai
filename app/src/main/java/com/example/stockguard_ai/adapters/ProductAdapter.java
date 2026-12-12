package com.example.stockguard_ai.adapters;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stockguard_ai.R;
import com.example.stockguard_ai.databinding.ItemProductBinding;
import com.example.stockguard_ai.models.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public interface OnProductEditListener {
        void onEditProduct(Product product);
    }

    public interface OnProductDeleteListener {
        void onDeleteProduct(Product product);
    }

    public interface OnAddToCartListener {
        void onAddToCart(Product product);
    }

    private List<Product> products;
    private OnProductClickListener clickListener;
    private OnProductEditListener editListener;
    private OnProductDeleteListener deleteListener;
    private OnAddToCartListener addToCartListener;

    public ProductAdapter() {
        this.products = new ArrayList<>();
    }

    public ProductAdapter(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
    }

    public void setProducts(List<Product> newProducts) {
        this.products = newProducts != null ? new ArrayList<>(newProducts) : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnProductClickListener(OnProductClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnProductEditListener(OnProductEditListener listener) {
        this.editListener = listener;
    }

    public void setOnProductDeleteListener(OnProductDeleteListener listener) {
        this.deleteListener = listener;
    }

    public void setOnAddToCartListener(OnAddToCartListener listener) {
        this.addToCartListener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.bind(product);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ItemProductBinding binding;

        ProductViewHolder(@NonNull ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Product product) {
            binding.tvProductName.setText(product.getName());
            binding.tvProductPrice.setText(String.format(Locale.US, "PKR %.2f", product.getPrice()));

            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                if (product.getImageUrl().startsWith("content://") || product.getImageUrl().startsWith("file://")) {
                    try {
                        binding.ivProductThumb.setImageURI(Uri.parse(product.getImageUrl()));
                    } catch (Exception e) {
                        binding.ivProductThumb.setImageResource(R.drawable.ic_inventory);
                    }
                } else {
                    binding.ivProductThumb.setImageResource(R.drawable.ic_inventory);
                }
            } else {
                binding.ivProductThumb.setImageResource(R.drawable.ic_inventory);
            }

            if (product.getCategory() != null && !product.getCategory().isEmpty()) {
                binding.chipCategory.setText(product.getCategory());
                binding.chipCategory.setVisibility(View.VISIBLE);
            } else {
                binding.chipCategory.setVisibility(View.GONE);
            }

            int available = product.availableQuantity();
            binding.tvAvailableStock.setText(String.format(Locale.US, "Stock: %d", available));

            Context context = itemView.getContext();
            if (available <= 0) {
                binding.tvStockStatus.setText("Out of Stock");
                binding.tvStockStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.status_cancelled));
                binding.btnAddToCart.setEnabled(false);
            } else if (available < 5) {
                binding.tvStockStatus.setText("Low Stock");
                binding.tvStockStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.status_pending));
                binding.btnAddToCart.setEnabled(true);
            } else {
                binding.tvStockStatus.setText("In Stock");
                binding.tvStockStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.status_completed));
                binding.btnAddToCart.setEnabled(true);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onProductClick(product);
                }
            });

            if (editListener != null) {
                binding.btnEdit.setVisibility(View.VISIBLE);
                binding.btnEdit.setOnClickListener(v -> editListener.onEditProduct(product));
            } else {
                binding.btnEdit.setVisibility(View.GONE);
            }

            if (deleteListener != null) {
                binding.btnDelete.setVisibility(View.VISIBLE);
                binding.btnDelete.setOnClickListener(v -> deleteListener.onDeleteProduct(product));
            } else {
                binding.btnDelete.setVisibility(View.GONE);
            }

            if (editListener == null && deleteListener == null) {
                binding.dividerAction.setVisibility(View.GONE);
            } else {
                binding.dividerAction.setVisibility(View.VISIBLE);
            }

            if (addToCartListener != null) {
                binding.btnAddToCart.setVisibility(View.VISIBLE);
                binding.btnAddToCart.setOnClickListener(v -> addToCartListener.onAddToCart(product));
            } else {
                binding.btnAddToCart.setVisibility(View.GONE);
            }
        }
    }
}
