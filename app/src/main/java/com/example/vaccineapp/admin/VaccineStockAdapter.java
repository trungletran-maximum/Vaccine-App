package com.example.vaccineapp.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.vaccineapp.R;

import java.util.ArrayList;

public class VaccineStockAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<ManageVaccineStockActivity.VaccineStock> list;

    // Constructor
    public VaccineStockAdapter(Context context, ArrayList<ManageVaccineStockActivity.VaccineStock> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public int getCount() {
        return list.size(); // Tra ve so luong item
    }

    @Override
    public Object getItem(int position) {
        return list.get(position); // Tra ve item theo vi tri
    }

    @Override
    public long getItemId(int position) {
        return list.get(position).id; // Tra ve id cua item
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Tao view neu chua co
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_vaccine_stock, parent, false);
        }

        // Anh xa view trong item layout
        TextView tvSTT = convertView.findViewById(R.id.tvSTT);
        TextView tvName = convertView.findViewById(R.id.tvVaccineName);
        TextView tvQty = convertView.findViewById(R.id.tvQuantity);

        // Lay du lieu tu list
        ManageVaccineStockActivity.VaccineStock stock = list.get(position);

        // Set du lieu cho item
        tvSTT.setText(String.valueOf(position + 1)); // STT bat dau tu 1
        tvName.setText(stock.name); // Ten vaccine
        tvQty.setText(String.valueOf(stock.quantity)); // So luong

        return convertView;
    }
}
