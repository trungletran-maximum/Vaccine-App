package com.example.vaccineapp.clinic;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper;
import com.example.vaccineapp.database.DatabaseHelper.AppointmentItem;

import java.util.ArrayList;
import java.util.List;

public class ClinicCheckInDirectActivity extends AppCompatActivity {

    ListView listViewCitizens;
    DatabaseHelper dbHelper;
    int campaignId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkin_direct);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        listViewCitizens = findViewById(R.id.listViewCitizens);
        dbHelper = new DatabaseHelper(this);

        campaignId = getIntent().getIntExtra("campaignId", -1);
        if (campaignId == -1) {
            Toast.makeText(this, "Không xác định được chiến dịch!", Toast.LENGTH_SHORT).show();
            return;
        }

        loadCitizenList();
    }

    private void loadCitizenList() {
        List<AppointmentItem> registeredCitizens = dbHelper.getRegisteredCitizensWithStatus(campaignId);

        if (registeredCitizens.isEmpty()) {
            Toast.makeText(this, "Chưa có người dân nào đăng ký!", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> displayList = new ArrayList<>();
        for (AppointmentItem item : registeredCitizens) {
            displayList.add(item.fullname + " (" + item.status + ")");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_multiple_choice, displayList);
        listViewCitizens.setAdapter(adapter);
        listViewCitizens.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        // Đánh dấu các citizen đã check-in
        for (int i = 0; i < registeredCitizens.size(); i++) {
            listViewCitizens.setItemChecked(i, "Checked-in".equals(registeredCitizens.get(i).status));
        }

        listViewCitizens.setOnItemClickListener((parent, view, position, id) -> {
            AppointmentItem selected = registeredCitizens.get(position);

            // Chuyển trạng thái Registered <-> Checked-in
            dbHelper.toggleCitizenCheckIn(campaignId, selected.citizenId);

            Toast.makeText(this, selected.fullname + " đã được cập nhật trạng thái!", Toast.LENGTH_SHORT).show();

            // Reload lại danh sách để hiển thị trạng thái chính xác
            loadCitizenList();
        });
    }
}
