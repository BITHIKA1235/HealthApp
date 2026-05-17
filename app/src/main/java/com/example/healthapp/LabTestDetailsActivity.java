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

public class LabTestDetailsActivity extends AppCompatActivity {
    TextView tvPackageName, tvTotalCost;
    EditText edDetails;
    Button btnAddToCart, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lab_test_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvPackageName = findViewById(R.id.textViewLDPackageName);
        tvTotalCost = findViewById(R.id.textViewBMDTotalCost);
        edDetails = findViewById(R.id.editTextBMDTextMultiline);
        btnAddToCart = findViewById(R.id.buttonBMDAddToCart);
        btnBack = findViewById(R.id.buttonBMDBack);

        edDetails.setKeyListener(null);
        Intent intent = getIntent();

        tvPackageName.setText(intent.getStringExtra("text1"));

        String details = intent.getStringExtra("text2") + "\n" +
                intent.getStringExtra("text3") + "\n" +
                intent.getStringExtra("text4");
        edDetails.setText(details);

        tvTotalCost.setText("Total Cost: ₹" + intent.getStringExtra("text5") + "/-");

        btnBack.setOnClickListener(v ->
                startActivity(new Intent(LabTestDetailsActivity.this, LabTestActivity.class))
        );

        btnAddToCart.setOnClickListener(v -> {
            SharedPreferences sp = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
            String username = sp.getString("username", "");
            if (username.equals("")) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                return;
            }

            String product = tvPackageName.getText().toString();
            float price = Float.parseFloat(intent.getStringExtra("text5").replaceAll("[^0-9.]", ""));

            Database db = new Database(getApplicationContext());

            // FIXED: Compare with 1 since checkCart returns int (0 or 1)
            if (db.checkCart(username, product, "Lab") == 1) {
                Toast.makeText(this, "Product Already Added", Toast.LENGTH_SHORT).show();
            } else {
                db.addCart(username, product, price, "Lab");
                Toast.makeText(this, "Record Inserted to Cart", Toast.LENGTH_SHORT).show();

                // Optional: Show cart count after adding
                int cartCount = db.getCartData(username, "Lab").size();
                Toast.makeText(this, "Cart now has " + cartCount + " item(s)", Toast.LENGTH_SHORT).show();
            }
        });
    }
}