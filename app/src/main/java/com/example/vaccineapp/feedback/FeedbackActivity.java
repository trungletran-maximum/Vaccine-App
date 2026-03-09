package com.example.vaccineapp.feedback;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper;

public class FeedbackActivity extends AppCompatActivity {

    private EditText etMessage;
    private RadioGroup rgStatus;
    private Button btnSubmit, btnCancel;
    private int citizenId;
    private int clinicId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        citizenId = getIntent().getIntExtra("citizenId", -1);
        clinicId = getIntent().getIntExtra("clinicId", 0);

        if (citizenId <= 0) {
            Toast.makeText(this, "Thông tin citizen không hợp lệ!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        etMessage = findViewById(R.id.etMessage);
        rgStatus = findViewById(R.id.rgStatus);
        btnSubmit = findViewById(R.id.btnSubmitFeedback);
        btnCancel = findViewById(R.id.btnCancelFeedback);

        btnSubmit.setOnClickListener(v -> submitFeedback());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void submitFeedback() {
        int checkedId = rgStatus.getCheckedRadioButtonId();
        String status = "";
        if (checkedId != -1) {
            RadioButton rb = findViewById(checkedId);
            status = rb.getText().toString();
        }

        String message = etMessage.getText().toString().trim();

        if (TextUtils.isEmpty(status) && TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Vui lòng chọn trạng thái hoặc nhập nội dung phản hồi.", Toast.LENGTH_LONG).show();
            return;
        }

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        long rowId = dbHelper.addFeedback(citizenId, clinicId, status, message);

        if (rowId <= 0) {
            Toast.makeText(this, "Lỗi khi lưu phản hồi!", Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Cảm ơn! Phản hồi đã được ghi nhận.", Toast.LENGTH_LONG).show();
        finish();
    }
}
