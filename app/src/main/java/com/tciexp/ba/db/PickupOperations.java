package com.tciexp.ba.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;

import static com.tciexp.ba.db.DBHandler_Delivery.PICKUP_COUNTER_BKG_FLAG;

/**
 * Created by IT_NAVDEEP on 4/29/2017.
 */

public class PickupOperations {
    private static final String TAG = "PickupOperations";

    /******************************     INSERT       *******************************/
    public static void insertPickupDivDetails(Context context, String divName, String divCode,String GDN_FLAG) {
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        try {
            contentValues.put(DBHandler_Delivery.PICKUP_DIV_NAME, divName);
            contentValues.put(DBHandler_Delivery.PICKUP_DIV_VALUE, divCode);
            contentValues.put(PICKUP_COUNTER_BKG_FLAG, GDN_FLAG);
            db.insert(DBHandler_Delivery.TABLE_PICKUP_DIV, null, contentValues);
        } catch (Exception e) {
            Log.e(TAG, "insertPickupDivDetails: ", e);
            e.printStackTrace();
            //Toast.makeText(context, "Error inserting pickup div details", Toast.LENGTH_SHORT).show();
        }
    }

    public static void insertPickupInvoiceDetails(Context context, String dwbNo, String invoiceNo) {
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(DBHandler_Delivery.PICKUP_INVOICE_DWB_NO, dwbNo);
        contentValues.put(DBHandler_Delivery.PICKUP_INVOICE_NO, invoiceNo);

       // Log.d(TAG, "insertPickupInvoiceDetails: ======> " + contentValues.toString());
        try {
            db.insert(DBHandler_Delivery.TABLE_PICKUP_INVOICE, null, contentValues);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Error inserting invoice details", Toast.LENGTH_SHORT).show();
        }
    }

    /*public static void insertPickupInvoiceDetails(Context context, String dwbNo, HashSet<String> invoiceSet) {
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        int invoiceLen = invoiceSet.size();
        for (int i = 0; i < invoiceLen; i++) {
            Iterator<String> iterator = invoiceSet.iterator();
            String invoiceNo = iterator.next();
            contentValues.put(DBHandler_Delivery.PICKUP_INVOICE_DWB_NO, dwbNo);
            contentValues.put(DBHandler_Delivery.PICKUP_INVOICE_NO, invoiceNo);
        }
        try {
            db.insert(DBHandler_Delivery.TABLE_PICKUP_INVOICE, null, contentValues);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Error inserting invoice details", Toast.LENGTH_SHORT).show();
        }
    }*/


    /******************************     RETRIEVE       *******************************/

    public static ArrayList<HashMap<String, String>> retrievePickupInvoiceDetails(Context context) {
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ArrayList<HashMap<String, String>> invoiceList = new ArrayList<>();
        try {
            String retrieveInvoice = "SELECT * FROM " + DBHandler_Delivery.TABLE_PICKUP_INVOICE;
            Cursor cursor = db.rawQuery(retrieveInvoice, null);
            while (cursor.moveToNext()) {
                HashMap<String, String> invoiceDetail = new HashMap<>();
                invoiceDetail.put(DBHandler_Delivery.PICKUP_INVOICE_DWB_NO, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.PICKUP_INVOICE_DWB_NO)));
                invoiceDetail.put(DBHandler_Delivery.PICKUP_INVOICE_NO, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.PICKUP_INVOICE_NO)));
                invoiceList.add(invoiceDetail);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Error retrieving invoice Detils", Toast.LENGTH_SHORT).show();
        }
        return invoiceList;
    }

    public static ArrayList<HashMap<String, String>> retrievePickupDocketInvoiceDetails(Context context, String dwbNo) {
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ArrayList<HashMap<String, String>> invoiceList = new ArrayList<>();
        try {
            //String retrieveInvoice = "SELECT * FROM " + DBHandler_Delivery.TABLE_PICKUP_INVOICE;
            String retrieveInvoice = "SELECT * FROM " + DBHandler_Delivery.TABLE_PICKUP_INVOICE + " WHERE "
                    + DBHandler_Delivery.PICKUP_INVOICE_DWB_NO + "=" + dwbNo;
            Cursor cursor = db.rawQuery(retrieveInvoice, null);
            while (cursor.moveToNext()) {
                HashMap<String, String> invoiceDetail = new HashMap<>();
                invoiceDetail.put(DBHandler_Delivery.PICKUP_INVOICE_DWB_NO, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.PICKUP_INVOICE_DWB_NO)));
                invoiceDetail.put(DBHandler_Delivery.PICKUP_INVOICE_NO, cursor.getString(cursor.getColumnIndex(DBHandler_Delivery.PICKUP_INVOICE_NO)));
                invoiceList.add(invoiceDetail);
            }
        } catch (Exception e) {
            e.printStackTrace();
//            Toast.makeText(context, "Error retrieving invoice Detils", Toast.LENGTH_SHORT).show();
        }
        //Log.d(TAG, "retrievePickupDocketInvoiceDetails:=========> "+ invoiceList.toString());
        return invoiceList;
    }

    public static HashMap<String, String> retrievePickupDivDetails(Context context,String flag) {
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ArrayList<String> divList = new ArrayList<>();
        HashMap<String,String> divData  = new HashMap<>();
        divData.clear();
        try {
            String pickupDivQuery = "SELECT * from " + DBHandler_Delivery.TABLE_PICKUP_DIV + " WHERE "+ PICKUP_COUNTER_BKG_FLAG+" = '"+flag+"' ORDER BY "+  DBHandler_Delivery.PICKUP_DIV_VALUE +" ASC ";
            Cursor pickupDivCurs = db.rawQuery(pickupDivQuery, null);
            while (pickupDivCurs.moveToNext()) {
                String divValue = pickupDivCurs.getString(pickupDivCurs.getColumnIndex(DBHandler_Delivery.PICKUP_DIV_VALUE));
                String divName = pickupDivCurs.getString(pickupDivCurs.getColumnIndex(DBHandler_Delivery.PICKUP_DIV_NAME));
                //divList.add(divValue);
                //divList.add(divValue);
                divData.put(divValue,divName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
        return divData;
    }

    public static HashMap<String, String> retrievePickupDivDetails(Context context) {
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ArrayList<String> divList = new ArrayList<>();
        HashMap<String,String> divData  = new HashMap<>();
        divData.clear();
        try {
            String pickupDivQuery = "SELECT * from " + DBHandler_Delivery.TABLE_PICKUP_DIV  +" ORDER BY "+  DBHandler_Delivery.PICKUP_DIV_VALUE +" ASC ";
            Cursor pickupDivCurs = db.rawQuery(pickupDivQuery, null);
            while (pickupDivCurs.moveToNext()) {
                String divValue = pickupDivCurs.getString(pickupDivCurs.getColumnIndex(DBHandler_Delivery.PICKUP_DIV_VALUE));
                String divName = pickupDivCurs.getString(pickupDivCurs.getColumnIndex(DBHandler_Delivery.PICKUP_DIV_NAME));
                //divList.add(divValue);
                //divList.add(divValue);
                divData.put(divValue,divName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
        return divData;
    }

    /****************************  MBG DIVISION *********************************/

    public static HashMap<String, String> retrievePickupDivDetailsMBG(Context context) {
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ArrayList<String> divList = new ArrayList<>();
        HashMap<String,String> divData  = new HashMap<>();
        divData.clear();
        try {
            String pickupDivQuery = "SELECT * from " + DBHandler_Delivery.TABLE_PICKUP_DIV  +" ORDER BY "+  DBHandler_Delivery.PICKUP_DIV_VALUE +" ASC ";
            Cursor pickupDivCurs = db.rawQuery(pickupDivQuery, null);
            while (pickupDivCurs.moveToNext()) {
                String divValue = pickupDivCurs.getString(pickupDivCurs.getColumnIndex(DBHandler_Delivery.PICKUP_DIV_VALUE));
                String divName = pickupDivCurs.getString(pickupDivCurs.getColumnIndex(DBHandler_Delivery.PICKUP_DIV_NAME));

                // Check if the current divValue is "22" or "24"
                if ("21".equals(divValue) || "22".equals(divValue) || "24".equals(divValue)) {
                    divData.put(divValue, divName);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
        return divData;
    }



    public static HashMap<String, String> retrievePickupDivDetailsECOM(Context context) {
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ArrayList<String> divList = new ArrayList<>();
        HashMap<String,String> divData  = new HashMap<>();
        divData.clear();
        try {
            String pickupDivQuery = "SELECT * from " + DBHandler_Delivery.TABLE_PICKUP_DIV  +" ORDER BY "+  DBHandler_Delivery.PICKUP_DIV_VALUE +" ASC ";
            Cursor pickupDivCurs = db.rawQuery(pickupDivQuery, null);
            while (pickupDivCurs.moveToNext()) {
                String divValue = pickupDivCurs.getString(pickupDivCurs.getColumnIndex(DBHandler_Delivery.PICKUP_DIV_VALUE));
                String divName = pickupDivCurs.getString(pickupDivCurs.getColumnIndex(DBHandler_Delivery.PICKUP_DIV_NAME));

                // Check if the current divValue is "22" or "24"
                if ("23".equals(divValue)) {
                    divData.put(divValue, divName);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
        return divData;
    }

    public static HashMap<String, String> retrievePickupDivDetailsGTA(Context context) {
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ArrayList<String> divList = new ArrayList<>();
        HashMap<String,String> divData  = new HashMap<>();
        divData.clear();
        try {
            String pickupDivQuery = "SELECT * from " + DBHandler_Delivery.TABLE_PICKUP_DIV  +" ORDER BY "+  DBHandler_Delivery.PICKUP_DIV_VALUE +" ASC ";
            Cursor pickupDivCurs = db.rawQuery(pickupDivQuery, null);
            while (pickupDivCurs.moveToNext()) {
                String divValue = pickupDivCurs.getString(pickupDivCurs.getColumnIndex(DBHandler_Delivery.PICKUP_DIV_VALUE));
                String divName = pickupDivCurs.getString(pickupDivCurs.getColumnIndex(DBHandler_Delivery.PICKUP_DIV_NAME));

                // Check if the current divValue is "22" or "24"
                if ("25".equals(divValue)) {
                    divData.put(divValue, divName);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
        return divData;
    }



    /****************************   DELETE *********************************/

    public static void deleteInvoiceDetails() {

    }



}
