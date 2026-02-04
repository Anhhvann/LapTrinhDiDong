package com.example.buoi6;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.buoi6.database.DatabaseHelper;
import com.example.buoi6.models.User;
import com.example.buoi6.utils.SessionManager;

public class ProfileActivity extends AppCompatActivity {

    private TextView txtName, txtEmail, txtPhone;
    private Button btnLogout;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        initViews();
        loadUserInfo();
        setupListeners();
    }

    private void initViews() {
        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);
        txtPhone = findViewById(R.id.txtPhone);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void loadUserInfo() {
        int userId = sessionManager.getUserId();
        currentUser = dbHelper.getUserById(userId);

        if (currentUser != null) {
            if (txtName != null) txtName.setText(currentUser.getName());
            if (txtEmail != null) txtEmail.setText(currentUser.getEmail());
            if (txtPhone != null) {
                String phone = currentUser.getPhone();
                txtPhone.setText(phone != null && !phone.isEmpty() ? phone : "Chưa cập nhật");
            }
        }
    }

    private void setupListeners() {
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> showLogoutDialog());
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
