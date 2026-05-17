package com.example.healthapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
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
import java.util.HashMap;

public class DoctorDetailActivity extends AppCompatActivity {
    private String[][] doctor_details1 = {
            {"Doctor Name : Dr. Anirban Chatterjee", "Hospital Address : Apollo Multispeciality Hospital Kolkata", "Exp : 15yrs", "Mobile No:9876543210", "Fees:800"},
            {"Doctor Name : Dr. Souvik Banerjee", "Hospital Address : Fortis Hospital Anandapur Kolkata", "Exp : 12yrs", "Mobile No:9123456780", "Fees:700"},
            {"Doctor Name : Dr. Priyanka Sen", "Hospital Address : AMRI Hospital Salt Lake Kolkata", "Exp : 10yrs", "Mobile No:9988776655", "Fees:600"},
            {"Doctor Name : Dr. Arindam Ghosh", "Hospital Address : Medica Superspecialty Hospital Kolkata", "Exp : 18yrs", "Mobile No:9090909090", "Fees:900"},
            {"Doctor Name : Dr. Debashis Mukherjee", "Hospital Address : Ruby General Hospital Kolkata", "Exp : 20yrs", "Mobile No:9345678123", "Fees:1000"},
    };
    private String[][] doctor_details2 = {
            {"Doctor Name : Dr. Rahul Sharma", "Hospital Address : Fortis Hospital Kolkata", "Exp : 14yrs", "Mobile No:9001112233", "Fees:750"},
            {"Doctor Name : Dr. Neha Kapoor", "Hospital Address : AMRI Hospital Kolkata", "Exp : 9yrs", "Mobile No:9887766554", "Fees:600"},
            {"Doctor Name : Dr. Vikram Singh", "Hospital Address : Apollo Clinic Kolkata", "Exp : 11yrs", "Mobile No:9776655443", "Fees:700"},
            {"Doctor Name : Dr. Sneha Gupta", "Hospital Address : Medica Hospital Kolkata", "Exp : 7yrs", "Mobile No:9665544332", "Fees:550"},
            {"Doctor Name : Dr. Amit Verma", "Hospital Address : Ruby Hospital Kolkata", "Exp : 16yrs", "Mobile No:9554433221", "Fees:900"}
    };
    private String[][] doctor_details3 = {
            {"Doctor Name : Dr. Arjun Das", "Hospital Address : Peerless Hospital Kolkata", "Exp : 13yrs", "Mobile No:9123456701", "Fees:800"},
            {"Doctor Name : Dr. Pooja Roy", "Hospital Address : Belle Vue Clinic Kolkata", "Exp : 8yrs", "Mobile No:9234567812", "Fees:600"},
            {"Doctor Name : Dr. Kunal Bose", "Hospital Address : Woodlands Hospital Kolkata", "Exp : 10yrs", "Mobile No:9345678923", "Fees:650"},
            {"Doctor Name : Dr. Rakesh Nair", "Hospital Address : RN Tagore Hospital Kolkata", "Exp : 18yrs", "Mobile No:9456789034", "Fees:950"},
            {"Doctor Name : Dr. Meera Iyer", "Hospital Address : Columbia Asia Hospital Kolkata", "Exp : 6yrs", "Mobile No:9567890145", "Fees:500"}
    };
    private String[][] doctor_details4 = {
            {"Doctor Name : Dr. Sandeep Kulkarni", "Hospital Address : Apollo Hospital Kolkata", "Exp : 17yrs", "Mobile No:9678901256", "Fees:1000"},
            {"Doctor Name : Dr. Ritu Malhotra", "Hospital Address : Fortis Hospital Kolkata", "Exp : 12yrs", "Mobile No:9789012367", "Fees:750"},
            {"Doctor Name : Dr. Nikhil Jain", "Hospital Address : AMRI Hospital Kolkata", "Exp : 9yrs", "Mobile No:9890123478", "Fees:650"},
            {"Doctor Name : Dr. Kavita Singh", "Hospital Address : Medica Hospital Kolkata", "Exp : 11yrs", "Mobile No:9901234589", "Fees:700"},
            {"Doctor Name : Dr. Deepak Yadav", "Hospital Address : Ruby Hospital Kolkata", "Exp : 15yrs", "Mobile No:9012345690", "Fees:850"}
    };
    private String[][] doctor_details5 = {
            {"Doctor Name : Dr. Anjali Mehta", "Hospital Address : Peerless Hospital Kolkata", "Exp : 10yrs", "Mobile No:9123400011", "Fees:600"},
            {"Doctor Name : Dr. Rohit Sen", "Hospital Address : Belle Vue Clinic Kolkata", "Exp : 14yrs", "Mobile No:9234500022", "Fees:800"},
            {"Doctor Name : Dr. Sumit Ghosh", "Hospital Address : Woodlands Hospital Kolkata", "Exp : 7yrs", "Mobile No:9345600033", "Fees:550"},
            {"Doctor Name : Dr. Tanya Kapoor", "Hospital Address : RN Tagore Hospital Kolkata", "Exp : 13yrs", "Mobile No:9456700044", "Fees:750"},
            {"Doctor Name : Dr. Vivek Mishra", "Hospital Address : Columbia Asia Hospital Kolkata", "Exp : 16yrs", "Mobile No:9567800055", "Fees:900"}
    };

      TextView tv;
      Button btn;
      String[][] doctor_details={};
      HashMap<String,String>item;
      ArrayList list;
      SimpleAdapter sa;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_doctor_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        tv=findViewById(R.id.textViewHADtitle);
        btn=findViewById(R.id.buttonHADBack);
        Intent it=getIntent();
        String title=it.getStringExtra("title");
        tv.setText(title);
        if(title.compareTo("Family Physicans")==0)
            doctor_details=doctor_details1;

        else if(title.compareTo("Dietician")==0)
            doctor_details=doctor_details2;

        else if(title.compareTo("Dentist")==0)
            doctor_details=doctor_details3;

        else if(title.compareTo("Surgeon")==0)
            doctor_details=doctor_details4;

       else
            doctor_details=doctor_details5;




        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DoctorDetailActivity.this, FindDoctorActivity.class));
            }
        });
        list=new ArrayList();
        for(int i=0;i<doctor_details.length;i++) {
            item = new HashMap<String, String>();
            item.put("Line1", doctor_details[i][0]);
            item.put("Line2", doctor_details[i][1]);
            item.put("Line3", doctor_details[i][2]);
            item.put("Line4", doctor_details[i][3]);
            item.put("Line5", doctor_details[i][4] + "/-");
            list.add(item);
        }
        sa=new SimpleAdapter(this,list,
                R.layout.multi_lines,
                new String[]{"Line1","Line2","Line3","Line4","Line5"},
                new int[]{R.id.line_a,R.id.line_b,R.id.line_c,R.id.line_d,R.id.line_e}

        );
        ListView lst=findViewById(R.id.ListViewHA);
        lst.setAdapter(sa);

        lst.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int i, long l) {
                Intent it = new Intent(DoctorDetailActivity.this, BookingAppointmentActivity.class);

                // ✅ FIXED (only this part changed)
                it.putExtra("text1", title);
                it.putExtra("text2", doctor_details[i][0]);
                it.putExtra("text3", doctor_details[i][1]);
                it.putExtra("text4", doctor_details[i][3]);
                it.putExtra("text5", doctor_details[i][4]);

                startActivity(it);
            }
        });
    }
    }
