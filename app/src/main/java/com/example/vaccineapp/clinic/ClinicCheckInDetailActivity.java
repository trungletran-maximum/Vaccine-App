package com.example.vaccineapp.clinic;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper;
import com.example.vaccineapp.database.DatabaseHelper.Campaign;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Cập nhật: khi nhấn btnCheckInQR sẽ tạo payload JSON dựa trên dữ liệu campaign (ngày, địa điểm)
 * và trạng thái đăng ký (nếu truyền forCitizenId trong intent). Sau đó mở ClinicShowQRActivity
 * và truyền payload để hiển thị mã QR.
 *
 * Gọi Activity này (ví dụ từ Clinic list) với extras:
 *  - "campaignId" (bắt buộc)
 *  - "clinicId" (tùy)
 *  - "forCitizenId" (tùy) : nếu truyền thì payload sẽ có "status":"Registered" hoặc "Not Registered"
 */
public class ClinicCheckInDetailActivity extends AppCompatActivity {

    TextView txtCampaignName, txtDate, txtLocation, txtDescription;
    Button btnCheckInDirect, btnCheckInQR;

    int campaignId; // id chien dich duoc chon
    int clinicId;   // id clinic dang dang nhap
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clinic_checkin_detail);

        // ==================== Lay du lieu tu intent ====================
        campaignId = getIntent().getIntExtra("campaignId", -1);
        clinicId = getIntent().getIntExtra("clinicId", -1);

        // ==================== Anh xa view ====================
        txtCampaignName = findViewById(R.id.txtCampaignName);
        txtDate = findViewById(R.id.txtDate);
        txtLocation = findViewById(R.id.txtLocation);
        txtDescription = findViewById(R.id.txtDescription);
        btnCheckInDirect = findViewById(R.id.btnCheckInDirect);
        btnCheckInQR = findViewById(R.id.btnCheckInQR);
        Button btnBack = findViewById(R.id.btnBack);

        dbHelper = new DatabaseHelper(this);

        // ==================== Xu ly nut Back ====================
        btnBack.setOnClickListener(v -> finish());

        // ==================== Lay thong tin campaign tu DB ====================
        Campaign campaign = dbHelper.getCampaignById(campaignId);
        if (campaign == null) {
            Toast.makeText(this, "Không tìm thấy chiến dịch!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtCampaignName.setText(campaign.title);
        txtDate.setText("Ngày: " + campaign.date);
        txtLocation.setText("Địa điểm: " + campaign.location);
        txtDescription.setText("Mô tả: " + campaign.description);

        // ==================== Xu ly nut Check-in truc tiep ====================
        btnCheckInDirect.setOnClickListener(v -> {
            Intent intent = new Intent(this, ClinicCheckInDirectActivity.class);
            intent.putExtra("campaignId", campaignId);
            intent.putExtra("clinicId", clinicId);
            startActivity(intent);
        });

        // ==================== Xu ly nut Check-in bang QR ====================
        btnCheckInQR.setOnClickListener(v -> {
            // Lấy optional citizenId (nếu muốn tạo QR đặc cho 1 citizen)
            int forCitizenId = getIntent().getIntExtra("forCitizenId", -1);

            // Lấy dữ liệu campaign từ SQLite (đã có ở biến campaign)
            String date = campaign.date != null ? campaign.date : "";
            String location = campaign.location != null ? campaign.location : "";
            String title = campaign.title != null ? campaign.title : "";
            String description = campaign.description != null ? campaign.description : "";

            // Xác định trạng thái đăng ký nếu có citizenId
            String regStatus = "Unknown";
            if (forCitizenId != -1) {
                boolean isRegistered = dbHelper.isCampaignRegistered(campaignId, forCitizenId);
                regStatus = isRegistered ? "Registered" : "Not Registered";
            } else {
                // Nếu không truyền citizenId, bạn có thể mặc định là "Open" hoặc "RegistrationRequired"
                regStatus = "RegistrationRequired";
            }

            // Tạo payload JSON
            JSONObject payload = new JSONObject();
            try {
                payload.put("campaignId", String.valueOf(campaignId));
                payload.put("title", title);
                payload.put("date", date);
                payload.put("location", location);
                payload.put("description", description);
                payload.put("status", regStatus);
                if (forCitizenId != -1) payload.put("citizenId", String.valueOf(forCitizenId));
                // Bạn có thể thêm trường khác nếu cần, ví dụ: clinicId, vaccineId...
                payload.put("clinicId", String.valueOf(clinicId));
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(this, "Lỗi tạo payload QR: " + e.getMessage(), Toast.LENGTH_LONG).show();
                return;
            }

            // Mở Activity hiển thị QR và truyền payload
            Intent i = new Intent(ClinicCheckInDetailActivity.this, ClinicShowQRActivity.class);
            i.putExtra("payload", payload.toString());
            startActivity(i);
        });
    }
}