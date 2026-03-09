package com.example.vaccineapp.citizen;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CitizenHistoryActivity extends AppCompatActivity {

    private ListView lvHistory;
    private Button btnBack; // nut quay lai
    private DatabaseHelper dbHelper;
    private ArrayList<HashMap<String, String>> historyList;
    private int citizenId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_citizen_history);

        // Anh xa view
        lvHistory = findViewById(R.id.lvHistory);
        btnBack = findViewById(R.id.btnBack);

        // Lấy citizenId từ intent
        citizenId = getIntent().getIntExtra("citizenId", -1);
        if(citizenId == -1){
            Toast.makeText(this, "Lỗi: không tìm thấy user", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        // Xu ly nut quay lai
        btnBack.setOnClickListener(v -> finish());

        // Load lich su chien dich
        loadHistory();
    }

    // ==================== LOAD DANH SACH CHIEN DICH DA DANG KY ====================
    private void loadHistory() {
        historyList = new ArrayList<>();

        // Lay danh sach citizen da dang ky + trang thai
        List<DatabaseHelper.CampaignRegistration> registered = dbHelper.getRegistrationsByCitizen(citizenId);

        if(registered.isEmpty()){
            Toast.makeText(this, "Bạn chưa đăng ký chiến dịch nào", Toast.LENGTH_SHORT).show();
            return;
        }

        for(DatabaseHelper.CampaignRegistration reg : registered){
            HashMap<String, String> map = new HashMap<>();
            map.put("title", reg.vaccineName); // hoặc bạn muốn hiển thị campaign title thì cần lấy từ getCampaignById
            map.put("date", reg.date);
            map.put("location", reg.location);
            map.put("status", reg.status); // trạng thái: Registered / Checked-in

            historyList.add(map);
        }

        // Tao SimpleAdapter hien thi danh sach
        SimpleAdapter adapter = new SimpleAdapter(
                this,
                historyList,
                R.layout.list_item_history,
                new String[]{"title","date","location","status"},
                new int[]{R.id.tvTitle,R.id.tvDate,R.id.tvLocation,R.id.tvStatus}
        );

        lvHistory.setAdapter(adapter);
    }
}
