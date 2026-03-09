package com.example.vaccineapp.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.LanguageActivity;
import com.example.vaccineapp.R;
import com.example.vaccineapp.dashboard.AdminDashboard;
import com.example.vaccineapp.dashboard.CitizenDashboard;
import com.example.vaccineapp.dashboard.ClinicDashboard;
import com.example.vaccineapp.database.DatabaseHelper;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    EditText edtUsername, edtPassword;
    Button btnLogin;
    TextView tvRegister;
    Spinner spinnerLanguage;
    DatabaseHelper dbHelper;
    TextView tvChangeLanguage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Load ngôn ngữ đã lưu TRƯỚC khi setContentView
        loadSavedLanguage();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Ánh xạ các view
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        spinnerLanguage = findViewById(R.id.spinnerLanguage);
        tvChangeLanguage = findViewById(R.id.tvChangeLanguage); // SỬA: Xóa TextView ở đầu
        dbHelper = new DatabaseHelper(this);

        // Đồng bộ dữ liệu Firestore -> SQLite
        dbHelper.syncFirestoreToSQLite();

        // Thiết lập Spinner ngôn ngữ
        setupLanguageSpinner();

        // Xử lý nút đăng nhập
        btnLogin.setOnClickListener(v -> loginUser());

        // Xử lý TextView chuyển sang form đăng ký
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });

        // Xử lý khi bấm vào "🌐 Ngôn ngữ"
        tvChangeLanguage.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, LanguageActivity.class));
        });
    }

    // Thiết lập Spinner chọn ngôn ngữ - ĐÃ SỬA
    private void setupLanguageSpinner() {
        try {
            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                    this,
                    R.array.language_list,
                    android.R.layout.simple_spinner_item
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerLanguage.setAdapter(adapter);

            // Thiết lập vị trí spinner dựa trên ngôn ngữ hiện tại
            setCurrentLanguageForSpinner();

            spinnerLanguage.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                    String[] languageCodes = getResources().getStringArray(R.array.language_codes);
                    if (position < languageCodes.length) {
                        String languageCode = languageCodes[position];

                        // Kiểm tra xem ngôn ngữ có thực sự thay đổi không
                        String currentLang = getSharedPreferences("AppSettings", MODE_PRIVATE)
                                .getString("language", "vi");
                        if (!currentLang.equals(languageCode)) {
                            changeAppLanguage(languageCode);
                        }
                    }
                }

                @Override
                public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            });

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi thiết lập ngôn ngữ", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    // Hàm thay đổi ngôn ngữ
    private void changeAppLanguage(String languageCode) {
        Resources resources = getResources();
        Configuration configuration = resources.getConfiguration();
        Locale newLocale = new Locale(languageCode);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocale(newLocale);
            createConfigurationContext(configuration);
        } else {
            configuration.locale = newLocale;
        }

        resources.updateConfiguration(configuration, resources.getDisplayMetrics());

        // Lưu ngôn ngữ đã chọn
        saveLanguagePreference(languageCode);

        // Restart activity để áp dụng ngôn ngữ mới
        recreate();
    }

    // Lưu ngôn ngữ vào SharedPreferences
    private void saveLanguagePreference(String languageCode) {
        getSharedPreferences("AppSettings", MODE_PRIVATE)
                .edit()
                .putString("language", languageCode)
                .apply();
    }

    // Load ngôn ngữ đã lưu
    private void loadSavedLanguage() {
        SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        String savedLanguage = prefs.getString("language", "vi"); // Mặc định tiếng Việt

        Resources resources = getResources();
        Configuration configuration = resources.getConfiguration();
        Locale savedLocale = new Locale(savedLanguage);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocale(savedLocale);
            createConfigurationContext(configuration);
        } else {
            configuration.locale = savedLocale;
        }

        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
    }

    // Thiết lập vị trí spinner dựa trên ngôn ngữ hiện tại
    private void setCurrentLanguageForSpinner() {
        String currentLanguage = getSharedPreferences("AppSettings", MODE_PRIVATE)
                .getString("language", "vi");
        String[] languageCodes = getResources().getStringArray(R.array.language_codes);

        for (int i = 0; i < languageCodes.length; i++) {
            if (languageCodes[i].equals(currentLanguage)) {
                spinnerLanguage.setSelection(i);
                break;
            }
        }
    }

    // Hàm xử lý đăng nhập (GIỮ NGUYÊN)
    private void loginUser() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập username và password!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT id, role FROM users WHERE username=? AND password=?",
                    new String[]{username, password});

            if (cursor != null && cursor.moveToFirst()) {
                int userId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String role = cursor.getString(cursor.getColumnIndexOrThrow("role")).toLowerCase();

                Intent intent;
                switch (role) {
                    case "citizen":
                        intent = new Intent(this, CitizenDashboard.class);
                        intent.putExtra("citizenId", userId);
                        break;
                    case "clinic":
                        intent = new Intent(this, ClinicDashboard.class);
                        intent.putExtra("clinicId", userId);
                        break;
                    case "admin":
                        intent = new Intent(this, AdminDashboard.class);
                        intent.putExtra("adminId", userId);
                        break;
                    default:
                        Toast.makeText(this, "Role không hợp lệ!", Toast.LENGTH_SHORT).show();
                        return;
                }

                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Sai tài khoản hoặc mật khẩu!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi đăng nhập: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            if (cursor != null) cursor.close();
            //if (db != null) db.close();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Cập nhật spinner khi quay lại từ LanguageActivity
        setCurrentLanguageForSpinner();
    }
}