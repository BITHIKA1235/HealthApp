package com.example.healthapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class Database extends SQLiteOpenHelper {

    private static final String TAG = "Database";
    private static final String DB_NAME = "healthapp.db";
    private static final int DB_VERSION = 9; // Increased version

    private static final String TABLE_NAME = "users";
    private static final String TABLE_CART = "cart";
    private static final String TABLE_ORDERS = "orders";

    public Database(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            String qry = "CREATE TABLE " + TABLE_NAME + " (" +
                    "username TEXT, " +
                    "email TEXT, " +
                    "password TEXT)";
            db.execSQL(qry);

            String qry2 = "CREATE TABLE cart(username TEXT, product TEXT, price FLOAT, otype TEXT)";
            db.execSQL(qry2);

            String qry3 = "CREATE TABLE " + TABLE_ORDERS + " (" +
                    "order_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT, " +
                    "fullname TEXT, " +
                    "address TEXT, " +
                    "contact TEXT, " +
                    "pincode TEXT, " +
                    "order_date TEXT, " +
                    "order_time TEXT, " +
                    "total_amount TEXT, " +
                    "service_type TEXT, " +
                    "order_status TEXT DEFAULT 'Pending', " +
                    "order_placed_date TEXT DEFAULT CURRENT_TIMESTAMP)";
            db.execSQL(qry3);

            Log.d(TAG, "Database created successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error creating database: " + e.getMessage());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS cart");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        onCreate(db);
    }

    // ==================== USER METHODS ====================

    public void register(String username, String email, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("email", email);
        cv.put("password", password);
        db.insert(TABLE_NAME, null, cv);
        db.close();
    }

    public int login(String username, String password) {
        int result = 0;
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE username=? AND password=?",
                new String[]{username, password}
        );
        if (c.moveToFirst()) result = 1;
        c.close();
        db.close();
        return result;
    }

    // ==================== CART METHODS ====================

    public void addCart(String username, String product, float price, String otype) {
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("product", product);
        cv.put("price", price);
        cv.put("otype", otype);
        SQLiteDatabase db = getWritableDatabase();
        db.insert("cart", null, cv);
        db.close();
    }

    public int checkCart(String username, String product, String otype) {
        int result = 0;
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM cart WHERE username=? AND product=? AND otype=?",
                new String[]{username, product, otype}
        );
        if (c.getCount() > 0) result = 1;
        c.close();
        db.close();
        return result;
    }

    public void removeAllCart(String username, String otype) {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DELETE FROM cart WHERE username=? AND otype=?", new Object[]{username, otype});
        db.close();
    }

    public ArrayList<String> getCartData(String username, String otype) {
        ArrayList<String> arr = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM cart WHERE username=? AND otype=?",
                new String[]{username, otype}
        );
        if (c.moveToFirst()) {
            do {
                String product = c.getString(1);
                float price = c.getFloat(2);
                arr.add(product + "$" + price);
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return arr;
    }

    // ==================== CHECK APPOINTMENT EXISTS ====================

    public int checkAppointmentExists(String username, String fullname,
                                      String address, String contact,
                                      String date, String time) {

        int result = 0;
        SQLiteDatabase db = getReadableDatabase();

        try {
            Cursor c = db.rawQuery(
                    "SELECT * FROM " + TABLE_ORDERS +
                            " WHERE username=? AND fullname=? AND address=? AND contact=? AND order_date=? AND order_time=?",
                    new String[]{username, fullname, address, contact, date, time}
            );

            if (c.getCount() > 0) {
                result = 1;
                Log.d(TAG, "Duplicate appointment found for: " + fullname + " on " + date + " at " + time);
            }

            c.close();
        } catch (Exception e) {
            Log.e(TAG, "Error in checkAppointmentExists: " + e.getMessage());
        } finally {
            db.close();
        }

        return result;
    }

    // ==================== ADD ORDER WITH SPECIALTY HANDLING ====================

    public boolean addOrder(String username, String fullname, String address,
                            String contact, String pincode, String date,
                            String time, String totalAmount, String serviceType) {

        Log.d(TAG, "========== ADD ORDER ==========");
        Log.d(TAG, "Service Type: " + serviceType);
        Log.d(TAG, "Doctor Name: " + fullname);
        Log.d(TAG, "Date: " + date);
        Log.d(TAG, "Time: " + time);

        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();

        String finalDate;
        String finalTime;
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        // ================= MEDICINE ORDER =================
        if (serviceType.equalsIgnoreCase("medicine")) {
            cal.add(Calendar.DAY_OF_MONTH, 3);
            finalDate = sdf.format(cal.getTime());
            finalTime = "";
        }
        // ================= LAB ORDER =================
        else if (serviceType.equalsIgnoreCase("lab") || serviceType.equalsIgnoreCase("lab test")) {
            if (date != null && !date.isEmpty() && !date.equals("null") && !date.equals("Select Date")) {
                finalDate = date;
            } else {
                cal.add(Calendar.DAY_OF_MONTH, 2);
                finalDate = sdf.format(cal.getTime());
            }
            if (time != null && !time.isEmpty() && !time.equals("null") && !time.equals("Select Time")) {
                finalTime = time;
            } else {
                finalTime = "10:00 AM";
            }
        }
        // ================= DOCTOR ORDER =================
        else {
            if (date != null && !date.isEmpty() && !date.equals("null") && !date.equals("Select Date")) {
                finalDate = date;
            } else {
                cal.add(Calendar.DAY_OF_MONTH, 1);
                finalDate = sdf.format(cal.getTime());
            }
            if (time != null && !time.isEmpty() && !time.equals("null") && !time.equals("Select Time")) {
                finalTime = time;
            } else {
                finalTime = "11:00 AM";
            }
        }

        cv.put("username", username);
        cv.put("fullname", fullname);
        cv.put("address", address);
        cv.put("contact", contact);
        cv.put("pincode", pincode);
        cv.put("order_date", finalDate);
        cv.put("order_time", finalTime);
        cv.put("total_amount", totalAmount);
        cv.put("service_type", serviceType);
        cv.put("order_status", "Confirmed");

        long result = db.insert(TABLE_ORDERS, null, cv);
        db.close();

        Log.d(TAG, "Order added - Result: " + (result != -1 ? "SUCCESS (ID: " + result + ")" : "FAILED"));

        return result != -1;
    }

    // ==================== GET ORDER DATA ====================

    public ArrayList<String> getOrderData(String username) {
        ArrayList<String> arr = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        try {
            String sql = "SELECT * FROM " + TABLE_ORDERS +
                    " WHERE username = ? ORDER BY order_placed_date DESC";

            Cursor c = db.rawQuery(sql, new String[]{username});

            if (c.moveToFirst()) {
                do {
                    String orderId = c.getString(0);
                    String fullname = c.getString(2);
                    String address = c.getString(3);
                    String contact = c.getString(4);
                    String pincode = c.getString(5);
                    String orderDate = c.getString(6);
                    String orderTime = c.getString(7);
                    String totalAmount = c.getString(8);
                    String serviceType = c.getString(9);
                    String orderStatus = c.getString(10);
                    String placedDate = c.getString(11);

                    String data = orderId + "|" +
                            fullname + "|" +
                            address + "|" +
                            contact + "|" +
                            pincode + "|" +
                            orderDate + "|" +
                            orderTime + "|" +
                            totalAmount + "|" +
                            serviceType + "|" +
                            orderStatus + "|" +
                            placedDate;

                    arr.add(data);
                } while (c.moveToNext());
            }
            c.close();
        } catch (Exception e) {
            Log.e(TAG, "Error in getOrderData: " + e.getMessage());
        } finally {
            db.close();
        }
        return arr;
    }

    // ==================== GET ALL ORDERS (ADMIN) ====================

    public ArrayList<String> getAllOrders() {
        ArrayList<String> arr = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        try {
            String sql = "SELECT * FROM " + TABLE_ORDERS + " ORDER BY order_placed_date DESC";
            Cursor c = db.rawQuery(sql, null);

            if (c.moveToFirst()) {
                do {
                    String orderId = c.getString(0);
                    String username = c.getString(1);
                    String fullname = c.getString(2);
                    String address = c.getString(3);
                    String contact = c.getString(4);
                    String pincode = c.getString(5);
                    String orderDate = c.getString(6);
                    String orderTime = c.getString(7);
                    String totalAmount = c.getString(8);
                    String serviceType = c.getString(9);
                    String orderStatus = c.getString(10);
                    String placedDate = c.getString(11);

                    String data = orderId + "|" +
                            username + "|" +
                            fullname + "|" +
                            address + "|" +
                            contact + "|" +
                            pincode + "|" +
                            orderDate + "|" +
                            orderTime + "|" +
                            totalAmount + "|" +
                            serviceType + "|" +
                            orderStatus + "|" +
                            placedDate;

                    arr.add(data);
                } while (c.moveToNext());
            }
            c.close();
        } catch (Exception e) {
            Log.e(TAG, "Error in getAllOrders: " + e.getMessage());
        } finally {
            db.close();
        }
        return arr;
    }

    // ==================== UPDATE ORDER STATUS ====================

    public boolean updateOrderStatus(int orderId, String newStatus) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("order_status", newStatus);

        int result = db.update(TABLE_ORDERS, cv, "order_id = ?", new String[]{String.valueOf(orderId)});
        db.close();
        return result > 0;
    }

    // ==================== DELETE ORDER ====================

    public boolean deleteOrder(int orderId) {
        SQLiteDatabase db = getWritableDatabase();
        int result = db.delete(TABLE_ORDERS, "order_id = ?", new String[]{String.valueOf(orderId)});
        db.close();
        return result > 0;
    }

    // ==================== FIX MISSING DATES ====================

    public void fixMissingDates() {
        SQLiteDatabase db = getWritableDatabase();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        // Fix medicine orders
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 3);
        String medicineDate = sdf.format(cal.getTime());
        db.execSQL("UPDATE " + TABLE_ORDERS +
                " SET order_date = '" + medicineDate + "', order_time = ''" +
                " WHERE (order_date IS NULL OR order_date = '' OR order_date = 'null' OR order_date = 'Select Date') AND service_type = 'medicine'");

        // Fix lab orders
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 2);
        String labDate = sdf.format(cal.getTime());
        db.execSQL("UPDATE " + TABLE_ORDERS +
                " SET order_date = '" + labDate +
                "' WHERE (order_date IS NULL OR order_date = '' OR order_date = 'null' OR order_date = 'Select Date') AND (service_type = 'lab' OR service_type = 'lab test')");

        // Fix doctor orders
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 1);
        String doctorDate = sdf.format(cal.getTime());
        db.execSQL("UPDATE " + TABLE_ORDERS +
                " SET order_date = '" + doctorDate +
                "' WHERE (order_date IS NULL OR order_date = '' OR order_date = 'null' OR order_date = 'Select Date') AND service_type NOT IN ('medicine', 'lab', 'lab test')");

        db.close();
        Log.d(TAG, "Fixed missing dates in orders");
    }

    // ==================== DEBUG METHODS ====================

    public void debugAllOrders() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT order_id, service_type, fullname, order_date, order_time FROM " + TABLE_ORDERS, null);

        Log.d(TAG, "========== ALL ORDERS IN DATABASE ==========");
        while (c.moveToNext()) {
            Log.d(TAG, "ID: " + c.getInt(0) +
                    ", Service: " + c.getString(1) +
                    ", Name: " + c.getString(2) +
                    ", Date: '" + c.getString(3) + "'" +
                    ", Time: '" + c.getString(4) + "'");
        }
        Log.d(TAG, "===========================================");

        c.close();
        db.close();
    }
}