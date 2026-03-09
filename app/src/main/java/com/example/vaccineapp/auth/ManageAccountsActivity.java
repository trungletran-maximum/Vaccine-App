package com.example.vaccineapp.auth;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.Account;
import com.example.vaccineapp.database.DatabaseHelper;

import java.util.ArrayList;

public class ManageAccountsActivity extends AppCompatActivity {

    Spinner spinnerRole;
    ListView lvAccounts;
    Button btnAddAccount, btnBack;
    DatabaseHelper dbHelper;
    ArrayList<Account> accountList;
    AccountAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_accounts);

        spinnerRole = findViewById(R.id.spinnerRole);
        lvAccounts = findViewById(R.id.lvAccounts);
        btnAddAccount = findViewById(R.id.btnAddAccount);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new DatabaseHelper(this);

        accountList = new ArrayList<>();
        adapter = new AccountAdapter(this, accountList);
        lvAccounts.setAdapter(adapter);

        // Spinner: chọn role
        android.widget.ArrayAdapter<String> spinnerAdapter = new android.widget.ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Admin", "Clinic"});
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(spinnerAdapter);

        spinnerRole.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                String role = spinnerRole.getSelectedItem().toString();
                loadAccounts(role);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        btnAddAccount.setOnClickListener(v -> {
            String role = spinnerRole.getSelectedItem().toString();
            Intent intent = new Intent(this, CreateAccountActivity.class);
            intent.putExtra("role", role); // truyen role de tao account
            startActivity(intent);
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadAccounts(String role) {
        accountList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, username, fullname, password FROM users WHERE role=?",
                new String[]{role});
        while(cursor.moveToNext()){
            int id = cursor.getInt(0);
            String username = cursor.getString(1);
            String fullname = cursor.getString(2);
            String password = cursor.getString(3);
            accountList.add(new Account(id, username, password, fullname));
        }
        cursor.close();
        db.close();
        adapter.notifyDataSetChanged();
    }
}
