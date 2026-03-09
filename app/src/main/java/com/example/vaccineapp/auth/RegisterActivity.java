package com.example.vaccineapp.auth;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper;
import com.example.vaccineapp.dashboard.CitizenDashboard;

public class RegisterActivity extends AppCompatActivity {

    EditText edtUsername, edtPassword, edtFullname;
    Button btnRegister;
    TextView tvLoginRedirect;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Anh xa view
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        edtFullname = findViewById(R.id.edtFullname);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginRedirect = findViewById(R.id.tvLoginRedirect);
        dbHelper = new DatabaseHelper(this);

        // Su kien nut dang ky
        btnRegister.setOnClickListener(v -> registerUser());

        // Su kien textview quay ve login
        tvLoginRedirect.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String fullname = edtFullname.getText().toString().trim();

        if(username.isEmpty() || password.isEmpty() || fullname.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = null;

        try {
            db = dbHelper.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put("username", username);
            values.put("password", password);
            values.put("fullname", fullname);
            values.put("role", "citizen");

            long result = db.insert("users", null, values);

            if(result > 0){
                Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();

                // Tự động login sau khi đăng ký
                Intent intent = new Intent(RegisterActivity.this, CitizenDashboard.class);
                intent.putExtra("citizenId", (int) result); // truyền id vừa tạo
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Lỗi đăng ký hoặc username đã tồn tại!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e){
            Toast.makeText(this, "Lỗi đăng ký: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        } finally {
            if(db != null) db.close();
        }
    }
}
