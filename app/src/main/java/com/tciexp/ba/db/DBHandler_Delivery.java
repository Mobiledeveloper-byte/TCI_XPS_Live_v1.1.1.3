package com.tciexp.ba.db;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import com.tciexp.ba.commons.App;
import com.tciexp.ba.model.Pincode;
import com.tciexp.ba.room.pickup.entry.DivisionJava;
import com.tciexp.ba.user.ba.model.GenericNameCode;
import com.tciexp.ba.user.ba.pickup.model.BkgSlipDwbListModel;
import com.tciexp.ba.user.ba.pickup.model.PrintDocketDetailsListModel;
import com.tciexp.ba.user.ba.pickup.model.PrintSoftStickersListModel;
import com.tciexp.ba.name_id.dcdwb_class_activity1;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;
import android.util.Log;
import android.widget.Toast;

import com.tciexp.ba.entity.BA_Entity;
import com.tciexp.ba.entity.Decode_Activity;
import com.tciexp.ba.entity.dc_dwb_Class;
import com.tciexp.ba.user.ba.sticker_scanning.model.StickerDetailsModel;
import com.tciexp.ba.user.ba.sticker_scanning.model.StickerLocalReportModel;
import com.tciexp.ba.util.Util;

public class DBHandler_Delivery extends SQLiteOpenHelper implements dcdwb_class_activity1 {
    private static final int DATABASE_VERSION = 29;
    private final String TAG = "DBHandler_Delivery";
    // Database Name
    private static final String DATABASE_NAME = "XPSDb";
    private static DBHandler_Delivery sInstance;

/*    public static final String DWB_Detail = "DWB";
    public static final String TABLE_DECODE = "DecodeXP";*/

    // Upload docket image
    public static final String WITHOUT_INT_DOCKET = "INT_DOCKET";
    public static final String KEY_ID = "id";
    public static final String INT_DOCKET_DETAILS = "docket_details";
    public static final String INT_DOCKET_IMAGE = "docket_image";

    // Table name DC No
    public static final String TABLE_NAME = "DC_DWB";
    public static final String KEY_FIRST_DC = "dcno";
    public static final String KEY_LAST_DWB = "dwbno";
    public static final String MR_NO = "mrno";
    public static final String MR_DT = "mrdt";
    public static final String MR_AMOUNT = "mramt";
    public static final String COMM_AMT = "commt";
    public static final String DWB_BOOKING_BASIS = "bookingbasis";
    public static final String ACTUAL_WEIGHT = "actwt";
    public static final String CHARGED_WEIGHT = "chrwt";
    public static final String TOT_PKGS = "totpkg";
    public static final String TOT_FREIGHT = "totfrt";
    public static final String COD_YN = "codyes";
    public static final String COD_AMT = "codamt";

    public static final String CUST_CODE = "cust_code";
    public static final String CUST_MOBILE = "cust_mobile";
    private static final String KEY_FIRST_DECODE = "decode";
    private static final String KEY_LAST_DESCRIPTION = "desc";
    private static final String KEY_OTP_DEL_VERIFY = "OTP";
    private static final String KEY_CNEEMOBILE_VALUE = "cnee_mobile";
    private static final String KEY_FEEDBACK_VALUE = "feedback";
    private static final String KEY_DC_DATE_VALUE = "dc_date";
    private static final String KEY_ID_PROOF_FLAG = "id_proof_flag";
    private static final String KEY_POD_IMG_FLAG = "pod_proof_flag";
    private static final String KEY_Wheel_Type_FLAG = "Wheel_flag";

    // DECODE table
    public static final String DECODE_TABLE = "decodetable";
    public static final String Decode_Code = "decodecode";
    //public static final String Description_Data="decription_data";
    public static final String D_ID = "d_id";

    // DELIVERY : BA transactions (Delivery)
    private static final String BA_TABLE = "BA_Transaction";
    public static final String EMP_ID = "id";
    public static final String EMP_NAME = "name";
    public static final String EMP_AGE = "age";
    public static final String Dwb_no = "dwb_no";
    public static final String Tot_pkgs = "tot_pkgs";
    public static final String Weight = "weight";
    public static final String Basis = "basis";
    public static final String Tot_frt = "tot_frt";
    public static final String Exception_code = "exception_code";
    public static final String Remarks = "remarks";
    public static final String Dly_status = "dly_status";
    public static final String Short_pkt = "short_pkt";
    public static final String Damage_amt = "damage_amt";
    public static final String Dlvd_to = "dlvd_to";
    public static final String Mobile_no = "mobile_no";
    public static final String Tot_cod_collect = "tot_cod_collect";
    public static final String Tot_pod_colect = "tot_pod_colect";
    public static final String Cod_amt = "cod_amt";
    public static final String Fod_amt = "fod_amt";
    public static final String Recv_amt = "recv_amt";
    public static final String PILFERAGE_AMT = "pILFERAGE_AMT";
    public static final String Imagename = "image";
    public static final String File_name = "file_name";
    public static final String Brn = "brn";
    public static final String EMP_PHOTO = "photo";

    public static final String DELIVERY_LOC_IMEI = "imei";
    public static final String DELIVERY_LOC_LAT = "loc_lat";
    public static final String DELIVERY_LOC_LON = "loc_lon";
    public static final String DELIVERY_LOC_ADDRESS = "address";
    public static final String DELIVERY_LOC_DATE = "loc_date";

    // Pickup Docket
    private static final String PICKUP_DOCKET = "pickup_docket";
    public static final String dwb_code = "dwb_number";
    public static final String div_code = "divcode";
    public static final String cust_code = "custCode";

    // TABLE pickup_goods / pickup_booking
    public static final String TABLE_PICKUP_GOODS = "pickup_goods";
    public static final String TABLE_PICKUP_BOOKING = "pickup_bookings";

    public static final String good_id = "good_id";
    public static final String good_name = "good_name";
    public static final String counter_bkg_flag = "counter_bkg_flag";


    // Pickup BKG docket (NOTE::  This table uses same fields/columns as below table)
    public static final String TABLE_PICKUP_SUBMIT_BKG_SLIP_PRINT = "pickup_bkg_slip";
    public static final String PICKUP_BKG_SLIP_PRINT_DATE = "bkg_slip_printDate";

    // Pickup Submit
    public static final String TABLE_PICKUP_SUBMIT = "pickup_submit";
    public static final String pickup_CustCode = "pickup_custcode";
    public static final String pickup_id = "pickup_id";
    public static final String pickup_docketNo = "pickup_docketno";
    public static final String pickup_pinNo = "pickup_pinno";
    public static final String pickup_dlyStatus = "pickup_dly_status";
    public static final String pickup_basis = "pickup_basis";
    public static final String pickup_totalPAkt = "pickup_totalPAkt";
    public static final String pickup_actualWT = "pickup_actualWT";
    public static final String pickup_chargeWT = "pickup_chargeWT";
    public static final String pickup_FRT = "pickup_FRT";
    public static final String pickup_totalFRT = "pickup_totalFRT";
    public static final String pickup_goodCode = "pickup_goodCode";
    public static final String pickup_attachment = "pickup_attachment";
    public static final String pickup_cod = "pickup_cod";
    public static final String pickup_codAMT = "pickup_codAMT";
    public static final String pickup_permit = "pickup_permit";
    public static final String pickup_label = "pickup_label";
    public static final String pickup_flag = "pickup_flag";
    public static final String pickup_branch = "pickup_branch";
    public static final String pickup_divCode = "pick_divCode";
    public static final String pickup_cneeMobile = "pick_cneeMobile";
    public static final String pickup_message = "pickup_message";
    public static final String pickup_edit = "pickup_edit";
    public static final String pickup_cust_tbb = "cust_tbb";
    public static final String PICKUP_IS_E_STICKER = "eStciker";
    public static final String PICKUP_EWAY_BILL_NO = "ewayBillNo";
    public static final String PICKUP_EWAY_BILL_DATE = "ewayBillDate";
    public static final String PICKUP_CNEE_NAME = "cneeName";
    public static final String PICKUP_INVOICE_DATE = "cneeDate";
    public static final String PICKUP_INVOICE_NO_FLAG = "invoiceNoFlag";
    public static final String PICKUP_INVOICE_NO_OFFLINE = "invoiceNo";
    public static final String PICKUP_CUST_NAME = "custName";
    public static final String PICKUP_CUST_TYPE = "custType";
    public static final String PICKUP_COD_DD_CHEQUE = "ddCheque";
    public static final String PICKUP_PAY_CASH_CHEQUE = "payCashCheque";
    // PICKUP Charges for PAID/FOD
    public static final String PICKUP_FUEL_SURCHARGE = "fuelSurcharge";
    public static final String PICKUP_DKT_BASIC = "dktBasic";
    public static final String PICKUP_FOV = "fov";
    public static final String PICKUP_HANDLING = "handling";
    public static final String PICKUP_FOD_SERVICABLE = "fodServiceable";
    public static final String PICKUP_COD_SERVICABLE = "codServiceable";
    public static final String PICKUP_ODA = "oda";
    public static final String PICKUP_MISC = "misc";
    public static final String PICKUP_TDS = "tds";
    public static final String PICKUP_SUBTOTAL = "subTotal";
    public static final String PICKUP_GST = "gst";
    public static final String PICKUP_GRAND_TOTAL = "grandTotal";
    // Added fields
    public static final String PICKUP_CNOR_MOB = "pickup_cnor_mobile";
    public static final String PICKUP_INVOICE_VALUE = "pickup_invoice_value";
    public static final String PICKUP_LOC_IMEI = "imei";
    public static final String PICKUP_LOC_LAT = "loc_lat";
    public static final String PICKUP_LOC_LON = "loc_lon";
    public static final String PICKUP_LOC_ADDRESS = "address";
    public static final String PICKUP_LOC_DATE = "loc_date";


    // Div code
    public static final String TABLE_PICKUP_DIV = "pickup_div";
    public static final String PICKUP_DIV_NAME = "pickup_div_name";
    public static final String PICKUP_DIV_VALUE = "pickup_div_value";
    public static final String PICKUP_COUNTER_BKG_FLAG = "counter_bkg_flag";

    // Pickup Invoice
    public static final String TABLE_PICKUP_INVOICE = "dwb_invoice";
    public static final String PICKUP_INVOICE_DWB_NO = "dwb_no";
    public static final String PICKUP_INVOICE_NO = "invoice_no";

    // Pickup DWB dimentions
    public static final String TABLE_PICKUP_DWB_DIMS = "docket_dimentions";
    public static final String PICKUP_DWB_DIMS_DOCKET_NO = "docket_no";
    public static final String PICKUP_DWB_DIMS_L = "length";
    public static final String PICKUP_DWB_DIMS_B = "breadth";
    public static final String PICKUP_DWB_DIMS_H = "height";
    public static final String PICKUP_DWB_DIMS_TOTAL_PKTS = "total_pkts";

    // user LOCATIONS
    public static final String TABLE_USER_LOCATION = "user_location";
    public static final String LOC_BA_CODE = "ba_code";
    public static final String LOC_IMEI_NUMBER = "imei_no";
    public static final String LOC_LATITUDE = "latitude";
    public static final String LOC_LONGITUDE = "longitude";
    public static final String LOC_ADDRESS = "address";
    public static final String LOC_CURR_DATE = "curr_date";
    public static final String LOC_SYNC_DATE = "sync_date";
    public static final String LOC_IS_SYNCED = "is_synced";

    // e-Sticker
    public static final String TABLE_E_STICKERS = "eStickers";
    public static final String SERIAL_NUMBER = "serial_no";
    public static final String STICKER_NO = "sticker_no";
    public static final String STICKER_DWB_NO = "dwb_no";
    public static final String STICKER_PRINT_FLAG = "print_flag";
    public static final String STCIKER_PRINT_DATE = "sticker_print_date";
    public static final String STCIKER_AUD_DATE = "sticker_aud_date";   // AUD_DATE is BKG date
    public static final String STICKER_CUST_CODE = "cust";
    public static final String STICKER_CNOR = "cnor";
    public static final String STICKER_INVOICE = "invoice";
    public static final String STICKER_PIKUP_BRANCH = "pickup_brn";
    public static final String STICKER_PINCODE = "pincode";
    public static final String STICKER_CNEE_MOB = "cnee_mob";
    public static final String STICKER_DLY_BRN = "dly_brn";
    public static final String STICKER_BASIS = "basis";
    public static final String STICKER_TOT_PCKT = "tot_pkt";
    public static final String STICKER_ACT_WT = "act_wt";
    public static final String STICKER_CGD_WT = "cgd_wt";
    public static final String STICKER_FRT = "frt";
    public static final String STICKER_TOT_FRT = "tot_frt";
    public static final String STICKER_COD_YN = "cod_yn";
    public static final String STICKER_COD_AMNT = "cod_amnt";
    public static final String STICKER_PERMIT = "permit";
    public static final String STICKER_ATTACHMENT = "attachment";
    public static final String STICKER_FROM_SERIES = "from_series";
    public static final String STICKER_AUD_USER = "aud_user";
    public static final String STICKER_BA_CODE = "ba_code";
    public static final String STICKER_DIVISION_CODE = "div_code";
    public static final String STICKER_GOODS_CODE = "goods_code";
    public static final String STICKER_IS_SOFT_STICKER = "is_soft_sticker";
    public static final String STICKER_IMEI_NO = "imei_no";
    public static final String STICKER_MOBILE_BA = "mobile_ba";
    public static final String STICKER_TBB_FLAG = "tbb";
    public static final String STICKER_CUST_NAME = "cust_name";

    // SCANNING STICKERS (OUTSCAN) - Not sync with server (LOCAL)
    public static final String TABLE_OUTSCAN_STICKERS = "sticker_scanning";
    public static final String OUTSCAN_ID = "id";
    public static final String OUTSCAN_STICKER_NO = "sticker_no";
    public static final String OUTSCAN_VEHICLE_NO = "vehicle_no";
    public static final String OUTSCAN_SCAN_FLAG = "scan_flag";
    public static final String OUTSCAN_AUD_DATE = "aud_date";

    // SCANNING STICKERS FROM BOX - Not sync with server (LOCAL)
    public static final String TABLE_BOX_SCAN_STICKERS = "box_stickers";
    public static final String BOX_SCAN_ID = "id";
    public static final String BOX_SCAN_STICKER_NO = "sticker_no";
    public static final String BOX_SCAN_CUSTOMER_NAME = "cust_name";
    public static final String BOX_SCAN_SCAN_FLAG = "scan_flag";
    public static final String BOX_SCAN_AUD_DATE = "aud_date";

    // OUTSCAN (Server sync) - Synced with server
    public static final String TABLE_OUTSCAN_SYNC_STICKERS = "sticker_sync_scanning";
    public static final String OUTSCAN_SYNC_ID = "id";
    public static final String OUTSCAN_SYNC_VEHICLE_NO = "vehicle_no";
    public static final String OUTSCAN_SYNC_DOCKET_NO = "docket_no";
    public static final String OUTSCAN_SYNC_TOT_PKTS = "tot_pkgs";
    public static final String OUTSCAN_SYNC_TOT_WT = "tot_wgt";
    public static final String OUTSCAN_SYNC_SCAN_PKT = "scan_pkt";
    public static final String OUTSCAN_SYNC_SCAN_WT = "scan_wgt";
    public static final String OUTSCAN_SYNC_NOT_SCAN = "not_scan";
    public static final String OUTSCAN_SYNC_NOT_SCAN_WT = "notscan_wgt";
    public static final String OUTSCAN_SYNC_MESSAGE = "message";
    public static final String OUTSCAN_SYNC_STATUS = "status";
    public static final String OUTSCAN_SYNC_AUD_DATE = "aud_date";

    // PICKUP_INTERNATIONAL - all country
    public static final String TABLE_PKUP_INTL_COUNTRIES = "intlCountries";
    public static final String PKUP_INTL_COUNTRY_NAME = "countryName";
    public static final String PKUP_INTL_COUNTRY_CODE = "countryCode";

    // PICKUP_INTERNATIONAL - all gateway
    public static final String TABLE_PKUP_INTL_GATEWAYS = "intlGateways";
    public static final String PKUP_INTL_GATEWAY_NAME = "gatewayName";
    public static final String PKUP_INTL_GATEWAY_CODE = "gatewayCode";

    // PICKUP Pincodes
    public static final String TABLE_PKUP_PINCODE = "pincodes";
    public static final String PKUP_PIN = "pincode";
    public static final String PKUP_BRANCH = "branch";

    // PICKUP_Packings
    public static final String TABLE_PKUP_PACKINGS = "packings";
    public static final String PKUP_PACKING_TYPE = "packingType";

    String CREATE_TABLE_PINCODES = "CREATE TABLE " + TABLE_PKUP_PINCODE
            + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," + PKUP_PIN + " UNIQUE, " +
            PKUP_BRANCH + " TEXT )";

    String CREATE_TABLE_INTL_COUNTRIES = "CREATE TABLE " + TABLE_PKUP_INTL_COUNTRIES
            + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," + PKUP_INTL_COUNTRY_NAME + " UNIQUE, " +
            PKUP_INTL_COUNTRY_CODE + " TEXT )";

    String CREATE_TABLE_PCKUP_PACKINGS = "CREATE TABLE " + TABLE_PKUP_PACKINGS
            + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," + PKUP_PACKING_TYPE + " UNIQUE)";

    String CREATE_TABLE_INTL_GATEWAYS = "CREATE TABLE " + TABLE_PKUP_INTL_GATEWAYS
            + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," + PKUP_INTL_GATEWAY_NAME + " UNIQUE, " +
            PKUP_INTL_GATEWAY_CODE + " TEXT )";

    String CREATE_OUTSCAN_STICKERS = "CREATE TABLE " + TABLE_OUTSCAN_STICKERS
            + "(" + OUTSCAN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," + OUTSCAN_STICKER_NO + " UNIQUE, " +
            OUTSCAN_VEHICLE_NO + " TEXT, " + OUTSCAN_SCAN_FLAG + " TEXT, " +
            OUTSCAN_AUD_DATE + " DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME')))";

    String CREATE_BOX_SCAN_STICKERS = "CREATE TABLE " + TABLE_BOX_SCAN_STICKERS
            + "(" + BOX_SCAN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," + BOX_SCAN_STICKER_NO + " UNIQUE, " +
            BOX_SCAN_CUSTOMER_NAME + " TEXT, " + BOX_SCAN_SCAN_FLAG + " TEXT, " +
            BOX_SCAN_AUD_DATE + " DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME')))";


    String CREATE_E_STICKERS = "CREATE TABLE " + TABLE_E_STICKERS + "(" + SERIAL_NUMBER + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," + STICKER_NO + " UNIQUE, " +
            STICKER_DWB_NO + " TEXT, " + STICKER_PRINT_FLAG + " TEXT NOT NULL DEFAULT 'N', " +
            STICKER_CUST_CODE + " TEXT, " + STICKER_CNOR + " TEXT, " + STICKER_INVOICE + " TEXT, " +
            STICKER_PIKUP_BRANCH + " TEXT, " + STICKER_PINCODE + " TEXT, " + STICKER_CNEE_MOB + " TEXT, " +
            STICKER_DLY_BRN + " TEXT, " + STICKER_BASIS + " TEXT, " + STICKER_TOT_PCKT + " TEXT, " +
            STICKER_ACT_WT + " TEXT, " + STICKER_CGD_WT + " TEXT, " + STICKER_FRT + " TEXT, " +
            STICKER_TOT_FRT + " TEXT, " + STICKER_COD_YN + " TEXT, " + STICKER_COD_AMNT + " TEXT, " +
            STICKER_PERMIT + " TEXT, " + STICKER_ATTACHMENT + " TEXT, " + STICKER_FROM_SERIES + " TEXT, " +
            STICKER_AUD_USER + " TEXT, " + STICKER_BA_CODE + " TEXT, " + STICKER_DIVISION_CODE + " TEXT, " +
            STICKER_GOODS_CODE + " TEXT, " + STICKER_IS_SOFT_STICKER + " TEXT, " + STICKER_IMEI_NO + " TEXT, " +
            STICKER_MOBILE_BA + " TEXT, " + STICKER_TBB_FLAG + " TEXT, " + STICKER_CUST_NAME + " TEXT, " +
            STCIKER_PRINT_DATE + " DATETIME, " + STCIKER_AUD_DATE + " DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME')) " +
            ")";

    public static String CREATE_TABLE_USER_LOCATION = "CREATE TABLE " + TABLE_USER_LOCATION + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            LOC_BA_CODE + " TEXT," + LOC_IMEI_NUMBER + " TEXT," + LOC_LATITUDE + " TEXT NOT NULL DEFAULT '0.0'," + LOC_LONGITUDE + " TEXT NOT NULL DEFAULT '0.0'," +
            LOC_ADDRESS + " TEXT," + LOC_CURR_DATE + " DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))," + LOC_SYNC_DATE + " DATETIME," + LOC_IS_SYNCED + " TEXT NOT NULL DEFAULT 'N'" +
            ")";


    /* change  + KEY_POD_IMG_FLAG + "TEXT" */
    public static String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "("
            + KEY_ID + " INTEGER PRIMARY KEY, "
            + KEY_FIRST_DC + " TEXT, "
            + KEY_LAST_DWB + " TEXT, "
            + MR_NO + " TEXT, "
            + MR_DT + " TEXT, "
            + MR_AMOUNT + " TEXT, "
            + COMM_AMT + " TEXT, "
            + DWB_BOOKING_BASIS + " TEXT, "
            + ACTUAL_WEIGHT + " TEXT, "
            + CHARGED_WEIGHT + " TEXT, "
            + TOT_PKGS + " TEXT, "
            + TOT_FREIGHT + " TEXT, "
            + COD_YN + " TEXT, "
            + COD_AMT + " TEXT, "
            + Decode_Code + " TEXT, "
            + CUST_CODE + " TEXT, "
            + CUST_MOBILE + " TEXT, "
            + KEY_OTP_DEL_VERIFY + " TEXT, "
            + KEY_CNEEMOBILE_VALUE + " TEXT, "
            + KEY_FEEDBACK_VALUE + " TEXT, "
            + KEY_DC_DATE_VALUE + " TEXT, "
            + KEY_ID_PROOF_FLAG + " TEXT, "   // ✅ Corrected comma added
            + KEY_POD_IMG_FLAG + " TEXT, "      // ✅ Space added before "TEXT"
            + KEY_Wheel_Type_FLAG + " TEXT"
            + ")";


    String CREATE_DECODE_TABLE = "CREATE TABLE " + DECODE_TABLE + "("
            + KEY_ID + " INTEGER PRIMARY KEY," + Decode_Code + " TEXT" + ")";


    String CREATE_DWB_TABLE = "CREATE TABLE " + PICKUP_DOCKET + "(" + KEY_ID + " INTEGER PRIMARY KEY," +
            div_code + " TEXT, " + cust_code + " TEXT, " + dwb_code + " TEXT " + ")";


    String CREATE_BA_TABLE = "CREATE TABLE " + BA_TABLE + "(" + EMP_ID + " INTEGER PRIMARY KEY," +
            EMP_NAME + " TEXT, " + EMP_AGE + " TEXT, " + Dwb_no + " TEXT, " + Tot_pkgs + " TEXT, " +
            Weight + " TEXT, " + Basis + " TEXT, " + Tot_frt + " TEXT, " +
            Exception_code + " TEXT, " + Remarks + " TEXT, " + Dly_status + " TEXT, " +
            Short_pkt + " TEXT, " + Damage_amt + " TEXT, " + Dlvd_to + " TEXT, " + Mobile_no + " integer, "
            + Tot_cod_collect + " TEXT, " + Tot_pod_colect + " TEXT, " + Cod_amt + " TEXT, "
            + Fod_amt + " TEXT, " + Recv_amt + " TEXT, " + PILFERAGE_AMT + " TEXT, "
            + Imagename + " blob not null, " + File_name + " TEXT, " + Brn + " TEXT," +

            DELIVERY_LOC_IMEI + " TEXT, " + DELIVERY_LOC_LAT + " TEXT, " + DELIVERY_LOC_LON + " TEXT," + DELIVERY_LOC_ADDRESS + " TEXT," +
            DELIVERY_LOC_DATE + " DEFAULT CURRENT_TIMESTAMP" +
            ")";


    /*String CREATE_PICKUP_SUBMIT = "CREATE TABLE " + TABLE_PICKUP_SUBMIT + "(" + pickup_id + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            pickup_CustCode + " TEXT, " + pickup_docketNo + " TEXT, " + pickup_pinNo + " TEXT, " + pickup_dlyStatus + " TEXT, " +
            pickup_basis + " TEXT, " + pickup_totalPAkt + " TEXT, " + pickup_actualWT + " TEXT, " + PICKUP_CUST_NAME + " TEXT, " +
            PICKUP_CUST_TYPE + " TEXT, " + pickup_chargeWT + " TEXT, " + pickup_totalFRT + " TEXT, " + pickup_goodCode + " TEXT, " +
            pickup_attachment + " TEXT, " + pickup_cod + " TEXT, " + pickup_codAMT + " TEXT, " + pickup_permit + " TEXT, " +
            pickup_label + " TEXT not null unique, " + pickup_branch + " TEXT, " + pickup_divCode + " TEXT, " + pickup_cneeMobile + " TEXT, " +
            PICKUP_CNOR_MOB + " TEXT, " + PICKUP_INVOICE_VALUE + " TEXT, " +
            pickup_flag + " TEXT, " + pickup_message + " TEXT," + pickup_cust_tbb + " TEXT, " +
            PICKUP_IS_E_STICKER + " TEXT, " + pickup_FRT + " TEXT, " +
            PICKUP_EWAY_BILL_NO + " TEXT, " + PICKUP_EWAY_BILL_DATE + " TEXT, " +
            PICKUP_CNEE_NAME + " TEXT, " + PICKUP_INVOICE_DATE + " TEXT, " +
            PICKUP_LOC_IMEI + " TEXT," + PICKUP_LOC_LAT + " TEXT, " + PICKUP_LOC_LON + " TEXT," + PICKUP_LOC_ADDRESS + " TEXT," +
            PICKUP_INVOICE_NO_FLAG + " TEXT," + PICKUP_INVOICE_NO_OFFLINE + " TEXT," +
            PICKUP_LOC_DATE + " DEFAULT CURRENT_TIMESTAMP, " +
            // Pickup charges PAID/ FOD//
            PICKUP_FUEL_SURCHARGE + " TEXT, " + PICKUP_DKT_BASIC + " TEXT," + PICKUP_FOV + " TEXT, " +
            PICKUP_HANDLING + " TEXT, " + PICKUP_FOD_SERVICABLE + " TEXT, " + PICKUP_COD_SERVICABLE + " TEXT, " +
            PICKUP_ODA + " TEXT, " + PICKUP_MISC + " TEXT, " + PICKUP_TDS + " TEXT, " + PICKUP_SUBTOTAL + " TEXT, " +
            PICKUP_GST + " TEXT, " + PICKUP_GRAND_TOTAL + " TEXT" +
            ")";*/

    //  Table for Booking slip printing
    String CREATE_PICKUP_SUBMIT_BKG_SLIP_PRINT = "CREATE TABLE " + TABLE_PICKUP_SUBMIT_BKG_SLIP_PRINT + "(" + EMP_ID + " INTEGER PRIMARY KEY," +
            pickup_CustCode + " TEXT, " + pickup_docketNo + " TEXT, " + pickup_pinNo + " TEXT, " + pickup_dlyStatus + " TEXT, " +
            pickup_basis + " TEXT, " + pickup_totalPAkt + " TEXT, " + pickup_actualWT + " TEXT, " + PICKUP_CUST_NAME + " TEXT, " +
            pickup_chargeWT + " TEXT, " + pickup_totalFRT + " TEXT, " + pickup_goodCode + " TEXT, " +
            pickup_attachment + " TEXT, " + pickup_cod + " TEXT, " + pickup_codAMT + " TEXT, " + pickup_permit + " TEXT, " +
            pickup_label + " TEXT unique, " + pickup_branch + " TEXT, " + pickup_divCode + " TEXT, " + pickup_cneeMobile + " TEXT, " +
            PICKUP_CNOR_MOB + " TEXT, " + PICKUP_INVOICE_VALUE + " TEXT, " +
            pickup_flag + " TEXT, " + pickup_message + " TEXT," + pickup_cust_tbb + " TEXT, "
            + PICKUP_IS_E_STICKER + " TEXT, " + pickup_FRT + " TEXT, " +
            PICKUP_CNEE_NAME + " TEXT, " + PICKUP_INVOICE_DATE + " TEXT, " +
            PICKUP_PAY_CASH_CHEQUE + " TEXT, " + PICKUP_COD_DD_CHEQUE + " TEXT, " +
            PICKUP_LOC_IMEI + " TEXT," + PICKUP_LOC_LAT + " TEXT, " + PICKUP_LOC_LON + " TEXT," + PICKUP_LOC_ADDRESS + " TEXT," +
            PICKUP_BKG_SLIP_PRINT_DATE + " DATETIME, " + PICKUP_LOC_DATE + " DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
            ")";

    //Table created by harman on 9th March 2015
    String UPLOAD_DOCKET = "CREATE TABLE " + WITHOUT_INT_DOCKET + "(" + KEY_ID + " INTEGER PRIMARY KEY," +
            INT_DOCKET_DETAILS + " TEXT, " + INT_DOCKET_IMAGE + " BLOB " + ")";

    String CREATE_PICKUP_GOODS = "CREATE TABLE " + TABLE_PICKUP_GOODS + "(" + KEY_ID + " INTEGER PRIMARY KEY," +
            good_id + " TEXT, " + good_name + " TEXT " + ")";

    String CREATE_PICKUP_BOOKING = "CREATE TABLE " + TABLE_PICKUP_BOOKING + "(" + KEY_ID + " INTEGER PRIMARY KEY," +
            good_id + " TEXT, " + good_name + " TEXT, " + counter_bkg_flag + " TEXT " + ")";

    /**
     * AUTHOR @ NAVDEEP SINGH
     */
    private String CREATE_TABLE_PICKUP_DIV = "CREATE TABLE " + TABLE_PICKUP_DIV + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            PICKUP_DIV_NAME + " TEXT," + PICKUP_DIV_VALUE + " TEXT, " + PICKUP_COUNTER_BKG_FLAG + " TEXT " + ")";

    private String CREATE_PICKUP_INVOICE = "CREATE TABLE " + TABLE_PICKUP_INVOICE + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            PICKUP_INVOICE_DWB_NO + " TEXT," + PICKUP_INVOICE_NO + " TEXT" + ")";

    // ON HOLD
    private String CREATE_PICKUP_DIM = "CREATE TABLE " + TABLE_PICKUP_DWB_DIMS + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            PICKUP_DWB_DIMS_DOCKET_NO + " INTEGER," + PICKUP_DWB_DIMS_L + " INTEGER," + PICKUP_DWB_DIMS_B + " INTEGER," + PICKUP_DWB_DIMS_H + " INTEGER," +
            PICKUP_DWB_DIMS_TOTAL_PKTS + " INTEGER" + ")";

    public static DBHandler_Delivery getInstance(Context context) {

        // Use the application context, which will ensure that you
        // don't accidentally leak an Activity's context.
        // See this article for more information: http://bit.ly/6LRzfx
        if (sInstance == null) {
            sInstance = new DBHandler_Delivery(context.getApplicationContext());
        }
        return sInstance;
    }

    public DBHandler_Delivery(Context asyncTaskDwb) {
        super(asyncTaskDwb, DATABASE_NAME, null, DATABASE_VERSION);
        //Log.d(TAG, "DBHandler_Delivery: TABLE INVOICE::======> " + CREATE_PICKUP_INVOICE);
        //Log.d(TAG, "DBHandler_Delivery: TABLE DWD_DIMS::=======> " + CREATE_PICKUP_DIM);
        //Log.d(TAG, "DBHandler_Delivery: TABLE CREATE_E_STICKERS::=======> " + CREATE_E_STICKERS);
    }


    /**
     * @see android.database.sqlite.SQLiteOpenHelper#onCreate(android.database.sqlite.SQLiteDatabase)
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
        db.execSQL(CREATE_DECODE_TABLE);
        db.execSQL(CREATE_BA_TABLE);
        db.execSQL(CREATE_DWB_TABLE);
        db.execSQL(UPLOAD_DOCKET);
        db.execSQL(CREATE_PICKUP_GOODS);
        db.execSQL(CREATE_PICKUP_BOOKING);
        db.execSQL(CREATE_PICKUP_INVOICE);
        db.execSQL(CREATE_PICKUP_DIM);
        db.execSQL(CREATE_TABLE_USER_LOCATION);
        db.execSQL(CREATE_E_STICKERS);
        db.execSQL(CREATE_OUTSCAN_STICKERS);
        db.execSQL(CREATE_PICKUP_SUBMIT_BKG_SLIP_PRINT);
        db.execSQL(CREATE_BOX_SCAN_STICKERS);
        db.execSQL(CREATE_TABLE_PICKUP_DIV);
        db.execSQL(CREATE_TABLE_INTL_COUNTRIES);
        db.execSQL(CREATE_TABLE_INTL_GATEWAYS);
        db.execSQL(CREATE_TABLE_PINCODES);
        db.execSQL(CREATE_TABLE_PCKUP_PACKINGS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // TODO Auto-generated method stub
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + DECODE_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + BA_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + PICKUP_DOCKET);
        db.execSQL("DROP TABLE IF EXISTS " + WITHOUT_INT_DOCKET);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PICKUP_GOODS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PICKUP_BOOKING);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PICKUP_INVOICE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PICKUP_DWB_DIMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_LOCATION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_E_STICKERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OUTSCAN_STICKERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OUTSCAN_SYNC_STICKERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PICKUP_SUBMIT_BKG_SLIP_PRINT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOX_SCAN_STICKERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PICKUP_DIV);

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PKUP_INTL_COUNTRIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PKUP_INTL_GATEWAYS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PKUP_PINCODE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PKUP_PACKINGS);
        onCreate(db);
    }

    /************************   INTERNATIONAL - countries and gateways (START)   *********************************/
    public long insertIntlCountries(String countryName, String countryCode) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(PKUP_INTL_COUNTRY_NAME, countryName);
        values.put(PKUP_INTL_COUNTRY_CODE, countryCode);
        long id = db.insert(TABLE_PKUP_INTL_COUNTRIES, null, values);
        db.close();
        return id;
    }

    public long insertPincode(String pin, String branch) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(PKUP_PIN, pin);
        values.put(PKUP_BRANCH, branch);

        long id = db.insert(TABLE_PKUP_PINCODE, null, values);

        db.close();
        return id;
    }

    public long insertPacking(String packing) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(PKUP_PACKING_TYPE, packing);

        long id = db.insert(TABLE_PKUP_PACKINGS, null, values);

        db.close();
        return id;
    }

    public ArrayList<GenericNameCode> getIntlCountryNames() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + TABLE_PKUP_INTL_COUNTRIES;
        Cursor cursor = db.rawQuery(query, null);

        ArrayList<GenericNameCode> countryLst = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                String countryName = cursor.getString(cursor.getColumnIndex(PKUP_INTL_COUNTRY_NAME));
                String countryCode = cursor.getString(cursor.getColumnIndex(PKUP_INTL_COUNTRY_CODE));
                countryLst.add(new GenericNameCode(countryName, countryCode));
            }
        } finally {
            cursor.close();
            db.close();
        }
        //Log.d(TAG, "getIntlNameCode: =============> " + countryLst.toString());
        return countryLst;
    }

    public ArrayList<Pincode> getPincodes() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + TABLE_PKUP_PINCODE;
        Cursor cursor = db.rawQuery(query, null);

        ArrayList<Pincode> pincodesLst = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                String pin = cursor.getString(cursor.getColumnIndex(PKUP_PIN));
                String branch = cursor.getString(cursor.getColumnIndex(PKUP_BRANCH));
                pincodesLst.add(new Pincode(pin, branch));
            }
        } finally {
            cursor.close();
            db.close();
        }
        //Log.d(TAG, "getPincodes: =============> " + pincodesLst.toString());
        return pincodesLst;
    }

    public ArrayList<String> getPackings() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + TABLE_PKUP_PACKINGS;
        Cursor cursor = db.rawQuery(query, null);

        ArrayList<String> packingLst = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                String packings = cursor.getString(cursor.getColumnIndex(PKUP_PACKING_TYPE));
                packingLst.add(packings);
            }
        } finally {
            cursor.close();
            db.close();
        }
        //Log.d(TAG, "getPackings: =============> " + packingLst.toString());
        return packingLst;
    }

    public void deleteAllIntlCountries() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_PKUP_INTL_COUNTRIES);
        db.close();
    }

    public void deleteAllPincodes() {
        try {
            //Log.d(TAG, "deleteting Pincodes....: ======> ");
            SQLiteDatabase db = this.getWritableDatabase();
            db.execSQL("DELETE FROM " + TABLE_PKUP_PINCODE + ";");
            db.close();
        } catch (SQLException e) {
            Log.d(TAG, "deleteAllPincodes: ======> " + e.toString());
            e.printStackTrace();
        }
    }

    public void deleteAllPackings() {
        try {
            //Log.d(TAG, "deleteting deleteAllPackings....: ======> ");
            SQLiteDatabase db = this.getWritableDatabase();
            db.execSQL("DELETE FROM " + TABLE_PKUP_PACKINGS + ";");
            db.close();
        } catch (SQLException e) {
            Log.d(TAG, "deleteAllPackings: ======> " + e.toString());
            e.printStackTrace();
        }
    }

    public long insertIntlGateways(String gatewayName, String gatewayCode) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(PKUP_INTL_GATEWAY_NAME, gatewayName);
        values.put(PKUP_INTL_GATEWAY_CODE, gatewayCode);

        long id = db.insert(TABLE_PKUP_INTL_GATEWAYS, null, values);

        db.close();
        return id;
    }

    public ArrayList<GenericNameCode> getIntlGateways() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + TABLE_PKUP_INTL_GATEWAYS;
        Cursor cursor = db.rawQuery(query, null);

        ArrayList<GenericNameCode> countryLst = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                String gatewayName = cursor.getString(cursor.getColumnIndex(PKUP_INTL_GATEWAY_NAME));
                String gatewayCode = cursor.getString(cursor.getColumnIndex(PKUP_INTL_GATEWAY_CODE));
                countryLst.add(new GenericNameCode(gatewayName, gatewayCode));
            }
        } finally {
            cursor.close();
            db.close();
        }
        //Log.d(TAG, "getIntlNameCode: =============> " + countryLst.toString());
        return countryLst;
    }

    public void deleteAllIntlGateways() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_PKUP_INTL_GATEWAYS);
        db.close();
    }


    /*************************    INTERNATIONAL - countries and gateways (END)   *******************************/


    /************************  OUTSCAN (local stickers)  *********************************/
    public long insertOutscanSticker(String stickerNo, String vehicleNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(OUTSCAN_STICKER_NO, stickerNo);
        values.put(OUTSCAN_VEHICLE_NO, vehicleNo);

        long id = db.insert(TABLE_OUTSCAN_STICKERS, null, values);

        db.close();
        return id;
    }

    public StickerDetailsModel getLastOutscanRow(String vehicleNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + TABLE_OUTSCAN_STICKERS +
                " WHERE " + OUTSCAN_VEHICLE_NO + "='" + vehicleNo + "'" +
                " ORDER BY " + OUTSCAN_ID + " DESC LIMIT 1";
        Cursor cursor = db.rawQuery(query, null);

        StickerDetailsModel model = new StickerDetailsModel();
        try {
            while (cursor.moveToNext()) {
                model.setId(cursor.getString(cursor.getColumnIndex(OUTSCAN_ID)));
                model.setStickerNo(cursor.getString(cursor.getColumnIndex(OUTSCAN_STICKER_NO)));
                model.setScanFlag(cursor.getString(cursor.getColumnIndex(OUTSCAN_SCAN_FLAG)));
                model.setAudDate(cursor.getString(cursor.getColumnIndex(OUTSCAN_AUD_DATE)));
                model.setVehicleNo(cursor.getString(cursor.getColumnIndex(OUTSCAN_VEHICLE_NO)));
            }
        } finally {
            cursor.close();
            db.close();
        }
        return model;
    }

    public ArrayList<StickerLocalReportModel> getLocalDbOutscanStickers() {
        //Log.d(TAG, "getLocalDbOutscanStickers: =============> ");
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + TABLE_OUTSCAN_STICKERS + " WHERE LENGTH(" +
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
        //Log.d(TAG, "getLocalDbOutscanStickers: =============> ");
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + TABLE_OUTSCAN_STICKERS + " WHERE LENGTH(" +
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
    }

    public ArrayList<HashMap<String, String>> getOutscanStickers() {
        //Log.d(TAG, "getAllOutscanStickers: =============> ");
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + TABLE_OUTSCAN_STICKERS;
        Cursor cursor = db.rawQuery(query, null);

        ArrayList<HashMap<String, String>> outscanStickerLst = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                HashMap<String, String> map = new HashMap<>();
                String stickerNo = cursor.getString(cursor.getColumnIndex(OUTSCAN_STICKER_NO));
                String scanFlag = cursor.getString(cursor.getColumnIndex(OUTSCAN_SCAN_FLAG));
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

    public ArrayList<String> getAllOutscanStickers(String vehicleNo) {
        //Log.d(TAG, "getAllOutscanStickers: =============> ");
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT " + OUTSCAN_STICKER_NO + " FROM " + TABLE_OUTSCAN_STICKERS + " WHERE "
                + OUTSCAN_VEHICLE_NO + "='" + vehicleNo + "' AND " + OUTSCAN_SCAN_FLAG + " IS NULL";
        Cursor cursor = db.rawQuery(query, null);

        ArrayList<String> outscanStickerLst = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                String stickerNo = cursor.getString(cursor.getColumnIndex(OUTSCAN_STICKER_NO));
                outscanStickerLst.add(stickerNo);

//                model.setId(cursor.getString(cursor.getColumnIndex(OUTSCAN_ID)));
//                model.setScanFlag(cursor.getString(cursor.getColumnIndex(OUTSCAN_SCAN_FLAG)));
//                model.setAudDate(cursor.getString(cursor.getColumnIndex(OUTSCAN_AUD_DATE)));
//                model.setVehicleNo(cursor.getString(cursor.getColumnIndex(OUTSCAN_VEHICLE_NO)));
            }
        } finally {
            cursor.close();
            db.close();
        }
        return outscanStickerLst;
    }

    public void updateOutscanStickers(Context context, ArrayList<String> syncStickers, String vehicleNo) {
        //Log.d(TAG, "updateOutscanStickers: =============> ");
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = null;
        Cursor notScanCursor = null;

        try {
            // UPDATE flag of all OUTSCANNED stickers returned from server of this Vehicle No. - Y
            if (!syncStickers.isEmpty()) {
                for (int i = 0; i < syncStickers.size(); i++) {
                    String yesQuery = "UPDATE " + TABLE_OUTSCAN_STICKERS + " SET " + OUTSCAN_SCAN_FLAG + "='Y'" +
                            " WHERE " + OUTSCAN_VEHICLE_NO + "='" + vehicleNo + "' AND " +
                            OUTSCAN_STICKER_NO + "='" + syncStickers.get(i) + "'";
                    //Log.d(TAG, "updateOutscanStickers: =======> " + yesQuery);
                    cursor = db.rawQuery(yesQuery, null);
                    cursor.moveToFirst();
                }
            }

            // UPDATE flag of other stickers of this Vehicle No. - N
            String noQuery = "UPDATE " + TABLE_OUTSCAN_STICKERS + " SET " + OUTSCAN_SCAN_FLAG + "='N'" +
                    " WHERE " + OUTSCAN_VEHICLE_NO + "='" + vehicleNo + "' AND " + OUTSCAN_SCAN_FLAG + " IS NULL";
            //Log.d(TAG, "updateOutscanStickers: =======> " + noQuery);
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

    public long deleteOutscanSticker(String vehicleNo, String stickerNo, String audDate) {
        long id = 1;
        SQLiteDatabase db = this.getWritableDatabase();
        String sql = "DELETE FROM " + TABLE_OUTSCAN_STICKERS + " WHERE " +
                OUTSCAN_VEHICLE_NO + "='" + vehicleNo + "' AND " +
                OUTSCAN_STICKER_NO + "='" + stickerNo + "' AND (" +
                OUTSCAN_SCAN_FLAG + "='N' OR " +
                OUTSCAN_SCAN_FLAG + " IS NULL)";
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

    public int countUnscannedSticker(String vehicleNo, String stickerNo, String audDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT COUNT(*) count FROM " + TABLE_OUTSCAN_STICKERS + " WHERE " +
                OUTSCAN_VEHICLE_NO + "='" + vehicleNo + "' AND " +
                OUTSCAN_STICKER_NO + "='" + stickerNo + "' AND (" +
                OUTSCAN_SCAN_FLAG + "='N' OR " +
                OUTSCAN_SCAN_FLAG + " IS NULL)";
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

    public int countOutscanSticker(String vehicleNo, String audDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT COUNT(*) count FROM " + TABLE_OUTSCAN_STICKERS + " WHERE "
                + OUTSCAN_VEHICLE_NO + "='" + vehicleNo + "' AND " + OUTSCAN_SCAN_FLAG + " IS NULL";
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


    public long insertStciker(String sticker, String docketNo, String custCode, String cnor, String invoice,
                              String pickupBrn, String pincode, String cneeMob, String dlyBrn, String basis,
                              String totPkt, String actWt, String cgdWt, String frt, String totalFrt, String codyn,
                              String codAmnt, String permit, String attachment, String fromSeries,
                              String audUser, String baCode, String divCode, String goodsCode,
                              String isSoftStciker, String imeiNo, String mobileBa, String tbbFlag,
                              String custName
    ) {
        long id = 000000;
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(STICKER_NO, sticker);
        values.put(STICKER_DWB_NO, docketNo);

        values.put(STICKER_CUST_CODE, custCode);
        values.put(STICKER_CNOR, cnor);
        values.put(STICKER_INVOICE, invoice);
        values.put(STICKER_PIKUP_BRANCH, pickupBrn);
        values.put(STICKER_PINCODE, pincode);
        values.put(STICKER_CNEE_MOB, cneeMob);
        values.put(STICKER_DLY_BRN, dlyBrn);
        values.put(STICKER_BASIS, basis);
        values.put(STICKER_TOT_PCKT, totPkt);
        values.put(STICKER_ACT_WT, actWt);
        values.put(STICKER_CGD_WT, cgdWt);
        values.put(STICKER_FRT, frt);
        values.put(STICKER_TOT_FRT, totalFrt);
        values.put(STICKER_COD_YN, codyn);
        values.put(STICKER_COD_AMNT, codAmnt);
        values.put(STICKER_PERMIT, permit);
        values.put(STICKER_ATTACHMENT, attachment);
        values.put(STICKER_FROM_SERIES, fromSeries);
        values.put(STICKER_AUD_USER, audUser);
        values.put(STICKER_BA_CODE, baCode);
        values.put(STICKER_DIVISION_CODE, divCode);
        values.put(STICKER_GOODS_CODE, goodsCode);
        values.put(STICKER_IS_SOFT_STICKER, isSoftStciker);
        values.put(STICKER_IMEI_NO, imeiNo);
        values.put(STICKER_MOBILE_BA, mobileBa);
        values.put(STICKER_TBB_FLAG, tbbFlag);
        values.put(STICKER_CUST_NAME, custName);

        id = db.insert(TABLE_E_STICKERS, null, values);
        db.close();
        // Log.d( "pickup db insert id ==>", String.valueOf(id));

        return id;
    }

    public ArrayList<PrintSoftStickersListModel> getAllStickers() {
        ArrayList<PrintSoftStickersListModel> stickerList = new ArrayList<>();
        SQLiteDatabase db = this.getWritableDatabase();

        String sql = "Select * from " + TABLE_E_STICKERS;
        Cursor cursor = null;

        try {
            cursor = db.rawQuery(sql, null);

            while (cursor.moveToNext()) {
                String dwbNo = cursor.getString(cursor.getColumnIndex(STICKER_DWB_NO));
                String stickerNo = cursor.getString(cursor.getColumnIndex(STICKER_NO));
                String printFlag = cursor.getString(cursor.getColumnIndex(STICKER_PRINT_FLAG));
                String audDate = cursor.getString(cursor.getColumnIndex(STCIKER_AUD_DATE));
                String printDate = cursor.getString(cursor.getColumnIndex(STCIKER_PRINT_DATE));

                stickerList.add(new PrintSoftStickersListModel(stickerNo, dwbNo, printFlag, printDate,
                        audDate, "", "", "", "", 0));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null)
                cursor.close();
        }

        return stickerList;
    }

    public ArrayList<PrintSoftStickersListModel> getAllStickersOfADocket(String docketNo) {
        ArrayList<PrintSoftStickersListModel> stickerList = new ArrayList<>();
        SQLiteDatabase db = this.getWritableDatabase();
        //Select * from eStickers WHERE dwb_no=492803850 ORDER BY sticker_no
        String sql = "Select * from " + TABLE_E_STICKERS + " WHERE " + STICKER_DWB_NO + "='" +
                docketNo + "' ORDER BY " + STICKER_NO;
        Cursor cursor = null;
        int stickerCounter = 0;

        try {
            cursor = db.rawQuery(sql, null);
            while (cursor.moveToNext()) {
                String dwbNo = cursor.getString(cursor.getColumnIndex(STICKER_DWB_NO));
                String stickerNo = cursor.getString(cursor.getColumnIndex(STICKER_NO));
                String printFlag = cursor.getString(cursor.getColumnIndex(STICKER_PRINT_FLAG));
                String audDate = cursor.getString(cursor.getColumnIndex(STCIKER_AUD_DATE));
                String printDate = cursor.getString(cursor.getColumnIndex(STCIKER_PRINT_DATE));
                String custName = cursor.getString(cursor.getColumnIndex(STICKER_CUST_NAME));
                String cnor = cursor.getString(cursor.getColumnIndex(STICKER_CNOR));
                String fromBrn = cursor.getString(cursor.getColumnIndex(STICKER_PIKUP_BRANCH));
                String toBrn = cursor.getString(cursor.getColumnIndex(STICKER_DLY_BRN));
                String custCode = cursor.getString(cursor.getColumnIndex(STICKER_DLY_BRN));

                stickerCounter++;

                stickerList.add(new PrintSoftStickersListModel(stickerNo, dwbNo, printFlag, printDate,
                        audDate, fromBrn, toBrn, custName, cnor, stickerCounter));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null)
                cursor.close();
        }
        return stickerList;
    }

    public long updatePrintStatusAfterPrinting(String stickerNo) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(STICKER_NO, stickerNo);
        values.put(STICKER_PRINT_FLAG, "Y");
        values.put(STCIKER_PRINT_DATE, Util.sqliteCurrentDate());

        String whereClause = STICKER_NO + "=?";
        String[] whereArgs = new String[]{stickerNo};

        long id = db.update(TABLE_E_STICKERS, values, whereClause, whereArgs);
        db.close();

        return id;
    }


    public void deleteAlleSickersFourDaysOld() {
        SQLiteDatabase db = this.getWritableDatabase();
        String sql = "DELETE FROM " + TABLE_E_STICKERS + " WHERE  date(" + STCIKER_AUD_DATE + ")" + " <= date('now','-4 day')";
        //String sql = "DELETE FROM " + TABLE_E_STICKERS ;
        db.execSQL(sql);
        db.close();
    }

    public void deleteTodayeSickersWhenSync() {
        SQLiteDatabase db = this.getWritableDatabase();
        //String sql = "DELETE FROM " + TABLE_E_STICKERS + " WHERE  date(" + STCIKER_AUD_DATE + ")" + " = date('now')"; arun
        String sql = "DELETE FROM " + TABLE_E_STICKERS;//+ " WHERE  date(" + STCIKER_AUD_DATE + ")" + " = date('now')";
        db.execSQL(sql);
        db.close();
    }


    public void deleteAllBkgSlipsFourDaysOld() {
        SQLiteDatabase db = this.getWritableDatabase();
        String sql = "DELETE FROM " + TABLE_PICKUP_SUBMIT_BKG_SLIP_PRINT + " WHERE  date(" + PICKUP_LOC_DATE + ")" + " <= date('now','-4 day')";
        db.execSQL(sql);
        db.close();
    }

    public void deleteTodayBkgSlipsWhenSync() {
        SQLiteDatabase db = this.getWritableDatabase();
        //String sql = "DELETE FROM " + TABLE_PICKUP_SUBMIT_BKG_SLIP_PRINT + " WHERE  date(" + PICKUP_LOC_DATE + ")" +" = date('now')";   // Arun
        String sql = "DELETE FROM " + TABLE_PICKUP_SUBMIT_BKG_SLIP_PRINT;//+ " WHERE  date(" + PICKUP_LOC_DATE + ")" +" = date('now')";
        db.execSQL(sql);
        db.close();
    }


    public long insertSyncStickerDetail(Context context, String dwbNo, String bkgBrn, String dlyBrn, String totFrt,
                                        String totSticker, String bkgDateTime, String custName,
                                        String stickerNo, String cust_code, String basis, String div_code, String act_wt, String chrg_wt, String FRTMSR) throws ParseException {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(STICKER_DWB_NO, dwbNo);
        values.put(STICKER_PIKUP_BRANCH, bkgBrn);
        values.put(STICKER_DLY_BRN, dlyBrn);
        values.put(STICKER_TOT_FRT, totFrt);
        values.put(STICKER_TOT_PCKT, totSticker);
        values.put(STCIKER_AUD_DATE, Util.dateFormatDb(bkgDateTime));
        values.put(STICKER_CUST_NAME, custName);
        values.put(STICKER_NO, stickerNo);
        values.put(STICKER_CUST_CODE, cust_code);
        values.put(STICKER_BASIS, basis);
        values.put(STICKER_DIVISION_CODE, div_code);
        values.put(STICKER_ACT_WT, act_wt);
        values.put(STICKER_CGD_WT, chrg_wt);
        values.put(STICKER_FRT, FRTMSR);

        long id = db.insert(TABLE_E_STICKERS, null, values);
        db.close();
        //Log.d("stickerData=>"+id,values.toString());
        return id;
    }

    public long insertSyncDwbDetail(Context context, String dwbNo, String bkgBrn, String dlyBrn, String totFrt,
                                    String totSticker, String bkgDateTime, String custName,
                                    String stickerNo, String cust_code) throws ParseException {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(pickup_docketNo, dwbNo);
        values.put(pickup_branch, bkgBrn);
        values.put(pickup_dlyStatus, dlyBrn);
        values.put(pickup_totalFRT, totFrt);
        values.put(pickup_totalPAkt, totSticker);
        values.put(PICKUP_LOC_DATE, Util.dateFormatDb(bkgDateTime));
        values.put(PICKUP_CUST_NAME, custName);
        values.put(pickup_label, stickerNo);
        values.put(pickup_CustCode, cust_code);

        long id = db.insert(TABLE_PICKUP_SUBMIT_BKG_SLIP_PRINT, null, values);

        db.close();
        return id;
    }

    public ArrayList<PrintDocketDetailsListModel> getAllDocketsDetails() {
        ArrayList<PrintDocketDetailsListModel> docketList = new ArrayList<>();
        SQLiteDatabase db = this.getWritableDatabase();
        String STCIKER_AUD_DATE_NAME = "sticker_aud_date_alias";


        String sql = "Select DISTINCT " + STICKER_DWB_NO + "," + STICKER_PIKUP_BRANCH + "," + STICKER_DLY_BRN + "," +
                STICKER_TOT_FRT + "," + STICKER_TOT_PCKT + "," + STICKER_CUST_CODE + "," + STICKER_DIVISION_CODE + "," + STICKER_BASIS + "," + STICKER_ACT_WT + "," +
                STICKER_CGD_WT + "," + STICKER_FRT + ",date(" + STCIKER_AUD_DATE + ") as " + STCIKER_AUD_DATE_NAME + " from " + TABLE_E_STICKERS + " ORDER BY " + SERIAL_NUMBER + " DESC";
        Log.d(TAG, "SQL Query: " + sql);
        Cursor cursor = null;

        try {
            cursor = db.rawQuery(sql, null);

            while (cursor.moveToNext()) {
                String dwbNo = cursor.getString(cursor.getColumnIndex(STICKER_DWB_NO));
                String pickupBrn = cursor.getString(cursor.getColumnIndex(STICKER_PIKUP_BRANCH));
                String dlyBrn = cursor.getString(cursor.getColumnIndex(STICKER_DLY_BRN));
                String totFrt = cursor.getString(cursor.getColumnIndex(STICKER_TOT_FRT));
                String totPckt = cursor.getString(cursor.getColumnIndex(STICKER_TOT_PCKT));
                String custCode = cursor.getString(cursor.getColumnIndex(STICKER_CUST_CODE));
                String div_Code = cursor.getString(cursor.getColumnIndex(STICKER_DIVISION_CODE));
                String basis = cursor.getString(cursor.getColumnIndex(STICKER_BASIS));
                String act_wt = cursor.getString(cursor.getColumnIndex(STICKER_ACT_WT));
                String chrg_wt = cursor.getString(cursor.getColumnIndex(STICKER_CGD_WT));
                String frt = cursor.getString(cursor.getColumnIndex(STICKER_FRT));
                String bkgDate = cursor.getString(cursor.getColumnIndex(STCIKER_AUD_DATE_NAME));
                Log.d(TAG, "Retrieved bkgDate: " + bkgDate);

                if (bkgDate != null) {
                    // Perform the conversion and formatting
                    Date date = Util.convertDate(bkgDate, "yyyy-MM-dd HH:mm:ss");
                    if (date != null) {
                        SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        bkgDate = sdf1.format(date);
                    } else {
                        // Handle the case where the date conversion fails
                        // You can log an error message or set a default date value here
                        // For example: bkgDate = "N/A" or bkgDate = "Unknown"
                        bkgDate = "N/A"; // Default value when date conversion fails
                    }
                } else {
                    // Handle the case where bkgDate is null
                    // You can set a default value or take appropriate action
                    // For example: bkgDate = "N/A" or bkgDate = "Unknown"
                    bkgDate = PICKUP_LOC_DATE; // Default value when bkgDate is null
                }

                docketList.add(new PrintDocketDetailsListModel(custCode, "", pickupBrn, dwbNo,
                        dlyBrn, basis, totPckt, frt, totFrt, "", "", "", bkgDate, div_Code, act_wt, chrg_wt));
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Handle the exception here, you can log an error message or take appropriate action
            // For example: Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            if (cursor != null)
                cursor.close();
        }

        return docketList;
    }
    /************************ e-Stickers (END) *******************************/


    /************************ BKG Slip (START) *******************************/
    public ArrayList<BkgSlipDwbListModel> getAllBkgSlipDocketsDetails() {
        ArrayList<BkgSlipDwbListModel> docketList = new ArrayList<>();
        SQLiteDatabase db = this.getWritableDatabase();

        //String sql = "Select * from " + TABLE_PICKUP_SUBMIT_BKG_SLIP_PRINT + " ORDER BY " + PICKUP_LOC_DATE + " DESC";
        String sql = "Select DISTINCT pickup_docketNo, pickup_branch, pickup_dly_status,pickup_totalFRT,pickup_totalPAkt,loc_date, custName,ddCheque, payCashCheque FROM " + TABLE_PICKUP_SUBMIT_BKG_SLIP_PRINT + " ORDER BY " + PICKUP_LOC_DATE + " DESC";


        Cursor cursor = null;
        try {
            cursor = db.rawQuery(sql, null);

            while (cursor.moveToNext()) {
                String dwbNo = cursor.getString(cursor.getColumnIndex(pickup_docketNo));
                String pickupBrn = cursor.getString(cursor.getColumnIndex(pickup_branch));
                String dlyBrn = cursor.getString(cursor.getColumnIndex(pickup_dlyStatus));
                String totFrt = cursor.getString(cursor.getColumnIndex(pickup_totalFRT));
                String totPckt = cursor.getString(cursor.getColumnIndex(pickup_totalPAkt));
                String bkgDate = cursor.getString(cursor.getColumnIndex(PICKUP_LOC_DATE));
                Log.d(TAG, "Retrieved booking: " + bkgDate);
                String custName = cursor.getString(cursor.getColumnIndex(PICKUP_CUST_NAME));
                String codDdCheque = cursor.getString(cursor.getColumnIndex(PICKUP_COD_DD_CHEQUE));
                String payCashCheque = cursor.getString(cursor.getColumnIndex(PICKUP_PAY_CASH_CHEQUE));

                docketList.add(new BkgSlipDwbListModel("", dwbNo, "",
                        bkgDate, pickupBrn, dlyBrn, totFrt, totPckt, custName, codDdCheque, payCashCheque));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null)
                cursor.close();
        }
        cursor.close();
        return docketList;
    }

    /************************ BKG Slip (END) *******************************/


    public long insertPickUpGoods(String goodId, String goodName) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        // values.put(KEY_ID, 1);
        values.put(good_id, goodId);
        values.put(good_name, goodName);
        //Log.d(TAG, "insertPickUpGoods:================>  " + values.toString());
        long id = db.insert(TABLE_PICKUP_GOODS, null, values);

        db.close();

        return id;

    }

    ////-------------------- Bssis-----------------/////
    public long insertPickUpBooking(String goodId, String goodName, String counterBkgFlag) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        // values.put(KEY_ID, 1);
        values.put(good_id, goodId);
        values.put(good_name, goodName);
        values.put(counter_bkg_flag, counterBkgFlag);

        //Log.d(TAG, "insertPickUpBooking:===============> " + values.toString());
        long id = db.insert(TABLE_PICKUP_BOOKING, null, values);
        //Log.d(TAG, "insertPickUpBooking:===============> " + values.toString());
        db.close();
        return id;
    }

    /*public long insertPickUpBkgSlipPrint(String CustCode, String DocketNo, String PinNo) {
        SQLiteDatabase db = null;
        long id = 0;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(pickup_CustCode, CustCode);
            values.put(pickup_docketNo, DocketNo);
            values.put(pickup_pinNo, PinNo);
            //Log.d(TAG, "insertPickUpBkgSlipPrint:======================> " + values.toString());
            id = db.insert(TABLE_PICKUP_SUBMIT_BKG_SLIP_PRINT, null, values);
        } catch (Exception e) {
            Log.e(TAG, "insertPickUpBkgSlipPrint:====> ", e);
            e.printStackTrace();
        }
        db.close();
        return id;
    }*/


    public long updatePickUpSubmitBkgSlipPrint(String CustCode, String DocketNo, String PinNo,
                                               String DlyStatus, String Basis, String totalPkt,
                                               String ActualWt, String ChargeWt, String frt, String TotFrt,
                                               String GoodsCode, String Attachment, String COD,
                                               String CODAmt, String permit, String label,
                                               String flag, String branch, String divCode, String cneeMobile, String message,
                                               String cnorMob, String invoiceVal, String custTbbFlag, String iseSticker,
                                               String cneeName, String invoiceDate) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        // values.put(KEY_ID, 1);
        values.put(pickup_CustCode, CustCode);
        values.put(pickup_pinNo, PinNo);
        values.put(pickup_dlyStatus, DlyStatus);
        values.put(pickup_basis, Basis);
        values.put(pickup_totalPAkt, totalPkt);
        values.put(pickup_actualWT, ActualWt);
        values.put(pickup_chargeWT, ChargeWt);
        values.put(pickup_FRT, frt);
        values.put(pickup_totalFRT, TotFrt);
        values.put(pickup_goodCode, GoodsCode);
        values.put(pickup_attachment, Attachment);
        values.put(pickup_cod, COD);
        values.put(pickup_codAMT, CODAmt);
        values.put(pickup_permit, permit);
        values.put(pickup_label, label);
        values.put(pickup_flag, flag);
        values.put(pickup_cneeMobile, cneeMobile);
        values.put(pickup_branch, branch);
        values.put(pickup_divCode, divCode);
        values.put(pickup_message, message);
        // EDIT @ Navdeep Singh
        values.put(PICKUP_CNOR_MOB, cnorMob);
        values.put(PICKUP_INVOICE_VALUE, invoiceVal);
        values.put(pickup_cust_tbb, custTbbFlag);
        values.put(PICKUP_IS_E_STICKER, iseSticker);
        values.put(PICKUP_CNEE_NAME, cneeName);
        values.put(PICKUP_INVOICE_DATE, invoiceDate);

        String where = pickup_docketNo + "='" + DocketNo + "'";

        //Log.d(TAG, "updatePickUpSubmit:================> " + values.toString());
        long id = db.update(TABLE_PICKUP_SUBMIT_BKG_SLIP_PRINT, values, where, null);

        db.close();

        return id;
    }

    public void updatePickupInvoice(Context context, String dwbNo, String invoiceNo) {
        DBHandler_Delivery mDbHelper = new DBHandler_Delivery(context);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(DBHandler_Delivery.PICKUP_INVOICE_DWB_NO, dwbNo);
        contentValues.put(DBHandler_Delivery.PICKUP_INVOICE_NO, invoiceNo);

        //Log.d(TAG, "updatePickupInvoice: ======> " + contentValues.toString());
        try {
            db.update(DBHandler_Delivery.TABLE_PICKUP_INVOICE, contentValues, null, null);
            //db.insert(DBHandler_Delivery.TABLE_PICKUP_INVOICE, null, contentValues);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Error inserting invoice details", Toast.LENGTH_SHORT).show();
        }
        db.close();
    }

    public void deletePickUpDocket(String docket) {
        SQLiteDatabase db = this.getWritableDatabase();

        db.execSQL("DELETE FROM " + PICKUP_DOCKET + " WHERE " + dwb_code + " = '" + docket + "'");
        db.close();
    }

    public void deletePickupInvoice(String dwbNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_PICKUP_INVOICE + " WHERE " + PICKUP_INVOICE_DWB_NO + "='" + dwbNo + "'");
        db.close();
    }

    /*public void deletePickUpSubmit(String docket) {
        SQLiteDatabase db = this.getWritableDatabase();
        //db.execSQL("DELETE FROM "+TABLE_PICKUP_SUBMIT);
        db.execSQL("DELETE FROM " + TABLE_PICKUP_SUBMIT + " WHERE " + pickup_docketNo + "='" + docket + "'");
        db.close();
    }

    public void deletePickUpSubmitById(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        //db.execSQL("DELETE FROM "+TABLE_PICKUP_SUBMIT);
        db.execSQL("DELETE FROM " + TABLE_PICKUP_SUBMIT + " WHERE " + pickup_id + "='" + id + "'");
        db.close();
    }*/

    public void deletePickUpBooking() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_PICKUP_BOOKING);

        db.close();
    }

    // SPECIAL method to check weight in Pickup Form
    // Pickup Weight Roundup( For BASIS:: PAID/FOD)
/*    public int getRoundUpWeight(int actualWt) {
        int wt = 0;
        // Oracle query ==> SELECT CASE WHEN 8 <10 THEN 10 ELSE CASE WHEN MOD(8,5)>0 THEN 8-MOD(8,5)+5 ELSE 8 END END WT FROM DUAL
//        String val = "SELECT CASE WHEN 8 <10 THEN 10 ELSE CASE WHEN 8 % 5>0 THEN 8- 8 % 5 +5 ELSE 8 END END WT";
        String selectQuery = "SELECT CASE WHEN " + actualWt + " <10 THEN 10 ELSE CASE WHEN " + actualWt + " % 5>0 THEN " + actualWt +
                "- " + actualWt + " % 5 +5 ELSE " + actualWt + " END END WT";
        Log.d(TAG, "roundUpWeight: ====> " + selectQuery);

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor != null && cursor.moveToFirst()) {
            wt = cursor.getInt(cursor.getColumnIndex("WT"));
        }
        return wt;
    }*/

    public String getCustNameFromCustCode(String custCode) {
        String custName = "";
        String selectQuery = "SELECT * FROM " + TABLE_PICKUP_SUBMIT + " WHERE " + pickup_CustCode + "=" + custCode;

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToNext()) {
            custName = cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_CUST_NAME));
        }
        return custName;
    }

    public ArrayList<HashMap<String, String>> getPickUpGoods() {
        // TODO Auto-generated method stub
        ArrayList<HashMap<String, String>> occurlist = new ArrayList<HashMap<String, String>>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + TABLE_PICKUP_GOODS;

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {

            do {
                HashMap<String, String> map = new HashMap<String, String>();

                map.put(good_id, cursor.getString(cursor
                        .getColumnIndexOrThrow(good_id)));
                map.put(good_name, cursor.getString(cursor
                        .getColumnIndexOrThrow(good_name)));
                occurlist.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        //Log.i("occulist", occurlist + "");

        return occurlist;
    }

    //--------------- Get Basis -------------//
    public ArrayList<String> getPickUpBooking() {
        // TODO Auto-generated method stub
        ArrayList<String> occurlist = new ArrayList<String>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + TABLE_PICKUP_BOOKING;

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                occurlist.add(cursor.getString(cursor
                        .getColumnIndexOrThrow(good_name)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        //Log.i("occulist", occurlist + "");

        return occurlist;
    }

    /*------------------------------MBG Booking Basis-------------------------------------------*/
    public ArrayList<String> getPickUpBookings() {
        // TODO Auto-generated method stub
        ArrayList<String> occurlist = new ArrayList<String>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + TABLE_PICKUP_BOOKING + " WHERE " + good_name + " = 'PAID'";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                occurlist.add(cursor.getString(cursor.getColumnIndexOrThrow(good_name)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return occurlist;
    }


    /*---------------------------Sundry Basis---------------------------------*/
    public ArrayList<String> getSundryBookings() {
        ArrayList<String> occurlist = new ArrayList<>();

        // Select All Query (fetch PAID and FOD both)
        String selectQuery = "SELECT * FROM " + TABLE_PICKUP_BOOKING +
                " WHERE " + good_name + " IN ('PAID','FOD','BOD')";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                occurlist.add(cursor.getString(cursor.getColumnIndexOrThrow(good_name)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return occurlist;
    }



    //--------------- Get Basis code -------------//
    public String getPickUpBasisCode(String basis) {
        // TODO Auto-generated method stub
        String basisCode = null;
        // Select All Query
        String selectQuery = "SELECT * FROM " + TABLE_PICKUP_BOOKING + " WHERE " + good_name + " = '" + basis + "'";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            basisCode = cursor.getString(cursor.getColumnIndexOrThrow(good_id));
        }

        cursor.close();
        //Log.i("occulist", occurlist + "");

        return basisCode;
    }

    //--------------- Get Basis with condition --------------//
    public ArrayList<String> getPickUpBasisWithCondition(String flag) {
        // TODO Auto-generated method stub
        ArrayList<String> occurlist = new ArrayList<String>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + TABLE_PICKUP_BOOKING + " WHERE " + counter_bkg_flag + " = '" + flag + "' ";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                occurlist.add(cursor.getString(cursor
                        .getColumnIndexOrThrow(good_name)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        //Log.i("occulist", occurlist + "");

        return occurlist;
    }

    public ArrayList<HashMap<String, String>> getPickUpSubmit() {
        // TODO Auto-generated method stub
        ArrayList<HashMap<String, String>> occurlist = new ArrayList<HashMap<String, String>>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + TABLE_PICKUP_SUBMIT;

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<String, String>();

                map.put(pickup_CustCode, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_CustCode)));
                map.put(pickup_docketNo, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_docketNo)));
                map.put(pickup_pinNo, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_pinNo)));
                map.put(pickup_dlyStatus, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_dlyStatus)));
                map.put(pickup_basis, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_basis)));
                map.put(pickup_totalPAkt, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_totalPAkt)));
                map.put(pickup_actualWT, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_actualWT)));
                map.put(pickup_chargeWT, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_chargeWT)));
                map.put(pickup_FRT, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_FRT)));
                map.put(pickup_totalFRT, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_totalFRT)));
                map.put(pickup_goodCode, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_goodCode)));
                map.put(pickup_attachment, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_attachment)));
                map.put(pickup_cod, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_cod)));
                map.put(pickup_codAMT, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_codAMT)));
                map.put(pickup_permit, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_permit)));
                map.put(pickup_label, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_label)));
                map.put(pickup_flag,
                        cursor.getString(cursor.getColumnIndexOrThrow(pickup_flag)));
                map.put(pickup_branch,
                        cursor.getString(cursor.getColumnIndexOrThrow(pickup_branch)));
                map.put(pickup_divCode,
                        cursor.getString(cursor.getColumnIndexOrThrow(pickup_divCode)));
                map.put(pickup_cneeMobile,
                        cursor.getString(cursor.getColumnIndexOrThrow(pickup_cneeMobile)));
                map.put(pickup_message,
                        cursor.getString(cursor.getColumnIndexOrThrow(pickup_message)));
                // Edit @ Navdeep Singh
                map.put(PICKUP_CNOR_MOB, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_CNOR_MOB)));
                map.put(PICKUP_INVOICE_VALUE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_INVOICE_VALUE)));

                map.put(PICKUP_LOC_LAT, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_LOC_LAT)));
                map.put(PICKUP_LOC_LON, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_LOC_LON)));
                map.put(PICKUP_LOC_ADDRESS, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_LOC_ADDRESS)));
                map.put(PICKUP_LOC_IMEI, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_LOC_IMEI)));
                map.put(PICKUP_LOC_DATE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_LOC_DATE)));
                // Add TBB flag
                map.put(pickup_cust_tbb, cursor.getString(cursor.getColumnIndexOrThrow(pickup_cust_tbb)));
                // is an e-Sticker
                map.put(PICKUP_IS_E_STICKER, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_IS_E_STICKER)));
                map.put(PICKUP_CNEE_NAME, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_CNEE_NAME)));
                map.put(PICKUP_INVOICE_DATE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_INVOICE_DATE)));

                map.put(PICKUP_INVOICE_NO_FLAG, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_INVOICE_NO_FLAG)));
                map.put(PICKUP_INVOICE_NO_OFFLINE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_INVOICE_NO_OFFLINE)));
                map.put(pickup_id, cursor.getString(cursor.getColumnIndexOrThrow(pickup_id)));
                map.put(PICKUP_CUST_NAME, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_CUST_NAME)));
                map.put(PICKUP_CUST_TYPE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_CUST_TYPE)));

                // Extra pickup charges - PAID/FOD
                map.put(PICKUP_FUEL_SURCHARGE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_FUEL_SURCHARGE)));
                map.put(PICKUP_DKT_BASIC, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_DKT_BASIC)));
                map.put(PICKUP_FOV, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_FOV)));
                map.put(PICKUP_HANDLING, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_HANDLING)));
                map.put(PICKUP_FOD_SERVICABLE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_FOD_SERVICABLE)));
                map.put(PICKUP_COD_SERVICABLE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_COD_SERVICABLE)));
                map.put(PICKUP_ODA, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_ODA)));
                map.put(PICKUP_MISC, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_MISC)));
                map.put(PICKUP_SUBTOTAL, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_SUBTOTAL)));
                map.put(PICKUP_GST, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_GST)));
                map.put(PICKUP_GRAND_TOTAL, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_GRAND_TOTAL)));


                // Adding DSR to list
                occurlist.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        //Log.i("occulist", occurlist + "");
        return occurlist;
    }

    public ArrayList<HashMap<String, String>> getPickUpDocketProposed(String pickupId) {
        // TODO Auto-generated method stub
        ArrayList<HashMap<String, String>> occurlist = new ArrayList<HashMap<String, String>>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + TABLE_PICKUP_SUBMIT + " WHERE " + pickup_id + "='" + pickupId + "'";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {

            do {
                HashMap<String, String> map = new HashMap<String, String>();

                map.put(pickup_CustCode, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_CustCode)));
                map.put(pickup_docketNo, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_docketNo)));
                map.put(pickup_pinNo, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_pinNo)));
                map.put(pickup_dlyStatus, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_dlyStatus)));
                map.put(pickup_basis, cursor.getString(cursor.getColumnIndexOrThrow(pickup_basis)));
                map.put(pickup_totalPAkt, cursor.getString(cursor.getColumnIndexOrThrow(pickup_totalPAkt)));
                map.put(pickup_actualWT, cursor.getString(cursor.getColumnIndexOrThrow(pickup_actualWT)));
                map.put(pickup_chargeWT, cursor.getString(cursor.getColumnIndexOrThrow(pickup_chargeWT)));
                map.put(pickup_totalFRT, cursor.getString(cursor.getColumnIndexOrThrow(pickup_totalFRT)));
                map.put(pickup_FRT, cursor.getString(cursor.getColumnIndexOrThrow(pickup_FRT)));
                map.put(pickup_goodCode, cursor.getString(cursor.getColumnIndexOrThrow(pickup_goodCode)));
                map.put(pickup_attachment, cursor.getString(cursor.getColumnIndexOrThrow(pickup_attachment)));
                map.put(pickup_cod, cursor.getString(cursor.getColumnIndexOrThrow(pickup_cod)));
                map.put(pickup_codAMT, cursor.getString(cursor.getColumnIndexOrThrow(pickup_codAMT)));
                map.put(pickup_permit, cursor.getString(cursor.getColumnIndexOrThrow(pickup_permit)));
                map.put(pickup_label, cursor.getString(cursor.getColumnIndexOrThrow(pickup_label)));
                map.put(pickup_flag, cursor.getString(cursor.getColumnIndexOrThrow(pickup_flag)));
                map.put(pickup_branch, cursor.getString(cursor.getColumnIndexOrThrow(pickup_branch)));
                map.put(pickup_divCode, cursor.getString(cursor.getColumnIndexOrThrow(pickup_divCode)));
                map.put(pickup_cneeMobile, cursor.getString(cursor.getColumnIndexOrThrow(pickup_cneeMobile)));
                map.put(pickup_message, cursor.getString(cursor.getColumnIndexOrThrow(pickup_message)));
                // Edit @ Navdeep Singh
                map.put(PICKUP_CNOR_MOB, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_CNOR_MOB)));
                map.put(PICKUP_INVOICE_VALUE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_INVOICE_VALUE)));
                map.put(PICKUP_IS_E_STICKER, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_IS_E_STICKER)));
                map.put(PICKUP_CNEE_NAME, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_CNEE_NAME)));
                map.put(PICKUP_INVOICE_DATE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_INVOICE_DATE)));

                map.put(PICKUP_INVOICE_NO_FLAG, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_INVOICE_NO_FLAG)));
                map.put(PICKUP_INVOICE_NO_OFFLINE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_INVOICE_NO_OFFLINE)));
                map.put(PICKUP_CUST_TYPE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_CUST_TYPE)));

                // Adding DSR to list
                occurlist.add(map);

                //Log.d(TAG, "getPickUpDocket:==================> " + occurlist.toString());
            } while (cursor.moveToNext());
        }
        cursor.close();
        Log.i("occulist", occurlist + "");

        return occurlist;
    }

    public ArrayList<HashMap<String, String>> getPickUpDocket(String Docket) {
        // TODO Auto-generated method stub
        ArrayList<HashMap<String, String>> occurlist = new ArrayList<HashMap<String, String>>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + TABLE_PICKUP_SUBMIT + " WHERE " + pickup_docketNo + "='" + Docket + "'";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {

            do {
                HashMap<String, String> map = new HashMap<String, String>();

                map.put(pickup_CustCode, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_CustCode)));
                map.put(pickup_docketNo, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_docketNo)));
                map.put(pickup_pinNo, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_pinNo)));
                map.put(pickup_dlyStatus, cursor.getString(cursor
                        .getColumnIndexOrThrow(pickup_dlyStatus)));
                map.put(pickup_basis, cursor.getString(cursor.getColumnIndexOrThrow(pickup_basis)));
                map.put(pickup_totalPAkt, cursor.getString(cursor.getColumnIndexOrThrow(pickup_totalPAkt)));
                map.put(pickup_actualWT, cursor.getString(cursor.getColumnIndexOrThrow(pickup_actualWT)));
                map.put(pickup_chargeWT, cursor.getString(cursor.getColumnIndexOrThrow(pickup_chargeWT)));
                map.put(pickup_totalFRT, cursor.getString(cursor.getColumnIndexOrThrow(pickup_totalFRT)));
                map.put(pickup_FRT, cursor.getString(cursor.getColumnIndexOrThrow(pickup_FRT)));
                map.put(pickup_goodCode, cursor.getString(cursor.getColumnIndexOrThrow(pickup_goodCode)));
                map.put(pickup_attachment, cursor.getString(cursor.getColumnIndexOrThrow(pickup_attachment)));
                map.put(pickup_cod, cursor.getString(cursor.getColumnIndexOrThrow(pickup_cod)));
                map.put(pickup_codAMT, cursor.getString(cursor.getColumnIndexOrThrow(pickup_codAMT)));
                map.put(pickup_permit, cursor.getString(cursor.getColumnIndexOrThrow(pickup_permit)));
                map.put(pickup_label, cursor.getString(cursor.getColumnIndexOrThrow(pickup_label)));
                map.put(pickup_flag, cursor.getString(cursor.getColumnIndexOrThrow(pickup_flag)));
                map.put(pickup_branch, cursor.getString(cursor.getColumnIndexOrThrow(pickup_branch)));
                map.put(pickup_divCode, cursor.getString(cursor.getColumnIndexOrThrow(pickup_divCode)));
                map.put(pickup_cneeMobile, cursor.getString(cursor.getColumnIndexOrThrow(pickup_cneeMobile)));
                map.put(pickup_message, cursor.getString(cursor.getColumnIndexOrThrow(pickup_message)));
                // Edit @ Navdeep Singh
                map.put(PICKUP_CNOR_MOB, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_CNOR_MOB)));
                map.put(PICKUP_INVOICE_VALUE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_INVOICE_VALUE)));
                map.put(PICKUP_IS_E_STICKER, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_IS_E_STICKER)));
                map.put(PICKUP_CNEE_NAME, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_CNEE_NAME)));
                map.put(PICKUP_INVOICE_DATE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_INVOICE_DATE)));

//                map.put(PICKUP_INVOICE_NO_FLAG, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_INVOICE_NO_FLAG)));
//                map.put(PICKUP_INVOICE_NO_OFFLINE, cursor.getString(cursor.getColumnIndexOrThrow(PICKUP_INVOICE_NO_OFFLINE)));

                // Adding DSR to list
                occurlist.add(map);

                //Log.d(TAG, "getPickUpDocket:==================> " + occurlist.toString());
            } while (cursor.moveToNext());
        }
        cursor.close();
        Log.i("occulist", occurlist + "");

        return occurlist;
    }

    public boolean updatePickMessage(String docket_no, String message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues content = new ContentValues();
        content.put(pickup_message, message);
        String check = pickup_docketNo + "='" + docket_no + "'";
        boolean value = db.update(TABLE_PICKUP_SUBMIT, content, check, null) > 0;
        db.close();
        return value;
    }

    public boolean updatePickMessageById(String pickupId, String message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues content = new ContentValues();
        content.put(pickup_message, message);
        String check = pickup_id + "='" + pickupId + "'";
        boolean value = db.update(TABLE_PICKUP_SUBMIT, content, check, null) > 0;
        db.close();
        return value;
    }


    public boolean add_int_docket(String docket_details, byte[] image) {


        SQLiteDatabase db = this.getWritableDatabase();
        String sql = "INSERT INTO ACCOUNTS (docket_details,docket_image) VALUES(?,?)";
        SQLiteStatement insertStmt = db.compileStatement(sql);
        insertStmt.clearBindings();
        insertStmt.bindString(1, docket_details);
        insertStmt.bindBlob(2, image);
        insertStmt.executeInsert();
        db.close();
        return true;
    }

    public boolean deletedocketid(String docketno) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean b = db.delete(TABLE_NAME, KEY_FIRST_DC + "=" + docketno,
                null) > 0;
        db.close();
        return b;
    }


    ////HArmanTest

    public String getAllCards() {
        // TODO Auto-generated method stub
        ArrayList<HashMap<String, String>> occurlist = new ArrayList<HashMap<String, String>>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_NAME;

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {

            do {
                HashMap<String, String> map = new HashMap<String, String>();


                map.put("id",
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_LAST_DWB)));
                map.put("idqq",
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_FIRST_DC)));
                map.put("id2",
                        cursor.getString(cursor.getColumnIndexOrThrow(MR_NO)));

				/*KEY_FIRST_DC + " TEXT," + KEY_LAST_DWB + " TEXT," + MR_NO + " TEXT," + MR_DT + " TEXT," + 
                MR_AMOUNT + " TEXT,"  + COMM_AMT + " TEXT," + DWB_BOOKING_BASIS + " TEXT," +
		ACTUAL_WEIGHT + " TEXT," + CHARGED_WEIGHT + " TEXT," + TOT_PKGS + " TEXT," + 
				TOT_FREIGHT + " TEXT," + COD_YN + " TEXT," + COD_AMT + " TEXT," + Decode_Code + "TEXT" +*/
                /*
                 * contact.setID(Integer.parseInt(cursor.getString(0)));
                 * contact.setName(cursor.getString(1));
                 * contact.setPhoneNumber(cursor.getString(2));
                 */// Adding contact to list
                occurlist.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        //Log.i("HArman occulist", occurlist + "");

        return "";
    }

    /*   ----------------------All Delivery data comes by this method-------------------- */
    @Override
    public void addNameVO(dc_dwb_Class name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(KEY_FIRST_DC, name.getLastName()); // First Name
        values.put(KEY_LAST_DWB, name.getFirstName()); // Last Name
        values.put(MR_NO, name.getMR_NO());
        values.put(MR_DT, name.getMR_DT());
        values.put(MR_AMOUNT, name.getMR_AMOUNT());
        values.put(COMM_AMT, name.getCOMM_AMT());
        values.put(DWB_BOOKING_BASIS, name.getDWB_BOOKING_BASIS());
        values.put(ACTUAL_WEIGHT, name.getACTUAL_WEIGHT());
        values.put(CHARGED_WEIGHT, name.getCHARGED_WEIGHT());
        values.put(TOT_PKGS, name.getTOT_PKGS());
        values.put(TOT_FREIGHT, name.getTOT_FREIGHT());
        values.put(COD_YN, name.getCOD_YN());
        values.put(COD_AMT, name.getCOD_AMT());

        values.put(CUST_CODE, name.getCUST_CODE());
        values.put(CUST_MOBILE, name.getCUST_MOBILE());
        values.put(KEY_OTP_DEL_VERIFY, name.getOTP_VALUE());
        values.put(KEY_CNEEMOBILE_VALUE, name.getCNEEMOBILE_VALUE());
        values.put(KEY_FEEDBACK_VALUE, name.getFEEDBACK_VALUE());
        values.put(KEY_DC_DATE_VALUE, name.getDC_DATE_VALUE());
        values.put(KEY_ID_PROOF_FLAG, name.getID_PROOF_Flag());
        values.put(KEY_POD_IMG_FLAG, name.getPOD_IMG_Flag());
        values.put(KEY_Wheel_Type_FLAG, name.getWheel_Flag());

        Log.d(TAG, "addNameVO:==================> " + values.toString());
        // Inserting Row
        long indicatior = db.insert(TABLE_NAME, null, values);

        Log.d(TAG, "addNameVO: ======> " + indicatior);
        // Closing database connection
        db.close();
    }


    public void addbadetail(BA_Entity add) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Dwb_no, add.getDwb_no());
        values.put(Tot_pkgs, add.gettot_pkgs());
        values.put(Weight, add.getweight());
        values.put(Basis, add.getbasis());
        values.put(Tot_frt, add.gettot_frt());
        values.put(Exception_code, add.getexception_code());
        values.put(Remarks, add.getremarks());
        values.put(Dly_status, add.getdly_status());
        values.put(Short_pkt, add.getshort_pkt());
        values.put(Damage_amt, add.getdamage_amt());
        values.put(Dlvd_to, add.getdlvd_to());
        values.put(Mobile_no, add.getmobile_no());
        values.put(Tot_cod_collect, add.gettot_cod_collect());
        values.put(Tot_pod_colect, add.gettot_pod_colect());
        values.put(Cod_amt, add.getcod_amt());
        values.put(Fod_amt, add.getfod_amt());
        values.put(Recv_amt, add.getrecv_amt());
        values.put(PILFERAGE_AMT, add.getpILFERAGE_AMT());
        values.put(Imagename, add.getBitmap());
        values.put(File_name, add.getfile_name());
        values.put(Brn, add.getbrn());

        db.insert(BA_TABLE, null, values);
        // Closing database connection
        db.close();
        //db.getPath();
        //exportDB();
        //Log.e("BA", values.toString());
    }

    public void addNameDecode(Decode_Activity decode) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Decode_Code, decode.getdecodeName()); // First Name

        db.insert(DECODE_TABLE, null, values);

        db.close();

    }
//change
    @Override
    public dc_dwb_Class getNameVO(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME, new String[]
                        {
                                KEY_ID,
                                KEY_FIRST_DC, KEY_LAST_DWB, MR_NO, MR_DT, MR_AMOUNT, COMM_AMT, DWB_BOOKING_BASIS, ACTUAL_WEIGHT, CHARGED_WEIGHT,
                                TOT_PKGS, TOT_FREIGHT, COD_YN, COD_AMT}, KEY_ID + "=?",
                new String[]
                        {
                                String.valueOf(id)
                        }, null, null, null, null);
        if (cursor != null)
            cursor.moveToFirst();
        dc_dwb_Class nameVO = new dc_dwb_Class(Integer.parseInt(cursor.getString(0)),
                cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4),
                cursor.getString(5), cursor.getString(6), cursor.getString(7), cursor.getString(8),
                cursor.getString(9), cursor.getString(10), cursor.getString(11), cursor.getString(12),
                cursor.getString(13), cursor.getString(14),
                cursor.getString(15), cursor.getString(16), cursor.getString(17), cursor.getString(18),
                cursor.getString(19), cursor.getString(20),cursor.getString(21),cursor.getString(22));
        // return nameVO
        Log.d(TAG, "getNameVO1:================> " + nameVO.toString());
        db.close();
        return nameVO;
    }

    public Decode_Activity getDecodeName(int d_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(DECODE_TABLE, new String[]
                        {
                                D_ID,
                                Decode_Code}, D_ID + "=?",
                new String[]
                        {
                                String.valueOf(d_id)
                        }, null, null, null, null);
        if (cursor != null)
            cursor.moveToFirst();
        Decode_Activity decodenameVO = new Decode_Activity(Integer.parseInt(cursor.getString(0)),
                cursor.getString(1));
        // return nameVO
        //Log.d("IDNAME", decodenameVO.toString());
        return decodenameVO;
    }

    Contact getContact(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(PICKUP_DOCKET, new String[]{KEY_ID,
                        dwb_code, div_code}, KEY_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null, null);
        if (cursor != null)
            cursor.moveToFirst();

        Contact contact = new Contact(Integer.parseInt(cursor.getString(0)),
                cursor.getString(1), cursor.getString(2));
        // return contact
        return contact;
    }


    public void addPickupDocket(String divCode, String docketCode, String custCode) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(div_code, divCode);
        values.put(dwb_code, docketCode);
        values.put(cust_code, custCode);

        Log.d(TAG, "addPickupDocket:===========> " + values.toString());
        // Inserting Row
        db.insert(PICKUP_DOCKET, null, values);
        db.close(); // Closing database connection
    }


    public void deleteAllPickUpDocket() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + PICKUP_DOCKET);

        db.close();
    }

    public void deleteAllInvoice() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_PICKUP_INVOICE);
        db.close();
    }

    public void deletePickUpGoods() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_PICKUP_GOODS);

        db.close();

    }

    public BA_Entity retriveEmpDetails() throws SQLException {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cur = db.query(BA_TABLE, new String[]{Imagename}, null, null, null, null, null, null);
        if (cur.moveToFirst()) {
            byte[] blob = cur.getBlob(cur.getColumnIndex(Imagename));
//			String name = cur.getString(cur.getColumnIndex(EMP_NAME));
//			int age = cur.getInt(cur.getColumnIndex(EMP_AGE));
            cur.close();
            //return new BA_Entity(Utility.getPhoto(blob));
            return new BA_Entity(Utility.getPhoto(blob));
        }
        cur.close();
        return null;
    }

    /*   ----------------------All Delivery data comes by this method-------------------- */
    public ArrayList<String> getAllNameVO1(String dwbdata) {
        ArrayList<String> nameVoList1 = new ArrayList<String>();
        //String selectQuery = "SELECT  KEY_ID,KEY_FIRST_DC,KEY_LAST_DWB FROM" + TABLE_NAME ;
//        String selectQuery = "SELECT id,mrno,mrdt,mramt,commt,bookingbasis,actwt,chrwt,totpkg,frt, totfrt,codyes,codamt FROM " + TABLE_NAME + " where dcno = '" + dwbdata + "'";
        String selectQuery = "SELECT id,mrno,mrdt,mramt,commt,bookingbasis,actwt,chrwt,totpkg, " +
                "totfrt,codyes,codamt,cust_code,cust_mobile,OTP,cnee_mobile," +
                "feedback,dc_date,id_proof_flag, pod_proof_flag, Wheel_flag  FROM " + TABLE_NAME + " where dcno = '" + dwbdata + "'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                //nameVoList1.setID(Integer.parseInt(cursor.getString(0)));
                nameVoList1.add(cursor.getString(0));
                nameVoList1.add(cursor.getString(1));
                nameVoList1.add(cursor.getString(2));
                nameVoList1.add(cursor.getString(3));
                nameVoList1.add(cursor.getString(4));
                nameVoList1.add(cursor.getString(5));
                nameVoList1.add(cursor.getString(6));
                nameVoList1.add(cursor.getString(7));
                nameVoList1.add(cursor.getString(8));
                nameVoList1.add(cursor.getString(9));
                nameVoList1.add(cursor.getString(10));
                nameVoList1.add(cursor.getString(11));
                nameVoList1.add(cursor.getString(12));
                nameVoList1.add(cursor.getString(13));
                nameVoList1.add(cursor.getString(14));
                nameVoList1.add(cursor.getString(15));
                nameVoList1.add(cursor.getString(16));
                nameVoList1.add(cursor.getString(17));
                nameVoList1.add(cursor.getString(18));
                nameVoList1.add(cursor.getString(19));
                nameVoList1.add(cursor.getString(20));

                Log.d("Name{}", nameVoList1.toString());
            } while (cursor.moveToNext());
        }

        Log.d(TAG, "getAllNameVO1:==============> " + nameVoList1.toString());
        // return NameVO list
        cursor.close();
        return nameVoList1;

    }

    ////// get  DWB NO from internal DB
    public ArrayList<String> getAllNameVO(String dc) {
        ArrayList<String> nameVoList = new ArrayList<String>();

        String selectQuery = "SELECT  dcno FROM " + TABLE_NAME + " where dwbno = '" + dc + "'";

        //Log.e("selectQuery", selectQuery);
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                nameVoList.add(cursor.getString(0));

                //Log.d("Name{}", nameVoList.toString());
            } while (cursor.moveToNext());
        }
        Log.d(TAG, "getAllNameVOForFlag:========> " + nameVoList.toString());
        // return NameVO list
        cursor.close();
        return nameVoList;


    }

    //	KEY_FIRST_DC, KEY_LAST_DWB, MR_NO1, MR_DT1, MR_AMOUNT1, COMM_AMT1, DWB_BOOKING_BASIS1,
    //ACTUAL_WEIGHT1, CHARGED_WEIGHT1,
//	TOT_PKGS1, TOT_FREIGHT1, COD_YN1, COD_AMT1}, KEY_ID + "=?",
    public List<dc_dwb_Class> getAllNameVOdwb() {
        List<dc_dwb_Class> nameVoList = new ArrayList<dc_dwb_Class>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_NAME;
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                dc_dwb_Class nameVO = new dc_dwb_Class();
                nameVO.setId(Integer.parseInt(cursor.getString(0)));
                nameVO.setFirstName(cursor.getString(2));//2
                nameVO.setLastName(cursor.getString(1));//1
                nameVO.setMR_NO(cursor.getString(3));
                nameVO.setMR_DT(cursor.getString(4));
                nameVO.setMR_AMOUNT(cursor.getString(5));
                nameVO.setCOMM_AMT(cursor.getString(6));
                nameVO.setDWB_BOOKING_BASIS(cursor.getString(7));
                nameVO.setACTUAL_WEIGHT(cursor.getString(8));
                nameVO.setCHARGED_WEIGHT(cursor.getString(9));
                nameVO.setTOT_PKGS(cursor.getString(10));
                nameVO.setTOT_FREIGHT(cursor.getString(11));
                nameVO.setCOD_YN(cursor.getString(12));
                nameVO.setCOD_AMT(cursor.getString(13));

                nameVO.setCUST_CODE(cursor.getString(15));
                nameVO.setCUST_MOBILE(cursor.getString(16));
                nameVO.setOTP_VALUE(cursor.getString(17));
                nameVO.setCNEEMOBILE_VALUE(cursor.getString(18));
                nameVO.setFEEDBACK_VALUE(cursor.getString(19));
                nameVO.setDC_DATE_VALUE(cursor.getString(20));
                // Adding NameVO to list
                nameVoList.add(nameVO);
            } while (cursor.moveToNext());
            Log.d("Name{}", nameVoList.toString());
        }
        Log.d(TAG, "getAllNameVOdwb:=========> " + nameVoList.toString());
        // return NameVO list
        cursor.close();
        return nameVoList;
    }

    /*
      Created BY DEV
    */
    public String getPODFlag(String DWB_Num , String DC_Num) {
        SQLiteDatabase db = this.getReadableDatabase();
        String podFlag = "N"; // Default value

        // Trim values before passing them
        DC_Num = DC_Num.trim();
        DWB_Num = DWB_Num.trim();

        String query = "SELECT pod_proof_flag FROM DC_DWB WHERE TRIM(dwbno) = ? AND TRIM(dcno) = ?";
        Cursor cursor = db.rawQuery(query, new String[]{DWB_Num, DC_Num});

        Log.d("SQL_QUERY", "Executing: " + query + " with values: [" + DWB_Num + ", " + DC_Num + "]");

        if (cursor != null && cursor.moveToFirst()) {
            podFlag = cursor.getString(0);  // Get pod_proof_flag value
        }

        if (cursor != null) cursor.close();
        db.close();

        return podFlag;
    }






    public List<Contact> getContacts() {
        List<Contact> namedwb = new ArrayList<Contact>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + PICKUP_DOCKET;
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                Contact nameVO = new Contact();
                String userType = Util.getStringPreferences(App.context, Util.PREFS_SESSION_USER_TYPE, "");

                // C is for Counter/BRN BKG, for branch registeration
//                if (userType.equalsIgnoreCase("C")) {
                nameVO.setID(Integer.parseInt(cursor.getString(cursor.getColumnIndex(KEY_ID))));
                nameVO.setName(cursor.getString(cursor.getColumnIndexOrThrow(div_code)));
                nameVO.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(dwb_code)));
//                }
//                else {
//                    nameVO.setID(Integer.parseInt(cursor.getString(0)));
//                    nameVO.setName(cursor.getString(1));
//                    nameVO.setPhoneNumber(cursor.getString(2));
//                }
                namedwb.add(nameVO);
            } while (cursor.moveToNext());
        }
        // return NameVO list
        //Log.d(TAG, "getContacts:=========> " + namedwb.toString());
        cursor.close();
        return namedwb;
    }

    public ArrayList<HashMap<String, String>> getPickupDocket() {
        ArrayList<HashMap<String, String>> namedwb = new ArrayList<HashMap<String, String>>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + PICKUP_DOCKET;
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> nameVO = new HashMap<>();
                //nameVO.put(key, value)(Integer.parseInt(cursor.getString(0)));
                nameVO.put(div_code, cursor.getString(1));
                nameVO.put(dwb_code, cursor.getString(2));
                nameVO.put(cust_code, cursor.getString(3));
                namedwb.add(nameVO);
            } while (cursor.moveToNext());
            //Log.d(TAG, "getPickupDocket:==========> " + namedwb.toString());
        }
        // return NameVO list
        cursor.close();
        return namedwb;
    }

    public ArrayList<HashMap<String, String>> getPickupDocketAutoSplitAuto() {
        ArrayList<HashMap<String, String>> namedwb = new ArrayList<>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + PICKUP_DOCKET + " WHERE " + cust_code + " !='NF'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> nameVO = new HashMap<>();
                //nameVO.put(key, value)(Integer.parseInt(cursor.getString(0)));
                nameVO.put(div_code, cursor.getString(1));
                nameVO.put(dwb_code, cursor.getString(2));
                nameVO.put(cust_code, cursor.getString(3));
                namedwb.add(nameVO);
            } while (cursor.moveToNext());
            // Log.d(TAG, "getPickupDocketAutoSplitAuto:==========> " + namedwb.toString());
        }
        // return NameVO list
        cursor.close();
        return namedwb;
    }

    public ArrayList<HashMap<String, String>> getPickupDocketAutoSplitManual() {
        ArrayList<HashMap<String, String>> namedwb = new ArrayList<>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + PICKUP_DOCKET + " WHERE " + cust_code + "='NF'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> nameVO = new HashMap<>();
                //nameVO.put(key, value)(Integer.parseInt(cursor.getString(0)));
                nameVO.put(div_code, cursor.getString(1));
                nameVO.put(dwb_code, cursor.getString(2));
                nameVO.put(cust_code, cursor.getString(3));
                namedwb.add(nameVO);
            } while (cursor.moveToNext());
            // Log.d(TAG, "getPickupDocketAutoSplitManual:==========> " + namedwb.toString());
        }
        // return NameVO list
        cursor.close();
        return namedwb;
    }

    public ArrayList<DivisionJava> getPickupDivisions() {
        ArrayList<DivisionJava> divisions = new ArrayList<DivisionJava>();
        // Select All Query
        String selectQuery = "SELECT * FROM " + PICKUP_DOCKET;
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                DivisionJava nameVO = new DivisionJava(cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3));
                divisions.add(nameVO);
            } while (cursor.moveToNext());
            // Log.d(TAG, "getPickupDivisions:==========> " + divisions.toString());
        }
        db.close();
        return divisions;
    }


    public String getPickupDocket(String DocketNo) {
        String divCode = "";

        String selectQuery = "SELECT * FROM " + PICKUP_DOCKET + " WHERE " + dwb_code + "='" + DocketNo + "'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            divCode = cursor.getString(cursor
                    .getColumnIndexOrThrow(div_code));
        }
        cursor.close();
        return divCode;
    }

    public List<String> getCustwiseDockets(String custCode) {
        List<String> docketLst = new ArrayList<String>();
        //docketLst.add("-- SELECT DWB --");
        String selectQuery = "SELECT * FROM " + PICKUP_DOCKET + " WHERE " + cust_code + "='" + custCode + "'";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        while (cursor.moveToNext()) {
            String docketNo = cursor.getString(cursor.getColumnIndexOrThrow(dwb_code));
            docketLst.add(docketNo);
        }
        cursor.close();
        return docketLst;
    }

    ////
    public ArrayList<String> getAllDecode() {
        ArrayList<String> nameVoList = new ArrayList<String>();

        String selectQuery = "SELECT  * FROM " + DECODE_TABLE;

        //Log.e("selectQuery", selectQuery);
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                nameVoList.add(cursor.getString(0));

                //Log.d("Decode{}", nameVoList.toString());
            } while (cursor.moveToNext());
        }
        //Log.d("Decode{}", "no cusrsure");
        // return NameVO list
        cursor.close();
        return nameVoList;
    }


//	public List<Decode_Activity> getAllNameDecode() 
//	{
//		List<Decode_Activity> nameVoList = new ArrayList<Decode_Activity>();
//		// Select All Query
//		String selectQuery = "SELECT  * FROM " + DECODE_TABLE;
//		SQLiteDatabase db = this.getWritableDatabase();
//		Cursor cursor = db.rawQuery(selectQuery, null);
//		// looping through all rows and adding to list
//		if (cursor.moveToFirst()) 
//		{
//			do {
//				Decode_Activity nameVO = new Decode_Activity();
//				nameVO.setId(Integer.parseInt(cursor.getString(0)));
//				nameVO.setdecodeName(cursor.getString(1));
//				
//				// Adding NameVO to list
//				nameVoList.add(nameVO);
//			} while (cursor.moveToNext());
//			//Log.d("Name{}", nameVoList.toString());
//		}
//		// return NameVO list
//		return nameVoList;
//	}
    ///


    @Override
    public int getNameVOCount() {
        String countQuery = "SELECT * FROM " + TABLE_NAME;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        cursor.close();
        // return count
        return cursor.getCount();
    }

    @Override
    public int updateNameVO(dc_dwb_Class name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_FIRST_DC, name.getFirstName());
        values.put(KEY_LAST_DWB, name.getLastName());
        values.put(MR_NO, name.getMR_NO());
        values.put(MR_DT, name.getMR_DT());
        values.put(MR_AMOUNT, name.getMR_AMOUNT());
        values.put(COMM_AMT, name.getCOMM_AMT());
        values.put(DWB_BOOKING_BASIS, name.getDWB_BOOKING_BASIS());
        values.put(ACTUAL_WEIGHT, name.getACTUAL_WEIGHT());
        values.put(CHARGED_WEIGHT, name.getCHARGED_WEIGHT());
        values.put(TOT_PKGS, name.getTOT_PKGS());
        values.put(TOT_FREIGHT, name.getTOT_FREIGHT());
        values.put(COD_YN, name.getCOD_YN());
        values.put(COD_AMT, name.getCOD_AMT());
        values.put(CUST_CODE, name.getCUST_CODE());
        values.put(CUST_MOBILE, name.getCUST_MOBILE());
        // updating row
        return db.update(TABLE_NAME, values, KEY_ID + " = ?",
                new String[]
                        {
                                String.valueOf(name.getId())
                        });
    }


    @Override
    public void deleteNameVO(dc_dwb_Class name) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, KEY_ID + " = ?",
                new String[]{String.valueOf(name.getId())});
        db.close();
    }

    @Override
    public void deleteAllNames() {
        SQLiteDatabase db = this.getWritableDatabase();
        //db.delete(TABLE_NAME, null, null);
        db.execSQL("DELETE FROM " + TABLE_NAME);
        db.close();
    }

/*    public void deleteDecode(Decode_Activity dwbname) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(DWB_Detail, D_ID + " = ?",
                new String[]{String.valueOf(dwbname.getId())});
        db.close();
    }

    public void deleteAllDecode() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(DWB_Detail, null, null);
        db.close();
    }*/

    public void delete_byID(String dwbid) {
        //String selectQuery ="DELETE FROM " + TABLE_NAME + " WHERE dwbno = '"+dwbid+"'";
        //String selectQuery = "SELECT  dcno FROM " + TABLE_NAME +" where dwbno = '"+dwbdl+"'";
        SQLiteDatabase db = this.getWritableDatabase();
        //db.delete(TABLE_NAME, KEY_FIRST_DC +" where dcno ='"+dwbdl+"'", null);

        db.execSQL("DELETE FROM " + TABLE_NAME + " WHERE dcno = '" + dwbid + "'");
        ////Log.e("Delete", "delete");
        db.close();
    }

    public void execSQL(String strSQL) {
        // TODO Auto-generated method stub

    }

    @Override
    public List<dc_dwb_Class> getAllNameVO() {
        // TODO Auto-generated method stub
        return null;
    }

    ////////////////---------------------/////////////////////////////

    public String getDivisionCodeDocketNoWise(String codeNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        String divName = "N";
        try {

            String pickupDivQuery = "SELECT " + DBHandler_Delivery.PICKUP_DIV_NAME + " FROM " + DBHandler_Delivery.TABLE_PICKUP_DIV + " WHERE " + DBHandler_Delivery.PICKUP_DIV_VALUE + " = " + codeNo;
            Cursor pickupDivCurs = db.rawQuery(pickupDivQuery, null);
            while (pickupDivCurs.moveToNext()) {
                divName = pickupDivCurs.getString(pickupDivCurs.getColumnIndex(DBHandler_Delivery.PICKUP_DIV_NAME));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
        return divName;
    }

    public void deleteAllDivisionCode() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_PICKUP_DIV);
        db.close();
    }


}
