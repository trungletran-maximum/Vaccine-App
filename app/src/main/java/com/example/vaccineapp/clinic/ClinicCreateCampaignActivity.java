package com.example.vaccineapp.clinic;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.admin.ManageVaccineStockActivity;
import com.example.vaccineapp.database.DatabaseHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class ClinicCreateCampaignActivity extends AppCompatActivity {

    EditText edtTitle, edtDate, edtLocation, edtQuantity, edtDescription;
    Spinner spVaccine;
    Button btnCreateCampaign;

    DatabaseHelper dbHelper;
    ArrayList<ManageVaccineStockActivity.VaccineStock> vaccineList;
    ArrayList<String> vaccineNames;

    int clinicId; // bien luu id cua clinic hien dang nhap

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clinic_create_campaign);

        // ==================== Lay clinicId truyen tu Dashboard ====================
        clinicId = getIntent().getIntExtra("clinicId", -1);

        // ==================== Anh xa view ====================
        edtTitle = findViewById(R.id.edtTitle);
        edtDate = findViewById(R.id.edtDate);
        edtLocation = findViewById(R.id.edtLocation);
        edtQuantity = findViewById(R.id.edtQuantity);
        edtDescription = findViewById(R.id.edtDescription);
        spVaccine = findViewById(R.id.spVaccine);
        btnCreateCampaign = findViewById(R.id.btnCreateCampaign);
        Button btnBack = findViewById(R.id.btnBack);

        // ==================== Nut quay lai ====================
        btnBack.setOnClickListener(v -> finish());

        // ==================== Khoi tao database helper ====================
        dbHelper = new DatabaseHelper(this);

        // ==================== Load vaccine con ton kho ====================
        loadVaccines();

        // ==================== Mo DatePicker khi click vao edtDate ====================
        edtDate.setOnClickListener(v -> showDatePicker());

        // ==================== Xu ly tao chien dich ====================
        btnCreateCampaign.setOnClickListener(v -> createCampaign());
    }

    // ==================== Ham hien DatePicker ====================
    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dpd = new DatePickerDialog(this, (view, y, m, d) -> {
            // Dinh dang dd/MM/yyyy
            String formattedDate = String.format("%02d/%02d/%04d", d, m + 1, y);
            edtDate.setText(formattedDate);
        }, year, month, day);

        dpd.show();
    }

    // ==================== Lay danh sach vaccine con ton kho ====================
    private void loadVaccines() {
        vaccineList = new ArrayList<>();
        vaccineNames = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, vaccine_name, quantity FROM vaccine_stock WHERE quantity > 0", null);

        while (cursor.moveToNext()) {
            ManageVaccineStockActivity.VaccineStock stock = new ManageVaccineStockActivity.VaccineStock();
            stock.id = cursor.getInt(0);
            stock.name = cursor.getString(1);
            stock.quantity = cursor.getInt(2);

            vaccineList.add(stock);
            vaccineNames.add(stock.name + " (" + stock.quantity + ")");
        }

        cursor.close();
        db.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, vaccineNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spVaccine.setAdapter(adapter);
    }

    // ==================== Ham tao chien dich moi ====================
    private void createCampaign() {
        // ==================== Lay du lieu tu form ====================
        String title = edtTitle.getText().toString().trim();
        String dateStr = edtDate.getText().toString().trim();
        String location = edtLocation.getText().toString().trim();
        String qtyStr = edtQuantity.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();

        // ==================== Kiem tra tat ca truong khong duoc bo trong ====================
        if (title.isEmpty() || dateStr.isEmpty() || location.isEmpty() || qtyStr.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Vui long nhap day du thong tin cho tat ca cac truong!", Toast.LENGTH_SHORT).show();
            return;
        }

        // ==================== Kiem tra dinh dang ngay va khong duoc nho hon hom nay ====================
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        try {
            Date selectedDate = sdf.parse(dateStr);
            Date today = new Date();
            if (selectedDate.before(today)) {
                Toast.makeText(this, "Ngay chien dich phai lon hon hoac bang ngay hien tai!", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (ParseException e) {
            Toast.makeText(this, "Dinh dang ngay khong hop le! Vui long dung dd/MM/yyyy", Toast.LENGTH_SHORT).show();
            return;
        }

        // ==================== Kiem tra so luong ====================
        int quantity;
        try {
            quantity = Integer.parseInt(qtyStr);
            if (quantity <= 0) {
                Toast.makeText(this, "So luong phai lon hon 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "So luong khong hop le", Toast.LENGTH_SHORT).show();
            return;
        }

        // ==================== Kiem tra da chon vaccine ====================
        int vaccinePos = spVaccine.getSelectedItemPosition();
        if (vaccinePos < 0) {
            Toast.makeText(this, "Chon vaccine tu kho", Toast.LENGTH_SHORT).show();
            return;
        }

        ManageVaccineStockActivity.VaccineStock selectedVaccine = vaccineList.get(vaccinePos);

        // ==================== Kiem tra so luong khong vuot qua kho ====================
        if (quantity > selectedVaccine.quantity) {
            Toast.makeText(this, "So luong vuot qua kho hien co", Toast.LENGTH_SHORT).show();
            return;
        }

        // ==================== Luu chien dich vao database ====================
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("clinic_id", clinicId);
        values.put("title", title);
        values.put("date", dateStr);
        values.put("location", location);
        values.put("vaccine_id", selectedVaccine.id);
        values.put("quantity_allocated", quantity);
        values.put("description", description);

        long result = db.insert("campaigns", null, values);

        if (result > 0) {
            // Tru so luong vaccine trong kho
            ContentValues updateStock = new ContentValues();
            updateStock.put("quantity", selectedVaccine.quantity - quantity);
            db.update("vaccine_stock", updateStock, "id=?", new String[]{String.valueOf(selectedVaccine.id)});

            Toast.makeText(this, "Tao chien dich thanh cong!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Tao chien dich that bai!", Toast.LENGTH_SHORT).show();
        }

        db.close();
    }
}
