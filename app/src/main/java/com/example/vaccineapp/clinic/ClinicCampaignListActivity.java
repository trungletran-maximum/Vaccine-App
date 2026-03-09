package com.example.vaccineapp.clinic;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.dashboard.ClinicDashboard;
import com.example.vaccineapp.database.DatabaseHelper;
import com.example.vaccineapp.database.DatabaseHelper.Campaign;

import java.util.List;

public class ClinicCampaignListActivity extends AppCompatActivity {

    ListView lvCreatedCampaigns;
    Button btnBack;
    int clinicId;
    DatabaseHelper dbHelper;

    List<Campaign> clinicCampaigns; // Luu danh sach full campaign cua clinic

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clinic_campaign_list);

        // ==================== Anh xa view ====================
        lvCreatedCampaigns = findViewById(R.id.lvCreatedCampaigns);
        btnBack = findViewById(R.id.btnBack);
        dbHelper = new DatabaseHelper(this);

        // ==================== Lay clinicId truyen tu dashboard ====================
        clinicId = getIntent().getIntExtra("clinicId", -1);

        // ==================== Load danh sach chien dich ====================
        loadCampaignList();

        // ==================== Xu ly nut quay lai ====================
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(ClinicCampaignListActivity.this, ClinicDashboard.class);
            intent.putExtra("clinicId", clinicId);
            startActivity(intent);
            finish();
        });
    }

    // ==================== Ham load danh sach chien dich cua clinic ====================
    private void loadCampaignList() {
        clinicCampaigns = dbHelper.getCampaignsByClinic(clinicId);

        if (clinicCampaigns.isEmpty()) {
            Toast.makeText(this, "Chưa có chiến dịch nào!", Toast.LENGTH_SHORT).show();
            lvCreatedCampaigns.setAdapter(null);
            return;
        }

        lvCreatedCampaigns.setAdapter(new android.widget.BaseAdapter() {
            @Override
            public int getCount() { return clinicCampaigns.size(); }

            @Override
            public Object getItem(int position) { return clinicCampaigns.get(position); }

            @Override
            public long getItemId(int position) { return clinicCampaigns.get(position).id; }

            @Override
            public android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
                if (convertView == null) {
                    convertView = getLayoutInflater().inflate(R.layout.item_campaign, parent, false);
                }

                Campaign c = clinicCampaigns.get(position);

                android.widget.TextView tvTitle = convertView.findViewById(R.id.tvCampaignTitle);
                android.widget.TextView tvInfo = convertView.findViewById(R.id.tvCampaignInfo);
                android.widget.Button btnDelete = convertView.findViewById(R.id.btnDelete);

                tvTitle.setText(c.title);
                tvInfo.setText(c.date + " - " + c.location);

                // ==================== Xu ly nut xoa ====================
                btnDelete.setOnClickListener(v -> {
                    new AlertDialog.Builder(ClinicCampaignListActivity.this)
                            .setTitle("Xác nhận xóa")
                            .setMessage("Bạn có chắc muốn xóa chiến dịch \"" + c.title + "\" không?")
                            .setPositiveButton("Xóa", (dialog, which) -> {
                                // ==================== Lay thong tin vaccine va so luong da cap ====================
                                int vaccineId = c.vaccineId;
                                int quantityAllocated = c.quantityAllocated;

                                SQLiteDatabase db = dbHelper.getWritableDatabase();

                                // ==================== Cong lai so luong vaccine vao kho ====================
                                Cursor cursor = db.rawQuery("SELECT quantity FROM vaccine_stock WHERE id=?", new String[]{String.valueOf(vaccineId)});
                                if (cursor.moveToFirst()) {
                                    int currentQty = cursor.getInt(0);
                                    ContentValues cv = new ContentValues();
                                    cv.put("quantity", currentQty + quantityAllocated);
                                    db.update("vaccine_stock", cv, "id=?", new String[]{String.valueOf(vaccineId)});
                                }
                                cursor.close();

                                // ==================== Xoa chien dich ====================
                                dbHelper.deleteCampaign(c.id);
                                db.close();

                                Toast.makeText(ClinicCampaignListActivity.this, "Đã xóa chiến dịch và cộng lại vaccine!", Toast.LENGTH_SHORT).show();

                                // Tai lai danh sach
                                loadCampaignList();
                            })
                            .setNegativeButton("Hủy", null)
                            .show();
                });

                // ==================== Click vao item de check-in ====================
                convertView.setOnClickListener(v -> {
                    Intent intent = new Intent(ClinicCampaignListActivity.this, ClinicCheckInDirectActivity.class);
                    intent.putExtra("campaignId", c.id);
                    startActivity(intent);
                });

                return convertView;
            }
        });
    }
}
