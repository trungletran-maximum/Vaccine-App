package com.example.vaccineapp.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.auth.LoginActivity;
import com.example.vaccineapp.citizen.CitizenCampaignActivity;
import com.example.vaccineapp.citizen.CitizenHistoryActivity;
import com.example.vaccineapp.citizen.CitizenCheckInQRActivity;
import com.example.vaccineapp.citizen.CitizenScheduleActivity;
import com.example.vaccineapp.database.DatabaseHelper;
import com.example.vaccineapp.feedback.FeedbackActivity;
import com.example.vaccineapp.chat.ChatActivity; // ✅ thêm import ChatActivity

public class CitizenDashboard extends AppCompatActivity {

    Button btnCampaigns, btnCheckInQR, btnViewHistory, btnViewSchedule, btnLogout, btnFeedback, btnChatbox;
    int citizenId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_citizen_dashboard);

        // ✅ Đồng bộ dữ liệu (nếu cần)
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        dbHelper.syncAllTablesToFirestore();

        // ✅ Lấy citizenId từ Intent
        citizenId = getIntent().getIntExtra("citizenId", -1);
        if (citizenId <= 0) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // ✅ Ánh xạ view
        btnCampaigns = findViewById(R.id.btnCampaigns);
        btnCheckInQR = findViewById(R.id.btnCheckInQR);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnViewSchedule = findViewById(R.id.btnViewSchedule);
        btnLogout = findViewById(R.id.btnLogout);
        btnFeedback = findViewById(R.id.btnFeedback);
        btnChatbox = findViewById(R.id.btnChatbox);

        // 🔹 Nút xem chiến dịch
        btnCampaigns.setOnClickListener(v -> {
            Intent intent = new Intent(this, CitizenCampaignActivity.class);
            intent.putExtra("citizenId", citizenId);
            startActivity(intent);
        });

        // 🔹 Nút quét QR
        btnCheckInQR.setOnClickListener(v -> {
            Intent intent = new Intent(this, CitizenCheckInQRActivity.class);
            intent.putExtra("citizenId", citizenId);
            startActivity(intent);
        });

        // 🔹 Nút xem lịch sử
        btnViewHistory.setOnClickListener(v -> {
            Intent intent = new Intent(this, CitizenHistoryActivity.class);
            intent.putExtra("citizenId", citizenId);
            startActivity(intent);
        });

        // 🔹 Nút xem lịch tiêm
        btnViewSchedule.setOnClickListener(v -> {
            Intent intent = new Intent(this, CitizenScheduleActivity.class);
            intent.putExtra("citizenId", citizenId);
            startActivity(intent);
        });

        // 🔹 Nút gửi phản hồi
        btnFeedback.setOnClickListener(v -> {
            Intent intent = new Intent(this, FeedbackActivity.class);
            intent.putExtra("citizenId", citizenId);
            intent.putExtra("clinicId", 0); // feedback chung
            startActivity(intent);
        });

        // 🔹 Nút chatbox
        btnChatbox.setOnClickListener(v -> {
            Intent intent = new Intent(CitizenDashboard.this, ChatActivity.class);
            intent.putExtra("citizenId", citizenId); //  Truyền citizenId sang ChatActivity
            startActivity(intent);
        });


        // 🔹 Nút đăng xuất
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
