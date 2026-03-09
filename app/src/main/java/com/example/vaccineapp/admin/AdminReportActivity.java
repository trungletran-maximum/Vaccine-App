package com.example.vaccineapp.admin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.admin.AdminReportAdapter;
import com.example.vaccineapp.database.DatabaseHelper;

import java.util.List;

public class AdminReportActivity extends AppCompatActivity {

    private ListView lvReports;
    private DatabaseHelper dbHelper;
    private Button btnCloseReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_report);

        lvReports = findViewById(R.id.lvReports);
        btnCloseReport = findViewById(R.id.btnCloseReport);

        dbHelper = new DatabaseHelper(this);

        // Lấy danh sách tất cả chiến dịch kèm clinic + vaccine
        List<DatabaseHelper.CampaignReport> campaigns = dbHelper.getAllClinicCampaigns();

        if (campaigns.isEmpty()) {
            Toast.makeText(this, "Chưa có chiến dịch nào.", Toast.LENGTH_SHORT).show();
        } else {
            AdminReportAdapter adapter = new AdminReportAdapter(this, campaigns);
            lvReports.setAdapter(adapter);
        }

        // Nút Đóng
        btnCloseReport.setOnClickListener(v -> finish());
    }
}