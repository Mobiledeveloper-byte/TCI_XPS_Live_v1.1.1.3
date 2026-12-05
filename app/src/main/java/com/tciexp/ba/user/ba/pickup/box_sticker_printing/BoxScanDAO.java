package com.tciexp.ba.user.ba.pickup.box_sticker_printing;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.user.ba.pickup.box_sticker_printing.model.StickerModel;

import java.util.ArrayList;
import java.util.HashMap;

import static com.tciexp.ba.db.DBHandler_Delivery.BOX_SCAN_AUD_DATE;
import static com.tciexp.ba.db.DBHandler_Delivery.BOX_SCAN_CUSTOMER_NAME;
import static com.tciexp.ba.db.DBHandler_Delivery.BOX_SCAN_ID;
import static com.tciexp.ba.db.DBHandler_Delivery.BOX_SCAN_SCAN_FLAG;
import static com.tciexp.ba.db.DBHandler_Delivery.BOX_SCAN_STICKER_NO;
import static com.tciexp.ba.db.DBHandler_Delivery.TABLE_BOX_SCAN_STICKERS;
import static com.tciexp.ba.db.DBHandler_Delivery.TABLE_OUTSCAN_STICKERS;

public class BoxScanDAO {
    private static final String TAG = "BoxScanDAO";

    private DBHandler_Delivery handler;

    private static BoxScanDAO boxScanDAO = null;

    private BoxScanDAO(DBHandler_Delivery handler) {
        this.handler = handler;
    }

    public static synchronized BoxScanDAO getInstance(DBHandler_Delivery handler) {
        if (boxScanDAO == null) {
            boxScanDAO = new BoxScanDAO(handler);
        }
        return boxScanDAO;
    }

    public long insertBoxScannedSticker(String stickerNo, String custName) {
        SQLiteDatabase db = handler.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(BOX_SCAN_STICKER_NO, stickerNo);
        values.put(BOX_SCAN_CUSTOMER_NAME, custName);

        long id = db.insert(TABLE_BOX_SCAN_STICKERS, null, values);

        db.close();
        return id;
    }

    public StickerModel getLastBoxScannedRow(String custName) {
        SQLiteDatabase db = handler.getWritableDatabase();
        String query = "SELECT * FROM " + TABLE_BOX_SCAN_STICKERS +
                " WHERE " + BOX_SCAN_CUSTOMER_NAME + "='" + custName + "'" +
                " ORDER BY " + BOX_SCAN_ID + " DESC LIMIT 1";
        Cursor cursor = db.rawQuery(query, null);

        StickerModel model = new StickerModel();
        try {
            while (cursor.moveToNext()) {
                model.setId(cursor.getString(cursor.getColumnIndex(BOX_SCAN_ID)));
                model.setStickerNo(cursor.getString(cursor.getColumnIndex(BOX_SCAN_STICKER_NO)));
                model.setScanFlag(cursor.getString(cursor.getColumnIndex(BOX_SCAN_SCAN_FLAG)));
                model.setAudDate(cursor.getString(cursor.getColumnIndex(BOX_SCAN_AUD_DATE)));
                model.setCustomerName(cursor.getString(cursor.getColumnIndex(BOX_SCAN_CUSTOMER_NAME)));
            }
        } finally {
            cursor.close();
            db.close();
        }
        return model;
    }

/*    public ArrayList<StickerLocalReportModel> getLocalDbOutscanStickers() {
        Log.d(TAG, "getLocalDbOutscanStickers: =============> ");
        SQLiteDatabase db = handler.getWritableDatabase();
        String query = "SELECT * FROM " + TABLE_BOX_SCAN_STICKERS+ " WHERE LENGTH(" +
                OUTSCAN_STICKER_NO + ")=10";
        Cursor cursor = db.rawQuery(query, null);

        ArrayList<StickerLocalReportModel> outscanStickerLst = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                StickerLocalReportModel model = new StickerLocalReportModel();
                String stickerNo = cursor.getString(cursor.getColumnIndex(OUTSCAN_STICKER_NO));
                String scanFlag = cursor.getString(cursor.getColumnIndex(OUTSCAN_SCAN_FLAG));
                model.setStickerNo(stickerNo);
                model.setStickerFlag(scanFlag);
                outscanStickerLst.add(model);
            }
        } finally {
            cursor.close();
            db.close();
        }
        return outscanStickerLst;
    }

    public ArrayList<StickerLocalReportModel> getLocalDbCustomerOutscanStickers() {
        Log.d(TAG, "getLocalDbOutscanStickers: =============> ");
        SQLiteDatabase db = handler.getWritableDatabase();
        String query = "SELECT * FROM " + TABLE_BOX_SCAN_STICKERS + " WHERE LENGTH(" +
                OUTSCAN_STICKER_NO + ")>10";
        Cursor cursor = db.rawQuery(query, null);

        ArrayList<StickerLocalReportModel> outscanStickerLst = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                StickerLocalReportModel model = new StickerLocalReportModel();
                String stickerNo = cursor.getString(cursor.getColumnIndex(OUTSCAN_STICKER_NO));
                String scanFlag = cursor.getString(cursor.getColumnIndex(OUTSCAN_SCAN_FLAG));
                model.setStickerNo(stickerNo);
                model.setStickerFlag(scanFlag);
                outscanStickerLst.add(model);
            }
        } finally {
            cursor.close();
            db.close();
        }
        return outscanStickerLst;
    }*/

    public ArrayList<HashMap<String, String>> getOutscanStickers() {
        Log.d(TAG, "getAllOutscanStickers: =============> ");
        SQLiteDatabase db = handler.getWritableDatabase();
        String query = "SELECT * FROM " + TABLE_BOX_SCAN_STICKERS;
        Cursor cursor = db.rawQuery(query, null);

        ArrayList<HashMap<String, String>> outscanStickerLst = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                HashMap<String, String> map = new HashMap<>();
                String stickerNo = cursor.getString(cursor.getColumnIndex(BOX_SCAN_STICKER_NO));
                String scanFlag = cursor.getString(cursor.getColumnIndex(BOX_SCAN_SCAN_FLAG));
                map.put("stickerNo", stickerNo);
                map.put("scanFlag", scanFlag);
                outscanStickerLst.add(map);
            }
        } finally {
            cursor.close();
            db.close();
        }
        return outscanStickerLst;
    }

    public ArrayList<String> getCustWiseBoxScannedStickers(String custName) {
        Log.d(TAG, "getAllOutscanStickers: =============> ");
        SQLiteDatabase db = handler.getWritableDatabase();
        String query = "SELECT " + BOX_SCAN_STICKER_NO + " FROM " + TABLE_BOX_SCAN_STICKERS + " WHERE "
                + BOX_SCAN_CUSTOMER_NAME + "='" + custName + "' AND " + BOX_SCAN_SCAN_FLAG + " IS NULL";
        Cursor cursor = db.rawQuery(query, null);

        ArrayList<String> outscanStickerLst = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                String stickerNo = cursor.getString(cursor.getColumnIndex(BOX_SCAN_STICKER_NO));
                outscanStickerLst.add(stickerNo);
            }
        } finally {
            cursor.close();
            db.close();
        }
        return outscanStickerLst;
    }

    public ArrayList<String> getAllBoxScannedStickers() {
        Log.d(TAG, "getAllOutscanStickers: =============> ");
        SQLiteDatabase db = handler.getWritableDatabase();
        String query = "SELECT " + BOX_SCAN_STICKER_NO + " FROM " + TABLE_BOX_SCAN_STICKERS + " WHERE "
                + BOX_SCAN_SCAN_FLAG + " IS NULL";
        Cursor cursor = db.rawQuery(query, null);

        ArrayList<String> outscanStickerLst = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                String stickerNo = cursor.getString(cursor.getColumnIndex(BOX_SCAN_STICKER_NO));
                outscanStickerLst.add(stickerNo);
            }
        } finally {
            cursor.close();
            db.close();
        }
        return outscanStickerLst;
    }

    public void updateOutscanStickers(Context context, ArrayList<String> syncStickers, String custName) {
        Log.d(TAG, "updateOutscanStickers: =============> ");
        SQLiteDatabase db = handler.getWritableDatabase();
        Cursor cursor = null;
        Cursor notScanCursor = null;

        try {
            // UPDATE flag of all OUTSCANNED stickers returned from server of this Vehicle No. - Y
            if (!syncStickers.isEmpty()) {
                for (int i = 0; i < syncStickers.size(); i++) {
                    String yesQuery = "UPDATE " + TABLE_BOX_SCAN_STICKERS + " SET " + BOX_SCAN_SCAN_FLAG + "='Y'" +
                            " WHERE " + BOX_SCAN_CUSTOMER_NAME + "='" + custName + "' AND " +
                            BOX_SCAN_STICKER_NO + "='" + syncStickers.get(i) + "'";
                    Log.d(TAG, "updateOutscanStickers: =======> " + yesQuery);
                    cursor = db.rawQuery(yesQuery, null);
                    cursor.moveToFirst();
                }
            }

            // UPDATE flag of other stickers of this Vehicle No. - N
            String noQuery = "UPDATE " + TABLE_OUTSCAN_STICKERS + " SET " + BOX_SCAN_SCAN_FLAG + "='N'" +
                    " WHERE " + BOX_SCAN_CUSTOMER_NAME + "='" + custName + "' AND " + BOX_SCAN_SCAN_FLAG + " IS NULL";
            Log.d(TAG, "updateOutscanStickers: =======> " + noQuery);
            notScanCursor = db.rawQuery(noQuery, null);
            notScanCursor.moveToFirst();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null)
                cursor.close();
            if (notScanCursor != null)
                notScanCursor.close();
            db.close();
        }
    }

    public long deleteOutscanSticker(String custName, String stickerNo, String audDate) {
        long id = 1;
        SQLiteDatabase db = handler.getWritableDatabase();
        String sql = "DELETE FROM " + TABLE_BOX_SCAN_STICKERS + " WHERE " +
                BOX_SCAN_CUSTOMER_NAME + "='" + custName + "' AND " +
                BOX_SCAN_STICKER_NO + "='" + stickerNo + "' AND (" +
                BOX_SCAN_SCAN_FLAG + "='N' OR " +
                BOX_SCAN_SCAN_FLAG + " IS NULL)";
        ;
        try {
            db.execSQL(sql);
        } catch (SQLException e) {
            e.printStackTrace();
            // If an error occured while executing query..return 0
            id = 0;
        }
        db.close();
        return id;
    }

    // If we book docket now, we Will keep docket for one more Day (Today + Tommorrow)
    // Delete data older than (sysdate - 1)
    public long deleteAllOutscanSticker() {
        long id = 1;
        SQLiteDatabase db = handler.getWritableDatabase();
        String sql = "DELETE FROM " + TABLE_BOX_SCAN_STICKERS +" WHERE " + BOX_SCAN_AUD_DATE +
                " <= date('now','-2 day')";
        try {
            db.execSQL(sql);
        } catch (SQLException e) {
            e.printStackTrace();
            // If an error occured while executing query..return 0
            id = 0;
        }
        db.close();
        return id;
    }

    public int countUnscannedSticker(String custName, String stickerNo) {
        SQLiteDatabase db = handler.getWritableDatabase();
        String query = "SELECT COUNT(*) count FROM " + TABLE_BOX_SCAN_STICKERS + " WHERE " +
                BOX_SCAN_CUSTOMER_NAME + "='" + custName + "' AND " +
                BOX_SCAN_STICKER_NO + "='" + stickerNo + "' AND (" +
                BOX_SCAN_SCAN_FLAG + "='N' OR " +
                BOX_SCAN_SCAN_FLAG + " IS NULL)"
                ;
        Cursor cursor = db.rawQuery(query, null);
        int totalScannedStickers = 0;

        try {
            while (cursor.moveToNext()) {
                totalScannedStickers = cursor.getInt(cursor.getColumnIndex("count"));
            }
        } finally {
            cursor.close();
            db.close();
        }
        return totalScannedStickers;
    }

    public int countBoxScanSticker(String custName, String audDate) {
        SQLiteDatabase db = handler.getWritableDatabase();
        String query = "SELECT COUNT(*) count FROM " + TABLE_BOX_SCAN_STICKERS + " WHERE "
                + BOX_SCAN_CUSTOMER_NAME + "='" + custName + "' AND " + BOX_SCAN_SCAN_FLAG + " IS NULL";
        Cursor cursor = db.rawQuery(query, null);
        int totalScannedStickers = 0;

        try {
            while (cursor.moveToNext()) {
                totalScannedStickers = cursor.getInt(cursor.getColumnIndex("count"));
            }
        } finally {
            cursor.close();
            db.close();
        }
        return totalScannedStickers;
    }

    public int countAllBoxScanSticker() {
        SQLiteDatabase db = handler.getWritableDatabase();
        String query = "SELECT COUNT(*) count FROM " + TABLE_BOX_SCAN_STICKERS + " WHERE "
                + BOX_SCAN_SCAN_FLAG + " IS NULL";
        Cursor cursor = db.rawQuery(query, null);
        int totalScannedStickers = 0;

        try {
            while (cursor.moveToNext()) {
                totalScannedStickers = cursor.getInt(cursor.getColumnIndex("count"));
            }
        } finally {
            cursor.close();
            db.close();
        }
        return totalScannedStickers;
    }
}
