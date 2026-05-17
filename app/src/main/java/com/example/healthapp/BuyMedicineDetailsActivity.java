package com.example.healthapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class BuyMedicineDetailsActivity extends AppCompatActivity {

    TextView tvPackageName, tvTotalCost;
    EditText edDetails;
    Button btnAddToCart, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_buy_medicine_details);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvPackageName = findViewById(R.id.textViewBMDPackageName);
        tvTotalCost = findViewById(R.id.textViewBMDTotalCost);
        edDetails = findViewById(R.id.editTextBMDTextMultiline);
        btnAddToCart = findViewById(R.id.buttonBMDAddToCart);
        btnBack = findViewById(R.id.buttonBMDBack);

        edDetails.setKeyListener(null);

        Intent intent = getIntent();

        // ✅ PACKAGE NAME
        String name = intent.getStringExtra("text1");
        tvPackageName.setText(name != null ? name : "No Name");

        // ✅ DESCRIPTION
        String details = intent.getStringExtra("text2");
        edDetails.setText(details != null ? details : "No details available");

        // ✅ PRICE
        String costStr = intent.getStringExtra("text5");

        float price = 0;
        try {
            if (costStr != null && !costStr.trim().isEmpty()) {
                price = Float.parseFloat(costStr.trim());
            } else {
                Toast.makeText(this, "Price not received!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            price = 0;
        }

        tvTotalCost.setText("Total Cost: ₹" + price + "/-");

        final float finalPrice = price;

        // ✅ BACK BUTTON
        btnBack.setOnClickListener(v ->
                startActivity(new Intent(BuyMedicineDetailsActivity.this, BuyMedicineActivity.class))
        );

        // ✅ ADD TO CART
        btnAddToCart.setOnClickListener(v -> {

            SharedPreferences sp = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
            String username = sp.getString("username", "");

            if (username.isEmpty()) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                return;
            }

            String product = tvPackageName.getText().toString();

            Database db = new Database(getApplicationContext());

            if (db.checkCart(username, product, "Medicine") == 1) {
                Toast.makeText(this, "Product Already Added", Toast.LENGTH_SHORT).show();
            } else {
                db.addCart(username, product, finalPrice, "Medicine");

                Toast.makeText(this, "Added to Cart", Toast.LENGTH_SHORT).show();

                // ✅ ADDED THIS PART (CART COUNT)
                int cartCount = db.getCartData(username, "Medicine").size();
                Toast.makeText(this, "Cart now has " + cartCount + " item(s)", Toast.LENGTH_SHORT).show();
            }
        });
    }
}