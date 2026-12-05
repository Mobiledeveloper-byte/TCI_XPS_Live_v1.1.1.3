package com.tciexp.ba.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 6/15/2017.
 */

public class GpsSyncOperations {
    private static final String TAG = "PickupOperations";

    public static long insertLocation(Context context, String ba_code, String imei, String lat, String lon, String address) {
        long id = 0;
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        try {
            contentValues.put(DBHandler_Delivery.LOC_BA_CODE, ba_code);
            contentValues.put(DBHandler_Delivery.LOC_IMEI_NUMBER, imei);
            contentValues.put(DBHandler_Delivery.LOC_LATITUDE, lat);
            contentValues.put(DBHandler_Delivery.LOC_LONGITUDE, lon);
            contentValues.put(DBHandler_Delivery.LOC_ADDRESS, address);
            id = db.insert(DBHandler_Delivery.TABLE_USER_LOCATION, null, contentValues);
            db.close();
        } catch (Exception e) {
            Log.e(TAG, "insertPickupDivDetails: ", e);
            e.printStackTrace();
            Toast.makeText(context, "An Error occured while Gps Operation(I)", Toast.LENGTH_SHORT).show();
        }
        return id;
    }

    public static ArrayList<HashMap<String, String>> retrieveLocationsToSync(Context context) {
        //ArrayList<?> locationsRecord = new ArrayList<>();
        Cursor cursor = null;
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ArrayList<HashMap<String, String>> locationsList = new ArrayList<>();
        try {
            //String retrieveInvoice = "SELECT * FROM " + DBHandler_Delivery.TABLE_USER_LOCATION;
            String retrieveInvoice = "SELECT * FROM " + DBHandler_Delivery.TABLE_USER_LOCATION + " WHERE " + DBHandler_Delivery.LOC_IS_SYNCED + "='N' AND " +
                    DBHandler_Delivery.LOC_CURR_DATE + " ORDER BY " + DBHandler_Delivery.LOC_CURR_DATE + " DESC";
            cursor = db.rawQuery(retrieveInvoice, null);
            while (cursor.moveToNext()) {
                HashMap<String, String> locDetail = new HashMap<>();
                locDetail.put(DBHandler_Delivery.KEY_ID, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.KEY_ID)));
                locDetail.put(DBHandler_Delivery.LOC_BA_CODE, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_BA_CODE)));
                locDetail.put(DBHandler_Delivery.LOC_IMEI_NUMBER, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_IMEI_NUMBER)));
                locDetail.put(DBHandler_Delivery.LOC_LATITUDE, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_LATITUDE)));
                locDetail.put(DBHandler_Delivery.LOC_LONGITUDE, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_LONGITUDE)));
                locDetail.put(DBHandler_Delivery.LOC_ADDRESS, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_ADDRESS)));
                locDetail.put(DBHandler_Delivery.LOC_CURR_DATE, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_CURR_DATE)));
                locDetail.put(DBHandler_Delivery.LOC_IS_SYNCED, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_IS_SYNCED)));
                locationsList.add(locDetail);
            }
        } catch (Exception e) {
            Log.e(TAG, "retrieveLocationsToSync:================> ", e);
            Toast.makeText(context, "An Error occurred while Gps Operation(R)", Toast.LENGTH_SHORT).show();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        //Log.d(TAG, "retrieveLocationsToSync:=========> " + locationsList.toString());
        return locationsList;
    }

    public static ArrayList<HashMap<String, String>> retrieveAllLocations(Context context) {
        //ArrayList<?> locationsRecord = new ArrayList<>();
        Cursor cursor = null;
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ArrayList<HashMap<String, String>> locationsList = new ArrayList<>();
        try {
            String retrieveInvoice = "SELECT * FROM " + DBHandler_Delivery.TABLE_USER_LOCATION;
//            String retrieveInvoice = "SELECT * FROM " + DBHandler_Delivery.TABLE_USER_LOCATION + " WHERE "+DBHandler_Delivery.LOC_IS_SYNCED + "='N' AND "+
//                    DBHandler_Delivery.LOC_CURR_DATE +" ORDER BY " + DBHandler_Delivery.LOC_CURR_DATE +" DESC";
            cursor = db.rawQuery(retrieveInvoice, null);
            while (cursor.moveToNext()) {
                HashMap<String, String> locDetail = new HashMap<>();
                locDetail.put(DBHandler_Delivery.KEY_ID, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.KEY_ID)));
                locDetail.put(DBHandler_Delivery.LOC_BA_CODE, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_BA_CODE)));
                locDetail.put(DBHandler_Delivery.LOC_IMEI_NUMBER, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_IMEI_NUMBER)));
                locDetail.put(DBHandler_Delivery.LOC_LATITUDE, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_LATITUDE)));
                locDetail.put(DBHandler_Delivery.LOC_LONGITUDE, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_LONGITUDE)));
                locDetail.put(DBHandler_Delivery.LOC_ADDRESS, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_ADDRESS)));
                locDetail.put(DBHandler_Delivery.LOC_CURR_DATE, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_CURR_DATE)));
                locDetail.put(DBHandler_Delivery.LOC_IS_SYNCED, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.LOC_IS_SYNCED)));
                locationsList.add(locDetail);
            }
        } catch (Exception e) {
            Log.e(TAG, "retrieveLocationsToSync:================> ", e);
            Toast.makeText(context, "An Error occured while Syncing", Toast.LENGTH_SHORT).show();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        //Log.d(TAG, "retrieveLocationsToSync:=========> " + locationsList.toString());
        return locationsList;
    }

    public static int updateUserLocationSyncedRecord(Context context, String id) {
        int updateId = -2;
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        String table = DBHandler_Delivery.TABLE_USER_LOCATION;
        ContentValues cv = new ContentValues();
        cv.put(DBHandler_Delivery.LOC_IS_SYNCED, "Y");

        try {
            updateId = db.update(table, cv, DBHandler_Delivery.KEY_ID + "=" + id, null);
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return updateId;
    }

    public static void deleteUserLocationRecord(Context context) {
        // Delete records if one month old
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        String table = DBHandler_Delivery.TABLE_USER_LOCATION;
        // DELETE * from user_location WHERE curr_date < date('now', '-30 day');
       //
        String deleteOldRecords = "DELETE FROM " + table + " WHERE " + DBHandler_Delivery.LOC_CURR_DATE + "<" + "date('now', '-30 days')";
        try {
            db.execSQL(deleteOldRecords);
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}