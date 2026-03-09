package com.example.vaccineapp.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.admin.AdminReportActivity;
import com.example.vaccineapp.auth.LoginActivity;
import com.example.vaccineapp.auth.ManageAccountsActivity;
import com.example.vaccineapp.admin.ManageVaccineStockActivity;
import com.example.vaccineapp.database.DatabaseHelper;

public class AdminDashboard extends AppCompatActivity {

    Button btnManageAccounts, btnManageVaccine,btnViewReports;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // 🔥 Đồng bộ SQLite -> Firestore
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        dbHelper.syncAllTablesToFirestore();

        // Nut dang xuat
        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Anh xa view
        btnManageAccounts = findViewById(R.id.btnManageAccounts);
        btnManageVaccine = findViewById(R.id.btnManageVaccine); // nut moi
        btnViewReports = findViewById(R.id.btnViewReports);

        // Xu ly click
        btnManageAccounts.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboard.this, ManageAccountsActivity.class));
        });

        btnManageVaccine.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboard.this, ManageVaccineStockActivity.class));
        });
        btnViewReports.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboard.this, AdminReportActivity.class));
        });

    }
}
