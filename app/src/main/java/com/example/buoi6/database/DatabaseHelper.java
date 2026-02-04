package com.example.buoi6.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.buoi6.models.Product;
import com.example.buoi6.models.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "buoi6_db";
    private static final int DATABASE_VERSION = 1;

    // User table
    private static final String TABLE_USER = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USER_NAME = "name";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PHONE = "phone";
    private static final String COL_USER_PASSWORD = "password";
    private static final String COL_USER_CREATED_AT = "created_at";

    // Product table
    private static final String TABLE_PRODUCT = "products";
    private static final String COL_PRODUCT_ID = "id";
    private static final String COL_PRODUCT_NAME = "name";
    private static final String COL_PRODUCT_CATEGORY = "category";
    private static final String COL_PRODUCT_DESCRIPTION = "description";
    private static final String COL_PRODUCT_PRICE = "price";
    private static final String COL_PRODUCT_RATING = "rating";
    private static final String COL_PRODUCT_REVIEW_COUNT = "review_count";
    private static final String COL_PRODUCT_IMAGE_URL = "image_url";
    private static final String COL_PRODUCT_IS_HOT = "is_hot";
    private static final String COL_PRODUCT_STOCK = "stock";
    private static final String COL_PRODUCT_CREATED_AT = "created_at";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create User table
        String createUserTable = "CREATE TABLE " + TABLE_USER + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT NOT NULL, " +
                COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_USER_PHONE + " TEXT, " +
                COL_USER_PASSWORD + " TEXT NOT NULL, " +
                COL_USER_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createUserTable);

        // Create Product table
        String createProductTable = "CREATE TABLE " + TABLE_PRODUCT + " (" +
                COL_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PRODUCT_NAME + " TEXT NOT NULL, " +
                COL_PRODUCT_CATEGORY + " TEXT, " +
                COL_PRODUCT_DESCRIPTION + " TEXT, " +
                COL_PRODUCT_PRICE + " REAL NOT NULL, " +
                COL_PRODUCT_RATING + " REAL DEFAULT 0, " +
                COL_PRODUCT_REVIEW_COUNT + " INTEGER DEFAULT 0, " +
                COL_PRODUCT_IMAGE_URL + " TEXT, " +
                COL_PRODUCT_IS_HOT + " INTEGER DEFAULT 0, " +
                COL_PRODUCT_STOCK + " INTEGER DEFAULT 0, " +
                COL_PRODUCT_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createProductTable);

        // Insert sample products
        insertSampleProducts(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCT);
        onCreate(db);
    }

    private void insertSampleProducts(SQLiteDatabase db) {
        String[][] products = {
                {"Mì Hảo Hảo Chua Cay", "Mì Việt Nam", "Mì ăn liền vị chua cay đặc trưng", "4500", "4.5", "342", "", "1", "100"},
                {"Mì Omachi Xốt Bò Hầm", "Mì Việt Nam", "Mì khoai tây với xốt bò hầm đậm đà", "8000", "4.7", "256", "", "1", "80"},
                {"Mì Cay Samyang", "Mì Hàn Quốc", "Mì cay Hàn Quốc siêu cay", "25000", "4.8", "520", "", "1", "50"},
                {"Mì Shin Ramyun", "Mì Hàn Quốc", "Mì cay truyền thống Hàn Quốc", "18000", "4.6", "380", "", "0", "60"},
                {"Mì Nissin Seafood", "Mì Nhật Bản", "Mì hải sản Nhật Bản", "15000", "4.4", "210", "", "0", "70"},
                {"Mì Indomie Mi Goreng", "Mì Indonesia", "Mì khô Indonesia đặc biệt", "6000", "4.3", "180", "", "0", "90"},
                {"Combo 5 Mì Hảo Hảo", "Combo", "Combo 5 gói mì Hảo Hảo tiết kiệm", "20000", "4.6", "150", "", "1", "40"},
                {"Mì Kokomi Tôm Chua Cay", "Mì Việt Nam", "Mì Kokomi vị tôm chua cay", "3500", "4.2", "120", "", "0", "100"}
        };

        for (String[] product : products) {
            ContentValues values = new ContentValues();
            values.put(COL_PRODUCT_NAME, product[0]);
            values.put(COL_PRODUCT_CATEGORY, product[1]);
            values.put(COL_PRODUCT_DESCRIPTION, product[2]);
            values.put(COL_PRODUCT_PRICE, Double.parseDouble(product[3]));
            values.put(COL_PRODUCT_RATING, Double.parseDouble(product[4]));
            values.put(COL_PRODUCT_REVIEW_COUNT, Integer.parseInt(product[5]));
            values.put(COL_PRODUCT_IMAGE_URL, product[6]);
            values.put(COL_PRODUCT_IS_HOT, Integer.parseInt(product[7]));
            values.put(COL_PRODUCT_STOCK, Integer.parseInt(product[8]));
            db.insert(TABLE_PRODUCT, null, values);
        }
    }

    // ==================== USER METHODS ====================

    public long registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, user.getName());
        values.put(COL_USER_EMAIL, user.getEmail());
        values.put(COL_USER_PHONE, user.getPhone());
        values.put(COL_USER_PASSWORD, user.getPassword());
        
        long result = db.insert(TABLE_USER, null, values);
        return result;
    }

    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER, new String[]{COL_USER_ID},
                COL_USER_EMAIL + "=?", new String[]{email},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER, null,
                COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{email, password},
                null, null, null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)));
            user.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)));
            user.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PHONE)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD)));
            user.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_CREATED_AT)));
        }
        cursor.close();
        return user;
    }

    public User getUserById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER, null,
                COL_USER_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)));
            user.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)));
            user.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PHONE)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD)));
            user.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_CREATED_AT)));
        }
        cursor.close();
        return user;
    }

    public int updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, user.getName());
        values.put(COL_USER_EMAIL, user.getEmail());
        values.put(COL_USER_PHONE, user.getPhone());
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            values.put(COL_USER_PASSWORD, user.getPassword());
        }
        return db.update(TABLE_USER, values, COL_USER_ID + "=?",
                new String[]{String.valueOf(user.getId())});
    }

    // ==================== PRODUCT METHODS ====================

    public long addProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PRODUCT_NAME, product.getName());
        values.put(COL_PRODUCT_CATEGORY, product.getCategory());
        values.put(COL_PRODUCT_DESCRIPTION, product.getDescription());
        values.put(COL_PRODUCT_PRICE, product.getPrice());
        values.put(COL_PRODUCT_RATING, product.getRating());
        values.put(COL_PRODUCT_REVIEW_COUNT, product.getReviewCount());
        values.put(COL_PRODUCT_IMAGE_URL, product.getImageUrl());
        values.put(COL_PRODUCT_IS_HOT, product.isHot() ? 1 : 0);
        values.put(COL_PRODUCT_STOCK, product.getStock());
        return db.insert(TABLE_PRODUCT, null, values);
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCT, null, null, null, null, null,
                COL_PRODUCT_CREATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Product product = cursorToProduct(cursor);
                products.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return products;
    }

    public List<Product> getProductsByCategory(String category) {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;
        
        if (category == null || category.isEmpty() || category.equals("Tất cả")) {
            cursor = db.query(TABLE_PRODUCT, null, null, null, null, null,
                    COL_PRODUCT_CREATED_AT + " DESC");
        } else {
            cursor = db.query(TABLE_PRODUCT, null,
                    COL_PRODUCT_CATEGORY + "=?", new String[]{category},
                    null, null, COL_PRODUCT_CREATED_AT + " DESC");
        }

        if (cursor.moveToFirst()) {
            do {
                Product product = cursorToProduct(cursor);
                products.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return products;
    }

    public List<Product> searchProducts(String keyword) {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCT, null,
                COL_PRODUCT_NAME + " LIKE ? OR " + COL_PRODUCT_CATEGORY + " LIKE ?",
                new String[]{"%" + keyword + "%", "%" + keyword + "%"},
                null, null, COL_PRODUCT_CREATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Product product = cursorToProduct(cursor);
                products.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return products;
    }

    public Product getProductById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCT, null,
                COL_PRODUCT_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);

        Product product = null;
        if (cursor.moveToFirst()) {
            product = cursorToProduct(cursor);
        }
        cursor.close();
        return product;
    }

    public int updateProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PRODUCT_NAME, product.getName());
        values.put(COL_PRODUCT_CATEGORY, product.getCategory());
        values.put(COL_PRODUCT_DESCRIPTION, product.getDescription());
        values.put(COL_PRODUCT_PRICE, product.getPrice());
        values.put(COL_PRODUCT_RATING, product.getRating());
        values.put(COL_PRODUCT_REVIEW_COUNT, product.getReviewCount());
        values.put(COL_PRODUCT_IMAGE_URL, product.getImageUrl());
        values.put(COL_PRODUCT_IS_HOT, product.isHot() ? 1 : 0);
        values.put(COL_PRODUCT_STOCK, product.getStock());
        return db.update(TABLE_PRODUCT, values, COL_PRODUCT_ID + "=?",
                new String[]{String.valueOf(product.getId())});
    }

    public int deleteProduct(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_PRODUCT, COL_PRODUCT_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public List<Product> getHotProducts() {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCT, null,
                COL_PRODUCT_IS_HOT + "=1", null,
                null, null, COL_PRODUCT_RATING + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Product product = cursorToProduct(cursor);
                products.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return products;
    }

    private Product cursorToProduct(Cursor cursor) {
        Product product = new Product();
        product.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_ID)));
        product.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_NAME)));
        product.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_CATEGORY)));
        product.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_DESCRIPTION)));
        product.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRODUCT_PRICE)));
        product.setRating(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRODUCT_RATING)));
        product.setReviewCount(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_REVIEW_COUNT)));
        product.setImageUrl(cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_IMAGE_URL)));
        product.setHot(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_IS_HOT)) == 1);
        product.setStock(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_STOCK)));
        product.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_CREATED_AT)));
        return product;
    }
}
