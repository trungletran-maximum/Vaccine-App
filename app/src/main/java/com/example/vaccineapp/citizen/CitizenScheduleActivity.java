package com.example.vaccineapp.citizen;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper;
import com.example.vaccineapp.database.DatabaseHelper.CampaignRegistration;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CitizenScheduleActivity extends AppCompatActivity {

    MaterialCalendarView calendarView;
    ListView lvSchedule;
    TextView tvNoSchedule;

    int citizenId;
    DatabaseHelper dbHelper;
    List<CampaignRegistration> registrations;
    ScheduleAdapter adapter;

    // dinh dang ngay cua CSDL (dd/MM/yyyy)
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_citizen_schedule);

        calendarView = findViewById(R.id.calendarView);
        lvSchedule = findViewById(R.id.lvSchedule);
        tvNoSchedule = findViewById(R.id.tvNoSchedule);

        // nut quay lai
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // lay citizenId tu intent
        citizenId = getIntent().getIntExtra("citizenId", -1);
        if (citizenId == -1) {
            Toast.makeText(this, "Khong tim thay thong tin nguoi dung!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // khoi tao db helper va lay danh sach dang ky
        dbHelper = new DatabaseHelper(this);
        registrations = dbHelper.getRegistrationsByCitizen(citizenId);

        // khoi tao adapter cho ListView
        adapter = new ScheduleAdapter(this, new ArrayList<>());
        lvSchedule.setAdapter(adapter);

        // danh sach ngay co lich tiem
        Set<CalendarDay> registeredDays = getRegisteredDays();
        calendarView.addDecorator(new EventDecorator(getResources().getColor(R.color.purple_500), registeredDays));

        // mac dinh hien thi ngay hom nay
        CalendarDay today = CalendarDay.today();
        loadScheduleForDate(today);

        // xu ly khi chon ngay tren calendar
        calendarView.setOnDateChangedListener((widget, date, selected) -> loadScheduleForDate(date));
    }

    // lay danh sach ngay da dang ky
    private Set<CalendarDay> getRegisteredDays() {
        Set<CalendarDay> days = new HashSet<>();
        for (CampaignRegistration r : registrations) {
            try {
                Date date = sdf.parse(r.date);
                CalendarDay day = CalendarDay.from(date);
                days.add(day);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        return days;
    }

    // load danh sach buoi theo ngay duoc chon
    private void loadScheduleForDate(CalendarDay date) {
        String selectedDate = String.format("%02d/%02d/%04d",
                date.getDay(), date.getMonth() + 1, date.getYear());

        List<CampaignRegistration> filtered = new ArrayList<>();
        for (CampaignRegistration r : registrations) {
            try {
                Date campaignDate = sdf.parse(r.date);
                Date selDate = sdf.parse(selectedDate);
                if (campaignDate.equals(selDate)) {
                    filtered.add(r);
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        // hien thi thong bao neu khong co buoi nao
        if (filtered.isEmpty()) {
            tvNoSchedule.setText("Chua co buoi tiem nao trong ngay nay.");
            tvNoSchedule.setVisibility(android.view.View.VISIBLE);
            lvSchedule.setVisibility(android.view.View.GONE);
        } else {
            tvNoSchedule.setVisibility(android.view.View.GONE);
            lvSchedule.setVisibility(android.view.View.VISIBLE);
            adapter.updateList(filtered);
        }
    }
}
