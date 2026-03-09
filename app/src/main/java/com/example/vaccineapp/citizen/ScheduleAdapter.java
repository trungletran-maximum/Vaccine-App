package com.example.vaccineapp.citizen;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper.CampaignRegistration;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ScheduleAdapter extends BaseAdapter {

    private Context context;
    private List<CampaignRegistration> list;

    // format DB va hien thi
    private SimpleDateFormat dbFormat = new SimpleDateFormat("dd/MM/yyyy"); // DB luu dang "23/10/2025"
    private SimpleDateFormat displayFormat = new SimpleDateFormat("EEE dd/MM/yyyy"); // hien thi co thu

    public ScheduleAdapter(Context context, List<CampaignRegistration> list) {
        this.context = context;
        this.list = list;
    }

    // cap nhat danh sach
    public void updateList(List<CampaignRegistration> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() { return list.size(); }

    @Override
    public Object getItem(int position) { return list.get(position); }

    @Override
    public long getItemId(int position) { return list.get(position).campaignId; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_schedule, parent, false);
        }

        CampaignRegistration r = list.get(position);

        TextView tvVaccine = convertView.findViewById(R.id.tvVaccine);
        TextView tvTime = convertView.findViewById(R.id.tvTime);
        TextView tvLocation = convertView.findViewById(R.id.tvLocation);
        TextView tvStatus = convertView.findViewById(R.id.tvStatus);

        // hien thi co label
        tvVaccine.setText("Tên Vaccine: " + r.vaccineName);
        tvLocation.setText("Địa điểm: " + r.location);

        try {
            Date dateObj = dbFormat.parse(r.date);
            tvTime.setText("Thời gian: " + displayFormat.format(dateObj));
        } catch (ParseException e) {
            tvTime.setText("Thời gian: " + r.date);
        }

        tvStatus.setText("Trạng thái: " + r.status);
        // doi mau trang thai
        if ("Checked-in".equals(r.status)) {
            tvStatus.setTextColor(ContextCompat.getColor(context, R.color.green));
        } else if ("Registered".equals(r.status)) {
            tvStatus.setTextColor(ContextCompat.getColor(context, R.color.red));
        } else {
            tvStatus.setTextColor(ContextCompat.getColor(context, R.color.black));
        }

        return convertView;
    }
}
