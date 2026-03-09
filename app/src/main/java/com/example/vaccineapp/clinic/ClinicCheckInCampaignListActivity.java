package com.example.vaccineapp.clinic;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class ClinicCheckInCampaignListActivity extends AppCompatActivity {

    ListView listViewCampaigns;
    int clinicId;
    DatabaseHelper dbHelper;
    Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkin_campaign_list);

        // ====== Gan view ======
        listViewCampaigns = findViewById(R.id.listViewCampaigns);
        btnBack = findViewById(R.id.btnBack);
        dbHelper = new DatabaseHelper(this);

        // ====== Lay clinicId tu Dashboard ======
        clinicId = getIntent().getIntExtra("clinicId", -1);

        // ====== Lay danh sach Campaign objects ======
        List<DatabaseHelper.Campaign> campaignList = dbHelper.getCampaignsByClinic(clinicId);

        // ====== Tao danh sach ten de hien thi tren ListView ======
        List<String> displayList = new ArrayList<>();
        for (DatabaseHelper.Campaign c : campaignList) {
            displayList.add(c.title);
        }

        // ====== Hien thi danh sach bang ListView ======
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, displayList);
        listViewCampaigns.setAdapter(adapter);

        // ====== Khi bam vao mot chien dich ======
        listViewCampaigns.setOnItemClickListener((parent, view, position, id) -> {
            int selectedCampaignId = campaignList.get(position).id; // lay id thay vi chi name
            Intent intent = new Intent(this, ClinicCheckInDetailActivity.class);
            intent.putExtra("clinicId", clinicId);
            intent.putExtra("campaignId", selectedCampaignId); // gui campaignId sang Detail
            startActivity(intent);
        });

        // ====== Nut Back ====================
        btnBack.setOnClickListener(v -> finish()); // bam de quay lai man hinh truoc
    }
}
