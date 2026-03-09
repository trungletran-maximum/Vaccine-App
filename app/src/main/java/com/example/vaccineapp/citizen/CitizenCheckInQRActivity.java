package com.example.vaccineapp.citizen;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import org.json.JSONObject;

/**
 * CitizenCheckInQRActivity
 *
 * - Sau khi quét QR sẽ:
 *   1) Parse payload (hỗ trợ JSON {"campaignId":"2",...} hoặc plain numeric id hoặc "campaign:2").
 *   2) Kiểm tra citizen đã đăng ký (SQLite) bằng DatabaseHelper.isCampaignRegistered(...)
 *   3) Nếu đã đăng ký -> toggleCitizenCheckIn(...) để chuyển sang "Checked-in"
 *   4) Nếu chưa đăng ký -> registerCampaign(...) rồi toggle để thành "Checked-in"
 *   5) Đồng bộ appointments lên Firestore bằng syncTableToFirestoreSafe(...)
 *   6) Hiển thị Toast trạng thái (Đăng ký thành công / Check-in thành công / Lỗi)
 */
public class CitizenCheckInQRActivity extends AppCompatActivity {

    private static final int REQUEST_CAMERA_PERMISSION = 1001;
    private int citizenId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_citizen_check_in_qr);

        citizenId = getIntent().getIntExtra("citizenId", -1);
        if (citizenId == -1) {
            Toast.makeText(this, "Citizen ID không hợp lệ.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (hasCameraPermission()) {
            startQRScanner();
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION
            );
        }
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(
                this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void startQRScanner() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        integrator.setPrompt("Quét mã QR để check-in");
        integrator.setCameraId(0);
        integrator.setBeepEnabled(true);
        integrator.setBarcodeImageEnabled(false);
        integrator.initiateScan();
    }

    // Nhận kết quả quét QR
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) {
                String qrContent = result.getContents().trim();
                handleQRResult(qrContent);
            } else {
                Toast.makeText(this, "Không đọc được mã QR!", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    // Xử lý nội dung QR: parse campaignId và cập nhật đăng ký/check-in
    private void handleQRResult(String qrContent) {
        // Lấy campaignId từ JSON hoặc định dạng khác
        String campaignIdStr = parseCampaignIdFromPayload(qrContent);
        if (campaignIdStr == null || campaignIdStr.isEmpty()) {
            Toast.makeText(this, "Mã QR không chứa campaignId hợp lệ.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        int campaignId;
        try {
            campaignId = Integer.parseInt(campaignIdStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "CampaignId không phải số: " + campaignIdStr, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (citizenId == -1) {
            Toast.makeText(this, "Không xác định được người dùng.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        try {
            boolean registered = dbHelper.isCampaignRegistered(campaignId, citizenId);
            if (registered) {
                // Nếu đã đăng ký: chuyển trạng thái sang Checked-in
                dbHelper.toggleCitizenCheckIn(campaignId, citizenId);
                // Đồng bộ lên Firestore (bất đồng bộ)
                dbHelper.syncTableToFirestoreSafe(DatabaseHelper.TABLE_APPOINTMENTS);
                Toast.makeText(this, "✅ Check-in thành công!", Toast.LENGTH_LONG).show();
            } else {
                // Nếu chưa đăng ký: đăng ký rồi check-in
                long rowId = dbHelper.registerCampaign(campaignId, citizenId);
                if (rowId > 0) {
                    // Sau khi đăng ký, chuyển thành Checked-in
                    dbHelper.toggleCitizenCheckIn(campaignId, citizenId);
                    dbHelper.syncTableToFirestoreSafe(DatabaseHelper.TABLE_APPOINTMENTS);
                    Toast.makeText(this, "✅ Đăng ký thành công và Check-in!", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "⚠️ Đăng ký thất bại. Vui lòng thử lại.", Toast.LENGTH_LONG).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi xử lý QR: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            finish();
        }
    }

    // Parse campaignId từ payload JSON hoặc prefix "campaign:ID" hoặc plain numeric string
    private String parseCampaignIdFromPayload(String payload) {
        payload = payload.trim();
        // Nếu JSON
        if (payload.startsWith("{")) {
            try {
                JSONObject obj = new JSONObject(payload);
                if (obj.has("campaignId")) {
                    return obj.optString("campaignId", "");
                }
                // một số payload có key "id"
                if (obj.has("id")) {
                    return obj.optString("id", "");
                }
            } catch (Exception ignored) {
            }
        }

        // Nếu format campaign:123
        String lower = payload.toLowerCase();
        if (lower.startsWith("campaign:")) {
            return payload.substring("campaign:".length()).trim();
        }

        // Nếu chỉ là số (id trực tiếp)
        if (payload.matches("^\\d+$")) {
            return payload;
        }

        // Không tìm thấy
        return null;
    }

    // Xử lý xin quyền camera
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startQRScanner();
            } else {
                boolean showRationale = ActivityCompat.shouldShowRequestPermissionRationale(this,
                        Manifest.permission.CAMERA);
                if (!showRationale) {
                    Toast.makeText(this,
                            "Cần quyền camera để quét QR. Vui lòng bật trong Cài đặt.", Toast.LENGTH_LONG).show();
                    openAppSettings();
                } else {
                    Toast.makeText(this, "Quyền camera bị từ chối.", Toast.LENGTH_LONG).show();
                }
                finish();
            }
        }
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName()));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }
}