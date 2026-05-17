package com.example.healthapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class BuyMedicineBookActivity extends AppCompatActivity {

    EditText edname, edaddress, edcontact, edpincode;
    Button btnBooking;

    String totalPrice = "";
    String date = "";
    String time = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_buy_medicine_book);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // INIT
        edname = findViewById(R.id.editTextBookBMBPfullname);
        edaddress = findViewById(R.id.editTextBMBPAddress);
        edcontact = findViewById(R.id.editTextBMBPContact);
        edpincode = findViewById(R.id.editTextBMBPPincode);
        btnBooking = findViewById(R.id.buttonBMBPBook);

        Intent intent = getIntent();

        // ================= GET PRICE =================
        String priceString = intent.getStringExtra("price");
        if (priceString != null && priceString.contains(":")) {
            String[] parts = priceString.split(":");
            totalPrice = parts.length >= 2 ? parts[1].trim() : "0";
        } else {
            totalPrice = priceString != null ? priceString.trim() : "0";
        }

        // ================= GET DATE (FIXED) =================
        date = intent.getStringExtra("date");

        // ✅ IMPORTANT FIX → never allow null/empty
        if (date == null || date.trim().isEmpty()) {
            date = "Not Set";
        }

        // ✅ FIX TIME (medicine usually doesn't have time)
        time = "-";

        // 🔍 DEBUG (optional)
        Log.d("BOOK_DEBUG", "Received Date: " + date);

        // BUTTON CLICK
        btnBooking.setOnClickListener(v -> {
            if (validateInputs()) {
                bookAppointment();
            }
        });
    }

    // ================= VALIDATION =================
    private boolean validateInputs() {

        String name = edname.getText().toString().trim();
        String address = edaddress.getText().toString().trim();
        String contact = edcontact.getText().toString().trim();
        String pincode = edpincode.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Enter full name", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (address.isEmpty()) {
            Toast.makeText(this, "Enter address", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (contact.length() != 10) {
            Toast.makeText(this, "Enter valid 10-digit number", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (pincode.length() != 6) {
            Toast.makeText(this, "Enter valid pincode", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    // ================= BOOK ORDER =================
    private void bookAppointment() {

        SharedPreferences sp = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
        String username = sp.getString("username", "");

        if (username.isEmpty()) {
            Toast.makeText(this, "Login required", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String fullname = edname.getText().toString().trim();
        String address = edaddress.getText().toString().trim();
        String contact = edcontact.getText().toString().trim();
        String pincode = edpincode.getText().toString().trim();

        Database db = new Database(getApplicationContext());

        // 🔍 DEBUG
        Log.d("FINAL_SAVE", "Saving Date: " + date);

        boolean isAdded = db.addOrder(
                username,
                fullname,
                address,
                contact,
                pincode,
                date,        // ✅ FIXED (never null)
                time,        // ✅ FIXED
                totalPrice,
                "Medicine"
        );

        if (isAdded) {

            db.removeAllCart(username, "Medicine");

            Toast.makeText(this,
                    "Order Placed Successfully!",
                    Toast.LENGTH_LONG).show();

            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();

        } else {
            Toast.makeText(this,
                    "Order Failed",
                    Toast.LENGTH_SHORT).show();
        }
    }
}