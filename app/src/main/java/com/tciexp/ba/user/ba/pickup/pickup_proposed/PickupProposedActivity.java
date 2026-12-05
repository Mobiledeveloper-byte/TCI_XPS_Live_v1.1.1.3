package com.tciexp.ba.user.ba.pickup.pickup_proposed;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.telephony.TelephonyManager;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.SimpleAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.IdRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.material.textfield.TextInputLayout;
import com.google.zxing.BarcodeFormat;
import com.tciexp.ba.R;
import com.tciexp.ba.activity.BkgCustomerLocationActivity;
import com.tciexp.ba.barcode.tci.xps_main_barcode.CaptureActivity;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.db.Contact;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.db.PickupOperations;
import com.tciexp.ba.gps.LocationPlayServiceTracker;
import com.tciexp.ba.main_menu.bod_customer.InputBodBranchCodeActivity;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.model.PickupDivisionCodesModel;
import com.tciexp.ba.printing.bluetooth.booking_slip.LivePrintBookingSlip;
import com.tciexp.ba.soap_sync_data.GetPickupVehicleNoAsync;
import com.tciexp.ba.soap_sync_data.OtpGenerateForCounterBkgSync;
import com.tciexp.ba.tab.pager.DBHandler_Cl;
import com.tciexp.ba.tcixps.delevery.UserRegistration_Page;
import com.tciexp.ba.tcixps.delevery.simplecropimage.CropImage;
import com.tciexp.ba.user.ba.Data_Sync_Submenu;
import com.tciexp.ba.user.ba.delivery.Delivery_Data_View_DWS;
import com.tciexp.ba.user.ba.model.GenericNameCode;
import com.tciexp.ba.user.ba.pickup.PickUp_Summary_Report;
import com.tciexp.ba.user.ba.pickup.PrintDocketWiseListActivity;
import com.tciexp.ba.user.ba.pickup.async.IsValidPickupCustAsync;
import com.tciexp.ba.user.ba.pickup.helper.AlertFreightHelper;
import com.tciexp.ba.user.ba.pickup.helper.AllCustomerSearchActivity;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.async.AsyncTaskPickupStickerDKT_Submit;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.async.FreightChargesAsync;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringResponse;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.StringArrayResponseAsync;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.MarshalBase64;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static android.text.TextUtils.isEmpty;
import static com.google.android.gms.common.ConnectionResult.SERVICE_VERSION_UPDATE_REQUIRED;
import static com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupPreviewActivity.REQ_PREVIEW_PICKUP;
import static com.tciexp.ba.util.Util.GetDaysBetweenTowDate;

/**
 * Created by IT_NAVDEEP on 12/4/2017.
 */

public class PickupProposedActivity extends AppCompatActivity implements View.OnClickListener {
    private final String TAG = "PickupProposedActivity";
    public static final int REQ_CAPTURE_SIGN = 10;
    public static final int REQUEST_PICKUP_MULTIPLE_INVOICE = 11;
    public static final int REQUEST_PICKUP_SUMMARY_REFRESH = 12;
    public static final int REQUEST_CUST_CODE_HELP = 13;
    private static final int REQUEST_SCAN_EWAY_BILL = 102;

    private static final String INTL_SELECT_COUNTRY = "COUNTRY";
    private static final String INTL_SELECT_GATEWAY = "GATEWAY";

    private static final String SELECT_PACKING = "Select Packing";

    // Added Invoice Date and CNEE name -> Booking Slip changes
    private Calendar invoiceCal;
    private EditText cneeName, cneeGstinNo, supplierName, eway, Cnee_Address;
    public static EditText invoiceDate, chequeDate, ext_Upi, ext_Neft;
    private TextView etxtCneeAddress;

    private Calendar cal;
    private DatePickerDialog dialog;
    private Context context;
    private String codAmt = "", dwbNo = "", codDdCheque = "", paymentCashCheque = "", eStickerNo = "", cneeAddress = "";
    private long isPickupInsertedId = -1;
    private LinearLayout pickup_barlayout, mDwbEntry, llCodTypeDdCheque, llPaymentMode, llIntlCountryGateway, ll_consignee;
    private RelativeLayout rlCustSign;
    private byte[] custSignArr = null;

    Button series1, randome1, btnLabel, docket, barcodescann, okcust, bScanEwayBill,
            btnPickUpSubmit_new, custCodeHelp, freightHelp, mBodCustHelp, btn, btnFrtOk,
            btnPreviewPickup, ewayBTN, verfyUpiPayment;
    EditText custcode, barcodeedit, pincode, etEwayBillNo, etEwayBillDate, chequeEdt;
    /**
     * Below custdetail is custCode, this is customer code actually stored in DB during sync.
     */
    String custdetail, pickupBranch;
    ArrayAdapter<String> arrayAdapter;
    String branch_name_d, ba_code_d, ba_name_dt, submenuitem, simId, tnumber, Imei, tota_summry,
            message_appr, codCollectdata, clickedItem1_basis, invJson = "";
    String CUST_CODE, strDivisionCode, strAttachment, strCustFlag, strDivisionType = "", pickupVehicleNo, pickupVehicleNoType;
    SharedPreferences customSharedPreference;
    String dwb_code = null;
    LinearLayout l101, l102, l103, l104, l105, l106, l107, l108, l109, l1010,
            l1011, l1012, l1013, l1014, l1015_disc, layoutFrt, layoutRisk,
            llEwayBill, llDwbDivision, llDaccOrAuto, cft_mbi, cheqlinear, cheq, upiLinearRadio;
    public static ArrayList<String> simplifiedList = new ArrayList<String>();
    public static String isSoftSticker = "N";
    public ArrayList<String> basisdata = new ArrayList<String>();
    public ArrayList<String> divlist = new ArrayList<String>();
    public ArrayList<String> goodsdata = new ArrayList<String>();

    RadioGroup cod, rgrpPermit, r3, r4, rgrpCodDdCheque, rgrpPaymentType, rgrpUpiNeft;
    EditText dlybranch, totpkt, actwt, chargewt, freight, totfrt, codcollect, cnee_mobile;
    RadioButton cod_y, cod_n, permit_y, permit_n, serial_y, serial_n, cft_yes, cft_no, mbg;
    String codcheck = "", permit = "", rahulbasis = "", selectionpermit, brcodedatavalue = "",
            allholddwb, permit_Y_N = "", Get_basis_ID, rk1, rk2, rk3, rk4, rk5, rk6, rk7, rk8,
            mEwayBillNo;
    int dwtFlag = 0;
    //  For OFFLINE dockets,..If arrayDocketNo=1 means contains offline dockets
    ArrayList<HashMap<String, String>> arrayDocketNo;
    Hashtable<String, String> hashTable = new Hashtable<String, String>();
    Hashtable<String, String> custcodehastable = new Hashtable<String, String>();
    Hashtable<String, String> hashbasis = new Hashtable<String, String>();
    Hashtable<String, String> divhas = new Hashtable<String, String>();
    Hashtable<String, String> goodscode_d = new Hashtable<String, String>();
    TextToSpeech ttobj;
    Spinner basis, divbasis, goodscodespi, spinnerAttachment, spnIntlCountry, spnIntlGateway,
            spnDocketNo, spnPackingType;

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
    TextView pincode_notcheck, dly_type, txtDocketType, mTitleInvoiceNo, mDwbDivType;
    String StringUrl = "";// test url
    //String[] detail = new String[] { "PAID", "TBB", "FOD", "BOD" };
    ArrayList<String> arrayBooking, arrayAttachment;
    ArrayList<HashMap<String, String>> arrayPickUuGood, pickupDocketArray;

    ArrayAdapter<String> basisAdapter, attachmentAdapter;
    SimpleAdapter goodsAdapter;
    private boolean isRadioResetByEditText = false;


    /******************** Author @Navdeep **************************/
    private LinearLayout layoutCnorMobile, layoutInvoiceValue, layoutInvoiceNumber, layoutDivCode, ll_select_vehicle_no,
            pickup_linear_eway,auto_mapping;
    private EditText mCnor, mInvoiceValue, mSingleInvoiceNo, etxt_pickup_vehicle_no, otherRow;
    private RadioGroup mRadioGrpInvoiceNo, mRiskType, mRgpDaccOrAuto, cft_yesno_group, MIBradio, mRgpUpiNeft;
    private RadioButton mInvoiceSingle, mInvoiceDouble;
    private Spinner mDivCode, mPackingType, pick_up_spinner_vehicleNo, spinGoods, spinnerMode, spinnerAutoBranch;
    private TextInputLayout til_vehicle_no;
    //    private PickupModel pickupModel = new PickupModel();
    private ArrayList<PickupDivisionCodesModel> divCodeList;
    private LinearLayout mLayoutSingleInvoice;
    private TextView mSingleDwbNo, mTitleDwbNo, mDwbInvoiceNo, mInvoiceNoOffline;
    private LinkedHashSet<String> mInvoiceSetExtra;
    private String mDwbNoExtra, mTbbFlag = "", mMsrCnorFlag = "N", Sndry_bkg;
    private JSONArray mRequestArr;
    private double lat = 0.0, lon = 0.0;
    private ProgressDialog pDialog;
    private ImageView track_consign, branch, freightCalculator;
    private boolean mInitInvoice = false, daccManualDwbVisible = false;
    private PickupChargesModel pickupChargesModel;
    private boolean isPreviewViewed = false, isDaccSelected = false, MbgDacc = false;
    private String custType = "";
    private String SndryBkg;
    private String flag_sundry;
    private String MBG = "";
    private String mbg_FLAG = "";

//    private String basisType = "";
    /////////////////////////

    ArrayList<String> divCodeName = new ArrayList<>();
    ArrayList<String> divCodeValue = new ArrayList<>();

    private CheckBox cb_godown_bkg, cb_godown_dly;
    private LinearLayout ll_godown_bkg_ui, ll_otp_for_godown;
    private File mFileTemp;
    private static final int CAMERA_REQUEST_ID_IMG = 770;
    private static final int CAMERA_REQUEST_IMG = 478;
    private static final int CAMERA_REQUEST_VEHICLE_IMG = 179;
    private static final int CAMERA_REQUEST_PKG_IMG = 280;
    private static final int CAMERA_REQUEST_GFN_IMG = 289;
    private static final int CAMERA_REQUEST_VER_IMG = 380;
    private static final int CAMERA_REQUEST_INV_IMG = 480;
    private ImageView iv_cnor_id_img, iv_cnor_img, iv_cnor_vehicle_img, iv_cnor_pkg_img,
            iv_gfn_img, iv_invoice;
    ImageButton btnScanQr;
    public static final int REQUEST_CODE_CROP_IMAGE_1 = 999;
    public static final int REQUEST_CODE_CROP_IMAGE_2 = 391;
    public static final int REQUEST_CODE_CROP_IMAGE_3 = 492;
    public static final int REQUEST_CODE_CROP_IMAGE_4 = 593;
    private static final int REQUEST_CODE_CROP_IMAGE_5 = 209;
    private static final int REQUEST_CODE_CROP_IMAGE_6 = 309;
    private static final int REQUEST_CODE_CROP_IMAGE_7 = 619;
    Uri damageImageUri;
    private String imgPath = "", userType = "", counterBkgFlag = "N", otpValue = "", cbGodown_dly_flag = "N", basisCodeValue, cust_cft_rate, cust_cft_default_rate, cft_compulsory;
    private Spinner select_cnor_id;
    private Spinner spinnerPickupReferenceNo;
    private ArrayList<String> arrayPickupReferenceNo;
    private ArrayAdapter<String> pickupReferenceNoAdapter;
    private String pickupRefCnorPhone;
    // True while a Pickup Reference No is applied: basis is fixed to PAID
    private boolean pickupRefBasisPaidOnly = false;
    private TextView resend_otp_timer;
    private EditText etxt_cnor_id_no, etxt_cnor_vehicle_no, edit_cnor_otp, etxt_gfn_no;
    private Button btn_otp_generate, btn_otp_resend;
    private byte[] cnorIdPhoto = null, cnorPhoto = null, cnorVehiclePhoto = null, openPkgPhoto = null, GFNPhoto = null, INVphoto = null;
    private AutoCompleteTextView atv_pckup_docketNo;

    LinearLayout parentLinearLayout, lly_verfied_img, lly_verfied;
    private String cft_LBHJsonData = "";
    int LBH_Total_pkts_val = 0;
    private String custLocationLocDays, dayDiff;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pickup_proposed_activity);

        handlerdata = new DBHandler_Cl(this);

        StringUrl = Util.TestURL(this);//test url
        invoiceCal = Calendar.getInstance();
        invoiceCal.setTimeInMillis(System.currentTimeMillis());

        userType = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "");

        track_consign = (ImageView) findViewById(R.id.main_consignment_tracking);
        branch = (ImageView) findViewById(R.id.main_branch_locator);
        freightCalculator = (ImageView) findViewById(R.id.main_freight_calculator);
        lly_verfied_img = findViewById(R.id.lly_verfied_img);
        lly_verfied = findViewById(R.id.lly_verfied);
        mInvoiceNoOffline = findViewById(R.id.tv_invoice_no);
        mTitleInvoiceNo = findViewById(R.id.tv_title_invoice_no);
        spinnerMode = findViewById(R.id.spinner_Mode);

        mTitleDwbNo = findViewById(R.id.tv_title_dwb_no);
        mDwbInvoiceNo = findViewById(R.id.txt_pickup_menu_invoice_docket);
        mTitleDwbNo.setVisibility(View.GONE);
        mDwbInvoiceNo.setVisibility(View.GONE);

        mDwbEntry = (LinearLayout) findViewById(R.id.ll_dwb_entry);
        mDwbEntry.setVisibility(View.GONE);

        track_consign.setOnClickListener(this);
        branch.setOnClickListener(this);
        freightCalculator.setOnClickListener(this);

        context = this;
        // Show overflow menu in actionBar
        makeActionOverflowMenuShown();
        // ACTION BAR
        setActionBarConfig();

        initViews();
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

        customSharedPreference = getSharedPreferences(BA_Login.MY_PREFS_NAME, MODE_PRIVATE);
        pickupBranch = customSharedPreference.getString(BA_Login.PICK_UP_BRANCH, "");
        arrayDocketNo = new ArrayList<>();

        Intent intent = getIntent();
        handler = new DBHandler_Delivery(context);
        branch_name_d = intent.getExtras().getString("brnch_cde");
        pickupDocketArray = new ArrayList<>();
        pickupDocketArray = handler.getPickupDocket();
        //Log.d("pickupDocketArray1=>",pickupDocketArray.toString());


        ba_code_d = intent.getExtras().getString("BA_CODE_dt");
        ba_name_dt = intent.getExtras().getString("BA_Name_dt");
        //Log.d("ba_code_d=>",ba_code_d);


        if (userType.equals("C")) {
            cb_godown_bkg.setVisibility(View.VISIBLE);
        } else {
            cb_godown_bkg.setVisibility(View.GONE);
        }

        if (counterBkgFlag == "N") {

        }

        pincode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // 🔴 Mark reset triggered by EditText
                isRadioResetByEditText = true;

                // 🔴 Reset radio selection
                mRadioGrpInvoiceNo.clearCheck();

                // Optional: hide layouts
                mLayoutSingleInvoice.setVisibility(View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });


        /// get vehicle no
        setPickupVehicleNo();
        vehicle_select_own_market_spinner();
        Goods_Desc();
        //new String[]{"PAID"}


        if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
            arrayBooking = handler.getPickUpBookings();
            basisAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, arrayBooking);
            basisAdapter.setDropDownViewResource(R.layout.spinner_item);
            basis.setAdapter(basisAdapter);
            layoutCnorMobile.setVisibility(View.VISIBLE);
        } else {
            arrayBooking = handler.getPickUpBooking();
            basisAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, arrayBooking);
            basisAdapter.setDropDownViewResource(R.layout.spinner_item);
            basis.setAdapter(basisAdapter);
        }


        // International Division initializations
        initIntlCountries();
        initIntlGateways();

        initPackingType();

        //---------- DIv code dropDown adapter---------------//


        Sndry_bkg = handlerdata.getSundryBkgFlag(String.valueOf(custcode));

        setDivision(counterBkgFlag);

        arrayAttachment = new ArrayList<>();
        arrayAttachment.add("Select");
        arrayAttachment.add("INVOICE");
        // arrayAttachment.add("MODVAT");
        arrayAttachment.add("DECLARATION");

        attachmentAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, arrayAttachment);
        attachmentAdapter.setDropDownViewResource(R.layout.spinner_item);
        spinnerAttachment.setAdapter(attachmentAdapter);

        arrayPickupReferenceNo = new ArrayList<>();
        arrayPickupReferenceNo.add(getString(R.string.pickup_hint_reference_no));

        pickupReferenceNoAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, arrayPickupReferenceNo) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                return labelPickupRef((TextView) super.getView(position, convertView, parent), position);
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                return labelPickupRef((TextView) super.getDropDownView(position, convertView, parent), position);
            }
        };
        pickupReferenceNoAdapter.setDropDownViewResource(R.layout.spinner_item);
        spinnerPickupReferenceNo.setAdapter(pickupReferenceNoAdapter);
        new GetPickupReferenceNo().execute();
        // The pincode check clears a rejected pincode, so let the user enter another one
        pincode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() == 0) {
                    pincode.setEnabled(true);
                }
            }
        });
        spinnerPickupReferenceNo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Position 0 is the placeholder
                if (position > 0) {
                    String refNo = arrayPickupReferenceNo.get(position);
                    Toast.makeText(context, isOnlineBookingRef(refNo)
                                    ? "This pickup is from Online Booking (website)"
                                    : "This pickup is from AI Agent",
                            Toast.LENGTH_SHORT).show();
                    new GetPickupReferenceDetail(refNo).execute();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        arrayPickUuGood = new ArrayList<>();
        arrayPickUuGood = handler.getPickUpGoods();
        //Log.d("Pickup Good", arrayPickUuGood.toString());
        goodsAdapter = new SimpleAdapter(context, arrayPickUuGood, R.layout.spinner_item, new String[]{DBHandler_Delivery.good_name}, new int[]{android.R.id.text1});

        goodsAdapter.setDropDownViewResource(R.layout.spinner_item);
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
//        invoiceValueFocusListener();
        totalPacketsFocusListener();

        // Button click listeners
        okButtonClickListener();
        labelButtonClickListener();
        // Spinner Item Select Listener
        basisSpinnerItemSelectListener();
        onDwbSelectListener();
        // DIV CODE COMMWNTED
//        divisionCodeItemSelectListener();
        // Radio Button checked Listener
        radioGrpCodCheckedListener();
        radioGrpPermitCheckedListener();
        radioGrpInvoiceNoCheckedListener();
        paymentChangeListener();
        UPI_NEFT_ChangeListener();
        codYoptionChangeListener();
        onDocketNoChange();
        GodownBkgInCounterBkg();

        GoodsDescription goods = new GoodsDescription(this, spinGoods);
        goods.execute();

        barcodescann.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                barcode();

            }
        });

        btnScanQr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                IntentIntegrator integrator = new IntentIntegrator(PickupProposedActivity.this);
                integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES);
                integrator.setPrompt("Scan a Barcode Code");
                integrator.setBeepEnabled(true);
                integrator.setOrientationLocked(false);
                integrator.initiateScan();
            }
        });


        mBodCustHelp = findViewById(R.id.btn_bod_cust_help);
        mBodCustHelp.setText("?");
        mBodCustHelp.setOnClickListener(this);

        /*if (arrayDocketNo.size() == 1) {
            getDetails();
        }*/
        mInitInvoice = true;

        onAutoOrDaccSelection();
        mRgpDaccOrAuto.check(R.id.radio_auto);
//        setDefaultAutoOrDacc();


        GSTinNoFocusListener();  // Arun

        cftChargeWtRadioButtonClick(); // Arun

        ewayBTN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String getEway = eway.getText().toString();
                new EwayData(PickupProposedActivity.this).execute(getEway);
            }
        });

        verfyUpiPayment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ext_Upi.getText().toString() != null) {
                    new VerifyUpiPayment(PickupProposedActivity.this, ext_Upi.getText().toString()).execute();
                } else {
                    Toast.makeText(context, "Please Enter UPI No", Toast.LENGTH_LONG).show();
                }
            }
        });


    }

    private void setDivision(String flagForGetDividion) {
        HashMap<String, String> divCodeList;
        if (flagForGetDividion.equals("Y")) {
            divCodeList = PickupOperations.retrievePickupDivDetails(PickupProposedActivity.this, counterBkgFlag);
        } else {
            if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                divCodeList = PickupOperations.retrievePickupDivDetailsMBG(PickupProposedActivity.this);
            } else {
                divCodeList = PickupOperations.retrievePickupDivDetails(PickupProposedActivity.this);
            }
        }
        Map<String, String> hm1 = sortByValue(divCodeList);
        divCodeName.clear();
        divCodeValue.clear();
        divCodeName.add("Select Division");
        divCodeValue.add("0");
        Set keys = hm1.keySet();
        Iterator i = keys.iterator();
        while (i.hasNext()) {
            divCodeValue.add((String) i.next());
        }
        Collection getValues = hm1.values();
        i = getValues.iterator();
        while (i.hasNext()) {
            divCodeName.add((String) i.next());
        }
        ArrayAdapter<String> divCodeAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, divCodeName);
        mDivCode.setAdapter(divCodeAdapter);
    }


    private void setDivisionEcom(String flagForGetDividion) {
        HashMap<String, String> divCodeList;
        Sndry_bkg = handlerdata.getSundryBkgFlag(String.valueOf(custcode));
        divCodeList = PickupOperations.retrievePickupDivDetailsECOM(PickupProposedActivity.this);
        Map<String, String> hm1 = sortByValue(divCodeList);
        divCodeName.clear();
        divCodeValue.clear();
        divCodeName.add("Select Division");
        divCodeValue.add("0");
        Set keys = hm1.keySet();
        Iterator i = keys.iterator();
        while (i.hasNext()) {
            divCodeValue.add((String) i.next());
        }
        Collection getValues = hm1.values();
        i = getValues.iterator();
        while (i.hasNext()) {
            divCodeName.add((String) i.next());
        }
        ArrayAdapter<String> divCodeAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, divCodeName);
        mDivCode.setAdapter(divCodeAdapter);
    }


    private void setDivisionGta(String flagForGetDividion) {
        HashMap<String, String> divCodeList;
        Sndry_bkg = handlerdata.getSundryBkgFlag(String.valueOf(custcode));
        divCodeList = PickupOperations.retrievePickupDivDetailsGTA(PickupProposedActivity.this);
        Map<String, String> hm1 = sortByValue(divCodeList);
        divCodeName.clear();
        divCodeValue.clear();
        divCodeName.add("Select Division");
        divCodeValue.add("0");
        Set keys = hm1.keySet();
        Iterator i = keys.iterator();
        while (i.hasNext()) {
            divCodeValue.add((String) i.next());
        }
        Collection getValues = hm1.values();
        i = getValues.iterator();
        while (i.hasNext()) {
            divCodeName.add((String) i.next());
        }
        ArrayAdapter<String> divCodeAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, divCodeName);
        mDivCode.setAdapter(divCodeAdapter);
    }


    private void onAutoOrDaccSelection() {
        mRgpDaccOrAuto.setOnCheckedChangeListener((radioGroup, id) -> {
            switch (id) {
                case R.id.radio_auto:
                    if (daccManualDwbVisible) {
                        if (handlerdata.getDwbNoShowFlag(custcode.getText().toString(), counterBkgFlag).equals("N")) {
                            // Customer wise conditions
                            onOkButtonClick();
                            Log.d(TAG, "onAutoOrDaccSelection: " + SndryBkg.toString());

                            setDivision(counterBkgFlag);

                            arrayBooking = handler.getPickUpBooking();
                            basisAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, arrayBooking);
                            basisAdapter.setDropDownViewResource(R.layout.spinner_item);
                            basis.setAdapter(basisAdapter);
                            layoutCnorMobile.setVisibility(View.VISIBLE);
                            barcodeedit.setText("");
                            barcodeedit.setEnabled(true);
                            barcodeedit.setFocusable(true);
                            lly_verfied_img.setVisibility(View.GONE);
                            mDwbEntry.setVisibility(View.GONE);
                            daccManualDwbVisible = false;
                            isDaccSelected = false;
                            ll_consignee.setVisibility(View.VISIBLE);
                        }
                    }
                    break;

                case R.id.MBG:
                    if (handlerdata.getDwbNoShowFlag(custcode.getText().toString(), counterBkgFlag).equals("N")) {
                        // Customer wise conditions
                        onOkButtonClick();
                        arrayBooking = handler.getPickUpBookings();
                        basisAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, arrayBooking);
                        basisAdapter.setDropDownViewResource(R.layout.spinner_item);
                        basis.setAdapter(basisAdapter);
                        setDivision(counterBkgFlag);
                        lly_verfied_img.setVisibility(View.VISIBLE);
                        supplierName.setVisibility(View.GONE);
                        ll_consignee.setVisibility(View.VISIBLE);
                        til_vehicle_no.setVisibility(View.GONE);
                        barcodeedit.setText("");
                        pincode_notcheck.setText("");
                        pincode.setText("");
                        barcodeedit.setEnabled(true);
                        barcodeedit.setFocusable(true);
                        mDwbEntry.setVisibility(View.GONE);
                        daccManualDwbVisible = false;
                        isDaccSelected = false;
                        custType = "N";
                        cftCompulsoryYesOrNot();
//                        ll_otp_for_godown.setVisibility(View.VISIBLE);
//                        edit_cnor_otp.setVisibility(View.VISIBLE);

                    }
                    break;


                case R.id.radio_dacc:
                    // Customer wise conditions
                    onOkButtonClick();
                    setDivision(counterBkgFlag);
                    layoutCnorMobile.setVisibility(View.VISIBLE);
                    barcodeedit.setText("");
                    barcodeedit.setEnabled(true);
                    barcodeedit.setFocusable(true);
                    if (cb_godown_bkg.isChecked()) {
                        mDwbEntry.setVisibility(View.GONE);
                    } else {
                        mDwbEntry.setVisibility(View.VISIBLE);
                    }
                    llDwbDivision.setVisibility(View.GONE);
                    daccManualDwbVisible = true;
                    isDaccSelected = true;
                    custType = "Y";
                    break;
            }
        });
    }

    private void cftCompulsoryYesOrNot() {
        if ((mDivCode.getSelectedItem().toString().equalsIgnoreCase("SUR")) || (mDivCode.getSelectedItem().toString().equalsIgnoreCase("RAIL")) || (mDivCode.getSelectedItem().toString().equalsIgnoreCase("GTA"))) {
            if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                cft_no.setEnabled(true);
                chargewt.setFocusable(true);
                chargewt.setFocusableInTouchMode(true);
            } else {
                if ((cft_compulsory.equalsIgnoreCase("S")) || (cft_compulsory.equalsIgnoreCase("B"))) {
                    cft_no.setEnabled(false);
                    chargewt.setFocusable(false);
                } else {
                    cft_no.setEnabled(true);
                    chargewt.setFocusable(true);
                    chargewt.setFocusableInTouchMode(true);
                }
            }

        } else {
            if ((cft_compulsory.equalsIgnoreCase("A")) || (cft_compulsory.equalsIgnoreCase("B"))) {
                cft_no.setEnabled(false);
                chargewt.setFocusable(false);
            } else {
                cft_no.setEnabled(true);
                chargewt.setFocusable(true);
                chargewt.setFocusableInTouchMode(true);
            }
        }
    }

    private void cftChargeWtRadioButtonClick() {
        cft_yes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                chargewt.setFocusable(false);
                //cft_yes.setChecked(true);
                if (!basis.getSelectedItem().toString().equalsIgnoreCase("Select Basis")) {
                    if (!mDivCode.getSelectedItem().toString().equalsIgnoreCase("Select Division")) {
                        if (!isEmpty(totpkt.getText().toString().trim())) {
                            if (!isEmpty(actwt.getText().toString().trim())) {
                                String cftRate_surface = "0", cftRate_air = "0", finalValue;
                                String[] cftRate_val = cust_cft_rate.split(",");
                                for (int i = 0; i < cftRate_val.length; i++) {
                                    String[] cftRate_array = cftRate_val[i].split("-");
                                    if (cftRate_array[0].equalsIgnoreCase("SURFACE")) {
                                        cftRate_surface = cftRate_array[1];
                                    } else if (cftRate_array[0].equalsIgnoreCase("AIR")) {
                                        cftRate_air = cftRate_array[1];
                                    }
                                }
                                if ((mDivCode.getSelectedItem().toString().equalsIgnoreCase("SUR") ||
                                        mDivCode.getSelectedItem().toString().equalsIgnoreCase("RAIL") ||
                                        mDivCode.getSelectedItem().toString().equalsIgnoreCase("GTA")) && (cft_compulsory.equals("S") || cft_compulsory.equals("B"))) {
                                    finalValue = cftRate_surface;
                                    if (basis.getSelectedItem().toString().equalsIgnoreCase("TBB") && finalValue.equals("0")) {
                                        Util.showAlertMessage(PickupProposedActivity.this, "", "Rate Not Available for " + mDivCode.getSelectedItem().toString() + ".CFT Not Allowed!", 0);
                                    } else {
                                        displayPktWiseLbhDialogSheet(mDivCode.getSelectedItem().toString(), totpkt.getText().toString().trim(), actwt.getText().toString().trim(), cust_cft_rate, cust_cft_default_rate);
                                    }
                                } else if ((mDivCode.getSelectedItem().toString().equalsIgnoreCase("AIR") ||
                                        mDivCode.getSelectedItem().toString().equalsIgnoreCase("INTL")) && (cft_compulsory.equals("A") || cft_compulsory.equals("B"))) {
                                    finalValue = cftRate_air;
                                    if (basis.getSelectedItem().toString().equalsIgnoreCase("TBB") && finalValue.equals("0")) {
                                        Util.showAlertMessage(PickupProposedActivity.this, "", "Rate Not Available for " + mDivCode.getSelectedItem().toString() + ".CFT Not Allowed!", 0);
                                    } else {
                                        displayPktWiseLbhDialogSheet(mDivCode.getSelectedItem().toString(), totpkt.getText().toString().trim(), actwt.getText().toString().trim(), cust_cft_rate, cust_cft_default_rate);
                                    }
                                } else {
                                    displayPktWiseLbhDialogSheet(mDivCode.getSelectedItem().toString(), totpkt.getText().toString().trim(), actwt.getText().toString().trim(), cust_cft_rate, cust_cft_default_rate);
                                }
                            } else {
                                Util.showAlertMessage(PickupProposedActivity.this, "", "Please enter Actual Weight", 0);
                            }
                        } else {
                            Util.showAlertMessage(PickupProposedActivity.this, "", "Please enter total pkts", 0);
                        }
                    } else {
                        Util.showAlertMessage(PickupProposedActivity.this, "", "Please select division", 0);
                    }
                } else {
                    Util.showAlertMessage(PickupProposedActivity.this, "", "Please select basis", 0);
                }
            }
        });

        cft_no.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                chargewt.setFocusable(true);
                chargewt.setFocusableInTouchMode(true);
            }
        });
    }

    private void initIntlCountries() {
        ArrayList countryDtl = handler.getIntlCountryNames();
        List<String> countryNames = new ArrayList<>();
        countryNames.add(INTL_SELECT_COUNTRY);

        for (Object countryObj : countryDtl) {
            GenericNameCode country = (GenericNameCode) countryObj;
            countryNames.add(country.getName());
        }

        ArrayAdapter countryAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, countryNames);
        countryAdapter.setDropDownViewResource(R.layout.spinner_item);
        spnIntlCountry.setAdapter(countryAdapter);
    }

    private void initPackingType() {
        ArrayList<String> packingLst = handler.getPackings();
        List<String> packingType = new ArrayList<>();
        packingType.add(SELECT_PACKING);
        packingType.addAll(packingLst);

        ArrayAdapter packingAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, packingType);
        packingAdapter.setDropDownViewResource(R.layout.spinner_item);
        spnPackingType.setAdapter(packingAdapter);
    }

    private void initIntlGateways() {
        ArrayList gatewayDtl = handler.getIntlGateways();
        List<String> gatewayNames = new ArrayList<>();
        gatewayNames.add(INTL_SELECT_GATEWAY);

        for (Object gatewayObj : gatewayDtl) {
            GenericNameCode gateway = (GenericNameCode) gatewayObj;
            gatewayNames.add(gateway.getName());
        }

        ArrayAdapter gatewayAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, gatewayNames);
        gatewayAdapter.setDropDownViewResource(R.layout.spinner_item);
        spnIntlGateway.setAdapter(gatewayAdapter);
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
        ActionBar actionBar = getSupportActionBar();

//        actionBar.setLogo(R.drawable.tci_express_logo_home);
        actionBar.setIcon(R.drawable.tci_express_logo_main_resize);
        actionBar.setDisplayShowHomeEnabled(true);

        actionBar.setDisplayShowTitleEnabled(false);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color
                .parseColor("#FFFFFF")));

        actionBar.show();

    }

    private void initLayoutViews() {
        pincode_Bar = (ProgressBar) findViewById(R.id.pin_progress);
        pincode_check = (ImageView) findViewById(R.id.pin_check);
        pincode_notcheck = (TextView) findViewById(R.id.pin_notcheck);
        dly_type = (TextView) findViewById(R.id.dly_type);

        txtDocketType = (TextView) findViewById(R.id.text_docket_type);
        basis = (Spinner) findViewById(R.id.pick_up_spinner_basis_105);
        spinnerAttachment = (Spinner) findViewById(R.id.spinner_attachment);
        spinnerPickupReferenceNo = (Spinner) findViewById(R.id.spinner_pickup_reference_no);
        goodscodespi = (Spinner) findViewById(R.id.pick_up_disc_code_3);

        ll_select_vehicle_no = (LinearLayout) findViewById(R.id.ll_select_vehicle_no);
        pickup_linear_eway = (LinearLayout) findViewById(R.id.pickup_linear_eway);
        pick_up_spinner_vehicleNo = (Spinner) findViewById(R.id.pick_up_spinner_vehicleNo);
        til_vehicle_no = findViewById(R.id.til_vehicle_no);
        etxt_pickup_vehicle_no = findViewById(R.id.etxt_vehicle_no);
        l101 = (LinearLayout) findViewById(R.id.pickup_linear_l101);
        llDaccOrAuto = (LinearLayout) findViewById(R.id.rgrp_daccOrAuto);
        l102 = (LinearLayout) findViewById(R.id.pickup_linear_l103);
        cft_mbi = (LinearLayout) findViewById(R.id.cft_mib);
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
        auto_mapping = (LinearLayout) findViewById(R.id.auto_mapping);
//        layoutDivCode = (LinearLayout) findViewById(R.id.layout_div_code);
        llEwayBill = findViewById(R.id.ll_eway_bill);
        mLayoutSingleInvoice = (LinearLayout) findViewById(R.id.layout_pickup_invoice_single);
        otherRow = (EditText) findViewById(R.id.OtherRow);

        mCnor = (EditText) findViewById(R.id.etxt_cnor_mobile);
        mInvoiceValue = (EditText) findViewById(R.id.etxt_invoice_value);

        mRadioGrpInvoiceNo = (RadioGroup) findViewById(R.id.rgrp_invoice_no);
        mRgpDaccOrAuto = (RadioGroup) findViewById(R.id.rgrp_daccOrAuto);
        mRgpUpiNeft = (RadioGroup) findViewById(R.id.rgrp_upi_neft);
        mRiskType = (RadioGroup) findViewById(R.id.rgrp_risk_type);
        mInvoiceSingle = (RadioButton) findViewById(R.id.radio_invoice_single);
        mInvoiceDouble = (RadioButton) findViewById(R.id.radio_invoice_multiple);

        mDivCode = (Spinner) findViewById(R.id.spinner_div_code);
        spinnerAutoBranch = (Spinner) findViewById(R.id.spinner_auto_branch);
        mPackingType = (Spinner) findViewById(R.id.spn_packing_type);

        // cod_y,cod_n,permit_y,permit_n,serial_y,serial_n;
        dlybranch = (EditText) findViewById(R.id.pick_up_edit_dly_104);
        //added by dev on 22Nov(goods description)
        spinGoods = findViewById(R.id.spinGoods);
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
        btnScanQr = findViewById(R.id.btnScanQr);

        cft_yesno_group = (RadioGroup) findViewById(R.id.cft_yesno_group);
        cft_yes = (RadioButton) findViewById(R.id.cft_yes);
        mbg = (RadioButton) findViewById(R.id.MBG);
        cft_no = (RadioButton) findViewById(R.id.cft_no);

        mSingleDwbNo = (TextView) findViewById(R.id.txt_pickup_menu_invoice_docket);
        mSingleInvoiceNo = (EditText) findViewById(R.id.etxt_pickup_menu_invoice_no);

        cod = (RadioGroup) findViewById(R.id.rgrp_cod);
        rgrpPermit = (RadioGroup) findViewById(R.id.rgrp_permit);//
        // r3=(RadioGroup)findViewById(R.id.radio304);

        layoutCnorMobile.setVisibility(View.GONE);
        layoutInvoiceValue.setVisibility(View.GONE);
        layoutInvoiceNumber.setVisibility(View.GONE);
//        layoutDivCode.setVisibility(View.GONE);
        mLayoutSingleInvoice.setVisibility(View.GONE);

        l101.setVisibility(View.GONE);
        l102.setVisibility(View.GONE);
        l103.setVisibility(View.GONE);
        totpkt.setVisibility(View.GONE);
        basis.setVisibility(View.GONE);
        // l105.setVisibility(View.GONE);
        l106.setVisibility(View.GONE);
        l107.setVisibility(View.GONE);
        cft_mbi.setVisibility(View.GONE);
        llIntlCountryGateway.setVisibility(View.GONE);
        mDivCode.setVisibility(View.GONE);
        auto_mapping.setVisibility(View.GONE);
        mPackingType.setVisibility(View.GONE);
        l108.setVisibility(View.GONE);
        l109.setVisibility(View.GONE);
        layoutFrt.setVisibility(View.GONE);
        layoutRisk.setVisibility(View.GONE);
        l1010.setVisibility(View.GONE);
        l1011.setVisibility(View.GONE);
        l1012.setVisibility(View.GONE);
        l1013.setVisibility(View.GONE);
        l1015_disc.setVisibility(View.GONE);
        llDwbDivision.setVisibility(View.GONE);
        llDaccOrAuto.setVisibility(View.GONE);
        barcodescann = (Button) findViewById(R.id.btn_bar_picup_1011);

        btnLabel = (Button) findViewById(R.id.pickup_barcode_102);
        ewayBTN = (Button) findViewById(R.id.btnEway);
        okcust = (Button) findViewById(R.id.btn_cust_101);
        btnPickUpSubmit_new = (Button) findViewById(R.id.btn_pickup_submit_new);
        btnPickUpSubmit_new.setOnClickListener(this);
        btnLabel.setEnabled(false);
        btnPickUpSubmit_new.setEnabled(false);
        btnLabel.setTextColor(getResources().getColor(R.color.grey));
        btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.grey));

        // Help(?) Buttons
        custCodeHelp = (Button) findViewById(R.id.btn_cust_code_help);
        custCodeHelp.setText("?");
        custCodeHelp.setOnClickListener(this);
        freightHelp = (Button) findViewById(R.id.btn_freight_help);
        freightHelp.setText("?");
        freightHelp.setOnClickListener(this);

        // E-WAY Bill
        bScanEwayBill = findViewById(R.id.btn_scan_eway_bill);
        etEwayBillNo = findViewById(R.id.etxt_pickup_eway_bill_no);
        etEwayBillDate = findViewById(R.id.etxt_eway_bill_date);


        llEwayBill.setVisibility(View.GONE);
        etEwayBillDate.setVisibility(View.GONE);

        bScanEwayBill.setOnClickListener(this);
        // Current Calendar DATE
        cal = Calendar.getInstance();
//        Date date = cal.getTime();
//        showFormattedDate(date);
        etEwayBillDate.setOnClickListener(this);
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);
        dialog = new DatePickerDialog(this, dateSetListener, year, month, day);

        onDivisionSelectListener();
        onPackingTypeSelectListener();
        freightTextChangeListener();
    }

    private void onPackingTypeSelectListener() {
        mPackingType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
//                String selectedItem = adapterView.getSelectedItem().toString();
//                Toast.makeText(context, selectedItem, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void onDivisionSelectListener() {
        mDivCode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String selectedItem = parent.getSelectedItem().toString();

                if (selectedItem.equals("GTA")) {
                    String gtaFlag = handlerdata.getCustGtaFlag(custcode.getText().toString(), counterBkgFlag);
                    Log.d(TAG, "onItemSelected: ==========> gtaFlag: " + gtaFlag + ", selectedItem: " + selectedItem);

                    if (!gtaFlag.equalsIgnoreCase("Y")) {
                        Toast.makeText(context, "GTA booking not allowed for this Customer", Toast.LENGTH_LONG).show();
                        mDivCode.setEnabled(true);
                        mDivCode.setSelection(0);
                        return;   // Stop further execution
                    }

                } else if (selectedItem.equals("ECom")) {
                    spinnerMode.setVisibility(View.VISIBLE);

                } else {
                    spinnerMode.setVisibility(View.GONE);
                }

                if (selectedItem.equals("INTL")) {
                    l102.setVisibility(View.GONE);
                    llIntlCountryGateway.setVisibility(View.VISIBLE);
                    btnPreviewPickup.setVisibility(View.GONE);
                    btnFrtOk.setVisibility(View.GONE);
                    totfrt.setEnabled(true);

                    pincode.setText("");
                    dlybranch.setText("");

                } else {
                    l102.setVisibility(View.VISIBLE);
                    llIntlCountryGateway.setVisibility(View.GONE);

                    spnIntlCountry.setSelection(0);
                    spnIntlGateway.setSelection(0);
                }

                if (!selectedItem.equals("Select Division")) {
                    cftCompulsoryYesOrNot();

                    new AutoMappingBranch(
                            PickupProposedActivity.this,
                            selectedItem
                    ).execute();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }


    public class CalculateFreight extends AsyncTask<Void, Void, String> {

        private static final String NAMESPACE = "http://tempuri.org/";
        private static final String METHOD = MethodsConstants.METHOD_Freight;

        private Context context;
        private ProgressDialog pDialog;
        private String status;

        private String div;
        private String bkgBranch;
        private String dlyPincode;
        private String chargeWT;
        private String Tbb;
        private String basis;
        private String totpkt;
        private String DLYBranch;
        private String MBG;

        // EditText to set result

        public CalculateFreight(Context context,
                                String div,
                                String DLYBranch,
                                String chargeWT,
                                String tbb,
                                String basis,
                                String dlyPincode,
                                String totpkt,
                                String MBG) {

            this.context = context;
            this.div = div;
            this.DLYBranch = DLYBranch;
            this.chargeWT = chargeWT;
            this.Tbb = tbb;
            this.basis = basis;
            this.dlyPincode = dlyPincode;
            this.totpkt = totpkt;
            this.MBG = MBG;

        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            if (context != null) {
                pDialog = new ProgressDialog(context);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                pDialog.show();
            }
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                SoapObject soapObject = new SoapObject(NAMESPACE, METHOD);
                SoapSerializationEnvelope envelope =
                        new SoapSerializationEnvelope(SoapEnvelope.VER11);

                soapObject.addProperty("bkg_branch", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
                soapObject.addProperty("tbb_flag", Tbb);
                soapObject.addProperty("basis", basis);
                soapObject.addProperty("division_code", div);
                soapObject.addProperty("pincode", dlyPincode);
                soapObject.addProperty("DlyBrn", DLYBranch);
                soapObject.addProperty("chgwt", chargeWT);
                soapObject.addProperty("TOT_PKGS", totpkt);
                soapObject.addProperty("MBG", MBG);
                Log.d("SOAP_REQUEST", soapObject.toString());

                envelope.dotNet = true;
                envelope.setAddAdornments(false);
                envelope.setOutputSoapObject(soapObject);

                HttpTransportSE httpTransport =
                        new HttpTransportSE(Util.TestURL(context));

                httpTransport.call(NAMESPACE + METHOD, envelope);

                if (envelope.bodyIn instanceof SoapObject) {
                    SoapObject result = (SoapObject) envelope.bodyIn;
                    Log.d("SOAP_RESPONSE", result.toString());
                    status = result.getProperty(0).toString();
                } else {
                    status = "No valid response received";
                }

            } catch (Exception e) {
                e.printStackTrace();
                status = "Exception: " + e.getMessage();
            }

            return status;
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (pDialog != null && pDialog.isShowing()) {
                pDialog.dismiss();
            }

            try {
                Log.d("RAW_JSON", result);

                JSONObject jsonObject = new JSONObject(result.trim());
                String flag = jsonObject.optString("FLAG");

                if ("SUCCESS".equalsIgnoreCase(flag)) {

                    String finalData = jsonObject.optString("FINAL");
                    JSONArray jsonArray = new JSONArray(finalData);

                    if (jsonArray.length() > 0) {
                        JSONObject obj = jsonArray.getJSONObject(0);
                        String freightCharge = obj.optString("frt_CHG", "0");

                        PickupProposedActivity.this.freight.setText(freightCharge);
                    }

                } else {
                    Toast.makeText(context,
                            "Failed to calculate freight",
                            Toast.LENGTH_SHORT).show();
                }

            } catch (Exception e) {
                Log.e("PARSING_ERROR", e.getMessage(), e);
                Toast.makeText(context,
                        "Response parsing error",
                        Toast.LENGTH_SHORT).show();
            }
        }


    }


    private boolean getCustLocationUpdated(String custCode, String selectedBasis) {
        boolean returnValue = false;
        try {
            String data = handlerdata.getCustLocationFlag(custCode); // PAID:N,FOD:N,TBB:Y,BOD:Y
            String[] dataVal = data.split("/");
            String custLocation = dataVal[0];
            String custContractDate = dataVal[1];
            String locDays = dataVal[2];
            String nationalCust = dataVal[3];
            String[] custLocat = custLocation.split(",");
            String[] locationLocDays_B_C = locDays.split(",");
            String[] custLocationLocDays_B = locationLocDays_B_C[0].split(":");
            String[] custLocationLocDays_C = locationLocDays_B_C[1].split(":");
            if (userType.equals("B")) {
                custLocationLocDays = custLocationLocDays_B[1];
            } else {
                custLocationLocDays = custLocationLocDays_C[1];
            }
            dayDiff = GetDaysBetweenTowDate(custContractDate, Util.currentDate_format());
            if (nationalCust.equals("N")) {
                String msg = "This Customer location not updated. Please update and sync!";
                for (int i = 0; i < custLocat.length; i++) {
                    String[] individualVal = custLocat[i].split(":");
                    if (individualVal[0].equals("PAID") && selectedBasis.equals("PAID")) {
                        if (individualVal[1].equals("N")) {
                            AlertDialogLocationCheck(custCode, msg, "normalCust", dayDiff, custLocationLocDays);
                            return returnValue;
                        } else {
                            returnValue = true;
                        }
                    } else if (individualVal[0].equals("FOD") && selectedBasis.equals("FOD")) {
                        if (individualVal[1].equals("N")) {
                            AlertDialogLocationCheck(custCode, msg, "normalCust", dayDiff, custLocationLocDays);
                            return returnValue;
                        } else {
                            returnValue = true;
                        }
                    } else if (individualVal[0].equals("TBB") && selectedBasis.equals("TBB")) {
                        if (individualVal[1].equals("N")) {
                            AlertDialogLocationCheck(custCode, msg, "normalCust", dayDiff, custLocationLocDays);
                            return returnValue;
                        } else {
                            returnValue = true;
                        }
                    } else if (individualVal[0].equals("BOD") && selectedBasis.equals("BOD")) {
                        if (individualVal[1].equals("N")) {
                            AlertDialogLocationCheck(custCode, msg, "normalCust", dayDiff, custLocationLocDays);
                            return returnValue;
                        } else {
                            returnValue = true;
                        }
                    }
                }
            } else {// 9900004,9900034,9900022
                String msg = selectedBasis + " booking not allowed for this customer(" + custCode + ")-National Code";
                for (int i = 0; i < custLocat.length; i++) {
                    String[] individualVal = custLocat[i].split(":");
                    if (individualVal[0].equals("PAID") && selectedBasis.equals("PAID")) {
                        if (individualVal[1].equals("N")) {
                            AlertDialogLocationCheck(custCode, msg, "nationalCust", "1", custLocationLocDays);
                            return returnValue;
                        } else {
                            returnValue = true;
                        }
                    } else if (individualVal[0].equals("FOD") && selectedBasis.equals("FOD")) {
                        if (individualVal[1].equals("N")) {
                            AlertDialogLocationCheck(custCode, msg, "nationalCust", "1", custLocationLocDays);
                            return returnValue;
                        } else {
                            returnValue = true;
                        }
                    } else if (individualVal[0].equals("TBB") && selectedBasis.equals("TBB")) {
                        if (individualVal[1].equals("N")) {
                            AlertDialogLocationCheck(custCode, msg, "nationalCust", "1", custLocationLocDays);
                            return returnValue;
                        } else {
                            returnValue = true;
                        }
                    } else if (individualVal[0].equals("TBB") && selectedBasis.equals("BOD")) {
                        if (individualVal[1].equals("N")) {
                            AlertDialogLocationCheck(custCode, msg, "nationalCust", "1", custLocationLocDays);
                            return returnValue;
                        } else {
                            returnValue = true;
                        }
                    }
                }
            }
        } catch (Exception e) {
            Util.customToastView(context, "Please try again" + e.getMessage());
            return returnValue;
        }
        return returnValue;
    }

    private void AlertDialogLocationCheck(String custCode, String meg, String flag, String dayDiff, String days) {
        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setMessage(meg);
        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                if (flag.equals("normalCust")) {
                    //dialog.dismiss();
                    if (Integer.parseInt(dayDiff) > Integer.parseInt(days)) {
                        Util.saveStringPreferences(context, "selectedCustCode", custCode);
                        Intent customerLocation = new Intent(context, BkgCustomerLocationActivity.class);
                        customerLocation.putExtra("brnch_cde", custCode);
                        customerLocation.putExtra("BA_CODE_dt", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));
                        startActivity(customerLocation);
                    }
                } else {
                    basis.setSelection(0);
                }
                //finish();
            }
        });
        alertDialog.show();
        return;

    }

    @Override
    protected void onRestart() {
        int totalPackat = -1;
        try {
            totalPackat = Integer.parseInt(totpkt.getText().toString());
        } catch (Exception e) {
            // TODO: handle exception
        }
        //Log.e("onRestart:","onRestart flag");
        int blackColor = getResources().getColor(R.color.black);

        //Log.d(TAG, "onRestart: ======>" + simplifiedList.toString() + ", totPtT: " + totalPackat);
        if (simplifiedList.size() == totalPackat) {
            // Log.d(TAG, "onRestart: ======> 1");
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(blackColor);
        } else {
            // Log.d(TAG, "onRestart: ======> 2");
            btnPickUpSubmit_new.setEnabled(false);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.grey));
        }

        // In case of soft stickers, By-pass above condition
        if (isSoftSticker.equals("Y")) {
            //Log.d(TAG, "onRestart: ======> 3");
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(blackColor);
        }
        super.onRestart();
    }

    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) {
                String scannedData = result.getContents();
                Toast.makeText(this, "Scanned: " + scannedData, Toast.LENGTH_LONG).show();
                eway.setText(scannedData.toString()); // set it to your EditText
            } else {
                Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show();
            }
            return; // Exit to avoid processing other results

        } else if (requestCode == REQ_PREVIEW_PICKUP && resultCode == RESULT_OK) {
            try {
                byte[] image = data.getByteArrayExtra("image");
                if (image != null) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(image, 0, image.length);
                    Drawable dr = new BitmapDrawable(bitmap);
                    rlCustSign.setBackground(dr);
                    custSignArr = image;
                    rlCustSign.setVisibility(View.VISIBLE);
                } else {
//                    Toast.makeText(this, "Image is null", Toast.LENGTH_SHORT).show();
                    btnPickUpSubmit_new.setEnabled(true);
                    btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "An error occured : " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_SCAN_EWAY_BILL) {
            if (resultCode == RESULT_OK) {
                mEwayBillNo = data.getStringExtra("BarCodeValue");
                etEwayBillNo.setText(mEwayBillNo);
            }
        } else if (requestCode == 1) {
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
                    //Log.d(TAG, "barcodeedit: =============> 2 ");
                    barcodeedit.setEnabled(false);

                    // Reset Division type (Captured from Barcode)
                    strDivisionType = handler.getPickupDocket(barcodeedit.getText().toString());
                    freightHelp.setVisibility(View.GONE);
                    String divType = handler.getDivisionCodeDocketNoWise(strDivisionType);
                    if (!divType.equals("N")) {
                        txtDocketType.setText(divType);
                    }
                   /* if (strDivisionType.equalsIgnoreCase("21")) {
//                        freightHelp.setVisibility(View.VISIBLE);
                        txtDocketType.setText("Sur");
                    } else if (strDivisionType.equalsIgnoreCase("22")) {
                        txtDocketType.setText("Air");
                    } else if (strDivisionType.equalsIgnoreCase("25")) {
                        txtDocketType.setText("GTA");
                    }*/

                    l102.setVisibility(View.VISIBLE);
                    l103.setVisibility(View.VISIBLE);
                    if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                        lly_verfied_img.setVisibility(View.VISIBLE);
                        cft_mbi.setVisibility(View.GONE);
                        l1010.setVisibility(View.GONE);


                    } else {

                        cft_mbi.setVisibility(View.VISIBLE);
                        l1010.setVisibility(View.VISIBLE);
                    }

                    mPackingType.setVisibility(View.VISIBLE);
                    totpkt.setVisibility(View.VISIBLE);
                    basis.setVisibility(View.VISIBLE);
                    // l105.setVisibility(View.VISIBLE);
                    l106.setVisibility(View.VISIBLE);
                    l107.setVisibility(View.VISIBLE);
//                    llIntlCountryGateway.setVisibility(View.VISIBLE);
                    mDivCode.setVisibility(View.VISIBLE);
                    auto_mapping.setVisibility(View.VISIBLE);
                    l108.setVisibility(View.VISIBLE);
                    l109.setVisibility(View.VISIBLE);
                    layoutFrt.setVisibility(View.VISIBLE);
//                    llDwbDivision.setVisibility(View.VISIBLE);

                    /**
                     *  RISK is temporarily Gone..Uncomment below to show
                     */
//                    layoutRisk.setVisibility(View.VISIBLE);
                    layoutRisk.setVisibility(View.GONE);

                    // l1011.setVisibility(View.VISIBLE);
                    // l1012.setVisibility(View.VISIBLE);
                    // l1013.setVisibility(View.VISIBLE);

                    l1011.setVisibility(View.VISIBLE);
                    /**
                     *   Note:: PERMIT temporary Gone..Uncomment to show RISK
                     */
//                    l1012.setVisibility(View.VISIBLE);
                    l1012.setVisibility(View.GONE);

                    layoutCnorMobile.setVisibility(View.GONE);
                    layoutInvoiceValue.setVisibility(View.VISIBLE);
                    layoutInvoiceNumber.setVisibility(View.VISIBLE);
//                    layoutDivCode.setVisibility(View.VISIBLE);
                    // Docket No. is valid. Set text
                    mSingleDwbNo.setText(brcodedatavalue);
//                    llEwayBill.setVisibility(View.VISIBLE);
//                    etEwayBillDate.setVisibility(View.VISIBLE);
                    layoutCnorMobile.setVisibility(View.VISIBLE);
                    llEwayBill.setVisibility(View.GONE);
                    etEwayBillDate.setVisibility(View.GONE);
                    //mLayoutSingleInvoice.setVisibility(View.VISIBLE);


                    // l1013.setVisibility(View.GONE);
                    // convertTextToSpeech();
                } else {
                    // barcodeedit.setError("Not Valid");
                    //Log.e("NotFound", brcodedatavalue + "///////---" + bol);
                    AlertDialog alertDialog = new AlertDialog.Builder(context)
                            .create();
                    alertDialog.setTitle("Error!");
                    Log.d(TAG, "onActivityResult: ===========> 1");
                    alertDialog.setMessage("DWB No is Not valid");
                    alertDialog.setCanceledOnTouchOutside(false);
                    alertDialog.setIcon(R.drawable.alert);
                    alertDialog.setButton("OK",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    txtDocketType.setText("");

                                    barcodeedit.setText("");
                                    barcodeedit.requestFocus();
                                    Log.d(TAG, "barcodeedit: =============> 3 ");
                                    barcodeedit.setEnabled(true);
                                    barcodeedit.setCursorVisible(true);
                                    l102.setVisibility(View.VISIBLE);
                                    l103.setVisibility(View.VISIBLE);
                                    if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                                        cft_mbi.setVisibility(View.GONE);
                                        l1010.setVisibility(View.GONE);
                                        lly_verfied_img.setVisibility(View.VISIBLE);

                                    } else {

                                        cft_mbi.setVisibility(View.VISIBLE);
                                        l1010.setVisibility(View.VISIBLE);


                                    }
                                    mPackingType.setVisibility(View.VISIBLE);
                                    totpkt.setVisibility(View.VISIBLE);
                                    basis.setVisibility(View.VISIBLE);
                                    // l105.setVisibility(View.VISIBLE);
                                    l106.setVisibility(View.VISIBLE);
                                    l107.setVisibility(View.VISIBLE);
//                                    llIntlCountryGateway.setVisibility(View.VISIBLE);
                                    mDivCode.setVisibility(View.VISIBLE);
                                    auto_mapping.setVisibility(View.VISIBLE);
                                    l108.setVisibility(View.VISIBLE);
                                    l109.setVisibility(View.VISIBLE);
                                    layoutFrt.setVisibility(View.VISIBLE);
//                                    llDwbDivision.setVisibility(View.VISIBLE);
                                    /**
                                     *  Note:: RISK temporarily Gone..Uncomment visibility code
                                     */
//                                    layoutRisk.setVisibility(View.VISIBLE);
                                    layoutRisk.setVisibility(View.GONE);
                                    l1011.setVisibility(View.VISIBLE);

                                    /**
                                     *  NOTE:: Permit temporarily Gone.. Uncomment to show
                                     */
//                                    l1012.setVisibility(View.VISIBLE);
                                    l1012.setVisibility(View.GONE);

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
                    mInvoiceSetExtra = (LinkedHashSet<String>) data.getSerializableExtra("invoiceNo");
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
//                freight.setText(frt);
            }
        } else if (requestCode == REQUEST_CUST_CODE_HELP) {
            if (resultCode == RESULT_OK) {
                String customerCode = data.getStringExtra("custCode");
                mTbbFlag = data.getStringExtra("custTbbFlag");
                String cnorMob = data.getStringExtra(Data_Sync_Submenu.MOBILE);
                // Set consigner mob => GetAllCustomer_Name_Mobile
                mCnor.setText(cnorMob);
                custcode.setText(customerCode);

                // RESET dacc / non dacc flag
                mRgpDaccOrAuto.check(R.id.radio_auto);

                // RESET LAYOUT on customer change
                resetOnCustChange();

                // If bypass customer - inpit DWB No. from user, else already HIDDEN nothing to do
//                if (handlerdata.getDwbNoShowFlag(customerCode).equals("Y")) {
//                    mDwbEntry.setVisibility(View.VISIBLE);
//                } else {
//                    mDwbEntry.setVisibility(View.GONE);
//                    spnDocketNo.setSelection(0);
//                }

                // SHOW docket no. Spinner list - If docketNo exist for selected custCode
                // First item in custDockets = -- SELECT DWB --
//                showDocketsAllocatedForCust();

                // SHOW broker name field if SUPPL_SHOW flag = Y
//                showSupplierIfFlagY(customerCode);
            }
        } else if (requestCode == PickupChargesActivity.REQ_PICKUP_CHARGES) {
            if (resultCode == RESULT_OK) {
                pickupChargesModel = (PickupChargesModel) data.getSerializableExtra(PickupChargesActivity.EXTRAS_PICKUP_CHARGES);
                // Log.d(TAG, "onActivityResult: ===========> " + pickupChargesModel.toString());
                String totFreight = pickupChargesModel.getGrandTotal();
                if (totFreight != null) {
                    totfrt.setText(totFreight);
                } else {
                    Toast.makeText(context, "Total freight not valid", Toast.LENGTH_SHORT).show();
                }

                // Show Preview of all pickup details + charges
                btnPreviewPickup.setVisibility(View.VISIBLE);
            }
        } else if (requestCode == CAMERA_REQUEST_ID_IMG && resultCode == Activity.RESULT_OK) {
            startCropImage(REQUEST_CODE_CROP_IMAGE_1);
        } else if (requestCode == CAMERA_REQUEST_IMG && resultCode == Activity.RESULT_OK) {
            startCropImage(REQUEST_CODE_CROP_IMAGE_2);
        } else if (requestCode == CAMERA_REQUEST_VEHICLE_IMG && resultCode == Activity.RESULT_OK) {
            startCropImage(REQUEST_CODE_CROP_IMAGE_3);
        } else if (requestCode == CAMERA_REQUEST_PKG_IMG && resultCode == Activity.RESULT_OK) {
            startCropImage(REQUEST_CODE_CROP_IMAGE_4);
        } else if (requestCode == CAMERA_REQUEST_GFN_IMG && resultCode == Activity.RESULT_OK) {
            startCropImage(REQUEST_CODE_CROP_IMAGE_5);
        } else if (requestCode == CAMERA_REQUEST_VER_IMG && resultCode == Activity.RESULT_OK) {
            startCropImage(REQUEST_CODE_CROP_IMAGE_6);
        } else if (requestCode == CAMERA_REQUEST_INV_IMG && resultCode == Activity.RESULT_OK) {
            startCropImage(REQUEST_CODE_CROP_IMAGE_7);
        } else if (requestCode == REQUEST_CODE_CROP_IMAGE_1 && resultCode == Activity.RESULT_OK) {
            imgPath = data.getStringExtra(CropImage.IMAGE_PATH);
            File file1 = new File(imgPath);
            Bitmap bitmap = BitmapFactory.decodeFile(file1.getPath());
            iv_cnor_id_img.setImageBitmap(bitmap);
            cnorIdPhoto = new Delivery_Data_View_DWS().ImageByte(file1);
            btnLabel.setEnabled(true);
            btnLabel.setTextColor(getResources().getColor(R.color.black));
        } else if (requestCode == REQUEST_CODE_CROP_IMAGE_2 && resultCode == Activity.RESULT_OK) {
            imgPath = data.getStringExtra(CropImage.IMAGE_PATH);
            File file2 = new File(imgPath);
            Bitmap bitmap = BitmapFactory.decodeFile(file2.getPath());
            iv_cnor_img.setImageBitmap(bitmap);
            cnorPhoto = new Delivery_Data_View_DWS().ImageByte(file2);
        } else if (requestCode == REQUEST_CODE_CROP_IMAGE_3 && resultCode == Activity.RESULT_OK) {
            imgPath = data.getStringExtra(CropImage.IMAGE_PATH);
            File file3 = new File(imgPath);
            Bitmap bitmap = BitmapFactory.decodeFile(file3.getPath());
            iv_cnor_vehicle_img.setImageBitmap(bitmap);
            cnorVehiclePhoto = new Delivery_Data_View_DWS().ImageByte(file3);
        } else if (requestCode == REQUEST_CODE_CROP_IMAGE_4 && resultCode == Activity.RESULT_OK) {
            imgPath = data.getStringExtra(CropImage.IMAGE_PATH);
            File file4 = new File(imgPath);
            Bitmap bitmap = BitmapFactory.decodeFile(file4.getPath());
            iv_cnor_pkg_img.setImageBitmap(bitmap);
            openPkgPhoto = new Delivery_Data_View_DWS().ImageByte(file4);
        } else if (requestCode == REQUEST_CODE_CROP_IMAGE_5 && resultCode == Activity.RESULT_OK) {
            imgPath = data.getStringExtra(CropImage.IMAGE_PATH);
            File file5 = new File(imgPath);
            Bitmap bitmap = BitmapFactory.decodeFile(file5.getPath());
            iv_gfn_img.setImageBitmap(bitmap);
            GFNPhoto = new Delivery_Data_View_DWS().ImageByte(file5);
        } else if (requestCode == REQUEST_CODE_CROP_IMAGE_7 && resultCode == Activity.RESULT_OK) {
            imgPath = data.getStringExtra(CropImage.IMAGE_PATH);
            File file7 = new File(imgPath);
            Bitmap bitmap = BitmapFactory.decodeFile(file7.getPath());
            iv_invoice.setImageBitmap(bitmap);
            INVphoto = new Delivery_Data_View_DWS().ImageByte(file7);
        }
    }

    public void previewAllPickupDetails(View v) {
        // User clicked on Preview
        isPreviewViewed = true;

        // All Edittext's
        EditText[] et = {mCnor, cnee_mobile, totpkt, actwt, chargewt, mInvoiceValue};
        String[] msg = {"CNOR mobile", "CNEE mobile", "Total Pkt",
                "Actual Wt(Kg)", "Charge Wt(Kg)", "Invoice Value"};

        for (int i = 0; i < et.length; i++) {
            if (et[i].getText().toString().isEmpty()) {
                et[i].setError("Please enter " + msg[i]);
                Util.showAlertMessage(context, "", "Please enter " + msg[i], 0);
                et[i].requestFocus();
                return;
            }
        }

        // Check only if not INTERNATIONAL
        if (llIntlCountryGateway.getVisibility() != View.VISIBLE) {
            EditText[] etPinDly = {pincode, dlybranch};
            String[] pinDly = {"Pincode", "DLY Station"};
            for (int i = 0; i < pinDly.length; i++) {
                if (etPinDly[i].getText().toString().isEmpty()) {
                    //etPinDly[i].setError("Please enter " + msg[i]);
                    Util.showAlertMessage(context, "", "Please enter " + pinDly[i], 0);
                    etPinDly[i].requestFocus();
                    return;
                }
            }
        }

        // BASIS
        String basisSelected = basis.getSelectedItem().toString();
        if (basisSelected.equals("Select Basis")) {
            Util.showAlertMessage(context, "", "Please select Basis", 0);
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return;
        }
        //String divCode = getDivisionCode();
        String divCode = (String) mDivCode.getSelectedItem();
        if (divCode.isEmpty()) {
            Util.showAlertMessage(context, "", "Please select Divsion", 0);
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return;
        }
        // ATTACHMENT
        String attachment = (String) spinnerAttachment.getSelectedItem();
        if (attachment.equalsIgnoreCase("Select")) {
            Util.showAlertMessage(context, "", "Please select Invoice No.", 0);
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return;
        }

        if (attachment.equalsIgnoreCase("INVOICE")) {


            RadioButton rdbradio = (RadioButton) findViewById(R.id.radio_invoice_single);


//            if(rdbradio.isChecked()){
//                Toast.makeText(context, "yes check", Toast.LENGTH_SHORT).show();
//            }else{
//                Toast.makeText(context, "no checked", Toast.LENGTH_SHORT).show();
//
//            }
//            rdbradio.setChecked(true);
//
//            Util.showAlertMessage(context,"","Please select Attachment",0);
//            btnPickUpSubmit_new.setEnabled(true);
//            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
//            return;
        }


//        //sourab
//        if(attachment.equalsIgnoreCase("INVOICE")){
//
//
//
//            RadioButton rdbradio = (RadioButton) findViewById(R.id.radio_invoice_single);
//
//            rdbradio.setChecked(true);
////            Util.showAlertMessage(context,"","Please select Single/Multiple INV",0);
////            btnPickUpSubmit_new.setEnabled(true);
////            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
//
//            return;
//        }

        // For International - COUNTRY, GATEWAY
        String country = "";
        String gateWay = "";
        if (llIntlCountryGateway.getVisibility() == View.VISIBLE) {
            country = (String) spnIntlCountry.getSelectedItem();
            if (country.equalsIgnoreCase(INTL_SELECT_COUNTRY)) {
                Util.showAlertMessage(context, "", "Please select Country", 0);
                btnPickUpSubmit_new.setEnabled(true);
                btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                return;
            }
            gateWay = (String) spnIntlGateway.getSelectedItem();
            if (gateWay.equalsIgnoreCase(INTL_SELECT_GATEWAY)) {
                Util.showAlertMessage(context, "", "Please select Gateway", 0);
                btnPickUpSubmit_new.setEnabled(true);
                btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                return;
            }
        }
        String packingType = "";
        if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
            packingType = "";

        } else {
            if (!(mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG)) {
                if (packingType.equalsIgnoreCase(SELECT_PACKING)) {
                    Util.showAlertMessage(context, "", "Please select Packing Type", 0);
                    btnPickUpSubmit_new.setEnabled(true);
                    btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                }
            } else {
                packingType = "";
            }
            return;
        }

        // Customer
        String custNameVal = handlerdata.getCustName(custcode.getText().toString(), counterBkgFlag) + " (" + custcode.getText().toString() + ")";
        // Basis
        String basisVal = basis.getSelectedItem().toString().equalsIgnoreCase("Select Basis") ? "" : basis.getSelectedItem().toString();
        // Division
        String divisionVal = mDivCode.getSelectedItem().toString().equalsIgnoreCase("Select Division") ? "" : mDivCode.getSelectedItem().toString();
        // Packing Type
        String packingVal = mPackingType.getSelectedItem().toString().equalsIgnoreCase("Select Packing") ? "" : mPackingType.getSelectedItem().toString();
        // Attachment
        String attachmentVal = spinnerAttachment.getSelectedItem().toString().equalsIgnoreCase("Attachment") ? "" : spinnerAttachment.getSelectedItem().toString();
        // Invoice No
        String invoiceNoVal = getInvoiceNo();
        // FRT pay mode
        if (llPaymentMode.getVisibility() == View.VISIBLE) {
            if (paymentCashCheque.isEmpty()) {
                Toast.makeText(context, "Please select FRT Pay Mode", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        String frtPayMode = getPaymentType();
        // COD-DD/CHEQUE
        if (llCodTypeDdCheque.getVisibility() == View.VISIBLE) {
            if (codDdCheque.isEmpty()) {
                Toast.makeText(context, "Please check COD, DD / CHEQUE", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        PickupPreviewModel model = new PickupPreviewModel();
        model.setCustomer(custNameVal);
        model.setCneeName(cneeName.getText().toString());
        model.setCneeGstinNo(cneeGstinNo.getText().toString());
        model.setCneeAddress(etxtCneeAddress.getText().toString());
        model.setCnorMobile(mCnor.getText().toString());
        model.setCneeMobile(cnee_mobile.getText().toString());
        model.setPincode(pincode.getText().toString());
        model.setDlyStation(dlybranch.getText().toString());
        model.setBasis(basisVal);
        model.setTotPkt(totpkt.getText().toString());
        model.setActWt(actwt.getText().toString());
        model.setChgWt(chargewt.getText().toString());
        model.setDivision(divisionVal);
        model.setAttachment(attachmentVal);
        model.setInvoiceVal(mInvoiceValue.getText().toString());
        model.setInvoiceNo(invoiceNoVal);
        model.setInvoiceDt(invoiceDate.getText().toString());
        model.setCod(codcollect.getText().toString());
        model.setFrt(freight.getText().toString());
        model.setTotFrt(totfrt.getText().toString());
        model.setFrtPayMode(frtPayMode);
        model.setCountry(country);
        model.setGateway(gateWay);
        model.setPacking(packingType);

        boolean isFrtBtnVisible = isFrtButtonVisible();
        // Charges
        model.setFuelSurcharge(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getSubPer() : "");
        model.setDktBasic(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getDktBasic() : "");
        model.setFov(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFov() : "");
        model.setHandling(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getHandling() : "");
        model.setFodServiceable(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFodServiceable() : "");
        model.setCodServiceable(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getCodServiceable() : "");
        model.setOda(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getOda() : "");
        model.setMisc(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getMisc() : "");
        //add subtotalFSC By Dev
        model.setSubTotalFSC(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getSubTotalWoFsc() : "");
        model.setFreight(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFreight() : "");
        // end dev
        model.setTds(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getTdsAmount() : "");
        model.setReceivedAmt(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getReceivedAmt() : "");
        model.setSubTotal(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getSubTotal() : "");
        model.setGst(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getGst() : "");
        model.setNgt(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getNgt() : "");
        model.setSdc(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getSdc() : "");
        model.setDacc(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getDacc() : "");

        Intent intent = new Intent(this, PickupPreviewActivity.class);
        intent.putExtra("model", model);
        intent.putExtra("isPaid", basis.getSelectedItem().toString().equals("PAID"));
        intent.putExtra("isDacc", isDaccSelected);
        startActivityForResult(intent, REQ_PREVIEW_PICKUP);
    }

    protected JSONArray prepareJsonArrayRequest(String dwbNo, LinkedHashSet<String> invoiceSet) {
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
            //Log.d(TAG, "prepareJsonArrayRequest: ==> " + reqArr.toString());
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

    public void scanEwayBill() {
        Intent i = new Intent(this, CaptureActivity.class);
        startActivityForResult(i, REQUEST_SCAN_EWAY_BILL);
    }

    class PinCode extends AsyncTask<Void, Void, Void> {
        String StringUrl = Util.TestURL(PickupProposedActivity.this);
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_PINCODE_ENQUIRY_BKG;
        String Responce = "";
        String division = (String) mDivCode.getSelectedItem();
        String divCode = "";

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
                /*if (!division.equals("Select Division")) {*/
                divCode = divCodeValue.get(divCodeName.indexOf(mDivCode.getSelectedItem().toString()));
                customSharedPreference = getSharedPreferences(BA_Login.MY_PREFS_NAME, MODE_PRIVATE);
                String branchCode = customSharedPreference.getString("pinCodeBranch", "");
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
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

                pi = new PropertyInfo();
                pi.setName("DIV_Code");
                pi.setValue(divCode);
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
                /*}else {
                    Util.showAlertMessage(PickupProposedActivity.this, "", "Please select Division", 0);
                    btnPickUpSubmit_new.setEnabled(true);
                    btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                }*/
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
                    String[] branchh = jsonObject.getString("BRANCH").split("-");

// Apply layout parameters safely
                    FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT
                    );
                    params.setMargins(10, 20, 0, 0);
                    dlybranch.setLayoutParams(params);

                    dlybranch.setText(branchh[0]);
                    dlybranch.setFocusable(false);

                    String pincodeType = jsonObject.getString("PINCODE_TYPE");
                    String mbgBkg = jsonObject.optString("MBG_BKG", "N");
                    String mbgDly = jsonObject.optString("MBG_DLY", "N");

// Make sure the TextView for delivery type is explicitly VISIBLE
                    dly_type.setVisibility(View.VISIBLE);

                    if (pincodeType.equalsIgnoreCase("ODA")) {
                        if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG &&
                                (!mbgBkg.equalsIgnoreCase("Y") || !mbgDly.equalsIgnoreCase("Y"))) {

// Invalid MBG Pincode Case
                            dlybranch.setTextColor(Color.BLACK);
                            dlybranch.setText("");
                            pincode.setText("");
                            dlybranch.setError("Enter Valid Pin-code");
                            Toast.makeText(context, "This Pin-code is not valid for MBG Booking", Toast.LENGTH_LONG).show();
                            Util.showAlertMessages(PickupProposedActivity.this, "", "Please enter Valid pincode for MBG");

                            pincode.setEnabled(true);
                            pincode.setTextColor(getResources().getColor(R.color.black));
                            pincode.requestFocus();

                            pincode_check.setVisibility(View.GONE);
                            dly_type.setVisibility(View.GONE);
                        } else {
// Valid ODA Category
                            dly_type.setText("O-" + jsonObject.getString("ODA_CATAGORY"));
                            dly_type.setTextColor(Color.RED); // Set text color on dly_type instead of hiding it

                            dlybranch.setTextColor(Color.BLACK);
                            pincode_check.setVisibility(View.VISIBLE);
                            pincode_notcheck.setVisibility(View.GONE);
                        }

                    } else if (pincodeType.equalsIgnoreCase("SERVICEABLE")) {
                        if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG &&
                                (!mbgBkg.equalsIgnoreCase("Y") || !mbgDly.equalsIgnoreCase("Y"))) {

// Invalid MBG Case
                            dlybranch.setTextColor(Color.BLACK);
                            dlybranch.setText("");
                            pincode.setText("");
                            dlybranch.setError("Enter Valid Pin-code");
                            Toast.makeText(context, "This Pin-code is not valid for MBG Booking", Toast.LENGTH_LONG).show();
                            Util.showAlertMessages(PickupProposedActivity.this, "", "Please enter Valid pincode for MBG");

                            pincode.setEnabled(true);
                            pincode.setTextColor(getResources().getColor(R.color.black));
                            pincode.requestFocus();

                            pincode_check.setVisibility(View.GONE);
                            dly_type.setVisibility(View.GONE);
                        } else {
// Valid Serviceable Case
                            dly_type.setText("S");
                            dly_type.setTextColor(getResources().getColor(R.color.green));

                            dlybranch.setTextColor(Color.BLACK);
                            pincode_check.setVisibility(View.VISIBLE);
                            pincode_notcheck.setVisibility(View.GONE);
                        }

                    } else {
                        dlybranch.setBackgroundResource(R.drawable.ba_custome_layout);
                        dlybranch.setTextColor(Color.BLACK);
                        dly_type.setText("");
                        dly_type.setVisibility(View.GONE);
                        pincode_check.setVisibility(View.GONE);
                    }

                } else {
                    pincode_notcheck.setVisibility(View.VISIBLE);
                    pincode_check.setVisibility(View.GONE);
                    dlybranch.setFocusableInTouchMode(true);
                    dly_type.setText("");
                    dly_type.setVisibility(View.GONE);
                    dlybranch.setBackgroundResource(R.drawable.ba_custome_layout);
                    dlybranch.setTextColor(Color.BLACK);
                }

            } catch (Exception e) {
                e.printStackTrace();
                pincode_notcheck.setVisibility(View.VISIBLE);
                pincode_check.setVisibility(View.GONE);
                dlybranch.setFocusableInTouchMode(true);
                dly_type.setText("");
                dly_type.setVisibility(View.GONE);
                dlybranch.setTextColor(Color.BLACK);
            }

            dlybranch.setPadding(5, 0, 0, 0);
            super.onPostExecute(result);
        }

    }

        public static class VerifyUpiPayment extends AsyncTask<Void, Void, String> {
        private final WeakReference<Activity> activityRef;
        private ProgressDialog progressDialog;
        private final String Upi_No;

        public VerifyUpiPayment(Activity activity, String upi_No) {
            this.activityRef = new WeakReference<>(activity);
            this.Upi_No = upi_No;
        }

        @Override
        protected void onPreExecute() {
            Activity activity = activityRef.get();
            if (activity != null && !activity.isFinishing()) {
                progressDialog = new ProgressDialog(activity);
                progressDialog.setCancelable(false);
                progressDialog.setMessage("Please wait...");
                progressDialog.show();
            }
        }

        @Override
        protected String doInBackground(Void... voids) {
            String response = null;
            try {
                Activity activity = activityRef.get();
                if (activity == null) return null;

                String url = Util.TestURL(activity);
                String method = MethodsConstants.METHOD_VERIFY_CUSTOMER_UPI;
                String nameSpace = Util.NameSpace();
                HashMap<String, String> inputParams = new HashMap<>();
                inputParams.put("CUSTOMER_REF_NO", Upi_No);
                Log.d("TAG", inputParams.toString());

                CRMSoapCall crmSoapCall = new CRMSoapCall();
                response = crmSoapCall.SoapCallingSTR(url, method, nameSpace, inputParams);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return response;
        }

        @Override
        protected void onPostExecute(String response) {
            Activity activity = activityRef.get();
            if (activity == null || activity.isFinishing()) return;

            if (progressDialog != null && progressDialog.isShowing()) {
                progressDialog.dismiss();
            }

            String message = "No data received from the server.";
            if (response != null && !response.isEmpty()) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    if (jsonResponse.has("MESSAGE")) {
                        message = jsonResponse.getString("MESSAGE");

                        if (activity instanceof PickupProposedActivity) {
                            PickupProposedActivity pickupActivity = (PickupProposedActivity) activity;
                            if (pickupActivity.ext_Upi != null) {
                                pickupActivity.ext_Upi.setEnabled(false);
                                pickupActivity.verfyUpiPayment.setVisibility(View.GONE);
                            }
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    message = "Invalid response format.";
                }
            }

            new AlertDialog.Builder(activity)
                    .setTitle("Response")
                    .setMessage(message)
                    .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                    .show();
        }
    }


    public class GoodsDescription extends AsyncTask<Void, Void, ArrayList<String>> {
        String StringUrl = Util.TestURL(PickupProposedActivity.this);
        private final String NAMESPACE = "http://tempuri.org/";
        private final String METHOD = MethodsConstants.METHOD_PINCODE_GOODS_DESC;
        private final Context context;
        private final Spinner spinGoods;

        public GoodsDescription(Context context, Spinner spinGoods) {
            this.context = context;
            this.spinGoods = spinGoods;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected ArrayList<String> doInBackground(Void... voids) {
            ArrayList<String> values = new ArrayList<>();

            try {
                values.add("Please select Goods Code");
                SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelope.dotNet = true;
                envelope.setOutputSoapObject(request);
                envelope.bodyOut = request;
                envelope.dotNet = true;
                envelope.setOutputSoapObject(request);
                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                httpTransport.debug = true;

                httpTransport.call(NAMESPACE + METHOD, envelope);
                SoapObject result = (SoapObject) envelope.bodyIn;

                // Check if the result is a SoapObject
                if (result instanceof SoapObject) {
                    SoapObject resultSoapObject = (SoapObject) result;

                    // Get the first property
                    Object property = resultSoapObject.getProperty(0);

                    // Check if the property is a SoapObject
                    if (property instanceof SoapObject) {
                        SoapObject anyTypeElement = (SoapObject) property;

                        // Loop through the properties of anyTypeElement
                        for (int i = 0; i < anyTypeElement.getPropertyCount(); i++) {
                            // Get the i-th property
                            Object innerProperty = anyTypeElement.getProperty(i);

                            // Extract the value and add it to the list
                            String value = innerProperty.toString();
                            values.add(value);
                        }
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            return values;
        }

        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            try {
                // Set the spinner data
                ArrayAdapter<String> adapter = new ArrayAdapter<>(context,
                        android.R.layout.simple_spinner_item, result);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinGoods.setAdapter(adapter);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

    }

    /*----------------------------------------Auto branch mapping----------------------------------------------------------*/
    private class GetPickupReferenceNo extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {
            HashMap<String, String> inputParams = new HashMap<>();
            inputParams.put("branch_code", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
            inputParams.put("BACode", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));

            CRMSoapCall crmSoapCall = new CRMSoapCall();
            return crmSoapCall.SoapCallingSTR(Util.TestURL(context), MethodsConstants.METHOD_GET_PICKUP_REF, Util.NameSpace(), inputParams);
        }

        @Override
        protected void onPostExecute(String response) {
            super.onPostExecute(response);

            if (isFinishing() || response == null || response.isEmpty()) {
                return;
            }
            try {
                JSONArray jsonArray = new JSONArray(response);
                for (int i = 0; i < jsonArray.length(); i++) {
                    arrayPickupReferenceNo.add(jsonArray.getJSONObject(i).getString("PICKUP_REFNO"));
                }
                pickupReferenceNoAdapter.notifyDataSetChanged();

                // Show the spinner only when the API returned at least one reference
                if (jsonArray.length() > 0) {
                    spinnerPickupReferenceNo.setVisibility(View.VISIBLE);
                    showPickupRefInfoDialog(jsonArray);
                } else {
                    spinnerPickupReferenceNo.setVisibility(View.GONE);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private class GetPickupReferenceDetail extends AsyncTask<Void, Void, String> {
        private final String pickupRefNo;
        private ProgressDialog progressDialog;

        GetPickupReferenceDetail(String pickupRefNo) {
            this.pickupRefNo = pickupRefNo;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressDialog = new ProgressDialog(context);
            progressDialog.setMessage("Please wait...");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        @Override
        protected String doInBackground(Void... voids) {
            HashMap<String, String> inputParams = new HashMap<>();
            inputParams.put("branch_code", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
            inputParams.put("BACode", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));
            inputParams.put("PickupRefNo", pickupRefNo);

            CRMSoapCall crmSoapCall = new CRMSoapCall();
            return crmSoapCall.SoapCallingSTR(Util.TestURL(context), MethodsConstants.METHOD_GET_PICKUP_REF_DETAIL, Util.NameSpace(), inputParams);
        }

        @Override
        protected void onPostExecute(String response) {
            super.onPostExecute(response);
            Log.d(TAG, "GetPICKUP_REF_DETAIL response for " + pickupRefNo + ": " + response);

            if (isFinishing()) {
                return;
            }
            if (progressDialog != null && progressDialog.isShowing()) {
                progressDialog.dismiss();
            }
            try {
                JSONArray jsonArray = new JSONArray(response);
                if (jsonArray.length() > 0) {
                    bindPickupReferenceDetail(jsonArray.getJSONObject(0));
                } else {
                    Toast.makeText(context, "No details found for " + pickupRefNo, Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, "Unable to get details for " + pickupRefNo, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void bindPickupReferenceDetail(JSONObject detail) {
        String custCode = detail.optString("CUST_CODE");
        pickupRefCnorPhone = detail.optString("CNOR_PHONE");

        // Same as tapping OK, this also shows the rest of the form
        if (!custCode.isEmpty()) {
            custcode.setText(custCode);
            okcust.performClick();
            custcode.setEnabled(false);
            highlightPickupRef(custcode, true);
        }

        setPickupRefValue(mCnor, pickupRefCnorPhone);
        setPickupRefValue(cneeName, detail.optString("CNEE_NAME"));
        setPickupRefValue(Cnee_Address, detail.optString("CNEE_ADDRESS"));
        setPickupRefValue(cnee_mobile, detail.optString("CNEE_PHONE"));

        String freightPaid = detail.optString("FREIGHT_PAID");
        setPickupRefValue(freight, freightPaid);
        // A locked field can't lose focus, which is what normally enables this button
        if (!freightPaid.isEmpty() && mRgpDaccOrAuto.getCheckedRadioButtonId() != R.id.MBG) {
            btnLabel.setEnabled(true);
            btnLabel.setTextColor(getResources().getColor(R.color.black));
        }

        // Actual weight is parsed as an int when the field loses focus
        String weight = detail.optString("WEIGHT");
        setPickupRefValue(actwt, weight.matches("\\d+") ? weight : "");

        selectSpinnerItem(mDivCode, detail.optString("DIV_CODE"));
        selectSpinnerItem(spinGoods, detail.optString("GOODS_TYPE"));

        pickupRefBasisPaidOnly = true;
        applyPickupRefBasisPaid();

        applyPickupRefTotalFreight();

        String cneePincode = detail.optString("CNEE_PINCODE");
        setPickupRefValue(pincode, cneePincode);
        if (!cneePincode.isEmpty()) {
            new PinCode().execute();
        }
    }

    // With a Pickup Reference No the Freight OK button (charges screen) is skipped
    // and Total Freight is taken straight from the reference's freight
    private void applyPickupRefTotalFreight() {
        if (!pickupRefBasisPaidOnly || freight.getText().toString().isEmpty()) {
            return;
        }
        btnFrtOk.setVisibility(View.GONE);
        totfrt.setText(freight.getText().toString());
        totfrt.setEnabled(false);
    }

    // A field stays editable only when the API sent no value for it
    private void setPickupRefValue(EditText editText, String value) {
        editText.setText(value);
        editText.setEnabled(value.isEmpty());
        highlightPickupRef(editText, !value.isEmpty());
    }

    // ---- Pickup ref source: TCIEXP... = Online Booking (website), anything else = AI Agent ----
    private static final String PICKUP_REF_ONLINE_PREFIX = "TCIEXP";
    private static final String LABEL_ONLINE_BOOKING = "Online Booking";
    private static final String LABEL_AI_AGENT = "AI Agent";
    private static final int COLOR_ONLINE_BOOKING = Color.parseColor("#1565C0");
    private static final int COLOR_AI_AGENT = Color.parseColor("#6A1B9A");

    private static boolean isOnlineBookingRef(String refNo) {
        return refNo != null && refNo.trim().toUpperCase(java.util.Locale.US).startsWith(PICKUP_REF_ONLINE_PREFIX);
    }

    /** Shows "REFNO  [Online Booking]" / "REFNO  [AI Agent]" in the spinner; position 0 is the hint. */
    private TextView labelPickupRef(TextView tv, int position) {
        if (position == 0 || position >= arrayPickupReferenceNo.size()) {
            tv.setText(arrayPickupReferenceNo.get(position));
            return tv;
        }
        String refNo = arrayPickupReferenceNo.get(position);
        boolean online = isOnlineBookingRef(refNo);
        String tag = online ? LABEL_ONLINE_BOOKING : LABEL_AI_AGENT;
        android.text.SpannableString text = new android.text.SpannableString(refNo + "  [" + tag + "]");
        int start = refNo.length() + 2;
        // Colour the whole row (ref no + tag) by source
        text.setSpan(new android.text.style.ForegroundColorSpan(online ? COLOR_ONLINE_BOOKING : COLOR_AI_AGENT),
                0, text.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                start, text.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new android.text.style.RelativeSizeSpan(0.85f),
                start, text.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tv.setText(text);
        return tv;
    }

    private void showPickupRefInfoDialog(JSONArray refs) {
        int online = 0, ai = 0;
        for (int i = 0; i < refs.length(); i++) {
            if (isOnlineBookingRef(refs.optJSONObject(i) == null ? null : refs.optJSONObject(i).optString("PICKUP_REFNO"))) online++;
            else ai++;
        }
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_pickup_ref_info, null);
        ((TextView) view.findViewById(R.id.tv_pickup_ref_dialog_msg)).setText(
                "You have Pickup Reference No.\nPlease book the DWB against that Pickup Reference No.\n\n"
                        + "Online Booking (starts with " + PICKUP_REF_ONLINE_PREFIX + "): " + online + "\n"
                        + "AI Agent: " + ai);

        final AlertDialog dialog = new AlertDialog.Builder(context).setView(view).setCancelable(false).create();
        view.findViewById(R.id.btn_pickup_ref_dialog_ok).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();
    }

    // Light green marks values that came from the Pickup Reference No
    private static final int PICKUP_REF_HIGHLIGHT = Color.parseColor("#E8F5E9");

    private void highlightPickupRef(View view, boolean on) {
        if (view instanceof Spinner) {
            view.setBackgroundTintList(on ? android.content.res.ColorStateList.valueOf(Color.parseColor("#66BB6A")) : null);
            return;
        }
        if (view.getParent() != null && view.getParent().getParent() instanceof TextInputLayout) {
            TextInputLayout til = (TextInputLayout) view.getParent().getParent();
            til.setBoxBackgroundColor(on ? PICKUP_REF_HIGHLIGHT : Color.TRANSPARENT);
        } else if (on) {
            if (!pickupRefOrigBackgrounds.containsKey(view)) {
                pickupRefOrigBackgrounds.put(view, view.getBackground());
            }
            view.setBackgroundColor(PICKUP_REF_HIGHLIGHT);
        } else if (pickupRefOrigBackgrounds.containsKey(view)) {
            view.setBackground(pickupRefOrigBackgrounds.remove(view));
        }
    }

    private final java.util.HashMap<View, android.graphics.drawable.Drawable> pickupRefOrigBackgrounds = new java.util.HashMap<>();

    // With a Pickup Reference No selected, basis can only be PAID
    private void applyPickupRefBasisPaid() {
        if (!pickupRefBasisPaidOnly || basis.getAdapter() == null) {
            return;
        }
        for (int i = 0; i < basis.getAdapter().getCount(); i++) {
            if ("PAID".equalsIgnoreCase(String.valueOf(basis.getAdapter().getItem(i)))) {
                basis.setSelection(i);
                basis.setEnabled(false);
                highlightPickupRef(basis, true);
                return;
            }
        }
    }

    // Selected Pickup Reference No, or "" when only the placeholder is selected
    private String getSelectedPickupRefNo() {
        if (spinnerPickupReferenceNo == null) {
            return "";
        }
        int position = spinnerPickupReferenceNo.getSelectedItemPosition();
        if (position > 0 && position < arrayPickupReferenceNo.size()) {
            return arrayPickupReferenceNo.get(position);
        }
        return "";
    }

    private void unlockPickupRefFields() {
        pickupRefBasisPaidOnly = false;
        basis.setEnabled(true);
        EditText[] fields = {mCnor, cneeName, Cnee_Address, cnee_mobile, freight, actwt, pincode};
        for (EditText field : fields) {
            field.setEnabled(true);
        }
        mDivCode.setEnabled(true);
        spinGoods.setEnabled(true);
        for (EditText field : fields) {
            highlightPickupRef(field, false);
        }
        highlightPickupRef(custcode, false);
        highlightPickupRef(mDivCode, false);
        highlightPickupRef(spinGoods, false);
        highlightPickupRef(basis, false);
    }

    // Division names can be shorter than the API value, e.g. SUR for SURFACE
    private void selectSpinnerItem(Spinner spinner, String value) {
        spinner.setEnabled(true);
        highlightPickupRef(spinner, false);
        if (value.isEmpty() || spinner.getAdapter() == null) {
            return;
        }
        for (int i = 1; i < spinner.getAdapter().getCount(); i++) {
            String item = spinner.getAdapter().getItem(i).toString();
            if (value.toUpperCase().startsWith(item.toUpperCase())) {
                spinner.setSelection(i);
                spinner.setEnabled(false);
                highlightPickupRef(spinner, true);
                return;
            }
        }
    }

    public class AutoMappingBranch extends AsyncTask<Void, Void, ArrayList<String>> {

        String StringUrl = Util.TestURL(PickupProposedActivity.this);

        private final String NAMESPACE = "http://tempuri.org/";
        private final String METHOD =
                MethodsConstants.METHOD_AUTO_MAPPING_BRANCH;

        private final Context context;

        // This is the selected division: SUR, AIR, ECom, GTA, INTL etc.
        private final String Branch;

        public AutoMappingBranch(Context context, String branch) {
            this.context = context;
            this.Branch = branch;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            Log.d(TAG, "AutoMappingBranch started");
            Log.d(TAG, "Selected Division: " + Branch);
        }

        @Override
        protected ArrayList<String> doInBackground(Void... voids) {

            ArrayList<String> values = new ArrayList<>();

            try {

                String sessionBranchCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, "");

                Log.d(TAG, "AutoMappingBranch Session Branch Code: " + sessionBranchCode);

                SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);

                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                // ==========================================
                // API PARAMETER
                // ==========================================

                request.addProperty("branch", "XGGB");

                Log.d(TAG, "AutoMappingBranch Request: " + request.toString());

                envelope.dotNet = true;
                envelope.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);

                httpTransport.debug = true;
                httpTransport.call(NAMESPACE + METHOD, envelope);
                Log.d(TAG, "AutoMappingBranch SOAP request XML: " + httpTransport.requestDump);
                Log.d(TAG, "AutoMappingBranch SOAP response XML: " + httpTransport.responseDump);

                // ==========================================
                // GET RESPONSE
                // ==========================================

                Object body = envelope.bodyIn;
                Log.d(TAG, "AutoMappingBranch bodyIn: " + body);

                if (body instanceof SoapObject) {
                    SoapObject result = (SoapObject) body;
                    Log.d(TAG, "Result property count: " + result.getPropertyCount());

                    if (result.getPropertyCount() > 0) {
                        Object property = result.getProperty(0);
                        Log.d(TAG, "First property class: " + property.getClass().getName());

                        Log.d(TAG, "First property value: " + property.toString());


                        String jsonResponse = property.toString();
                        values.add(jsonResponse);
                    }
                }

            } catch (Exception e) {

                e.printStackTrace();

                Log.e(TAG, "AutoMappingBranch ERROR: " + e.getMessage());
            }

            return values;
        }

        @Override
        protected void onPostExecute(ArrayList<String> result) {

            super.onPostExecute(result);

            try {

                Log.d(TAG, "AutoMappingBranch result: " + result);

                if (result == null || result.isEmpty()) {
                    Log.e(TAG, "AutoMappingBranch: EMPTY RESPONSE");

                    Toast.makeText(context, "No response received from Auto Mapping Branch", Toast.LENGTH_SHORT).show();

                    return;
                }


                String json = result.get(0);

                Log.d(TAG, "AutoMappingBranch JSON: " + json);

                if (json == null || json.trim().isEmpty()) {
                    Toast.makeText(context, "Empty branch response", Toast.LENGTH_SHORT).show();
                    return;
                }

                JSONArray jsonArray = new JSONArray(json);

                ArrayList<String> branchList = new ArrayList<>();

//                branchList.add("Please select Branch");


                // FIND SELECTED DIVISION

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);

                    String name = obj.optString("NAME", "");

                    String brnCode = obj.optString("BRN_CODE", "");

                    Log.d(TAG, "Response item -> " + "NAME: " + name + ", BRN_CODE: " + brnCode);

                    if (name.equalsIgnoreCase(Branch)) {
                        Log.d(TAG, "MATCH FOUND -> " + Branch + " = " + brnCode);
                        if (!brnCode.isEmpty()) {
                            branchList.add(brnCode);
                        }
                        break;
                    }
                }

                // ==========================================
                // SET SPINNER
                // ==========================================

                Spinner spinner = ((Activity) context).findViewById(R.id.spinner_auto_branch);

                ArrayAdapter<String> adapter =
                        new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, branchList);

                adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item);

                spinner.setAdapter(adapter);

                Log.d(TAG, "Auto Branch Spinner values: " + branchList);

            } catch (Exception e) {

                e.printStackTrace();
                Log.e(TAG, "AutoMappingBranch onPostExecute ERROR: " + e.getMessage());

                Toast.makeText(context, "Error processing branch response", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        handler = new DBHandler_Delivery(this);

        StringBuffer details = new StringBuffer();

        List<Contact> nameVOList = handler.getContacts();
        //Log.e("Name", nameVOList.toString());
        for (Contact name : nameVOList) {

            @SuppressWarnings("unused")
            int id = name.getId();
            String dwbnodata = name.getName();
            String dcnodata = name.getPhoneNumber();
            hashTable.put(dcnodata.trim(), dcnodata.trim());

        }

        StringBuffer det = new StringBuffer();
        custVOList = handlerdata.getAllCustCode(counterBkgFlag);


    }

    public boolean phoneCheck(String phoneString) {
        if (phoneString.length() == 10 &&
                !phoneString.equalsIgnoreCase("9999999999") &&
                !phoneString.equalsIgnoreCase("8888888888") &&
                !phoneString.equalsIgnoreCase("7777777777") &&
                !phoneString.equalsIgnoreCase("6666666666")) {
            char start = phoneString.charAt(0);
            if (start != '6' && start != '7' && start != '8' && start != '9') {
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


    public void alertAllCustomersHelp(String flag) {
        Intent intent = new Intent(context, AllCustomerSearchActivity.class);
        intent.putExtra("customersType", flag);
        intent.putExtra("custForLocation", "");
        startActivityForResult(intent, REQUEST_CUST_CODE_HELP);
    }

    public void checkBeforeFrtHelp() {
        checkRoundUp();

        EditText[] etxt = {mInvoiceValue, pincode, totpkt, actwt, chargewt, dlybranch};
        String[] etxtType = {"Declared Value", "Pincode", "Total Packets", "Actual Weight", "Charged Weight", "Delivery Branch"};
        for (int i = 0; i < etxt.length; i++) {
            if (etxt[i].getText().toString().isEmpty()) {
                Toast.makeText(context, "Please enter " + etxtType[i], Toast.LENGTH_SHORT).show();
                return;
            }
        }
//       RadioGroup[] rgrp = {cod, mRiskType};
        RadioGroup[] rgrp = {cod};
//        String[] rgrpType = {"Cod", "Risk"};
        String[] rgrpType = {"Cod"};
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

        int basisId = Integer.parseInt(basisCodeValue);

        new AlertFreightHelper(this, freight, totfrt, declaredVal, pin, pckts,
                crgdWeight, cod, "", basisId, docketNo, bkgBrn, dlyBrn, tbbFlag);
    }

    DatePickerDialog.OnDateSetListener dateSetListener = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            cal.set(year, month, dayOfMonth);
            Date date = cal.getTime();
            showFormattedDate(date);
//            showDate(year, month, dayOfMonth);
        }
    };

    public void showFormattedDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.US);
        String formattedDate = sdf.format(date);
        etEwayBillDate.setText(formattedDate);
    }

    @Override
    public void onClick(View v) {
        if (v == bScanEwayBill) {
            scanEwayBill();
        } else if (v == etEwayBillDate) {
            dialog.show();
        } else if (v == mBodCustHelp) {
            // BOD CUSTOMER HELP - list
            String dlyBrn = dlybranch.getText().toString();
            if (dlyBrn.isEmpty() || dlyBrn.length() != 4) {
                String msg = getResources().getString(R.string.dly_station);
                Toast.makeText(context, "Please enter valid " + msg, Toast.LENGTH_SHORT).show();
                return;
            }
            if (Util.isNetworkAvailable(this)) {
                InputBodBranchCodeActivity.AllBodCustomersAsync allBodCusts =
                        new InputBodBranchCodeActivity.AllBodCustomersAsync(dlyBrn, "", this);
                allBodCusts.execute();
            } else {
                String msg = getResources().getString(R.string.check_internet_connection);
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            }

        } else if (v == custCodeHelp) {
            if (cb_godown_bkg.isChecked()) {
                alertAllCustomersHelp("CounterBkg");
            } else {
                alertAllCustomersHelp("NormalBkg");
            }
        } else if (v == freightHelp) {
            if (Util.isNetworkAvailable(this)) {
                checkBeforeFrtHelp();
            }
        } else if (v == btnPickUpSubmit_new) {
            if (android.os.Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                if (ContextCompat.checkSelfPermission(PickupProposedActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(PickupProposedActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(PickupProposedActivity.this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    Util.customToastView(PickupProposedActivity.this, "Please 'Allow all the time' location permissions!");
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                } else {

                    onSubmit_Click();    /// submit
                }
            } else {
                if (ContextCompat.checkSelfPermission(PickupProposedActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(PickupProposedActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    Util.customToastView(PickupProposedActivity.this, "Please 'Allow all the time' location permissions!");
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                } else {
                    onSubmit_Click();   /// submit
                }
            }

        } else if (v == track_consign) {
            Intent tr = new Intent(PickupProposedActivity.this, TciExpressConsignmentTracking.class);
            startActivity(tr);
        } else if (v == branch) {
            Intent tr = new Intent(PickupProposedActivity.this, TciExpressBranchLocator.class);
            startActivity(tr);
        } else if (v == freightCalculator) {
//            Intent tr = new Intent(PickupProposedActivity.this, TciExpressFreightCalculator.class);
            Intent tr = new Intent(this, MsrHelpEnquiryActivity.class);
            tr.putExtra("baName", Util.getStringPreferences(context,
                    Util.PREFS_SESSION_BA_NAME, ""));
            tr.putExtra("branch", Util.getStringPreferences(context,
                    Util.PREFS_SESSION_BRANCH_CODE, ""));
            tr.putExtra("baCode", Util.getStringPreferences(context,
                    Util.PREFS_SESSION_BA_CODE, ""));
            startActivity(tr);
        }
    }

    private void onSubmit_Click() {
        // Check Mobile No. before submit
        String cneeMob = cnee_mobile.getText().toString();
        String cnorMob = mCnor.getText().toString();
        if (!(mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG)) {
            if (mDwbEntry.getVisibility() == View.VISIBLE) {
                if (barcodeedit.getText().toString().equalsIgnoreCase("")) {
                    Util.showAlertMessage(PickupProposedActivity.this, "", "Please enter Docket No.", 0);
                    barcodeedit.requestFocus();
                    barcodeedit.setCursorVisible(true);
                    return;
                }
            }
        }

        if (til_vehicle_no.getVisibility() == View.VISIBLE) {
            if (!isValidVehicleNumber(etxt_pickup_vehicle_no.getText().toString())) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please enter valid vehicle no.", 0);
                etxt_pickup_vehicle_no.requestFocus();
                etxt_pickup_vehicle_no.setCursorVisible(true);
                return;
            } else {
                pickupVehicleNo = etxt_pickup_vehicle_no.getText().toString().trim();
            }
        }
        if (ll_select_vehicle_no.getVisibility() == View.VISIBLE) {
            if (pick_up_spinner_vehicleNo.getSelectedItem().equals("Select Pickup Vehicle")) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please select pickup vehicle", 0);
                pick_up_spinner_vehicleNo.requestFocus();
                return;
            }
        }
        if (verfyUpiPayment.getVisibility() == View.VISIBLE) {
            Util.showAlertMessage(PickupProposedActivity.this, "", "Please Verify UPI NO", 0);
            return;
        }
        if (spinGoods.getSelectedItem().toString().equalsIgnoreCase("Please select Goods Code")) {
            Util.showAlertMessage(PickupProposedActivity.this, "", "Please Select Goods Code", 0);
            spinGoods.requestFocus();
            return;
        }
        int selectedId = rgrpUpiNeft.getCheckedRadioButtonId();
        if (selectedId == -1) {
            // No option selected
            Toast.makeText(getApplicationContext(), "Please select a CASH/UPI/NEFT ", Toast.LENGTH_SHORT).show();
        }

        if (rgrpUpiNeft.getCheckedRadioButtonId() == R.id.UPI_Radio) {
            if (ext_Upi.getText().toString().equals("")) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please Enter UPI NO", 0);
                return;
            }
        }
        if (rgrpUpiNeft.getCheckedRadioButtonId() == R.id.Neft_radio) {
            if (ext_Neft.getText().toString().equals("")) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please Enter NEFT", 0);
                return;
            }
        }

        if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() != -1 && invoiceDate.getText().toString().isEmpty()) {
            Util.showAlertMessage(PickupProposedActivity.this, "", "Please select Invoice Date", 0);
            return;
        }
        if (!(mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG)) {
            if (!phoneCheck(cneeMob)) {
                Util.showAlertMessage(context, "", "Wrong Phone No.", 0);
                cnee_mobile.setText("");
                cnee_mobile.requestFocus();
                cnee_mobile.setCursorVisible(true);
                return;
            }
        }
        if (!(mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG)) {
            if (mMsrCnorFlag.equalsIgnoreCase("Y")) {
                if (!cnorMob.isEmpty() && !phoneCheck(cnorMob)) {
                    Util.showAlertMessage(context, "", "Wrong Phone No.", 0);
                    mCnor.setText("");
                    mCnor.requestFocus();
                    mCnor.setCursorVisible(true);
                    return;
                } else if (cnorMob.isEmpty()) {
                    Util.showAlertMessage(context, "", "Please enter CNOR Phone No.", 0);
                    mCnor.setText("");
                    mCnor.requestFocus();
                    mCnor.setCursorVisible(true);
                    return;
                }
            }
        }

        // Check if charged weight less than actual weight
        String chgdWt = chargewt.getText().toString().isEmpty() ? "0" : chargewt.getText().toString();
        String actualWt = actwt.getText().toString().isEmpty() ? "0" : actwt.getText().toString();
        if (Integer.parseInt(chgdWt) < Integer.parseInt(actualWt)) {
            Util.showAlertMessage(PickupProposedActivity.this, "", "Charge WT cannot be less than ACT WT", 0);
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return;
        }

        if (arrayDocketNo.size() == 1) {
            strDivisionCode = arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_divCode);
        } else {
            strDivisionCode = handler.getPickupDocket(barcodeedit.getText().toString());
        }

        strAttachment = spinnerAttachment.getSelectedItem().toString();
        if (Data_Sync_Submenu.isNetworkAvailable(context)) {
            btnPickUpSubmit_new.setEnabled(false);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.grey));
            ProgressDialog pd = new ProgressDialog(PickupProposedActivity.this);
            pd.setTitle("Loading..");
            pd.setMessage("Please wait...");
            pd.setProgress(ProgressDialog.STYLE_SPINNER);
            pd.setCancelable(false);
            pd.show();

            if (LocationPlayServiceTracker.checkPlayServices()) {
                LocationPlayServiceTracker tracker = new LocationPlayServiceTracker(PickupProposedActivity.this);
                tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
                    @Override
                    public void onConnect(Location lastLocation) {
                        if (lastLocation != null) {
                            lat = lastLocation.getLatitude();
                            lon = lastLocation.getLongitude();
                        }
                        String address = Util.getUserAddress(PickupProposedActivity.this, lat, lon);
                        if (address == null) {
                            address = Util.getUserAddress(PickupProposedActivity.this, lat, lon);
                        }
                        tracker.stopLocationUpdates();
                        // Basis should not be 0(ZERO)
                        int checkBasisNotZero = basis.getSelectedItemPosition() + 1;
                        if (checkBasisNotZero == 0) {
                            String msg = getResources().getString(R.string.alert_msg_basis_zero_sync_first);
                            Util.showAlertMessage(context, "", msg, 0);
                        } else {
                            String latitude = Util.getStringPreferences(PickupProposedActivity.this, Util.PREFS_SESSION_LAT, "0.0");
                            String longitude = Util.getStringPreferences(PickupProposedActivity.this, Util.PREFS_SESSION_LON, "0.0");
                            int distance = Util.CalculationByDistance(lat, lon, Double.parseDouble(latitude), Double.parseDouble(longitude));
                            double distancess = Util.calculateDistan(lat, lon, Double.parseDouble(latitude), Double.parseDouble(longitude));
                            Log.d("distance=>", String.valueOf(distance));
                            Toast.makeText(context, "lat-lon" + lat + lon + "Distance" + distance + distancess, Toast.LENGTH_LONG).show();
                            if (distance > 10 && userType.equals("B")) {
//                            if(distance>200 && userType.equals("B")){
                                checkRoundupBefore_Submit(lat, lon, address);
                            } else if (userType.equals("C")) {
                                checkRoundupBefore_Submit(lat, lon, address);
                            } else {
                                if (distancess > 10) {
                                    checkRoundupBefore_Submit(lat, lon, address);
                                } else {
                                    new AlertDialog.Builder(context)
                                            .setMessage("Not a customer location!")
                                            .setCancelable(false)
                                            .setPositiveButton("Location in Map", new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialogInterface, int i) {
                                                    dialogInterface.dismiss();
                                                    showGoogleMapsLocations(lat, lon);
                                                }
                                            })
                                            .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialogInterface, int i) {
                                                    dialogInterface.dismiss();
                                                    btnPickUpSubmit_new.setEnabled(true);
                                                    btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                                                }
                                            }).show();
                                }
                                // Util.showAlertMessage(PickupProposedActivity.this, "", "Not a customer location!\nBranch: "+latitude+","+ longitude+"\nCurrent: "+String.valueOf(lat)+","+String.valueOf(lon)+"\nDistance: "+distance, 0);
                                return;
                            }
                        }
                    }
                };

            } else {
                try {
                    Dialog dialog = GooglePlayServicesUtil.getErrorDialog(SERVICE_VERSION_UPDATE_REQUIRED, PickupProposedActivity.this, 0);
//                    dialog.setTitle("Please update Google Play Services!!");
                    dialog.show();
                    Util.showAlertMessage(this, "", "Please try again not get your location!", 0);
                } catch (Exception e) {
                    Util.showAlertMessage(this, "", "Please try again not get your location!", 0);
                }

            }
            pd.dismiss();

        } else {
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            Util.showAlertMessage(this, "", "Please check your internet", 0);

        }
    }

    public void checkRoundupBefore_Submit(double lat, double lon, String address) {
        if (cb_godown_bkg.isChecked()) {
            if (!checkCounterBkgFieldsMandatory()) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Godown BKG Fields is mandatory", 0);
                return;
            }
        }
        if (rgrpUpiNeft.getCheckedRadioButtonId() == R.id.UPI_Radio) {
            if (ext_Upi.getText().toString().equals("")) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please verify UPI NO", 0);
                ext_Upi.setEnabled(true);
            }
        }
        if (cft_compulsory.equalsIgnoreCase("Y") && cft_yes.isChecked()) {
            //Log.d("cft_LBHJsonData=>",cft_LBHJsonData.toString());
            if (!cft_yes.isChecked()) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "CFT is mandatory", 0);
                btnPickUpSubmit_new.setEnabled(true);
                btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                return;
            }
            if (cft_LBHJsonData.equals("")) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please enter CFT LBH", 0);
                btnPickUpSubmit_new.setEnabled(true);
                btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                return;
            }
            if (LBH_Total_pkts_val != Integer.parseInt(totpkt.getText().toString())) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please enter valid CFT Total PKTS!", 0);
                btnPickUpSubmit_new.setEnabled(true);
                btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                return;
            }
            if (spinGoods.getSelectedItem().toString().equals("Please select Goods Code")) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please elect Goods Code!", 0);
                btnPickUpSubmit_new.setEnabled(true);
                btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                return;
            }
        } else {
            /*if (cft_yesno_group.getCheckedRadioButtonId() == -1){
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please select CFT", 0);
                btnPickUpSubmit_new.setEnabled(true);
                btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                return;
            }*/
            if (cft_yes.isChecked()) {
                if (cft_LBHJsonData.equals("")) {
                    Util.showAlertMessage(PickupProposedActivity.this, "", "Please enter CFT LBH", 0);
                    btnPickUpSubmit_new.setEnabled(true);
                    btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                    return;
                }
                if (LBH_Total_pkts_val != Integer.parseInt(totpkt.getText().toString())) {
                    Util.showAlertMessage(PickupProposedActivity.this, "", "Please enter valid CFT Total PKTS!", 0);
                    btnPickUpSubmit_new.setEnabled(true);
                    btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                    return;
                }
            }

        }

        // check location update
        if (basis.getSelectedItem().equals("PAID") || basis.getSelectedItem().equals("FOD") || basis.getSelectedItem().equals("TBB") || basis.getSelectedItem().equals("BOD")) {
            try {
                if (Integer.parseInt(dayDiff) > Integer.parseInt(custLocationLocDays)) {
                    if (!getCustLocationUpdated(custcode.getText().toString().trim(), basis.getSelectedItem().toString())) {
                        btnPickUpSubmit_new.setEnabled(true);
                        btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                        return;
                    }
                }
            } catch (Exception e) {
                e.getMessage();
                return;
            }
        }

        // sHOW IF supplier name visible
        if (supplierName.getVisibility() == View.VISIBLE) {
            if (supplierName.getText().toString().length() <= 3) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Enter valid  supplier name", 0);
                supplierName.setText("");
                return;
            }
            if (supplierName.getText().toString().replaceAll(" ", "").isEmpty()) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please enter Supplier Name", 0);
                return;
            }

        }

        if (chargewt.getText().toString().length() == 0) {
            Util.showAlertMessage(PickupProposedActivity.this, "", "Charged WT cannot be left empty", 0);
            return;
        } else if (actwt.getText().toString().length() == 0) {
            Util.showAlertMessage(PickupProposedActivity.this, "", "Actual WT cannot be left empty", 0);
            return;
        }

        int frtBtnVisiblity = btnFrtOk.getVisibility();
        boolean isPaidOrFod = false;
        if (frtBtnVisiblity == View.VISIBLE) {
            isPaidOrFod = true;
        }

        // DIV CODE
        String division = (String) mDivCode.getSelectedItem();
        String divCode = "";
        if (!division.equals("Select Division")) {
            divCode = divCodeValue.get(divCodeName.indexOf(mDivCode.getSelectedItem().toString()));
        } else {
            Util.showAlertMessage(PickupProposedActivity.this, "", "Please select Division", 0);
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return;
        }

        // For International - COUNTRY, GATEWAY
        String country = "";
        String gateWay = "";
        if (llIntlCountryGateway.getVisibility() == View.VISIBLE) {
            country = (String) spnIntlCountry.getSelectedItem();
            if (country.equalsIgnoreCase(INTL_SELECT_COUNTRY)) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please select Country", 0);
                return;
            }
            gateWay = (String) spnIntlGateway.getSelectedItem();
            if (gateWay.equalsIgnoreCase(INTL_SELECT_GATEWAY)) {
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please select Gateway", 0);
                return;
            }
        }

        String countryCodeOrDlyBrn = getDlyBrnOrCountryCode(country);
        String gatewayCode = getGatewayCode(gateWay);

        // Check frtBtn visibility to make sure charges we are getting is either of PAID or FOD;
        // In case user changes basis to TBB/BOD after entering charges for PAID/ FOD;
        // we do not update values saved in @pickupChargesModel
        int visibility = btnFrtOk.getVisibility();
        boolean isFrtBtnVisible = false;
        if (visibility == View.VISIBLE) {
            isFrtBtnVisible = true;
        }

        if (isPaidOrFod) {
            if (!isPreviewViewed) {
                previewAllPickupDetails(null);
                return;
            }
        }


        String packingType = (String) spnPackingType.getSelectedItem();
        if (packingType.equalsIgnoreCase(SELECT_PACKING)) {
            Util.showAlertMessage(PickupProposedActivity.this, "", "Please select Packing Type", 0);
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return;
        }

        if (!isSoftSticker.equals("Y")) {
            if (simplifiedList.size() == 0) {
                if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                    Util.showAlertMessage(PickupProposedActivity.this, "", "Please upload invoice img ", 0);
                    if (!(strAttachment.equals("Invoice"))) {
                        Util.showAlertMessage(PickupProposedActivity.this, "", "Declaration is not allowed for MBG ", 0);
                    }
                }
                Util.showAlertMessage(PickupProposedActivity.this, "", "Please select labels", 0);
                btnPickUpSubmit_new.setEnabled(true);
                btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                return;
            }
        }


      /*  otherPageSubmit(countryCodeOrDlyBrn,lat, lon, address,divCode,
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFuelSurcharge() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getDktBasic() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFov() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getHandling() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFodServiceable() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getCodServiceable() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getOda() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getMisc() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getTdsAmount() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getSdc() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getNgt() : "",gatewayCode,
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getDacc() : "",packingType);
*/
        boolean finalIsFrtBtnVisible = isFrtBtnVisible;
        String finalDivCode = divCode;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!isFinishing()) {
                    new AlertDialog.Builder(PickupProposedActivity.this)
                            .setTitle("Pickup Submit")
                            .setMessage("Are You Sure to Submit?")
                            .setCancelable(false)
                            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int i) {
                                    dialog.dismiss();
                                    otherPageSubmit(countryCodeOrDlyBrn, lat, lon, address, finalDivCode,
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getSubPer() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getDktBasic() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getFov() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getHandling() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getFodServiceable() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getCodServiceable() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getOda() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getMisc() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getTdsAmount() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getSdc() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getNgt() : "", gatewayCode,
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getDacc() : "", packingType,
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getFreight() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getSubTotalWoFsc() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getSubTotal() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getGst() : "",
                                            pickupChargesModel == null ? "" : finalIsFrtBtnVisible ? pickupChargesModel.getGrandTotal() : ""
                                    );
                                    // btnPickUpSubmit_new.setEnabled(true);
                                    // btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                                }
                            })
                            .setNegativeButton("NO", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    btnPickUpSubmit_new.setEnabled(true);
                                    btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                                    dialogInterface.dismiss();
                                }
                            })
                            .show();
                }
            }
        });


       /* new AsyncTaskStickerDKT_Submit(PickupProposedActivity.this, lat, lon, address,
                cneeName.getText().toString(), invoiceDate.getText().toString(), isPaidOrFod,divCode,
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFuelSurcharge() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getDktBasic() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFov() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getHandling() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFodServiceable() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getCodServiceable() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getOda() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getMisc() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getTdsAmount() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getSdc() : "",
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getNgt() : "",
                gatewayCode,
                countryCodeOrDlyBrn,
                supplierName.getText().toString(),
                isDaccOrAuto(),
                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getDacc() : "",
                packingType,
                cneeGstinNo.getText().toString().trim(),
                cneeAddress
        ).execute();*/
    }


    /////------------ Submit Function------------////
    private void otherPageSubmit(String countryCodeOrDlyBrn, double latitude, double longitude, String mAddress, String divCode, String FUEL_CHG, String DKT_CHG, String FOV_CHG,
                                 String HAND_CHG, String FOD_CHG, String COD_CHG, String ODA_CHG, String MISC_CHG, String TDS_CHG, String SDC_CHG, String NGT_CHG,
                                 String gateway, String daccChg, String packingType, String frt, String subTotalFsc, String subTot, String gst, String grandTot) {

        String dwb_no = "", codamt = "0", from_ser, bacode, totalsticker, mobile_ba, inv = "";

        if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() == R.id.radio_invoice_single) {
            inv = singleInvoiceNo();
        } else {
            inv = mRequestArr == null ? "" : mRequestArr.toString();
        }
        if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
            dwb_no = "";
        } else {
            if (llDwbDivision.getVisibility() == View.VISIBLE) {
                //dwb_no = spnDocketNo.getSelectedItem().toString();
                dwb_no = atv_pckup_docketNo.getText().toString().trim();
            } else {
                dwb_no = barcodeedit.getText().toString();
            }
        }


        if (!isDaccSelected) {
            custType = handlerdata.getDwbNoShowFlag(custcode.getText().toString(), counterBkgFlag);
            if (llDwbDivision.getVisibility() == View.VISIBLE) {
                custType = "A";
            }
        }
        if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
            codcheck = "n";
            codamt = "0";
        } else {
            if (codcheck.equalsIgnoreCase("n")) {
                codamt = "0";
            } else {
                codamt = codcollect.getText().toString();
            }
        }

        if (isSoftSticker.equals("Y")) {
            from_ser = "";
        } else {
            from_ser = simplifiedList.get(0);

        }

        customSharedPreference = getSharedPreferences(BA_Login.MY_PREFS_NAME, MODE_PRIVATE);
        bacode = customSharedPreference.getString("pickupBA", "");

        if (isSoftSticker.equals("Y")) {
            totalsticker = "";
        } else {
            String totalSticker = simplifiedList.toString();
            totalsticker = totalSticker.substring(1, totalSticker.length() - 1);
        }

        mAddress = (mAddress == null) ? "NA" : mAddress;

        String imei = Util.getStringPreferences(PickupProposedActivity.this, Util.PREFS_IMEI, "");

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss", Locale.US);
        String datetime = sdf.format(new Date());

        mobile_ba = customSharedPreference.getString("pickupBA", "");
        String tbbFlag = handlerdata.getCustTbbFlag(custdetail, counterBkgFlag);



        /*--------------------------------Goods Description----------------------------------------*/

        String splitgood = spinGoods.getSelectedItem().toString();
        String[] parts = splitgood.split(">", 2);
        String selectedGoodsNumber = parts.length > 0 ? parts[0] : "";

        String othersGoods = "";

        if (spinGoods.getSelectedItem().toString().equals("27>OTHERS")) {

            othersGoods = otherRow.getText().toString();

        } else {
            othersGoods = "";
        }

        /*----------------------------------------End----------------------------------------------*/

        String chqdate = chequeDate.getText().toString();
        String chqbank = ext_Neft.getText().toString();
        String chqno = "";

        if (rgrpPaymentType.getCheckedRadioButtonId() == R.id.rbtn_payment_unpaid) {
            chqno = chequeEdt.getText().toString();
        } else {
            chqno = ext_Upi.getText().toString();
        }

        if (mDivCode.getSelectedItem().equals("ECom")) {
            counterBkgFlag = "E";
        } else if (flag_sundry != null && !"0".equals(flag_sundry)) {
            counterBkgFlag = "S";
        }

        if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {

            custType = "N";
            counterBkgFlag = "M";

        }

        String Modes = "";
        String Mode = spinnerMode.getSelectedItem().toString();

        if (Mode.toString().equals("Sur")) {
            Modes = "SC";
        } else if (Mode.toString().equals("Air")) {
            Modes = "AC";
        } else if (Mode.toString().equals("Rail")) {
            Modes = "RC";
        }


        Log.d("Mode=>", Mode.toString() + counterBkgFlag.toString() + " " + custType.toString());

        new AsyncTaskPickupStickerDKT_Submit(PickupProposedActivity.this, pickupBranch, custcode.getText().toString(),
                pincode.getText().toString(),
                countryCodeOrDlyBrn, basisCodeValue, totpkt.getText().toString(), actwt.getText().toString(),
                chargewt.getText().toString(), totfrt.getText().toString(),
                codcheck, codamt, "", strAttachment, ba_code_d, bacode, strDivisionCode, "", from_ser, totalsticker,
                cnee_mobile.getText().toString(),
                inv, mInvoiceValue.getText().toString(), mCnor.getText().toString(), imei, latitude, longitude, mAddress, datetime,
                mobile_ba, freight.getText().toString(),
                tbbFlag, isSoftSticker, cneeName.getText().toString(), invoiceDate.getText().toString(), custType.toString(), dwb_no,
                divCode, FUEL_CHG, DKT_CHG, FOV_CHG, HAND_CHG, FOD_CHG,
                COD_CHG, ODA_CHG, MISC_CHG, TDS_CHG, SDC_CHG, NGT_CHG, frt, subTotalFsc, subTot, gst, grandTot,
                paymentCashCheque, codDdCheque, gateway, supplierName.getText().toString(), custSignArr, isDaccOrAuto(),
                daccChg, packingType, cneeGstinNo.getText().toString().trim(), Cnee_Address.getText().toString(),
                counterBkgFlag, otpValue, cbGodown_dly_flag, select_cnor_id.getSelectedItem().toString(),
                chqdate, chqbank, chqno, Modes.toString(), ext_Upi.getText().toString(), eway.getText().toString(), "",
                selectedGoodsNumber.toString(), othersGoods,
                etxt_cnor_id_no.getText().toString().trim(), cnorIdPhoto, cnorPhoto,
                etxt_cnor_vehicle_no.getText().toString().trim(), cnorVehiclePhoto, openPkgPhoto,
                etxt_gfn_no.getText().toString().trim(), GFNPhoto, "", cft_LBHJsonData,
                pickupVehicleNo, pickupVehicleNoType, getSelectedPickupRefNo(), new StringArrayResponseAsync() {
            @Override
            public void onApiResult(String[] response) {
                String[] resultstickersubmit = response;
                try {
                    if (resultstickersubmit[0].equalsIgnoreCase("SUCCESS")) {
                        if (resultstickersubmit[3] != null) {
                            dwbNo = resultstickersubmit[3];
                        } else {
                            Toast.makeText(context, "DWB No. not found in server response", Toast.LENGTH_LONG).show();
                        }
                        if (isSoftSticker.equals("Y")) {
                            String[] stickers = resultstickersubmit[2].split(",");
                            eStickerNo = stickers[0];
                        }
                        afterSuccessGoBackPickUp_Summary_Report(dwbNo);

                    } else if (resultstickersubmit[0].equalsIgnoreCase("MSG")) {
                        btnPickUpSubmit_new.setEnabled(true);
                        btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                        if (resultstickersubmit[3] != null) {
                            dwbNo = resultstickersubmit[3];
                        } else {
                            Toast.makeText(context, "DWB No. not found in server response", Toast.LENGTH_LONG).show();
                        }
                        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                        alertDialogBuilder.setTitle("Message");
                        alertDialogBuilder
                                .setMessage(resultstickersubmit[1])
                                .setCancelable(false)
                                .setNegativeButton("OK",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog, int id) {
                                                dialog.dismiss();
                                                afterSuccessGoBackPickUp_Summary_Report(dwbNo);
                                            }
                                        });
                        AlertDialog alertDialog = alertDialogBuilder.create();
                        alertDialog.show();
                    } else {
                        btnPickUpSubmit_new.setEnabled(true);
                        btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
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
                    Util.showAlertMessage(context, "", e.getMessage(), 0);
                } catch (Exception e) {
                    Log.d(TAG, "onApiResult: " + e);
                    btnPickUpSubmit_new.setEnabled(true);
                    btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                    Util.showAlertMessage(context, "", e.getMessage(), 0);
                }
            }

        }).execute();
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

    private void showProgressDialog() {
        if (pDialog == null) {
            pDialog = new ProgressDialog(PickupProposedActivity.this);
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


    public class EwayData extends AsyncTask<String, Void, String> {

        private final String NAMESPACE = "http://tempuri.org/";
        private final String METHOD = MethodsConstants.METHOD_MULTI_EWAY_BILL_DATA; // replace with actual method name
        private ProgressDialog progressDialog;
        private final Context context;

        public EwayData(Context context) {
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressDialog = new ProgressDialog(context);
            progressDialog.setMessage("Loading details, please wait...");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        @Override
        protected String doInBackground(String... params) {
            String resultValue = "";

            try {
                SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);

                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                request.addProperty("EWBs", params[0]); // assuming the SOAP method takes a booking_id parameter
                envelope.dotNet = true;

                envelope.setOutputSoapObject(request);
                envelope.bodyOut = request;
                envelope.dotNet = true;
                envelope.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
                httpTransport.debug = true;

                httpTransport.call(NAMESPACE + METHOD, envelope);
                SoapObject result = (SoapObject) envelope.bodyIn;

                // Check if the result is a SoapObject
                if (result instanceof SoapObject) {
                    resultValue = result.getProperty(0).toString(); // extract the result value
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            return resultValue;
        }


        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            progressDialog.dismiss();

            if (result != null && !result.isEmpty()) {
                Log.d("DetailInfoTask", "Result: " + result); // Log the entire result

                try {
                    // Parse the JSON object
                    JSONObject jsonObject = new JSONObject(result);

                    // Extract values by their keys
                    String status = jsonObject.optString("STATUS", "");
                    String errMsg = jsonObject.optString("ERRMSG", "");
                    String cneeNameValue = jsonObject.optString("CNEE_NAME", "");
                    String cneeAddr = jsonObject.optString("CNEE_ADDR", "");
                    String cneePin = jsonObject.optString("CNEE_PIN", "");
                    String invoiceVal = jsonObject.optString("INVOICE_VAL", "");

                    // Log each value
                    Log.d("DetailInfoTask", "STATUS: " + status);
                    Log.d("DetailInfoTask", "ERRMSG: " + errMsg);
                    Log.d("DetailInfoTask", "CNEE_NAME: " + cneeNameValue);
                    Log.d("DetailInfoTask", "CNEE_ADDR: " + cneeAddr);
                    Log.d("DetailInfoTask", "CNEE_PIN: " + cneePin);
                    Log.d("DetailInfoTask", "INVOICE_VAL: " + invoiceVal);

                    // Set the values to the corresponding fields
                    cneeName.setText(cneeNameValue);
                    cneeName.setEnabled(false);
                    cneeName.setTextColor(Color.RED);
                    Cnee_Address.setText(cneeAddr);
                    Cnee_Address.setEnabled(false);
                    Cnee_Address.setTextColor(Color.RED);
                    pincode.setText(cneePin);
                    pincode.setTextColor(Color.BLACK);
                    pincode.setEnabled(false);
                    mInvoiceValue.setText(invoiceVal);
                    mInvoiceValue.setEnabled(false);
                    mInvoiceValue.setTextColor(Color.RED);
                    new PinCode().execute();

                } catch (Exception e) {
                    Log.e("DetailInfoTask", "JSON Parsing error: " + e.getMessage());
                }
            } else {
                Toast.makeText(context, "Failed to retrieve details", Toast.LENGTH_LONG).show();
            }
        }


    }

    public class AsyncTaskStickerDKT_Submit extends AsyncTask<String, String, ArrayList<String>> {

        String String_URL = Util.TestURL(PickupProposedActivity.this);
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_Docket_Entry_Submit_CFT_With_Vehicle;
        public Context context;
        String resultstickersubmit[];
        public ArrayList<String> values1;
        public String result = "", mAddress, cnee = "", invoiceDate = "", daccFlag, packType = "", Cnee_GSTIN = "", cneeAddress = "";
        private String mLatitude, mLongitude, pickupType, gateway, dlyBrnOrIntlCountryCode, supplierName;
        private boolean isPaidOrFod;
        private String pageNameRendom = "PickupInt_" + new UserRegistration_Page().getAlphaNumeric(4);
        // Extra PICKUP charges
        private String DIV_CODE, FUEL_CHG, DKT_CHG, FOV_CHG, HAND_CHG, FOD_CHG, COD_CHG, ODA_CHG, MISC_CHG, TDS_CHG, SDC_CHG, NGT_CHG, DACC_CHG;

        public AsyncTaskStickerDKT_Submit(Context context, double lat, double lon, String address,
                                          String cneeName, String invoiceDate, boolean isPaidOrFod,
                                          String DIV_CODE, String FUEL_CHG, String DKT_CHG,
                                          String FOV_CHG, String HAND_CHG, String FOD_CHG,
                                          String COD_CHG, String ODA_CHG, String MISC_CHG,
                                          String TDS_CHG, String SDC_CHG, String NGT_CHG,
                                          String gateway, String dlyBrnOrIntlCountryCode,
                                          String supplierName, String daccFlag, String daccChg,
                                          String packType, String Cnee_GSTIN, String cnee_Address) {
            this.context = context;
            this.mLatitude = String.valueOf(lat);
            this.mLongitude = String.valueOf(lon);
            this.mAddress = address;
            this.cnee = cneeName;
            this.invoiceDate = invoiceDate;
            this.isPaidOrFod = isPaidOrFod;
            this.DIV_CODE = DIV_CODE;
            this.FUEL_CHG = FUEL_CHG;
            this.DKT_CHG = DKT_CHG;
            this.FOV_CHG = FOV_CHG;
            this.HAND_CHG = HAND_CHG;
            this.FOD_CHG = FOD_CHG;
            this.COD_CHG = COD_CHG;
            this.ODA_CHG = ODA_CHG;
            this.MISC_CHG = MISC_CHG;
            this.TDS_CHG = TDS_CHG;
            this.SDC_CHG = SDC_CHG;
            this.NGT_CHG = NGT_CHG;
            this.gateway = gateway;
            this.dlyBrnOrIntlCountryCode = dlyBrnOrIntlCountryCode;
            this.supplierName = supplierName;
            this.daccFlag = daccFlag;
            this.DACC_CHG = daccChg;
            this.packType = packType;
            this.packType = packType;
            this.Cnee_GSTIN = Cnee_GSTIN;
            this.cneeAddress = cnee_Address;
            // FOR old and new pickup
            pickupType = Util.getStringPreferences(context, Util.PREFS_PICKUP_TYPE, "");
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // dialog = new ProgressDialog(context);
            if (!isFinishing()) {
                showProgressDialog();
            }
        }

        protected ArrayList<String> doInBackground(String... params) {
            SoapSerializationEnvelope envelop = null;
            try {
                envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                new MarshalBase64().register(envelop);
                PropertyInfo pi;
                String inv = "";
                if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() == R.id.radio_invoice_single) {
                    inv = singleInvoiceNo();
                } else {
                    inv = mRequestArr == null ? "" : mRequestArr.toString();
                }
                pi = new PropertyInfo();
//                String invoiceDtl = UploadProposedPickups.addInvoiceDetails(context, pi, request, barcodeedit.getText().toString());
                pi.setName("inv");
                pi.setValue(inv);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("image");
                pi.setValue(custSignArr);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("page_path");
                pi.setValue(pageNameRendom);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("DIV_CODE");
                pi.setValue(DIV_CODE);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("FUEL_CHG");
                pi.setValue(FUEL_CHG);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("DKT_CHG");
                pi.setValue(DKT_CHG);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("FOV_CHG");
                pi.setValue(FOV_CHG);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("HAND_CHG");
                pi.setValue(HAND_CHG);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("FOD_CHG");
                pi.setValue(FOD_CHG);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("COD_CHG");
                pi.setValue(COD_CHG);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("ODA_CHG");
                pi.setValue(ODA_CHG);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("MISC_CHG");
                pi.setValue(MISC_CHG);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("TDS_CHG");
                pi.setValue(TDS_CHG);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("SDC_CHG");
                pi.setValue(SDC_CHG);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("NGT_CHG");
                pi.setValue(NGT_CHG);
                pi.setType(String.class);
                request.addProperty(pi);

                // EXTRA PICKUP CHARGES - end

                pi = new PropertyInfo();
                pi.setName("supplierName");
                pi.setValue(supplierName);
                pi.setType(String.class);
                request.addProperty(pi);

                String dwb = "";
                if (llDwbDivision.getVisibility() == View.VISIBLE) {
                    //dwb = spnDocketNo.getSelectedItem().toString();
                    dwb = atv_pckup_docketNo.getText().toString().trim();
                } else {
                    dwb = barcodeedit.getText().toString();
                }
                if (pickupType.equals("NEW")) {
                    pi = new PropertyInfo();
                    pi.setName("dwb_no");
                    pi.setValue(dwb);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    if (!isDaccSelected) {
                        custType = handlerdata.getDwbNoShowFlag(custcode.getText().toString(), counterBkgFlag);
                        if (llDwbDivision.getVisibility() == View.VISIBLE) {
                            custType = "A";
                        }
                    }

                    pi = new PropertyInfo();
                    pi.setName("cust_type");
                    pi.setValue(custType);
                    pi.setType(String.class);
                    request.addProperty(pi);
                }

                pi = new PropertyInfo();
                pi.setName("packtype");
                pi.setValue(packType);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cnor_mob");
                pi.setValue(mCnor.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("inv_value");
                pi.setValue(mInvoiceValue.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);


                pi = new PropertyInfo();
                pi.setName("branch_code");
                pi.setValue(pickupBranch);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cust_code");
                pi.setValue(custcode.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

//                pi = new PropertyInfo();
//                pi.setName("docket_no");
//                Log.d(TAG, "doInBackground: docket_no: " + barcodeedit.getText().toString());
//                pi.setValue(barcodeedit.getText().toString());
//                pi.setType(String.class);
//                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("pincode");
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
                pi.setValue(dlyBrnOrIntlCountryCode);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("basis");
                pi.setValue(basisCodeValue);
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
                pi.setValue(codcheck.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("frtPayMode");
                pi.setValue(paymentCashCheque);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("codDdCheque");
                pi.setValue(codDdCheque);
                pi.setType(String.class);
                request.addProperty(pi);

                if (codcheck.equalsIgnoreCase("n")) {
                    pi = new PropertyInfo();
                    pi.setName("codamt");
                    pi.setValue("0");
                    pi.setType(String.class);
                    request.addProperty(pi);
                } else {
                    pi = new PropertyInfo();
                    pi.setName("codamt");
                    pi.setValue(codcollect.getText().toString());
                    pi.setType(String.class);
                    request.addProperty(pi);
                }

                pi = new PropertyInfo();
                pi.setName("permit");
                pi.setValue("");
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("attachment");
                pi.setValue(strAttachment);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("from_ser");

                // e-Sticker condition

                if (isSoftSticker.equals("Y")) {
                    pi.setValue("");
                } else {
                    pi.setValue(simplifiedList.get(0));
                }
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("aud_user");
                pi.setValue(ba_code_d.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("bacode");
                customSharedPreference = getSharedPreferences(BA_Login.MY_PREFS_NAME, MODE_PRIVATE);
                pi.setValue(customSharedPreference.getString("pickupBA", ""));
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("division_code");
                pi.setValue(strDivisionCode);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("goods_code");
                pi.setValue("");
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("soft_sticker");
                pi.setValue(isSoftSticker);
                pi.setType(String.class);
                request.addProperty(pi);

                try {
                    pi = new PropertyInfo();
                    pi.setName("totalsticker");
                    // e-Sticker condition
                    if (isSoftSticker.equals("Y")) {
                        pi.setValue("");
                    } else {
                        String totalSticker = simplifiedList.toString();
                        pi.setValue(totalSticker.substring(1, totalSticker.length() - 1));
                    }
                    pi.setType(String.class);
                } catch (Exception e) {
                    pi = new PropertyInfo();
                    pi.setName("totalsticker");
                    pi.setValue("");
                    pi.setType(String.class);
                }
                request.addProperty(pi);

                mAddress = (mAddress == null) ? "NA" : mAddress;

                String imei = Util.getStringPreferences(PickupProposedActivity.this, Util.PREFS_IMEI, "");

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

                String tbbFlag = handlerdata.getCustTbbFlag(custdetail, counterBkgFlag);
                pi = new PropertyInfo();
                pi.setName("tbb_flag");
                pi.setValue(tbbFlag);
                pi.setType(String.class);
                request.addProperty(pi);

                String cneeName = cnee;
                pi = new PropertyInfo();
                pi.setName("cnee_name");
                pi.setValue(cneeName);
                pi.setType(String.class);
                request.addProperty(pi);

                String invDate = invoiceDate;
                pi = new PropertyInfo();
                pi.setName("inv_date");
                pi.setValue(invDate);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("gateway");
                pi.setValue(gateway);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("DACC_FLAG");
                pi.setValue(daccFlag);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("DACC_CHG");
                pi.setValue(DACC_CHG);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cnee_gstin");
                pi.setValue(Cnee_GSTIN);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cnee_address");
                pi.setValue(cneeAddress);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("brn_exp");
                pi.setValue(counterBkgFlag);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cnor_otp");
                pi.setValue(otpValue);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("gdn_dly");
                pi.setValue(cbGodown_dly_flag);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cnor_id");
                pi.setValue(select_cnor_id.getSelectedItem());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cnor_id_no");
                pi.setValue(etxt_cnor_id_no.getText().toString().trim());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cnor_id_photo");
                pi.setValue(cnorIdPhoto);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cnor_photo");
                pi.setValue(cnorPhoto);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cnor_vehicle_no");
                pi.setValue(etxt_cnor_vehicle_no.getText().toString().trim());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cnor_veh_photo");
                pi.setValue(cnorVehiclePhoto);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("open_pkg_photo");
                pi.setValue(openPkgPhoto);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("gfn_no");
                pi.setValue(etxt_gfn_no.getText().toString().trim());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("gfn_photo");
                pi.setValue(GFNPhoto);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("dim");
                pi.setValue(cft_LBHJsonData);
                pi.setType(String.class);
                request.addProperty(pi);

//   ===========================================================================

               /* runOnUiThread(new Runnable() {
                    public void run() {
                        Toast.makeText(context,"request=>"+request.toString(),Toast.LENGTH_LONG).show();
                    }
                });
*/
                //Log.d("EResult ==========> ", "" + request.toString());
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request);
                HttpTransportSE httpTransport = new HttpTransportSE(String_URL, 6000000);
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    SoapObject resultSoap = (SoapObject) envelop.bodyIn;
                    resultstickersubmit = resultSoap.getProperty(0).toString().split("\\|");

                } catch (XmlPullParserException e) {
                    e.printStackTrace();
                }
            } catch (Exception e) {
                System.out.println("Error_message : " + e.getMessage());
                e.printStackTrace();
            }
            return values1;
        }

        protected void onPostExecute(ArrayList<String> result1) {
            super.onPostExecute(result1);
            if (PickupProposedActivity.this.isFinishing()) {
                return;
            }
            dismissProgressDialog();
            try {
                if (resultstickersubmit[0].equalsIgnoreCase("SUCCESS")) {
                    if (resultstickersubmit[3] != null) {
                        dwbNo = resultstickersubmit[3];
                    } else {
                        Toast.makeText(context, "DWB No. not found in server response", Toast.LENGTH_LONG).show();
                    }
                    if (isSoftSticker.equals("Y")) {
                        String[] stickers = resultstickersubmit[2].split(",");
                        eStickerNo = stickers[0];
                    }
                    afterSuccessGoBackPickUp_Summary_Report(dwbNo);

                } else if (resultstickersubmit[0].equalsIgnoreCase("MSG")) {
                    btnPickUpSubmit_new.setEnabled(true);
                    btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                    if (resultstickersubmit[3] != null) {
                        dwbNo = resultstickersubmit[3];
                    } else {
                        Toast.makeText(context, "DWB No. not found in server response", Toast.LENGTH_LONG).show();
                    }
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                    alertDialogBuilder.setTitle("Message");
                    alertDialogBuilder
                            .setMessage(resultstickersubmit[1])
                            .setCancelable(false)
                            .setNegativeButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            dialog.dismiss();
                                            afterSuccessGoBackPickUp_Summary_Report(dwbNo);
                                        }
                                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    alertDialog.show();
                } else {
                    btnPickUpSubmit_new.setEnabled(true);
                    btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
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
                btnPickUpSubmit_new.setEnabled(true);
                btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
                e.printStackTrace();
                Log.d(TAG, "onPostExecute: =================> " + e.getMessage());

            }
        }
    }

    private String singleInvoiceNo() {
        String singleInv = mSingleInvoiceNo.getText().toString();
        LinkedHashSet<String> set = new LinkedHashSet<>();
        set.add(singleInv);
        return prepareJsonArrayRequest(barcodeedit.getText().toString(), set).toString();
    }

    public void docketSubmitWithoutPrint(String docketNo) {
        // Delete from local DB
        //handler.deletePickUpDocket(barcodeedit.getText().toString());

        //handler.deletePickUpSubmit(barcodeedit.getText().toString());
        // EDIT @ Navdeep Singh
        // DELETE invoice Value
        //handler.deletePickupInvoice(barcodeedit.getText().toString());

        // Change v1.0.1.0
        if (isSoftSticker.equals("Y")) {
            String title = getResources().getString(R.string.alert_title_pickup_submit);
//            String msg = getResources().getString(R.string.alert_msg_pickup_submit);
            String msg = "Docket No. " + docketNo + " submitted Successfully. Do you want to Print BKG slip?";
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                    context);
            alertDialogBuilder.setTitle(title);
            alertDialogBuilder
                    .setMessage(msg)
                    .setCancelable(false)
                    .setNeutralButton("BKG Slip", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                            // Finish current Activity - WantToFinishActivity(flag) - true
                            // Directly open stickers to print!
                            new PickUp_Summary_Report.GetBkgSlipDetailsFromDbAsync(PickupProposedActivity.this, true).execute();
                        }
                    })
                    .setNegativeButton("E-STICKER", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();

                            // Finish current Activity - WantToFinishActivity(flag) - true
                            // Directly open stickers to print! 114003307983
                            new PrintDocketWiseListActivity.GetStickerFromDbAsync(PickupProposedActivity.this,
                                    docketNo, true).execute();

//                            new PrintDocketWiseListActivity.GetStickerFromDbAsync(PickupProposedActivity.this,
//                                    barcodeedit.getText().toString(), true).execute();
                        }
                    })
                    .setPositiveButton("EXIT",
                            new DialogInterface.OnClickListener() {
                                public void onClick(
                                        DialogInterface dialog, int id) {
                                    dialog.dismiss();
                                    refreshPickupForm();
                                }
                            });
            AlertDialog alertDialog = alertDialogBuilder.create();
            // show it
            alertDialog.show();
        } else {
            String title = getResources().getString(R.string.alert_title_pickup_submit);
            String msg = "Docket No. " + docketNo + " submitted Successfully. Do you want to Print BKG slip?";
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

                            new PickUp_Summary_Report.GetBkgSlipDetailsFromDbAsync(PickupProposedActivity.this, true).execute();
                        }
                    })
                    .setNegativeButton("NO",
                            new DialogInterface.OnClickListener() {
                                public void onClick(
                                        DialogInterface dialog, int id) {
                                    dialog.dismiss();
                                    refreshPickupForm();
                                }
                            });
            AlertDialog alertDialog = alertDialogBuilder.create();
            // show it
            alertDialog.show();
        }

    }

    public void afterSuccessGoBackPickUp_Summary_Report(String docketNo) {
        // Delete from local DB
        handler.deletePickUpDocket(docketNo);
        //handler.deletePickUpSubmit(docketNo);
        handler.deletePickupInvoice(docketNo);
        if (isSoftSticker.equals("Y")) {
            String title = getResources().getString(R.string.alert_title_pickup_submit);
            String msg = "Docket No. " + docketNo + " submitted Successfully. Do you want to Print?";
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
            alertDialogBuilder.setTitle(title);
            alertDialogBuilder
                    .setMessage(msg)
                    .setCancelable(false)
                    .setNeutralButton("Print", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                            //Intent intent = new Intent(PickupProposedActivity.this,PickUp_Summary_Report.class);
                            //startActivity(intent);
                            finish();
                        }
                    })
                    .setPositiveButton("EXIT", new DialogInterface.OnClickListener() {
                        public void onClick(
                                DialogInterface dialog, int id) {
                            dialog.dismiss();
                            refreshPickupForm();
                        }
                    });
            AlertDialog alertDialog = alertDialogBuilder.create();
            alertDialog.show();
        } else {
            String title = getResources().getString(R.string.alert_title_pickup_submit);
            String msg = "Docket No. " + docketNo + " submitted Successfully. Do you want to Print?";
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
                            //Intent intent = new Intent(PickupProposedActivity.this,PickUp_Summary_Report.class);
                            //startActivity(intent);
                            finish();
                        }
                    })
                    .setNegativeButton("NO", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.dismiss();
                            refreshPickupForm();
                        }
                    });
            AlertDialog alertDialog = alertDialogBuilder.create();
            alertDialog.show();
        }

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
                        Intent intent = new Intent(PickupProposedActivity.this, LivePrintBookingSlip.class);
                        intent.putExtra("brnch_cde", branch_name_d.toUpperCase());
                        intent.putExtra("docket_no", barcodeedit.getText().toString());
                        startActivity(intent);
                        // Finish current Activity
                        PickupProposedActivity.this.finish();
                    }
                })
                .setNegativeButton("NO",
                        new DialogInterface.OnClickListener() {
                            public void onClick(
                                    DialogInterface dialog, int id) {
                                dialog.dismiss();
                                Intent intent = new Intent(PickupProposedActivity.this, PickUp_Summary_Report.class);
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

    private void onDwbSelectListener() {
       /* spnDocketNo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // At first pos comes -- SELECT DWB --
                if (position > 0) {
                    String selectedDwb = spnDocketNo.getSelectedItem().toString();
                    String divCode = handler.getPickupDocket(selectedDwb);
                    String divName = handler.getDivisionCodeDocketNoWise(divCode);
                    mDwbDivType.setText(divName);

                } else {
                    mDwbDivType.setText("DIV");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });*/
        atv_pckup_docketNo.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
                if (position >= 0) {
                    String selectedDwb = atv_pckup_docketNo.getText().toString().trim();
                    String divCode = handler.getPickupDocket(selectedDwb);
                    String divName = handler.getDivisionCodeDocketNoWise(divCode);
                    mDwbDivType.setText(divName);
                } else {
                    mDwbDivType.setText("DIV");
                }
            }
        });


    }

    private void basisSpinnerItemSelectListener() {
        basis.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String selectedItem = parent.getItemAtPosition(position).toString();
                basisCodeValue = handler.getPickUpBasisCode(selectedItem);

                if (arrayBooking.get(position).equalsIgnoreCase("PAID")) {
                    if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                        llPaymentMode.setVisibility(View.GONE);
                    } else {
                        //change utr
                        llPaymentMode.setVisibility(View.GONE);
                    }
                } else {
                    llPaymentMode.setVisibility(View.GONE);
                }

                // On basis change; Hide preview button
                btnPreviewPickup.setVisibility(View.GONE);

                /**
                 * Hide freight help button initially
                 */
                freightHelp.setVisibility(View.GONE);
                // By Default cnor Mobile is optional
                mMsrCnorFlag = "N";
                // By Defaulr basis is empty
//                basisType = "";
                // Clear focus on basis change
                barcodeedit.clearFocus();


                if (arrayBooking.get(position).equalsIgnoreCase("TBB") || arrayBooking.get(position).equalsIgnoreCase("BOD")) {
                    freight.setText("50");
                    totfrt.setText("50");

                    // NOTE:: HIDE frtOk button in case of TBB/BOD
                    btnFrtOk.setVisibility(View.GONE);
                    upiLinearRadio.setVisibility(View.GONE);
                    // NTE:: HIDE btnPreviewPickup button in case of TBB/BOD
//                    btnPreviewPickup.setVisibility(View.GONE);
                    totfrt.setEnabled(true);
                } else if (arrayBooking.get(position).equalsIgnoreCase("PAID") || arrayBooking.get(position).equalsIgnoreCase("FOD")) {
                    totfrt.setText("");
                    upiLinearRadio.setVisibility(View.VISIBLE);
                    if (arrayDocketNo.size() == 1) {
                        totfrt.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_totalFRT));
                    }
                    // SHOW freight charges
                    // SHOW pickup preview
                    if (llIntlCountryGateway.getVisibility() != View.VISIBLE) {
                        showFrtChargesAndPickupPreview();
                        applyPickupRefTotalFreight();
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
                        System.out.println(keyFromTable + " Rahul " + hashbasis.get(keyFromTable));
                        //Log.e("HAS", hashbasis.get(keyFromTable) + "rahul"
                        //	+ rahulbasis);
                    }
                }

                /**
                 *  NOTE:: Below if condition Hide or Unhide freight help Button ..for MSR freight HELP !!
                 */
                if (Util.isNetworkAvailable(context)) {
                    if (strDivisionType.equals("21")) {
//                        if (arrayBooking.get(position).equalsIgnoreCase("PAID") || arrayBooking.get(position).equalsIgnoreCase("FOD")) {
//                        basisType = "PF";
                        String basisCode = String.valueOf(basis.getSelectedItemPosition());
                        if (Integer.parseInt(basisCode) > 0) {
                            new HideUnhideFrtHelpAsync(basisCodeValue).execute();
                        }
//                        }
                    }
                }

                if (!arrayBooking.get(position).equalsIgnoreCase("Select Basis")) {
                    getCustLocationUpdated(custcode.getText().toString().trim(), basis.getSelectedItem().toString());
                }

            }

            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void showFrtChargesAndPickupPreview() {
        // NOTE:: show frtOk button to enter additional charges; only in case of PAID/FOD
        btnFrtOk.setVisibility(View.VISIBLE);
        if (freight.getText().toString().isEmpty()) {
            btnFrtOk.setEnabled(false);
        } else {
            btnFrtOk.setEnabled(true);
        }
        totfrt.setEnabled(false);
    }

    private class HideUnhideFrtHelpAsync extends AsyncTask<Void, Void, String> {
        private String basisCode;
        String StringUrl = Util.TestURL(PickupProposedActivity.this);
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_CNOR_MOBILE_MSR_HELP;

        public HideUnhideFrtHelpAsync(String basisCode) {
            this.basisCode = basisCode;
        }

        @Override
        protected String doInBackground(Void... params) {
            String response = null;
            HashMap<String, String> param = new HashMap<>();
            param.put("Basis", basisCode);
            param.put("division", strDivisionType);

            try {
                CRMSoapCall soapCall = new CRMSoapCall();
                response = soapCall.SoapCallingSTR(StringUrl, METHOD, NAMESPACE, param);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return response;
        }

        @Override
        protected void onPostExecute(String response) {
            if (response != null) {
                try {
                    JSONObject jObj = new JSONObject(response);
                    String cnorFlag = jObj.getString("CNOR_MOB");      // Y,N
                    String msrFlag = jObj.getString("MSR_FLAG");      // Y,N
                    if (msrFlag.equals("Y")) {
//                        freightHelp.setVisibility(View.VISIBLE);
                    } else {
                        freightHelp.setVisibility(View.GONE);
                    }
                    // Set cnor flag Y,N.. IF Y cnor mobile compulsary
                    mMsrCnorFlag = cnorFlag;
                    if (mMsrCnorFlag.equals("N")) {
                        mCnor.setError(null);
                        mCnor.clearFocus();
                    }

                    if (barcodeedit.getText().toString().length() > 8 && mMsrCnorFlag.equals("Y")) {
                        mCnor.requestFocus();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
//            else {
//                Toast.makeText(context, "TEMPORARY ERROR", Toast.LENGTH_LONG).show();
//            }
            super.onPostExecute(response);
        }
    }

    /****************************     Radio Button Click Listener    **************************************/

    private void radioGrpInvoiceNoCheckedListener() {
        mRadioGrpInvoiceNo.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, @IdRes int checkedId) {
                String dwbNo = barcodeedit.getText().toString();
                int dwbNoLength = dwbNo.length();

                switch (checkedId) {
                    case R.id.radio_invoice_single:
//                        if (dwbNoLength == 9 || dwbNoLength == 12) {
                        mLayoutSingleInvoice.setVisibility(View.VISIBLE);
                        mSingleDwbNo.setText(dwbNo);
                        if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                            mbg_FLAG = "Y";
                        } else {
                            mbg_FLAG = "N";
                        }
//                        new CalculateFreight(PickupProposedActivity.this,
//                                divCodeValue.get(divCodeName.indexOf(mDivCode.getSelectedItem().toString())),
//                                dlybranch.getText().toString(),
//                                chargewt.getText().toString(),
//                                mTbbFlag,
//                                basisCodeValue,
//                                pincode.getText().toString(),
//                                totpkt.getText().toString(),
//                                mbg_FLAG).execute();
                        break;

                    case R.id.radio_invoice_multiple:
                        mLayoutSingleInvoice.setVisibility(View.GONE);
                        //Intent invoiceNo = new Intent(PickupNewActivity.this, PickupInvoiceNoHelperActivity.class);
                        if (mInitInvoice) {
                            Intent invoiceNo = new Intent(PickupProposedActivity.this, PickupProposedMultipleInvoiceActivity.class);
//                        if (dwbNoLength == 9 || dwbNoLength == 12) {
                            invoiceNo.putExtra("ba_name", ba_name_dt);
                            invoiceNo.putExtra("dwb_no", dwbNo);
                            //startActivity(invoiceNo);
                            startActivityForResult(invoiceNo, REQUEST_PICKUP_MULTIPLE_INVOICE);
                        }
//                        } else {
//                            Util.showAlertMessage(PickupProposedActivity.this, "Enter valid DWB No", "Please enter valid docket number and try again!", 0);
//                            mRadioGrpInvoiceNo.clearCheck();
//                        }
                        break;
                }
            }
        });
    }

    private void radioGrpPermitCheckedListener() {
        rgrpPermit.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {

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
                                    mInvoiceValue.setError("Enter Declared value");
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
                            mInvoiceValue.setError("Enter Declared value");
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
        cod.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {

            @SuppressWarnings("deprecation")
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.checkBox1_yes_pickup_101:
                        codcheck = "Y";
                        l1011.setVisibility(View.VISIBLE);
                        /**
                         *  NOTE:: Permit temporarily Gone.. Uncomment below to show
                         */
//                        l1012.setVisibility(View.VISIBLE);
                        l1012.setVisibility(View.GONE);
                        if (arrayDocketNo.size() == 0) {
                            codcollect.setText("");
                        }
                        llCodTypeDdCheque.setVisibility(View.VISIBLE);
                        break;

                    case R.id.checkBox2_no_pickup_102:
                        // Empty @codYoptionChangeListener value; user selected COD-N
                        codDdCheque = "";

                        codcheck = "N";
                        l1011.setVisibility(View.GONE);
                        l1011.setVisibility(View.GONE);
                        /**
                         *  NOTE:: Permit temporarily Gone.. Uncomment below to show
                         */
//                        l1012.setVisibility(View.VISIBLE);
                        l1012.setVisibility(View.GONE);
                        llCodTypeDdCheque.setVisibility(View.GONE);
                        break;
                }

            }
        });
    }

    private void codYoptionChangeListener() {
        rgrpCodDdCheque.setOnCheckedChangeListener((group, checkedId) -> {
            switch (checkedId) {
                case R.id.rbtn_dd:
                    codDdCheque = "DD";
                    break;

                case R.id.rbtn_cheque:
                    codDdCheque = "CQ";
                    break;

                default:
                    paymentCashCheque = "";
                    break;
            }
        });
    }

    private void paymentChangeListener() {
        rgrpPaymentType.setOnCheckedChangeListener((group, checkedId) -> {
            switch (checkedId) {
                case R.id.rbtn_payment_Bank:
                    paymentCashCheque = "CQ";
                    upiLinearRadio.setVisibility(View.VISIBLE);
//                    cheq.setVisibility(View.VISIBLE);
//                    cheqlinear.setVisibility(View.GONE);
                    break;

                case R.id.rbtn_payment_cash:
                    paymentCashCheque = "CA";
                    cheqlinear.setVisibility(View.GONE);
                    upiLinearRadio.setVisibility(View.GONE);
                    cheq.setVisibility(View.GONE);
                    break;

                case R.id.rbtn_payment_unpaid:
                    paymentCashCheque = "UTR";
                    upiLinearRadio.setVisibility(View.VISIBLE);
//                    cheq.setVisibility(View.VISIBLE);
//                    cheqlinear.setVisibility(View.GONE);
                    break;

                default:
                    paymentCashCheque = "";
                    cheqlinear.setVisibility(View.GONE);
                    break;
            }
        });
    }

    private void UPI_NEFT_ChangeListener() {
        rgrpUpiNeft.setOnCheckedChangeListener((group, checkedId) -> {
            switch (checkedId) {

                case R.id.Cash_neft:
                    paymentCashCheque = "C";
                    ext_Neft.setVisibility(View.GONE);
                    verfyUpiPayment.setVisibility(View.GONE);
                    ext_Upi.setVisibility(View.GONE);
                    break;

                case R.id.UPI_Radio:
                    paymentCashCheque = "CQ";
                    cheq.setVisibility(View.VISIBLE);
                    ext_Upi.setVisibility(View.VISIBLE);
//                    ext_Upi.setVisibility(View.VISIBLE);
                    verfyUpiPayment.setVisibility(View.VISIBLE);
                    ext_Neft.setVisibility(View.GONE);
//                    cheqlinear.setVisibility(View.GONE);
                    break;

                case R.id.Neft_radio:
                    paymentCashCheque = "U";
                    cheq.setVisibility(View.VISIBLE);
                    ext_Upi.setVisibility(View.GONE);
                    ext_Neft.setVisibility(View.VISIBLE);
                    verfyUpiPayment.setVisibility(View.GONE);
                    break;

                default:
                    cheqlinear.setVisibility(View.GONE);
                    break;
            }
        });
    }


    private void okButtonClickListener() {
        okcust.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                mRgpDaccOrAuto.check(R.id.radio_auto);
                onOkButtonClick();
            }
        });
    }

    private void onOkButtonClick() {
        try {
            String CustCodeGet = custcode.getText().toString();

            if (custcode.getText().toString().equals("")) {
                Util.showAlertMessage(context, "Alert", "Please enter valid customer code", 0);
                //Toast.makeText(context, "Please enter valid customer code", Toast.LENGTH_SHORT).show();
                custcode.requestFocus();
                custcode.setCursorVisible(true);
            } else {
                // SHOW docket no. Spinner list - If docketNo exist for selected custCode
                // First item in custDockets = -- SELECT DWB --
                showDocketsAllocatedForCust();

                barcodeedit.setEnabled(true);
                custdetail = custcode.getText().toString();

                // SHOW broker name field if SUPPL_SHOW flag = Y
                showSupplierIfFlagY(custdetail);
                showSupplierVisibleFlagY(custdetail);
                showMBGFlagY(custdetail);
                showSundryFlag(custdetail);

                boolean bol = custVOList.contains(custdetail);

                if (CustCodeGet.length() < 7) {
                    bol = false;
                    custcode.setError("Please Enter 7 digit Customer Code");
                    custcode.requestFocus();
                    custcode.setCursorVisible(true);
                    return;
                }

                if (bol == true) {
                    onCustCodeValid();
                } else {
                    if (cb_godown_bkg.isChecked()) {
                        custcode.setText("");
                        custcode.setError("Please Enter 7 digit Customer Code");
                        custcode.requestFocus();
                        custcode.setCursorVisible(true);
                        Util.showAlertMessage(context, "", "Customer code not valid!", 0);
                    } else {
                        // Check if Customer is valid from webservice
                        ProgressDialog pd = new ProgressDialog(context);
                        String msg = getResources().getString(R.string.api_loading);
                        pd.setMessage(msg);
                        pd.setCancelable(false);

                        String pickupBranch = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
                        if (Util.isNetworkAvailable(context)) {
                            new IsValidPickupCustAsync(context, pd, pickupBranch, custcode.getText().toString(), response -> {
                                if (response == null) {
                                    Util.showNoResponseFromServer(context);
                                } else {
                                    try {
                                        JSONArray jArr = new JSONArray(response);
                                        JSONObject jObj = jArr.getJSONObject(0);
                                        String flag = jObj.getString("FLAG");
                                        String custCode = jObj.getString("CUST_CODE");
                                        String custName = jObj.getString("CUST_NAME");
                                        String tbb = jObj.getString("TBB");
                                        String mobile = jObj.getString("MOBILE");
                                        String showDwbNo = jObj.getString("SHOW_DWB_NO");
                                        String suppShow = jObj.getString("SUPP_SHOW");
                                        String suppCftRate = jObj.getString("CFT_RATE");
                                        String suppCftCompulsory = jObj.getString("CFT_COMPULSORY");
                                        String suppCftDefaultRate = jObj.getString("CFT_DEFAULT_RATE");
                                        String custLocation = jObj.getString("CUST_LOCATION");
                                        String custContract_date = jObj.getString("CONTRACT_DATE");
                                        String location_locDay = jObj.getString("LOC_DAYS");
                                        String nationalCustFlag = jObj.getString("NATIONAL_FLAG");
                                        String name_editFlag = jObj.getString("NAME_EDIT");
                                        String mbg_bkgFlag = jObj.getString("MBG_BKG");
                                        String sndry_bkgFlag = jObj.getString("SUNDRY_CUST");


                                        if (flag.equals("ERROR")) {
                                            Util.showAlertMessage(context, "Alert", custCode, 0);
                                        } else {
                                            Log.d(TAG, "onClick: ============> " + response);
                                            // Customer Synced so that we don't have to Sync again
                                            addCustomerDetailToDb(custCode, flag, custName, tbb, mobile, showDwbNo, suppShow, suppCftRate, suppCftCompulsory, suppCftDefaultRate, custLocation, custContract_date, location_locDay,
                                                    nationalCustFlag, name_editFlag, mbg_bkgFlag, sndry_bkgFlag);
                                            onCustCodeValid();
                                        }
                                    } catch (Exception e) {
                                        Util.showAlertMessage(context, "Pickup_3788", e.getMessage(), 0);
                                    }
                                }
                            }).execute();
                        }
                    }

//                            String title = getResources().getString(R.string.alert_title_pickup_customer_code_ok);
//                            String msg = getResources().getString(R.string.alert_msg_pickup_customer_code_ok);
//                            Util.showAlertMessage(context, title, msg, 0);
//                            Log.e("CC", "False");
                }
                // new AsyncTaskCust(context).execute();
                // new AsyncTaskPickUpSumm(context).execute();
            }

        } catch (Exception e) {
            e.printStackTrace();
            e.getMessage();
        }
    }

    // new change
    private void addCustomerDetailToDb(String custCode, String flag, String custName, String tbb, String mobile,
                                       String showDwbNo, String suppShow, String suppCftRate, String suppCftCompulsory, String suppCftDefaultRate,
                                       String custLocation, String custContract_date, String location_locDay, String nationalCustFlag, String name_editFlag, String mbg_bkgFlag, String sundryFlag) {

        handlerdata.addCustCode(custCode, flag, tbb, custName.toUpperCase(), mobile, showDwbNo, suppShow, counterBkgFlag, "", suppCftRate, suppCftCompulsory, suppCftDefaultRate, custLocation
                , custContract_date, location_locDay, nationalCustFlag, name_editFlag, mbg_bkgFlag, sundryFlag);
    }

    private void onCustCodeValid() {
        String cnorMob = handlerdata.getCnorMobile(custdetail, counterBkgFlag);
        // Keep the phone from the selected pickup reference, if there is one
        mCnor.setText(pickupRefCnorPhone != null && !pickupRefCnorPhone.isEmpty() ? pickupRefCnorPhone : cnorMob);

        strCustFlag = handlerdata.getCustFlag(custdetail, counterBkgFlag);  // custdetail = custcode

        String custCftDetails = handlerdata.getCustCftRate(custdetail, counterBkgFlag);
        String[] custCftDeta = custCftDetails.split(":");
        cust_cft_rate = custCftDeta[0];
        cft_compulsory = custCftDeta[1];
        cust_cft_default_rate = custCftDeta[2];
        Log.d("cft=>", cust_cft_rate + ", " + cust_cft_default_rate + ", " + cft_compulsory);

        custcode.setTextColor(Color.DKGRAY);
        custcode.setCursorVisible(true);
        custcode.setEnabled(false);

        if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {

            cft_mbi.setVisibility(View.GONE);
            l1010.setVisibility(View.GONE);

        } else {
            l101.setVisibility(View.VISIBLE);

            cft_mbi.setVisibility(View.VISIBLE);
            l1010.setVisibility(View.VISIBLE);

        }
        //change dev 19-sep
        mPackingType.setVisibility(View.VISIBLE);
        ll_select_vehicle_no.setVisibility(View.VISIBLE);
        pickup_linear_eway.setVisibility(View.VISIBLE);
        totpkt.setVisibility(View.VISIBLE);
        basis.setVisibility(View.VISIBLE);
        l102.setVisibility(View.VISIBLE);
        l103.setVisibility(View.VISIBLE);
        l106.setVisibility(View.VISIBLE);
        l107.setVisibility(View.VISIBLE);
        mDivCode.setVisibility(View.VISIBLE);
        auto_mapping.setVisibility(View.VISIBLE);
        l108.setVisibility(View.VISIBLE);
        l109.setVisibility(View.VISIBLE);
        layoutFrt.setVisibility(View.VISIBLE);
        llDaccOrAuto.setVisibility(View.VISIBLE);
        layoutRisk.setVisibility(View.GONE);
        l1015_disc.setVisibility(View.VISIBLE);
        l1011.setVisibility(View.GONE);
        l1012.setVisibility(View.GONE);
        l1013.setVisibility(View.VISIBLE);

        layoutCnorMobile.setVisibility(View.VISIBLE);
        layoutInvoiceValue.setVisibility(View.VISIBLE);
        layoutInvoiceNumber.setVisibility(View.VISIBLE);

        // llEwayBill.setVisibility(View.VISIBLE);
        // etEwayBillDate.setVisibility(View.VISIBLE);
        llEwayBill.setVisibility(View.GONE);
        etEwayBillDate.setVisibility(View.GONE);
        // layoutDivCode.setVisibility(View.VISIBLE);
        int checkBasisNotZero = basis.getSelectedItemPosition() + 1;
        if (checkBasisNotZero == 0) {
            String msg = getResources().getString(R.string.alert_msg_basis_zero_sync_first);
            Util.showAlertMessage(context, "", msg, 0);
        }

        // If bypass customer - input DWB No. from user, else already HIDDEN nothing to do
        if (handlerdata.getDwbNoShowFlag(custcode.getText().toString(), counterBkgFlag).equals("Y")) {
            mDwbEntry.setVisibility(View.VISIBLE);
        } else {
            mDwbEntry.setVisibility(View.GONE);
        }

        if (userType.equalsIgnoreCase("C")) {
            if (cb_godown_bkg.isChecked()) {
                edit_cnor_otp.setVisibility(View.VISIBLE);
            }
        } else {
            edit_cnor_otp.setVisibility(View.GONE);
        }

        //cftCompulsoryYesOrNot();
    }

    private void labelButtonClickListener() {
        btnLabel.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

//                if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG){
//                    if(iv_cnor_id_img)
//                }

                if (supplierName.getVisibility() == View.VISIBLE) {
                    if (supplierName.getText().toString().isEmpty()) {
                        Util.showAlertMessage(context, "Alert", "Please enter Supplier Name", 0);
                        //Toast.makeText(context, "Please enter Supplier Name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (supplierName.getText().toString().length() <= 3) {
                        supplierName.setError("Enter valid  supplier name");
                        supplierName.setText("");
                        return;
                    }
                }

                String codAmnt = codcollect.getText().toString();
                if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() != -1 &&
                        invoiceDate.getText().toString().isEmpty()) {
                    Util.showAlertMessage(PickupProposedActivity.this, "Alert!", "Please select Invoice Date", 0);
//                    Toast.makeText(context, "Please select INV No", Toast.LENGTH_SHORT).show();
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
//                    totfrt.setError("Enter Tot. FRT.");
//                    totfrt.requestFocus();
//                    totfrt.setCursorVisible(true);
                    Toast.makeText(context, "Enter Total freight", Toast.LENGTH_SHORT).show();

                    //serial_y.setChecked(false);
                }
                /**
                 *  NOTE:: Permit is temporarily commmented to small form
                 */
/*                else if (permit_Y_N.toString().equalsIgnoreCase("")) {
                    Toast.makeText(context, "Please select Permit", Toast.LENGTH_SHORT).show();
                }
                else if (permit_Y_N.toString().equalsIgnoreCase("Y")) {
                    Intent i = new Intent(PickupNewActivity.this, Tab1.class);
                    i.putExtra("totpkt", totpkt.getText().toString());
                    startActivity(i);
                }*/
//                else if (codcheck.toString().equalsIgnoreCase("")) {
//                    Toast.makeText(context, "Please select COD", Toast.LENGTH_SHORT).show();
//                }
                /**
                 *  NOTE:: CNOR mobile is only compulsory with MSR flag = Y
                 */
                else if (mMsrCnorFlag.equalsIgnoreCase("Y") && mCnor.getText().toString().equalsIgnoreCase("")) {
                    mCnor.setError("Enter CNOR mobile");
                    mCnor.requestFocus();
                    mCnor.setCursorVisible(true);
                    //serial_y.setChecked(false);
//                } else if (cnee_mobile.getText().toString().equalsIgnoreCase("")) {
//                    cnee_mobile.setError("Enter CNEE mobile");
//                    cnee_mobile.requestFocus();
//                    cnee_mobile.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (mInvoiceValue.getText().toString().equalsIgnoreCase("")) {
                    mInvoiceValue.setError("Enter Declared value");
                    mInvoiceValue.requestFocus();
                    mInvoiceValue.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (codcheck.endsWith("Y") && (codAmnt.isEmpty() || codAmnt.equals("0"))) {
                    codcollect.setError("Enter COD Amount");
                } /*else if (basis.getSelectedItemPosition() == 0) {
                    Toast.makeText(context, "Please select Basis", Toast.LENGTH_SHORT).show();
                }*/
                /**
                 *  NOTE:: Goods Code is temporarily commmented to SMALL FORM.
                 */
/*                else if (goodscodespi.getSelectedItemPosition() == 0) {
                    Toast.makeText(context, "Please select Goods code", Toast.LENGTH_SHORT).show();
                }*/
                else if (spinnerAttachment.getSelectedItemPosition() == 0) {
                    Toast.makeText(context, "Please select Attachment", Toast.LENGTH_SHORT).show();
                } else {
                    if (llIntlCountryGateway.getVisibility() != View.VISIBLE) {
                        if (pincode.getText().toString().equalsIgnoreCase("")) {
                            pincode.setError("Enter PinCode");
                            pincode.requestFocus();
                            pincode.setCursorVisible(true);
                            return;
                        } else if (dlybranch.getText().toString().equalsIgnoreCase("")) {
                            dlybranch.setError("Enter Dly Branch");
                            dlybranch.requestFocus();
                            dlybranch.setCursorVisible(true);
                            return;
                        }
                    }

                    Intent i = new Intent(PickupProposedActivity.this, TabProposed.class);
                    String branch = Util.getStringPreferences(PickupProposedActivity.this, Util.PREFS_SESSION_BRANCH_CODE, "");
                    String baCode = Util.getStringPreferences(PickupProposedActivity.this, Util.PREFS_SESSION_BA_CODE, "");

                    i.putExtra("totpkt", totpkt.getText().toString());
                    i.putExtra("branchCode", branch);
                    i.putExtra("baCode", baCode);
                    i.putExtra("custCode", custcode.getText().toString());
                    i.putExtra("isSoftSticker", isSoftSticker);
                    startActivity(i);
                }
            }
        });
    }


    /****************************       Focus change listener      *************************************/

    private void barcodeFocusListener() {
        barcodeedit.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (mDwbEntry.getVisibility() == View.VISIBLE) {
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
                                Log.d(TAG, "onActivityResult: ===========> 2");
                                alertDialog.setMessage("DWB No is Not valid");
                                alertDialog.setIcon(R.drawable.alert);
                                alertDialog.setButton("OK",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog, int which) {
                                                barcodeedit.setText("");
                                                txtDocketType.setText("");
                                                barcodeedit.requestFocus();
                                                barcodeedit.setCursorVisible(true);
                                                dwtFlag = 0;
                                            }
                                        });
                                alertDialog.show();

                            } else {
                                strDivisionType = handler.getPickupDocket(barcodeedit.getText().toString());
                                String divType = handler.getDivisionCodeDocketNoWise(strDivisionType);
                                if (!divType.equals("N")) {
                                    txtDocketType.setText(divType);
                                }
                                /*if (strDivisionType.equalsIgnoreCase("21")) {
                                    txtDocketType.setText("SUR");
                                } else if (strDivisionType.equalsIgnoreCase("22")) {
                                    txtDocketType.setText("AIR");
                                } else if (strDivisionType.equalsIgnoreCase("25")) {
                                    txtDocketType.setText("GTA");
                                }*/
//                                else if (strDivisionType.equalsIgnoreCase("26")) {
//                                    txtDocketType.setText("INTL");
//                                }
                                // Make edittext non editable
                                Log.d(TAG, "barcodeedit: =============> 5 ");
                                barcodeedit.setEnabled(false);

                                /**
                                 *  NOTE:: Below if condition Hide or Unhide freight help Button ..for MSR freight HELP !!
                                 */
                                if (Util.isNetworkAvailable(context)) {
                                    if (strDivisionType.equals("21")) {
                                        /**
                                         *  Note:: MSR CHECK . Here PF = PAID or FOD
                                         */
//                                    if (basisType.equals("PF")) {
                                        String basisCode = String.valueOf(basis.getSelectedItemPosition());
                                        if (Integer.parseInt(basisCode) > 0) {
                                            new HideUnhideFrtHelpAsync(basisCodeValue).execute();
                                        }
//                                    }
                                    }
                                }
                            }
                        } else {
                            dwtFlag = 1;
                            AlertDialog alertDialog = new AlertDialog.Builder(
                                    context).create();
                            alertDialog.setTitle("Error!");
                            Log.d(TAG, "onActivityResult: ===========> 3");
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

            }
        });
    }

    private void onDocketNoChange() {
        barcodeedit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                mDivCode.setSelection(0);
            }
        });
    }

    private void consigneeMobileFocusListener() {
        cnee_mobile.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!(mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG)) {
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
            }
        });
    }

    private void cnorMobileFocusChangeListener() {
        mCnor.setOnFocusChangeListener(new View.OnFocusChangeListener() {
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
        pincode.setOnFocusChangeListener(new View.OnFocusChangeListener() {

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
        actwt.setOnFocusChangeListener(new View.OnFocusChangeListener() {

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
                            // if (strDivisionType.equalsIgnoreCase("25") && strCustFlag.equalsIgnoreCase("N") && intActWt < 3000) {
                            if (strDivisionType.equalsIgnoreCase("25") && strCustFlag.equalsIgnoreCase("N")) {

                                AlertDialog alertDialog = new AlertDialog.Builder(
                                        context).create();
                                alertDialog.setTitle("Error!");
                                //alertDialog.setMessage("Actual weight should be Greater than or equal 3000");
                                alertDialog.setMessage("Customer not allowed for GTA Booking!");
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
        chargewt.setOnFocusChangeListener(new View.OnFocusChangeListener() {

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
//        String selectedItem = basis.getSelectedItem().toString();
//        String tbbFlag = handlerdata.getCustTbbFlag(custdetail);
//        Log.d(TAG, "checkRoundUp: TBB:: " + tbbFlag);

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
        freight.setOnFocusChangeListener(new View.OnFocusChangeListener() {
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
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.dismiss();
                                        freight.setText("");
                                    }
                                });
                        alert.show();
                    }
                    if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                        /*btnLabel.setEnabled(true);
                        btnLabel.setTextColor(getResources().getColor(R.color.black));*/
                        Toast.makeText(context, "Please upload invoice img", Toast.LENGTH_SHORT).show();
                    } else {
                        btnLabel.setEnabled(true);
                        btnLabel.setTextColor(getResources().getColor(R.color.black));
                    }
                    // Enable Label Button
                   /* btnLabel.setEnabled(true);
                    btnLabel.setTextColor(getResources().getColor(R.color.black));*/
                }
            }
        });
    }

    private void totalFreightFocusListener() {
        totfrt.setOnFocusChangeListener(new View.OnFocusChangeListener() {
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
                   /* btnLabel.setEnabled(true);
                    btnLabel.setTextColor(getResources().getColor(R.color.black));*/
                    if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                        Toast.makeText(context, "Please Upload Invoice img", Toast.LENGTH_SHORT).show();
                    } else {
                        btnLabel.setEnabled(true);
                        btnLabel.setTextColor(getResources().getColor(R.color.black));
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void codCollectedFocusListener() {
        codcollect.setOnFocusChangeListener(new View.OnFocusChangeListener() {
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
        totpkt.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    String totalPkts = totpkt.getText().toString();
                    if (totalPkts.equalsIgnoreCase("0") || totalPkts.equals("")) {
                        String title = getResources().getString(R.string.alert_title_total_packets);
                        String msg = getResources().getString(R.string.alert_msg_total_packets);
                        Util.showAlertAndSetDefaultEtxt(PickupProposedActivity.this, totpkt, title, msg, 0);
                    }
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        dismissProgressDialog();
        super.onDestroy();
    }

    // Added Invoice Date and CNEE name -> Booking Slip changes
    private void initViews() {
        // Cust sign layout
        rlCustSign = findViewById(R.id.rl_cust_sign_capture);
        rlCustSign.setVisibility(View.GONE);
//        rlCustSign.setOnClickListener(v -> onSignCaptureClick());

        // Show supplier name for special cases
        supplierName = findViewById(R.id.etxt_supplier_name);
        supplierName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                String str = charSequence.toString();
                if (str.length() > 0 && str.length() <= 2) {
                    if (str.contains(" ")) {
                        supplierName.setError("Space is not allowed");
                        supplierName.setText("");
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

        supplierName.setVisibility(View.GONE);

        // Docket No. spinner - SHOW if docket exist for CustType of selected customer
        spnDocketNo = findViewById(R.id.spn_pckup_docketNo);
        mDwbDivType = findViewById(R.id.tv_pckup_docketDivision);
        llDwbDivision = findViewById(R.id.ll_pckup_docketNo);
        llDwbDivision.setVisibility(View.GONE);

        // International layouts
        llIntlCountryGateway = findViewById(R.id.ll_pckup_intl_country_gateway);
        llIntlCountryGateway.setVisibility(View.GONE);
        spnIntlCountry = findViewById(R.id.spn_pckup_intl_country);
        spnIntlGateway = findViewById(R.id.spn_pckup_intl_gateway);
        spnPackingType = findViewById(R.id.spn_packing_type);
        ll_consignee = findViewById(R.id.ll_consignee);
//        cheqlinear = findViewById(R.id.cheqlinear);
        upiLinearRadio = findViewById(R.id.ll_pay_NEFT_UPI);
        cheq = findViewById(R.id.cheq);

        rgrpCodDdCheque = findViewById(R.id.rgrp_cod_dd_cheque);
        rgrpPaymentType = findViewById(R.id.rgrp_payment_type);
        rgrpUpiNeft = findViewById(R.id.rgrp_upi_neft);

        llCodTypeDdCheque = findViewById(R.id.ll_cod_dd_checque);
        llPaymentMode = findViewById(R.id.ll_payment_mode);
        llCodTypeDdCheque.setVisibility(View.GONE);
        llPaymentMode.setVisibility(View.GONE);

        cneeName = findViewById(R.id.etxt_cnee_name);
        eway = findViewById(R.id.eway);
//        chequeEdt = findViewById(R.id.chequeEdt);
        ext_Upi = findViewById(R.id.Upi_ext);
        ext_Neft = findViewById(R.id.edt_neft);
        verfyUpiPayment = findViewById(R.id.btn_verify_payment);

        cneeGstinNo = findViewById(R.id.etxt_cnee_gstin_no);
        cneeGstinNo.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
        etxtCneeAddress = findViewById(R.id.etxt_cnee_address);
        Cnee_Address = findViewById(R.id.etxt_cnee_Add);
        invoiceDate = findViewById(R.id.etxt_invoice_date);
        chequeDate = findViewById(R.id.chequeDate);
        //invoiceDate.setOnClickListener(v -> selectInvoiceDate());

        chequeDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selectChequeDate();
            }
        });

        invoiceDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                selectInvoiceDate();


            }
        });

        btnFrtOk = findViewById(R.id.btn_pickup_frt_ok);
        btnFrtOk.setOnClickListener(v -> onFrtOkClick());
        btnFrtOk.setVisibility(View.GONE);

        btnPreviewPickup = findViewById(R.id.btn_preview_pickup);
        btnPreviewPickup.setVisibility(View.GONE);

        cb_godown_bkg = findViewById(R.id.cb_godown_bkg);
        cb_godown_bkg.setVisibility(View.GONE);
        cb_godown_dly = findViewById(R.id.cb_godown_dly);

        ll_godown_bkg_ui = findViewById(R.id.ll_godown_bkg_ui);
        ll_godown_bkg_ui.setVisibility(View.GONE);
        ll_otp_for_godown = findViewById(R.id.ll_otp_for_godown);
        ll_otp_for_godown.setVisibility(View.GONE);
        edit_cnor_otp = findViewById(R.id.edit_cnor_otp);
        etxt_gfn_no = findViewById(R.id.etxt_gfn_no);

        iv_cnor_id_img = findViewById(R.id.iv_cnor_id_img);
        iv_cnor_img = findViewById(R.id.iv_cnor_img);
        iv_cnor_vehicle_img = findViewById(R.id.iv_cnor_vehicle_img);
//        iv_cnor_pkg_img = findViewById(R.id.iv_cnor_pkg_img);
        iv_gfn_img = findViewById(R.id.iv_gfn_img);
        iv_invoice = findViewById(R.id.iv_invoice);

        select_cnor_id = findViewById(R.id.select_cnor_id);
        etxt_cnor_id_no = findViewById(R.id.etxt_cnor_id_no);
        etxt_cnor_vehicle_no = findViewById(R.id.etxt_cnor_vehicle_no);

        btn_otp_generate = findViewById(R.id.btn_otp_generate);
        btn_otp_resend = findViewById(R.id.btn_otp_resend);
        resend_otp_timer = findViewById(R.id.resend_otp_timer);
        atv_pckup_docketNo = findViewById(R.id.atv_pckup_docketNo);

    }

    private void onFrtOkClick() {
        if (Util.isNetworkAvailable(this)) {
            String frt = freight.getText().toString();

            String tbbFlag = handlerdata.getCustTbbFlag(custdetail, counterBkgFlag);
            String custCode = custcode.getText().toString();
            String basisSelected = (String) basis.getSelectedItem();

            // All Edittext's
            EditText[] et = {actwt, chargewt, mInvoiceValue};
            String[] msg = {"Actual Wt(Kg)", "Charge Wt(Kg)", "Invoice Value"};
            for (int i = 0; i < et.length; i++) {
                if (et[i].getText().toString().isEmpty()) {
                    //et[i].setError("Please enter " + msg[i]);
                    Util.showAlertMessage(context, "", "Please enter " + msg[i], 0);
                    et[i].requestFocus();
                    return;
                }
            }
            // Check only if not INTERNATIONAL
            if (llIntlCountryGateway.getVisibility() != View.VISIBLE) {
                EditText[] etPinDly = {pincode, dlybranch};
                String[] pinDly = {"Pincode", "DLY Station"};
                for (int i = 0; i < pinDly.length; i++) {
                    if (etPinDly[i].getText().toString().isEmpty()) {
                        // etPinDly[i].setError("Please enter " + msg[i]);
                        Util.showAlertMessage(context, "", "Please enter " + pinDly[i], 0);
                        etPinDly[i].requestFocus();
                        return;
                    }
                }
            }
            // BASIS
            if (basisSelected.equals("Select Basis")) {
                Util.showAlertMessage(context, "", "Please select Basis", 0);
                Toast.makeText(context, "Please select basis", Toast.LENGTH_SHORT).show();
                return;
            }

            // DIV CODE
            String divCode = getDivisionCode();
            if (divCode.isEmpty()) {
                Util.showAlertMessage(context, "", "Please select Divsion", 0);
                //Toast.makeText(context, "Please select Divsion", Toast.LENGTH_SHORT).show();
                return;
            }
            // ATTACHMENT
            String attachment = (String) spinnerAttachment.getSelectedItem();
            if (attachment.equalsIgnoreCase("Select")) {
                Util.showAlertMessage(context, "", "Please select Invoice", 0);
                //Toast.makeText(context, "Please select Attachment"+invoiceDate.getText().toString().trim(), Toast.LENGTH_SHORT).show();
                return;
            }

            if (invoiceDate.getText().toString().trim().equals("")) {

                Util.showAlertMessage(context, "", "Please select Invoice No. & Date.", 0);
                //Toast.makeText(context, "Please select basis", Toast.LENGTH_SHORT).show();
                return;
            }

            //biswas r

            if (mLayoutSingleInvoice.getVisibility() == View.VISIBLE) {
                if (mSingleInvoiceNo.getText().toString().trim().equals("")) {

                    Util.showAlertMessage(context, "", "Please Enter Invoice No.", 0);
                    //Toast.makeText(context, "Please select basis", Toast.LENGTH_SHORT).show();
                    mSingleInvoiceNo.requestFocus();
                    return;
                }

            }


            String pinCode = pincode.getText().toString();
            String fret = freight.getText().toString();
            String chgWt = chargewt.getText().toString();
            // COD check
            String codValue = "0";
            if (!codcheck.equalsIgnoreCase("n")) {
                codValue = codcollect.getText().toString();
            }

            String totPkt = totpkt.getText().toString();
            String declaredVal = mInvoiceValue.getText().toString();


            if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                MBG = "Y";
            }

            String Modes = "";
            String Mode = spinnerMode.getSelectedItem().toString();

            if (Mode.toString().equals("Sur")) {
                Modes = "SC";
            } else if (Mode.toString().equals("Air")) {
                Modes = "AC";
            } else if (Mode.toString().equals("Rail")) {
                Modes = "RC";
            }

            new FreightChargesAsync(this, tbbFlag, custCode, basisCodeValue, divCode, pinCode, fret, chgWt, codValue, totPkt, declaredVal, MBG, Modes, new DelegateStringResponse() {
                // new FreightChargesAsync(this, "N", "1487092", "1", "21", "122006", "1000","20", "0", "2", "123", new DelegateStringResponse() {
                @Override
                public void apiResponse(String response) {
                    parsePickupChargesJsonResponse(response, frt);
                }

                @Override
                public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) {
                }
            }).execute();
        } else {
            String title = getResources().getString(R.string.title_internet_connection);
            String msg = getResources().getString(R.string.check_internet_connection);
            Util.showAlertMessage(this, title, msg, 0);
        }
    }

    private void parsePickupChargesJsonResponse(String response, String frt) {
        try {
            String divCode = getDivisionCode();
            Log.d(TAG, "parsePickupChargesJsonResponse: ========> " + response);
            JSONObject jObj = new JSONObject(response);
            String flag = jObj.getString("FLAG");
            if (flag.equals("NOTOK")) {
                String msg = jObj.getString("FINAL");
                Util.showAlertMessage(this, "Alert", msg, 0);
                totfrt.setText("");
                freight.setText("");
            } else if (flag.equals("SUCCESS")) {
                String finalVal = jObj.getString("FINAL");
                JSONArray jArr = new JSONArray(finalVal);
                JSONObject resultObj = jArr.getJSONObject(0);
                String fuelCharge = resultObj.getString("FUEL_CHG");
                String dktChg = resultObj.getString("DKT_CHG");
                String fovChg = resultObj.getString("FOV_CHG");
                String handlingChg = resultObj.getString("HAND_CHG");
                String fodChg = resultObj.getString("FOD_CHG");
                String codChg = resultObj.getString("COD_CHG");
                String odaChg = resultObj.getString("ODA_CHG");
                String daccChg = resultObj.getString("DACC_CHG");
                String ngtChg = resultObj.getString("NGT_CHG");
                String sdcChg = resultObj.getString("SDC_CHG");
                String misChg = resultObj.getString("MISC_CHG");
                String taxPer = resultObj.getString("TAX_PER");
                String odaDiscount = resultObj.getString("ODA_DISCOUNT");
                flag_sundry = resultObj.getString("SUNDRY_FLAG");
                //String sub_total = resultObj.getString("SUB_TOTAL");

                // SHOW Charges to user
                Intent intent = new Intent(this, PickupChargesActivity.class);
                intent.putExtra("pincode", pincode.getText().toString().trim());
                intent.putExtra("cust_code", custcode.getText().toString().trim());
                intent.putExtra("charge_wt", chargewt.getText().toString().trim());
                intent.putExtra("tbbFlag", mTbbFlag);
                intent.putExtra("Div", divCode);
                intent.putExtra("Basis", basisCodeValue);
                intent.putExtra("MBG", MBG);
                intent.putExtra("totpkt", totpkt.getText().toString());
                intent.putExtra("sundryFlag", flag_sundry.toString());
                intent.putExtra(PickupChargesConstants.CHG_FREIGHT, frt);
                //intent.putExtra(PickupChargesConstants.CHG_FUEL_CHG_PERCENT, fuel_percnt);
                //intent.putExtra(PickupChargesConstants.CHG_SUB_FRT_TOTAL, sub_total);
                intent.putExtra(PickupChargesConstants.CHG_FUEL_CHG, fuelCharge);
                intent.putExtra(PickupChargesConstants.CHG_DKT_CHG, dktChg);
                intent.putExtra(PickupChargesConstants.CHG_FOV_CHG, fovChg);
                intent.putExtra(PickupChargesConstants.CHG_HANDLING_CHG, handlingChg);
                intent.putExtra(PickupChargesConstants.CHG_FOD_CHG, fodChg);
                intent.putExtra(PickupChargesConstants.CHG_COD_CHG, codChg);
                intent.putExtra(PickupChargesConstants.CHG_ODA_CHG, odaChg);
                intent.putExtra(PickupChargesConstants.CHG_MISC_CHG, misChg);
                intent.putExtra(PickupChargesConstants.CHG_TAX_PCT, taxPer);
                intent.putExtra(PickupChargesConstants.CHG_ODA_DISCOUNT, odaDiscount);
                intent.putExtra(PickupChargesConstants.CHG_NGT, ngtChg);
                intent.putExtra(PickupChargesConstants.CHG_SDC, sdcChg);
                intent.putExtra(PickupChargesConstants.CHG_DACC, daccChg);
                intent.putExtra(PickupChargesConstants.IS_SELECTED_DACC, isDaccSelected);
                intent.putExtra(PickupChargesConstants.CHG_BASIS, basis.getSelectedItem().toString().equals("PAID"));
                startActivityForResult(intent, PickupChargesActivity.REQ_PICKUP_CHARGES);
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void freightTextChangeListener() {
        freight.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    btnFrtOk.setEnabled(true);
                } else {
                    btnFrtOk.setEnabled(false);
                }

                totfrt.setText("");
                btnPreviewPickup.setVisibility(View.GONE);
                isPreviewViewed = false;
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void UpiChangeListener() {
        ext_Upi.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    private void selectInvoiceDate() {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() != -1) {
                invoiceCal.set(year, month, dayOfMonth);
                invoiceDate.setText(Util.getFormattedDate(invoiceCal.getTime()));
            } else {
                Util.showAlertMessage(this, "", "Please select INV No Single/Multiple", 0);
            }
        };
        DatePickerDialog dp = new DatePickerDialog(this,
                dateSetListener,
                invoiceCal.get(Calendar.YEAR),
                invoiceCal.get(Calendar.MONTH),
                invoiceCal.get(Calendar.DAY_OF_MONTH));
        dp.show();
    }

    private void selectChequeDate() {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() != -1) {
                invoiceCal.set(year, month, dayOfMonth);
                chequeDate.setText(Util.getFormattedDate(invoiceCal.getTime()));
            } else {
                Util.showAlertMessage(this, "", "Please select INV No Single/Multiple", 0);
            }
        };
        DatePickerDialog dp = new DatePickerDialog(this,
                dateSetListener,
                invoiceCal.get(Calendar.YEAR),
                invoiceCal.get(Calendar.MONTH),
                invoiceCal.get(Calendar.DAY_OF_MONTH));
        dp.show();
    }

    private String getDivisionCode() {
        String division = (String) mDivCode.getSelectedItem();
        String divCode = "";
        if (!division.equals("Select Division")) {
            divCode = divCodeValue.get(divCodeName.indexOf(mDivCode.getSelectedItem().toString()));
        }
        return divCode;
    }

    private String getPaymentType() {
        if (paymentCashCheque.equals("CQ")) return "Cheque";
        else if (paymentCashCheque.equals("CA")) return "Cash";
        else return "";
    }

    private String getInvoiceNo() {
        String invoiceNo = "";
        if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() == R.id.radio_invoice_single) {
            invoiceNo = mSingleInvoiceNo.getText().toString();
        } else if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() == R.id.radio_invoice_multiple) {
//            invoiceNo = mRequestArr.toString();
            for (int i = 0; i < mRequestArr.length(); i++) {
                try {
                    invoiceNo += mRequestArr.getJSONObject(i).getString("invoice") + ", ";
                } catch (JSONException e) {
                    Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
            }
        }
        return invoiceNo;
    }

    private boolean isFrtButtonVisible() {
        int visibility = btnFrtOk.getVisibility();
        boolean isFrtBtnVisible = false;
        if (visibility == View.VISIBLE) {
            isFrtBtnVisible = true;
        }
        return isFrtBtnVisible;
    }

    @Override
    public void onBackPressed() {
        Util.backButtonHandler(this);
    }


    private String getDlyBrnOrCountryCode(String country) {
        String countryCodeOrDlyBrn = "";
        if (llIntlCountryGateway.getVisibility() == View.VISIBLE) {
            // SET countryCode of selected Country
            ArrayList<GenericNameCode> countryLst = handler.getIntlCountryNames();
            for (int i = 0; i < countryLst.size(); i++) {
                if (countryLst.get(i).getName().equals(country))
                    countryCodeOrDlyBrn = countryLst.get(i).getCode();
            }
        } else {
            countryCodeOrDlyBrn = dlybranch.getText().toString();
        }
        return countryCodeOrDlyBrn;
    }

    private String getGatewayCode(String gateway) {
        String gatewayCode = "";
        // SET Gateway code of selected Gateway
        ArrayList<GenericNameCode> gatewayLst = handler.getIntlGateways();
        for (int i = 0; i < gatewayLst.size(); i++) {
            if (gatewayLst.get(i).getName().equals(gateway))
                gatewayCode = gatewayLst.get(i).getCode();
        }
        return gatewayCode;
    }

    private void showDocketsAllocatedForCust() {
        // NOTE:: Condition for showing only those Dockets allocated to Customer
        List<String> custDockets = handler.getCustwiseDockets(custcode.getText().toString());
        String dwbNoShowFlag = handlerdata.getDwbNoShowFlag(custcode.getText().toString(), counterBkgFlag);
        //Log.d("DWB No=>",custDockets.toString());
        if (custDockets.size() > 1 && !dwbNoShowFlag.equals("Y")) {
            llDwbDivision.setVisibility(View.VISIBLE);
            ///ArrayAdapter dwbAdapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, custDockets);
            //dwbAdapter.setDropDownViewResource(R.layout.spinner_item);
            //spnDocketNo.setAdapter(dwbAdapter);
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, custDockets);
            atv_pckup_docketNo.setThreshold(1);
            atv_pckup_docketNo.setAdapter(adapter);
        } else {
            llDwbDivision.setVisibility(View.GONE);
        }
    }

    private void showSupplierIfFlagY(String custCode) {
        String supplierFlag = handlerdata.getSupplierFlag(custCode, counterBkgFlag);
        if (supplierFlag.equals("Y")) {
            if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                supplierName.setVisibility(View.GONE);
            } else {
                supplierName.setVisibility(View.GONE);
            }
        } else {
            supplierName.setVisibility(View.GONE);
        }
    }


    private void showSupplierVisibleFlagY(String custCode) {
        String supplierVisible = handlerdata.getSupplierVisibleFlag(custCode);
        if (supplierVisible.equals("Y")) {
            supplierName.setVisibility(View.VISIBLE);
        } else {
            supplierName.setVisibility(View.GONE);
        }
    }


    private void showMBGFlagY(String custCode) {
        String mbg_bkg = handlerdata.getMBGBkgFlag(custCode);
        if (mbg_bkg.equals("Y")) {
            mbg.setVisibility(View.VISIBLE);
        } else {
            mbg.setVisibility(View.GONE);
        }
    }

    private void showSundryFlag(String custCode) {
        Sndry_bkg = handlerdata.getSundryBkgFlag(custCode);
        if (Sndry_bkg.equals("Y")) {
            arrayBooking = handler.getSundryBookings();
            basisAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, arrayBooking);
            basisAdapter.setDropDownViewResource(R.layout.spinner_item);
            basis.setAdapter(basisAdapter);
            setDivision(counterBkgFlag);
        } else if (Sndry_bkg.equals("E")) {
            setDivisionEcom(counterBkgFlag);
        } else if (Sndry_bkg.equals("G")) {
            setDivisionGta(counterBkgFlag);
        } else {
            arrayBooking = handler.getPickUpBooking();
            basisAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, arrayBooking);
            basisAdapter.setDropDownViewResource(R.layout.spinner_item);
            basis.setAdapter(basisAdapter);
            setDivision(counterBkgFlag);

        }
        // The adapter above is rebuilt after the customer lookup; keep basis on PAID
        applyPickupRefBasisPaid();
    }

    private void showEcomFlag(String custCode) {
        String Sndry_bkg = handlerdata.getSundryBkgFlag(custCode);
    }


    private void resetOnCustChange() {
        unlockPickupRefFields();
        custcode.setCursorVisible(true);
        custcode.setEnabled(true);
        custcode.setTextColor(Color.DKGRAY);
        l101.setVisibility(View.GONE);
        basis.setVisibility(View.GONE);
        l102.setVisibility(View.GONE);
        l103.setVisibility(View.GONE);
        l106.setVisibility(View.GONE);
        l107.setVisibility(View.GONE);
        cft_mbi.setVisibility(View.GONE);
        ll_select_vehicle_no.setVisibility(View.GONE);
        pickup_linear_eway.setVisibility(View.GONE);
        // llIntlCountryGateway.setVisibility(View.VISIBLE);
        mDivCode.setVisibility(View.GONE);
        auto_mapping.setVisibility(View.GONE);
        mPackingType.setVisibility(View.GONE);
        l108.setVisibility(View.GONE);
        l109.setVisibility(View.GONE);
        layoutFrt.setVisibility(View.GONE);
        l1010.setVisibility(View.GONE);
        l1015_disc.setVisibility(View.GONE);
        llDaccOrAuto.setVisibility(View.GONE);
        // NOTE:: Permit temporarily Gone.. Uncomment below to show
        // l1012.setVisibility(View.VISIBLE);
        l1013.setVisibility(View.GONE);
        layoutCnorMobile.setVisibility(View.GONE);
        layoutInvoiceValue.setVisibility(View.GONE);
        layoutInvoiceNumber.setVisibility(View.GONE);
        llDwbDivision.setVisibility(View.GONE);
        //spnDocketNo.setSelection(0);
        atv_pckup_docketNo.setText("");
        supplierName.setVisibility(View.GONE);
        supplierName.setText("");
        totfrt.setText("");
    }

    private String isDaccOrAuto() {
        String daccOrAutoFlag = "";
        if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.radio_auto) {
            daccOrAutoFlag = "";
        } else if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.radio_dacc) {
            daccOrAutoFlag = "DA";
        } else if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
            mDwbEntry.setVisibility(View.GONE);
            barcodeedit.setVisibility(View.GONE);
            barcodescann.setVisibility(View.GONE);
            lly_verfied_img.setVisibility(View.VISIBLE);
            l101.setVisibility(View.GONE);
            supplierName.setVisibility(View.GONE);
            cft_mbi.setVisibility(View.GONE);
            daccOrAutoFlag = "";
        }
        return daccOrAutoFlag;
    }

    // function to sort hashmap by values
    public static HashMap<String, String> sortByValue(HashMap<String, String> hm) {
        // Create a list from elements of HashMap
        List<Map.Entry<String, String>> list = new LinkedList<Map.Entry<String, String>>(hm.entrySet());
        // Sort the list
        Collections.sort(list, new Comparator<Map.Entry<String, String>>() {
            public int compare(Map.Entry<String, String> o1, Map.Entry<String, String> o2) {
                return (o1.getKey()).compareTo(o2.getKey());
            }
        });
        // put data from sorted list to hashmap
        HashMap<String, String> temp = new LinkedHashMap<String, String>();
        for (Map.Entry<String, String> aa : list) {
            temp.put(aa.getKey(), aa.getValue());
        }
        return temp;
    }

    @Override
    protected void onStart() {
        super.onStart();
        // check login date
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (Util.checkLoginSession(PickupProposedActivity.this)) {
                    return;
                }
            }
        }, 1000);
        Log.e("Start:", "Start flag");


    }

    private void GSTinNoFocusListener() {
        cneeGstinNo.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @SuppressWarnings("deprecation")
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    cneeAddress = "";
                    etxtCneeAddress.setText("");
                } else {
                    if (cneeGstinNo.length() >= 15) {
                        new GetCneeNameFromGSTIN_No().execute();
                    } else {
                        cneeGstinNo.setText("");
                        cneeGstinNo.setFocusable(true);
                    }
                }
            }
        });
    }

    class GetCneeNameFromGSTIN_No extends AsyncTask<Void, Void, Void> {
        String StringUrl = Util.TestURL(PickupProposedActivity.this);
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_GSTIN_Check;
        String Responce = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
        }

        @Override
        protected Void doInBackground(Void... params) {
            try {
                customSharedPreference = getSharedPreferences(BA_Login.MY_PREFS_NAME, MODE_PRIVATE);
                String branchCode = customSharedPreference.getString("pinCodeBranch", "");
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;

                PropertyInfo pi = new PropertyInfo();
                pi.setName("imei_no");
                pi.setValue(Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("sim_no");
                pi.setValue(Util.getStringPreferences(context, Util.PREFS_SIMID, ""));
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("bkg_brn");
                pi.setValue(Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("bkg_ba");
                pi.setValue(Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE_PICKUP, ""));
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("user_type");
                pi.setValue("B");
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("gstin");
                pi.setValue(cneeGstinNo.getText().toString().trim());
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
                    cneeName.setText(jsonObject.getString("NAME"));
                    cneeAddress = jsonObject.getString("ADDRESS");
                    etxtCneeAddress.setText(jsonObject.getString("ADDRESS"));
                } else {
                    Toast.makeText(PickupProposedActivity.this, message, Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void GodownBkgInCounterBkg() {
        cb_godown_bkg.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    counterBkgFlag = "Y";
                    ll_godown_bkg_ui.setVisibility(View.VISIBLE);
                    ll_otp_for_godown.setVisibility(View.VISIBLE);

                    custcode.setText("");
                    resetOnCustChange();

                    arrayBooking.clear();
                    basisAdapter.clear();
                    arrayBooking = handler.getPickUpBasisWithCondition("Y");
                    basisAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, arrayBooking);
                    basisAdapter.setDropDownViewResource(R.layout.spinner_item);
                    basis.setAdapter(basisAdapter);

                    setDivision(counterBkgFlag);
                } else {
                    counterBkgFlag = "N";
                    ll_godown_bkg_ui.setVisibility(View.GONE);


                    arrayBooking.clear();
                    basisAdapter.clear();
                    if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                        barcodeedit.setVisibility(View.GONE);
                        barcodescann.setVisibility(View.GONE);
                        arrayBooking = handler.getPickUpBookings();
                        basisAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, arrayBooking);
                        basisAdapter.setDropDownViewResource(R.layout.spinner_item);
                        basis.setAdapter(basisAdapter);
//                        ll_otp_for_godown.setVisibility(View.VISIBLE);
//                        edit_cnor_otp.setVisibility(View.VISIBLE);
                    } else {
                        arrayBooking = handler.getPickUpBooking();
                        basisAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, arrayBooking);
                        basisAdapter.setDropDownViewResource(R.layout.spinner_item);
                        basis.setAdapter(basisAdapter);
                        ll_otp_for_godown.setVisibility(View.GONE);
                        edit_cnor_otp.setText("");
                    }
                    custcode.setText("");
                    resetOnCustChange();
                    setDivision(counterBkgFlag);
                    cnorPhoto = null;
                    cnorVehiclePhoto = null;
                    GFNPhoto = null;
                }
            }
        });

//        iv_ver_img.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                String imgName = "023_verfiedimg";
//                attachFile(imgName,CAMERA_REQUEST_VER_IMG);
//            }
//        });

        iv_cnor_id_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String imgName = "123_cnoridimg";
                attachFile(imgName, CAMERA_REQUEST_ID_IMG);
            }
        });
        iv_cnor_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String imgName = "456_cnorimg";
                attachFile(imgName, CAMERA_REQUEST_IMG);
            }
        });
        iv_cnor_vehicle_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String imgName = "789_cnorvehicleimg";
                attachFile(imgName, CAMERA_REQUEST_VEHICLE_IMG);
            }
        });
//        iv_cnor_pkg_img.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                String imgName = "013_opnpkgimg";
//                attachFile(imgName,CAMERA_REQUEST_PKG_IMG);
//            }
//        });

        iv_invoice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String imgName = "015_opnpkgimg";
                attachFile(imgName, CAMERA_REQUEST_INV_IMG);
            }
        });

        iv_gfn_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String imgName = "012_cnorgfnimg";
                attachFile(imgName, CAMERA_REQUEST_GFN_IMG);
            }
        });
        btn_otp_generate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!isEmpty(mCnor.getText().toString())) {
                    edit_cnor_otp.requestFocus();
                    otpTimerForResend();
                    new OtpGenerateForCounterBkgSync(PickupProposedActivity.this, mCnor.getText().toString(), "", new StringResponseAsync() {
                        @Override
                        public void onApiResult(String result) {
                            if (result != null) {
                                try {
                                    JSONObject jObj = new JSONObject(result);
                                    jObj.getString("SUCCESS");
                                    if (jObj.getString("SUCCESS").equals("TRUE")) {
                                        otpValue = jObj.getString("MESSAGE");
                                    } else {
                                        //edit_cnor_otp.requestFocus();
                                        //otpTimerForResend();
                                        Util.customToastView(PickupProposedActivity.this, jObj.getString("MESSAGE"));
                                    }

                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                                Log.d("otpresponce=>", result.toString());
                            }
                        }
                    }).execute();
                } else {
                    Toast.makeText(PickupProposedActivity.this, "Please enter cnor mobile no.!", Toast.LENGTH_LONG).show();
                }
            }
        });
        edit_cnor_otp.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence.toString().length() > 4) {
                    if (!otpValue.equals(charSequence.toString())) {
                        edit_cnor_otp.setError("OTP not match!");
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        btn_otp_resend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!isEmpty(mCnor.getText().toString())) {
                    edit_cnor_otp.requestFocus();
                    otpTimerForResend();
                    new OtpGenerateForCounterBkgSync(PickupProposedActivity.this, mCnor.getText().toString(), "Y", new StringResponseAsync() {
                        @Override
                        public void onApiResult(String result) {
                            if (result != null) {
                                try {
                                    JSONObject jObj = new JSONObject(result);
                                    jObj.getString("SUCCESS");
                                    if (jObj.getString("SUCCESS").equals("TRUE")) {
                                        otpValue = jObj.getString("MESSAGE");
                                        //edit_cnor_otp.requestFocus();
                                        //  otpTimerForResend();
                                    } else {
                                        // edit_cnor_otp.requestFocus();
                                        //otpTimerForResend();
                                        Util.customToastView(PickupProposedActivity.this, jObj.getString("MESSAGE"));
                                    }

                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                                Log.d("otpresponce=>", result.toString());
                            }
                        }
                    }).execute();
                } else {
                    Toast.makeText(PickupProposedActivity.this, "Please enter cnor mobile no.!", Toast.LENGTH_LONG).show();
                }
            }
        });

        cb_godown_dly.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    cbGodown_dly_flag = "Y";
                } else {
                    cbGodown_dly_flag = "N";
                }
            }
        });

    }

    private void otpTimerForResend() {
        new CountDownTimer(30000, 1000) {
            public void onTick(long millisUntilFinished) {
                btn_otp_generate.setVisibility(View.GONE);
                btn_otp_resend.setVisibility(View.GONE);
                resend_otp_timer.setVisibility(View.VISIBLE);
                resend_otp_timer.setText("Resend OTP in " + millisUntilFinished / 1000);
                //here you can have your logic to set text to edittext
            }

            public void onFinish() {
                //resend_otp_timer.setText("done!");
                btn_otp_generate.setVisibility(View.GONE);
                btn_otp_resend.setVisibility(View.VISIBLE);
                resend_otp_timer.setVisibility(View.GONE);
            }
        }.start();
    }

    private void attachFile(String fileName, int request_code) {
        createImagePath(fileName);
        Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            String state = Environment.getExternalStorageState();
            if (Environment.MEDIA_MOUNTED.equals(state)) {
                if (Build.VERSION_CODES.M < Build.VERSION.SDK_INT) {
                    Delivery_Data_View_DWS accessMethod = new Delivery_Data_View_DWS();
                    damageImageUri = accessMethod.handleFileProviderUri(context, mFileTemp);
                } else {
                    damageImageUri = Uri.fromFile(mFileTemp);
                }
            }
            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, damageImageUri);
            startActivityForResult(cameraIntent, request_code);
        } catch (ActivityNotFoundException e) {
            Log.d("Tag", "cannot take picture", e);
        }
    }

    public void createImagePath(String file_name) {
        String state = Environment.getExternalStorageState();
        String TEMP_PHOTO_FILE_NAME = file_name + ".jpg";
        if (Environment.MEDIA_MOUNTED.equals(state)) {
            File folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/TCIXPS");
            if (!folder.exists()) {
                folder.mkdirs();
            }
            // Save the path as a string value
            String extStorageDirectory = folder.toString();
            mFileTemp = new File(extStorageDirectory, TEMP_PHOTO_FILE_NAME);
        } else {
            mFileTemp = new File(getFilesDir(), TEMP_PHOTO_FILE_NAME);
            Log.e("Capture", "capture");
        }
        Util.saveStringPreferences(this, "uri", mFileTemp.getPath());
    }

    private void startCropImage(int Request_code) {
        Intent intent = new Intent(this, CropImage.class);
        intent.putExtra(CropImage.IMAGE_PATH, Util.getStringPreferences(context, "uri", ""));
        intent.putExtra(CropImage.SCALE, true);
        intent.putExtra(CropImage.ASPECT_X, -3);
        intent.putExtra(CropImage.ASPECT_Y, -2);
        startActivityForResult(intent, Request_code);
    }

    private boolean checkCounterBkgFieldsMandatory() {
        /*if(isEmpty(edit_cnor_otp.getText().toString().trim())){
            Util.showAlertMessage(this,"","Please enter OTP",0);
            edit_cnor_otp.requestFocus();
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return false;
        }else*/
        if (select_cnor_id.getSelectedItem().equals("Select Cnor Id")) {
            Util.showAlertMessage(this, "", "Please select cnor id", 0);
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return false;
        } else if (isEmpty(etxt_cnor_id_no.getText().toString().trim())) {
            Util.showAlertMessage(this, "", "Please enter cnor id number", 0);
            etxt_cnor_id_no.requestFocus();
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return false;
        } else if (isEmpty(etxt_cnor_vehicle_no.getText().toString().trim())) {
            Util.showAlertMessage(this, "", "Please enter cnor vehicle number", 0);
            etxt_cnor_vehicle_no.requestFocus();
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return false;
        } else if (isEmpty(etxt_gfn_no.getText().toString().trim())) {
            Util.showAlertMessage(this, "", "Please enter GFN number", 0);
            etxt_gfn_no.requestFocus();
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return false;
        } else if (cnorIdPhoto == null || cnorIdPhoto.equals("null")) {
            Util.showAlertMessage(this, "", "Please select Cnor id photo", 0);
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return false;
        }/*else if(cnorPhoto == null ||  cnorPhoto.equals("null")){
            Util.showAlertMessage(this,"","Please select Cnor photo",0);
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return false;
        }*/ else if (cnorVehiclePhoto == null || cnorVehiclePhoto.equals("null")) {
            Util.showAlertMessage(this, "", "Please select Cnor vehicle photo", 0);
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return false;
        }/*else if(openPkgPhoto == null ||  openPkgPhoto.equals("null")){
            Util.showAlertMessage(this,"","Please select Cnor vehicle photo",0);
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return false;
        }*/ else if (GFNPhoto == null || GFNPhoto.equals("null")) {
            Util.showAlertMessage(this, "", "Please select GFN photo", 0);
            btnPickUpSubmit_new.setEnabled(true);
            btnPickUpSubmit_new.setTextColor(getResources().getColor(R.color.black));
            return false;
        }
        return true;
    }

    private void displayPktWiseLbhDialogSheet(String division, String total_pkts, String actualWt, String cft_rate, String cft_default_rate) {
        double cftRate_air = 0, cftRate_surface = 0, cftRate_def_air = 0, cftRate_def_surface = 0;
        final Dialog dialog = new Dialog(PickupProposedActivity.this);
        dialog.setCancelable(false);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.cft_pickup_bottom_sheet_layout);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        parentLinearLayout = (LinearLayout) dialog.findViewById(R.id.parent_linear_layout);
        ImageButton close_dialog = dialog.findViewById(R.id.close_dialog);
        Button submit_LBH_button = dialog.findViewById(R.id.submit_LBH_button);

        TextView showData = dialog.findViewById(R.id.showData);
        EditText L_edit_static = dialog.findViewById(R.id.L_edit_static);
        EditText B_edit_static = dialog.findViewById(R.id.B_edit_static);
        EditText H_edit_static = dialog.findViewById(R.id.H_edit_static);
        EditText no_of_pkts_edit_static = dialog.findViewById(R.id.no_of_pkts_edit_static);


        String[] cftRate_val = cft_rate.split(",");
        for (int i = 0; i < cftRate_val.length; i++) {
            String[] cftRate_array = cftRate_val[i].split("-");
            if (cftRate_array[0].equalsIgnoreCase("SURFACE")) {
                cftRate_surface = Double.parseDouble(cftRate_array[1]);
            } else if (cftRate_array[0].equalsIgnoreCase("AIR")) {
                cftRate_air = Double.parseDouble(cftRate_array[1]);
            }
        }
        String[] cftRate_def_val = cft_default_rate.split(",");
        for (int i = 0; i < cftRate_def_val.length; i++) {
            String[] cftRate_def_array = cftRate_def_val[i].split("-");
            if (cftRate_def_array[0].equalsIgnoreCase("SURFACE")) {
                cftRate_def_surface = Double.parseDouble(cftRate_def_array[1]);
            } else if (cftRate_def_array[0].equalsIgnoreCase("AIR")) {
                cftRate_def_air = Double.parseDouble(cftRate_def_array[1]);
            }
        }
        //Log.d("valData=>", String.valueOf(cftRate_surface)+","+String.valueOf(cftRate_air));

        double finalCftRate_surface = cftRate_surface;
        double finalCftRate_air = cftRate_air;
        double finalCftRate_default_surface = cftRate_def_surface;
        double finalCftRate_default_air = cftRate_def_air;


        close_dialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                // cft_yes.setChecked(false);
            }
        });


        submit_LBH_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!isEmpty(L_edit_static.getText().toString().trim()) && !isEmpty(B_edit_static.getText().toString().trim()) && !isEmpty(H_edit_static.getText().toString().trim())
                        && !isEmpty(no_of_pkts_edit_static.getText().toString().trim())) {
                    ArrayList<Double> list_L = new ArrayList<Double>();
                    ArrayList<Double> list_B = new ArrayList<Double>();
                    ArrayList<Double> list_H = new ArrayList<Double>();
                    ArrayList<Double> list_pkts = new ArrayList<Double>();

                    Double calculateCFT = 0.00;

                    int size = parentLinearLayout.getChildCount();
                    list_L.add(Double.valueOf(L_edit_static.getText().toString()));
                    list_B.add(Double.valueOf(B_edit_static.getText().toString()));
                    list_H.add(Double.valueOf(H_edit_static.getText().toString()));
                    list_pkts.add(Double.valueOf(no_of_pkts_edit_static.getText().toString()));
                    for (int i = 1; i < size - 1; i++) {
                        View view1 = parentLinearLayout.getChildAt(i);
                        EditText L_edit = view1.findViewById(R.id.L_edit);
                        EditText B_edit = view1.findViewById(R.id.B_edit);
                        EditText H_edit = view1.findViewById(R.id.H_edit);
                        EditText no_of_pkts_edit = view1.findViewById(R.id.no_of_pkts_edit);
                        if (!isEmpty(L_edit.getText().toString()) && !isEmpty(B_edit.getText().toString()) && !isEmpty(H_edit.getText().toString()) && !isEmpty(no_of_pkts_edit.getText().toString())) {
                            list_L.add(Double.valueOf(L_edit.getText().toString()));
                            list_B.add(Double.valueOf(B_edit.getText().toString()));
                            list_H.add(Double.valueOf(H_edit.getText().toString()));
                            list_pkts.add(Double.valueOf(no_of_pkts_edit.getText().toString()));
                        } else {
                            Util.showAlertMessage(context, "", "All fields are mandatory!", 0);
                            return;
                        }
                    }

                    for (int i = 0; i < list_L.size(); i++) {
                        calculateCFT = Double.parseDouble(String.format("%.2f", calculateCFT + ((list_L.get(i) * list_B.get(i) * list_H.get(i) * list_pkts.get(i)) / 1728)));
                    }
                    int chargeWt_val = 0;
                    if (division.equalsIgnoreCase("SUR") || division.equalsIgnoreCase("RAIL") || division.equalsIgnoreCase("GTA")) {
                        if (finalCftRate_surface != 0.0 || finalCftRate_surface != 0) {
                            chargeWt_val = (int) Math.ceil(calculateCFT * finalCftRate_surface);
                        } else {
                            chargeWt_val = (int) Math.ceil(calculateCFT * finalCftRate_default_surface);
                        }
                    } else {
                        if (finalCftRate_air != 0.0 || finalCftRate_air != 0) {
                            chargeWt_val = (int) Math.ceil(calculateCFT * finalCftRate_air);
                        } else {
                            chargeWt_val = (int) Math.ceil(calculateCFT * finalCftRate_default_air);
                        }
                    }


                    //Log.d("val=>", String.valueOf(calculateCFT)+","+String.valueOf(chargeWt_val));

                    ///////// calculate total pkts  //////
                    LBH_Total_pkts_val = 0;
                    for (int j = 0; j < list_pkts.size(); j++) {
                        LBH_Total_pkts_val += list_pkts.get(j);
                    }
                    //Log.d("data=>", String.valueOf(pkts_val));

                    //showData.setText(list_L.toString() +"\n"+ list_B.toString()+"\n"+list_H.toString() +"\n"+list_pkts.toString()+"\nTotal pkts=>"+String.valueOf(val)+"\ncalculateCFT and chargeWt=>"+String.valueOf(calculateCFT)+","+String.valueOf(chargeWt_val));
                    //showData.setText("Your charge weight:"+String.valueOf(chargeWt_val));

                    if (LBH_Total_pkts_val == Integer.parseInt(total_pkts)) {
                        showData.setVisibility(View.GONE);
                        if (chargeWt_val <= Integer.parseInt(actualWt)) {
                            chargewt.setText(String.valueOf(actualWt));
                            chargewt.setFocusable(false);
                            //cft_yes.setChecked(true);
                            dialog.dismiss();
                        } else {
                            chargewt.setText(String.valueOf(chargeWt_val));
                            chargewt.setFocusable(false);
                            //cft_yes.setChecked(true);
                            dialog.dismiss();
                        }
                        LBHJsonData(list_L, list_B, list_H, list_pkts);
                    } else {
                        showData.setVisibility(View.VISIBLE);
                        showData.setText("Please enter valid total pkts!");
                        showData.setTextColor(getResources().getColor(R.color.red));
                        //Util.customToastView(PickupProposedActivity.this,"Please enter valid total pkts!");
                    }

                } else {
                    Util.customToastView(PickupProposedActivity.this, "All fields are mandatory!");
                }

            }
        });

        dialog.show();
    }

    public void onAddMoreField(View view) {
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        final View rowView = inflater.inflate(R.layout.cft_pickup_add_more_layout, null);
        // Add the new row before the add field button.
        parentLinearLayout.addView(rowView, parentLinearLayout.getChildCount() - 1);

    }

    public void onDeleteItem(View view) {
        parentLinearLayout.removeView((View) view.getParent());
    }

    private void LBHJsonData(ArrayList<Double> list_L, ArrayList<Double> list_B, ArrayList<Double> list_H, ArrayList<Double> list_pkts) {
        JSONArray jArr = new JSONArray();
        for (int i = 0; i < list_L.size(); i++) {
            JSONObject jObj = new JSONObject();
            try {
                jObj.put("length", String.valueOf(list_L.get(i).intValue()));
                jObj.put("breadth", String.valueOf(list_B.get(i).intValue()));
                jObj.put("height", String.valueOf(list_H.get(i).intValue()));
                jObj.put("tot_pkgs", String.valueOf(list_pkts.get(i).intValue()));
                jArr.put(jObj);

            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
            //Log.d("datajObj=>", jObj.toString());
        }
        //Log.d("datajArr=>", jArr.toString());
        cft_LBHJsonData = jArr.toString();
        //Log.d("cft_LBHJsonData=>", cft_LBHJsonData);
        //return jArr;
    }

    private void setPickupVehicleNo() {
        ArrayList<String> vehicleNoList = new ArrayList<>();
        new GetPickupVehicleNoAsync(context, new StringResponseAsync() {
            @Override
            public void onApiResult(String result) {
                try {
                    // Log.d("result=>",result.toString());
                    JSONObject object = new JSONObject(result);
                    String Status = object.getString("vehicle");
                    String finalVal = object.getString("vehicle");
                    vehicleNoList.add("Select Pickup Vehicle");
                    if (!Status.equals("No Data Found")) {
                        JSONArray jArr = new JSONArray(finalVal);
                        for (int i = 0; i < jArr.length(); i++) {
                            JSONObject resultObj = jArr.getJSONObject(i);
                            vehicleNoList.add(resultObj.getString("VechileNo"));
                        }
                    }
                    //Log.d("VechileNo=>",vehicleNoList.toString());
                    vehicleNoList.add("OWN Vehicle");
                    vehicleNoList.add("Market Vehicle");
                    ArrayAdapter vehicleNoAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, vehicleNoList);
                    vehicleNoAdapter.setDropDownViewResource(R.layout.spinner_item);
                    pick_up_spinner_vehicleNo.setAdapter(vehicleNoAdapter);
                } catch (Exception e) {
                    Toast.makeText(context, "Plase try again server not respond!", Toast.LENGTH_LONG).show();
                }
            }
        }).execute();

    }

    private void vehicle_select_own_market_spinner() {
        pick_up_spinner_vehicleNo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                String selectedItem = adapterView.getItemAtPosition(i).toString();
                if (selectedItem.equals("OWN Vehicle")) {
                    til_vehicle_no.setVisibility(View.VISIBLE);
                    pickupVehicleNoType = "O";
                } else if (selectedItem.equals("Market Vehicle")) {
                    til_vehicle_no.setVisibility(View.VISIBLE);
                    pickupVehicleNoType = "M";
                } else {
                    til_vehicle_no.setVisibility(View.GONE);
                    etxt_pickup_vehicle_no.setText("");
                    pickupVehicleNoType = "";
                    pickupVehicleNo = selectedItem;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        etxt_pickup_vehicle_no.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence.toString().length() > 5) {
                    if (!isValidVehicleNumber(charSequence.toString())) {
                        etxt_pickup_vehicle_no.setError("Please Enter Valid No");
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    private boolean isValidVehicleNumber(String number) {
        String pattern = "^[A-Z]{2}[0-9]{2}[A-Z]{1,3}[0-9]{4}$";
        if (number.matches(pattern)) {
            return true;
        } else {
            return false;
        }
    }


    private void Goods_Desc() {

        spinGoods.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                String selectGood = adapterView.getItemAtPosition(i).toString();
                if (selectGood.equals("27>OTHERS")) {
                    otherRow.setVisibility(View.VISIBLE);
                } else {
                    otherRow.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

    }


    private void showGoogleMapsLocations(double lat_dis, double long_dis) {
        try {
            String lat = Util.getStringPreferences(this, Util.PREFS_SESSION_LAT, "");
            String lon = Util.getStringPreferences(this, Util.PREFS_SESSION_LON, "");
            if (lat.isEmpty() || lon.isEmpty() || lat.equals("0.0") || lon.equals("0.0")) {
                Toast.makeText(this, "Valid Lat, Lon does not exist", Toast.LENGTH_SHORT).show();
                return;
            }
            String mTitle = "TCI EXPRESS BRANCH";
            String geoUri = "http://maps.google.com/maps?saddr=" + lat + "," + lon + "&daddr=" + lat_dis + "," + long_dis + " (" + mTitle + ")";
            //String geoUri = "http://maps.google.com/maps?q=loc:" + lat + "," + lon + " (" + mTitle + ")";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri));
            startActivity(intent);
        } catch (Exception e) {
            e.getMessage();
        }
    }


}