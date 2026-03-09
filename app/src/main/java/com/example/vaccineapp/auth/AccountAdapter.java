package com.example.vaccineapp.auth;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.Account;

import java.util.List;

public class AccountAdapter extends ArrayAdapter<Account> {

    public AccountAdapter(Context context, List<Account> accounts){
        super(context, 0, accounts);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent){
        Account account = getItem(position);
        if(convertView == null){
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.account_item, parent, false);
        }

        TextView tvUsername = convertView.findViewById(R.id.tvUsername);
        TextView tvPassword = convertView.findViewById(R.id.tvPassword);
        TextView tvFullname = convertView.findViewById(R.id.tvFullname);

        tvUsername.setText("Username: " + account.username);
        tvPassword.setText("Password: " + account.password);
        tvFullname.setText("Fullname: " + account.fullname);

        return convertView;
    }
}
