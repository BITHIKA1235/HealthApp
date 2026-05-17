package com.example.healthapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;

public class OrderDetailActivity extends AppCompatActivity {

    HashMap<String, String> item;
    ArrayList<HashMap<String, String>> list;
    SimpleAdapter sa;
    ListView lst;
    Button btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_order_detail);

        View mainView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btn = findViewById(R.id.buttonHADBack);
        lst = findViewById(R.id.ListViewHA);

        btn.setOnClickListener(v -> finish());

        Database db = new Database(getApplicationContext());
        db.fixMissingDates();

        SharedPreferences sp = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
        String username = sp.getString("username", "");

        if (username.isEmpty()) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        ArrayList<String> data = db.getOrderData(username);
        list = new ArrayList<>();

        for (String record : data) {

            String[] d = record.split("\\|");
            if (d.length < 11) continue;

            String name = d[1];
            String address = d[2];
            String date = d[5];
            String time = d[6];
            String amount = d[7];
            String service = d[8];

            String safeDate = (date == null || date.equals("null")) ? "" : date;
            String safeTime = (time == null || time.equals("null")) ? "" : time;

            item = new HashMap<>();

            // clean address
            String cleanAddress = address
                    .replaceAll("(?i)fees.*", "")
                    .replaceAll("(?i)mobile.*", "")
                    .replaceAll("(?i)pin.*", "")
                    .replaceAll("\\|", "")
                    .trim();

            String cleanAmt = (amount == null || amount.equals("null") || amount.isEmpty())
                    ? "0"
                    : amount;

            if (service.equalsIgnoreCase("medicine")) {

                item.put("Line1", "👤 " + name);
                item.put("Line2", "📍 " + cleanAddress);
                item.put("Line3", "💰 Amount: Rs." + cleanAmt);
                item.put("Line4", safeDate.isEmpty() ? "⚠️ Delivery pending" : "📦 Delivery: " + safeDate);
                item.put("Line5", "━━━━━━━━ 💊 MEDICINE ORDER ━━━━━━━━");

            } else if (service.equalsIgnoreCase("lab") || service.equalsIgnoreCase("lab test")) {

                item.put("Line1", "🔬 " + name);
                item.put("Line2", "🏥 " + cleanAddress);
                item.put("Line3", "💰 Amount: Rs." + cleanAmt);
                item.put("Line4", (!safeDate.isEmpty() && !safeTime.isEmpty())
                        ? "📅 " + safeDate + " ⏰ " + safeTime
                        : "⚠️ Not scheduled");
                item.put("Line5", "━━━━━━━━ 🧪 LAB TEST ORDER ━━━━━━━━");

            } else {

                String doctorName = name.replace("Doctor Name :", "")
                        .replace("Dr.", "")
                        .trim();

                item.put("Line1", "👨‍⚕️ Dr. " + doctorName);
                item.put("Line2", "🏥 " + cleanAddress);
                item.put("Line3", "💰 Consultation Fee: Rs." + cleanAmt);
                item.put("Line4", (!safeDate.isEmpty() && !safeTime.isEmpty())
                        ? "📅 " + safeDate + " ⏰ " + safeTime
                        : "⚠️ Time not booked");
                item.put("Line5", "━━━━━━━━ 🩺 DOCTOR APPOINTMENT ━━━━━━━━");
            }

            list.add(item);
        }

        if (list.isEmpty()) {
            item = new HashMap<>();
            item.put("Line1", "📋 No Orders Found");
            item.put("Line2", "Place an order first");
            list.add(item);
        }

        sa = new SimpleAdapter(
                this,
                list,
                R.layout.multi_lines,
                new String[]{"Line1", "Line2", "Line3", "Line4", "Line5"},
                new int[]{R.id.line_a, R.id.line_b, R.id.line_c, R.id.line_d, R.id.line_e}
        );

        lst.setAdapter(sa);

        Toast.makeText(this, "📊 Total Orders: " + data.size(), Toast.LENGTH_LONG).show();
    }
}