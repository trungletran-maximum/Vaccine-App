package com.example.vaccineapp.citizen;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper;

import java.util.ArrayList;

public class CitizenCampaignActivity extends AppCompatActivity {

    private ListView lvCampaigns;
    private DatabaseHelper dbHelper;
    private ArrayList<DatabaseHelper.Campaign> campaigns;
    private int citizenId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_citizen_campaign);

        lvCampaigns = findViewById(R.id.lvCampaigns);
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        citizenId = getIntent().getIntExtra("citizenId", -1);
        if (citizenId == -1) {
            Toast.makeText(this, "Lỗi: không tìm thấy user", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        loadCampaigns();
    }

    private void loadCampaigns() {
        campaigns = dbHelper.getCampaigns();

        if (campaigns.isEmpty()) {
            Toast.makeText(this, "Chưa có chiến dịch", Toast.LENGTH_SHORT).show();
        }

        CampaignAdapter adapter = new CampaignAdapter(this, campaigns);
        lvCampaigns.setAdapter(adapter);
    }

    private class CampaignAdapter extends BaseAdapter {

        private Context context;
        private ArrayList<DatabaseHelper.Campaign> campaignList;

        public CampaignAdapter(Context context, ArrayList<DatabaseHelper.Campaign> campaignList) {
            this.context = context;
            this.campaignList = campaignList;
        }

        @Override
        public int getCount() {
            return campaignList.size();
        }

        @Override
        public Object getItem(int position) {
            return campaignList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return campaignList.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.list_item_campaign, parent, false);
                holder = new ViewHolder();
                holder.tvTitle = convertView.findViewById(R.id.tvTitle);
                holder.tvVaccineName = convertView.findViewById(R.id.tvVaccineName);
                holder.tvDate = convertView.findViewById(R.id.tvDate);
                holder.tvLocation = convertView.findViewById(R.id.tvLocation);
                holder.tvQuantity = convertView.findViewById(R.id.tvQuantity);
                holder.tvDescription = convertView.findViewById(R.id.tvDescription);
                holder.btnRegister = convertView.findViewById(R.id.btnRegister);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            DatabaseHelper.Campaign c = campaignList.get(position);
            String vaccineName = dbHelper.getVaccineNameById(c.vaccineId);

            // Gán text với nhãn
            holder.tvTitle.setText("Tên chiến dịch: " + c.title);
            holder.tvVaccineName.setText("Tên vaccine: " + vaccineName);
            holder.tvDate.setText("Ngày: " + c.date);
            holder.tvLocation.setText("Địa điểm: " + c.location);
            holder.tvQuantity.setText("Slots: " + c.quantityAllocated);
            holder.tvDescription.setText("Mô tả: " + (c.description != null ? c.description : "-"));

            boolean isRegistered = dbHelper.isCampaignRegistered(c.id, citizenId);
            if (isRegistered) {
                holder.btnRegister.setText("Đã đăng ký");
                holder.btnRegister.setEnabled(false);
                holder.btnRegister.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                holder.btnRegister.setTextColor(getResources().getColor(android.R.color.white));
            } else if (c.quantityAllocated <= 0) {
                holder.btnRegister.setText("Đã hết slot");
                holder.btnRegister.setEnabled(false);
                holder.btnRegister.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                holder.btnRegister.setTextColor(getResources().getColor(android.R.color.white));
            } else {
                holder.btnRegister.setText("Đăng ký");
                holder.btnRegister.setEnabled(true);
                holder.btnRegister.setBackgroundColor(getResources().getColor(android.R.color.holo_green_light));
                holder.btnRegister.setTextColor(getResources().getColor(android.R.color.black));

                holder.btnRegister.setOnClickListener(v -> {
                    long result = dbHelper.registerCampaign(c.id, citizenId);
                    if (result > 0) {
                        Toast.makeText(context, "Đăng ký thành công", Toast.LENGTH_SHORT).show();
                        c.quantityAllocated--;
                        if (c.quantityAllocated == 0) {
                            holder.btnRegister.setText("Đã hết slot");
                            holder.btnRegister.setEnabled(false);
                            holder.btnRegister.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                            holder.btnRegister.setTextColor(getResources().getColor(android.R.color.white));
                        } else {
                            holder.btnRegister.setText("Đã đăng ký");
                            holder.btnRegister.setEnabled(false);
                            holder.btnRegister.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                            holder.btnRegister.setTextColor(getResources().getColor(android.R.color.white));
                        }
                        holder.tvQuantity.setText("Slots: " + c.quantityAllocated);
                    } else {
                        Toast.makeText(context, "Đăng ký thất bại", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            return convertView;
        }

        private class ViewHolder {
            TextView tvTitle, tvVaccineName, tvDate, tvLocation, tvQuantity, tvDescription;
            Button btnRegister;
        }
    }
}
