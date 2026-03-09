package com.example.vaccineapp.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper;

import java.util.List;

public class AdminReportAdapter extends BaseAdapter {

    private Context context;
    private List<DatabaseHelper.CampaignReport> reportList;

    public AdminReportAdapter(Context context, List<DatabaseHelper.CampaignReport> reportList) {
        this.context = context;
        this.reportList = reportList;
    }

    @Override
    public int getCount() {
        return reportList.size();
    }

    @Override
    public Object getItem(int position) {
        return reportList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return reportList.get(position).campaignId;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if(convertView == null){
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_campaign_report, parent, false);
        }

        TextView tvClinicId = convertView.findViewById(R.id.tvClinicId);
        TextView tvCampaignName = convertView.findViewById(R.id.tvCampaignName);
        TextView tvStartDate = convertView.findViewById(R.id.tvStartDate);
        TextView tvEndDate = convertView.findViewById(R.id.tvEndDate);

        DatabaseHelper.CampaignReport report = reportList.get(position);

        tvClinicId.setText("Clinic: " + report.clinicName);
        tvCampaignName.setText("Chiến dịch: " + report.title);
        tvStartDate.setText("Ngày: " + report.date);
        tvEndDate.setText("Vaccine: " + report.vaccineName + " (" + report.quantityAllocated + ")");

        return convertView;
    }
}