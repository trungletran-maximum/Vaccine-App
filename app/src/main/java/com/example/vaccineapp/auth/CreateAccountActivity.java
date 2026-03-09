package com.example.vaccineapp.auth;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.Account;
import com.example.vaccineapp.auth.AccountAdapter;
import com.example.vaccineapp.database.DatabaseHelper;

import java.util.ArrayList;

public class CreateAccountActivity extends AppCompatActivity {

    EditText edtUsername, edtPassword, edtFullname;
    Spinner spRole;
    Button btnAdd, btnUpdate, btnDelete, btnBack;
    ListView lvAccounts;

    DatabaseHelper dbHelper;
    ArrayList<Account> accountList;
    AccountAdapter adapter;
    int selectedId = -1;
    String currentRole = "Admin"; // role hien tai de load danh sach

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_account);

        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        edtFullname = findViewById(R.id.edtFullname);
        spRole = findViewById(R.id.spRole);
        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        lvAccounts = findViewById(R.id.lvAccounts);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        // Lay role truyen tu ManageAccountsActivity
        if(getIntent() != null && getIntent().hasExtra("role")){
            currentRole = getIntent().getStringExtra("role");
        }

        // Spinner chi hien role de nhin, khong cho chon
        android.widget.ArrayAdapter<String> spAdapter = new android.widget.ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{currentRole});
        spAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRole.setAdapter(spAdapter);

        accountList = new ArrayList<>();
        adapter = new AccountAdapter(this, accountList);
        lvAccounts.setAdapter(adapter);

        loadAccounts(currentRole);

        btnAdd.setOnClickListener(v -> addAccount());
        btnUpdate.setOnClickListener(v -> updateAccount());
        btnDelete.setOnClickListener(v -> deleteAccount());

        lvAccounts.setOnItemClickListener((parent, view, position, id) -> {
            Account acc = accountList.get(position);
            selectedId = acc.id;
            edtUsername.setText(acc.username);
            edtFullname.setText(acc.fullname);
            edtPassword.setText(acc.password);
        });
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

    private void addAccount() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String fullname = edtFullname.getText().toString().trim();

        if(username.isEmpty() || password.isEmpty() || fullname.isEmpty()){
            Toast.makeText(this, "Nhap day du thong tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        values.put("fullname", fullname);
        values.put("role", currentRole);

        long result = db.insert("users", null, values);
        db.close();
        if(result > 0){
            Toast.makeText(this, "Them thanh cong!", Toast.LENGTH_SHORT).show();
            edtUsername.setText(""); edtPassword.setText(""); edtFullname.setText("");
            loadAccounts(currentRole);
        } else {
            Toast.makeText(this, "Loi hoac username da ton tai!", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateAccount() {
        if(selectedId == -1){
            Toast.makeText(this, "Chon tai khoan de cap nhat!", Toast.LENGTH_SHORT).show();
            return;
        }

        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String fullname = edtFullname.getText().toString().trim();

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        if(!password.isEmpty()) values.put("password", password);
        values.put("fullname", fullname);
        values.put("role", currentRole);

        int result = db.update("users", values, "id=?", new String[]{String.valueOf(selectedId)});
        db.close();
        if(result > 0){
            Toast.makeText(this, "Cap nhat thanh cong!", Toast.LENGTH_SHORT).show();
            loadAccounts(currentRole);
        } else {
            Toast.makeText(this, "Cap nhat that bai!", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteAccount() {
        if(selectedId == -1){
            Toast.makeText(this, "Chon tai khoan de xoa!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result = db.delete("users", "id=?", new String[]{String.valueOf(selectedId)});
        db.close();
        if(result > 0){
            Toast.makeText(this, "Xoa thanh cong!", Toast.LENGTH_SHORT).show();
            edtUsername.setText(""); edtPassword.setText(""); edtFullname.setText("");
            selectedId = -1;
            loadAccounts(currentRole);
        } else {
            Toast.makeText(this, "Xoa that bai!", Toast.LENGTH_SHORT).show();
        }
    }
}
