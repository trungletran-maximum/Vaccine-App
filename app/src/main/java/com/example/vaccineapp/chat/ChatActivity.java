package com.example.vaccineapp.chat;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vaccineapp.R;
import com.example.vaccineapp.citizen.CitizenCampaignActivity;
import com.example.vaccineapp.citizen.CitizenCheckInQRActivity;
import com.example.vaccineapp.citizen.CitizenHistoryActivity;
import com.example.vaccineapp.citizen.CitizenScheduleActivity;
import com.example.vaccineapp.feedback.FeedbackActivity;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {
    private EditText etMessage;
    private ImageButton btnSend;
    private LinearLayout layoutSuggestions;
    private RecyclerView recyclerChat;
    private ChatAdapter chatAdapter;
    private List<Message> messages = new ArrayList<>();
    private int citizenId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());


        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        layoutSuggestions = findViewById(R.id.layoutSuggestions);
        recyclerChat = findViewById(R.id.recyclerChat);

        citizenId = getIntent().getIntExtra("citizenId", -1);

        chatAdapter = new ChatAdapter(messages);
        recyclerChat.setLayoutManager(new LinearLayoutManager(this));
        recyclerChat.setAdapter(chatAdapter);

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String text = etMessage.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;

        // Thêm tin nhắn người dùng
        messages.add(new Message(text, true));
        chatAdapter.notifyItemInserted(messages.size() - 1);
        recyclerChat.scrollToPosition(messages.size() - 1);

        // Phản hồi tự động
        handleBotResponse(text);

        etMessage.setText("");
    }

    private void handleBotResponse(String input) {
        String lower = input.toLowerCase();
        String reply;

        if (lower.contains("xin chào") || lower.contains("chao") || lower.contains("hello")) {
            reply = "Xin chào! Tôi có thể giúp gì cho bạn hôm nay?";
        }
        else if (lower.contains("đặt lịch") || lower.contains("dat lich") || lower.contains("dang ki chien dich") || lower.contains("dang ky chien dich")) {
            reply = "Bạn muốn đặt lịch tiêm? Nhấn vào nút bên dưới 👇";
            addSuggestionButton("🗓 Đặt lịch khám", v -> {
                Intent intent = new Intent(ChatActivity.this, CitizenCampaignActivity.class);
                intent.putExtra("citizenId", citizenId);
                startActivity(intent);
            });
        }
        else if (lower.contains("xem lịch") || lower.contains("xem lich")) {
            reply = "Bạn muốn xem lịch tiêm của mình? 👇";
            addSuggestionButton("📅 Xem lịch tiêm", v -> {
                Intent intent = new Intent(ChatActivity.this, CitizenScheduleActivity.class);
                intent.putExtra("citizenId", citizenId);
                startActivity(intent);
            });
        }
        else if (lower.contains("lịch sử") || lower.contains("lich su")) {
            reply = "Bạn muốn xem lịch sử tiêm của mình? 👇";
            addSuggestionButton("📖 Xem lịch sử tiêm", v -> {
                Intent intent = new Intent(ChatActivity.this, CitizenHistoryActivity.class);
                intent.putExtra("citizenId", citizenId);
                startActivity(intent);
            });
        }
        else if (lower.contains("phản hồi") || lower.contains("phan hoi")) {
            reply = "Bạn muốn gửi phản hồi cho cơ sở y tế? 👇";
            addSuggestionButton("💬 Gửi phản hồi", v -> {
                Intent intent = new Intent(ChatActivity.this, FeedbackActivity.class);
                intent.putExtra("citizenId", citizenId);
                intent.putExtra("clinicId", 0);
                startActivity(intent);
            });
        }
        //Thêm các hội thoại mới:
        else if (lower.contains("quét mã") || lower.contains("quet ma") || lower.contains("check in")) {
            reply = "Bạn muốn quét mã QR để điểm danh? 👇";
            addSuggestionButton("🔍 Quét mã QR", v -> {
                Intent intent = new Intent(ChatActivity.this, CitizenCheckInQRActivity.class);
                intent.putExtra("citizenId", citizenId);
                startActivity(intent);
            });
        }
        else if (lower.contains("chiến dịch") || lower.contains("chien dich")) {
            reply = "Bạn muốn xem danh sách các chiến dịch tiêm chủng hiện có? 👇";
            addSuggestionButton("📢 Xem chiến dịch", v -> {
                Intent intent = new Intent(ChatActivity.this, CitizenCampaignActivity.class);
                intent.putExtra("citizenId", citizenId);
                startActivity(intent);
            });
        }
        else if (lower.contains("trợ giúp") || lower.contains("ho tro") || lower.contains("ho tro")) {
            reply = "Tôi có thể giúp bạn các mục sau:\n- Đặt lịch tiêm\n- Xem lịch\n- Lịch sử tiêm\n- Phản hồi\n- Quét mã QR\nHãy nhập nội dung bạn muốn nhé!";
            layoutSuggestions.setVisibility(View.GONE);
        }
        else if (lower.contains("gioi thieu") || lower.contains("thong tin") || lower.contains("thanh vien")) {
            reply = "Đây là dự án đã được phát triển bởi các thành viên sau: \n - Đỗ Xuân Quang \n - Nguyễn Chí Ái \n - Dương Nguyễn Đăng Khoa \n - Lê Trần Minh Trung \n - Bùi Mai Kim Quyền";
        }
        else {
            reply = "Xin lỗi, tôi chưa hiểu ý bạn. Hãy thử nói: 'đặt lịch', 'xem lịch', 'lịch sử', hoặc 'phản hồi'.";
            layoutSuggestions.setVisibility(View.GONE);
        }

        messages.add(new Message(reply, false));
        chatAdapter.notifyItemInserted(messages.size() - 1);
        recyclerChat.scrollToPosition(messages.size() - 1);
    }

    private void addSuggestionButton(String text, View.OnClickListener listener) {
        layoutSuggestions.removeAllViews();
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextSize(16);
        btn.setTextColor(getResources().getColor(android.R.color.white));
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setPadding(40, 20, 40, 20);
        btn.setElevation(8f);
        btn.setStateListAnimator(null); //moi them
        btn.setBackgroundResource(R.drawable.bg_suggestion_button);

        // Căn giữa và thêm khoảng cách
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 16, 0, 16);
        btn.setLayoutParams(params);

        btn.setOnClickListener(listener);

        layoutSuggestions.addView(btn);
        layoutSuggestions.setVisibility(View.VISIBLE);
    }
}
