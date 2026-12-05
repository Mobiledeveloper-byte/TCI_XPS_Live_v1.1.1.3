package com.tciexp.ba.room.pickup.entry;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.telephony.TelephonyManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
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
import androidx.lifecycle.ViewModelProviders;

import com.google.android.gms.common.GooglePlayServicesUtil;
import com.tciexp.ba.R;
import com.tciexp.ba.barcode.tci.xps_main_barcode.CaptureActivity;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.db.PickupOperations;
import com.tciexp.ba.gps.LocationPlayServiceTracker;
import com.tciexp.ba.main_menu.bod_customer.InputBodBranchCodeActivity;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.model.PickupDivisionCodesModel;
import com.tciexp.ba.printing.bluetooth.booking_slip.LivePrintBookingSlip;
import com.tciexp.ba.room.pickup.bkg_slip.BkgSlip;
import com.tciexp.ba.room.pickup.bkg_slip.BkgSlipDocketListRoomActivity;
import com.tciexp.ba.room.pickup.bkg_slip.BkgSlipViewModel;
import com.tciexp.ba.room.pickup.esticker.Esticker;
import com.tciexp.ba.room.pickup.esticker.EstickerViewModel;
import com.tciexp.ba.tab.pager.DBHandler_Cl;
import com.tciexp.ba.user.ba.Data_Sync_Submenu;
import com.tciexp.ba.user.ba.pickup.PickUp_Summary_Report;
import com.tciexp.ba.user.ba.pickup.PrintStickerWiseListActivity;
import com.tciexp.ba.user.ba.pickup.async.IsValidPickupCustAsync;
import com.tciexp.ba.user.ba.pickup.helper.AlertFreightHelper;
import com.tciexp.ba.user.ba.pickup.helper.AllCustomerSearchActivity;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupChargesActivity;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupChargesConstants;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupChargesModel;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupPreviewActivity;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupPreviewModel;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupProposedMultipleInvoiceActivity;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.UploadProposedPickups;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.async.FreightChargesAsync;
import com.tciexp.ba.user.ba.pickup.signature.Signature_pickup;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringResponse;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.SoapFault;
import org.ksoap2.serialization.MarshalBase64;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

import static com.google.android.gms.common.ConnectionResult.SERVICE_VERSION_UPDATE_REQUIRED;
import static com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupPreviewActivity.REQ_PREVIEW_PICKUP;

/**
 * Created by IT_NAVDEEP on 12/4/2017.
 */

public class PickupRoomActivity extends AppCompatActivity implements View.OnClickListener {
    private final String TAG = "PickupRoomActivity";
    public static final int REQ_CAPTURE_SIGN = 10;
    public static final int REQUEST_PICKUP_MULTIPLE_INVOICE = 11;
    public static final int REQUEST_PICKUP_SUMMARY_REFRESH = 12;
    public static final int REQUEST_CUST_CODE_HELP = 13;
    private static final int REQUEST_SCAN_EWAY_BILL = 102;

    private static final String INTL_SELECT_COUNTRY = "-- COUNTRY --";
    private static final String INTL_SELECT_GATEWAY = "-- GATEWAY --";

    // Added Invoice Date and CNEE name -> Booking Slip changes
    private Calendar invoiceCal;
    private EditText cneeName, invoiceDate, supplierName;

    private Calendar cal;
    private DatePickerDialog dialog;
    private Context context;
    private String codAmt = "", dwbNo = "", codDdCheque = "", paymentCashCheque = "", eStickerNo = "";
    ;
    private long isPickupInsertedId = -1;
    private LinearLayout pickup_barlayout, mDwbEntry, llCodTypeDdCheque, llPaymentMode, llIntlCountryGateway;
    private RelativeLayout rlCustSign;
    private byte[] custSignArr = null;

    Button series1, randome1, btnLabel, docket, barcodescann, okcust, bScanEwayBill,
            btnPickUpSubmit, custCodeHelp, freightHelp, mBodCustHelp, btn, btnFrtOk,
            btnPreviewPickup;
    EditText custcode, barcodeedit, pincode, etEwayBillNo, etEwayBillDate;
    /**
     * Below custdetail is custCode, this is customer code actually stored in DB during sync.
     */
    String custdetail, pickupBranch;
    ArrayAdapter<String> arrayAdapter;
    String branch_name_d, ba_code_d, ba_name_dt, submenuitem, simId, tnumber, Imei, tota_summry,
            message_appr, codCollectdata, clickedItem1_basis, invJson = "";
    String CUST_CODE, strDivisionCode, strAttachment, strCustFlag, strDivisionType = "";
    SharedPreferences customSharedPreference;
    String dwb_code = null;
    LinearLayout l101, l102, l103, l104, l105, l106, l107, l108, l109, l1010,
            l1011, l1012, l1013, l1014, l1015_disc, layoutFrt, layoutRisk, llEwayBill, llDwbDivision;
    public static ArrayList<String> simplifiedList = new ArrayList<String>();
    public static String isSoftSticker = "N";
    public ArrayList<String> basisdata = new ArrayList<String>();
    public ArrayList<String> divlist = new ArrayList<String>();
    public ArrayList<String> goodsdata = new ArrayList<String>();

    RadioGroup cod, rgrpPermit, r3, r4, rgrpCodDdCheque, rgrpPaymentType;
    EditText dlybranch, totpkt, actwt, chargewt, freight, totfrt, codcollect, cnee_mobile;
    RadioButton cod_y, cod_n, permit_y, permit_n, serial_y, serial_n;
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
            spnDocketNo;

    List<String> basislist = new ArrayList<String>();
    List<String> divlistbasis = new ArrayList<String>();
    List<String> goodslist = new ArrayList<String>();
    List<String> goodslistId = new ArrayList<String>();
    List<String> custVOList;
    String goodsselectdatadata, custdata, item, getdwb;
    //    DBHandler_Delivery handler;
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

    /******************** Author @Navdeep **************************/
    private LinearLayout layoutCnorMobile, layoutInvoiceValue, layoutInvoiceNumber, layoutDivCode;
    private EditText mCnor, mInvoiceValue, mSingleInvoiceNo;
    private RadioGroup mRadioGrpInvoiceNo, mRiskType, mRgpDaccOrAuto;
    private RadioButton mInvoiceSingle, mInvoiceDouble;
    private Spinner mDivCode, spinnerMode;

    //    private PickupModel pickupModel = new PickupModel();
    private ArrayList<PickupDivisionCodesModel> divCodeList;
    private LinearLayout mLayoutSingleInvoice;
    private TextView mSingleDwbNo, mTitleDwbNo, mDwbInvoiceNo, mInvoiceNoOffline;
    private LinkedHashSet<String> mInvoiceSetExtra;
    private String mDwbNoExtra, mTbbFlag = "", mMsrCnorFlag = "N";
    private JSONArray mRequestArr;
    private double lat = 0.0, lon = 0.0;
    private ProgressDialog pDialog;
    private ImageView track_consign, branch, freightCalculator;
    private boolean mInitInvoice = false;
    private PickupChargesModel pickupChargesModel;
    private boolean isPreviewViewed = false;
    private PickupViewModel pickupViewModel;
    private BkgSlipViewModel bkgSlipViewModel;
    private EstickerViewModel estickerViewModel;
//    private String basisType = "";

    void getDetails() {
//        handler = new DBHandler_Delivery(context);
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
//        llIntlCountryGateway.setVisibility(View.VISIBLE);
        mDivCode.setVisibility(View.VISIBLE);
        l108.setVisibility(View.VISIBLE);
        l109.setVisibility(View.VISIBLE);
        layoutFrt.setVisibility(View.VISIBLE);
//        llDwbDivision.setVisibility(View.VISIBLE);
//        llEwayBill.setVisibility(View.VISIBLE);
//        etEwayBillDate.setVisibility(View.VISIBLE);

        llEwayBill.setVisibility(View.GONE);
        etEwayBillDate.setVisibility(View.GONE);

        freightHelp.setVisibility(View.GONE);
        /**
         *  Note:: RISK temporarily Gone..Uncomment visibility code
         */
//        layoutRisk.setVisibility(View.VISIBLE);
        layoutRisk.setVisibility(View.GONE);
        l1010.setVisibility(View.VISIBLE);
        l1015_disc.setVisibility(View.VISIBLE);

        l1011.setVisibility(View.GONE);
        /**
         *  Note:: Permit temporarily Gone..Uncomment visibility code
         */
//        l1012.setVisibility(View.VISIBLE);
        l1012.setVisibility(View.GONE);

        l1013.setVisibility(View.VISIBLE);

        layoutCnorMobile.setVisibility(View.VISIBLE);
        layoutInvoiceValue.setVisibility(View.VISIBLE);
        layoutInvoiceNumber.setVisibility(View.VISIBLE);
//        layoutDivCode.setVisibility(View.VISIBLE);

        pickupDocketArray.addAll(arrayDocketNo);

        // Eway bill
        etEwayBillNo.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_EWAY_BILL_NO));
        etEwayBillDate.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_EWAY_BILL_DATE));

        dlybranch.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_dlyStatus));
        totpkt.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_totalPAkt));
        actwt.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_actualWT));
        chargewt.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_chargeWT));
        Log.d(TAG, "getDetails:**** " + arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_totalFRT));
        freight.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_FRT));
        totfrt.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_totalFRT));
        codcollect.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_codAMT));
        custcode.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_CustCode));
        cneeName.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_CNEE_NAME));
        custcode.setEnabled(false);

        Log.d(TAG, "getDetails: ==================> " + arrayDocketNo.get(0).toString());

        // SET INVOICE NO - SINGLE, MULTIPLE
        if (arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_INVOICE_NO_FLAG).equals("Single")) {
            mRadioGrpInvoiceNo.check(R.id.radio_invoice_single);
            mInvoiceNoOffline.setVisibility(View.VISIBLE);
            mSingleInvoiceNo.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_INVOICE_NO_OFFLINE));
        } else if (arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_INVOICE_NO_FLAG).equals("Multiple")) {
            mRadioGrpInvoiceNo.check(R.id.radio_invoice_multiple);
            mInvoiceNoOffline.setVisibility(View.VISIBLE);
            mSingleInvoiceNo.setVisibility(View.GONE);
            mTitleInvoiceNo.setVisibility(View.GONE);
            mInvoiceNoOffline.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_INVOICE_NO_OFFLINE));
        }

        mCnor.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_CNOR_MOB));
        mInvoiceValue.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_INVOICE_VALUE));

        String strDoktNo = arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_docketNo);
        isSoftSticker = arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_IS_E_STICKER);
        barcodeedit.setText(strDoktNo);
        Log.d(TAG, "barcodeedit: =============> 1 ");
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
//        else if (strDivisionType.equalsIgnoreCase("26")) {
//            txtDocketType.setText("INTL");
//        }
        String CUstName = arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_CustCode);
        strCustFlag = handlerdata.getCustFlag(CUstName, "N");

        pincode.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_pinNo));
        cnee_mobile.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_cneeMobile));
        invoiceDate.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.PICKUP_INVOICE_DATE));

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

        /**
         *  Note:: Basis selection changed..
         */
//        basis.setSelection(basisPosition - 1);
        basis.setSelection(basisPosition);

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
        btnPickUpSubmit.setTextColor(getResources().getColor(R.color.black));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pickup_proposed_activity);

        pickupViewModel = ViewModelProviders.of(this).get(PickupViewModel.class);
        bkgSlipViewModel = ViewModelProviders.of(this).get(BkgSlipViewModel.class);
        estickerViewModel = ViewModelProviders.of(this).get(EstickerViewModel.class);

        StringUrl = Util.TestURL(this);//test url
        invoiceCal = Calendar.getInstance();
        invoiceCal.setTimeInMillis(System.currentTimeMillis());

        track_consign = (ImageView) findViewById(R.id.main_consignment_tracking);
        branch = (ImageView) findViewById(R.id.main_branch_locator);
        freightCalculator = (ImageView) findViewById(R.id.main_freight_calculator);

        mInvoiceNoOffline = findViewById(R.id.tv_invoice_no);
        mTitleInvoiceNo = findViewById(R.id.tv_title_invoice_no);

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

        customSharedPreference = getSharedPreferences(BA_Login.MY_PREFS_NAME,
                MODE_PRIVATE);
        pickupBranch = customSharedPreference.getString(BA_Login.PICK_UP_BRANCH, "");
        arrayDocketNo = new ArrayList<>();

        Intent intent = getIntent();
//        handler = new DBHandler_Delivery(context);
        branch_name_d = intent.getExtras().getString("brnch_cde");
        pickupDocketArray = new ArrayList<>();
//        pickupDocketArray = pickupViewModel.getPickupDocket();
        pickupViewModel.getPickupDocket().observe(this, pickups -> {
            for (Pickup pickup : pickups) {
                HashMap<String, String> mapDwbDtl = new HashMap<>();
                mapDwbDtl.put("divcode", pickup.getDivCode());
                mapDwbDtl.put("dwb_number", pickup.getDwbNo());
                mapDwbDtl.put("custCode", pickup.getCustCode());
                pickupDocketArray.add(mapDwbDtl);
            }
        });

        pickupViewModel.getPickUpBasis().observe(this, bases -> {
            ArrayList<String> basisLst = new ArrayList<>();
            for (Basis basis : bases) {
                basisLst.add(basis.getGoodsName());
            }
            arrayBooking = basisLst;
        });
        ba_code_d = intent.getExtras().getString("BA_CODE_dt");
        ba_name_dt = intent.getExtras().getString("BA_Name_dt");

        try {
            //handler.deletePickUpSubmit("");
            String DocketNo = getIntent().getStringExtra(UploadProposedPickups.strDocketNo);

            // FOR old and new pickup
//            arrayDocketNo = handler.getPickUpDocketProposed(DocketNo);
//            arrayDocketNo = pickupViewModel.getPickUpDocket(DocketNo);

            ArrayList<HashMap<String, String>> docketsLst = new ArrayList<>();
            List<Pickup> pickups = pickupViewModel.getPickUpDocket("DocketNo"); //Arun
            for (Pickup pickup : pickups) {
                HashMap<String, String> map = new HashMap<>();
                map.put(DBHandler_Delivery.cust_code, pickup.getCustCode());
                map.put(DBHandler_Delivery.dwb_code, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_pinNo, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_dlyStatus, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_basis, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_totalPAkt, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_actualWT, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_chargeWT, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_FRT, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_goodCode, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_attachment, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_cod, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_codAMT, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_permit, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_label, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_flag, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_branch, pickup.getCustCode());
                map.put(DBHandler_Delivery.div_code, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_cneeMobile, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_message, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_edit, pickup.getCustCode());
                map.put(DBHandler_Delivery.pickup_cust_tbb, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_IS_E_STICKER, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_EWAY_BILL_NO, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_EWAY_BILL_DATE, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_CNEE_NAME, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_INVOICE_DATE, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_INVOICE_NO_FLAG, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_INVOICE_NO, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_CUST_NAME, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_CUST_TYPE, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_COD_DD_CHEQUE, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_PAY_CASH_CHEQUE, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_CNOR_MOB, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_INVOICE_VALUE, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_LOC_IMEI, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_LOC_LAT, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_LOC_LON, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_LOC_ADDRESS, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_LOC_DATE, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_FUEL_SURCHARGE, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_DKT_BASIC, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_FOV, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_HANDLING, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_FOD_SERVICABLE, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_COD_SERVICABLE, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_ODA, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_MISC, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_TDS, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_SUBTOTAL, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_GST, pickup.getCustCode());
                map.put(DBHandler_Delivery.PICKUP_GRAND_TOTAL, pickup.getCustCode());
                //docketsLst.add(map);
            }

            //arrayDocketNo = docketsLst;

            invJson = intent.getStringExtra(UploadProposedPickups.INVOICE_JSON_STRING);
        } catch (Exception e) {
            Toast.makeText(context, "Error_PickupRoomActivity_537: \n" + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        basisAdapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, arrayBooking);
        basisAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        basis.setAdapter(basisAdapter);

        // International Division initializations
        initIntlCountries();
        initIntlGateways();

        /**
         *  DIv code dropDown adapter
         *
         */
//         ArrayList<String> divCodeList = PickupOperations.retrievePickupDivDetails(PickupProposedActivity.this);
        ArrayList<String> divCodeList = new ArrayList<>();
        divCodeList.add("-- Select Division --");
        divCodeList.add("SUR");
        divCodeList.add("AIR");
        divCodeList.add("GTA");
        divCodeList.add("INTL");
        ArrayAdapter<String> divCodeAdapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, divCodeList);
        mDivCode.setAdapter(divCodeAdapter);

        arrayAttachment = new ArrayList<>();
        arrayAttachment.add("-- Select Attachment --");
        arrayAttachment.add("INVOICE");
        // arrayAttachment.add("MODVAT");
        arrayAttachment.add("DECLARATION");

        attachmentAdapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, arrayAttachment);
        attachmentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAttachment.setAdapter(attachmentAdapter);

        // Goods code is commented, not in use
/*        arrayPickUuGood = new ArrayList<>();
        arrayPickUuGood = handler.getPickUpGoods();
        //Log.d("Pickup Good", arrayPickUuGood.toString());
        goodsAdapter = new SimpleAdapter(context, arrayPickUuGood,
                android.R.layout.simple_spinner_item,
                new String[]{DBHandler_Delivery.good_name}, new int[]

                {android.R.id.text1});

        goodsAdapter
                .setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        goodscodespi.setAdapter(goodsAdapter);
*/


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
        codYoptionChangeListener();

        barcodescann.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                barcode();

            }
        });

        dlybranch.setOnFocusChangeListener(new View.OnFocusChangeListener() {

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

        mBodCustHelp = findViewById(R.id.btn_bod_cust_help);
        mBodCustHelp.setText("?");
        mBodCustHelp.setOnClickListener(this);

        if (arrayDocketNo.size() == 1) {
            getDetails();
        }
        mInitInvoice = true;
    }

    private void initIntlCountries() {
//        ArrayList countryDtl = handler.getIntlCountryNames();
        List<IntlCountries> countryDtl = pickupViewModel.getIntlCountryNames();

        List<String> countryNames = new ArrayList<>();
        countryNames.add(INTL_SELECT_COUNTRY);

        for (Object countryObj : countryDtl) {
            IntlCountries country = (IntlCountries) countryObj;
            countryNames.add(country.getCountryName());
        }

        ArrayAdapter countryAdapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, countryNames);
        countryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnIntlCountry.setAdapter(countryAdapter);
    }

    private void initIntlGateways() {
//        ArrayList gatewayDtl = pickupViewModel.getIntlGateways();
        List<IntlGateways> gateways = pickupViewModel.getIntlGateways();
        List<String> gatewayNames = new ArrayList<>();
        gatewayNames.add(INTL_SELECT_GATEWAY);

        for (Object gatewayObj : gateways) {
            IntlGateways gateway = (IntlGateways) gatewayObj;
            gatewayNames.add(gateway.getGatewayName());
        }

        ArrayAdapter gatewayAdapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, gatewayNames);
        gatewayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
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

//        getActionBar().setDisplayHomeAsUpEnabled(true);
    }

    private void initLayoutViews() {
        TextView heading = findViewById(R.id.textView);
        heading.setText("PICKUP (SECURITY*)");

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
//change dev 19-sep
        mRgpDaccOrAuto = (RadioGroup) findViewById(R.id.rgrp_daccOrAuto);
        spinnerMode = findViewById(R.id.spinner_Mode);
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
        llEwayBill = findViewById(R.id.ll_eway_bill);
        mLayoutSingleInvoice = (LinearLayout) findViewById(R.id.layout_pickup_invoice_single);

        mCnor = (EditText) findViewById(R.id.etxt_cnor_mobile);
        mInvoiceValue = (EditText) findViewById(R.id.etxt_invoice_value);

        mRadioGrpInvoiceNo = (RadioGroup) findViewById(R.id.rgrp_invoice_no);
        mRiskType = (RadioGroup) findViewById(R.id.rgrp_risk_type);
        mInvoiceSingle = (RadioButton) findViewById(R.id.radio_invoice_single);
        mInvoiceDouble = (RadioButton) findViewById(R.id.radio_invoice_multiple);

        mDivCode = (Spinner) findViewById(R.id.spinner_div_code);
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

        layoutCnorMobile.setVisibility(View.GONE);
        layoutInvoiceValue.setVisibility(View.GONE);
        layoutInvoiceNumber.setVisibility(View.GONE);
//        layoutDivCode.setVisibility(View.GONE);
        mLayoutSingleInvoice.setVisibility(View.GONE);

        l101.setVisibility(View.GONE);
        l102.setVisibility(View.GONE);
        l103.setVisibility(View.GONE);
        l104.setVisibility(View.GONE);
        // l105.setVisibility(View.GONE);
        l106.setVisibility(View.GONE);
        l107.setVisibility(View.GONE);
        llIntlCountryGateway.setVisibility(View.GONE);
        mDivCode.setVisibility(View.GONE);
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

        barcodescann = (Button) findViewById(R.id.btn_bar_picup_1011);

        btnLabel = (Button) findViewById(R.id.pickup_barcode_102);
        okcust = (Button) findViewById(R.id.btn_cust_101);
        btnPickUpSubmit = (Button) findViewById(R.id.pickup_submit);
        btnPickUpSubmit.setOnClickListener(this);
        btnLabel.setEnabled(false);
        btnPickUpSubmit.setEnabled(false);
        btnLabel.setTextColor(getResources().getColor(R.color.grey));
        btnPickUpSubmit.setTextColor(getResources().getColor(R.color.grey));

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
        freightTextChangeListener();
    }

    private void onDivisionSelectListener() {
        mDivCode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = parent.getSelectedItem().toString();

                // If docket spinner layout VISIBLE, Check if division of dwb Selected equals division
                if (position > 0) {
                    if (llDwbDivision.getVisibility() == View.VISIBLE) {
                        String selectedDwbDiv = mDwbDivType.getText().toString();
                        if (!selectedDwbDiv.equals(selectedItem)) {
                            Toast.makeText(context, "Division not matched with selected DWB", Toast.LENGTH_SHORT).show();
                            mDivCode.setSelection(0);
                            return;
                        }
                    }
                }

                if (selectedItem.equals("GTA")) {
                    String gtaFlag = handlerdata.getCustGtaFlag(custcode.getText().toString(), "N");
                    Log.d(TAG, "onItemSelected: ==========> gtaFlag: " + gtaFlag + ", selectedItem: " + selectedItem);
                    if (!gtaFlag.equalsIgnoreCase("Y")) {
                        // Because Customer GTA flag is not Y - nOT ALLOWED TO BOOK DWB
                        Toast.makeText(context, "GTA booking not allowed for this Customer", Toast.LENGTH_LONG).show();
                        mDivCode.setSelection(0);
                    }
                } else if (mDivCode.getSelectedItem().equals("ECom")) {
                    spinnerMode.setVisibility(View.VISIBLE);
                } else {
                    spinnerMode.setVisibility(View.GONE);
                }

                if (selectedItem.equals("INTL")) {
                    // HIDE Pincode and Branch code + SHOW international country and gateway
                    l102.setVisibility(View.GONE);
                    llIntlCountryGateway.setVisibility(View.VISIBLE);

                    btnPreviewPickup.setVisibility(View.GONE);
                    btnFrtOk.setVisibility(View.GONE);
                    totfrt.setEnabled(true);
                    // Clear non-international values
                    pincode.setText("");
                    dlybranch.setText("");
                } else {
                    // Show Pincode and Branch code + HIDE international country and gateway
                    l102.setVisibility(View.VISIBLE);
                    llIntlCountryGateway.setVisibility(View.GONE);

//                    btnPreviewPickup.setVisibility(View.VISIBLE);
//                    btnFrtOk.setVisibility(View.VISIBLE);
//                    totfrt.setEnabled(false);
                    // Clear International values
                    spnIntlCountry.setSelection(0);
                    spnIntlGateway.setSelection(0);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    @Override
    protected void onRestart() {
        int totalPackat = -1;
        try {
            totalPackat = Integer.parseInt(totpkt.getText().toString());
        } catch (Exception e) {
            // TODO: handle exception
        }

        int blackColor = getResources().getColor(R.color.black);

        Log.d(TAG, "onRestart: ======>" + simplifiedList.toString() + ", totPtT: " + totalPackat);
        if (simplifiedList.size() == totalPackat) {
            Log.d(TAG, "onRestart: ======> 1");
            btnPickUpSubmit.setEnabled(true);
            btnPickUpSubmit.setTextColor(blackColor);
        } else {
            Log.d(TAG, "onRestart: ======> 2");
            btnPickUpSubmit.setEnabled(false);
            btnPickUpSubmit.setTextColor(getResources().getColor(R.color.grey));
        }

        // In case of soft stickers, By-pass above condition
        if (isSoftSticker.equals("Y")) {
            Log.d(TAG, "onRestart: ======> 3");
            btnPickUpSubmit.setEnabled(true);
            btnPickUpSubmit.setTextColor(blackColor);
        }
        super.onRestart();
    }

    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_PREVIEW_PICKUP && resultCode == RESULT_OK) {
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
                    Log.d(TAG, "barcodeedit: =============> 2 ");
                    barcodeedit.setEnabled(false);

                    // Reset Division type (Captured from Barcode)
                    strDivisionType = pickupViewModel.getPickupDivision(barcodeedit.getText().toString());
                    freightHelp.setVisibility(View.GONE);
                    if (strDivisionType.equalsIgnoreCase("21")) {
                        freightHelp.setVisibility(View.VISIBLE);
                        txtDocketType.setText("Sur");
                    } else if (strDivisionType.equalsIgnoreCase("22")) {
                        txtDocketType.setText("Air");
                    } else if (strDivisionType.equalsIgnoreCase("25")) {
                        txtDocketType.setText("GTA");
                    }

                    l102.setVisibility(View.VISIBLE);
                    l103.setVisibility(View.VISIBLE);
                    l104.setVisibility(View.VISIBLE);
                    // l105.setVisibility(View.VISIBLE);
                    l106.setVisibility(View.VISIBLE);
                    l107.setVisibility(View.VISIBLE);
//                    llIntlCountryGateway.setVisibility(View.VISIBLE);
                    mDivCode.setVisibility(View.VISIBLE);
                    l108.setVisibility(View.VISIBLE);
                    l109.setVisibility(View.VISIBLE);
                    layoutFrt.setVisibility(View.VISIBLE);
//                    llDwbDivision.setVisibility(View.VISIBLE);

                    /**
                     *  RISK is temporarily Gone..Uncomment below to show
                     */
//                    layoutRisk.setVisibility(View.VISIBLE);
                    layoutRisk.setVisibility(View.GONE);

                    l1010.setVisibility(View.VISIBLE);
                    // l1011.setVisibility(View.VISIBLE);
                    // l1012.setVisibility(View.VISIBLE);
                    // l1013.setVisibility(View.VISIBLE);

                    l1011.setVisibility(View.VISIBLE);
                    /**
                     *   Note:: PERMIT temporary Gone..Uncomment to show RISK
                     */
//                    l1012.setVisibility(View.VISIBLE);
                    l1012.setVisibility(View.GONE);

                    layoutCnorMobile.setVisibility(View.VISIBLE);
                    layoutInvoiceValue.setVisibility(View.VISIBLE);
                    layoutInvoiceNumber.setVisibility(View.VISIBLE);
//                    layoutDivCode.setVisibility(View.VISIBLE);
                    // Docket No. is valid. Set text
                    mSingleDwbNo.setText(brcodedatavalue);
//                    llEwayBill.setVisibility(View.VISIBLE);
//                    etEwayBillDate.setVisibility(View.VISIBLE);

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
                                    l104.setVisibility(View.VISIBLE);
                                    // l105.setVisibility(View.VISIBLE);
                                    l106.setVisibility(View.VISIBLE);
                                    l107.setVisibility(View.VISIBLE);
//                                    llIntlCountryGateway.setVisibility(View.VISIBLE);
                                    mDivCode.setVisibility(View.VISIBLE);
                                    l108.setVisibility(View.VISIBLE);
                                    l109.setVisibility(View.VISIBLE);
                                    layoutFrt.setVisibility(View.VISIBLE);
//                                    llDwbDivision.setVisibility(View.VISIBLE);
                                    /**
                                     *  Note:: RISK temporarily Gone..Uncomment visibility code
                                     */
//                                    layoutRisk.setVisibility(View.VISIBLE);
                                    layoutRisk.setVisibility(View.GONE);
                                    l1010.setVisibility(View.VISIBLE);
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
                Log.d(TAG, "onActivityResult: ===========> " + pickupChargesModel.toString());
                String totFreight = pickupChargesModel.getGrandTotal();
                if (totFreight != null) {
                    totfrt.setText(totFreight);
                } else {
                    Toast.makeText(context, "Total freight not valid", Toast.LENGTH_SHORT).show();
                }

                // Show Preview of all pickup details + charges
                btnPreviewPickup.setVisibility(View.VISIBLE);
            }
        }
    }

    public void previewAllPickupDetails(View v) {
        // User clicked on Preview
        isPreviewViewed = true;

        // All Edittext's
        EditText[] et = {cneeName, mCnor, cnee_mobile, totpkt, actwt, chargewt, mInvoiceValue};
        String[] msg = {"CNEE Name", "CNOR mobile", "CNEE mobile", "Total Pkt",
                "Actual Wt(Kg)", "Charge Wt(Kg)", "Invoice Value"};

        for (int i = 0; i < et.length; i++) {
            if (et[i].getText().toString().isEmpty()) {
                et[i].setError("Please enter " + msg[i]);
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
                    etPinDly[i].setError("Please enter " + msg[i]);
                    etPinDly[i].requestFocus();
                    return;
                }
            }
        }

        // BASIS
        String basisSelected = basis.getSelectedItem().toString();
        if (basisSelected.equals("-- BASIS --")) {
            Toast.makeText(context, "Please select basis", Toast.LENGTH_SHORT).show();
            return;
        }
//        String basisVal = "" + basis.getSelectedItemPosition();
        // DIV CODE
        String divCode = getDivisionCode();
        if (divCode.isEmpty()) {
            Toast.makeText(context, "Please select Divsion", Toast.LENGTH_SHORT).show();
            return;
        }
        // ATTACHMENT
        String attachment = (String) spinnerAttachment.getSelectedItem();
        if (attachment.equalsIgnoreCase("-- Select Attachment --")) {
            Toast.makeText(context, "Please select Attachment", Toast.LENGTH_SHORT).show();
            return;
        }

        // For International - COUNTRY, GATEWAY
        String country = "";
        String gateWay = "";
        if (llIntlCountryGateway.getVisibility() == View.VISIBLE) {
            country = (String) spnIntlCountry.getSelectedItem();
            if (country.equalsIgnoreCase(INTL_SELECT_COUNTRY)) {
                Toast.makeText(context, "Please select Country", Toast.LENGTH_SHORT).show();
                return;
            }
            gateWay = (String) spnIntlGateway.getSelectedItem();
            if (gateWay.equalsIgnoreCase(INTL_SELECT_GATEWAY)) {
                Toast.makeText(context, "Please select Gateway", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Customer
        String custNameVal = handlerdata.getCustName(custcode.getText().toString(), "N") + " (" + custcode.getText().toString() + ")";
        // Basis
        String basisVal = basis.getSelectedItem().toString().equalsIgnoreCase("-- BASIS --") ? "" : basis.getSelectedItem().toString();
        // Division
        String divisionVal = mDivCode.getSelectedItem().toString().equalsIgnoreCase("-- SELECT DIVISION --") ? "" : mDivCode.getSelectedItem().toString();
        // Attachment
        String attachmentVal = spinnerAttachment.getSelectedItem().toString().equalsIgnoreCase("-- SELECT ATTACHMENT --") ? "" : spinnerAttachment.getSelectedItem().toString();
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
        //end change
        model.setTds(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getTdsAmount() : "");
        model.setReceivedAmt(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getReceivedAmt() : "");
        model.setSubTotal(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getSubTotal() : "");
        model.setGst(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getGst() : "");
        model.setNgt(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getNgt() : "");
        model.setSdc(pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getSdc() : "");

        Intent intent = new Intent(this, PickupPreviewActivity.class);
        intent.putExtra("model", model);
        intent.putExtra("isPaid", basis.getSelectedItem().toString().equals("PAID"));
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
        String StringUrl = Util.TestURL(PickupRoomActivity.this);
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
                    FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT);
                    dlybranch.setLayoutParams(params);
                    params.setMargins(10, 20, 0, 0);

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
//                        dlybranch.setBackgroundResource(R.drawable.ba_custome_layout);
                        dlybranch.setTextColor(Color.BLACK);
                        dly_type.setText("S");
                    }
                } else {
                    pincode_notcheck.setVisibility(View.VISIBLE);
                    dlybranch.setFocusableInTouchMode(true);
                    dly_type.setText("");
//                    dlybranch.setBackgroundResource(R.drawable.ba_custome_layout);
                    dlybranch.setTextColor(Color.BLACK);
                }
            } catch (Exception e) {
                pincode_notcheck.setVisibility(View.VISIBLE);
                pincode_notcheck.setVisibility(View.VISIBLE);
                dlybranch.setFocusableInTouchMode(true);
//                dlybranch.setBackgroundResource(R.drawable.ba_custome_layout);
                dlybranch.setTextColor(Color.BLACK);
            }
            dlybranch.setPadding(5, 0, 0, 0);

            super.onPostExecute(result);
        }

    }

    @Override
    protected void onResume() {
        super.onResume();

//        handler = new DBHandler_Delivery(this);

        StringBuffer details = new StringBuffer();

//        List<Division> nameVOList = pickupViewModel.getPickupDivision();
        pickupViewModel.getPickupDivision().observe(this, divisions -> {
            for (Division name : divisions) {
                @SuppressWarnings("unused")
                int id = name.getId();
                String dwbnodata = name.getDivCode();
                String dcnodata = name.getDwbCode();
                //Log.e("dwbnodata", dwbnodata.toString());
                //Log.e("dccode", dcnodata.toString());
                hashTable.put(dcnodata.trim(), dcnodata.trim());
            }
        });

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
                !phoneString.equalsIgnoreCase("7777777777") &&
                !phoneString.equalsIgnoreCase("6666666666")) {
            char start = phoneString.charAt(0);

            //Log.d("Cnee Number lenth", phoneString.length()+" "+start );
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

/*    public void alertAllCustomersHelp() {
        //            String custName = handlerdata.getCustName(custdetail);
        List<Cust_Code_ID> allCusts = handlerdata.getAllCustomers();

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
    }*/


    public void alertAllCustomersHelp() {
        Intent intent = new Intent(context, AllCustomerSearchActivity.class);

//        Gson gson = new Gson();
//        String customers = gson.toJson(allCusts);
//        intent.putExtra("customers", customers);
        intent.putExtra("customersType", "NormalBkg");
        intent.putExtra("custForLocation", "");
        startActivityForResult(intent, REQUEST_CUST_CODE_HELP);
    }

    public void checkBeforeFrtHelp() {
//        mInvoiceValue, pincode, totpkt, chargewt;
//          layoutRisk, codcheck, basis;

        // MSR = Minimum Sales Rate, [Act Weight, Cgd Weight]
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

        /**
         *  note:: Risk temporarily commented
         */

//        int riskId = mRiskType.getCheckedRadioButtonId();
//        RadioButton riskButton = (RadioButton) findViewById(riskId);
//        String risk = riskButton.getText().toString();
//        risk = risk.equals("Owner") ? "O" : "C";

        /**
         *  Note:: Now at top there default -- Basis -- before the spinner menu..so ID change
         */
//        int basisId = basis.getSelectedItemPosition() + 1;
        int basisId = basis.getSelectedItemPosition();


        // Note:: Commented because RISK is removed for now
/*        new AlertFreightHelper(this, freight, totfrt, declaredVal, pin, pckts,
                crgdWeight, cod, risk, basisId, docketNo, bkgBrn, dlyBrn, tbbFlag);*/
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

//            Intent msrBodHelp = new Intent(this, InputBodBranchCodeActivity.class);
//            startActivity(msrBodHelp);
        } else if (v == custCodeHelp) {
            alertAllCustomersHelp();
        } else if (v == freightHelp) {
            if (Util.isNetworkAvailable(this)) {
                checkBeforeFrtHelp();
/*                String dlyBrn = dlybranch.getText().toString();
                if (!dlyBrn.isEmpty()) {
                    checkBeforeFrtHelp(dlyBrn);
                } else {
                    Toast.makeText(context, "Please enter Delivery branch", Toast.LENGTH_SHORT).show();
                }*/
//                new AlertFreightHelper(this, freight);
            }
            // Note:: No need for Network Problem message
/*            else {
                String title = getResources().getString(R.string.title_internet_connection);
                String msg = getResources().getString(R.string.check_internet_connection);
                MapsUtils.showAlertMessage(this, title, msg, R.drawable.wirelessntwrk);
            }*/
        } else if (v == btnPickUpSubmit) {
            onSubmitClick();
        } else if (v == track_consign) {
            Intent tr = new Intent(PickupRoomActivity.this, TciExpressConsignmentTracking.class);
            startActivity(tr);
        } else if (v == branch) {
            Intent tr = new Intent(PickupRoomActivity.this, TciExpressBranchLocator.class);
            startActivity(tr);
        } else if (v == freightCalculator) {
//            Intent tr = new Intent(PickupRoomActivity.this, TciExpressFreightCalculator.class);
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

    private void onSubmitClick() {

           /* if (UtilImage.isNetworkAvailable(this)) {
                // Send to webservice
            } else {
                // Insert invoice details to Local DB
                //insertInvoiceDetails();
            }*/

        // NOTE:: Check E-WAY bill No. and E-way bill date before SUBMIT

/*           final String ewayBillNo = etEwayBillNo.getText().toString();
           final String ewayBillDate = etEwayBillDate.getText().toString();

           // LOGIC: If declaredVal > 50,000 then eway bill compulsory
           String declaredValue = mInvoiceValue.getText().toString();
           if (!declaredValue.isEmpty()) {
               int declaredVal = Integer.valueOf(declaredValue);

               if (declaredVal > 50000) {
                   if (ewayBillNo.isEmpty()) {
                       etEwayBillNo.requestFocus();
                       return;
                   }
                   if (ewayBillDate.isEmpty()) {
                       etEwayBillDate.requestFocus();
                       return;
                   }
               }
           }*/


        // Check Mobile No. before submit
        String cneeMob = cnee_mobile.getText().toString();
        String cnorMob = mCnor.getText().toString();

        if (mDwbEntry.getVisibility() == View.VISIBLE) {
            if (barcodeedit.getText().toString().equalsIgnoreCase("")) {
                barcodeedit.setError("Enter Docket No.");
                barcodeedit.requestFocus();
                barcodeedit.setCursorVisible(true);
                return;
            }
        }

        if (cneeName.getText().toString().equalsIgnoreCase("")) {
            cneeName.setError("Enter CNEE Name");
            cneeName.requestFocus();
            cneeName.setCursorVisible(true);
            return;
            //serial_y.setChecked(false);
        }
        if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() != -1 &&
                invoiceDate.getText().toString().isEmpty()) {
            Util.showAlertMessage(PickupRoomActivity.this, "Alert!", "Please select Invoice Date", 0);
            return;
        }

        if (!phoneCheck(cneeMob)) {
            Util.showAlertMessage(context, "Error!", "Wrong Phone No.", 0);
            cnee_mobile.setText("");
            cnee_mobile.requestFocus();
            cnee_mobile.setCursorVisible(true);
            return;
        }
        /**
         *  NOTE:: MSR CNOR mobile not compulsory check
         */
//            if (!phoneCheck(cnorMob)) {
        if (mMsrCnorFlag.equalsIgnoreCase("Y")) {
            if (!cnorMob.isEmpty() && !phoneCheck(cnorMob)) {
                Util.showAlertMessage(context, "Error!", "Wrong Phone No.", 0);
                mCnor.setText("");
                mCnor.requestFocus();
                mCnor.setCursorVisible(true);
                return;
            } else if (cnorMob.isEmpty()) {
                Util.showAlertMessage(context, "Alert!", "Please enter CNOR Phone No.", 0);
                mCnor.setText("");
                mCnor.requestFocus();
                mCnor.setCursorVisible(true);
                return;
            }
        }

        if (invoiceDate.getText().toString().isEmpty()) {
            Util.showAlertMessage(PickupRoomActivity.this, "", "Pick the Invoice Date", 0);

            return;
        }


        // Check if charged weight less than actual weight
        String chgdWt = chargewt.getText().toString().isEmpty() ? "0" : chargewt.getText().toString();
        String actualWt = actwt.getText().toString().isEmpty() ? "0" : actwt.getText().toString();
        if (Integer.parseInt(chgdWt) < Integer.parseInt(actualWt)) {
            Util.showAlertMessage(PickupRoomActivity.this, "", "Charge WT cannot be less than ACT WT", 0);

            return;
        }

        if (arrayDocketNo.size() == 1) {
            strDivisionCode = arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_divCode);
        } else {
            strDivisionCode = pickupViewModel.getPickupDivision(barcodeedit.getText().toString());
        }

        // Check if cust Sign not null
//        if (custSignArr == null) {
//            Toast.makeText(context, "Please take Customer Signature", Toast.LENGTH_SHORT).show();
//            return;
//        }

        strAttachment = spinnerAttachment.getSelectedItem().toString();
        if (Data_Sync_Submenu.isNetworkAvailable(context)) {
            ProgressDialog pd = new ProgressDialog(PickupRoomActivity.this);
            pd.setTitle("Loading..");
            pd.setMessage("Please wait");
            pd.setProgress(ProgressDialog.STYLE_SPINNER);
            pd.setCancelable(false);
            pd.show();
            //setPickupDetails();

//                GpsLocationTracker tracker = new GpsLocationTracker(PickupNewActivity.this);
            if (LocationPlayServiceTracker.checkPlayServices()) {
                LocationPlayServiceTracker tracker = new LocationPlayServiceTracker(PickupRoomActivity.this);
                tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
                    @Override
                    public void onConnect(Location lastLocation) {
                        if (lastLocation != null) {
                            lat = lastLocation.getLatitude();
                            lon = lastLocation.getLongitude();
                        }
                        String address = Util.getUserAddress(PickupRoomActivity.this, lat, lon);
                        if (address == null) {
                            address = Util.getUserAddress(PickupRoomActivity.this, lat, lon);
                        }

                        // Basis should not be 0(ZERO)
//                            int checkBasisNotZero = basis.getSelectedItemPosition() + 1;
                        int checkBasisNotZero = basis.getSelectedItemPosition() + 1;
                        if (checkBasisNotZero == 0) {
                            String msg = getResources().getString(R.string.alert_msg_basis_zero_sync_first);
                            Util.showAlertMessage(context, "", msg, 0);
                        } else {
//                                checkRoundUp();
//                                new AsyncTaskSticker_Submit(PickupNewActivity.this, lat, lon, address).execute();

                            //checkRoundupBeforeSubmit(lat, lon, address);  //Arun
                        }
                    }
                };
            } else {
                Dialog dialog = GooglePlayServicesUtil.getErrorDialog(SERVICE_VERSION_UPDATE_REQUIRED, PickupRoomActivity.this, 0);
//                    dialog.setTitle("Please update Google Play Services!!");
                dialog.show();
            }
            pd.dismiss();
        } else {
            Util.showAlertNoInternetConnection(this);
        }

        /**
         *  If internet not available,
         */
/*        else {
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
//                    GpsLocationTracker tracker = new GpsLocationTracker(PickupNewActivity.this);
                LocationPlayServiceTracker tracker = new LocationPlayServiceTracker(PickupRoomActivity.this);
                tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
                    @Override
                    public void onConnect(Location lastLocation) {
                        if (lastLocation != null) {
                            lat = lastLocation.getLatitude();
                            lon = lastLocation.getLongitude();
                        }
                        String imei = Util.getStringPreferences(PickupRoomActivity.this, Util.PREFS_IMEI, "");

                        // Check invoice flag and invoice no.
                        String invoiceFlag = "";
                        String invoiceNo = "";
                        if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() == R.id.radio_invoice_single) {
                            invoiceFlag = "Single";
                            invoiceNo = mSingleInvoiceNo.getText().toString();
                        } else if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() == R.id.radio_invoice_multiple) {
                            invoiceFlag = "Multiple";
                            invoiceNo = mRequestArr.toString();
                        }

                        String custName = handlerdata.getCustName(custcode.getText().toString());

                        // Check frtBtn visibility to make sure charges we are getting is either of PAID or FOD;
                        // In case user changes basis to TBB/BOD after entering charges for PAID/ FOD;
                        // we do not update values saved in @pickupChargesModel
                        int visibility = btnFrtOk.getVisibility();
                        boolean isFrtBtnVisible = false;
                        if (visibility == View.VISIBLE) {
                            isFrtBtnVisible = true;
                        }

//                        isPickupInsertedId =

                        pickupViewModel.insertPickUpSubmitProposed(new Pickup(
                                custcode.getText().toString(),
                                "",
                                pincode.getText().toString(),
                                dlybranch.getText().toString(),
                                basis.getSelectedItemPosition() + "",
                                totpkt.getText().toString(),
                                actwt.getText().toString(),
                                chargewt.getText().toString(),
                                freight.getText().toString(),
                                totfrt.getText().toString(),
                                "",
//                                    arrayPickUuGood.get(goodscodespi.getSelectedItemPosition()).get(DBHandler_Delivery.good_id),
                                strAttachment,
                                codcheck.toString(), codAmt, permit_Y_N, totalSticker.substring(1, totalSticker.length() - 1),
                                simplifiedList.get(0),
                                branch_name_d.toString(),
//                                    strDivisionCode,
                                // Division code
                                getDivisionCode(),
                                cnee_mobile.getText().toString(),
                                "no",
                                "",
                                handlerdata.getCustTbbFlag(custdetail),
                                isSoftSticker,
                                "",
                                "",


                                cneeName.getText().toString(),
                                invoiceDate.getText().toString(),
                                invoiceFlag,
                                invoiceNo,
                                custName,
                                handlerdata.getDwbNoShowFlag(custcode.getText().toString()),
                                "",
                                "",
                                mCnor.getText().toString(),
                                mInvoiceValue.getText().toString(),
                                imei,
                                String.valueOf(lat),
                                String.valueOf(lon),
                                "NA",
                                "",
                                // Pickup charges for PAID / FOD
                                // Reason why checking @isFrtBtnVisible is mentioned in above comment
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFuelSurcharge() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getDktBasic() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFov() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getHandling() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFodServiceable() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getCodServiceable() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getOda() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getMisc() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getTdsAmount() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getSubTotal() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getGst() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getGrandTotal() : ""
                        ));

                       *//* handler.insertPickUpSubmitProposed(
                                custcode.getText().toString(),
                                dwbNo,
                                pincode.getText().toString(),
                                dlybranch.getText().toString(),
//                                    basis.getSelectedItemPosition() + 1 + "",
                                basis.getSelectedItemPosition() + "",
                                totpkt.getText().toString(),
                                actwt.getText().toString(),
                                chargewt.getText().toString(),
                                freight.getText().toString(),
                                totfrt.getText().toString(),
                                "",
//                                    arrayPickUuGood.get(goodscodespi.getSelectedItemPosition()).get(DBHandler_Delivery.good_id),
                                strAttachment,
                                codcheck.toString(), codAmt, permit_Y_N, totalSticker.substring(1, totalSticker.length() - 1),
                                simplifiedList.get(0),
                                branch_name_d.toString(),
//                                    strDivisionCode,
                                // Division code
                                getDivisionCode(),
                                cnee_mobile.getText().toString(),
                                "no",
                                mCnor.getText().toString(),
                                mInvoiceValue.getText().toString(),
                                String.valueOf(lat),
                                String.valueOf(lon),
                                "NA",
                                imei,
                                handlerdata.getCustTbbFlag(custdetail),
                                isSoftSticker, "", "",
                                cneeName.getText().toString(), invoiceDate.getText().toString(),
                                invoiceFlag,
                                invoiceNo,
                                custName,
                                handlerdata.getDwbNoShowFlag(custcode.getText().toString()),
                                // Pickup charges for PAID / FOD
                                // Reason why checking @isFrtBtnVisible is mentioned in above comment
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFuelSurcharge() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getDktBasic() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFov() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getHandling() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFodServiceable() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getCodServiceable() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getOda() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getMisc() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getSubTotal() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getGst() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getGrandTotal() : "",
                                pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getTdsAmount() : ""
                        );*//*
                        if (isPickupInsertedId == -1) {
                            // Error occured while inserting
                            String msg = getResources().getString(R.string.alert_msg_duplicate_sticker);
                            Util.showAlertMessage(PickupRoomActivity.this, "Alert", msg, 0);
                        } else {
                            // INSERT invoice details
                            insertInvoiceDetails();

                            // Booking Slip print
                            // Edit@ 1/17/2019
//                                insertBkgSlipPrinting(totalSticker, imei, "");
                        }
                        // Finish activity if done
                        Util.showAlertMessageAndFinish(PickupRoomActivity.this, "SUCCESS", "Submitted Offline Successfuly", 0);
                    }
                };
            } else {
                // Check frtBtn visibility to make sure charges we are getting is either of PAID or FOD;
                // In case user changes basis to TBB/BOD after entering charges for PAID/ FOD;
                // we do not update values saved in @pickupChargesModel
                int visibility = btnFrtOk.getVisibility();
                boolean isFrtBtnVisible = false;
                if (visibility == View.VISIBLE) {
                    isFrtBtnVisible = true;
                }

                handler.updatePickUpSubmitProposed(
                        custcode.getText().toString(),
                        dwbNo,
                        pincode.getText().toString(),
                        dlybranch.getText().toString(),
                        basis.getSelectedItemPosition() + "",
                        totpkt.getText().toString(),
                        actwt.getText().toString(),
                        chargewt.getText().toString(),
                        freight.getText().toString(),
                        totfrt.getText().toString(),
                        "",
//                            arrayPickUuGood.get(goodscodespi.getSelectedItemPosition()).get(DBHandler_Delivery.good_id),
                        strAttachment, codcheck.toString(),
                        codAmt,
                        permit_Y_N,
                        totalSticker.substring(1, totalSticker.length() - 1),
                        simplifiedList.get(0), branch_name_d.toString(),
//                            strDivisionCode,
                        // Division code
                        getDivisionCode(),
                        cnee_mobile.getText().toString(),
                        "no",
                        mCnor.getText().toString(),
                        mInvoiceValue.getText().toString(),
                        handlerdata.getCustTbbFlag(custdetail),
                        isSoftSticker, "", "",
                        cneeName.getText().toString(), invoiceDate.getText().toString(),
                        handlerdata.getDwbNoShowFlag(custcode.getText().toString()),
                        // Pickup charges for PAID / FOD
                        // Reason why checking @isFrtBtnVisible is mentioned in above comment
                        pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFuelSurcharge() : "",
                        pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getDktBasic() : "",
                        pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFov() : "",
                        pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getHandling() : "",
                        pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getFodServiceable() : "",
                        pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getCodServiceable() : "",
                        pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getOda() : "",
                        pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getMisc() : "",
                        pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getSubTotal() : "",
                        pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getGst() : "",
                        pickupChargesModel == null ? "" : isFrtBtnVisible ? pickupChargesModel.getGrandTotal() : ""
                );

                // Booking Slip print
                // Edit@ 1/17/2019
                updateBkgSlipPrinting(totalSticker);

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
        }
        */
    }

    // Method not in use, commenting below transaction
    private void updateBkgSlipPrinting(String totalSticker) {
/*        handler.updatePickUpSubmitBkgSlipPrint(
                custcode.getText().toString(),
                dwbNo,
                pincode.getText().toString(),
                dlybranch.getText().toString(),
                basis.getSelectedItemPosition() + "",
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
                isSoftSticker,
                cneeName.getText().toString(), invoiceDate.getText().toString()
        );*/
    }

    private void insertBkgSlipPrinting(String totalSticker, String imei, String dwb, String custName,
                                       String payCashCheque, String codYddCheque) {
        String dlyBrnOrIntlBrn = getDlyBrnOrCountryCode(spnIntlCountry.getSelectedItem().toString());

        String sticker = "";
        if (isSoftSticker.equals("Y")) {
            sticker = eStickerNo;
        } else {
            sticker = totalSticker.substring(1, totalSticker.length() - 1);
        }

        bkgSlipViewModel.insertPickUpBkgSlipPrint(new BkgSlip(
                custcode.getText().toString(),
                dwb,
                pincode.getText().toString(),
                dlyBrnOrIntlBrn,
//                basis.getSelectedItemPosition() + 1 + "",
                basis.getSelectedItemPosition() + "",
                totpkt.getText().toString(),
                actwt.getText().toString(),
                chargewt.getText().toString(),
                freight.getText().toString(),
                totfrt.getText().toString(),
                // Note:: Goods code is commented
                "",
//                arrayPickUuGood.get(goodscodespi.getSelectedItemPosition()).get(DBHandler_Delivery.good_id),
                strAttachment,
                codcheck.toString(), codAmt, permit_Y_N,
                sticker,
                "",
                Util.getStringPreferences(PickupRoomActivity.this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""),
                strDivisionCode,
                cnee_mobile.getText().toString(),
                "no",
                mCnor.getText().toString(),
                mInvoiceValue.getText().toString(),
                String.valueOf(lat),
                String.valueOf(lon),
                "NA",
                imei,
                handlerdata.getCustTbbFlag(custdetail, "N"),
                isSoftSticker,
                cneeName.getText().toString(), invoiceDate.getText().toString(),
                custName,
                payCashCheque,
                codYddCheque,
                Util.currentDateObj()
        ));


    /*    handler.insertPickUpBkgSlipPrint(
                custcode.getText().toString(),
                dwb,
                pincode.getText().toString(),
                dlyBrnOrIntlBrn,
//                                    basis.getSelectedItemPosition() + 1 + "",
                basis.getSelectedItemPosition() + "",
                totpkt.getText().toString(),
                actwt.getText().toString(),
                chargewt.getText().toString(),
                freight.getText().toString(),
                totfrt.getText().toString(),
                // Note:: Goods code is commented
                "",
//                arrayPickUuGood.get(goodscodespi.getSelectedItemPosition()).get(DBHandler_Delivery.good_id),
                strAttachment,
                codcheck.toString(), codAmt, permit_Y_N,
                sticker,
                "",
                Util.getStringPreferences(PickupRoomActivity.this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""),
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
                isSoftSticker,
                cneeName.getText().toString(), invoiceDate.getText().toString(),
                custName,
                payCashCheque,
                codYddCheque
        );*/
    }

    public void checkRoundupBeforeSubmit(double lat, double lon, String address) {
        // sHOW IF supplier name visible
        if (supplierName.getVisibility() == View.VISIBLE) {
            if (supplierName.getText().toString().isEmpty()) {
                Toast.makeText(context, "Please enter Supplier Name", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (chargewt.getText().toString().length() == 0) {
            Toast.makeText(context, "Charged WT cannot be left empty", Toast.LENGTH_SHORT).show();
            return;
        } else if (actwt.getText().toString().length() == 0) {
            Toast.makeText(context, "Actual WT cannot be left empty", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedItem = basis.getSelectedItem().toString();
        String tbbFlag = handlerdata.getCustTbbFlag(custdetail, "N");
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

        int frtBtnVisiblity = btnFrtOk.getVisibility();
        boolean isPaidOrFod = false;
        if (frtBtnVisiblity == View.VISIBLE) {
            isPaidOrFod = true;
        }

        // DIV CODE
        String division = (String) mDivCode.getSelectedItem();
        String divCode = "";
        if (division.equals("SUR")) {
            divCode = "21";
        } else if (division.equals("AIR")) {
            divCode = "22";
        } else if (division.equals("GTA")) {
            divCode = "25";
        } else if (division.equals("INTL")) {
            // Below value is intentionally set to 22
//            divCode = "26";
            divCode = "22";
        } else {
            Toast.makeText(context, "Please select Division", Toast.LENGTH_SHORT).show();
            return;
        }

        // For International - COUNTRY, GATEWAY
        String country = "";
        String gateWay = "";
        if (llIntlCountryGateway.getVisibility() == View.VISIBLE) {
            country = (String) spnIntlCountry.getSelectedItem();
            if (country.equalsIgnoreCase(INTL_SELECT_COUNTRY)) {
                Toast.makeText(context, "Please select Country", Toast.LENGTH_SHORT).show();
                return;
            }
            gateWay = (String) spnIntlGateway.getSelectedItem();
            if (gateWay.equalsIgnoreCase(INTL_SELECT_GATEWAY)) {
                Toast.makeText(context, "Please select Gateway", Toast.LENGTH_SHORT).show();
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

        new AsyncTaskSticker_Submit(PickupRoomActivity.this, lat, lon, address,
                cneeName.getText().toString(), invoiceDate.getText().toString(), isPaidOrFod,
                divCode,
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
                supplierName.getText().toString()
        ).execute();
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

    // Method Not in use, transaction commented
    protected void updateInvoiceDetails() {
        if (mInvoiceSingle.isChecked()) {
            String invoiceNo = mSingleInvoiceNo.getText().toString();
            if (!invoiceNo.isEmpty()) {
//                handler.updatePickupInvoice(this, mDwbNoExtra, invoiceNo);
            }
        } else if (mInvoiceDouble.isChecked()) {
            if (mInvoiceSetExtra != null) {
                Iterator itr = mInvoiceSetExtra.iterator();
                while (itr.hasNext()) {
                    if (mDwbNoExtra != null) {
                        String invoiceNo = (String) itr.next();
//                        handler.updatePickupInvoice(this, mDwbNoExtra, invoiceNo);
                    }
                }
            }
        }
    }

    private void showProgressDialog() {
        if (pDialog == null) {
            pDialog = new ProgressDialog(PickupRoomActivity.this);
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
        String String_URL = Util.TestURL(PickupRoomActivity.this);// Test
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_DOCKET_ENTRY_AUTO_27;
        public Context context;
        String resultstickersubmit[];
        public ArrayList<String> values;
        public String result = "", mAddress, cnee = "", invoiceDate = "";
        private String mLatitude, mLongitude, pickupType, gateway, dlyBrnOrIntlCountryCode, supplierName;
        private boolean isPaidOrFod;
        // Extra PICKUP charges
        private String DIV_CODE, FUEL_CHG, DKT_CHG, FOV_CHG, HAND_CHG, FOD_CHG, COD_CHG, ODA_CHG,
                MISC_CHG, TDS_CHG, SDC_CHG, NGT_CHG;

        public AsyncTaskSticker_Submit(Context context, double lat, double lon, String address,
                                       String cneeName, String invoiceDate, boolean isPaidOrFod,
                                       String DIV_CODE, String FUEL_CHG, String DKT_CHG,
                                       String FOV_CHG, String HAND_CHG, String FOD_CHG,
                                       String COD_CHG, String ODA_CHG, String MISC_CHG,
                                       String TDS_CHG, String SDC_CHG, String NGT_CHG,
                                       String gateway, String dlyBrnOrIntlCountryCode, String supplierName) {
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
                envelop = new SoapSerializationEnvelope(
                        SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                new MarshalBase64().register(envelop);


                /*********** Author @Navdeep Singh ***************/
                PropertyInfo pi;
                // NOTE::::::::: ADD BELOW PROPERTIES TO REQUEST

                /**
                 *   Add  INVOICE Json ,
                 *   Note:: Invoice details is temporarily not needed(SENDING BLANK), uncomment if needed
                 */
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

                // EXTRA PICKUP CHARGES - start

//                , string DIV_CODE, string FUEL_CHG, string DKT_CHG, string FOV_CHG, string HAND_CHG,
//                        string FOD_CHG, string COD_CHG, string ODA_CHG, string MISC_CHG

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
                    dwb = spnDocketNo.getSelectedItem().toString();
                } else {
                    dwb = barcodeedit.getText().toString();
                }
                if (pickupType.equals("NEW")) {
                    pi = new PropertyInfo();
                    pi.setName("dwb_no");
                    pi.setValue(dwb);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    String custType = handlerdata.getDwbNoShowFlag(custcode.getText().toString(), "N");
                    if (llDwbDivision.getVisibility() == View.VISIBLE) {
                        custType = "A";
                    }

                    pi = new PropertyInfo();
                    pi.setName("cust_type");
                    pi.setValue(custType);
                    pi.setType(String.class);
                    request.addProperty(pi);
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

//                Log.d(TAG, "doInBackground:====> " + "M:: " + "" + pickupModel.getCnorMobile() + " \n D: " + pickupModel.getDivCode() + "\n I:: " + pickupModel.getInvoiceValue());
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

//                pi = new PropertyInfo();
//                pi.setName("docket_no");
//                Log.d(TAG, "doInBackground: docket_no: " + barcodeedit.getText().toString());
//                pi.setValue(barcodeedit.getText().toString());
//                pi.setType(String.class);
//                request.addProperty(pi);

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
                pi.setValue(dlyBrnOrIntlCountryCode);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("basis");
                Log.d(TAG, "doInBackground: basis: " + basis.getSelectedItemPosition());
                pi.setValue(basis.getSelectedItemPosition());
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

                pi = new PropertyInfo();
                pi.setName("frtPayMode");
                Log.d(TAG, "doInBackground: frtPayMode: " + paymentCashCheque);
                pi.setValue(paymentCashCheque);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("codDdCheque");
                Log.d(TAG, "doInBackground: codyn: " + codDdCheque);
                pi.setValue(codDdCheque);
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
                pi.setValue("");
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

                // e-Sticker condition

                if (isSoftSticker.equals("Y")) {
                    pi.setValue("");
                } else {
                    Log.d(TAG, "doInBackground: from_ser: " + simplifiedList.get(0));
                    pi.setValue(simplifiedList.get(0));
                }
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("aud_user");
                Log.d(TAG, "doInBackground: aud_user: " + ba_code_d);
                pi.setValue(ba_code_d.toString());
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
                        Log.d(TAG, "doInBackground: totalsticker: " + totalSticker.substring(1, totalSticker.length() - 1));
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

                // LOCATIONS fields

//                    ===============================================================================

          /*      GpsLocationTracker tracker = new GpsLocationTracker(Pick_Up_Data_Class.this);
                double lat = tracker.getLatitude();
                double lon = tracker.getLongitude();
                String address = tracker.getUserAddress(lat, lon);*/

                mAddress = (mAddress == null) ? "NA" : mAddress;

                String imei = Util.getStringPreferences(PickupRoomActivity.this, Util.PREFS_IMEI, "");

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

                String tbbFlag = handlerdata.getCustTbbFlag(custdetail, "N");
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
//                    ===========================================================================


                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                Log.d("EResult ==========> ", "" + request.toString());
                HttpTransportSE httpTransport = new HttpTransportSE(String_URL);
                // ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);

                    SoapObject resultSoap = (SoapObject) envelop.bodyIn;

                    // Log.d("D:EmpLoyeCode", "" + resultSoap.toString());

                    resultstickersubmit = resultSoap.getProperty(0).toString().split("\\|");
                    Log.i(TAG, "doInBackground: resultSticker===> " + resultSoap.toString());

                    //Log.d("EResult", "" + result.toString());

                } catch (XmlPullParserException e) {
                    e.printStackTrace();
                }
            } catch (Exception e) {
                SoapFault error = (SoapFault) envelop.bodyIn;
                System.out.println("Error_message : " + e.getMessage());
                Log.e(TAG, "doInBackground: ===========>" + e.getMessage());
                e.printStackTrace();
            }
            return values;
        }

        protected void onPostExecute(ArrayList<String> result1) {
            super.onPostExecute(result1);
            if (PickupRoomActivity.this.isFinishing()) {
                return;
            }
            dismissProgressDialog();
            try {
                if (resultstickersubmit[0].equalsIgnoreCase("SUCCESS")) {
                    String dwb = "";
                    if (resultstickersubmit[3] != null) {
                        dwbNo = resultstickersubmit[3];
                        dwb = resultstickersubmit[3];
                    } else {
                        Toast.makeText(context, "DWB No. not found in server response", Toast.LENGTH_LONG).show();
                    }

                    Log.d(TAG, "onPostExecute: ===========> " + resultstickersubmit.toString());

                    /**
                     *  Note:: Get important info. before Deleting Docket info
                     */
                    String custCode = custcode.getText().toString();
                    String custName = handlerdata.getCustName(custCode, "N");

                    // BKG slip - PRINTING
                    // Edit @ 1/17/2019
                    String imei = Util.getStringPreferences(PickupRoomActivity.this, Util.PREFS_IMEI, "");

                    if (isSoftSticker.equals("Y")) {
                        String[] stickers = resultstickersubmit[2].split(",");
                        eStickerNo = stickers[0];
                    }

                    insertBkgSlipPrinting(simplifiedList.toString(), imei, dwb, custName, paymentCashCheque, codDdCheque);

                    // Delete docket from local DB. to ensure "No duplicacy"
                    pickupViewModel.deletePickUpDivision(dwbNo);
                    //refreshPickupForm();

                    /**
                     *  Uncomment to Activate Printing
                     */
//                    docketSubmittedSuccessfully();

                    // Save in case of e-Sticker
                    if (isSoftSticker.equals("Y")) {
                        saveToDbIfeSticker(resultstickersubmit, custName);
                    }

                    docketSubmitWithoutPrint(dwbNo);

                    // Save all stickers whether e-sticker or Hard copy
//                    saveToDbIfeSticker(resultstickersubmit, custName);

                } else if (resultstickersubmit[0].equalsIgnoreCase("MSG")) {
                    String dwb = "";
                    if (resultstickersubmit[3] != null) {
                        dwbNo = resultstickersubmit[3];
                        dwb = resultstickersubmit[3];
                    } else {
                        Toast.makeText(context, "DWB No. not found in server response", Toast.LENGTH_LONG).show();
                    }

                    // Delete docket from local DB. to ensure "No duplicacy"
                    pickupViewModel.deletePickUpDivision(dwbNo);

                    String custCode = custcode.getText().toString();
                    String custName = handlerdata.getCustName(custCode, "N");
                    // BKG slip - PRINTING
                    // Edit @ 1/17/2019
                    String imei = Util.getStringPreferences(PickupRoomActivity.this, Util.PREFS_IMEI, "");
                    insertBkgSlipPrinting(simplifiedList.toString(), imei, dwb, custName, paymentCashCheque, codDdCheque);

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
                                            docketSubmitWithoutPrint(dwbNo);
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
                Log.d(TAG, "onPostExecute: =================> " + e.getMessage());
                String msg = getResources().getString(R.string.alert_someting_wrong);
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String singleInvoiceNo() {
        String singleInv = mSingleInvoiceNo.getText().toString();
        LinkedHashSet<String> set = new LinkedHashSet<>();
        set.add(singleInv);
        return prepareJsonArrayRequest(barcodeedit.getText().toString(), set).toString();
    }

    private void saveToDbIfeSticker(String[] resultstickersubmit, String custName) {
        // e-Stickers to Print
        String stickers = resultstickersubmit[2];
        if (stickers != null) {
            String[] stickersArr = stickers.split(",");

            for (String sticker : stickersArr) {
                if (!sticker.isEmpty()) {
//                    String dwbNo = barcodeedit.getText().toString();
                    String tbbFlag = handlerdata.getCustTbbFlag(custdetail, "N");
                    String imei = Util.getStringPreferences(PickupRoomActivity.this, Util.PREFS_IMEI, "");

                /*    long id = handler.insertStciker(sticker,
                            dwbNo,
                            custcode.getText().toString(),
                            mCnor.getText().toString(),
                            mInvoiceValue.getText().toString(),
                            pickupBranch,
                            pincode.getText().toString(),
                            cnee_mobile.getText().toString(),
                            dlybranch.getText().toString(),
                            String.valueOf(basis.getSelectedItemPosition()),
                            totpkt.getText().toString(),
                            actwt.getText().toString(),
                            chargewt.getText().toString(),
                            freight.getText().toString(),
                            totfrt.getText().toString(),
                            codcheck.toString(),
                            codcollect.getText().toString(),
                            "",
                            strAttachment,
                            "",
                            ba_code_d.toString(),
                            customSharedPreference.getString("pickupBA", ""),
                            strDivisionCode,
                            "",
                            isSoftSticker,
                            imei,
                            customSharedPreference.getString("pickupBA", ""),
                            tbbFlag,
                            custName
                    );*/

                    estickerViewModel.insertEsticker(new Esticker(
                            sticker,
                            dwbNo,
                            custcode.getText().toString(),
                            mCnor.getText().toString(),
                            mInvoiceValue.getText().toString(),
                            pickupBranch,
                            pincode.getText().toString(),
                            cnee_mobile.getText().toString(),
                            dlybranch.getText().toString(),
                            String.valueOf(basis.getSelectedItemPosition()),
                            totpkt.getText().toString(),
                            actwt.getText().toString(),
                            chargewt.getText().toString(),
                            freight.getText().toString(),
                            totfrt.getText().toString(),
                            codcheck.toString(),
                            codcollect.getText().toString(),
                            "",
                            strAttachment,
                            "",
                            ba_code_d.toString(),
                            customSharedPreference.getString("pickupBA", ""),
                            strDivisionCode,
                            "",
                            isSoftSticker,
                            imei,
                            customSharedPreference.getString("pickupBA", ""),
                            tbbFlag,
                            custName,
                            Util.sqliteCurrentDate()
                    ));
//                    Log.d(TAG, "onPostExecute: INSERT STICKER id ====:: " + id);
                }
            }
        } else {
            Toast.makeText(context, "No e-Stickers received", Toast.LENGTH_SHORT).show();
        }
    }

    public void docketSubmitWithoutPrint(String docketNo) {
        // Delete from local DB
        pickupViewModel.deletePickUpDivision(barcodeedit.getText().toString());

        pickupViewModel.deletePickUpSubmit(barcodeedit.getText().toString());
        // EDIT @ Navdeep Singh
        // DELETE invoice Value
        // Commenting below...invoice not in use
//        handler.deletePickupInvoice(barcodeedit.getText().toString());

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
//                            new PickUp_Summary_Report.GetBkgSlipDetailsFromDbAsync(PickupRoomActivity.this, true).execute();

                            bkgSlipsToPrint();
                        }
                    })
                    .setNegativeButton("E-STICKER", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();

                            // Finish current Activity - WantToFinishActivity(flag) - true
                            // Directly open stickers to print!
//                            new PrintDocketWiseListActivity.GetStickerFromDbAsync(PickupRoomActivity.this,
//                                    docketNo, true).execute();

                            eStickersToPrint(docketNo);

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

                            // Finish current Activity - WantToFinishActivity(flag) - true
                            // Directly open stickers to print!
//                            new PrintDocketWiseListActivity.GetStickerFromDbAsync(PickupNewActivity.this,
//                                    barcodeedit.getText().toString(), true).execute();
                            new PickUp_Summary_Report.GetBkgSlipDetailsFromDbAsync(PickupRoomActivity.this, true).execute();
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

        // NOTE:: Before v1.0.1.0, After SUBMIT redirected to PICKUP_SUMMARY

/*        String title = getResources().getString(R.string.alert_title_pickup_submit);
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
                                Intent intent = new Intent(PickupNewActivity.this, PickUp_Summary_Report.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                intent.putExtra("BRANCH_CODE", branch_name_d);
                                intent.putExtra("BA_CODE", ba_code_d);
                                intent.putExtra("BA_NAME", ba_name_dt);
                                startActivityForResult(intent, REQUEST_PICKUP_SUMMARY_REFRESH);
                            }
                        });
        AlertDialog alertDialog = alertDialogBuilder.create();
        // show it
        alertDialog.show();*/
    }

    private void eStickersToPrint(String dwbNo) {
        ArrayList<Esticker> eStickerLst = new ArrayList<>();
        estickerViewModel.getAllStickersOfDwb(dwbNo).observe(this, estickers -> {
            for (Esticker esticker : estickers) {
                eStickerLst.add(esticker);
            }
            if (eStickerLst.isEmpty()) {
                Toast.makeText(context, "No e-Sticker exists", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(context, PrintStickerWiseListActivity.class);
            intent.putExtra("stickerData", eStickerLst);
            startActivity(intent);
        });
    }

    private void bkgSlipsToPrint() {
        bkgSlipViewModel.getBkgSlips().observe(this, bkgSlips -> {
            ArrayList<BkgSlip> bkgSlipLst = new ArrayList<>();
            for (BkgSlip slip : bkgSlipLst) {
                bkgSlipLst.add(slip);
            }
            if (bkgSlipLst.isEmpty()) {
                Toast.makeText(context, "No Bkg slip exists", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(context, BkgSlipDocketListRoomActivity.class);
            intent.putExtra("bkgSlipData", bkgSlipLst);
            startActivity(intent);
        });
    }

    public void docketSubmittedSuccessfully() {
        pickupViewModel.deletePickUpDivision(barcodeedit.getText().toString());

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
                        Intent intent = new Intent(PickupRoomActivity.this, LivePrintBookingSlip.class);
                        intent.putExtra("brnch_cde", branch_name_d.toUpperCase());
                        intent.putExtra("docket_no", barcodeedit.getText().toString());
                        startActivity(intent);
                        // Finish current Activity
                        PickupRoomActivity.this.finish();
                    }
                })
                .setNegativeButton("NO",
                        new DialogInterface.OnClickListener() {
                            public void onClick(
                                    DialogInterface dialog, int id) {
                                dialog.dismiss();
                                Intent intent = new Intent(PickupRoomActivity.this, PickUp_Summary_Report.class);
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
        spnDocketNo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // At first pos comes -- SELECT DWB --
                if (position > 0) {
                    String selectedDwb = spnDocketNo.getSelectedItem().toString();
                    String divCode = pickupViewModel.getPickupDivision(selectedDwb);
                    if (divCode.equalsIgnoreCase("21")) {
                        mDwbDivType.setText("SUR");
                    } else if (divCode.equalsIgnoreCase("22")) {
                        mDwbDivType.setText("AIR");
                    } else if (divCode.equalsIgnoreCase("25")) {
                        mDwbDivType.setText("GTA");
                    }
//                    else if (divCode.equalsIgnoreCase("26")) {
//                        mDwbDivType.setText("INTL");
//                    }
                } else {
                    mDwbDivType.setText("DIV");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void basisSpinnerItemSelectListener() {
        basis.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, View view,
                                       int position, long id) {

                /**
                 *  Note:: Show Payment type for PAID only condition
                 */
                if (arrayBooking.get(position).equalsIgnoreCase("PAID")) {
                    llPaymentMode.setVisibility(View.VISIBLE);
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

                int itePos = basis.getSelectedItemPosition();
                Log.d(TAG, "onItemSelected:pos::  ===> " + itePos);

                /**
                 *   NOTE:: commented because we are not allowing user to enter DWB NO.
                 */
/*                if (itePos > 0) {
                    if (barcodeedit.getText().toString().isEmpty()) {
                        barcodeedit.requestFocus();
                        Toast.makeText(context, "Please enter Docket No. first", Toast.LENGTH_SHORT).show();
                        basis.setSelection(0);
                        return;
                    }
                }*/
//                if (barcodeedit.getText().toString().length() > 8) {
//                    mCnor.requestFocus();
//                }
                if (arrayBooking.get(position).equalsIgnoreCase("TBB")
                        || arrayBooking.get(position).equalsIgnoreCase("BOD")) {
                    freight.setText("50");
                    totfrt.setText("50");

                    // NOTE:: HIDE frtOk button in case of TBB/BOD
                    btnFrtOk.setVisibility(View.GONE);
                    // NTE:: HIDE btnPreviewPickup button in case of TBB/BOD
//                    btnPreviewPickup.setVisibility(View.GONE);
                    totfrt.setEnabled(true);
                } else if (arrayBooking.get(position).equalsIgnoreCase("PAID") ||
                        arrayBooking.get(position).equalsIgnoreCase("FOD")) {
                    totfrt.setText("");
                    if (arrayDocketNo.size() == 1) {
                        totfrt.setText(arrayDocketNo.get(0).get(DBHandler_Delivery.pickup_totalFRT));
                    }
                    // SHOW freight charges
                    // SHOW pickup preview
                    if (llIntlCountryGateway.getVisibility() != View.VISIBLE) {
                        showFrtChargesAndPickupPreview();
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

                /**
                 *  NOTE:: Below if condition Hide or Unhide freight help Button ..for MSR freight HELP !!
                 */
                if (Util.isNetworkAvailable(context)) {
                    if (strDivisionType.equals("21")) {
//                        if (arrayBooking.get(position).equalsIgnoreCase("PAID") || arrayBooking.get(position).equalsIgnoreCase("FOD")) {
//                        basisType = "PF";
                        String basisCode = String.valueOf(basis.getSelectedItemPosition());
                        if (Integer.parseInt(basisCode) > 0) {
                            new HideUnhideFrtHelpAsync(basisCode).execute();
                        }
//                        }
                    }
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

        // NTE:: Show btnPreviewPickup button to show pickup preview only in case of PAID/TBB
//        btnPreviewPickup.setVisibility(View.VISIBLE);
//        if (freight.getText().toString().isEmpty()) {
//            btnPreviewPickup.setEnabled(false);
//        } else {
//            btnPreviewPickup.setEnabled(true);
//        }

        totfrt.setEnabled(false);
    }

    private class HideUnhideFrtHelpAsync extends AsyncTask<Void, Void, String> {
        private String basisCode;
        String StringUrl = Util.TestURL(PickupRoomActivity.this);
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
                        freightHelp.setVisibility(View.VISIBLE);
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
//                        } else {
//                            Util.showAlertMessage(PickupProposedActivity.this, "Enter valid DWB No", "Please check docket number and try again!", 0);
//                            mRadioGrpInvoiceNo.clearCheck();
//                        }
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
                        //Intent invoiceNo = new Intent(PickupNewActivity.this, PickupInvoiceNoHelperActivity.class);
                        if (mInitInvoice) {
                            Intent invoiceNo = new Intent(PickupRoomActivity.this, PickupProposedMultipleInvoiceActivity.class);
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
                    break;

                case R.id.rbtn_payment_cash:
                    paymentCashCheque = "CA";
                    break;

                default:
                    paymentCashCheque = "";
                    break;
            }
        });
    }


    /*************************************     Button Click Listener            ******************************************/

    private void okButtonClickListener() {
        okcust.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                try {

                    String CustCodeGet = custcode.getText().toString();
                    if (custcode.getText().toString().equals("")) {
//                        custcode.setError("Please Enter Correct Customer Code");
                        Toast.makeText(context, "Please enter valid customer code", Toast.LENGTH_SHORT).show();
                        custcode.requestFocus();
                        custcode.setCursorVisible(true);
                    } else {
                        // SHOW docket no. Spinner list - If docketNo exist for selected custCode
                        // First item in custDockets = -- SELECT DWB --
                        showDocketsAllocatedForCust();

                        Log.d(TAG, "barcodeedit: =============> 4 ");
                        barcodeedit.setEnabled(true);
                        custdetail = custcode.getText().toString();

                        // SHOW broker name field if SUPPL_SHOW flag = Y
                        showSupplierIfFlagY(custdetail);

                        /*Enumeration<String> enumer = custcodehastable.keys();
                        String keyFromTable = (String) enumer.nextElement();*/
                        //Log.e("keyFromTable", custVOList.toString());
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

                                            if (flag.equals("ERROR")) {
                                                Util.showAlertMessage(context, "Alert", custCode, 0);
                                            } else {
                                                Log.d(TAG, "onClick: ============> " + response);
                                                // Customer Synced so that we don't have to Sync again
                                                addCustomerDetailToDb(custCode, flag, custName, tbb, mobile, showDwbNo, suppShow);
                                                onCustCodeValid();
                                            }
                                        } catch (Exception e) {
                                            Util.showAlertMessage(context, "Pickup_3788", e.getMessage(), 0);
                                        }
                                    }
                                }).execute();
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
        });
    }

    private void addCustomerDetailToDb(String custCode, String flag, String custName, String tbb, String mobile,
                                       String showDwbNo, String suppShow) {

        //handlerdata.addCustCode(custCode, flag, tbb, custName.toUpperCase(), mobile, showDwbNo, suppShow,"N","");  // arun
    }

    private void onCustCodeValid() {
        String cnorMob = handlerdata.getCnorMobile(custdetail, "N");
        mCnor.setText(cnorMob);

        strCustFlag = handlerdata.getCustFlag(custdetail, "N");  // custdetail = custcode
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
//                            llIntlCountryGateway.setVisibility(View.VISIBLE);
        mDivCode.setVisibility(View.VISIBLE);
        l108.setVisibility(View.VISIBLE);
        l109.setVisibility(View.VISIBLE);
        layoutFrt.setVisibility(View.VISIBLE);
        /**
         *  Note:: RISK temporarily Gone..Uncomment visibility code
         */
//                            layoutRisk.setVisibility(View.VISIBLE);
        layoutRisk.setVisibility(View.GONE);
        l1010.setVisibility(View.VISIBLE);
        l1015_disc.setVisibility(View.VISIBLE);

        l1011.setVisibility(View.GONE);
        /**
         *  NOTE:: Permit temporarily Gone.. Uncomment below to show
         */
//                            l1012.setVisibility(View.VISIBLE);
        l1012.setVisibility(View.GONE);
        l1013.setVisibility(View.VISIBLE);

        layoutCnorMobile.setVisibility(View.VISIBLE);
        layoutInvoiceValue.setVisibility(View.VISIBLE);
        layoutInvoiceNumber.setVisibility(View.VISIBLE);
//                            llEwayBill.setVisibility(View.VISIBLE);
//                            etEwayBillDate.setVisibility(View.VISIBLE);
        llEwayBill.setVisibility(View.GONE);
        etEwayBillDate.setVisibility(View.GONE);

//                            layoutDivCode.setVisibility(View.VISIBLE);

        int checkBasisNotZero = basis.getSelectedItemPosition() + 1;
        if (checkBasisNotZero == 0) {
            String msg = getResources().getString(R.string.alert_msg_basis_zero_sync_first);
            Util.showAlertMessage(context, "", msg, 0);
        }

        // If bypass customer - inpit DWB No. from user, else already HIDDEN nothing to do
        if (handlerdata.getDwbNoShowFlag(custcode.getText().toString(), "N").equals("Y")) {
            mDwbEntry.setVisibility(View.VISIBLE);
        } else {
            mDwbEntry.setVisibility(View.GONE);
        }
    }

    private void labelButtonClickListener() {
        btnLabel.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                if (supplierName.getVisibility() == View.VISIBLE) {
                    if (supplierName.getText().toString().isEmpty()) {
                        Toast.makeText(context, "Please enter Supplier Name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }

                String codAmnt = codcollect.getText().toString();
                if (cneeName.getText().toString().equalsIgnoreCase("")) {
                    cneeName.setError("Enter CNEE Name");
                    cneeName.requestFocus();
                    cneeName.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() != -1 &&
                        invoiceDate.getText().toString().isEmpty()) {
                    Util.showAlertMessage(PickupRoomActivity.this, "Alert!", "Please select Invoice Date", 0);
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
                else if (codcheck.toString().equalsIgnoreCase("")) {
                    Toast.makeText(context, "Please select COD", Toast.LENGTH_SHORT).show();
                }
                /**
                 *  NOTE:: CNOR mobile is only compulsory with MSR flag = Y
                 */
                else if (mMsrCnorFlag.equalsIgnoreCase("Y") && mCnor.getText().toString().equalsIgnoreCase("")) {
                    mCnor.setError("Enter CNOR mobile");
                    mCnor.requestFocus();
                    mCnor.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (cnee_mobile.getText().toString().equalsIgnoreCase("")) {
                    cnee_mobile.setError("Enter CNEE mobile");
                    cnee_mobile.requestFocus();
                    cnee_mobile.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (mInvoiceValue.getText().toString().equalsIgnoreCase("")) {
                    mInvoiceValue.setError("Enter Declared value");
                    mInvoiceValue.requestFocus();
                    mInvoiceValue.setCursorVisible(true);
                    //serial_y.setChecked(false);
                } else if (codcheck.endsWith("Y") && (codAmnt.isEmpty() || codAmnt.equals("0"))) {
                    codcollect.setError("Enter COD Amount");
                } else if (basis.getSelectedItemPosition() == 0) {
                    Toast.makeText(context, "Please select Basis", Toast.LENGTH_SHORT).show();
                }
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

                    Intent i = new Intent(PickupRoomActivity.this, TabRoomActivity.class);
                    String branch = Util.getStringPreferences(PickupRoomActivity.this, Util.PREFS_SESSION_BRANCH_CODE, "");
                    String baCode = Util.getStringPreferences(PickupRoomActivity.this, Util.PREFS_SESSION_BA_CODE, "");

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
                                strDivisionType = pickupViewModel.getPickupDivision(barcodeedit.getText().toString());
                                if (strDivisionType.equalsIgnoreCase("21")) {
                                    txtDocketType.setText("SUR");
                                } else if (strDivisionType.equalsIgnoreCase("22")) {
                                    txtDocketType.setText("AIR");
                                } else if (strDivisionType.equalsIgnoreCase("25")) {
                                    txtDocketType.setText("GTA");
                                }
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
                                            new HideUnhideFrtHelpAsync(basisCode).execute();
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


    private void consigneeMobileFocusListener() {
        cnee_mobile.setOnFocusChangeListener(new View.OnFocusChangeListener() {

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
                    btnLabel.setTextColor(getResources().getColor(R.color.black));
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
                    btnLabel.setEnabled(true);
                    btnLabel.setTextColor(getResources().getColor(R.color.black));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void invoiceValueFocusListener() {
        mInvoiceValue.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    String invoiceValue = mInvoiceValue.getText().toString();
                    if (invoiceValue.isEmpty()) {
                        Util.showAlertMessage(PickupRoomActivity.this,
                                getResources().getString(R.string.alert_title_invoice_value),
                                getResources().getString(R.string.alert_msg_invoice_value), 0);

//                        mInvoiceValue.setText("");
                        mInvoiceValue.requestFocus();
                    } else if (invoiceValue.equalsIgnoreCase("0")) {
                        Util.showAlertMessage(PickupRoomActivity.this,
                                getResources().getString(R.string.alert_title_invoice_value_empty),
                                getResources().getString(R.string.alert_msg_invoice_value_empty), 0);
                    }
                }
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
                        Util.showAlertAndSetDefaultEtxt(PickupRoomActivity.this, totpkt, title, msg, 0);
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


    //  Touch event for All Edittext - called when touched outside edittext
/*    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if ( v instanceof EditText) {
                Rect outRect = new Rect();
                v.getGlobalVisibleRect(outRect);
                if (!outRect.contains((int)event.getRawX(), (int)event.getRawY())) {
                    v.clearFocus();
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
            }
        }
        return super.dispatchTouchEvent( event );
    }*/

/*    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
//            View v = getCurrentFocus();
            if (barcodeedit instanceof EditText) {
                Rect outRect = new Rect();
                barcodeedit.getGlobalVisibleRect(outRect);
                if (!outRect.contains((int) event.getRawX(), (int) event.getRawY())) {
                    barcodeedit.clearFocus();
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(barcodeedit.getWindowToken(), 0);
                }
            }
        }
        return super.dispatchTouchEvent(event);
    }*/

    private void onSignCaptureClick() {
        Intent intent = new Intent(this, Signature_pickup.class);
        intent.putExtra("heading", "Supplier Signature");
        startActivityForResult(intent, REQ_CAPTURE_SIGN);
    }


    // Added Invoice Date and CNEE name -> Booking Slip changes
    private void initViews() {
        // Cust sign layout
        rlCustSign = findViewById(R.id.rl_cust_sign_capture);
        rlCustSign.setVisibility(View.GONE);
//        rlCustSign.setOnClickListener(v -> onSignCaptureClick());

        // Show supplier name for special cases
        supplierName = findViewById(R.id.etxt_supplier_name);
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

        rgrpCodDdCheque = findViewById(R.id.rgrp_cod_dd_cheque);
        rgrpPaymentType = findViewById(R.id.rgrp_payment_type);

        llCodTypeDdCheque = findViewById(R.id.ll_cod_dd_checque);
        llPaymentMode = findViewById(R.id.ll_payment_mode);
        llCodTypeDdCheque.setVisibility(View.GONE);
        llPaymentMode.setVisibility(View.GONE);

        cneeName = findViewById(R.id.etxt_cnee_name);
        invoiceDate = findViewById(R.id.etxt_invoice_date);
        invoiceDate.setOnClickListener(v -> selectInvoiceDate());

        btnFrtOk = findViewById(R.id.btn_pickup_frt_ok);
        btnFrtOk.setOnClickListener(v -> onFrtOkClick());
        btnFrtOk.setVisibility(View.GONE);

        btnPreviewPickup = findViewById(R.id.btn_preview_pickup);
        btnPreviewPickup.setVisibility(View.GONE);
    }

    private void onFrtOkClick() {
        if (Util.isNetworkAvailable(this)) {
            String frt = freight.getText().toString();

            String tbbFlag = handlerdata.getCustTbbFlag(custdetail, "N");
            String custCode = custcode.getText().toString();
            String basisSelected = (String) basis.getSelectedItem();

            // All Edittext's
            EditText[] et = {cneeName, mCnor, cnee_mobile, totpkt, actwt, chargewt, mInvoiceValue};
            String[] msg = {"CNEE Name", "CNOR mobile", "CNEE mobile", "Total Pkt",
                    "Actual Wt(Kg)", "Charge Wt(Kg)", "Invoice Value"};

            for (int i = 0; i < et.length; i++) {
                if (et[i].getText().toString().isEmpty()) {
                    et[i].setError("Please enter " + msg[i]);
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
                        etPinDly[i].setError("Please enter " + msg[i]);
                        etPinDly[i].requestFocus();
                        return;
                    }
                }
            }

            // BASIS
            if (basisSelected.equals("-- BASIS --")) {
                Toast.makeText(context, "Please select basis", Toast.LENGTH_SHORT).show();
                return;
            }
            String basisVal = "" + basis.getSelectedItemPosition();
            // DIV CODE
            String divCode = getDivisionCode();
            if (divCode.isEmpty()) {
                Toast.makeText(context, "Please select Divsion", Toast.LENGTH_SHORT).show();
                return;
            }
            // ATTACHMENT
            String attachment = (String) spinnerAttachment.getSelectedItem();
            if (attachment.equalsIgnoreCase("-- Select Attachment --")) {
                Toast.makeText(context, "Please select Attachment", Toast.LENGTH_SHORT).show();
                return;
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

            String MBG = "";
            if (mRgpDaccOrAuto.getCheckedRadioButtonId() == R.id.MBG) {
                MBG = "Y";
            }

            String Modes = "";
            String Mode = spinnerMode.getSelectedItem().toString();

            if (Mode.toString().equals("Sur")){
                Modes = "SC";
            }else if (Mode.toString().equals("Air")){
                Modes = "AC";
            }else if (Mode.toString().equals("Rail")){
                Modes = "RC";
            }

            new FreightChargesAsync(this, tbbFlag, custCode, basisVal, divCode, pinCode, fret,
                    chgWt, codValue, totPkt, declaredVal, MBG, Modes, new DelegateStringResponse() {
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
            Log.d(TAG, "parsePickupChargesJsonResponse: ========> " + response);
            JSONObject jObj = new JSONObject(response);
            String flag = jObj.getString("FLAG");
            if (flag.equals("NOTOK")) {
                String msg = jObj.getString("FINAL");
                Util.showAlertMessage(this, "Alert", msg, 0);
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
                String ngtChg = resultObj.getString("NGT_CHG");
                String sdcChg = resultObj.getString("SDC_CHG");
                String misChg = resultObj.getString("MISC_CHG");
                String taxPer = resultObj.getString("TAX_PER");
                String odaDiscount = resultObj.getString("ODA_DISCOUNT");

                // SHOW Charges to user
                Intent intent = new Intent(this, PickupChargesActivity.class);
                intent.putExtra(PickupChargesConstants.CHG_FREIGHT, frt);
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

//                if (s.length() > 0) {
//                    btnPreviewPickup.setEnabled(true);
//                } else {
//                    btnPreviewPickup.setEnabled(false);
//                }

                totfrt.setText("");
                btnPreviewPickup.setVisibility(View.GONE);
                isPreviewViewed = false;
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void selectInvoiceDate() {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            if (mRadioGrpInvoiceNo.getCheckedRadioButtonId() != -1) {
                invoiceCal.set(year, month, dayOfMonth);
                invoiceDate.setText(Util.getFormattedDate(invoiceCal.getTime()));
            } else {
                Util.showAlertMessage(this, "Alert!", "Please select INV No first", 0);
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
        if (division.equals("SUR")) {
            divCode = "21";
        } else if (division.equals("AIR")) {
            divCode = "22";
        } else if (division.equals("GTA")) {
            divCode = "25";
        } else if (division.equals("INTL")) {
            // Below value is intentionally set to 22
            divCode = "22";
        } else {
//            Toast.makeText(context, "Please select Division", Toast.LENGTH_SHORT).show();
            return divCode;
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

    private boolean isBtnPickupSubmitEnabled() {
        return false;
    }

    private String getDlyBrnOrCountryCode(String country) {
        String countryCodeOrDlyBrn = "";
        if (llIntlCountryGateway.getVisibility() == View.VISIBLE) {
            // SET countryCode of selected Country
            List<IntlCountries> countryLst = pickupViewModel.getIntlCountryNames();
            for (int i = 0; i < countryLst.size(); i++) {
                if (countryLst.get(i).getCountryName().equals(country))
                    countryCodeOrDlyBrn = countryLst.get(i).getCountryCode();
            }
        } else {
            countryCodeOrDlyBrn = dlybranch.getText().toString();
        }
        return countryCodeOrDlyBrn;
    }

    private String getGatewayCode(String gateway) {
        String gatewayCode = "";
        List<IntlGateways> intlGateways = pickupViewModel.getIntlGateways();
        for (int i = 0; i < intlGateways.size(); i++) {
            if (intlGateways.get(i).getGatewayName().equals(gateway))
                gatewayCode = intlGateways.get(i).getGatewayCode();
        }
        return gatewayCode;
    }

    private void showDocketsAllocatedForCust() {
        // NOTE:: Condition for showing only those Dockets allocated to Customer
/*        pickupViewModel.getCustwiseDockets(custcode.getText().toString()).observe(this, custDockets -> {
            if (custDockets.size() > 1) {
                llDwbDivision.setVisibility(View.VISIBLE);
                ArrayAdapter dwbAdapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, custDockets);
                dwbAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spnDocketNo.setAdapter(dwbAdapter);
            } else {
                llDwbDivision.setVisibility(View.GONE);
            }
        });*/
    }

    private void showSupplierIfFlagY(String custCode) {
        String supplierFlag = handlerdata.getSupplierFlag(custCode, "N");
        if (supplierFlag.equals("Y")) {
            supplierName.setVisibility(View.VISIBLE);
        } else {
            supplierName.setVisibility(View.GONE);
        }
    }

    private void resetOnCustChange() {
        custcode.setCursorVisible(true);
        custcode.setEnabled(true);
        custcode.setTextColor(Color.DKGRAY);
        l101.setVisibility(View.GONE);
        l104.setVisibility(View.GONE);
        l102.setVisibility(View.GONE);
        l103.setVisibility(View.GONE);
        // l105.setVisibility(View.VISIBLE);
        l106.setVisibility(View.GONE);
        l107.setVisibility(View.GONE);
//                            llIntlCountryGateway.setVisibility(View.VISIBLE);
        mDivCode.setVisibility(View.GONE);
        l108.setVisibility(View.GONE);
        l109.setVisibility(View.GONE);
        layoutFrt.setVisibility(View.GONE);
        l1010.setVisibility(View.GONE);
        l1015_disc.setVisibility(View.GONE);
//         NOTE:: Permit temporarily Gone.. Uncomment below to show
//                            l1012.setVisibility(View.VISIBLE);
        l1013.setVisibility(View.GONE);
        layoutCnorMobile.setVisibility(View.GONE);
        layoutInvoiceValue.setVisibility(View.GONE);
        layoutInvoiceNumber.setVisibility(View.GONE);
        llDwbDivision.setVisibility(View.GONE);
        spnDocketNo.setSelection(0);
        supplierName.setVisibility(View.GONE);
        supplierName.setText("");
    }
}
