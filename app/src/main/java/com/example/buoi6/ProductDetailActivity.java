package com.example.buoi6;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.buoi6.database.DatabaseHelper;
import com.example.buoi6.models.Product;

public class ProductDetailActivity extends AppCompatActivity {

    private ImageView imgProduct;
    private TextView txtCategory, txtName, txtRating, txtPrice, txtDescription;
    private TextView txtBrand, txtOrigin, txtExpiry, txtStock;
    private TextView txtQuantity;
    private ImageButton btnBack, btnShare, btnHeart;
    private Button btnMinus, btnPlus, btnAddToCart, btnBuyNow;

    private DatabaseHelper dbHelper;
    private Product product;
    private int quantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        dbHelper = DatabaseHelper.getInstance(this);

        int productId = getIntent().getIntExtra("product_id", -1);
        if (productId == -1) {
            Toast.makeText(this, "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        product = dbHelper.getProductById(productId);
        if (product == null) {
            Toast.makeText(this, "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        displayProduct();
        setupListeners();
    }

    private void initViews() {
        imgProduct = findViewById(R.id.imgProduct);
        txtCategory = findViewById(R.id.txtCategory);
        txtName = findViewById(R.id.txtName);
        txtRating = findViewById(R.id.txtRating);
        txtPrice = findViewById(R.id.txtPrice);
        txtDescription = findViewById(R.id.txtDescription);
        txtBrand = findViewById(R.id.txtBrand);
        txtOrigin = findViewById(R.id.txtOrigin);
        txtExpiry = findViewById(R.id.txtExpiry);
        txtStock = findViewById(R.id.txtStock);
        txtQuantity = findViewById(R.id.txtQuantity);
        
        btnBack = findViewById(R.id.btnBack);
        btnShare = findViewById(R.id.btnShare);
        btnHeart = findViewById(R.id.btnHeart);
        btnMinus = findViewById(R.id.btnMinus);
        btnPlus = findViewById(R.id.btnPlus);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnBuyNow = findViewById(R.id.btnBuyNow);
    }

    private void displayProduct() {
        if (txtCategory != null) txtCategory.setText(product.getCategory());
        if (txtName != null) txtName.setText(product.getName());
        if (txtRating != null) txtRating.setText(product.getFormattedRating());
        if (txtPrice != null) txtPrice.setText(product.getFormattedPrice());
        if (txtDescription != null) txtDescription.setText(product.getDescription());
        if (txtQuantity != null) txtQuantity.setText(String.valueOf(quantity));
        
        if (txtStock != null) {
            if (product.getStock() > 0) {
                txtStock.setText("Tình trạng: Còn hàng (" + product.getStock() + ")");
                txtStock.setTextColor(getResources().getColor(R.color.green_600));
            } else {
                txtStock.setText("Tình trạng: Hết hàng");
                txtStock.setTextColor(getResources().getColor(R.color.red_600));
            }
        }
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnShare != null) {
            btnShare.setOnClickListener(v -> shareProduct());
        }

        if (btnHeart != null) {
            btnHeart.setOnClickListener(v -> {
                Toast.makeText(this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnMinus != null) {
            btnMinus.setOnClickListener(v -> {
                if (quantity > 1) {
                    quantity--;
                    txtQuantity.setText(String.valueOf(quantity));
                }
            });
        }

        if (btnPlus != null) {
            btnPlus.setOnClickListener(v -> {
                if (quantity < product.getStock()) {
                    quantity++;
                    txtQuantity.setText(String.valueOf(quantity));
                } else {
                    Toast.makeText(this, "Số lượng vượt quá tồn kho", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnAddToCart != null) {
            btnAddToCart.setOnClickListener(v -> {
                Toast.makeText(this, 
                    "Đã thêm " + quantity + " " + product.getName() + " vào giỏ hàng", 
                    Toast.LENGTH_SHORT).show();
            });
        }

        if (btnBuyNow != null) {
            btnBuyNow.setOnClickListener(v -> {
                Toast.makeText(this, "Chức năng mua ngay đang phát triển", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void shareProduct() {
        String shareText = product.getName() + "\n" +
                "Giá: " + product.getFormattedPrice() + "\n" +
                "Đánh giá: " + product.getFormattedRating();
        
        android.content.Intent shareIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareText);
        startActivity(android.content.Intent.createChooser(shareIntent, "Chia sẻ sản phẩm"));
    }
}
