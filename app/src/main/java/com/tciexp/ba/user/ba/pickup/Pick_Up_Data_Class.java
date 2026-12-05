package com.tciexp.ba.user.ba.pickup;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import com.google.android.gms.common.GooglePlayServicesUtil;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.db.PickupOperations;
import com.tciexp.ba.gps.LocationPlayServiceTracker;
import com.tciexp.ba.model.PickupDivisionCodesModel;
import com.tciexp.ba.model.PickupModel;
import com.tciexp.ba.printing.bluetooth.booking_slip.LivePrintBookingSlip;
import com.tciexp.ba.tab.pager.Cust_Code_ID;
import com.tciexp.ba.tab.pager.DBHandler_Cl;
import com.tciexp.ba.user.ba.pickup.helper.AlertFreightHelper;
import com.tciexp.ba.user.ba.pickup.helper.AllCustomersHelpAdapter;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.user.ba.Data_Sync_Submenu;
import com.tciexp.ba.tcixps.delevery.Tab1;
import com.tciexp.ba.util.Util;

import com.tciexp.ba.barcode.tci.xps_main_barcode.CaptureActivity;
import com.tciexp.ba.R;

import com.tciexp.ba.db.Contact;
import com.tciexp.ba.db.DBHandler_Delivery;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.telephony.TelephonyManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnFocusChangeListener;
import android.view.ViewConfiguration;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListPopupWindow;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SimpleAdapter;
import android.widget.RadioGroup.OnCheckedChangeListener;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.IdRes;

import static com.google.android.gms.common.ConnectionResult.SERVICE_VERSION_UPDATE_REQUIRED;

public class Pick_Up_Data_Class extends Activity implements OnClickListener {
    private final String TAG = "Pick_Up_Data_Class";
    private static final int MENU_PHONE = Menu.FIRST;
    private static final int MENU_NAME = Menu.FIRST + 1;


    public static final int REQUEST_PICKUP_MULTIPLE_INVOICE = 11;
    public static final int REQUEST_PICKUP_SUMMARY_REFRESH = 12;
    private Context context;
    private String codAmt = "";
    private long isPickupInsertedId = -1;
    LinearLayout pickup_barlayout;
    Button series1, randome1, btnLabel, docket, barcodescann, okcust, submit,
            btnPickUpSubmit, custCodeHelp, freightHelp;
    EditText custcode, barcodeedit, pincode;
    /**
     * Below custdetail is custCode, this is customer code actually stored in DB during sync.
     */
    String custdetail, pickupBranch;
    ArrayAdapter<String> arrayAdapter;
    String branch_name_d, ba_code_d, ba_name_dt, submenuitem, simId, tnumber, Imei, tota_summry, message_appr, codCollectdata, clickedItem1_basis, invJson = "";
    String CUST_CODE, strDivisionCode, strAttachment, strCustFlag, strDivisionType;
    SharedPreferences customSharedPreference;
    String dwb_code = null;
    LinearLayout l101, l102, l103, l104, l105, l106, l107, l108, l109, l1010,
            l1011, l1012, l1013, l1014, l1015_disc, layoutFrt, layoutRisk;
    public static ArrayList<String> simplifiedList = new ArrayList<String>();
    public ArrayList<String> basisdata = new ArrayList<String>();
    public ArrayList<String> divlist = new ArrayList<String>();
    public ArrayList<String> goodsdata = new ArrayList<String>();

    RadioGroup cod, rgrpPermit, r3, r4;
    EditText dlybranch, totpkt, actwt, chargewt, freight, totfrt, codcollect, cnee_mobile;
    RadioButton cod_y, cod_n, permit_y, permit_n, serial_y, serial_n;
    String codcheck, permit = "", rahulbasis, selectionpermit, brcodedatavalue, allholddwb, permit_Y_N, Get_basis_ID, rk1, rk2, rk3, rk4, rk5, rk6, rk7, rk8;
    int dwtFlag = 0;
    //  For OFFLINE dockets,..If arrayDocketNo=1 means contains offline dockets
    ArrayList<HashMap<String, String>> arrayDocketNo;
    Hashtable<String, String> hashTable = new Hashtable<String, String>();
    Hashtable<String, String> custcodehastable = new Hashtable<String, String>();
    Hashtable<String, String> hashbasis = new Hashtable<String, String>();
    Hashtable<String, String> divhas = new Hashtable<String, String>();
    Hashtable<String, String> goodscode_d = new Hashtable<String, String>();
    TextToSpeech ttobj;
    Spinner basis, divbasis, goodscodespi, spinnerAttachment;

    List<String> basislist = new ArrayList<String>();
    List<String> divlistbasis = new ArrayList<String>();
    List<String> goodslist = new ArrayList<String>();
    List<String> goodslistId = new ArrayList<String>();
    List<String> custVOList;
    String goodsselectdatadata, custdata, item, getdwb;
    DBHandler_Delivery handler;
    DBHandler_Cl handlerdata;
    ProgressBar pincode_Bar;
    ImageView pincode_check;
    TextView pincode_notcheck, dly_type, txtDocketType;
    String StringUrl = "";// test url
    //String[] detail = new String[] { "PAID", "TBB", "FOD", "BOD" };
    ArrayList<String> arrayBooking, arrayAttachment;
    ArrayList<HashMap<String, String>> arrayPickUuGood, pickupDocketArray;

    ArrayAdapter<String> basisAdapter, attachmentAdapter;
    SimpleAdapter goodsAdapter;

    /******************** Author @Navdeep **************************/
    private LinearLayout layoutCnorMobile, layoutInvoiceValue, layoutInvoiceNumber, layoutDivCode;
    private EditText mCnor, mInvoiceValue, mSingleInvoiceNo;
    private RadioGroup mRadioGrpInvoiceNo, mRiskType;
    private RadioButton mInvoiceSingle, mInvoiceDouble;
//    private Spinner mDivCode;

    private PickupModel pickupModel = new PickupModel();
    private ArrayList<PickupDivisionCodesModel> divCodeList;
    private LinearLayout mLayoutSingleInvoice;
    private TextView mSingleDwbNo;
    private HashSet<String> mInvoiceSetExtra;
    private String mDwbNoExtra, mTbbFlag = "";
    private JSONArray mRequestArr;
    private double lat = 0.0, lon = 0.0;
    private ProgressDialog pDialog;
    /////////////////////////

    void getDetails() {

        handler = new DBHandler_Delivery(context);
        handlerdata = new DBHandler_Cl(context);
        custcode.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_CustCode));
        custcode.setTextColor(Color.DKGRAY);
        custcode.setCursorVisible(true);
        custcode.setEnabled(false);
        l101.setVisibility(View.VISIBLE);
        l104.setVisibility(View.VISIBLE);
        l102.setVisibility(View.VISIBLE);
        l103.setVisibility(View.VISIBLE);
        // l105.setVisibility(View.VISIBLE);
        l106.setVisibility(View.VISIBLE);
        l107.setVisibility(View.VISIBLE);
        l108.setVisibility(View.VISIBLE);
        l109.setVisibility(View.VISIBLE);
        layoutFrt.setVisibility(View.VISIBLE);
        layoutRisk.setVisibility(View.VISIBLE);
        l1010.setVisibility(View.VISIBLE);
        l1015_disc.setVisibility(View.VISIBLE);

        l1011.setVisibility(View.GONE);
        l1012.setVisibility(View.VISIBLE);
        l1013.setVisibility(View.VISIBLE);

        layoutCnorMobile.setVisibility(View.VISIBLE);
        layoutInvoiceValue.setVisibility(View.VISIBLE);
        layoutInvoiceNumber.setVisibility(View.VISIBLE);
//        layoutDivCode.setVisibility(View.VISIBLE);

        pickupDocketArray.addAll(arrayDocketNo);

        dlybranch.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_branch));
        totpkt.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_totalPAkt));
        actwt.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_actualWT));
        chargewt.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_chargeWT));
        Log.d(TAG, "getDetails:**** " + arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_totalFRT));
        freight.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_FRT));
        totfrt.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_totalFRT));
        codcollect.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_codAMT));
        custcode.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_CustCode));
        custcode.setEnabled(false);

        mCnor.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_CNOR_MOB));
        mInvoiceValue.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_INVOICE_VALUE));

        String strDoktNo = arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_docketNo);
        barcodeedit.setText(strDoktNo);
        barcodeedit.setEnabled(false);

        Log.d("Docket No no", strDoktNo);

        strDivisionType = arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_divCode);
        if (strDivisionType.equalsIgnoreCase("21")) {
            txtDocketType.setText("Sur");
        } else if (strDivisionType.equalsIgnoreCase("22")) {
            txtDocketType.setText("Air");
        } else if (strDivisionType.equalsIgnoreCase("25")) {
            txtDocketType.setText("GTA");
        }
        String CUstName = arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_CustCode);
        strCustFlag = handlerdata.getCustFlag(CUstName,"N");

        pincode.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_pinNo));
        cnee_mobile.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_cneeMobile));

        String labels[] = arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_label).split(",");
        for (int i = 0; i < labels.length; i++) {
            simplifiedList.add(labels[i]);
        }

        String codCheck = arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_cod);
        if (codCheck.equalsIgnoreCase("y")) {
            cod.check(R.id.checkBox1_yes_pickup_101);
        } else {
            cod.check(R.id.checkBox2_no_pickup_102);
        }

        String permitCheck = arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_permit);
        if (permitCheck.equalsIgnoreCase("y")) {
            rgrpPermit.check(R.id.checkBox1_yes_permit_102);
        } else {
            rgrpPermit.check(R.id.checkBox2_no_permit_103);
        }
        int basisPosition = Integer.parseInt(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_basis));
        basis.setSelection(basisPosition - 1);

        int attachmentPosition = attachmentAdapter.getPosition(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_attachment));
        spinnerAttachment.setSelection(attachmentPosition);

        int goodposition = 0;
        for (int i = 0; i < arrayPickUuGood.size(); i++) {

            if (arrayPickUuGood.get(i).get(DBHandler_Delivery.good_id).equalsIgnoreCase(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_goodCode))) {
                goodposition = i;
                break;
            }
        }
        goodscodespi.setSelection(goodposition);
        btnPickUpSubmit.setEnabled(true);
        btnPickUpSubmit.setTextColor(Color.rgb(255, 141, 0));
    }

    // public ArrayList<String> simplifiedList= new ArrayList<String>();
    @SuppressLint({"ResourceAsColor", "NewApi"})
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pick_up_menu_activity);
        context = this;

        StringUrl = Util.TestURL(this);

        // Show overflow menu in actionBar
        makeActionOverflowMenuShown();
        // ACTION BAR
        setActionBarConfig();

        initLayoutViews();

        simplifiedList = new ArrayList<String>();

        TelephonyManager tManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            Imei = Util.imeiQ(this);
            simId = Util.imeiQ(this);
        } else {
            simId = tManager.getSimSerialNumber();
            tnumber = tManager.getLine1Number();
            Imei = tManager.getDeviceId();
        }

        customSharedPreference = getSharedPreferences(BA_Login.MY_PREFS_NAME,
                MODE_PRIVATE);
        pickupBranch = customSharedPreference.getString(BA_Login.PICK_UP_BRANCH, "");
        arrayDocketNo = new ArrayList<>();

        Intent intent = getIntent();
        handler = new DBHandler_Delivery(context);
        branch_name_d = intent.getExtras().getString("brnch_cde");
        pickupDocketArray = new ArrayList<>();
        pickupDocketArray = handler.getPickupDocket();

        arrayBooking = handler.getPickUpBooking();
        ba_code_d = intent.getExtras().getString("BA_CODE_dt");
        ba_name_dt = intent.getExtras().getString("BA_Name_dt");

        try {
            //handler.deletePickUpSubmit("");
            String DocketNo = getIntent().getStringExtra(
                    UploadPickups.strDocketNo);
            arrayDocketNo = handler.getPickUpDocket(DocketNo);

            invJson = intent.getStringExtra(UploadPickups.INVOICE_JSON_STRING);

        } catch (Exception e) {
            // TODO: handle exception
        }

        basisAdapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, arrayBooking);
        basisAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        basis.setAdapter(basisAdapter);

        /**
         *  DIv code dropDown adapter
         *
         ArrayList<String> divCodeList = PickupOperations.retrievePickupDivDetails(Pick_Up_Data_Class.this);
         ArrayAdapter<String> divCodeAdapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, divCodeList);
         mDivCode.setAdapter(divCodeAdapter); */

        arrayAttachment = new ArrayList<>();
        arrayAttachment.add("INVOICE");
//        arrayAttachment.add("MODVAT");
        arrayAttachment.add("DECLARATION");

        attachmentAdapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, arrayAttachment);
        attachmentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAttachment.setAdapter(attachmentAdapter);


        arrayPickUuGood = new ArrayList<>();
        arrayPickUuGood = handler.getPickUpGoods();
        //Log.d("Pickup Good", arrayPickUuGood.toString());
        goodsAdapter = new SimpleAdapter(context, arrayPickUuGood,
                android.R.layout.simple_spinner_item,
                new String[]{DBHandler_Delivery.good_name}, new int[]

                {android.R.id.text1});

        goodsAdapter
                .setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        goodscodespi.setAdapter(goodsAdapter);


        // Focus change Listeners
        barcodeFocusListener();
        consigneeMobileFocusListener();
        cnorMobileFocusChangeListener();
        pincodeFocusListener();
        actualWeightFocusListener();
        chargedWeightFocusListener();
        codCollectedFocusListener();
        freightFocusListener();
        totalFrtTextwatcher();
        totalFreightFocusListener();
        invoiceValueFocusListener();
        totalPacketsFocusListener();

        // Button click listeners
        okButtonClickListener();
        labelButtonClickListener();
        // Spinner Item Select Listener
        basisSpinnerItemSelectListener();
        // DIV CODE COMMWNTED
//        divisionCodeItemSelectListener();
        // Radio Button checked Listener
        radioGrpCodCheckedListener();
        radioGrpPermitCheckedListener();
        radioGrpInvoiceNoCheckedListener();

        barcodescann.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                barcode();

            }
        });

        dlybranch.setOnFocusChangeListener(new OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    // AsyncTaskPinCode
                    // new AsyncTaskPinCode(context).execute();
                } else {
                    // Toast.makeText(getApplicationContext(), "rahul Singh",
                    // Toast.LENGTH_LONG).show();
                }
            }
        });
        if (arrayDocketNo.size() == 1) {
            getDetails();
        }
        //new AllDivisionsAsync().execute();
    }

    private void makeActionOverflowMenuShown() {
        //devices with hardware menu button (e.g. Samsung Note) don't show action overflow menu
        try {
            ViewConfiguration config = ViewConfiguration.get(this);
            Field menuKeyField = ViewConfiguration.class.getDeclaredField("sHasPermanentMenuKey");
            if (menuKeyField != null) {
                menuKeyField.setAccessible(true);
                menuKeyField.setBoolean(config, false);
            }
        } catch (Exception e) {
            Log.d(TAG, e.getLocalizedMessage());
        }
    }

    private void setActionBarConfig() {
        ActionBar actionBar = getActionBar();

        actionBar.setIcon(R.drawable.tci_express_logo_home);

        actionBar.show();

        actionBar.setDisplayShowTitleEnabled(false);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color
                .parseColor("#FFFFFF")));

//        getActionBar().setDisplayHomeAsUpEnabled(true);
    }

    private void initLayoutViews() {
        pincode_Bar = (ProgressBar) findViewById(R.id.pin_progress);
        pincode_check = (ImageView) findViewById(R.id.pin_check);
        pincode_notcheck = (TextView) findViewById(R.id.pin_notcheck);
        dly_type = (TextView) findViewById(R.id.dly_type);
        txtDocketType = (TextView) findViewById(R.id.text_docket_type);
        basis = (Spinner) findViewById(R.id.pick_up_spinner_basis_105);
        spinnerAttachment = (Spinner) findViewById(R.id.spinner_attachment);
        goodscodespi = (Spinner) findViewById(R.id.pick_up_disc_code_3);

        l101 = (LinearLayout) findViewById(R.id.pickup_linear_l101);
        l102 = (LinearLayout) findViewById(R.id.pickup_linear_l103);
        l103 = (LinearLayout) findViewById(R.id.pickup_linear_l104);
        l104 = (LinearLayout) findViewById(R.id.pickup_linear_l105);
        l1015_disc = (LinearLayout) findViewById(R.id.pickup_discriptioncode_1);

        // l105=(LinearLayout)findViewById(R.id.pickup_linear_l106);
        l106 = (LinearLayout) findViewById(R.id.pickup_linear_l107);
        l107 = (LinearLayout) findViewById(R.id.pickup_linear_l108);
        l108 = (LinearLayout) findViewById(R.id.pickup_linear_l109);
        l109 = (LinearLayout) findViewById(R.id.pickup_linear_l110);
        layoutFrt = (LinearLayout) findViewById(R.id.layout_pickup_freight);
        layoutRisk = (LinearLayout) findViewById(R.id.layout_risk);
        l1010 = (LinearLayout) findViewById(R.id.pickup_linear_l111);
        l1011 = (LinearLayout) findViewById(R.id.pickup_linear_l112);
        l1012 = (LinearLayout) findViewById(R.id.pickup_linear_l113);
        l1013 = (LinearLayout) findViewById(R.id.attachement_101);

        /************** Author @Navdeep ******************/

        layoutCnorMobile = (LinearLayout) findViewById(R.id.layout_consigner_mobile);
        layoutInvoiceValue = (LinearLayout) findViewById(R.id.layout_invoice_value);
        layoutInvoiceNumber = (LinearLayout) findViewById(R.id.layout_invoice_number);
//        layoutDivCode = (LinearLayout) findViewById(R.id.layout_div_code);
        mLayoutSingleInvoice = (LinearLayout) findViewById(R.id.layout_pickup_invoice_single);

        layoutCnorMobile.setVisibility(View.GONE);
        layoutInvoiceValue.setVisibility(View.GONE);
        layoutInvoiceNumber.setVisibility(View.GONE);
//        layoutDivCode.setVisibility(View.GONE);
        mLayoutSingleInvoice.setVisibility(View.GONE);

        mCnor = (EditText) findViewById(R.id.etxt_cnor_mobile);
        mInvoiceValue = (EditText) findViewById(R.id.etxt_invoice_value);

        mRadioGrpInvoiceNo = (RadioGroup) findViewById(R.id.rgrp_invoice_no);
        mRiskType = (RadioGroup) findViewById(R.id.rgrp_risk_type);
        mInvoiceSingle = (RadioButton) findViewById(R.id.radio_invoice_single);
        mInvoiceDouble = (RadioButton) findViewById(R.id.radio_invoice_multiple);

//        mDivCode = (Spinner) findViewById(R.id.spinner_div_code);
        //////////////////////////////

        // cod_y,cod_n,permit_y,permit_n,serial_y,serial_n;
        dlybranch = (EditText) findViewById(R.id.pick_up_edit_dly_104);
        totpkt = (EditText) findViewById(R.id.pick_up_edit_totpkt_107);
        actwt = (EditText) findViewById(R.id.pick_up_edit_actwt_108);
        chargewt = (EditText) findViewById(R.id.pick_up_edit_chrgewt_109);
        freight = (EditText) findViewById(R.id.etxt_pickup_frght);
        totfrt = (EditText) findViewById(R.id.pick_up_edit_totfrt_110);
        codcollect = (EditText) findViewById(R.id.pick_up_edit_cod_amt_111);
        custcode = (EditText) findViewById(R.id.pick_up_edit_1000);
        barcodeedit = (EditText) findViewById(R.id.etxt_pickup_dwb_no);
        pincode = (EditText) findViewById(R.id.pick_up_edit_pincode_103);
        cnee_mobile = (EditText) findViewById(R.id.edit_pickup_cnee_mobile);
        cod_y = (RadioButton) findViewById(R.id.checkBox1_yes_pickup_101);
        cod_n = (RadioButton) findViewById(R.id.checkBox2_no_pickup_102);
        permit_y = (RadioButton) findViewById(R.id.checkBox1_yes_permit_102);
        permit_n = (RadioButton) findViewById(R.id.checkBox2_no_permit_103);

        mSingleDwbNo = (TextView) findViewById(R.id.txt_pickup_menu_invoice_docket);
        mSingleInvoiceNo = (EditText) findViewById(R.id.etxt_pickup_menu_invoice_no);

        cod = (RadioGroup) findViewById(R.id.rgrp_cod);
        rgrpPermit = (RadioGroup) findViewById(R.id.rgrp_permit);//
        // r3=(RadioGroup)findViewById(R.id.radio304);

        l101.setVisibility(View.GONE);
        l102.setVisibility(View.GONE);
        l103.setVisibility(View.GONE);
        l104.setVisibility(View.GONE);
        // l105.setVisibility(View.GONE);
        l106.setVisibility(View.GONE);
        l107.setVisibility(View.GONE);
        l108.setVisibility(View.GONE);
        l109.setVisibility(View.GONE);
        layoutFrt.setVisibility(View.GONE);
        layoutRisk.setVisibility(View.GONE);
        l1010.setVisibility(View.GONE);
        l1011.setVisibility(View.GONE);
        l1012.setVisibility(View.GONE);
        l1013.setVisibility(View.GONE);
        l1015_disc.setVisibility(View.GONE);

        barcodescann = (Button) findViewById(R.id.btn_bar_picup_1011);

        btnLabel = (Button) findViewById(R.id.pickup_barcode_102);
        okcust = (Button) findViewById(R.id.btn_cust_101);
        btnPickUpSubmit = (Button) findViewById(R.id.pickup_submit);
        btnPickUpSubmit.setOnClickListener(this);
        btnLabel.setEnabled(false);
        btnPickUpSubmit.setEnabled(false);
        btnLabel.setTextColor(Color.rgb(184, 184, 184));
        btnPickUpSubmit.setTextColor(Color.rgb(184, 184, 184));

        // Help(?) Buttons
        custCodeHelp = (Button) findViewById(R.id.btn_cust_code_help);
        custCodeHelp.setText("?");
        custCodeHelp.setOnClickListener(this);
        freightHelp = (Button) findViewById(R.id.btn_freight_help);
        freightHelp.setText("?");
        freightHelp.setOnClickListener(this);
    }

    @Override
    protected void onRestart() {

        int totalPackat = -1;
        try {
            totalPackat = Integer.parseInt(totpkt.getText().toString());
        } catch (Exception e) {
            // TODO: handle exception
        }
        if (simplifiedList.size() == totalPackat) {
            btnPickUpSubmit.setEnabled(true);
            btnPickUpSubmit.setTextColor(Color.rgb(255, 141, 0));
        } else {
            btnPickUpSubmit.setEnabled(false);
            btnPickUpSubmit.setTextColor(Color.rgb(184, 184, 184));
        }
        super.onRestart();
    }

    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (requestCode == 1) {
            if (resultCode == RESULT_OK) {
                brcodedatavalue = data.getStringExtra("BarCodeValue");
                //Log.e("BrCode", brcodedatavalue);

                Enumeration<String> enumer = hashTable.keys();
                String keyFromTable = (String) enumer.nextElement();

                boolean bol = hashTable.containsKey(brcodedatavalue);
                //Log.e("Bol", String.valueOf(bol));
                if (bol == true) {
                    dwb_code = hashTable.get(keyFromTable);
                    barcodeedit.setText(brcodedatavalue);

                    l102.setVisibility(View.VISIBLE);
                    l103.setVisibility(View.VISIBLE);
                    l104.setVisibility(View.VISIBLE);
                    // l105.setVisibility(View.VISIBLE);
                    l106.setVisibility(View.VISIBLE);
                    l107.setVisibility(View.VISIBLE);
                    l108.setVisibility(View.VISIBLE);
                    l109.setVisibility(View.VISIBLE);
                    layoutFrt.setVisibility(View.VISIBLE);
                    layoutRisk.setVisibility(View.VISIBLE);
                    l1010.setVisibility(View.VISIBLE);
                    // l1011.setVisibility(View.VISIBLE);
                    // l1012.setVisibility(View.VISIBLE);
                    // l1013.setVisibility(View.VISIBLE);

                    l1011.setVisibility(View.VISIBLE);
                    l1012.setVisibility(View.VISIBLE);

                    layoutCnorMobile.setVisibility(View.VISIBLE);
                    layoutInvoiceValue.setVisibility(View.VISIBLE);
                    layoutInvoiceNumber.setVisibility(View.VISIBLE);
//                    layoutDivCode.setVisibility(View.VISIBLE);
                    // Docket No. is valid. Set text
                    mSingleDwbNo.setText(brcodedatavalue);
                    //mLayoutSingleInvoice.setVisibility(View.VISIBLE);


                    // l1013.setVisibility(View.GONE);
                    // convertTextToSpeech();
                } else {
                    // barcodeedit.setError("Not Valid");
                    //Log.e("NotFound", brcodedatavalue + "///////---" + bol);
                    AlertDialog alertDialog = new AlertDialog.Builder(context)
                            .create();
                    alertDialog.setTitle("Error!");
                    alertDialog.setMessage("DWB No is Not valid");
                    alertDialog.setIcon(R.drawable.alert);
                    alertDialog.setButton("OK",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    barcodeedit.setText("");
                                    barcodeedit.requestFocus();
                                    barcodeedit.setCursorVisible(true);
                                    barcodeedit.setEnabled(true);

                                    l102.setVisibility(View.VISIBLE);
                                    l103.setVisibility(View.VISIBLE);
                                    l104.setVisibility(View.VISIBLE);
                                    // l105.setVisibility(View.VISIBLE);
                                    l106.setVisibility(View.VISIBLE);
                                    l107.setVisibility(View.VISIBLE);
                                    l108.setVisibility(View.VISIBLE);
                                    l109.setVisibility(View.VISIBLE);
                                    layoutFrt.setVisibility(View.VISIBLE);
                                    layoutRisk.setVisibility(View.VISIBLE);
                                    l1010.setVisibility(View.VISIBLE);
                                    l1011.setVisibility(View.VISIBLE);
                                    l1012.setVisibility(View.VISIBLE);

                                    layoutCnorMobile.setVisibility(View.VISIBLE);
                                    layoutInvoiceValue.setVisibility(View.VISIBLE);
                                    layoutInvoiceNumber.setVisibility(View.VISIBLE);
//                                    layoutDivCode.setVisibility(View.VISIBLE);
                                    // l1013.setVisibility(View.GONE);
                                }
                            });

                    alertDialog.show();

                }
            }
        } else if (requestCode == REQUEST_PICKUP_MULTIPLE_INVOICE) {
            // Get multiple invoice (PickupMultipleInvoice) data.
            if (resultCode == RESULT_OK) {
                try {
                    mDwbNoExtra = (String) data.getStringExtra("dwbNo");
                    mInvoiceSetExtra = (HashSet<String>) data.getSerializableExtra("invoiceNo");
                    if (mInvoiceSetExtra != null) {
                        mRequestArr = prepareJsonArrayRequest(mDwbNoExtra, mInvoiceSetExtra);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else if (requestCode == AlertFreightHelper.REQUEST_FREIGHT_HELP_RESULT) {
            if (resultCode == RESULT_OK) {
                String frt = data.getStringExtra("freight");
                freight.setText("");
                freight.setText(frt);
            }
        }
    }

    protected JSONArray prepareJsonArrayRequest(String dwbNo, HashSet<String> invoiceSet) {
        JSONArray reqArr = new JSONArray();
        try {
            JSONObject reqObj = null;
            Iterator<String> iterator = invoiceSet.iterator();
            while (iterator.hasNext()) {
                reqObj = new JSONObject();
                reqObj.put("dwb", dwbNo);
                reqObj.put("invoice", iterator.next());
                reqArr.put(reqObj);
            }
            /*for (int i = 0; i < invoiceCount; i++) {
                invoiceNo.h
                reqObj = new JSONObject();
                reqObj.put(dwbNo, )
                //reqObj.put("dwb_no", "453391772");
            }*/
            Log.d(TAG, "prepareJsonArrayRequest: ==> " + reqArr.toString());
        } catch (JSONException e) {
            e.printStackTrace();
            Log.e(TAG, "noOfInvoice: ==========> ", e);
            Toast.makeText(this, "An error occured while processing request!", Toast.LENGTH_SHORT).show();
        }
        return reqArr;
    }

    public boolean onCreateOptionsMenu(Menu menu) {

        menu.add(ba_name_dt.toString()).setShowAsAction(1);
        // Log.d("Err", tableRow.getProperty(0).toString());
        // Inflating RESET button
        MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.pickup_options, menu);
        return true;
    }

//    @Override
//    public boolean onPrepareOptionsMenu(Menu menu) {
//        menu.clear();
//        MenuItem name = menu.add(0, MENU_NAME, Menu.NONE, "NAME").setIcon(R.drawable.wirelessntwrk);
//
//        SpannableString spannableString = new SpannableString(name.getTitle());
//        spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.red)), 0, spannableString.length(), 0);
//        name.setTitle(spannableString);
//
////        String title = name.getTitle().toString();
//
////        name.getActionView().setBackgroundColor(getResources().getColor(R.color.red));
//
//        MenuItem phone = menu.add(0, MENU_PHONE, Menu.NONE, "PHONE").setIcon(R.drawable.wirelessntwrk);
//
////        FrameLayout layout = (FrameLayout) name.getActionView();
////        layout.findViewById(MENU_NAME).setBackgroundColor(getResources().getColor(R.color.red));
//
////        showListMenu();
//
//        return super.onPrepareOptionsMenu(menu);
//    }

    private void showListMenu(View anchor) {
        List<HashMap<String, Object>> data = new ArrayList<HashMap<String, Object>>();
        ListPopupWindow popupWindow = new ListPopupWindow(this);

        ListAdapter adapter = new SimpleAdapter(
                this,
                data,
                android.R.layout.activity_list_item, // You may want to use your own cool layout
                new String[]{"Name", "Icon"}, // These are just the keys that the data uses
                new int[]{android.R.id.text1, android.R.id.icon}); // The view ids to map the data to


        popupWindow.setAnchorView(anchor);
        popupWindow.setAdapter(adapter);
        popupWindow.setWidth(400); // note: don't use pixels, use a dimen resource
//        popupWindow.setOnItemClickListener(myListener); // the callback for when a list item is selected
        popupWindow.show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();

            case R.id.btn_reset:
                refreshPickupForm();
        }
        return super.onOptionsItemSelected(item);
    }

    protected void refreshPickupForm() {
        Intent intent = getIntent();
        finish();
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
    }

    public void barcode() {

        Intent i = new Intent(this, CaptureActivity.class);
        startActivityForResult(i, 1);
    }

    String checkbasisss(String docketNo) {
        handler = new DBHandler_Delivery(context);
        ArrayList<HashMap<String, String>> array = new ArrayList<>();
        array = handler.getPickupDocket();
        for (int i = 0; i < array.size(); i++) {
            String value = array.get(i).get(DBHandler_Delivery.dwb_code);
            if (value.equalsIgnoreCase(docketNo)) {
                return array.get(i).get(DBHandler_Delivery.div_code);
            }
        }
        return "";
    }

    class PinCode extends AsyncTask<Void, Void, Void> {
        String StringUrl = Util.TestURL(Pick_Up_Data_Class.this);
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_PINCODE_ENQUIRY;
        String Responce = "";

        @Override
        protected void onPreExecute() {
            pincode_Bar.setVisibility(View.VISIBLE);
            pincode_check.setVisibility(View.GONE);
            pincode_notcheck.setVisibility(View.GONE);
            dlybranch.setText("");
            dlybranch.setFocusable(true);
            super.onPreExecute();
        }

        @Override
        protected Void doInBackground(Void... params) {
            try {
                customSharedPreference = getSharedPreferences(
                        BA_Login.MY_PREFS_NAME, MODE_PRIVATE);
                String branchCode = customSharedPreference.getString(
                        "pinCodeBranch", "");
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                        SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;

                PropertyInfo pi = new PropertyInfo();
                pi.setName("pincode");
                pi.setValue(pincode.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);
                pi = new PropertyInfo();
                pi.setName("login_branch");
                pi.setValue(branchCode);
                pi.setType(String.class);
                request.addProperty(pi);
                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                httpTransport.debug = true;

                httpTransport.call(NAMESPACE + METHOD, envelop);

                SoapObject result = (SoapObject) envelop.bodyIn;

                Responce = result.getProperty(0).toString();
                //Log.d("MainTable", ": " + Responce);
                // message_appr=result.getProperty(0).toString();

            } catch (Exception e) {
                e.getMessage();
                e.printStackTrace();
            }

            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            pincode_Bar.setVisibility(View.GONE);

            try {
                JSONObject jsonObject = new JSONObject(Responce);
                String message = jsonObject.getString("MESSAGE");
                if (message.equalsIgnoreCase("OK")) {
                    pincode_check.setVisibility(View.VISIBLE);
                    String branchh[] = jsonObject.getString("BRANCH")
                            .split("-");
                    dlybranch.setText(branchh[0]);
                    dlybranch.setFocusable(false);

                    if (jsonObject.getString("PINCODE_TYPE").equalsIgnoreCase(
                            "ODA")) {
                        dly_type.setText("O-"
                                + jsonObject.getString("ODA_CATAGORY"));
                        dlybranch.setBackgroundColor(Color.RED);
                        dlybranch.setTextColor(Color.WHITE);
                        // oda_ll.setVisibility(View.GONE);SERVICEABLE
                    } else if (jsonObject.getString("PINCODE_TYPE")
                            .equalsIgnoreCase("SERVICEABLE")) {
                        dly_type.setText("S");
                        dlybranch.setBackgroundColor(getResources().getColor(R.color.green));
                        dlybranch.setTextColor(Color.WHITE);
                    } else {// android:background="@drawable/ba_custome_layout"
                        dlybranch
                                .setBackgroundResource(R.drawable.ba_custome_layout);
                        dlybranch.setTextColor(Color.BLACK);
                        dly_type.setText("S");
                    }
                } else {
                    pincode_notcheck.setVisibility(View.VISIBLE);
                    dlybranch.setFocusableInTouchMode(true);
                    dly_type.setText("");
                    dlybranch
                            .setBackgroundResource(R.drawable.ba_custome_layout);
                    dlybranch.setTextColor(Color.BLACK);
                }
            } catch (Exception e) {
                pincode_notcheck.setVisibility(View.VISIBLE);
                pincode_notcheck.setVisibility(View.VISIBLE);
                dlybranch.setFocusableInTouchMode(true);
                dlybranch
                        .setBackgroundResource(R.drawable.ba_custome_layout);
                dlybranch.setTextColor(Color.BLACK);
            }
            dlybranch.setPadding(5, 0, 0, 0);

            super.onPostExecute(result);
        }

    }

    class Goodsdate extends AsyncTask<Void, Void, Void> {
        String StringUrl = Util.TestURL(Pick_Up_Data_Class.this);
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_GET_GOODS_CODE;
        String Responce = "";

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub

            super.onPreExecute();
        }

        @Override
        protected Void doInBackground(Void... params) {
            // TODO Auto-generated method stub

            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                        SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;

                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                httpTransport.debug = true;

                httpTransport.call(NAMESPACE + METHOD, envelop);

                SoapObject result = (SoapObject) envelop.bodyIn;

                SoapObject array = (SoapObject) result.getProperty(0);
                Responce = result.getProperty(0).toString();
                //Log.d("MainTable", ": " + Responce);
                // message_appr=result.getProperty(0).toString();

                String goodscode = array.getProperty(0).toString();
                // Log.d("goodscode", goodscode);
                for (int i = 0; i < array.getPropertyCount(); i++) {
                    goodsdata.add(array.getProperty(i).toString().trim());
                }


            } catch (Exception e) {
                e.getMessage();

                e.printStackTrace();

            }

            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            // TODO Auto-generated method stub

            super.onPostExecute(result);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        handler = new DBHandler_Delivery(this);

        StringBuffer details = new StringBuffer();

        List<Contact> nameVOList = handler.getContacts();

        // Log.e("Name", nameVOList.toString());


        for (Contact name : nameVOList) {

            @SuppressWarnings("unused")
            int id = name.getId();
            String dwbnodata = name.getName();
            String dcnodata = name.getPhoneNumber();
            //Log.e("dwbnodata", dwbnodata.toString());
            //Log.e("dccode", dcnodata.toString());
            hashTable.put(dcnodata.trim(), dcnodata.trim());

        }

        handlerdata = new DBHandler_Cl(this);

        StringBuffer det = new StringBuffer();

        custVOList = handlerdata.getAllCustCode("N");
        // Log.e("custdata", custdata.toString());
    }

  /*  public boolean phoneCheck(String phoneString) {
        if (phoneString.length() == 10 &&
                !phoneString.equalsIgnoreCase("9999999999") &&
                !phoneString.equalsIgnoreCase("8888888888") &&
                !phoneString.equalsIgnoreCase("7777777777")) {
            char start = phoneString.charAt(0);

            //Log.d("Cnee Number lenth", phoneString.length()+" "+start );
            if (start != '7' && start != '8' && start != '9') {
                return false;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }*/

    public boolean phoneCheck(String phoneString) {
        if (phoneString.length() == 10 &&
                !phoneString.equalsIgnoreCase("9999999999") &&
                !phoneString.equalsIgnoreCase("8888888888") &&
                !phoneString.equalsIgnoreCase("7777777777")) {
            char start = phoneString.charAt(0);

            //Log.d("Cnee Number lenth", phoneString.length()+" "+start );
            if (start != '7' && start != '8' && start != '9') {
                return false;
            } else if (isPhoneAdjacentCharsSame(phoneString)) {
                return false;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    public boolean isPhoneAdjacentCharsSame(String phoneNo) {
        // Checking for first Five chars in Phone NO.
        String adjacentChars = phoneNo.substring(0, 5);
        // Checking last Five chars in Phone No.
        String lastAdjChars = phoneNo.substring(5, 10);

        for (int i = 0; i < adjacentChars.length(); i++) {
            char a = adjacentChars.charAt(0);
            char b = adjacentChars.charAt(i);
            if (a != b) {
                char c = lastAdjChars.charAt(0);
                char d = lastAdjChars.charAt(i);
                if (c != d) {
                    return false;
                }
            }
        }
        return true;
    }

    public void alertAllCustomersHelp() {
        //            String custName = handlerdata.getCustName(custdetail);
        List<Cust_Code_ID> allCusts = handlerdata.getAllCustomers("N");

        final AllCustomersHelpAdapter adapter = new AllCustomersHelpAdapter(this, allCusts);

        AlertDialog.Builder alert = new AlertDialog.Builder(this);
//            alert.setTitle("Select Customer");
        View view = LayoutInflater.from(this).inflate(R.layout.alert_pickup_customer_title, null);
        alert.setCustomTitle(view);
        alert.setAdapter(adapter, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Cust_Code_ID allCusts = (Cust_Code_ID) adapter.getItem(which);
                custcode.setText(allCusts.getCustCode());
                mTbbFlag = allCusts.getCustTbbFlag();

//                String custId = (String) adapter.getItem(which);
//                custcode.setText(custId);
            }
        });
        alert.show();
    }

    public void checkBeforeFrtHelp() {
//        mInvoiceValue, pincode, totpkt, chargewt;
//          layoutRisk, codcheck, basis;

        // MSR = Minimum Sales Rate, [Act Weight, Cgd Weight]
        checkRoundUp();

        EditText[] etxt = {mInvoiceValue, pincode, totpkt, actwt, chargewt};
        String[] etxtType = {"Declared Value", "Pincode", "Total Packets", "Actual Weight", "Charged Weight"};
        for (int i = 0; i < etxt.length; i++) {
            if (etxt[i].getText().toString().isEmpty()) {
                Toast.makeText(context, "Please enter " + etxtType[i], Toast.LENGTH_SHORT).show();
                return;
            }
        }
        RadioGroup[] rgrp = {cod, mRiskType};
        String[] rgrpType = {"Cod", "Risk"};
        for (int j = 0; j < rgrp.length; j++) {
            if (rgrp[j].getCheckedRadioButtonId() == -1) {
                Toast.makeText(context, "Please select " + rgrpType[j], Toast.LENGTH_SHORT).show();
                return;
            }
        }
        if (basis.getSelectedItem() == null) {
            Toast.makeText(context, "Please select Basis", Toast.LENGTH_SHORT).show();
            return;
        }
        String declaredVal = mInvoiceValue.getText().toString();
        String pin = pincode.getText().toString();
        String pckts = totpkt.getText().toString();
        String crgdWeight = chargewt.getText().toString();
        String docketNo = barcodeedit.getText().toString();
        String bkgBrn = pickupBranch;
        String dlyBrn = dlybranch.getText().toString();
        String tbbFlag = mTbbFlag;

        int codId = cod.getCheckedRadioButtonId();
        RadioButton codButton = (RadioButton) findViewById(codId);
        String cod = codButton.getText().toString();

        int riskId = mRiskType.getCheckedRadioButtonId();
        RadioButton riskButton = (RadioButton) findViewById(riskId);
        String risk = riskButton.getText().toString();
        risk = risk.equals("Owner") ? "O" : "C";

        int basisId = basis.getSelectedItemPosition() + 1;

        new AlertFreightHelper(this, freight, totfrt, declaredVal, pin, pckts,
                crgdWeight, cod, risk, basisId, docketNo, bkgBrn, dlyBrn, tbbFlag);
    }

    @Override
    public void onClick(View v) {
        if (v == custCodeHelp) {
            alertAllCustomersHelp();
        } else if (v == freightHelp) {
            if (Util.isNetworkAvailable(this)) {
                checkBeforeFrtHelp();
//                new AlertFreightHelper(this, freight);
            } else {
                String title = getResources().getString(R.string.title_internet_connection);
                String msg = getResources().getString(R.string.check_internet_connection);
                Util.showAlertMessage(this, title, msg, R.drawable.wirelessntwrk);
            }
        } else if (v == btnPickUpSubmit) {
           /* if (UtilImage.isNetworkAvailable(this)) {
                // Send to webservice
            } else {
                // Insert invoice details to Local DB
                //insertInvoiceDetails();
            }*/

            // Check Mobile No. before submit
            String cneeMob = cnee_mobile.getText().toString();
            String cnorMob = mCnor.getText().toString();
            if (!phoneCheck(cneeMob)) {
                Util.showAlertMessage(context, "Error!", "Wrong Phone No.", 0);
                cnee_mobile.setText("");
                cnee_mobile.requestFocus();
                cnee_mobile.setCursorVisible(true);
                return;
            }
            if (!phoneCheck(cnorMob)) {
                Util.showAlertMessage(context, "Error!", "Wrong Phone No.", 0);
                mCnor.setText("");
                mCnor.requestFocus();
                mCnor.setCursorVisible(true);
                return;
            }


            //sourab biswas
            if(!(mInvoiceSingle.isChecked()) || !(mInvoiceDouble.isChecked())){

                Toast.makeText(context, "Pick Single/Multiple Invoice.", Toast.LENGTH_SHORT).show();

               // Util.showAlertMessage(context, "Error!", "Pick Single/Multiple Invoice.", 0);
//                mCnor.setText("");
//                mCnor.requestFocus();
//                mCnor.setCursorVisible(true);
                return;
            }

            // Check if charged weight less than actual weight
            String chgdWt = chargewt.getText().toString().isEmpty() ? "0" : chargewt.getText().toString();
            String actualWt = actwt.getText().toString().isEmpty() ? "0" : actwt.getText().toString();
            if (Integer.parseInt(chgdWt) < Integer.parseInt(actualWt)) {
                Util.showAlertMessage(Pick_Up_Data_Class.this, "", "Charge WT cannot be less than ACT WT", 0);
                return;
            }

            if (arrayDocketNo.size() == 1) {
                strDivisionCode = arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_divCode);
            } else {
                strDivisionCode = handler.getPickupDocket(barcodeedit.getText().toString());
            }

            strAttachment = spinnerAttachment.getSelectedItem().toString();
            if (Data_Sync_Submenu.isNetworkAvailable(context)) {
                ProgressDialog pd = new ProgressDialog(Pick_Up_Data_Class.this);
                pd.setTitle("Loading..");
                pd.setMessage("Please wait");
                pd.setProgress(ProgressDialog.STYLE_SPINNER);
                pd.setCancelable(false);
                pd.show();
                //setPickupDetails();

//                GpsLocationTracker tracker = new GpsLocationTracker(Pick_Up_Data_Class.this);
                if (LocationPlayServiceTracker.checkPlayServices()) {
                    LocationPlayServiceTracker tracker = new LocationPlayServiceTracker(Pick_Up_Data_Class.this);
                    tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
                        @Override
                        public void onConnect(Location lastLocation) {
                            if (lastLocation != null) {
                                lat = lastLocation.getLatitude();
                                lon = lastLocation.getLongitude();
                            }
                            String address = Util.getUserAddress(Pick_Up_Data_Class.this, lat, lon);
                            if (address == null) {
                                address = Util.getUserAddress(Pick_Up_Data_Class.this, lat, lon);
                            }

                            // Basis should not be 0(ZERO)
                            int checkBasisNotZero = basis.getSelectedItemPosition() + 1;
                            if (checkBasisNotZero == 0) {
                                String msg = getResources().getString(R.string.alert_msg_basis_zero_sync_first);
                                Util.showAlertMessage(context, "", msg, 0);
                            } else {
//                                checkRoundUp();
//                                new AsyncTaskSticker_Submit(Pick_Up_Data_Class.this, lat, lon, address).execute();

                                //checkRoundupBeforeSubmit(lat, lon, address);     Arun
                            }
                        }
                    };
                } else {
                    Dialog dialog = GooglePlayServicesUtil.getErrorDialog(SERVICE_VERSION_UPDATE_REQUIRED, Pick_Up_Data_Class.this, 0);
//                    dialog.setTitle("Please update Google Play Services!!");
                    dialog.show();
                }
                pd.dismiss();
            } else {/*
                if (codcheck.equalsIgnoreCase("n")) {
                    codAmt = "0";
                } else {
                    codAmt = codcollect.getText().toString();
                }
                final String totalSticker = simplifiedList.toString();

                Log.d(TAG, "onClick: ====> cnor:: " + mCnor.getText().toString() + " invoice:: " +
                        mInvoiceValue.getText().toString());

                // **THE STATEMENT @CODE arrayDocketNo.size() == 0,  means if the record doesn't already exist..is NEW!
                if (arrayDocketNo.size() == 0) {
                    // Get user locations on SUBMIT
//                    GpsLocationTracker tracker = new GpsLocationTracker(Pick_Up_Data_Class.this);
                    LocationPlayServiceTracker tracker = new LocationPlayServiceTracker(Pick_Up_Data_Class.this);
                    tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
                        @Override
                        public void onConnect(Location lastLocation) {
                            if (lastLocation != null) {
                                lat = lastLocation.getLatitude();
                                lon = lastLocation.getLongitude();
                            }
                            String imei = Util.getStringPreferences(Pick_Up_Data_Class.this, Util.PREFS_IMEI, "");

                            isPickupInsertedId = handler.insertPickUpSubmit(
                                    custcode.getText().toString(),
                                    barcodeedit.getText().toString(),
                                    pincode.getText().toString(),
                                    dlybranch.getText().toString(),
                                    basis.getSelectedItemPosition() + 1 + "",
                                    totpkt.getText().toString(),
                                    actwt.getText().toString(),
                                    chargewt.getText().toString(),
                                    freight.getText().toString(),
                                    totfrt.getText().toString(),
                                    arrayPickUuGood.get(goodscodespi.getSelectedItemPosition()).get(DBHandler_Delivery.good_id),
                                    strAttachment,
                                    codcheck.toString(), codAmt, permit_Y_N, totalSticker.substring(1, totalSticker.length() - 1),
                                    simplifiedList.get(0),
                                    branch_name_d.toString(),
                                    strDivisionCode,
                                    cnee_mobile.getText().toString(),
                                    "no",
                                    mCnor.getText().toString(),
                                    mInvoiceValue.getText().toString(),
                                    String.valueOf(lat),
                                    String.valueOf(lon),
                                    "NA",
                                    imei,
                                    handlerdata.getCustTbbFlag(custdetail),
                                    "", "", "", "", ""
                            );
                            if (isPickupInsertedId == -1) {
                                // Error occured while inserting
                                String msg = getResources().getString(R.string.alert_msg_duplicate_sticker);
                                Util.showAlertMessage(Pick_Up_Data_Class.this, "Alert", msg, 0);
                            } else {
                                // INSERT invoice details
                                insertInvoiceDetails();
                            }
                        }
                    };
                } else {
                    handler.updatePickUpSubmit(
                            custcode.getText().toString(),
                            barcodeedit.getText().toString(),
                            pincode.getText().toString(),
                            dlybranch.getText().toString(),
                            basis.getSelectedItemPosition() + 1 + "",
                            totpkt.getText().toString(),
                            actwt.getText().toString(),
                            chargewt.getText().toString(),
                            freight.getText().toString(),
                            totfrt.getText().toString(),
                            arrayPickUuGood.get(
                                    goodscodespi.getSelectedItemPosition()).get(
                                    DBHandler_Delivery.good_id), strAttachment, codcheck
                                    .toString(), codAmt, permit_Y_N, totalSticker
                                    .substring(1, totalSticker.length() - 1),
                            simplifiedList.get(0), branch_name_d.toString(),
                            strDivisionCode, cnee_mobile.getText().toString(),
                            "no",
                            mCnor.getText().toString(),
                            mInvoiceValue.getText().toString(),
                            handlerdata.getCustTbbFlag(custdetail),
                            "", "" ,"", "", "",
                            ""
                    );
                    // UPDATE invoice details
                    updateInvoiceDetails();
                    finish();
                }
                if (isPickupInsertedId != -1) {
                    // This means we did'nt show any duplicate sticker entry msg
                    handler.deletePickUpDocket(barcodeedit.getText().toString());
                    finish();
                }
                // DELETE invoice details
                //handler.deletePickupInvoice(barcodeedit.getText().toString());
            */}
        }
    }

    public void checkRoundupBeforeSubmit(double lat, double lon, String address) {
        if (chargewt.getText().toString().length() == 0) {
            Toast.makeText(context, "Charged WT cannot be left empty", Toast.LENGTH_SHORT).show();
            return;
        } else if (actwt.getText().toString().length() == 0) {
            Toast.makeText(context, "Actual WT cannot be left empty", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedItem = basis.getSelectedItem().toString();
        String tbbFlag = handlerdata.getCustTbbFlag(custdetail,"N");
        Log.d(TAG, "checkRoundupBeforeSubmit: TBB:: " + tbbFlag);
//        if (!tbbFlag.equals("Y")) {
/*        if (selectedItem.equalsIgnoreCase("PAID") || selectedItem.equalsIgnoreCase("FOD")) {
            int actwtvalue = Integer.parseInt(actwt.getText().toString());
            int chargewtvalue = Integer.parseInt(chargewt.getText().toString());
            int roundedChargedWt = handler.getRoundUpWeight(actwtvalue);
            int maxCgdWt = Math.max(chargewtvalue, roundedChargedWt);
            chargewt.setText(String.valueOf(maxCgdWt));
        }*/
//        }

        //new AsyncTaskSticker_Submit(Pick_Up_Data_Class.this, lat, lon, address).execute();        ///arun
    }

    protected void insertInvoiceDetails() {
        if (mInvoiceSingle.isChecked()) {
            String invoiceNo = mSingleInvoiceNo.getText().toString();
            if (!invoiceNo.isEmpty()) {
                PickupOperations.insertPickupInvoiceDetails(this, barcodeedit.getText().toString(), invoiceNo);
            }
        } else if (mInvoiceDouble.isChecked()) {
            if (mInvoiceSetExtra != null) {
                Iterator itr = mInvoiceSetExtra.iterator();
                while (itr.hasNext()) {
                    if (mDwbNoExtra != null) {
                        String invoiceNo = (String) itr.next();
                        PickupOperations.insertPickupInvoiceDetails(this, mDwbNoExtra, invoiceNo);
                    }
                }
            }
        }
    }

    protected void updateInvoiceDetails() {
        if (mInvoiceSingle.isChecked()) {
            String invoiceNo = mSingleInvoiceNo.getText().toString();
            if (!invoiceNo.isEmpty()) {
                handler.updatePickupInvoice(this, mDwbNoExtra, invoiceNo);
            }
        } else if (mInvoiceDouble.isChecked()) {
            if (mInvoiceSetExtra != null) {
                Iterator itr = mInvoiceSetExtra.iterator();
                while (itr.hasNext()) {
                    if (mDwbNoExtra != null) {
                        String invoiceNo = (String) itr.next();
                        handler.updatePickupInvoice(this, mDwbNoExtra, invoiceNo);
                    }
                }
            }
        }
    }

    private void setPickupDetails() {
        // Consigner mobile
        String cnorMob = mCnor.getText().toString();
        int cnorMobLength = cnorMob.length();
        if (cnorMobLength < 10) {
            Util.showAlertMessage(Pick_Up_Data_Class.this, "Enter valid mobile no.", "Mobile no. must contain 10 digits", 0);
        } else if (cnorMobLength == 10) {
            pickupModel.setCnorMobile(cnorMob);
        }
        // Invoice value
        String invoiceValue = mInvoiceValue.getText().toString();
        int invoiceValueLen = invoiceValue.length();
        if (invoiceValueLen < 1) {
            Util.showAlertMessage(Pick_Up_Data_Class.this, "Enter valid Invoice value.", "Invoice value must be greater than 0", 0);
        } else {
            pickupModel.setInvoiceValue(invoiceValue);
        }

        /**
         *  Division code
         */
        /*Object selectedDivItemObj = mDivCode.getSelectedItem();
        if (selectedDivItemObj != null) {
            String selectedDivItem = selectedDivItemObj.toString();
            int len = divCodeList.size();
            for (int i = 0; i < len; i++) {
                PickupDivisionCodesModel pickupDivCodes = divCodeList.get(i);
                String divName = pickupDivCodes.getDivName();
                if (selectedDivItem.equals(divName)) {
                    int divValue = pickupDivCodes.getDivValue();
                    pickupModel.setDivCode(divValue);
                }
            }
        }*/
    }

    private void showProgressDialog() {
        if (pDialog == null) {
            pDialog = new ProgressDialog(Pick_Up_Data_Class.this);
            pDialog.setMessage("Loading. Please wait...");
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
        }
        pDialog.show();
    }

    private void dismissProgressDialog() {
        if (pDialog != null && pDialog.isShowing()) {
            pDialog.dismiss();
        }
    }

    public class AsyncTaskSticker_Submit extends
            AsyncTask<String, String, ArrayList<String>> {
        // String String_URL =
        // "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        String String_URL = Util.TestURL(Pick_Up_Data_Class.this);// Test
        final String NAMESPACE = "http://tempuri.org/";
       // final String METHOD = MethodsConstants.METHOD_DOCKET_ENTRY_SUBMIT;           ///arun
        final String METHOD = "";
        public Context context;
        String resultstickersubmit[];
        public ArrayList<String> values;
        public String result = "", mAddress;
        private String mLatitude, mLongitude;

        public AsyncTaskSticker_Submit(Context context, double lat, double lon, String address) {
            this.context = context;
            this.mLatitude = String.valueOf(lat);
            this.mLongitude = String.valueOf(lon);
            this.mAddress = address;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // dialog = new ProgressDialog(context);
            showProgressDialog();
        }

        protected ArrayList<String> doInBackground(String... params) {
            try {
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                        SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                Log.d(TAG, "doInBackground:=======> " + "cust_code:: " + custcode.getText().toString()
                                + "\n barcode:: " + barcodeedit.getText().toString()
                                + "\n PINCODE:: " + pincode.getText().toString()
                                + "\n CNEE mob:: " + cnee_mobile.getText().toString()
                                + "\n dly_branch:: " + dlybranch.getText().toString()
                                + "\n basis:: " + basis.getSelectedItemPosition() + 1
                                + "\n topkt:: " + totpkt.getText().toString()
                                + "\n actwgt:: " + actwt.getText().toString()
                                + "\n charge:: " + chargewt.getText().toString()
                                + "\n codcheck:: " + codcheck.toString()
                                + "\n frght: " + freight.getText().toString()
                                + "\n tofrgt:: " + totfrt.getText().toString()
                                + "\n codCollect:: " + codcollect.getText().toString()
                                + "\n bacode:: " + ba_code_d.toString()

                                + "\n cnor:: " + mCnor.getText().toString()
                                + "\n invoice:: " + mInvoiceValue.getText().toString()
                                + "\n tbbFlag:: " + handlerdata.getCustTbbFlag(custdetail,"N")
                        //+ "\n invoiceSingle:: " + mSingleInvoiceNo.getText().toString()
                        //+ "\n invoiceJson:: " + mRequestArr.toString()
                );

                /*********** Author @Navdeep Singh ***************/
                PropertyInfo pi;
                // NOTE::::::::: ADD BELOW PROPERTIES TO REQUEST
                if (invJson != null && !invJson.isEmpty()) {
                    pi = new PropertyInfo();
                    pi.setName("inv");
                    pi.setValue(invJson);
                    pi.setType(String.class);
                    request.addProperty(pi);
                    Log.d(TAG, "doInBackground: jsonSet:: --==> " + "** EMPTY **");
                } //else if (invJson.isEmpty()) {
                else {
                    if (mInvoiceSingle.isChecked()) {
                        String invoiceNo = mSingleInvoiceNo.getText().toString();
                        pi = new PropertyInfo();
                        pi.setName("inv");

                        if (!invoiceNo.isEmpty()) {
                            String dwbNo = barcodeedit.getText().toString();

                            JSONArray reqArray = null;
                            try {
                                reqArray = new JSONArray();
                                JSONObject reqObj = new JSONObject();
                                reqObj.put("dwb", dwbNo);
                                reqObj.put("invoice", invoiceNo);
                                reqArray.put(reqObj);

                                pi.setValue(reqArray.toString());
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            Log.d(TAG, "doInBackground: json --=> " + reqArray.toString());
                        } else {
                            pi.setValue("");
                            Log.d(TAG, "doInBackground: " + "inv: " + " EMPTY");
                        }
                        pi.setType(String.class);
                        request.addProperty(pi);
                    } else if (mInvoiceDouble.isChecked() && mRequestArr != null) {
                        pi = new PropertyInfo();
                        pi.setName("inv");
                        pi.setValue(mRequestArr.toString());
                        pi.setType(String.class);
                        request.addProperty(pi);

                        Log.d(TAG, "doInBackground: jsonSet:: --==> " + mRequestArr.toString());
                    } else {
                        pi = new PropertyInfo();
                        pi.setName("inv");
                        pi.setValue("");
                        pi.setType(String.class);
                        request.addProperty(pi);
                        Log.d(TAG, "doInBackground: jsonSet:: --==> " + "** EMPTY **");
                    }
                }

                pi = new PropertyInfo();
                pi.setName("cnor_mob");
                pi.setValue(mCnor.getText().toString());
                Log.d(TAG, "doInBackground: cnor_mob==> " + mCnor.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("inv_value");
                pi.setValue(mInvoiceValue.getText().toString());
                Log.d(TAG, "doInBackground: inv_value==> " + mInvoiceValue.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);


                Log.d(TAG, "doInBackground:====> " + "M:: " + "" + pickupModel.getCnorMobile() + " \n D: " + pickupModel.getDivCode() + "\n I:: " + pickupModel.getInvoiceValue());
                ////////////////////////////////

                pi = new PropertyInfo();
                pi.setName("branch_code");
                pi.setValue(pickupBranch);
                Log.d(TAG, "doInBackground: pickupBranch: " + pickupBranch);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cust_code");
                pi.setValue(custcode.getText().toString());
                Log.d(TAG, "doInBackground: cust_code: " + custcode.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("docket_no");
                Log.d(TAG, "doInBackground: docket_no: " + barcodeedit.getText().toString());
                pi.setValue(barcodeedit.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("pincode");
                Log.d(TAG, "doInBackground: pincode: " + pincode.getText().toString());
                pi.setValue(pincode.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cnee_mobile");
                pi.setValue(cnee_mobile.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("dlybrn");
                pi.setValue(dlybranch.getText().toString());

                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("basis");
                Log.d(TAG, "doInBackground: basis: " + basis.getSelectedItemPosition() + 1);
                pi.setValue(basis.getSelectedItemPosition() + 1);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("tot_pk");
                pi.setValue(totpkt.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("actwt");
                pi.setValue(actwt.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("chgwt");
                pi.setValue(chargewt.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("frt");
                pi.setValue(freight.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("totfrt");
                pi.setValue(totfrt.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("codyn");
                Log.d(TAG, "doInBackground: codyn: " + codcheck);
                pi.setValue(codcheck.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                if (codcheck.equalsIgnoreCase("n")) {
                    pi = new PropertyInfo();
                    pi.setName("codamt");
                    Log.d(TAG, "doInBackground: codamt: " + 0);
                    pi.setValue("0");
                    pi.setType(String.class);
                    request.addProperty(pi);
                } else {
                    pi = new PropertyInfo();
                    pi.setName("codamt");
                    Log.d(TAG, "doInBackground: codamt: " + codcollect.getText().toString());
                    pi.setValue(codcollect.getText().toString());
                    pi.setType(String.class);
                    request.addProperty(pi);
                }

                pi = new PropertyInfo();
                pi.setName("permit");
                Log.d(TAG, "doInBackground: permit: " + permit_Y_N);
                pi.setValue(permit_Y_N);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("attachment");
                Log.d(TAG, "doInBackground: attachment: " + strAttachment);
                pi.setValue(strAttachment);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("from_ser");
                Log.d(TAG, "doInBackground: from_ser: " + simplifiedList.get(0));
                pi.setValue(simplifiedList.get(0));
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("aud_user");
                Log.d(TAG, "doInBackground: aud_user: " + ba_code_d);
                pi.setValue(ba_code_d.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("bacode");
                Log.d(TAG, "doInBackground: bacode: " + customSharedPreference.getString("pickupBA", ""));
                customSharedPreference = getSharedPreferences(
                        BA_Login.MY_PREFS_NAME, MODE_PRIVATE);
                pi.setValue(customSharedPreference.getString("pickupBA", ""));
                // pi.setValue(ba_code_d.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("division_code");
                Log.d(TAG, "doInBackground: division_code: " + strDivisionCode);
                pi.setValue(strDivisionCode);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("goods_code");
                Log.d(TAG, "doInBackground: goods_code: " + arrayPickUuGood.get(
                        goodscodespi.getSelectedItemPosition()).get(
                        DBHandler_Delivery.good_id));
                pi.setValue(arrayPickUuGood.get(
                        goodscodespi.getSelectedItemPosition()).get(
                        DBHandler_Delivery.good_id));
                pi.setType(String.class);
                request.addProperty(pi);

                try {
                    pi = new PropertyInfo();
                    pi.setName("totalsticker");
                    String totalSticker = simplifiedList.toString();
                    Log.d(TAG, "doInBackground: totalsticker: " + totalSticker.substring(1, totalSticker.length() - 1));
                    pi.setValue(totalSticker.substring(1, totalSticker.length() - 1));
                    pi.setType(String.class);
                } catch (Exception e) {
                    pi = new PropertyInfo();
                    pi.setName("totalsticker");
                    pi.setValue("");
                    pi.setType(String.class);
                }

                request.addProperty(pi);

                // LOCATIONS fields

//                    ===============================================================================

          /*      GpsLocationTracker tracker = new GpsLocationTracker(Pick_Up_Data_Class.this);
                double lat = tracker.getLatitude();
                double lon = tracker.getLongitude();
                String address = tracker.getUserAddress(lat, lon);*/

                mAddress = (mAddress == null) ? "NA" : mAddress;

                String imei = Util.getStringPreferences(Pick_Up_Data_Class.this, Util.PREFS_IMEI, "");

//                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy hh:mm:ss", Locale.getDefault());
//                String datetime = sdf.format(new Date());

                SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss", Locale.US);
                String datetime = sdf.format(new Date());

                pi = new PropertyInfo();
                pi.setName("latitude");
                pi.setValue(mLatitude);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("longitude");
                pi.setValue(mLongitude);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("location");
                pi.setValue(mAddress);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("imei_no");
                pi.setValue(imei);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("loc_date");
                pi.setValue(datetime);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("mobile_ba");
                pi.setValue(customSharedPreference.getString("pickupBA", ""));
                pi.setType(String.class);
                request.addProperty(pi);

                String tbbFlag = handlerdata.getCustTbbFlag(custdetail,"N");
                pi = new PropertyInfo();
                pi.setName("tbb_flag");
                pi.setValue(tbbFlag);
                pi.setType(String.class);
                request.addProperty(pi);
//              ===========================================================================


                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                Log.d("EResult", "" + request.toString());
                HttpTransportSE httpTransport = new HttpTransportSE(String_URL);
                // ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);

                    SoapObject resultSoap = (SoapObject) envelop.bodyIn;

                    // Log.d("D:EmpLoyeCode", "" + resultSoap.toString());

                    resultstickersubmit = resultSoap.getProperty(0).toString().split("\\|");
                    Log.d(TAG, "doInBackground: resultSticker===> " + resultstickersubmit);

                    //Log.d("EResult", "" + result.toString());

                } catch (XmlPullParserException e) {
                    e.printStackTrace();
                }
            } catch (Exception e) {
                Log.e(TAG, "doInBackground: ===========>");
                e.printStackTrace();
            }
            return values;

        }

        protected void onPostExecute(ArrayList<String> result1) {
            super.onPostExecute(result1);
            if (Pick_Up_Data_Class.this.isFinishing()) {
                return;
            }
            dismissProgressDialog();
            try {
                if (resultstickersubmit[0].equalsIgnoreCase("SUCCESS")) {
                    // Delete docket from local DB. to ensure "No duplicacy"
                    handler.deletePickUpDocket(barcodeedit.getText().toString());
                    //refreshPickupForm();

                    /**
                     *  Uncomment to Activate Printing
                     */
//                    docketSubmittedSuccessfully();

                    docketSubmitWithoutPrint();
                } else if (resultstickersubmit[0].equalsIgnoreCase("MSG")) {
                    // Delete docket from local DB. to ensure "No duplicacy"
                    handler.deletePickUpDocket(barcodeedit.getText().toString());

                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                            context);
                    alertDialogBuilder.setTitle("Message");
                    alertDialogBuilder
                            .setMessage(resultstickersubmit[1])
                            .setCancelable(false)
                            .setNegativeButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(
                                                DialogInterface dialog, int id) {
                                            dialog.dismiss();
                                            // Submit Success
                                            /**
                                             *  Uncomment to Activate Printing
                                             */
//                                            docketSubmittedSuccessfully();
                                            docketSubmitWithoutPrint();
                                        }
                                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();
                } else {
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                            context);
                    alertDialogBuilder.setTitle("Error!");
                    alertDialogBuilder
                            .setMessage(resultstickersubmit[1])
                            .setCancelable(false)
                            .setNegativeButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(
                                                DialogInterface dialog, int id) {
                                            dialog.dismiss();
                                        }
                                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();
                }
            } catch (ActivityNotFoundException e) {
                // Chrome is probably not installed
            } catch (Exception e) {
                e.printStackTrace();
                String msg = getResources().getString(R.string.alert_someting_wrong);
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            }
        }

        public void docketSubmitWithoutPrint() {
            // Delete from local DB
            handler.deletePickUpDocket(barcodeedit.getText().toString());

            String title = getResources().getString(R.string.alert_title_pickup_submit);
            String msg = "Docket Details Submitted Successfully";
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                    context);
            alertDialogBuilder.setTitle(title);
            alertDialogBuilder
                    .setMessage(msg)
                    .setCancelable(false)
                    .setNegativeButton("OK",
                            new DialogInterface.OnClickListener() {
                                public void onClick(
                                        DialogInterface dialog, int id) {
                                    dialog.dismiss();
                                    Intent intent = new Intent(Pick_Up_Data_Class.this, PickUp_Summary_Report.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    intent.putExtra("BRANCH_CODE", branch_name_d);
                                    intent.putExtra("BA_CODE", ba_code_d);
                                    intent.putExtra("BA_NAME", ba_name_dt);
                                    startActivityForResult(intent, REQUEST_PICKUP_SUMMARY_REFRESH);
                                }
                            });
            AlertDialog alertDialog = alertDialogBuilder.create();
            // show it
            alertDialog.show();
        }


        public void docketSubmittedSuccessfully() {
            handler.deletePickUpDocket(barcodeedit.getText().toString());
//            handler.deletePickUpSubmit(barcodeedit.getText().toString());

            String title = getResources().getString(R.string.alert_title_pickup_submit);
//            String msg = getResources().getString(R.string.alert_msg_pickup_submit);
            String msg = "Docket submitted Successfully. Do you want to Print Receipt?";
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                    context);
            alertDialogBuilder.setTitle(title);
            alertDialogBuilder
                    .setMessage(msg)
                    .setCancelable(false)
                    .setPositiveButton("YES", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                            Intent intent = new Intent(Pick_Up_Data_Class.this, LivePrintBookingSlip.class);
                            intent.putExtra("brnch_cde", branch_name_d.toUpperCase());
                            intent.putExtra("docket_no", barcodeedit.getText().toString());
                            startActivity(intent);
                            // Finish current Activity
                            Pick_Up_Data_Class.this.finish();
                        }
                    })
                    .setNegativeButton("NO",
                            new DialogInterface.OnClickListener() {
                                public void onClick(
                                        DialogInterface dialog, int id) {
                                    dialog.dismiss();
                                    Intent intent = new Intent(Pick_Up_Data_Class.this, PickUp_Summary_Report.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    intent.putExtra("BRANCH_CODE", branch_name_d);
                                    intent.putExtra("BA_CODE", ba_code_d);
                                    intent.putExtra("BA_NAME", ba_name_dt);
                                    startActivityForResult(intent, REQUEST_PICKUP_SUMMARY_REFRESH);
                                }
                            });
            AlertDialog alertDialog = alertDialogBuilder.create();
            // show it
            alertDialog.show();
        }
    }

   /* public class AllDivisionsAsync extends AsyncTask<Void, Void, String> {
        private ProgressDialog pDialog;

        @Override
        protected void onPreExecute() {
            pDialog = new ProgressDialog(Pick_Up_Data_Class.this);
            pDialog.setMessage("Loading..Please wait!");
            pDialog.show();
        }

        @Override
        protected String doInBackground(Void... params) {
            String response = null;
            try {
                final String METHOD = "All_DIV";
                CRMSoapCall soapCall = new CRMSoapCall();
                response = soapCall.SoapCallingSTR(UtilImage.TestURL(), METHOD, UtilImage.NameSpace(), null);
            } catch (Exception e) {
                e.printStackTrace();
            }

            return response;
        }

        @Override
        protected void onPostExecute(String response) {
            pDialog.dismiss();
            divCodeList = new ArrayList<>();
            if (response != null) {
                try {
                    JSONArray resultArr = new JSONArray(response);
                    int len = resultArr.length();
                    for (int i = 0; i < len; i++) {
                        JSONObject resultObj = resultArr.getJSONObject(i);

                        String divName = resultObj.getString("DIV_NAME");
                        int divValue = resultObj.getInt("DIV_VALUE");
                        PickupDivisionCodesModel divisionCodes = new PickupDivisionCodesModel(divName, divValue);
                        divCodeList.add(divisionCodes);
                    }
                    if (divCodeList.size() > 0) {
                        ArrayList<String> allDivCodes = new ArrayList<>();
                        //ArrayList<HashMap<String, String>> allDivCodes = new ArrayList<>();
                        int length = divCodeList.size();
                        for (int i = 0; i < length; i++) {
                            //HashMap<String, String> divCode = new HashMap<>();

                            Iterator<PickupDivisionCodesModel> iterator = divCodeList.iterator();
                            if (iterator.hasNext()) {
                                PickupDivisionCodesModel pickupDivCodes = divCodeList.get(i);
                                String divName = pickupDivCodes.getDivName();
                                int divValue = pickupDivCodes.getDivValue();
                                allDivCodes.add(divName);
                            }
                        }
                        ArrayAdapter<String> divCodesAdapter = new ArrayAdapter<String>(Pick_Up_Data_Class.this, android.R.layout.simple_spinner_item, allDivCodes);
                        divCodesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        mDivCode.setAdapter(divCodesAdapter);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                UtilImage.showAlertMessage(Pick_Up_Data_Class.this, "Div code not found", "Division code not found..Retry", 0);
            }
        }
    }*/

  /*  public class AsyncTaskGoodsCode extends
            AsyncTask<String, String, ArrayList<String>> {

        // String URL = "http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "GetGoods_Code";
        String basisspiner;
        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;

        public AsyncTaskGoodsCode(Context context) {
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            // dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            goodsdata = new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            //Log.d("rahul branch", "in Do in background");
            publishProgress("Goods Code"); // Calls onProgressUpdate()

            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                        SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request);
                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                httpTransport.debug = true;
                try {

                    httpTransport.call(NAMESPACE + METHOD, envelop);

                    SoapObject result = (SoapObject) envelop.bodyIn;

                    //Log.d("Basis", ": " + result.getProperty(0));

                    SoapObject array = (SoapObject) result.getProperty(0);

                    String goodscode = array.getProperty(0).toString();
                    //Log.d("goodscode", goodscode);
                    for (int i = 0; i < array.getPropertyCount(); i++) {

                        // goodsdata.add(array.getProperty(i).toString().trim());
                        String gdscode[] = array.getProperty(i).toString()
                                .split("\\-");
                        // String gds=gdscode[1];
                        //Log.d("ID", gdscode[0]);
                        //Log.d("Value", gdscode[1]);
                        goodslist.add(gdscode[1]);
                        goodslistId.add(gdscode[0]);
                        // goodscode_d.put(gdscode[1],gdscode[0]);
                        // goodslist.add(gdscode[1]);

                    }

                } catch (AsynchronousCloseException e) {

                    e.getMessage();

                }
            } catch (Exception e) {
                e.getMessage();

                e.printStackTrace();

            }
            return values;

        }

        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();
            try {

                ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(
                        context, android.R.layout.simple_spinner_item,
                        goodslist);

                dataAdapter
                        .setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                goodscodespi.setAdapter(dataAdapter);

            } catch (Exception ex) {
                ex.printStackTrace();
                ex.getMessage();
            }
        }
    }*/

    /*****************************    Spinner Item Select Listener      ****************************************/

    /**
     * Div code on HOLD by Vikas sir
     */
  /*  private void divisionCodeItemSelectListener() {
        mDivCode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                //mDivCode.setSelection(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }*/
    private void basisSpinnerItemSelectListener() {
        basis.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, View view,
                                       int position, long id) {

                int itePos = basis.getSelectedItemPosition() + 1;
                Log.d(TAG, "onItemSelected:pos::  ===> " + itePos);

                if (arrayBooking.get(position).equalsIgnoreCase("TBB")
                        || arrayBooking.get(position).equalsIgnoreCase("BOD")) {
                    totfrt.setText("50");
                } else if (arrayBooking.get(position).equalsIgnoreCase("PAID") || arrayBooking.get(position).equalsIgnoreCase("FOD")) {
                    totfrt.setText("");
                    if (arrayDocketNo.size() == 1) {
                        totfrt.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_totalFRT));
                    }
                }

                String item = (String) parent.getItemAtPosition(position);
                // Toast.makeText(getApplicationContext(), item,
                // Toast.LENGTH_SHORT).show();
                Enumeration<String> enumer = hashbasis.keys();
                while (enumer.hasMoreElements()) {
                    String keyFromTable = (String) enumer.nextElement();
                    // get Returns the value to which the specified key is
                    // mapped,
                    // or null if this map contains no mapping for the key
                    // System.out.println(keyFromTable + " = " +
                    // hashbasis.get(keyFromTable));

                    if (keyFromTable.equals(item)) {
                        rahulbasis = hashbasis.get(keyFromTable);
                        System.out.println(keyFromTable + " Rahul "
                                + hashbasis.get(keyFromTable));
                        //Log.e("HAS", hashbasis.get(keyFromTable) + "rahul"
                        //	+ rahulbasis);
                    }
                }
            }

            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }


    /****************************     Radio Button Click Listener    **************************************/

    private void radioGrpInvoiceNoCheckedListener() {
        mRadioGrpInvoiceNo.setOnCheckedChangeListener(new OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, @IdRes int checkedId) {
                String dwbNo = barcodeedit.getText().toString();
                int dwbNoLength = dwbNo.length();

                switch (checkedId) {
                    case R.id.radio_invoice_single:
                        if (dwbNoLength == 9 || dwbNoLength == 12) {
                            mLayoutSingleInvoice.setVisibility(View.VISIBLE);
                            mSingleDwbNo.setText(dwbNo);
                        } else {
                            Util.showAlertMessage(Pick_Up_Data_Class.this, "Wrong DWB No", "Please check docket number and try again!", 0);
                        }
                      /*  try {
                            JSONArray reqArr = new JSONArray();
                            JSONObject reqObj = new JSONObject();
                            reqObj.put("dwb_no", "453391772");
                            reqArr.put(reqObj);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }*/
                        break;

                    case R.id.radio_invoice_multiple:
                        mLayoutSingleInvoice.setVisibility(View.GONE);
                        //Intent invoiceNo = new Intent(Pick_Up_Data_Class.this, PickupInvoiceNoHelperActivity.class);
                        Intent invoiceNo = new Intent(Pick_Up_Data_Class.this, PickupMultipleInvoiceTable.class);
                        if (dwbNoLength == 9 || dwbNoLength == 12) {
                            invoiceNo.putExtra("ba_name", ba_name_dt);
                            invoiceNo.putExtra("dwb_no", dwbNo);
                            //startActivity(invoiceNo);
                            startActivityForResult(invoiceNo, REQUEST_PICKUP_MULTIPLE_INVOICE);
                        } else {
                            Util.showAlertMessage(Pick_Up_Data_Class.this, "Wrong DWB No", "Please check docket number and try again!", 0);
                        }
                        break;
                }
            }
        });
    }

    private void radioGrpPermitCheckedListener() {
        rgrpPermit.setOnCheckedChangeListener(new OnCheckedChangeListener() {

            @SuppressWarnings("deprecation")
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.checkBox1_yes_permit_102:

                        permit_Y_N = "Y";
                        if (codcheck != null) {
                            if (codcheck.endsWith("Y")) {
                                if (pincode.getText().toString().equalsIgnoreCase("")) {
                                    pincode.setError("Enter PinCode");
                                    pincode.requestFocus();
                                    pincode.setCursorVisible(true);
                                    //serial_y.setChecked(false);
                                } else if (mInvoiceValue.getText().toString().equalsIgnoreCase("")) {
                                    mInvoiceValue.setError("Enter Invoice value");
                                    mInvoiceValue.requestFocus();
                                    mInvoiceValue.setCursorVisible(true);
                                    //serial_y.setChecked(false);
                                } else if (dlybranch.getText().toString()
                                        .equalsIgnoreCase("")) {
                                    dlybranch.setError("Enter Dly Branch");
                                    dlybranch.requestFocus();
                                    dlybranch.setCursorVisible(true);
                                    //serial_y.setChecked(false);
                                } else if (totpkt.getText().toString()
                                        .equalsIgnoreCase("")) {
                                    totpkt.setError("Enter Tot. PKT");
                                    totpkt.requestFocus();
                                    totpkt.setCursorVisible(true);
                                    //serial_y.setChecked(false);
                                } else if (actwt.getText().toString()
                                        .equalsIgnoreCase("")) {
                                    actwt.setError("Enter ACT WT.");
                                    actwt.requestFocus();
                                    actwt.setCursorVisible(true);
                                    //serial_y.setChecked(false);
                                } else if (chargewt.getText().toString()
                                        .equalsIgnoreCase("")) {
                                    chargewt.setError("Enter Charge WT.");
                                    chargewt.requestFocus();
                                    chargewt.setCursorVisible(true);
                                    //serial_y.setChecked(false);
                                }
/*                                else if (freight.getText().toString().isEmpty()) {
                                    freight.setError("Enter FRT.");
                                    freight.requestFocus();
                                    freight.setCursorVisible(true);
                                } */
                              /*  else if (totfrt.getText().toString()
                                        .equalsIgnoreCase("")) {
                                    totfrt.setError("Enter Tot. FRT.");
                                    totfrt.requestFocus();
                                    totfrt.setCursorVisible(true);
                                    //serial_y.setChecked(false);
                                } */
                                else if (codcollect.getText().toString()
                                        .equalsIgnoreCase("")) {
                                    AlertDialog alertDialog = new AlertDialog.Builder(
                                            context).create();

                                    // Setting Dialog Title
                                    alertDialog.setTitle("Field Mandatory");

                                    // Setting Dialog Message
                                    alertDialog.setMessage("Please Enter COD AMT.");

                                    // Setting Icon to Dialog
                                    alertDialog.setIcon(R.drawable.alert);

                                    // Setting OK Button
                                    alertDialog.setButton("OK",
                                            new DialogInterface.OnClickListener() {
                                                public void onClick(
                                                        DialogInterface dialog,
                                                        int which) {
                                                    // Write your code here to execute
                                                    // after dialog closed
                                                    dialog.cancel();
                                                    codcollect.requestFocus();
                                                    codcollect.setText("");
                                                    codcollect.setCursorVisible(true);
                                                }
                                            });

                                    // Showing Alert Message
                                    alertDialog.show();
                                } else {
                                    permit_Y_N = "Y";

                                    //permit_y.setChecked(true);
//                                    btnLabel.setEnabled(true);
//                                    btnLabel.setTextColor(Color.rgb(255, 141, 0));
                                    // Log.e("Pincode",
                                    // pincode.getText().toString().toString());

                                }
                            } else {
                                permit_Y_N = "Y";
//                                btnLabel.setEnabled(true);
//                                btnLabel.setTextColor(Color.rgb(255, 141, 0));
                            }
                        }
                        break;

                    case R.id.checkBox2_no_permit_103:
                        // l1013.setVisibility(View.VISIBLE);
                        permit_Y_N = "N";
                        if (pincode.getText().toString().equalsIgnoreCase("")) {
                            pincode.setError("Enter PinCode");
                            pincode.requestFocus();
                            pincode.setCursorVisible(true);
                        } else if (mInvoiceValue.getText().toString().equalsIgnoreCase("")) {
                            mInvoiceValue.setError("Enter Invoice value");
                            mInvoiceValue.requestFocus();
                            mInvoiceValue.setCursorVisible(true);
                            //serial_y.setChecked(false);
                        } else if (dlybranch.getText().toString()
                                .equalsIgnoreCase("")) {
                            dlybranch.setError("Enter Dly Branch");
                            dlybranch.requestFocus();
                            dlybranch.setCursorVisible(true);
                        } else if (totpkt.getText().toString().equalsIgnoreCase("")) {
                            totpkt.setError("Enter Tot. PKT");
                            totpkt.requestFocus();
                            totpkt.setCursorVisible(true);
                        } else if (actwt.getText().toString().equalsIgnoreCase("")) {
                            actwt.setError("Enter ACT WT.");
                            actwt.requestFocus();
                            actwt.setCursorVisible(true);
                        } else if (chargewt.getText().toString()
                                .equalsIgnoreCase("")) {
                            chargewt.setError("Enter Charge WT.");
                            chargewt.requestFocus();
                            chargewt.setCursorVisible(true);
                        }
/*                        else if (freight.getText().toString().isEmpty()) {
                            freight.setError("Enter FRT.");
                            freight.requestFocus();
                            freight.setCursorVisible(true);
                        }
                        else if (totfrt.getText().toString().equalsIgnoreCase("")) {
                            totfrt.setError("Enter Tot. FRT.");
                            totfrt.requestFocus();
                            totfrt.setCursorVisible(true);
                        } */
                        else if (codcollect.getText().toString()
                                .equalsIgnoreCase("")) {
                            if (codcheck != null) {
                                if (codcheck.endsWith("Y")) {
                                    AlertDialog alertDialog = new AlertDialog.Builder(
                                            context).create();

                                    // Setting Dialog Title
                                    alertDialog.setTitle("Field Mandatory");

                                    // Setting Dialog Message
                                    alertDialog.setMessage("Please Enter COD AMT.");

                                    // Setting Icon to Dialog
                                    alertDialog.setIcon(R.drawable.alert);

                                    // Setting OK Button
                                    alertDialog.setButton("OK",
                                            new DialogInterface.OnClickListener() {
                                                public void onClick(
                                                        DialogInterface dialog,
                                                        int which) {
                                                    // Write your code here to execute
                                                    // after dialog closed
                                                    dialog.cancel();
                                                    codcollect.requestFocus();
                                                    codcollect.setText("");
                                                    codcollect.setCursorVisible(true);
                                                }
                                            });

                                    // Showing Alert Message
                                    alertDialog.show();
                                }
                            }
                        } else {
                            permit_Y_N = "N";
//                            btnLabel.setEnabled(true);
//                            btnLabel.setTextColor(Color.rgb(255, 141, 0));
                        }
                        break;
                }
            }
        });
    }


    private void radioGrpCodCheckedListener() {
        cod.setOnCheckedChangeListener(new OnCheckedChangeListener() {

            @SuppressWarnings("deprecation")
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.checkBox1_yes_pickup_101:
                        codcheck = "Y";

                        if (pincode.getText().toString().equalsIgnoreCase("")) {
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            alertDialog.setTitle("Field Mandatory");
                            alertDialog.setMessage("Please Enter Pincode");
                            alertDialog.setIcon(R.drawable.alert);
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.cancel();
                                            pincode.requestFocus();
                                            pincode.setCursorVisible(true);
                                            //cod_y.setChecked(false);

                                        }
                                    });

                            alertDialog.show();
                        } else if (dlybranch.getText().toString()
                                .equalsIgnoreCase("")) {
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();
                            alertDialog.setTitle("Field Mandatory");
                            alertDialog.setMessage("Please Enter Delivery Branch");
                            alertDialog.setIcon(R.drawable.alert);
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            dlybranch.requestFocus();
                                            dlybranch.setCursorVisible(true);
                                            //cod_y.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        } else if (totpkt.getText().toString().equalsIgnoreCase("")) {
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            // Setting Dialog Title
                            alertDialog.setTitle("Field Mandatory");

                            // Setting Dialog Message
                            alertDialog.setMessage("Please Enter Total Packet");

                            // Setting Icon to Dialog
                            alertDialog.setIcon(R.drawable.alert);

                            // Setting OK Button
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            totpkt.requestFocus();
                                            totpkt.setCursorVisible(true);
                                            //cod_y.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        } else if (actwt.getText().toString().equalsIgnoreCase("")) {
                            actwt.setError("Enter ACT WT.");
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            // Setting Dialog Title
                            alertDialog.setTitle("Field Mandatory");

                            // Setting Dialog Message
                            alertDialog.setMessage("Please Enter ACT Weight");

                            // Setting Icon to Dialog
                            alertDialog.setIcon(R.drawable.alert);

                            // Setting OK Button
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            actwt.requestFocus();
                                            actwt.setCursorVisible(true);
                                            //cod_y.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        } else if (chargewt.getText().toString()
                                .equalsIgnoreCase("")) {
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            // Setting Dialog Title
                            alertDialog.setTitle("Field Mandatory");

                            // Setting Dialog Message
                            alertDialog.setMessage("Please Enter Charge Weight");

                            // Setting Icon to Dialog
                            alertDialog.setIcon(R.drawable.alert);

                            // Setting OK Button
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            chargewt.requestFocus();
                                            chargewt.setCursorVisible(true);
                                            //cod_y.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        }
                        /*else if (freight.getText().toString().equalsIgnoreCase("")) {
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            // Setting Dialog Title
                            alertDialog.setTitle("Field Mandatory");

                            // Setting Dialog Message
                            alertDialog.setMessage("Please Enter Frt. Value");

                            // Setting Icon to Dialog
                            alertDialog.setIcon(R.drawable.alert);

                            // Setting OK Button
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            //cod_y.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        }
                        else if (totfrt.getText().toString().equalsIgnoreCase("")) {
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            // Setting Dialog Title
                            alertDialog.setTitle("Field Mandatory");

                            // Setting Dialog Message
                            alertDialog.setMessage("Please Enter Total Frt. Value");

                            // Setting Icon to Dialog
                            alertDialog.setIcon(R.drawable.alert);

                            // Setting OK Button
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            //cod_y.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        }*/
                        else {
                            codcheck = "Y";
                            //Log.e("CHK", String.valueOf(checkedId));
                            l1011.setVisibility(View.VISIBLE);
                            l1012.setVisibility(View.VISIBLE);
                            if (arrayDocketNo.size() == 0) {
                                codcollect.setText("");
                            }

                            //cod_y.setChecked(true);
                        }
                        // l1013.setVisibility(View.VISIBLE);
                        break;

                    case R.id.checkBox2_no_pickup_102:
                        codcheck = "N";
                        l1011.setVisibility(View.GONE);
                        if (pincode.getText().toString().equalsIgnoreCase("")) {
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            // Setting Dialog Title
                            alertDialog.setTitle("Field Mandatory");

                            // Setting Dialog Message
                            alertDialog.setMessage("Please Enter Pincode");

                            // Setting Icon to Dialog
                            alertDialog.setIcon(R.drawable.alert);

                            // Setting OK Button
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            pincode.requestFocus();
                                            pincode.setCursorVisible(true);
                                            //cod_n.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        } else if (dlybranch.getText().toString()
                                .equalsIgnoreCase("")) {
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            // Setting Dialog Title
                            alertDialog.setTitle("Field Mandatory");

                            // Setting Dialog Message
                            alertDialog.setMessage("Please Enter Delivery Branch");

                            // Setting Icon to Dialog
                            alertDialog.setIcon(R.drawable.alert);

                            // Setting OK Button
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            dlybranch.requestFocus();
                                            dlybranch.setCursorVisible(true);
                                            //cod_n.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        } else if (totpkt.getText().toString().equalsIgnoreCase("")) {
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            // Setting Dialog Title
                            alertDialog.setTitle("Field Mandatory");

                            // Setting Dialog Message
                            alertDialog.setMessage("Please Enter Total Packet");

                            // Setting Icon to Dialog
                            alertDialog.setIcon(R.drawable.alert);

                            // Setting OK Button
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            totpkt.requestFocus();
                                            totpkt.setCursorVisible(true);
                                            //cod_n.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        } else if (actwt.getText().toString().equalsIgnoreCase("")) {
                            // actwt.setError("Enter ACT WT.");
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            // Setting Dialog Title
                            alertDialog.setTitle("Field Mandatory");

                            // Setting Dialog Message
                            alertDialog.setMessage("Please Enter ACT Weight");

                            // Setting Icon to Dialog
                            alertDialog.setIcon(R.drawable.alert);

                            // Setting OK Button
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            actwt.requestFocus();
                                            actwt.setCursorVisible(true);
                                            //cod_n.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        } else if (chargewt.getText().toString()
                                .equalsIgnoreCase("")) {
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            // Setting Dialog Title
                            alertDialog.setTitle("Field Mandatory");

                            // Setting Dialog Message
                            alertDialog.setMessage("Please Enter Charge Weight");

                            // Setting Icon to Dialog
                            alertDialog.setIcon(R.drawable.alert);

                            // Setting OK Button
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            chargewt.requestFocus();
                                            chargewt.setCursorVisible(true);
                                            //cod_n.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        }
                        /*else if (freight.getText().toString().equalsIgnoreCase("")) {
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            // Setting Dialog Title
                            alertDialog.setTitle("Field Mandatory");

                            // Setting Dialog Message
                            alertDialog.setMessage("Please Enter Freight Value");

                            // Setting Icon to Dialog
                            alertDialog.setIcon(R.drawable.alert);

                            // Setting OK Button
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            freight.requestFocus();
                                            freight.setCursorVisible(true);
                                            //cod_n.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        } else if (totfrt.getText().toString().equalsIgnoreCase("")) {
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();

                            // Setting Dialog Title
                            alertDialog.setTitle("Field Mandatory");

                            // Setting Dialog Message
//                            alertDialog.setMessage("Please Enter Total Frt. Value");

                            // Setting Icon to Dialog
                            alertDialog.setIcon(R.drawable.alert);

                            // Setting OK Button
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            // Write your code here to execute after
                                            // dialog closed
                                            dialog.cancel();
                                            totfrt.requestFocus();
                                            totfrt.setCursorVisible(true);
                                            //cod_n.setChecked(false);
                                            // Toast.makeText(getApplicationContext(),
                                            // "You clicked on OK",
                                            // Toast.LENGTH_SHORT).show();
                                        }
                                    });

                            // Showing Alert Message
                            alertDialog.show();
                        }*/
                        else {
                            codcheck = "N";
                            l1011.setVisibility(View.GONE);
                            l1012.setVisibility(View.VISIBLE);
                            //cod_n.setChecked(true);
                        }

                        break;
                }

            }
        });
    }


    /*************************************     Button Click Listener            ******************************************/

    private void okButtonClickListener() {
        okcust.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                try {

                    String CustCodeGet = custcode.getText().toString();
                    if (custcode.getText().toString().equals("")) {
                        custcode.setError("Please Enter Correct Customer Code");
                        custcode.requestFocus();
                        custcode.setCursorVisible(true);
                    } else {
                        barcodeedit.setEnabled(true);
                        custdetail = custcode.getText().toString();
                        /*Enumeration<String> enumer = custcodehastable.keys();
                        String keyFromTable = (String) enumer.nextElement();*/
                        //Log.e("keyFromTable", custVOList.toString());
                        boolean bol = custVOList.contains(custdetail);

                        if (CustCodeGet.length() < 7) {
                            bol = false;
                            custcode.setError("Please Enter 7 digit Customer Code");
                            custcode.requestFocus();
                            custcode.setCursorVisible(true);
                        }

                        if (bol == true) {
                            strCustFlag = handlerdata.getCustFlag(custdetail,"N");  // custdetail = custcode
                            Log.e("CC", strCustFlag);

                            custcode.setTextColor(Color.DKGRAY);
                            custcode.setCursorVisible(true);
                            custcode.setEnabled(false);
                            l101.setVisibility(View.VISIBLE);
                            l104.setVisibility(View.VISIBLE);
                            l102.setVisibility(View.VISIBLE);
                            l103.setVisibility(View.VISIBLE);
                            // l105.setVisibility(View.VISIBLE);
                            l106.setVisibility(View.VISIBLE);
                            l107.setVisibility(View.VISIBLE);
                            l108.setVisibility(View.VISIBLE);
                            l109.setVisibility(View.VISIBLE);
                            layoutFrt.setVisibility(View.VISIBLE);
                            layoutRisk.setVisibility(View.VISIBLE);
                            l1010.setVisibility(View.VISIBLE);
                            l1015_disc.setVisibility(View.VISIBLE);

                            l1011.setVisibility(View.GONE);
                            l1012.setVisibility(View.VISIBLE);
                            l1013.setVisibility(View.VISIBLE);

                            layoutCnorMobile.setVisibility(View.VISIBLE);
                            layoutInvoiceValue.setVisibility(View.VISIBLE);
                            layoutInvoiceNumber.setVisibility(View.VISIBLE);
//                            layoutDivCode.setVisibility(View.VISIBLE);

                            int checkBasisNotZero = basis.getSelectedItemPosition() + 1;
                            if (checkBasisNotZero == 0) {
                                String msg = getResources().getString(R.string.alert_msg_basis_zero_sync_first);
                                Util.showAlertMessage(context, "", msg, 0);
                            }
                        } else {
                            String title = getResources().getString(R.string.alert_title_pickup_customer_code_ok);
                            String msg = getResources().getString(R.string.alert_msg_pickup_customer_code_ok);
                            Util.showAlertMessage(context, title, msg, 0);
                            Log.e("CC", "False");
                        }

                        // new AsyncTaskCust(context).execute();
                        // new AsyncTaskPickUpSumm(context).execute();

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    e.getMessage();
                }

            }
        });
    }

    private void labelButtonClickListener() {
        btnLabel.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                if (pincode.getText().toString().equalsIgnoreCase("")) {
                    pincode.setError("Enter PinCode");
                    pincode.requestFocus();
                    pincode.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (dlybranch.getText().toString().equalsIgnoreCase("")) {
                    dlybranch.setError("Enter Dly Branch");
                    dlybranch.requestFocus();
                    dlybranch.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (totpkt.getText().toString().equalsIgnoreCase("")) {
                    totpkt.setError("Enter Tot. PKT");
                    totpkt.requestFocus();
                    totpkt.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (actwt.getText().toString().equalsIgnoreCase("")) {
                    actwt.setError("Enter ACT WT.");
                    actwt.requestFocus();
                    actwt.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (freight.getText().toString().equalsIgnoreCase("")) {
                    freight.setError("Enter FREIGHT");
                    freight.requestFocus();
                    freight.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (totfrt.getText().toString().equalsIgnoreCase("")) {
                    totfrt.setError("Enter Tot. FRT.");
                    totfrt.requestFocus();
                    totfrt.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (permit_Y_N.toString().equalsIgnoreCase("Y")) {
                    Intent i = new Intent(Pick_Up_Data_Class.this, Tab1.class);
                    i.putExtra("totpkt", totpkt.getText().toString());
                    startActivity(i);
                } else if (cnee_mobile.getText().toString().equalsIgnoreCase("")) {
                    cnee_mobile.setError("Enter CNEE mobile");
                    cnee_mobile.requestFocus();
                    cnee_mobile.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (mInvoiceValue.getText().toString().equalsIgnoreCase("")) {
                    mInvoiceValue.setError("Enter Invoice value");
                    mInvoiceValue.requestFocus();
                    mInvoiceValue.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (codcheck.endsWith("Y")) {
                    String codAmnt = codcollect.getText().toString();
                    if (codAmnt.isEmpty() || codAmnt.equals("0")) {
                        codcollect.setError("Enter COD Amount");
                    }
                } else {
                    Intent i = new Intent(Pick_Up_Data_Class.this, Tab1.class);
                    i.putExtra("totpkt", totpkt.getText().toString());
                    startActivity(i);
                }
            }
        });
    }


    /****************************       Focus change listener      *************************************/

    private void barcodeFocusListener() {
        barcodeedit.setOnFocusChangeListener(new OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                String barcodevalue = barcodeedit.getText().toString();
                if (!hasFocus) {
                    Enumeration<String> enumer = hashTable.keys();

                    String keyFromTable = (String) enumer.nextElement();

                    String dockets = pickupDocketArray.toString();
                    boolean bol = dockets.contains(barcodevalue);

                    // Log.e("HarmanArray", String.valueOf(pickupDocketArray));
                    // Log.e("Bol", String.valueOf(bol));

                    if (bol == true) {
                        // dwb_code = hashTable.get(keyFromTable);
                        // barcodeedit.setText(dwb_code);
                        dwtFlag = 0;
                        if (barcodevalue.length() < 9) {
                            dwtFlag = 1;
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();
                            alertDialog.setTitle("Error!");
                            alertDialog.setMessage("DWB No is Not valid");
                            alertDialog.setIcon(R.drawable.alert);
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int which) {
                                            barcodeedit.setText("");
                                            barcodeedit.requestFocus();
                                            barcodeedit.setCursorVisible(true);
                                            dwtFlag = 0;
                                        }
                                    });

                            alertDialog.show();

                        } else {
                            strDivisionType = handler.getPickupDocket(barcodeedit.getText().toString());
                            if (strDivisionType.equalsIgnoreCase("21")) {
                                txtDocketType.setText("Sur");
                            } else if (strDivisionType.equalsIgnoreCase("22")) {
                                txtDocketType.setText("Air");
                            } else if (strDivisionType.equalsIgnoreCase("25")) {
                                txtDocketType.setText("GTA");
                            }
                            // Make edittext non editable
                            barcodeedit.setEnabled(false);
                        }

                    } else {
                        // barcodeedit.setError("Not Valid");
                        // Log.e("NotFound",brcodedatavalue+"///////---"+bol);
                        dwtFlag = 1;
                        AlertDialog alertDialog = new AlertDialog.Builder(
                                context).create();
                        alertDialog.setTitle("Error!");
                        alertDialog.setMessage("DWB No is Not valid");
                        alertDialog.setIcon(R.drawable.alert);
                        alertDialog.setButton("OK",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        barcodeedit.setText("");
                                        barcodeedit.requestFocus();
                                        barcodeedit.setCursorVisible(true);
                                        dwtFlag = 0;
                                    }
                                });

                        alertDialog.show();

                    }
                }
            }
        });
    }

    private void consigneeMobileFocusListener() {
        cnee_mobile.setOnFocusChangeListener(new OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                String barcodevalue = cnee_mobile.getText().toString();
                if (!hasFocus) {
                    if (!barcodevalue.isEmpty()) {
                        if (phoneCheck(barcodevalue) == false) {

                            // barcodeedit.setError("Not Valid");
                            // Log.e("NotFound",brcodedatavalue+"///////---"+bol);
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();
                            alertDialog.setTitle("Error!");
                            alertDialog.setMessage("Wrong phone Number");
                            alertDialog.setIcon(R.drawable.alert);
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            cnee_mobile.setText("");
                                            cnee_mobile.requestFocus();
                                            cnee_mobile.setCursorVisible(true);
                                        }
                                    });
                            if (dwtFlag == 1) {

                            } else {
                                alertDialog.show();
                            }


                        }
                    }
                }
            }
        });
    }

    private void cnorMobileFocusChangeListener() {
        mCnor.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                String isMobValid = mCnor.getText().toString();

                if (!hasFocus) {
                    if (!isMobValid.isEmpty()) {
                        if (phoneCheck(isMobValid) == false) {

                            // barcodeedit.setError("Not Valid");
                            // Log.e("NotFound",brcodedatavalue+"///////---"+bol);
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();
                            alertDialog.setTitle("Error!");
                            alertDialog.setMessage("Wrong phone Number");
                            alertDialog.setIcon(R.drawable.alert);
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            mCnor.setText("");
                                            mCnor.requestFocus();
                                            mCnor.setCursorVisible(true);

                                        }
                                    });
                            if (dwtFlag == 1) {

                            } else {
                                alertDialog.show();
                            }
                        }
                    }
                }
            }
        });
    }

    private void pincodeFocusListener() {
        pincode.setOnFocusChangeListener(new OnFocusChangeListener() {

            @SuppressWarnings("deprecation")
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    String barcodevalue = cnee_mobile.getText().toString();
                    if (!barcodevalue.isEmpty()) {
                        if (barcodevalue.length() < 10) {
                            cnee_mobile.requestFocus();
                            cnee_mobile.setCursorVisible(true);
                        }
                    }
                } else {
                    new PinCode().execute();
                }
            }
        });
    }

    private void actualWeightFocusListener() {
        actwt.setOnFocusChangeListener(new OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    if (!actwt.getText().toString().isEmpty()) {
                        Log.d("Actual Weight111", actwt.getText().toString());
                        int intActWt = Integer.parseInt(actwt.getText().toString());
                        Log.d("Actual Weight", strDivisionType + " " + strCustFlag + " " + intActWt);

                        if (strDivisionType == null || strCustFlag == null) {
                            Toast.makeText(context, "Please Sync your Application and try again.", Toast.LENGTH_SHORT).show();
                        } else {
                            if (strDivisionType.equalsIgnoreCase("25") && strCustFlag.equalsIgnoreCase("N") && intActWt < 3000) {

                                AlertDialog alertDialog = new AlertDialog.Builder(
                                        context).create();
                                alertDialog.setTitle("Error!");
                                alertDialog.setMessage("Actual weight should be Greater than or equal 3000");
                                alertDialog.setIcon(R.drawable.alert);
                                alertDialog.setButton("OK",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog, int which) {
                                                actwt.setText("");
                                                actwt.requestFocus();
                                                actwt.setCursorVisible(true);
                                            }
                                        });

                                alertDialog.show();

                            }
                        }
                    }
                }
                if (!hasFocus && chargewt.getText().toString().length() != 0) {
                    try {

                        int actwtvalue = Integer.parseInt(actwt.getText()
                                .toString());
                        int chargewtvalue = Integer.parseInt(chargewt.getText()
                                .toString());
                        //Log.e("actwtvalue", String.valueOf(actwtvalue));
                        //Log.e("chargewtvalue", String.valueOf(chargewtvalue));
                        if ((chargewtvalue > actwtvalue)
                                || (chargewtvalue == actwtvalue)) {
                            chargewt.setText(chargewt.getText().toString());
                            // chargewt.setEnabled(false);
                            chargewt.setTextColor(Color.BLACK);
                        } else {
                            // chargewt.setError("Charge wait not valid");
                            chargewt.setText(actwt.getText().toString());

                        }
                    } catch (Exception e) {
                        // TODO: handle exception
                        e.printStackTrace();
                    }
                }

                if (!actwt.getText().toString().isEmpty()) {
                    chargedWeightRoundup(hasFocus);
                }
            }
        });
    }

    private void chargedWeightFocusListener() {
        chargewt.setOnFocusChangeListener(new OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    try {

                        int actwtvalue = Integer.parseInt(actwt.getText()
                                .toString());
                        int chargewtvalue = Integer.parseInt(chargewt.getText()
                                .toString());
                        //Log.e("actwtvalue", String.valueOf(actwtvalue));
                        //Log.e("chargewtvalue", String.valueOf(chargewtvalue));
                        if ((chargewtvalue > actwtvalue) || (chargewtvalue == actwtvalue)) {
                            chargewt.setText(chargewt.getText().toString());
                            // chargewt.setEnabled(false);
                            chargewt.setTextColor(Color.BLACK);
                        } else {
                            // chargewt.setError("Charge wait not valid");
                            chargewt.setText(actwt.getText().toString());


                        }
                    } catch (Exception e) {
                        // TODO: handle exception
                    }
                }
                if (!chargewt.getText().toString().isEmpty()) {
                    chargedWeightRoundup(hasFocus);
                }
            }
        });
    }

    public void chargedWeightRoundup(boolean hasFocus) {
        if (!hasFocus && chargewt.getText().toString().length() != 0) {
            checkRoundUp();
        }
    }

    public void checkRoundUp() {
        String selectedItem = basis.getSelectedItem().toString();
        String tbbFlag = handlerdata.getCustTbbFlag(custdetail,"N");
        Log.d(TAG, "checkRoundUp: TBB:: " + tbbFlag);

//        if (!tbbFlag.equals("Y")) {
/*        if (selectedItem.equalsIgnoreCase("PAID") || selectedItem.equalsIgnoreCase("FOD")) {
            try {
                int actwtvalue = Integer.parseInt(actwt.getText().toString());
                int chargewtvalue = Integer.parseInt(chargewt.getText().toString());
                int roundedChargedWt = handler.getRoundUpWeight(actwtvalue);
                int maxCgdWt = Math.max(chargewtvalue, roundedChargedWt);
                chargewt.setText(String.valueOf(maxCgdWt));
            } catch (NumberFormatException e) {
                Log.d(TAG, "checkRoundUp: ***************************************");
                e.printStackTrace();
            }
//            }
        }*/

    }

    private void freightFocusListener() {
        freight.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    String frtAmt = freight.getText().toString();
                    if (frtAmt.equalsIgnoreCase("0")) {
                        AlertDialog.Builder alert = new AlertDialog.Builder(
                                context);
                        alert.setMessage("Freight Can't be 0");
                        alert.setPositiveButton("Ok",
                                new DialogInterface.OnClickListener() {

                                    @Override
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.dismiss();
                                        freight.setText("");
                                    }
                                });
                        alert.show();
                    }
                    // Enable Label Button
                    btnLabel.setEnabled(true);
                    btnLabel.setTextColor(Color.rgb(255, 141, 0));
                }
            }
        });
    }

    private void totalFreightFocusListener() {
        totfrt.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    String frtAmt = totfrt.getText().toString();
                    if (frtAmt.equalsIgnoreCase("0")) {
                        AlertDialog.Builder alert = new AlertDialog.Builder(
                                context);
                        alert.setMessage("Total Freight Can't be 0");
                        alert.setPositiveButton("Ok",
                                new DialogInterface.OnClickListener() {

                                    @Override
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.dismiss();
                                        totfrt.setText("");
                                    }
                                });
                        alert.show();

                        Toast.makeText(context, "total freight listener called!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private void totalFrtTextwatcher() {
        totfrt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() != 0) {
                    btnLabel.setEnabled(true);
                    btnLabel.setTextColor(Color.rgb(255, 141, 0));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void invoiceValueFocusListener() {
        mInvoiceValue.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    String invoiceValue = mInvoiceValue.getText().toString();
                    if (invoiceValue.isEmpty()) {
                        Util.showAlertMessage(Pick_Up_Data_Class.this,
                                getResources().getString(R.string.alert_title_invoice_value),
                                getResources().getString(R.string.alert_msg_invoice_value), 0);
                    } else if (invoiceValue.equalsIgnoreCase("0")) {
                        Util.showAlertMessage(Pick_Up_Data_Class.this,
                                getResources().getString(R.string.alert_title_invoice_value_empty),
                                getResources().getString(R.string.alert_msg_invoice_value_empty), 0);
                    }
                }
            }
        });
    }

    private void codCollectedFocusListener() {
        codcollect.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    String frtAmt = codcollect.getText().toString();
                    if (frtAmt.equalsIgnoreCase("0")) {
                        AlertDialog.Builder alert = new AlertDialog.Builder(
                                context);
                        alert.setMessage("Cod Amount Can't be 0");
                        alert.setPositiveButton("Ok",
                                new DialogInterface.OnClickListener() {

                                    @Override
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.dismiss();
                                        codcollect.setText("");
                                        codcollect.requestFocus();
                                    }
                                });
                        alert.show();
                    }
                } else {
                    // Toast.makeText(getApplicationContext(), "rahul Singh",
                    // Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void totalPacketsFocusListener() {
        totpkt.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    String totalPkts = totpkt.getText().toString();
                    if (totalPkts.equalsIgnoreCase("0") || totalPkts.equals("")) {
                        String title = getResources().getString(R.string.alert_title_total_packets);
                        String msg = getResources().getString(R.string.alert_msg_total_packets);
                        Util.showAlertAndSetDefaultEtxt(Pick_Up_Data_Class.this, totpkt, title, msg, 0);
                    }
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dismissProgressDialog();
    }
}