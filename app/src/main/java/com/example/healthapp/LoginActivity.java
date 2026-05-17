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

public class LoginActivity extends AppCompatActivity {

    EditText edUserName, edPassword;
    Button btn;
    TextView tv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });

        edUserName = findViewById(R.id.editTextLoginUserName);
        edPassword = findViewById(R.id.editTextLoginPassword);
        btn = findViewById(R.id.buttonLogin);
        tv = findViewById(R.id.textViewNewUser);

        btn.setOnClickListener(v -> {

            String username = edUserName.getText().toString().trim();
            String password = edPassword.getText().toString().trim();

            Database db = new Database(getApplicationContext()); // ✅ FIXED

            if (username.isEmpty() || password.isEmpty()) {

                Toast.makeText(this,
                        "Please fill all the details", Toast.LENGTH_SHORT).show();

            } else {

                if (db.login(username, password) == 1) {

                    Toast.makeText(this,
                            "Login Success", Toast.LENGTH_SHORT).show();

                    // Save session
                    SharedPreferences sharedPreferences =
                            getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("username", username);
                    editor.apply();

                    // Go to Home
                    startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                    finish(); // prevent back to login

                } else {

                    Toast.makeText(this,
                            "Invalid Username or Password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Go to Registration
        tv.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegistrationActivity.class))
        );
    }
}