package com.tciexp.ba.tab.pager;


import java.util.ArrayList;
import java.util.List;

import com.tciexp.ba.db.Contact;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DBHandler_Cl extends SQLiteOpenHelper implements CRUDOperations {
    Context context;
    // Database Version
    private static final int DATABASE_VERSION = 14;

    // Database Name
    private static final String DATABASE_NAME = "XPS";

    // Table name
    public static final String TABLE_DECODE = "DecodeXP";

    // Table Columns names
    public static final String KEY_ID = "id";
    private static final String KEY_FIRST_DECODE = "decode";
    private static final String KEY_LAST_DESCRIPTION = "desc";
    private static final String KEY_PHOTO_YESNO = "photo_yes_no";

    // GetAllCustomers_NAME_MOBILE
    private static final String cust_CodeTable = "cust_Table";
    private static final String cust_Code = "custcode";
    private static final String cust_Name = "custName";
    private static final String cust_Flag = "custflag";
    private static final String cust_tbb_Flag = "tbbFlag";
    private static final String cust_cnor_mobile = "cnor_mob";
    private static final String cust_show_dwb = "show_dwb";
    private static final String cust_supplier_flag = "supplier_code";
    private static final String cust_counter_flag = "counter_bkg_flag";
    private static final String cust_address = "cust_address";
    private static final String cust_cft_rate = "cft_rate";
    private static final String cust_cft_compulsory = "cft_compulsory";
    private static final String cust_cft_default_rate = "cft_default_rate";
    private static final String Cust_location_flag = "cust_location";
    private static final String Cust_contract_date = "contract_date";
    private static final String Cust_location_locDays = "location_locDays";
    private static final String Cust_national_custFlag = "national_custFlag";
    private static final String Cust_name_editFlag = "name_editFlag";
    private static final String MBG_bkgFlag = "mbg_bkgFlag";
    private static final String Sundry_bkgFlag = "sndry_bkgFlag";

    /**
     * @param context
     */
    public DBHandler_Cl(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);

    }

    /**
     * @see android.database.sqlite.SQLiteOpenHelper#onCreate(android.database.sqlite.SQLiteDatabase)
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_DECODE + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_FIRST_DECODE + " TEXT, "
                + KEY_LAST_DESCRIPTION + " TEXT, " + KEY_PHOTO_YESNO + " TEXT " +  ")";

        /*--------------------------------------New column(Cust_name_editFlag) add in cust_CodeTable---------------------------(Date 25jan-24)-------*/


        String CREATE_Cust_TABLE = "CREATE TABLE " + cust_CodeTable + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + cust_Code + " TEXT," + cust_Name + " TEXT,"
                + cust_cnor_mobile + " TEXT," + cust_show_dwb + " TEXT," + cust_supplier_flag + " TEXT,"
                + cust_tbb_Flag + " TEXT," + cust_Flag + " TEXT, " +  cust_counter_flag + " TEXT, " + cust_address +" TEXT, " + cust_cft_rate + " TEXT, "
                + cust_cft_compulsory +" TEXT, " + cust_cft_default_rate +  " TEXT, "+ Cust_location_flag +  " TEXT, "+ Cust_contract_date +  " TEXT, "
                + Cust_location_locDays +  " TEXT, "+  Cust_national_custFlag +  " TEXT, "
                + Cust_name_editFlag + " TEXT, "
                + MBG_bkgFlag + " TEXT, "
                + Sundry_bkgFlag + " TEXT" + ")";

        db.execSQL(CREATE_TABLE);
        db.execSQL(CREATE_Cust_TABLE);
    }

    /*----------------------------------------------------------------------------------------------*/

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // TODO Auto-generated method stub
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DECODE);
        db.execSQL("DROP TABLE IF EXISTS " + cust_CodeTable);
        onCreate(db);
    }

    @Override
    public void addNameVO(NameVO name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_FIRST_DECODE, name.getLastName()); // First Name
        values.put(KEY_LAST_DESCRIPTION, name.getFirstName()); // Last Name
        values.put(KEY_PHOTO_YESNO, name.getPHOTO_YES_NO());    // Photo capture yes or not
        // Inserting Row
        db.insert(TABLE_DECODE, null, values);
        // Closing database connection
        db.close();
        //db.getPath();
        //exportDB();
        //Log.e("DEcode", values.toString());
    }

    /**
     * Getting single name
     *

     * <p>
     * Will read single nameVO row.
     * It accepts id as parameter and will return the matched row from the database.
     */
    @Override
    public NameVO getNameVO(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DECODE, new String[]
                        {
                                KEY_ID,
                                KEY_FIRST_DECODE, KEY_LAST_DESCRIPTION}, KEY_ID + "=?",
                new String[]
                        {
                                String.valueOf(id)
                        }, null, null, null, null);
        if (cursor != null)
            cursor.moveToFirst();
        NameVO nameVO = new NameVO(Integer.parseInt(cursor.getString(0)),
                cursor.getString(1), cursor.getString(2),cursor.getString(3));
        // return nameVO
        Log.d("IDNAME", nameVO.toString());
        return nameVO;
    }

    public void addCustCode(String custcode, String flag, String tbbFlag, String custName,
                            String cnorMob, String showDwbFlag, String custSupplierFlag,String custCounterBkgFlag,String custAddress,
                            String custCftRate,String custCftCompulsory,String custCftDefaultRate,String cust_location,String contract_date,String location_locDays,String national_cust_flag,
                            String name_editFlag, String mbg_bkgFlag, String Sundry_flag) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues custvalues = new ContentValues();
        custvalues.put(cust_Code, custcode);
        custvalues.put(cust_Flag, flag);
        custvalues.put(cust_tbb_Flag, tbbFlag);
        custvalues.put(cust_Name, custName);
        custvalues.put(cust_cnor_mobile, cnorMob);
        custvalues.put(cust_show_dwb, showDwbFlag);
        custvalues.put(cust_supplier_flag, custSupplierFlag);
        custvalues.put(cust_counter_flag, custCounterBkgFlag);
        custvalues.put(cust_address, custAddress);
        custvalues.put(cust_cft_rate, custCftRate);
        custvalues.put(cust_cft_compulsory, custCftCompulsory);
        custvalues.put(cust_cft_default_rate, custCftDefaultRate);
        custvalues.put(Cust_location_flag, cust_location);
        custvalues.put(Cust_contract_date, contract_date);
        custvalues.put(Cust_location_locDays, location_locDays);
        custvalues.put(Cust_national_custFlag, national_cust_flag);
        custvalues.put(Cust_name_editFlag, name_editFlag);
        custvalues.put(MBG_bkgFlag, mbg_bkgFlag);
        custvalues.put(Sundry_bkgFlag, Sundry_flag);
        db.insert(cust_CodeTable, null, custvalues);
        db.close();
        Log.e("CustCode=>",custvalues.toString());
    }

    public Cust_Code_ID getCode_ID(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(cust_CodeTable, new String[]
                        {KEY_ID, cust_Code}, KEY_ID + "=?",
                new String[]
                        {
                                String.valueOf(id)
                        }, null, null, null, null);
        if (cursor != null)
            cursor.moveToFirst();
        Cust_Code_ID custnameVO = new Cust_Code_ID(Integer.parseInt(cursor.getString(0)),
                cursor.getString(1));
        // return nameVO
        Log.d("CustID", custnameVO.toString());
        return custnameVO;
    }

    public List<NameVO> getAllNameVO1() {

        List<NameVO> nameVoList = new ArrayList<NameVO>();
        // Select All Query
        String selectQuery = "SELECT  KEY_ID,KEY_FIRST_DC,KEY_LAST_DWB FROM" + TABLE_DECODE;
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                NameVO nameVO = new NameVO();
                nameVO.setId(Integer.parseInt(cursor.getString(0)));
                nameVO.setFirstName(cursor.getString(1));
                nameVO.setLastName(cursor.getString(2));
                // Adding NameVO to list
                nameVoList.add(nameVO);
                Log.e("LOG", nameVoList.toString());
            } while (cursor.moveToNext());
        } else
            Log.d("Decode{}", "no cusrsure");
        // return NameVO list
        return nameVoList;
    }


    public List<NameVO> getAllNameVOdwb() {
        List<NameVO> nameVoList = new ArrayList<NameVO>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_DECODE;
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                NameVO nameVO = new NameVO();
                nameVO.setId(Integer.parseInt(cursor.getString(0)));
                nameVO.setFirstName(cursor.getString(1));
                nameVO.setLastName(cursor.getString(2));
                nameVO.setPHOTO_YES_NO(cursor.getString(3));
                // Adding NameVO to list
                nameVoList.add(nameVO);
            } while (cursor.moveToNext());
            Log.d("Decode{}", nameVoList.toString());
        } else
            Log.d("Decode{}", "no cusrsure");
        // return NameVO list
        return nameVoList;
    }

    public List<String> getAllCustCode(String getDataType) {
        List<String> nameVoList = new ArrayList<String>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + cust_CodeTable +" WHERE " + cust_counter_flag +" ='"+ getDataType +"'" ;
        //String selectQuery = "SELECT  * FROM " + cust_CodeTable;
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                Cust_Code_ID namecustcode = new Cust_Code_ID();
                namecustcode.setId(Integer.parseInt(cursor.getString(0)));
                namecustcode.setCustCode(cursor.getString(1));
                // Adding NameVO to list
                nameVoList.add(cursor.getString(1));

            } while (cursor.moveToNext());
            //Log.d("Cust_Code_ID{}", nameVoList.toString());
        } else
            Log.d("Cust_Code_ID{}", "no cusrsure");
        // return NameVO list
        return nameVoList;
    }

    public List<Cust_Code_ID> getAllCustomers(String getDataType) {
        List<Cust_Code_ID> custList = new ArrayList<>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + cust_CodeTable +" WHERE " + cust_counter_flag +" ='"+ getDataType +"'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                Cust_Code_ID namecustcode = new Cust_Code_ID();
                namecustcode.setId(Integer.parseInt(cursor.getString(0)));
                namecustcode.setCustCode(cursor.getString(1));
                namecustcode.setCustName(cursor.getString(cursor.getColumnIndex(cust_Name)));
                namecustcode.setCustTbbFlag(cursor.getString(cursor.getColumnIndex(cust_tbb_Flag)));
                namecustcode.setCnorMobile(cursor.getString(cursor.getColumnIndex(cust_cnor_mobile)));
                namecustcode.setShowDwbFlag(cursor.getString(cursor.getColumnIndex(cust_show_dwb)));
                namecustcode.setSupplierFlag(cursor.getString(cursor.getColumnIndex(cust_supplier_flag)));
                namecustcode.setCustAddress(cursor.getString(cursor.getColumnIndex(cust_address)));
                custList.add(namecustcode);
            } while (cursor.moveToNext());
            //Log.d("custList{}", custList.toString());
        } else
            Log.d("custList{}", "no custList");
        // return NameVO list
        return custList;
    }

    public String getCustFlag(String CustCode,String getDataType) {
        String selectQuery = "SELECT * FROM " + cust_CodeTable + " WHERE " + cust_Code + "='" + CustCode + "'" + " AND " +  cust_counter_flag +" ='"+ getDataType +"'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            String custFlag = cursor.getString(cursor.getColumnIndexOrThrow(cust_Flag));
            return custFlag;
        }
        return "";
    }

    public String getSupplierFlag(String CustCode,String getDataType) {
        String selectQuery = "SELECT * FROM " + cust_CodeTable + " WHERE " + cust_Code + "='" + CustCode + "'" + " AND " +  cust_counter_flag +" ='"+ getDataType +"'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            String custFlag = cursor.getString(cursor.getColumnIndexOrThrow(cust_supplier_flag));
            return custFlag;
        }
        return "";
    }

    // new change
//    public String getSupplierVisibleFlag(String CustCode, String getDataType){
//        String selectQuery = "SELECT * FROM " + cust_CodeTable + " WHERE " + cust_Code + "='" + CustCode + "'" + " AND " +  Cust_name_editFlag +" ='"+ getDataType +"'";
//        SQLiteDatabase db = this.getWritableDatabase();
//        Cursor cursor = db.rawQuery(selectQuery,null);
//        if (cursor.moveToFirst()){
//            String supplierVisible = cursor.getString(cursor.getColumnIndexOrThrow(Cust_name_editFlag));
//            return supplierVisible;
//        }
//        return "";
//    }


    public String getSupplierVisibleFlag(String custCode) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {Cust_name_editFlag};
        String selection = cust_Code + " = ?";
        String[] selectionArgs = {custCode};

        Cursor cursor = db.query(cust_CodeTable, columns, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            String supplierVisible = cursor.getString(cursor.getColumnIndexOrThrow(Cust_name_editFlag));
            cursor.close();
            return supplierVisible;
        }

        cursor.close();
        return "";
    }


    public String getMBGBkgFlag(String custCode) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {MBG_bkgFlag};
        String selection = cust_Code + " = ?";
        String[] selectionArgs = {custCode};

        Cursor cursor = db.query(cust_CodeTable, columns, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            String supplierVisible = cursor.getString(cursor.getColumnIndexOrThrow(MBG_bkgFlag));
            cursor.close();
            return supplierVisible;
        }

        cursor.close();
        return "";
    }


    public String getSundryBkgFlag(String custCode) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {Sundry_bkgFlag};
        String selection = cust_Code + " = ?";
        String[] selectionArgs = {custCode};

        Cursor cursor = db.query(cust_CodeTable, columns, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            String supplierVisible = cursor.getString(cursor.getColumnIndexOrThrow(Sundry_bkgFlag));
            cursor.close();
            return supplierVisible;
        }

        cursor.close();
        return "";
    }


    public String getCustTbbFlag(String CustCode,String counterBkgFlag) {
        String selectQuery = "SELECT * FROM " + cust_CodeTable + " WHERE " + cust_Code + "='" + CustCode + "'" + " AND " +  cust_counter_flag +" ='"+ counterBkgFlag +"'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            String custFlag = cursor.getString(cursor.getColumnIndexOrThrow(cust_tbb_Flag));
            return custFlag;
        }
        return "";
    }

    public String getCustGtaFlag(String CustCode,String counterBkgFlag) {
        String selectQuery = "SELECT * FROM " + cust_CodeTable + " WHERE " + cust_Code + "='" + CustCode + "'"+ " AND " +  cust_counter_flag +" ='"+ counterBkgFlag +"'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            String custFlag = cursor.getString(cursor.getColumnIndexOrThrow(cust_Flag));
            return custFlag;
        }
        return "";
    }

    public String getCnorMobile(String CustCode,String counterBkgFlag) {
        String selectQuery = "SELECT * FROM " + cust_CodeTable + " WHERE " + cust_Code + "='" + CustCode + "'" + " AND " +  cust_counter_flag +" ='"+ counterBkgFlag +"'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            String cnorMob = cursor.getString(cursor.getColumnIndexOrThrow(cust_cnor_mobile));
            return cnorMob;
        }
        return "";
    }

    public String getDwbNoShowFlag(String CustCode,String counterBkgFlag) {
        String selectQuery = "SELECT * FROM " + cust_CodeTable + " WHERE " + cust_Code + "='" + CustCode + "'" + " AND " +  cust_counter_flag +" ='"+ counterBkgFlag +"'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            String showDwbFlag = cursor.getString(cursor.getColumnIndexOrThrow(cust_show_dwb));
            return showDwbFlag;
        }
        return "";
    }

    public String getCustName(String CustCode,String counterBkgFlag) {
        String selectQuery = "SELECT * FROM " + cust_CodeTable + " WHERE " + cust_Code + "='" + CustCode + "'" + " AND " +  cust_counter_flag +" ='"+ counterBkgFlag +"'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            String custFlag = cursor.getString(cursor.getColumnIndexOrThrow(cust_Name));
            return custFlag;
        }
        return "";
    }

    public String getCustCftRate(String CustCode,String counterBkgFlag) {
        String selectQuery = "SELECT * FROM " + cust_CodeTable + " WHERE " + cust_Code + "='" + CustCode + "'" + " AND " +  cust_counter_flag +" ='"+ counterBkgFlag +"'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            String custcftrate = cursor.getString(cursor.getColumnIndexOrThrow(cust_cft_rate));
            String custcftcompulsory = cursor.getString(cursor.getColumnIndexOrThrow(cust_cft_compulsory));
            String custcftdefault= cursor.getString(cursor.getColumnIndexOrThrow(cust_cft_default_rate));
            String allData =custcftrate+":"+custcftcompulsory+":"+custcftdefault;
            return allData;
        }
        return "";
    }
    public String getCustLocationFlag(String CustCode) {
        String selectQuery = "SELECT "+ Cust_location_flag +","+ Cust_contract_date +","+ Cust_location_locDays +","+ Cust_national_custFlag  +" FROM " + cust_CodeTable + " WHERE " + cust_Code + "='" + CustCode + "'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            String custLocation = cursor.getString(cursor.getColumnIndexOrThrow(Cust_location_flag));
            String custContractDate = cursor.getString(cursor.getColumnIndexOrThrow(Cust_contract_date));
            String custLocationLocDays = cursor.getString(cursor.getColumnIndexOrThrow(Cust_location_locDays));
            String custNational_custFlag = cursor.getString(cursor.getColumnIndexOrThrow(Cust_national_custFlag));
            String allData =custLocation+"/"+custContractDate+"/"+custLocationLocDays+"/"+custNational_custFlag;
            return allData;
        }
        db.close();
        return "";
    }

    public String updateCustLocationFlag(String CustCode) {//PAID:N,FOD:N,TBB:Y
        String updateQuery = "UPDATE "+ cust_CodeTable +" SET " +Cust_location_flag +" ='PAID:Y,FOD:Y,TBB:Y,BOD:Y' WHERE "+ cust_Code + "='" + CustCode + "' AND "+ Cust_national_custFlag + "='N'";
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL(updateQuery);
        db.close();
        db.close();
        return "";
    }
    /**
     * Getting names Count
     *
     * <p>
     * Will return total number of NameVOs in SQLite database.
     */

    public void addDWB(Contact contact) {
        // TODO Auto-generated method stub

    }

    @Override
    public int getNameVOCount() {
        String countQuery = "SELECT  * FROM " + TABLE_DECODE;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        cursor.close();
        // return count
        return cursor.getCount();
    }

    /**
     * Updating single entry
     *
     * <p>
     * Will update single nameVO in database.
     * This method accepts NameVo class object as parameter.
     */
    @Override
    public int updateNameVO(NameVO name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_FIRST_DECODE, name.getFirstName());
        values.put(KEY_LAST_DESCRIPTION, name.getLastName());
        // updating row
        return db.update(TABLE_DECODE, values, KEY_ID + " = ?",
                new String[]
                        {
                                String.valueOf(name.getId())
                        });
    }

    /**
     * Deleting single entry
     *
     * <p>
     * Will delete single nameVO from database.
     */
    @Override
    public void deleteNameVO(NameVO name) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_DECODE, KEY_ID + " = ?",
                new String[]{String.valueOf(name.getId())});
        db.close();
    }

    @Override
    public void deleteAllNames() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_DECODE, null, null);
        db.close();
    }

    public void deleteAllCustCode(String flag) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(cust_CodeTable, cust_counter_flag + " = ?",
                new String[]{flag});
        db.close();
    }



    @Override
    public List<NameVO> getAllNameVO() {
        // TODO Auto-generated method stub
        return null;
    }


}

