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

public class LabTestActivity extends AppCompatActivity {

    String[][] packages = {
            {"Package 1 : Full Body Checkup", "", "", "", "999"},
            {"Package 2 : Blood Glucose Fasting", "", "", "", "299"},
            {"Package 3 : Thyroid Check", "", "", "", "499"},
            {"Package 4 : Immunity Check", "", "", "", "699"},
            {"Package 5 : Liver Function Test", "", "", "", "599"},
    };

    String[][] packages_details = {
            {"Full Body Checkup", "Blood Test", "Urine Test", "Diabetes Test", "999"},
            {"Blood Glucose Fasting", "Fasting Sugar", "Post Meal Sugar", "HbA1c Test", "299"},
            {"Thyroid Check", "T3 Test", "T4 Test", "TSH Test", "499"},
            {"Immunity Check", "Vitamin C", "Vitamin D", "Zinc Level", "699"},
            {"Liver Function Test", "Bilirubin", "SGPT", "SGOT", "599"},
    };

    HashMap<String, String> item;
    ArrayList<HashMap<String, String>> list;
    SimpleAdapter sa;

    Button btnGotoCart, btnBack;
    ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lab_test);

        // ✅ IMPORTANT FIX: Prevent UI from pushing content down
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, systemBars.bottom);
            return insets;
        });

        btnGotoCart = findViewById(R.id.buttonBMGCartCkeckout);
        btnBack = findViewById(R.id.buttonHADBack);
        listView = findViewById(R.id.ListViewHA);

        btnBack.setOnClickListener(v ->
                startActivity(new Intent(LabTestActivity.this, HomeActivity.class))
        );

        btnGotoCart.setOnClickListener(v ->
                startActivity(new Intent(LabTestActivity.this, CardLabActivity.class))
        );

        list = new ArrayList<>();

        for (int i = 0; i < packages.length; i++) {
            item = new HashMap<>();
            item.put("line1", packages[i][0]);
            item.put("line2", packages[i][1]);
            item.put("line3", packages[i][2]);
            item.put("line4", packages[i][3]);
            item.put("line5", "Total Cost: " + packages[i][4] + "/-");
            list.add(item);
        }

        sa = new SimpleAdapter(
                this,
                list,
                R.layout.multi_lines,
                new String[]{"line1", "line2", "line3", "line4", "line5"},
                new int[]{R.id.line_a, R.id.line_b, R.id.line_c, R.id.line_d, R.id.line_e}
        );

        listView.setAdapter(sa);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent it = new Intent(LabTestActivity.this, LabTestDetailsActivity.class);

            it.putExtra("text1", packages_details[position][0]);
            it.putExtra("text2", packages_details[position][1]);
            it.putExtra("text3", packages_details[position][2]);
            it.putExtra("text4", packages_details[position][3]);
            it.putExtra("text5", packages_details[position][4]);

            startActivity(it);
        });
    }
}