package com.example.healthapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// ✅ Edge-to-edge imports
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;

public class BookingAppointmentActivity extends AppCompatActivity {

    TextView ed1, ed2, ed3, ed4;
    TextView tv;
    private DatePickerDialog datePickerDialog;
    private TimePickerDialog timePickerDialog;
    private Button dateButton, timeButton, btnBook, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ Enable edge-to-edge
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_booking_appointment);

        // ✅ Handle system bars (status + navigation)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });

        tv = findViewById(R.id.textViewBMBPPackageTitle);
        ed1 = findViewById(R.id.editTextBookBMBPfullname);
        ed2 = findViewById(R.id.editTextBMBPAddress);
        ed3 = findViewById(R.id.editTextBMBPPincode);
        ed4 = findViewById(R.id.editTextBMBPContact);

        dateButton = findViewById(R.id.buttonCartDate);
        timeButton = findViewById(R.id.buttonCartTime);
        btnBook = findViewById(R.id.buttonBMBPBook);
        btnBack = findViewById(R.id.buttonAppBack);

        Intent it = getIntent();

        String title = it.getStringExtra("text1");
        String fullname = it.getStringExtra("text2");
        String address = it.getStringExtra("text3");
        String contact = it.getStringExtra("text4");
        String fees = it.getStringExtra("text5");

        tv.setText(title != null ? title : "Booking Appointment");
        ed1.setText(fullname != null ? fullname : "Doctor Name");
        ed2.setText(address != null ? address : "Address");
        ed3.setText(contact != null ? contact : "Contact");

        final String cleanFees;
        if (fees != null && !fees.isEmpty()) {
            cleanFees = fees.replace("Fees:", "")
                    .replace("fees:", "")
                    .replace("/-", "")
                    .trim();
        } else {
            cleanFees = "0";
        }

        ed4.setText("Fees: " + cleanFees);

        initDatePicker();
        initTimePicker();

        dateButton.setOnClickListener(v -> datePickerDialog.show());
        timeButton.setOnClickListener(v -> timePickerDialog.show());

        btnBack.setOnClickListener(v -> finish());

        btnBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Database db = new Database(getApplicationContext());
                SharedPreferences sp = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
                String username = sp.getString("username", "");

                String fullname = ed1.getText().toString();
                String address = ed2.getText().toString();
                String contact = ed4.getText().toString();

                String date = dateButton.getText().toString();
                String time = timeButton.getText().toString();

                if (db.checkAppointmentExists(username, fullname, address, contact, date, time) == 1) {

                    Toast.makeText(getApplicationContext(),
                            "Appointment already booked",
                            Toast.LENGTH_LONG).show();

                } else {

                    db.addOrder(
                            username,
                            fullname,
                            address,
                            contact,
                            "000000",
                            date,
                            time,
                            cleanFees,
                            "Doctor"
                    );

                    Toast.makeText(getApplicationContext(),
                            "Your appointment is booked successfully",
                            Toast.LENGTH_LONG).show();

                    startActivity(new Intent(BookingAppointmentActivity.this, HomeActivity.class));
                }
            }
        });
    }

    private void initDatePicker() {
        DatePickerDialog.OnDateSetListener dateSetListener =
                (view, year, month, day) -> {
                    month = month + 1;
                    dateButton.setText(day + "/" + month + "/" + year);
                };

        Calendar cal = Calendar.getInstance();

        datePickerDialog = new DatePickerDialog(this, dateSetListener,
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker()
                .setMinDate(cal.getTimeInMillis() + 86400000);
    }

    private void initTimePicker() {
        TimePickerDialog.OnTimeSetListener timeSetListener =
                (view, hour, minute) ->
                        timeButton.setText(String.format("%02d:%02d", hour, minute));

        Calendar cal = Calendar.getInstance();

        timePickerDialog = new TimePickerDialog(this, timeSetListener,
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                true);
    }
}