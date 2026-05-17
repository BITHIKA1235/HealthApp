package com.example.healthapp;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class CartBuyMedicineActivity extends AppCompatActivity {

    HashMap<String, String> item;
    ArrayList<HashMap<String, String>> list;
    SimpleAdapter sa;
    ListView lst;
    TextView tv;

    private DatePickerDialog datePickerDialog;
    private Button datebutton, btncheckout, btnback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart_buy_medicine);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // IDS
        datebutton = findViewById(R.id.buttonBMCartDate);
        btncheckout = findViewById(R.id.buttonBMGCartCkeckout);
        btnback = findViewById(R.id.buttonHADBack);
        tv = findViewById(R.id.textViewBMTotalCost);
        lst = findViewById(R.id.ListViewHA);

        SharedPreferences sp = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
        String username = sp.getString("username", "");

        Database db = new Database(getApplicationContext());

        float totalAmount = 0;

        // ✅ FETCH CORRECT DATA
        ArrayList<String> dbData = db.getCartData(username, "Medicine");

        list = new ArrayList<>();

        for (String arrData : dbData) {

            String name = "";
            float price = 0;

            if (arrData != null && arrData.contains("$")) {
                String[] parts = arrData.split("\\$");

                if (parts.length >= 2) {
                    name = parts[0];

                    try {
                        // ✅ SAFE PARSE (NO 0 ISSUE)
                        price = Float.parseFloat(parts[1].trim());
                    } catch (Exception e) {
                        price = 0;
                    }
                }
            }

            totalAmount += price;

            item = new HashMap<>();
            item.put("Line1", name);
            item.put("Line2", "");
            item.put("Line3", "");
            item.put("Line4", "");
            item.put("Line5", "Cost: ₹" + String.format("%.2f", price));

            list.add(item);
        }

        // ✅ TOTAL DISPLAY
        tv.setText("Total Cost: ₹" + String.format("%.2f", totalAmount));

        // LISTVIEW
        sa = new SimpleAdapter(this, list,
                R.layout.multi_lines,
                new String[]{"Line1", "Line2", "Line3", "Line4", "Line5"},
                new int[]{R.id.line_a, R.id.line_b, R.id.line_c, R.id.line_d, R.id.line_e});
        lst.setAdapter(sa);

        // DATE PICKER
        initDatePicker();
        datebutton.setOnClickListener(v -> datePickerDialog.show());

        // BACK
        btnback.setOnClickListener(v ->
                startActivity(new Intent(CartBuyMedicineActivity.this, BuyMedicineActivity.class)));

        // CHECKOUT
        btncheckout.setOnClickListener(v -> {
            Intent it=new Intent(CartBuyMedicineActivity.this,BuyMedicineBookActivity.class);
            it.putExtra("price",tv.getText());
            it.putExtra("Adapter",datebutton.getText());
            startActivity(it);
        });
    }

    private void initDatePicker() {
        DatePickerDialog.OnDateSetListener listener = (view, y, m, d) -> {
            m = m + 1;
            datebutton.setText(d + "/" + m + "/" + y);
        };

        Calendar cal = Calendar.getInstance();
        datePickerDialog = new DatePickerDialog(this, listener,
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker().setMinDate(cal.getTimeInMillis() + 86400000);
    }
}