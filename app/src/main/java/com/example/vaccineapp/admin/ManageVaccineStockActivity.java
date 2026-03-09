package com.example.vaccineapp.admin;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vaccineapp.R;
import com.example.vaccineapp.database.DatabaseHelper;

import java.util.ArrayList;

public class ManageVaccineStockActivity extends AppCompatActivity {

    // Khai bao view
    EditText edtVaccineName, edtBatchNo, edtQuantity, edtManufacturer, edtManufactureDate, edtExpiryDate, edtDescription;
    Button btnAdd, btnUpdate, btnDelete, btnBack;
    ListView lvStock;

    // CSDL va danh sach
    DatabaseHelper dbHelper;
    ArrayList<VaccineStock> stockList;
    VaccineStockAdapter adapter;
    int selectedId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_vaccine_stock);

        // Anh xa view
        edtVaccineName = findViewById(R.id.edtVaccineName);
        edtBatchNo = findViewById(R.id.edtBatchNo);
        edtQuantity = findViewById(R.id.edtQuantity);
        edtManufacturer = findViewById(R.id.edtManufacturer);
        edtManufactureDate = findViewById(R.id.edtManufactureDate);
        edtExpiryDate = findViewById(R.id.edtExpiryDate);
        edtDescription = findViewById(R.id.edtDescription);

        btnAdd = findViewById(R.id.btnAddStock);
        btnUpdate = findViewById(R.id.btnUpdateStock);
        btnDelete = findViewById(R.id.btnDeleteStock);
        btnBack = findViewById(R.id.btnBack);

        lvStock = findViewById(R.id.lvVaccineStock);

        // Khoi tao CSDL va adapter
        dbHelper = new DatabaseHelper(this);
        stockList = new ArrayList<>();
        adapter = new VaccineStockAdapter(this, stockList);
        lvStock.setAdapter(adapter);

        // Load danh sach tu CSDL
        loadStock();

        // Xu ly nut bam
        btnBack.setOnClickListener(v -> finish());
        btnAdd.setOnClickListener(v -> addStock());
        btnUpdate.setOnClickListener(v -> updateStock());
        btnDelete.setOnClickListener(v -> deleteStock());

        // Click item hien thi chi tiet
        lvStock.setOnItemClickListener((parent, view, position, id) -> {
            VaccineStock stock = stockList.get(position);
            selectedId = stock.id;

            edtVaccineName.setText(stock.name);
            edtBatchNo.setText(stock.batch);
            edtQuantity.setText(String.valueOf(stock.quantity));
            edtManufacturer.setText(stock.manufacturer);
            edtManufactureDate.setText(stock.mDate);
            edtExpiryDate.setText(stock.eDate);
            edtDescription.setText(stock.desc);
        });
    }

    // Load danh sach vaccine tu CSDL
    private void loadStock() {
        stockList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, vaccine_name, batch_no, quantity, manufacturer, manufacture_date, expiry_date, description FROM vaccine_stock", null);
        while(cursor.moveToNext()){
            VaccineStock stock = new VaccineStock();
            stock.id = cursor.getInt(0);
            stock.name = cursor.getString(1);
            stock.batch = cursor.getString(2);
            stock.quantity = cursor.getInt(3);
            stock.manufacturer = cursor.getString(4);
            stock.mDate = cursor.getString(5);
            stock.eDate = cursor.getString(6);
            stock.desc = cursor.getString(7);
            stockList.add(stock);
        }
        cursor.close();
        db.close();
        adapter.notifyDataSetChanged();
        selectedId = -1;
        clearInputs();
    }

    // Them vaccine moi
    private void addStock() {
        String name = edtVaccineName.getText().toString().trim();
        String batch = edtBatchNo.getText().toString().trim();
        String qtyStr = edtQuantity.getText().toString().trim();
        String manufacturer = edtManufacturer.getText().toString().trim();
        String mDate = edtManufactureDate.getText().toString().trim();
        String eDate = edtExpiryDate.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();

        if(name.isEmpty() || batch.isEmpty() || qtyStr.isEmpty()){
            Toast.makeText(this, "Nhap day du thong tin bat buoc!", Toast.LENGTH_SHORT).show();
            return;
        }

        int qty;
        try { qty = Integer.parseInt(qtyStr); }
        catch (NumberFormatException e){
            Toast.makeText(this, "So luong khong hop le!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("vaccine_name", name);
        values.put("batch_no", batch);
        values.put("quantity", qty);
        values.put("manufacturer", manufacturer);
        values.put("manufacture_date", mDate);
        values.put("expiry_date", eDate);
        values.put("description", desc);

        long result = db.insert("vaccine_stock", null, values);
        db.close();

        if(result > 0){
            Toast.makeText(this, "Them thanh cong!", Toast.LENGTH_SHORT).show();
            loadStock();
        } else {
            Toast.makeText(this, "Them that bai!", Toast.LENGTH_SHORT).show();
        }
    }

    // Cap nhat vaccine da chon
    private void updateStock() {
        if(selectedId == -1){
            Toast.makeText(this, "Chon vaccine de cap nhat!", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = edtVaccineName.getText().toString().trim();
        String batch = edtBatchNo.getText().toString().trim();
        String qtyStr = edtQuantity.getText().toString().trim();
        String manufacturer = edtManufacturer.getText().toString().trim();
        String mDate = edtManufactureDate.getText().toString().trim();
        String eDate = edtExpiryDate.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();

        if(name.isEmpty() || batch.isEmpty() || qtyStr.isEmpty()){
            Toast.makeText(this, "Nhap day du thong tin bat buoc!", Toast.LENGTH_SHORT).show();
            return;
        }

        int qty;
        try { qty = Integer.parseInt(qtyStr); }
        catch (NumberFormatException e){
            Toast.makeText(this, "So luong khong hop le!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("vaccine_name", name);
        values.put("batch_no", batch);
        values.put("quantity", qty);
        values.put("manufacturer", manufacturer);
        values.put("manufacture_date", mDate);
        values.put("expiry_date", eDate);
        values.put("description", desc);

        int result = db.update("vaccine_stock", values, "id=?", new String[]{String.valueOf(selectedId)});
        db.close();

        if(result > 0){
            Toast.makeText(this, "Cap nhat thanh cong!", Toast.LENGTH_SHORT).show();
            loadStock();
        } else {
            Toast.makeText(this, "Cap nhat that bai!", Toast.LENGTH_SHORT).show();
        }
    }

    // Xoa vaccine da chon
    private void deleteStock() {
        if(selectedId == -1){
            Toast.makeText(this, "Chon vaccine de xoa!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result = db.delete("vaccine_stock", "id=?", new String[]{String.valueOf(selectedId)});
        db.close();

        if(result > 0){
            Toast.makeText(this, "Xoa thanh cong!", Toast.LENGTH_SHORT).show();
            loadStock();
        } else {
            Toast.makeText(this, "Xoa that bai!", Toast.LENGTH_SHORT).show();
        }
    }

    // Xoa du lieu input
    private void clearInputs(){
        edtVaccineName.setText("");
        edtBatchNo.setText("");
        edtQuantity.setText("");
        edtManufacturer.setText("");
        edtManufactureDate.setText("");
        edtExpiryDate.setText("");
        edtDescription.setText("");
        selectedId = -1;
    }

    // Class luu thong tin vaccine
    public static class VaccineStock {
        public int id;
        public String name;
        public String batch;
        public int quantity;
        public String manufacturer;
        public String mDate;
        public String eDate;
        public String desc;
    }
}
