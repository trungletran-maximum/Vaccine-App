package com.example.vaccineapp.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.auth.LoginActivity;
import com.example.vaccineapp.clinic.ClinicCampaignListActivity;
import com.example.vaccineapp.clinic.ClinicCreateCampaignActivity;
import com.example.vaccineapp.clinic.ClinicCheckInCampaignListActivity;
import com.example.vaccineapp.clinic.ClinicFeedbackActivity;
import com.example.vaccineapp.database.DatabaseHelper;

public class ClinicDashboard extends AppCompatActivity {

    Button btnCreateCampaign, btnCheckIn, btnViewCampaigns, btnFeedbacks, btnLogout;
    int clinicId; // ID clinic hiện tại

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clinic_dashboard);

        // Đồng bộ SQLite -> Firestore
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        dbHelper.syncAllTablesToFirestore();

        // Lấy clinicId từ intent
        clinicId = getIntent().getIntExtra("clinicId", -1);

        // Ánh xạ view
        btnCreateCampaign = findViewById(R.id.btnCreateCampaign);
        btnCheckIn = findViewById(R.id.btnCheckIn);
        btnViewCampaigns = findViewById(R.id.btnViewCreatedCampaigns);
        btnLogout = findViewById(R.id.btnLogout);

        // Thêm nút feedback
        btnFeedbacks = findViewById(R.id.btnFeedbacks);

        // Xử lý sự kiện

        btnCreateCampaign.setOnClickListener(v -> {
            Intent intent = new Intent(this, ClinicCreateCampaignActivity.class);
            intent.putExtra("clinicId", clinicId);
            startActivity(intent);
        });

        btnCheckIn.setOnClickListener(v -> {
            Intent intent = new Intent(this, ClinicCheckInCampaignListActivity.class);
            intent.putExtra("clinicId", clinicId);
            startActivity(intent);
        });

        btnViewCampaigns.setOnClickListener(v -> {
            Intent intent = new Intent(this, ClinicCampaignListActivity.class);
            intent.putExtra("clinicId", clinicId);
            startActivity(intent);
        });

        btnFeedbacks.setOnClickListener(v -> {
            Intent intent = new Intent(this,ClinicFeedbackActivity.class);
            intent.putExtra("clinicId", clinicId);
            startActivity(intent);
        });


        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
