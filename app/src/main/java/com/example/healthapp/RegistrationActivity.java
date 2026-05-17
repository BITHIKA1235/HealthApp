package com.example.healthapp;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Intent;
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

public class RegistrationActivity extends AppCompatActivity {

    EditText edUsername, edEmail, edPassword, edConfirm;
    Button btn;
    TextView tv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_regristration);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        edUsername = findViewById(R.id.editTextBookBMBPfullname);
        edEmail = findViewById(R.id.editTextBMBPAddress);
        edPassword = findViewById(R.id.editTextBMBPPincode);
        edConfirm = findViewById(R.id.editTextBMBPContact);
        btn = findViewById(R.id.buttonBMBPBook);
        tv = findViewById(R.id.textViewExistingUser);

        // Go to Login
        tv.setOnClickListener(v ->
                startActivity(new Intent(RegistrationActivity.this, LoginActivity.class))
        );

        // Register button
        btn.setOnClickListener(v -> {git

            String username = edUsername.getText().toString().trim();
            String email = edEmail.getText().toString().trim();
            String password = edPassword.getText().toString().trim();
            String confirm = edConfirm.getText().toString().trim();

            Database db = new Database(getApplicationContext()); // ✅ correct

            if (username.isEmpty() || email.isEmpty() ||
                    password.isEmpty() || confirm.isEmpty()) {

                Toast.makeText(this,
                        "Please fill all the details", Toast.LENGTH_SHORT).show();

            } else if (!password.equals(confirm)) {

                Toast.makeText(this,
                        "Password and confirm password didn't match",
                        Toast.LENGTH_SHORT).show();

            } else if (!isValidPassword(password)) {

                Toast.makeText(this,
                        "Password must contain at least 8 characters, letters, digits and special symbol",
                        Toast.LENGTH_SHORT).show();

            } else {

                db.register(username, email, password);

                Toast.makeText(this,
                        "Registration Successful", Toast.LENGTH_SHORT).show();

                startActivity(new Intent(this, LoginActivity.class));
                finish(); // optional but better
            }
        });
    }

    // Password validation
    public static boolean isValidPassword(String password) {

        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasLetter = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else {
                hasSpecial = true;
            }
        }

        return hasLetter && hasDigit && hasSpecial;
    }
}