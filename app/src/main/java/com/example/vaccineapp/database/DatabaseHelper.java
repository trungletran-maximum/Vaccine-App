package com.example.vaccineapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;
/**
 * DatabaseHelper - quản lý SQLite và đồng bộ cơ bản với Firestore
 * - Lưu Context trong constructor để kiểm tra mạng
 * - Triển khai isNetworkAvailable()
 * - Sửa các lambda để dùng biến final/effectively final
 * - Đóng Cursor/DB trong finally
 * - Cải thiện onUpgrade để không DROP bảng feedback vô tình
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Ten va phien ban Database
    private static final String DB_NAME = "vaccine_scheduler.db";
    // Tăng version để onUpgrade có thể thêm bảng feedback nếu đang nâng cấp từ bản cũ
    private static final int DB_VERSION = 7;

    // Table names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_CAMPAIGNS = "campaigns";
    public static final String TABLE_APPOINTMENTS = "appointments";
    public static final String TABLE_VACCINE_STOCK = "vaccine_stock";
    public static final String TABLE_FEEDBACK = "feedback";

    // Column names
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_FULLNAME = "fullname";
    public static final String COLUMN_ROLE = "role";
    public static final String COLUMN_CLINIC_ID = "clinic_id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_CITIZEN_ID = "citizen_id";
    public static final String COLUMN_CAMPAIGN_ID = "campaign_id";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_VACCINE_NAME = "vaccine_name";
    public static final String COLUMN_BATCH_NO = "batch_no";
    public static final String COLUMN_QUANTITY = "quantity";

    // Feedback specific columns
    public static final String COLUMN_MESSAGE = "message";
    // use INTEGER for timestamp (millis) - easier to ORDER BY
    public static final String COLUMN_TIMESTAMP = "timestamp";

    // Firestore instance
    private final FirebaseFirestore firestore;
    // Context for network checks
    private final Context context;

    // Constructor
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context.getApplicationContext();
        firestore = FirebaseFirestore.getInstance();
    }

    // ==================== TAO DATABASE ====================
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tao bang users
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USERNAME + " TEXT, " +
                COLUMN_PASSWORD + " TEXT, " +
                COLUMN_FULLNAME + " TEXT, " +
                COLUMN_ROLE + " TEXT)";
        db.execSQL(CREATE_USERS_TABLE);

        // Tao bang vaccine_stock
        String CREATE_VACCINE_STOCK_TABLE = "CREATE TABLE " + TABLE_VACCINE_STOCK + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_VACCINE_NAME + " TEXT, " +
                COLUMN_BATCH_NO + " TEXT, " +
                COLUMN_QUANTITY + " INTEGER, " +
                "manufacturer TEXT, " +
                "manufacture_date TEXT, " +
                "expiry_date TEXT, " +
                "description TEXT)";
        db.execSQL(CREATE_VACCINE_STOCK_TABLE);

        // Tao bang campaigns
        String CREATE_CAMPAIGNS_TABLE = "CREATE TABLE " + TABLE_CAMPAIGNS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CLINIC_ID + " INTEGER, " +
                COLUMN_TITLE + " TEXT, " +
                "vaccine_id INTEGER, " +
                "quantity_allocated INTEGER, " +
                COLUMN_DATE + " TEXT, " +
                COLUMN_LOCATION + " TEXT, " +
                COLUMN_DESCRIPTION + " TEXT)";
        db.execSQL(CREATE_CAMPAIGNS_TABLE);

        // Tao bang appointments
        String CREATE_APPOINTMENTS_TABLE = "CREATE TABLE " + TABLE_APPOINTMENTS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CITIZEN_ID + " INTEGER, " +
                COLUMN_CAMPAIGN_ID + " INTEGER, " +
                COLUMN_STATUS + " TEXT, " +
                "registered_at TEXT)";
        db.execSQL(CREATE_APPOINTMENTS_TABLE);

        // Tao bang feedback: timestamp INTEGER (millis)
        String CREATE_FEEDBACK_TABLE = "CREATE TABLE " + TABLE_FEEDBACK + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CITIZEN_ID + " INTEGER, " +
                COLUMN_CLINIC_ID + " INTEGER, " +
                COLUMN_STATUS + " TEXT, " +
                COLUMN_MESSAGE + " TEXT, " +
                COLUMN_TIMESTAMP + " INTEGER)";
        db.execSQL(CREATE_FEEDBACK_TABLE);

        // ==================== Tao tai khoan mac dinh ====================
        // Kiem tra admin
        Cursor cursorAdmin = db.rawQuery(
                "SELECT id FROM " + TABLE_USERS + " WHERE username='admin'", null);
        if (!cursorAdmin.moveToFirst()) {
            db.execSQL("INSERT INTO " + TABLE_USERS + "(" +
                    COLUMN_USERNAME + "," + COLUMN_PASSWORD + "," +
                    COLUMN_FULLNAME + "," + COLUMN_ROLE + ") VALUES(" +
                    "'admin','admin123','Administrator','admin')");
        }
        cursorAdmin.close();

        // Kiem tra clinic
        Cursor cursorClinic = db.rawQuery(
                "SELECT id FROM " + TABLE_USERS + " WHERE username='clinic'", null);
        if (!cursorClinic.moveToFirst()) {
            db.execSQL("INSERT INTO " + TABLE_USERS + "(" +
                    COLUMN_USERNAME + "," + COLUMN_PASSWORD + "," +
                    COLUMN_FULLNAME + "," + COLUMN_ROLE + ") VALUES(" +
                    "'clinic','clinic123','Phong Kham A','clinic')");
        }
        cursorClinic.close();
    }

    // ==================== NANG CAP DATABASE ====================
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_VACCINE_STOCK + " ADD COLUMN manufacturer TEXT");
            db.execSQL("ALTER TABLE " + TABLE_VACCINE_STOCK + " ADD COLUMN manufacture_date TEXT");
            db.execSQL("ALTER TABLE " + TABLE_VACCINE_STOCK + " ADD COLUMN expiry_date TEXT");
            db.execSQL("ALTER TABLE " + TABLE_VACCINE_STOCK + " ADD COLUMN description TEXT");
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_CAMPAIGNS + " ADD COLUMN vaccine_id INTEGER");
            db.execSQL("ALTER TABLE " + TABLE_CAMPAIGNS + " ADD COLUMN quantity_allocated INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_APPOINTMENTS + " ADD COLUMN registered_at TEXT");
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE " + TABLE_CAMPAIGNS + " ADD COLUMN description TEXT");
        }
        if (oldVersion < 5) {
            // version 5: chi them toggleCitizenCheckIn() -> khong can thay doi DB
        }
        if (oldVersion < 7) {
            // Thêm bảng feedback cho các bản nâng cấp (nâng từ <=6 lên 7+)
            String CREATE_FEEDBACK_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_FEEDBACK + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_CITIZEN_ID + " INTEGER, " +
                    COLUMN_CLINIC_ID + " INTEGER, " +
                    COLUMN_STATUS + " TEXT, " +
                    COLUMN_MESSAGE + " TEXT, " +
                    COLUMN_TIMESTAMP + " INTEGER)";
            db.execSQL(CREATE_FEEDBACK_TABLE);
            // Không DROP bảng feedback ngay lập tức - tránh mất dữ liệu
        }
    }

    // ==================== HÀM ĐỒNG BỘ FIRESTORE ====================
    public void syncTableToFirestore(String tableName) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM " + tableName, null);

            if (cursor.moveToFirst()) {
                do {
                    Map<String, Object> row = new HashMap<>();
                    for (int i = 0; i < cursor.getColumnCount(); i++) {
                        row.put(cursor.getColumnName(i), cursor.getString(i));
                    }

                    firestore.collection(tableName)
                            .add(row)
                            .addOnSuccessListener(documentReference ->
                                    Log.d("FirestoreSync", "Đã đồng bộ " + tableName + ": " + documentReference.getId()))
                            .addOnFailureListener(e ->
                                    Log.e("FirestoreSync", "Lỗi đồng bộ " + tableName, e));

                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("FirestoreSync", "Exception in syncTableToFirestore for " + tableName, e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }

    public void syncAllTablesToFirestore() {
        syncTableToFirestore(TABLE_USERS);
        syncTableToFirestore(TABLE_CAMPAIGNS);
        syncTableToFirestore(TABLE_APPOINTMENTS);
        syncTableToFirestore(TABLE_VACCINE_STOCK);
        syncTableToFirestore(TABLE_FEEDBACK);
    }

    // ==================== LAY DANH SACH VACCINE ====================
    public ArrayList<VaccineStock> getAvailableVaccines() {
        ArrayList<VaccineStock> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_VACCINE_STOCK + " WHERE quantity > 0", null);
        while (cursor.moveToNext()) {
            VaccineStock v = new VaccineStock();
            v.id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            v.name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_NAME));
            v.batch = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BATCH_NO));
            v.quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUANTITY));
            v.manufacturer = cursor.getString(cursor.getColumnIndexOrThrow("manufacturer"));
            v.mDate = cursor.getString(cursor.getColumnIndexOrThrow("manufacture_date"));
            v.eDate = cursor.getString(cursor.getColumnIndexOrThrow("expiry_date"));
            v.desc = cursor.getString(cursor.getColumnIndexOrThrow("description"));
            list.add(v);
        }
        cursor.close();
        db.close();
        return list;
    }

    // ==================== LAY TEN VACCINE THEO ID ====================
    public String getVaccineNameById(int vaccineId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String name = "-";
        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_VACCINE_NAME + " FROM " + TABLE_VACCINE_STOCK + " WHERE " + COLUMN_ID + "=?",
                new String[]{String.valueOf(vaccineId)}
        );
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return name;
    }

    // ==================== THEM CHIEN DICH MOI ====================
    public long addCampaign(int clinicId, String title, int vaccineId, int qty, String date, String location, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CLINIC_ID, clinicId);
        values.put(COLUMN_TITLE, title);
        values.put("vaccine_id", vaccineId);
        values.put("quantity_allocated", qty);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_DESCRIPTION, description);

        long result = db.insert(TABLE_CAMPAIGNS, null, values);
        if (result > 0) {
            db.execSQL("UPDATE " + TABLE_VACCINE_STOCK + " SET quantity = quantity - ? WHERE id = ?", new Object[]{qty, vaccineId});
        }
        db.close();
        return result;
    }

    // ==================== LAY TAT CA CHIEN DICH  ====================
    public ArrayList<Campaign> getCampaigns() {
        ArrayList<Campaign> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CAMPAIGNS, null);
        while (cursor.moveToNext()) {
            Campaign c = new Campaign();
            c.id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            c.clinicId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CLINIC_ID));
            c.title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
            c.vaccineId = cursor.getInt(cursor.getColumnIndexOrThrow("vaccine_id"));
            c.quantityAllocated = cursor.getInt(cursor.getColumnIndexOrThrow("quantity_allocated"));
            c.date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
            c.location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
            c.description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
            list.add(c);
        }
        cursor.close();
        db.close();
        return list;
    }

    // ==================== XOA CHIEN DICH ====================
    public void deleteCampaign(int campaignId) {
        SQLiteDatabase db = this.getWritableDatabase();

        // 1. Xóa các appointment liên quan tới chiến dịch
        db.delete(TABLE_APPOINTMENTS, COLUMN_CAMPAIGN_ID + "=?", new String[]{String.valueOf(campaignId)});

        // 2. Xóa chiến dịch
        db.delete(TABLE_CAMPAIGNS, COLUMN_ID + "=?", new String[]{String.valueOf(campaignId)});

        db.close();
    }

    // ==================== LAY CHIEN DICH RIENG CUA CLINIC ====================
    public ArrayList<Campaign> getCampaignsByClinic(int clinicId) {
        ArrayList<Campaign> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_CAMPAIGNS + " WHERE " + COLUMN_CLINIC_ID + " = ?",
                new String[]{String.valueOf(clinicId)}
        );
        while (cursor.moveToNext()) {
            Campaign c = new Campaign();
            c.id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            c.clinicId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CLINIC_ID));
            c.title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
            c.vaccineId = cursor.getInt(cursor.getColumnIndexOrThrow("vaccine_id"));
            c.quantityAllocated = cursor.getInt(cursor.getColumnIndexOrThrow("quantity_allocated"));
            c.date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
            c.location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
            c.description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
            list.add(c);
        }
        cursor.close();
        db.close();
        return list;
    }

    // ==================== LAY CHI TIET 1 CHIEN DICH ====================
    public Campaign getCampaignById(int campaignId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Campaign c = null;
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CAMPAIGNS + " WHERE id = ?", new String[]{String.valueOf(campaignId)});
        if (cursor.moveToFirst()) {
            c = new Campaign();
            c.id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            c.clinicId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CLINIC_ID));
            c.title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
            c.vaccineId = cursor.getInt(cursor.getColumnIndexOrThrow("vaccine_id"));
            c.quantityAllocated = cursor.getInt(cursor.getColumnIndexOrThrow("quantity_allocated"));
            c.date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
            c.location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
            c.description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
        }
        cursor.close();
        db.close();
        return c;
    }

    // ==================== LAY CAC CHIEN DICH DA DANG KY CUA CITIZEN ====================
    public List<CampaignRegistration> getRegistrationsByCitizen(int citizenId) {
        List<CampaignRegistration> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT a.campaign_id, c.date, c.location, v.vaccine_name, a.status " +
                        "FROM " + TABLE_APPOINTMENTS + " a " +
                        "INNER JOIN " + TABLE_CAMPAIGNS + " c ON a.campaign_id = c.id " +
                        "INNER JOIN " + TABLE_VACCINE_STOCK + " v ON c.vaccine_id = v.id " +
                        "WHERE a.citizen_id = ?",
                new String[]{String.valueOf(citizenId)}
        );

        while (cursor.moveToNext()) {
            CampaignRegistration reg = new CampaignRegistration();
            reg.campaignId = cursor.getInt(0);
            reg.date = cursor.getString(1);
            reg.location = cursor.getString(2);
            reg.vaccineName = cursor.getString(3);
            reg.status = cursor.getString(4);
            list.add(reg);
        }

        cursor.close();
        db.close();
        return list;
    }

    // ==================== LAY CAC CHIEN DICH DA DANG KY THEO STATUS CHO CITIZEN ====================
    public List<CampaignRegistration> getRegisteredCampaignsWithStatusForCitizen(int citizenId) {
        return getRegistrationsByCitizen(citizenId);
    }

    // ==================== KIEM TRA CITIZEN DA DANG KY CHIEN DICH ====================
    public boolean isCampaignRegistered(int campaignId, int citizenId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_APPOINTMENTS + " WHERE " + COLUMN_CAMPAIGN_ID + "=? AND " + COLUMN_CITIZEN_ID + "=?",
                new String[]{String.valueOf(campaignId), String.valueOf(citizenId)}
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // ==================== DANG KY CHIEN DICH (CHO CITIZEN) ====================
    public long registerCampaign(int campaignId, int citizenId) {
        SQLiteDatabase dbRead = this.getReadableDatabase();
        Cursor cursor = dbRead.rawQuery("SELECT role FROM " + TABLE_USERS + " WHERE id=?", new String[]{String.valueOf(citizenId)});
        if (!cursor.moveToFirst() || !cursor.getString(0).equals("citizen")) {
            cursor.close();
            dbRead.close();
            return -1;
        }
        cursor.close();
        dbRead.close();

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CAMPAIGN_ID, campaignId);
        values.put(COLUMN_CITIZEN_ID, citizenId);
        values.put(COLUMN_STATUS, "Registered");
        values.put("registered_at", new java.util.Date().toString());

        long result = db.insert(TABLE_APPOINTMENTS, null, values);

        if (result > 0) {
            db.execSQL("UPDATE " + TABLE_CAMPAIGNS + " SET quantity_allocated = quantity_allocated - 1 WHERE id = ?", new Object[]{campaignId});
        }
        db.close();
        return result;
    }

    // ==================== LAY DANH SACH CITIZEN DA DANG KY 1 CHIEN DICH ====================
    public List<AppointmentItem> getRegisteredCitizensWithStatus(int campaignId) {
        List<AppointmentItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT a.citizen_id, u.fullname, a.status " +
                        "FROM " + TABLE_APPOINTMENTS + " a " +
                        "INNER JOIN " + TABLE_USERS + " u ON a.citizen_id = u.id " +
                        "WHERE a.campaign_id = ?",
                new String[]{String.valueOf(campaignId)}
        );

        while (cursor.moveToNext()) {
            AppointmentItem item = new AppointmentItem();
            item.citizenId = cursor.getInt(0);
            item.fullname = cursor.getString(1);
            item.status = cursor.getString(2);
            list.add(item);
        }

        cursor.close();
        db.close();
        return list;
    }

    // ==================== TOGGLE CHECK-IN CHO CITIZEN ====================
    public void toggleCitizenCheckIn(int campaignId, int citizenId) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Lay trang thai hien tai
        Cursor cursor = db.rawQuery(
                "SELECT status FROM " + TABLE_APPOINTMENTS + " WHERE campaign_id=? AND citizen_id=?",
                new String[]{String.valueOf(campaignId), String.valueOf(citizenId)}
        );

        if(cursor.moveToFirst()) {
            String currentStatus = cursor.getString(0);
            String newStatus = currentStatus.equals("Registered") ? "Checked-in" : "Registered";

            ContentValues values = new ContentValues();
            values.put(COLUMN_STATUS, newStatus);
            db.update(TABLE_APPOINTMENTS, values, "campaign_id=? AND citizen_id=?", new String[]{String.valueOf(campaignId), String.valueOf(citizenId)});
        }

        cursor.close();
        db.close();
    }

    // ==================== DONG BO TOAN BO DU LIEU SQLITE -> FIRESTORE ====================
    public void syncSQLiteToFirestore() {
        syncTableToFirestore(TABLE_USERS);
        syncTableToFirestore(TABLE_VACCINE_STOCK);
        syncTableToFirestore(TABLE_CAMPAIGNS);
        syncTableToFirestore(TABLE_APPOINTMENTS);
        syncTableToFirestore(TABLE_FEEDBACK);
    }

    // ==================== DONG BO 1 BANG TU SQLITE -> FIRESTORE (SAFE) ====================
    public void syncTableToFirestoreSafe(String tableName) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM " + tableName, null);

            if (!cursor.moveToFirst()) {
                Log.w("FirestoreSync", "⚠️ Bảng SQLite rỗng: " + tableName);
                return;
            }

            do {
                Map<String, Object> row = new HashMap<>();
                String rowId = null;
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    String key = cursor.getColumnName(i);
                    String value = cursor.getString(i);
                    row.put(key, value);
                    if (key.equals(COLUMN_ID)) rowId = value; // Lấy id làm document ID
                }

                if (rowId != null) {
                    final String finalRowId = rowId;
                    final String finalTableName = tableName;

                    firestore.collection(finalTableName)
                            .document(finalRowId) // dùng id cố định
                            .set(row)            // set() sẽ ghi đè nếu đã tồn tại
                            .addOnSuccessListener(aVoid ->
                                    Log.d("FirestoreSync", "✅ Đồng bộ " + finalTableName + " id=" + finalRowId))
                            .addOnFailureListener(e ->
                                    Log.e("FirestoreSync", "❌ Lỗi đồng bộ " + finalTableName, e));
                }

            } while (cursor.moveToNext());

        } catch (Exception e) {
            Log.e("FirestoreSync", "❌ Lỗi khi đọc SQLite: " + tableName, e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }

    // ==================== DONG BO TOAN BO DU LIEU FIRESTORE -> SQLITE ====================
    public void syncFirestoreToSQLite() {
        syncSingleCollection("users");
        syncSingleCollection("campaigns");
        syncSingleCollection("appointments");
        syncSingleCollection("vaccine_stock");
        syncSingleCollection("feedback");
    }

    // ==================== HAM HO TRO: DONG BO 1 COLLECTION ====================
    private void syncSingleCollection(String collectionName) {
        final FirebaseFirestore fs = FirebaseFirestore.getInstance();
        final SQLiteDatabase db = this.getWritableDatabase();

        fs.collection(collectionName).get()
                .addOnSuccessListener(querySnapshot -> {
                    db.beginTransaction();
                    try {
                        // Không xóa toàn bộ dữ liệu, chỉ update/insert từng record
                        for (DocumentSnapshot doc : querySnapshot) {
                            ContentValues values = new ContentValues();
                            if (doc.getData() == null) continue;
                            for (Map.Entry<String, Object> entry : doc.getData().entrySet()) {
                                Object value = entry.getValue();
                                if (value != null) {
                                    values.put(entry.getKey(), value.toString());
                                }
                            }
                            // Ghi đè nếu id đã tồn tại, thêm mới nếu chưa có
                            db.insertWithOnConflict(collectionName, null, values, SQLiteDatabase.CONFLICT_REPLACE);
                        }
                        db.setTransactionSuccessful();
                        Log.d("SYNC", "✅ Đồng bộ thành công collection: " + collectionName);
                    } catch (Exception e) {
                        Log.e("SYNC", "❌ Lỗi đồng bộ " + collectionName + ": " + e.getMessage());
                    } finally {
                        db.endTransaction();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("SYNC", "❌ Không thể lấy dữ liệu từ Firestore: " + e.getMessage());
                    try {
                        if (db != null && db.isOpen()) db.close();
                    } catch (Exception ignored) {}
                });
    }

    // ==================== FEEDBACK: CRUD + SYNC ====================
    /**
     * Thêm feedback và đồng bộ Firestore.
     * @return rowId > 0 nếu thành công, -1 nếu thất bại
     */
    public long addFeedback(int citizenId, int clinicId, String status, String message) {
        if (citizenId <= 0 || (status == null && message == null)) {
            Log.e("DatabaseHelper", "Citizen ID hoặc nội dung phản hồi không hợp lệ");
            return -1;
        }

        SQLiteDatabase db = null;
        long rowId = -1;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUMN_CITIZEN_ID, citizenId);
            values.put(COLUMN_CLINIC_ID, clinicId); // luôn lưu clinicId
            values.put(COLUMN_STATUS, status);      // có thể null
            values.put(COLUMN_MESSAGE, message);    // có thể null
            values.put(COLUMN_TIMESTAMP, System.currentTimeMillis());

            rowId = db.insert(TABLE_FEEDBACK, null, values);
            if (rowId == -1) {
                Log.e("DatabaseHelper", "Failed to insert feedback into SQLite");
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Exception when inserting feedback", e);
            rowId = -1;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }

        // Đồng bộ Firestore (chỉ khi insert thành công và có mạng) - chạy async để không block UI
        if (rowId > 0 && isNetworkAvailable()) {
            final long finalRowId = rowId;
            final int finalCitizenId = citizenId;
            final int finalClinicId = clinicId;
            final String finalStatus = status;
            final String finalMessage = message;

            Executors.newSingleThreadExecutor().execute(() -> {
                try {
                    FirebaseFirestore fs = FirebaseFirestore.getInstance();
                    Map<String, Object> feedbackMap = new HashMap<>();
                    feedbackMap.put("id", finalRowId);
                    feedbackMap.put("citizenId", finalCitizenId);
                    feedbackMap.put("clinicId", finalClinicId); // camelCase
                    feedbackMap.put("status", finalStatus);
                    feedbackMap.put("message", finalMessage);
                    feedbackMap.put("timestamp", FieldValue.serverTimestamp());

                    fs.collection("feedbacks") // thống nhất collection tên số nhiều
                            .document(String.valueOf(finalRowId))
                            .set(feedbackMap)
                            .addOnSuccessListener(aVoid -> Log.d("DatabaseHelper", "Sync feedback id=" + finalRowId))
                            .addOnFailureListener(e -> Log.e("DatabaseHelper", "Lỗi sync feedback id=" + finalRowId, e));
                } catch (Exception e) {
                    Log.e("DatabaseHelper", "Exception when syncing feedback to Firestore", e);
                }
            });
        } else if (rowId > 0) {
            Log.w("DatabaseHelper", "No network available - skip Firestore sync for feedback id=" + rowId);
        }

        return rowId;
    }

    public List<Feedback> getFeedbackByClinic(int clinicId) {
        List<Feedback> list = new ArrayList<>();
        if (clinicId <= 0) {
            Log.w("DatabaseHelper", "getFeedbackByClinic called with invalid clinicId=" + clinicId);
            return list;
        }

        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            String[] args = new String[]{ String.valueOf(clinicId) };
            cursor = db.rawQuery("SELECT * FROM " + TABLE_FEEDBACK +
                    " WHERE " + COLUMN_CLINIC_ID + "=? ORDER BY " + COLUMN_TIMESTAMP + " DESC", args);

            while (cursor != null && cursor.moveToNext()) {
                Feedback f = new Feedback();

                int idxId = cursor.getColumnIndex(COLUMN_ID);
                if (idxId != -1) f.id = cursor.getInt(idxId);

                int idxCitizen = cursor.getColumnIndex(COLUMN_CITIZEN_ID);
                if (idxCitizen != -1) f.citizenId = cursor.getInt(idxCitizen);

                int idxClinic = cursor.getColumnIndex(COLUMN_CLINIC_ID);
                if (idxClinic != -1) f.clinicId = cursor.getInt(idxClinic);

                int idxStatus = cursor.getColumnIndex(COLUMN_STATUS);
                if (idxStatus != -1) f.status = cursor.getString(idxStatus);

                int idxMessage = cursor.getColumnIndex(COLUMN_MESSAGE);
                if (idxMessage != -1) f.message = cursor.getString(idxMessage);

                int idxTimestamp = cursor.getColumnIndex(COLUMN_TIMESTAMP);
                if (idxTimestamp != -1) {
                    try {
                        long ts = cursor.getLong(idxTimestamp);
                        f.timestamp = String.valueOf(ts);
                    } catch (Exception e) {
                        f.timestamp = cursor.getString(idxTimestamp);
                    }
                } else {
                    f.timestamp = "";
                }

                list.add(f);
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Exception when reading feedbacks for clinic " + clinicId, e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }

        return list;
    }

    /**
     * Lấy toàn bộ feedback (cho admin hoặc tổng hợp).
     * @return danh sách Feedback, sắp xếp theo thời gian mới nhất
     */
    public List<Feedback> getAllFeedback() {
        List<Feedback> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            String sql = "SELECT * FROM " + TABLE_FEEDBACK +
                    " ORDER BY " + COLUMN_TIMESTAMP + " DESC";
            cursor = db.rawQuery(sql, null);

            while (cursor != null && cursor.moveToNext()) {
                Feedback f = new Feedback();

                int idxId = cursor.getColumnIndex(COLUMN_ID);
                int idxCitizen = cursor.getColumnIndex(COLUMN_CITIZEN_ID);
                int idxClinic = cursor.getColumnIndex(COLUMN_CLINIC_ID);
                int idxStatus = cursor.getColumnIndex(COLUMN_STATUS);
                int idxMessage = cursor.getColumnIndex(COLUMN_MESSAGE);
                int idxTimestamp = cursor.getColumnIndex(COLUMN_TIMESTAMP);

                if (idxId != -1) f.id = cursor.getInt(idxId);
                if (idxCitizen != -1) f.citizenId = cursor.getInt(idxCitizen);
                if (idxClinic != -1) f.clinicId = cursor.getInt(idxClinic);
                if (idxStatus != -1) f.status = cursor.getString(idxStatus);
                if (idxMessage != -1) f.message = cursor.getString(idxMessage);

                if (idxTimestamp != -1) {
                    try {
                        long ts = cursor.getLong(idxTimestamp);
                        f.timestamp = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                                .format(new Date(ts));
                    } catch (Exception e) {
                        f.timestamp = cursor.getString(idxTimestamp);
                    }
                } else {
                    f.timestamp = "-";
                }

                list.add(f);
            }

            Log.d("DatabaseHelper", "✅ getAllFeedback: lấy được " + list.size() + " phản hồi");
        } catch (Exception e) {
            Log.e("DatabaseHelper", "❌ Lỗi khi lấy toàn bộ feedback", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }

        return list;
    }


    /**
     * Xóa feedback theo id
     */
    public void deleteFeedback(int feedbackId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FEEDBACK, COLUMN_ID + "=?", new String[]{String.valueOf(feedbackId)});
        db.close();

        firestore.collection(TABLE_FEEDBACK).document(String.valueOf(feedbackId))
                .delete()
                .addOnSuccessListener(aVoid -> Log.d("Feedback", "Đã xóa feedback id=" + feedbackId))
                .addOnFailureListener(e -> Log.e("Feedback", "Lỗi xóa feedback id=" + feedbackId, e));
    }

    /**
     * Kiểm tra mạng (sử dụng context đã lưu)
     */
    private boolean isNetworkAvailable() {
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network network = cm.getActiveNetwork();
                if (network == null) return false;
                NetworkCapabilities caps = cm.getNetworkCapabilities(network);
                return caps != null && (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                        || caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                        || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
            } else {
                NetworkInfo ni = cm.getActiveNetworkInfo();
                return ni != null && ni.isConnected();
            }
        } catch (Exception e) {
            Log.w("DatabaseHelper", "isNetworkAvailable check failed", e);
            return false;
        }
    }

    public List<CampaignReport> getAllClinicCampaigns() {
        List<CampaignReport> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            String sql = "SELECT c." + COLUMN_ID + " AS cid, " +
                    "c." + COLUMN_TITLE + " AS title, " +
                    "c." + COLUMN_DATE + " AS date, " +
                    "c." + COLUMN_LOCATION + " AS location, " +
                    "c." + COLUMN_DESCRIPTION + " AS description, " +
                    "c.vaccine_id AS vaccine_id, " +
                    "c.quantity_allocated AS quantity_allocated, " +
                    "v." + COLUMN_VACCINE_NAME + " AS vaccine_name, " +
                    "u." + COLUMN_FULLNAME + " AS clinic_name " +
                    "FROM " + TABLE_CAMPAIGNS + " c " +
                    "LEFT JOIN " + TABLE_VACCINE_STOCK + " v ON c.vaccine_id = v." + COLUMN_ID + " " +
                    "LEFT JOIN " + TABLE_USERS + " u ON c." + COLUMN_CLINIC_ID + " = u." + COLUMN_ID +
                    " ORDER BY c." + COLUMN_DATE + " DESC";

            cursor = db.rawQuery(sql, null);
            if (cursor != null) {
                // cache column indices once
                int idxCid = cursor.getColumnIndex("cid");
                int idxTitle = cursor.getColumnIndex("title");
                int idxDate = cursor.getColumnIndex("date");
                int idxLocation = cursor.getColumnIndex("location");
                int idxDescription = cursor.getColumnIndex("description");
                int idxVaccineId = cursor.getColumnIndex("vaccine_id");
                int idxQuantity = cursor.getColumnIndex("quantity_allocated");
                int idxVaccineName = cursor.getColumnIndex("vaccine_name");
                int idxClinicName = cursor.getColumnIndex("clinic_name");

                while (cursor.moveToNext()) {
                    CampaignReport r = new CampaignReport();

                    if (idxCid != -1) r.campaignId = cursor.getInt(idxCid);
                    if (idxTitle != -1) r.title = cursor.getString(idxTitle);
                    if (idxDate != -1) r.date = cursor.getString(idxDate);
                    if (idxLocation != -1) r.location = cursor.getString(idxLocation);
                    if (idxDescription != -1) r.description = cursor.getString(idxDescription);

                    if (idxVaccineId != -1 && !cursor.isNull(idxVaccineId)) {
                        r.vaccineId = cursor.getInt(idxVaccineId);
                    } else {
                        r.vaccineId = 0;
                    }

                    if (idxVaccineName != -1 && !cursor.isNull(idxVaccineName)) {
                        r.vaccineName = cursor.getString(idxVaccineName);
                    } else {
                        r.vaccineName = "-";
                    }

                    if (idxQuantity != -1 && !cursor.isNull(idxQuantity)) {
                        r.quantityAllocated = cursor.getInt(idxQuantity);
                    } else {
                        r.quantityAllocated = 0;
                    }

                    if (idxClinicName != -1 && !cursor.isNull(idxClinicName)) {
                        r.clinicName = cursor.getString(idxClinicName);
                    } else {
                        r.clinicName = "-";
                    }

                    list.add(r);
                }
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "getAllClinicCampaigns exception", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return list;
    }
    // ==================== Lớp dữ liệu trung gian ====================
    public static class CampaignReport {
        public int campaignId;
        public String title;
        public String date;
        public String location;
        public String description;
        public int vaccineId;
        public String vaccineName;
        public int quantityAllocated;
        public String clinicName;
    }

    public static class Feedback {
        public int id;
        public int citizenId;
        public int clinicId;
        public String status;
        public String message;
        public String timestamp;

        public Feedback() {}
    }

    // ==================== CAC LOP TRUNG GIAN ====================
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

    public static class Campaign {
        public int id;
        public int clinicId;
        public String title;
        public int vaccineId;
        public int quantityAllocated;
        public String date;
        public String location;
        public String description;
    }

    public static class AppointmentItem {
        public int citizenId;
        public String fullname;
        public String status;
    }

    public static class CampaignRegistration {
        public int campaignId;
        public String date;
        public String location;
        public String vaccineName;
        public String status;
    }
}