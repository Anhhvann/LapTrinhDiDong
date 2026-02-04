package com.example.buoi6.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.buoi6.R;
import com.example.buoi6.models.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> products;
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onAddToCartClick(Product product);
    }

    public ProductAdapter(Context context, OnProductClickListener listener) {
        this.context = context;
        this.products = new ArrayList<>();
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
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

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private TextView txtBadge, txtCategory, txtName, txtRating, txtPrice;
        private ImageView imgProduct;
        private Button btnAdd;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            txtBadge = itemView.findViewById(R.id.txtBadge);
            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtName = itemView.findViewById(R.id.txtName);
            txtRating = itemView.findViewById(R.id.txtRating);
            txtPrice = itemView.findViewById(R.id.txtPrice);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            btnAdd = itemView.findViewById(R.id.btnAdd);
        }

        public void bind(Product product) {
            txtName.setText(product.getName());
            txtCategory.setText(product.getCategory());
            txtRating.setText(product.getFormattedRating());
            txtPrice.setText(product.getFormattedPrice());

            // Show/hide HOT badge
            if (product.isHot()) {
                txtBadge.setVisibility(View.VISIBLE);
                txtBadge.setText("HOT");
            } else {
                txtBadge.setVisibility(View.GONE);
            }

            // Item click
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductClick(product);
                }
            });

            // Add to cart click
            if (btnAdd != null) {
                btnAdd.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onAddToCartClick(product);
                    }
                });
            }
        }
    }
}
