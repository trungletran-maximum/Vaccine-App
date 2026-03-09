package com.example.vaccineapp.clinic;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.example.vaccineapp.R;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/**
 * Activity hiển thị mã QR full-screen, cho phép chia sẻ payload (text) hoặc ảnh QR.
 *
 * Cách gọi:
 * Intent i = new Intent(this, ClinicShowQRActivity.class);
 * i.putExtra("payload", payloadJsonString); // ưu tiên payload trực tiếp
 * // hoặc truyền campaignId & clinicId (activity sẽ tự tạo payload JSON)
 * i.putExtra("campaignId", campaignId);
 * i.putExtra("clinicId", clinicId);
 * startActivity(i);
 *
 * Phụ thuộc:
 * - ZXing core: implementation 'com.google.zxing:core:3.5.0'
 * - FileProvider (androidx.core)
 *
 * Cần thêm provider vào AndroidManifest (đã có snippet).
 */
public class ClinicShowQRActivity extends AppCompatActivity {

    ImageView ivQR;
    TextView tvPayload;
    Button btnShareImage, btnShareText, btnSaveImage, btnClose;
    Bitmap qrBitmap;
    String payload;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clinic_show_qr);

        ivQR = findViewById(R.id.ivQRFull);
        tvPayload = findViewById(R.id.tvPayloadFull);
        btnShareImage = findViewById(R.id.btnShareImage);
        btnShareText = findViewById(R.id.btnShareText);
        btnSaveImage = findViewById(R.id.btnSaveImage);
        btnClose = findViewById(R.id.btnCloseFull);

        // Lấy payload ưu tiên:
        payload = getIntent().getStringExtra("payload");
        if (payload == null) {
            int campaignId = getIntent().getIntExtra("campaignId", -1);
            int clinicId = getIntent().getIntExtra("clinicId", -1);
            if (campaignId != -1 && clinicId != -1) {
                payload = "{\"campaignId\":\"" + campaignId + "\",\"clinicId\":\"" + clinicId + "\"}";
            }
        }

        if (payload == null || payload.isEmpty()) {
            Toast.makeText(this, "Không có payload để tạo QR.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        tvPayload.setText(payload);

        try {
            qrBitmap = generateQRCode(payload, 900);
            ivQR.setImageBitmap(qrBitmap);
        } catch (WriterException e) {
            Toast.makeText(this, "Tạo mã QR thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        btnShareImage.setOnClickListener(v -> {
            File imgFile = saveBitmapToCache(qrBitmap, "qr_share.png");
            if (imgFile != null) {
                Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", imgFile);
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("image/png");
                share.putExtra(Intent.EXTRA_STREAM, uri);
                share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(share, "Chia sẻ mã QR"));
            } else {
                Toast.makeText(this, "Không thể chia sẻ ảnh.", Toast.LENGTH_SHORT).show();
            }
        });

        btnShareText.setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_SUBJECT, "QR payload");
            share.putExtra(Intent.EXTRA_TEXT, payload);
            startActivity(Intent.createChooser(share, "Chia sẻ payload"));
        });

        btnSaveImage.setOnClickListener(v -> {
            boolean ok = saveImageToGallery(qrBitmap, "qr_" + System.currentTimeMillis() + ".png");
            if (ok) {
                Toast.makeText(this, "Đã lưu vào ảnh.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Lưu ảnh thất bại.", Toast.LENGTH_LONG).show();
            }
        });

        // Chạm vào payload để copy
        tvPayload.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("payload", payload);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Đã sao chép payload vào clipboard", Toast.LENGTH_SHORT).show();
        });

        btnClose.setOnClickListener(v -> finish());
    }

    // Sinh QR với ZXing
    private Bitmap generateQRCode(String text, int size) throws WriterException {
        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, size, size);

        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565);
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                bmp.setPixel(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
            }
        }
        return bmp;
    }

    // Lưu tạm vào cache để chia sẻ qua FileProvider
    private File saveBitmapToCache(Bitmap bmp, String filename) {
        try {
            File cachePath = new File(getCacheDir(), "images");
            if (!cachePath.exists()) cachePath.mkdirs();
            File file = new File(cachePath, filename);
            try (FileOutputStream stream = new FileOutputStream(file)) {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, stream);
                stream.flush();
            }
            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Lưu ảnh vào MediaStore (Gallery) - hỗ trợ Android Q+ và cũ hơn
    private boolean saveImageToGallery(Bitmap bmp, String displayName) {
        OutputStream fos = null;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, displayName);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/VaccineApp");
                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return false;
                fos = getContentResolver().openOutputStream(uri);
            } else {
                File pictures = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_PICTURES);
                File dir = new File(pictures, "VaccineApp");
                if (!dir.exists()) dir.mkdirs();
                File file = new File(dir, displayName);
                fos = new FileOutputStream(file);
                // send broadcast to update gallery (deprecated on newer APIs)
                sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(file)));
            }
            if (fos != null) {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
                fos.flush();
                fos.close();
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            try { if (fos != null) fos.close(); } catch (Exception ignored) {}
            return false;
        }
    }
}