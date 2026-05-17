package com.example.healthapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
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

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class CardLabActivity extends AppCompatActivity {

    HashMap<String, String> item;
    ArrayList<HashMap<String, String>> list;
    SimpleAdapter sa;
    ListView lst;
    TextView tv;

    private DatePickerDialog datePickerDialog;
    private TimePickerDialog timePickerDialog;

    private Button datebutton, timeButton, btncheckout, btnback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_card_lab);

        // Views
        datebutton = findViewById(R.id.buttonCartDate);
        timeButton = findViewById(R.id.buttonCartTime);
        btncheckout = findViewById(R.id.buttonBMGCartCkeckout);
        btnback = findViewById(R.id.buttonHADBack);
        tv = findViewById(R.id.textViewTotal);
        lst = findViewById(R.id.ListViewHA);

        // Get username
        SharedPreferences sp = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
        String username = sp.getString("username", "");

        Database db = new Database(getApplicationContext());

        float totalAmount = 0;

        // ✅ FIXED: Changed from "Lab Test" to "Lab" to match what's in the database
        ArrayList<String> dbData = db.getCartData(username, "Lab");

        list = new ArrayList<>();

        for (String arrData : dbData) {
            String name = "";
            String price = "0";

            if (arrData != null && arrData.contains("$")) {
                String[] parts = arrData.split("\\$");
                if (parts.length >= 2) {
                    name = parts[0];
                    price = parts[1];
                }
            }

            totalAmount += Float.parseFloat(price);

            item = new HashMap<>();
            item.put("Line1", name);
            item.put("Line2", "");
            item.put("Line3", "");
            item.put("Line4", "");
            item.put("Line5", "Cost: ₹" + price);

            list.add(item);
        }

        tv.setText(String.format("%.2f", totalAmount)); // Only numeric value

        // LISTVIEW
        sa = new SimpleAdapter(this, list,
                R.layout.multi_lines,
                new String[]{"Line1", "Line2", "Line3", "Line4", "Line5"},
                new int[]{R.id.line_a, R.id.line_b, R.id.line_c, R.id.line_d, R.id.line_e});
        lst.setAdapter(sa);

        // Pickers
        initDatePicker();
        initTimePicker();

        datebutton.setOnClickListener(v -> datePickerDialog.show());
        timeButton.setOnClickListener(v -> timePickerDialog.show());

        btnback.setOnClickListener(v ->
                startActivity(new Intent(CardLabActivity.this, LabTestActivity.class)));

        // ✅ CHECKOUT
        btncheckout.setOnClickListener(v -> {
            Intent it = new Intent(CardLabActivity.this, LabTestBookActivity.class);
            it.putExtra("price", tv.getText().toString()); // numeric only
            it.putExtra("date", datebutton.getText().toString());
            it.putExtra("time", timeButton.getText().toString());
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
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.getDatePicker().setMinDate(cal.getTimeInMillis() + 86400000); // next day
    }

    private void initTimePicker() {
        TimePickerDialog.OnTimeSetListener listener = (view, h, m) ->
                timeButton.setText(String.format("%02d:%02d", h, m));

        Calendar cal = Calendar.getInstance();
        timePickerDialog = new TimePickerDialog(this, listener,
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true);
    }
}