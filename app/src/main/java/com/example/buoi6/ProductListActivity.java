package com.example.buoi6;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.buoi6.adapters.ProductAdapter;
import com.example.buoi6.database.DatabaseHelper;
import com.example.buoi6.models.Product;
import com.example.buoi6.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class ProductListActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {

    private RecyclerView rvProducts;
    private TextInputEditText edtSearch;
    private TextView txtUserName, txtViewAll;
    
    private ProductAdapter adapter;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private String currentCategory = "Tất cả";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupRecyclerView();
        setupSearch();
        setupCategoryButtons();
        loadProducts();
    }

    private void initViews() {
        rvProducts = findViewById(R.id.rvProducts);
        edtSearch = findViewById(R.id.edtSearch);
        txtViewAll = findViewById(R.id.txtViewAll);
        
        // Setup notification click
        TextView txtNotification = findViewById(R.id.txtNotification);
        if (txtNotification != null) {
            txtNotification.setOnClickListener(v -> {
                // Show profile or logout option
                Intent intent = new Intent(this, ProfileActivity.class);
                startActivity(intent);
            });
        }
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(this, this);
        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        rvProducts.setAdapter(adapter);
    }

    private void setupSearch() {
        if (edtSearch != null) {
            edtSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchProducts(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void setupCategoryButtons() {
        // Find all category buttons and set click listeners
        View btnAll = findViewById(R.id.btnCategoryAll);
        View btnVietnam = findViewById(R.id.btnCategoryVietnam);
        View btnKorea = findViewById(R.id.btnCategoryKorea);
        View btnJapan = findViewById(R.id.btnCategoryJapan);
        View btnCombo = findViewById(R.id.btnCategoryCombo);

        View.OnClickListener categoryClickListener = v -> {
            String category = "Tất cả";
            int id = v.getId();
            if (id == R.id.btnCategoryVietnam) {
                category = "Mì Việt Nam";
            } else if (id == R.id.btnCategoryKorea) {
                category = "Mì Hàn Quốc";
            } else if (id == R.id.btnCategoryJapan) {
                category = "Mì Nhật Bản";
            } else if (id == R.id.btnCategoryCombo) {
                category = "Combo";
            }
            currentCategory = category;
            loadProducts();
        };

        if (btnAll != null) btnAll.setOnClickListener(categoryClickListener);
        if (btnVietnam != null) btnVietnam.setOnClickListener(categoryClickListener);
        if (btnKorea != null) btnKorea.setOnClickListener(categoryClickListener);
        if (btnJapan != null) btnJapan.setOnClickListener(categoryClickListener);
        if (btnCombo != null) btnCombo.setOnClickListener(categoryClickListener);
    }

    private void loadProducts() {
        List<Product> products = dbHelper.getProductsByCategory(currentCategory);
        adapter.setProducts(products);
    }

    private void searchProducts(String keyword) {
        if (keyword.isEmpty()) {
            loadProducts();
        } else {
            List<Product> products = dbHelper.searchProducts(keyword);
            adapter.setProducts(products);
        }
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(this, ProductDetailActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
    }

    @Override
    public void onAddToCartClick(Product product) {
        // TODO: Implement add to cart
        android.widget.Toast.makeText(this, 
            "Đã thêm " + product.getName() + " vào giỏ hàng", 
            android.widget.Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }
}
