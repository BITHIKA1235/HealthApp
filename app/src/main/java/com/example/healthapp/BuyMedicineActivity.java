package com.example.healthapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;

public class BuyMedicineActivity extends AppCompatActivity {

    private String[][] packages = {
            {"Uprise-D3 1000IU Capsule", "", "", "", "50"},
            {"HealthVit Chromium Picolinate 200mcg Capsule", "", "", "", "305"},
            {"Vitamin B Complex Capsules", "", "", "", "448"},
            {"Inlife Vitamin E Wheat Germ Oil Capsule", "", "", "", "539"},
            {"Dolo 650 Tablet", "", "", "", "30"},
            {"Crocin 650 Advance Tablet", "", "", "", "50"},
            {"Strepsils Medicated Lozenges for Sore Throat", "", "", "", "40"},
            {"Tata 1mg Calcium + Vitamin D3", "", "", "", "30"},
            {"Feronia -XT Tablet", "", "", "", "130"},
    };

    String[] package_details = {
            "Building and keeping the bones & teeth strong\nReducing Fatigue/stress and muscular pains\nBoosting immunity",
            "Chromium helps insulin regulation",
            "Relief from vitamin B deficiencies",
            "Improves skin health",
            "Relieves pain and fever",
            "Safe for heart patients",
            "Relieves throat infection",
            "Improves bone strength",
            "Reduces iron deficiency"
    };

    HashMap<String, String> item;
    ArrayList<HashMap<String, String>> list;
    SimpleAdapter sa;
    ListView lst;
    Button btnBack, btngotocart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_buy_medicine);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // ✅ IDs (Make sure XML IDs match these)
        lst = findViewById(R.id.ListViewHA);
        btnBack = findViewById(R.id.buttonHADBack);
        btngotocart = findViewById(R.id.buttonBMGCartCkeckout);

        // GO TO CART
        btngotocart.setOnClickListener(v ->
                startActivity(new Intent(BuyMedicineActivity.this, CartBuyMedicineActivity.class)));

        // BACK
        btnBack.setOnClickListener(v ->
                startActivity(new Intent(BuyMedicineActivity.this, HomeActivity.class)));

        // LIST DATA
        list = new ArrayList<>();

        for (int i = 0; i < packages.length; i++) {
            item = new HashMap<>();
            item.put("Line1", packages[i][0]);
            item.put("Line2", "");
            item.put("Line3", "");
            item.put("Line4", "");
            item.put("Line5", "Cost: ₹" + packages[i][4]); // ✅ Correct
            list.add(item);
        }

        // ADAPTER
        sa = new SimpleAdapter(this, list,
                R.layout.multi_lines,
                new String[]{"Line1", "Line2", "Line3", "Line4", "Line5"},
                new int[]{R.id.line_a, R.id.line_b, R.id.line_c, R.id.line_d, R.id.line_e});

        lst.setAdapter(sa);

        // ✅ CLICK LISTENER (CORRECT PRICE FLOW)
        lst.setOnItemClickListener((parent, view, i, l) -> {

            Intent it = new Intent(BuyMedicineActivity.this, BuyMedicineDetailsActivity.class);

            it.putExtra("text1", packages[i][0]);      // Name
            it.putExtra("text2", package_details[i]); // Description
            it.putExtra("text5", packages[i][4]);     // ✅ ONLY PRICE (IMPORTANT)

            startActivity(it);
        });
    }
}