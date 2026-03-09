package com.example.vaccineapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.content.Intent;
import android.content.Context;
import com.example.vaccineapp.utils.LocaleHelper;

public class LanguageActivity extends AppCompatActivity {

    private Spinner spinnerLanguage;
    private Button btnConfirm;
    private String selectedLanguage = "vi"; // Mặc định là tiếng Việt

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Đặt locale hiện tại
        Context context = LocaleHelper.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);

        spinnerLanguage = findViewById(R.id.spinnerLanguage);
        btnConfirm = findViewById(R.id.btnConfirmLanguage);

        // Danh sách ngôn ngữ hiển thị trong Spinner
        String[] languages = {"Tiếng Việt", "English"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                languages
        );
        spinnerLanguage.setAdapter(adapter);

        // Xử lý khi người dùng chọn ngôn ngữ trong Spinner
        spinnerLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                if (position == 0) {
                    selectedLanguage = "vi";
                } else {
                    selectedLanguage = "en";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Không cần xử lý
            }
        });

        // Khi nhấn nút xác nhận
        btnConfirm.setOnClickListener(v -> {
            LocaleHelper.changeLanguage(this, selectedLanguage);
            restartApp();
        });
    }

    private void restartApp() {
        // Khởi động lại app sau khi đổi ngôn ngữ
        Intent intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        }
    }
}
