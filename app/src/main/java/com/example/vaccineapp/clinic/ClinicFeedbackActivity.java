package com.example.vaccineapp.clinic;

import android.os.Bundle;
import android.util.Log;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper;
import com.example.vaccineapp.database.DatabaseHelper.Feedback;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClinicFeedbackActivity extends AppCompatActivity {
    private static final String TAG = "ClinicFeedback";
    private ListView lvFeedback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clinic_feedback);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());


        lvFeedback = findViewById(R.id.lvFeedback);

        if (lvFeedback == null) {
            Log.e(TAG, "ListView lvFeedback is null - check activity_clinic_feedback.xml for id lvFeedback");
            Toast.makeText(this, "Lỗi nội bộ: không tìm thấy ListView", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadFeedback();
    }

    private void loadFeedback() {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<Feedback> feedbackList = new ArrayList<>();

        try {
            // Load tất cả feedback của mọi citizen, không cần filter theo clinicId
            feedbackList = dbHelper.getAllFeedback();

            if (feedbackList == null) {
                Log.w(TAG, "getAllFeedback trả về null → dùng danh sách rỗng");
                feedbackList = new ArrayList<>();
            }

            Log.d(TAG, "loadFeedback → tổng feedback: " + feedbackList.size());

            if (feedbackList.isEmpty()) {
                Toast.makeText(this, "Chưa có phản hồi nào.", Toast.LENGTH_SHORT).show();
            }

            FeedbackAdapter adapter = new FeedbackAdapter(feedbackList);
            lvFeedback.setAdapter(adapter);

        } catch (Exception e) {
            Log.e(TAG, "Exception khi tải feedback", e);
            Toast.makeText(this, "Lỗi khi tải feedback: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            dbHelper.close();
        }
    }

    // ======================= ADAPTER HIỂN THỊ DANH SÁCH FEEDBACK =======================
    private static class FeedbackAdapter extends BaseAdapter {
        private final List<Feedback> list;

        public FeedbackAdapter(List<Feedback> list) {
            this.list = list != null ? list : Collections.emptyList();
        }

        @Override
        public int getCount() {
            return list.size();
        }

        @Override
        public Feedback getItem(int position) {
            return list.get(position);
        }

        @Override
        public long getItemId(int position) {
            Feedback f = list.get(position);
            return (f != null && f.id > 0) ? f.id : position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.item_feedback, parent, false);
            }

            Feedback feedback = getItem(position);
            if (feedback == null) return convertView;

            TextView tvCitizenId = convertView.findViewById(R.id.tvCitizenId);
            TextView tvStatus = convertView.findViewById(R.id.tvStatus);
            TextView tvMessage = convertView.findViewById(R.id.tvMessage);
            TextView tvTimestamp = convertView.findViewById(R.id.tvTimestamp);

            tvCitizenId.setText("Citizen ID: " + (feedback.citizenId != 0 ? feedback.citizenId : "Không có"));
            tvStatus.setText("Status: " + (feedback.status != null ? feedback.status : "Không có"));
            tvMessage.setText("Message: " + (feedback.message != null ? feedback.message : "Không có"));
            tvTimestamp.setText("Time: " + (feedback.timestamp != null ? feedback.timestamp : "Không có"));

            return convertView;
        }



    }
}
