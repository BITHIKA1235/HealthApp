package com.example.healthapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LabTestBookActivity extends AppCompatActivity {
    EditText edname, edaddress, edcontact, edpincode;  // Changed back to EditText
    Button btnBooking;
    String[] priceDetails;
    String date;
    String time;
    String totalPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_lab_test_book);

            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });

            // Initialize views - use EditText for user input
            edname = findViewById(R.id.editTextBookBMBPfullname);
            edaddress = findViewById(R.id.editTextBMBPAddress);
            edcontact = findViewById(R.id.editTextBMBPContact);
            edpincode = findViewById(R.id.editTextBMBPPincode);
            btnBooking = findViewById(R.id.buttonBMBPBook);

            // Get data from intent
            Intent intent = getIntent();
            if (intent.hasExtra("price")) {
                String priceString = intent.getStringExtra("price");
                if (priceString != null) {
                    priceDetails = priceString.split(java.util.regex.Pattern.quote(":"));
                    if (priceDetails.length >= 2) {
                        totalPrice = priceDetails[1];
                    } else {
                        totalPrice = priceString;
                    }
                }
            }
            date = intent.getStringExtra("date");
            time = intent.getStringExtra("time");

            // Set click listener for book appointment button
            btnBooking.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Validate input fields
                    if (validateInputs()) {
                        bookAppointment();
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private boolean validateInputs() {
        try {
            String name = edname.getText().toString().trim();
            String address = edaddress.getText().toString().trim();
            String contact = edcontact.getText().toString().trim();
            String pincode = edpincode.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter full name", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (address.isEmpty()) {
                Toast.makeText(this, "Please enter address", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (contact.isEmpty()) {
                Toast.makeText(this, "Please enter contact number", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (contact.length() < 10) {
                Toast.makeText(this, "Please enter valid 10-digit contact number", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (pincode.isEmpty()) {
                Toast.makeText(this, "Please enter pincode", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (pincode.length() < 6) {
                Toast.makeText(this, "Please enter valid 6-digit pincode", Toast.LENGTH_SHORT).show();
                return false;
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Validation error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private void bookAppointment() {
        try {
            SharedPreferences sp = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
            String username = sp.getString("username", "");

            if (username.isEmpty()) {
                Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, LoginActivity.class);
                startActivity(intent);
                finish();
                return;
            }

            // Get values from EditText
            String fullname = edname.getText().toString().trim();
            String address = edaddress.getText().toString().trim();
            String contact = edcontact.getText().toString().trim();
            String pincode = edpincode.getText().toString().trim();

            String finalTotalPrice = (totalPrice != null && !totalPrice.isEmpty()) ? totalPrice : "0";
            String currentDate = date != null ? date : java.text.SimpleDateFormat.getInstance().format(new java.util.Date());
            String currentTime = time != null ? time : new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());

            Database db = new Database(getApplicationContext());

            // Call addOrder method with all 9 parameters
            boolean isOrderAdded = db.addOrder(
                    username,
                    fullname,
                    address,
                    contact,
                    pincode,
                    currentDate,
                    currentTime,
                    finalTotalPrice,
                    "Lab Test"
            );

            if (isOrderAdded) {
                // Remove all lab test items from cart after successful booking
                try {
                    db.removeAllCart(username, "Lab");
                    Toast.makeText(LabTestBookActivity.this,
                            "Appointment Booked Successfully! Cart cleared.",
                            Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(LabTestBookActivity.this,
                            "Appointment Booked but cart couldn't be cleared.",
                            Toast.LENGTH_LONG).show();
                }

                // Navigate back to home
                Intent intent = new Intent(LabTestBookActivity.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(LabTestBookActivity.this,
                        "Failed to book appointment. Please try again.",
                        Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error booking appointment: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}