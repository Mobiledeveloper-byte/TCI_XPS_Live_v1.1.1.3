package com.tciexp.ba.user.ba.delivery;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Dictionary;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.List;
import java.util.Locale;

import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.MarshalBase64;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import org.xmlpull.v1.XmlPullParserException;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Bitmap.CompressFormat;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.ColorDrawable;
import android.location.Location;
import android.media.ExifInterface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;

import android.telephony.TelephonyManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RadioGroup.OnCheckedChangeListener;
import android.widget.RelativeLayout;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.brahmandai.tciocrengine.ImageMatcherError;
import com.brahmandai.tciocrengine.NetworkMonitor;
import com.brahmandai.tciocrengine.TciImageProcessor;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.vision.CameraSource;
import com.google.android.gms.vision.Detector;
import com.google.android.gms.vision.Frame;
import com.google.android.gms.vision.barcode.Barcode;
import com.google.android.gms.vision.barcode.BarcodeDetector;
import com.google.android.gms.vision.text.Text;
import com.google.android.gms.vision.text.TextBlock;
import com.google.android.gms.vision.text.TextRecognizer;
import com.tciexp.ba.BaseActivity;
import com.tciexp.ba.CustomCamera.CustomCameraActivity;
import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.commons.ProgressDisplay;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.entity.dc_dwb_Class;
import com.tciexp.ba.gps.LocationPlayServiceTracker;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.soap_sync_data.GetAllowGalleryImageAccessSync;
import com.tciexp.ba.tab.pager.DBHandler_Cl;
import com.tciexp.ba.tab.pager.NameVO;
import com.tciexp.ba.tcixps.delevery.FreightCalculatorXPS;
import com.tciexp.ba.tcixps.delevery.simplecropimage.CropImage;
import com.tciexp.ba.user.ba.geo.CheckUnDlyLocationGeofencingHelper;
import com.tciexp.ba.user.ba.geo.GeofenceModel;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupProposedActivity;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import static android.text.TextUtils.isEmpty;

public class Delivery_Data_View_DWS extends BaseActivity implements OnClickListener {
    private static final int REQUEST_CALL_CODE = 101;
    private String latitude, longitude, address, locDate;
    private double lat = 0.0, lon = 0.0;
    private double latitudeDel = 0.0, longitudeDel = 0.0;
    private LocationPlayServiceTracker tracker;
    private ProgressDialog pDialog;
    private ProgressDisplay progressDisplay = new ProgressDisplay();
    //created by dev (4/22/2025)
    private TciImageProcessor processor;
    String GrNumber, fulRemarks;
    boolean HasStamp, HasSignature, verifiedDwb;
    private NetworkMonitor networkMonitor;
    private ProgressDialog progressDialog;

    private static final String STATE_ID_NO = "id";
    private static final String STATE_MR_NO = "mrNo";
    private static final String STATE_MR_DT1 = "mrDate";
    private static final String STATE_MR_AMOUNT1 = "mrAmnt";
    private static final String STATE_COMM_AMT1 = "comAmnt";
    private static final String STATE_DWB_BOOKING_BASIS1 = "basis";
    private static final String STATE_ACTUAL_WEIGHT1 = "actWgt";
    private static final String STATE_CHARGED_WEIGHT1 = "cgtWgt";
    private static final String STATE_TOTAL_PACKETS = "totPckt";
    private static final String STATE_TOTAL_FREIGHT = "totFrght";
    private static final String STATE_COD = "cod";
    private static final String STATE_COD_AMNT = "codAmnt";
    public static final String SHARED_PREFS_DC = "MyDcDistances";

    private static final String STATE_DWB_DETAIL = "codAmnt";
    private String dwbdetaildata[];

    //------------------------------------------
    SoapObject responseBodyRaw, responseBody, table, tableRow;
    ArrayAdapter<String> adapter;
    ArrayAdapter<String> short_adapter;
    ArrayAdapter<String> adapter1;
    ArrayAdapter<String> adapter2;
    ArrayAdapter<String> dc_no_adpt;
    Context context;
    String numeral = null;
    double finalDistance;
    int n = 0;
    Uri mImageCaptureUri = null;
    String idno;
    String DC_Det;
    int TotalFile = 0;
    Date date;
    public static final int REQUEST_CODE_GALLERY = 0x1;
    public static final int REQUEST_CODE_OPEN_CAMERA = 101;
    boolean status = false;
    String datadetail;
    String msgdata;
    static String savealldata;
    double x_axis_rcv, y_axisrcv, x_axis, y_axis;
    LinearLayout dlyto, calldc, totpkt_layout, basislayout, totfrt_layout,
            dly_yesno, dly_remarks, dlystatus, dlvdto, mobilelay, codamtlay,
            fodmrlay, recvamtlay, codcolllay, fodcolllaypodimg, utr, cash_chq, thirdLinear;
    String msg;
    public Bitmap bitmap;
    public static Bitmap podImageBitmap;
    public static boolean backTocameraScreen = false;
    static File mediaFile = null;
    static String messg = "";
    String dchold;
    static String holddwbno = "";
    TextView visibility1, visibility2;
    String simId, tnumber, Imei;
    Spinner dwnconfirmclick, spinner1, spinner2, dcno;
    String dwnconfirmclick_pos = "";
    EditText codamt, fodamt;
    static EditText typename;
    static EditText typemobile;
    static EditText rmks;
    static EditText Shortage_amt;
    static EditText dmg;
    EditText amt_recv, edit_ba_otp, chqdate;
    private Calendar invoiceCal;
    public int codFlag = 1;
    EditText fliprage;
    String cod_amt_dt = "", fod_amt_dt = "";
    static File mediaStorageDir;
    String cod_amount, fod_amount;
    TextView tv_short, tv_detail, pod_imge_textview;
    ArrayList<String> hold = new ArrayList<String>();
    ArrayList<String> hold1 = new ArrayList<String>();
    public ArrayList<String> simplifiedList = new ArrayList<String>();
    public ArrayList<String> imageCaptureOrNot = new ArrayList<String>();
    public ArrayList<String> dwb_list = new ArrayList<String>();
    public ArrayList<String> dwb_listtest = new ArrayList<String>();
    public ArrayList<String> dwb_datadetail = new ArrayList<String>();
    public ArrayList<String> dwb_detail_data = new ArrayList<String>();
    public ArrayList<String> dc_detail_data = new ArrayList<String>();
    List<String> dclist = new ArrayList<String>();
    ArrayList<String> rxps = new ArrayList<String>();
    Hashtable<String, String> hashTabledc = new Hashtable<String, String>();
    String dwnld_dws_data;
    String br_code, ba_dcode, imei;
    static String branch_code = "";
    String ba_rcode = "";
    String ba_rs_name = "";
    String count_tot;
    int myNum = 0;
    int rs1 = 0;
    int chng = 1;
    public Array[][] counts;
    SoapObject array = null;
    SoapObject result = null;
    SoapObject result1;
    SoapObject array1;
    private ImageView imageView;
    String[] detail = new String[]{"OK", "Shortage", "Damage", "Pilferage"};
    String[] doo = new String[]{"D00"};
    String tota_summry;
    String res_dwb;
    String add;
    String clickedItem;
    String clickedItem1;
    String clickeddc;
    String clickeddc_pos = "";
    AlertDialog dialog;
    static String click_data = "";
    String select0, selectall;
    String rahuyl_dwb_data;
    Button dcok, dwbconfirmation, submit, canceldata, btn_otp_resend;
    RadioGroup rgOpinion, codradiogrp, fodradiofrp, cashMode, OTP_ID;
    String imageUrl = "";
    String decodealldata;
    String decodevalue;
    String description = null;
    static String Remarks = "";
    static String Name = "";
    static String Mobile = "";
    String codData = "";
    String fodData = "";
    static String shortamt = "";
    static String damageamt = "";
    String flipragedata = "";
    static String receive_amt = "";
    LinearLayout dly_status_view;
    CheckBox cod_yes, fod_yes;
    static String checkdata_cod = "";
    static String checkdata_fod = "";
    public static int alfa = 1;
    public static final int REQUEST_CHECK_SETTING = 502;
    String dcno_dwb_result;
    LinearLayout dwblayout, okdwb, totpkt_wt, cneeMob_lay, basis_layout, tot_frt_layout,
            dly_y_n, dlyremarks, barcode_layout, lay_otp, lay_ID_or_Otp;
    public static final int MEDIA_TYPE_IMAGE = 1;
    public static final int MEDIA_TYPE_VIDEO = 2;
    int colrg = Color.argb(255, 154, 205, 50);
    // private static final String IMAGE_DIRECTORY_NAME = "XPS_Directory";
    String holdartaxps;
    // private Uri fileUri;
    private File mFileTemp;
    public static final int REQUEST_CODE_TAKE_PICTURE = 0x2;
    public static final int REQUEST_CODE_CROP_IMAGE = 0x3;
    public static String TEMP_PHOTO_FILE_NAME;
    public Dictionary<String, String> dict = new Hashtable<>();
    public static final String DIR_NAME = "XPS_Directory";
    int TAKE_PHOTO_CODE = 0;
    public static int count = 0;
    public String DWB_NO, DWB_NO1, MR_NO, MR_NO1, MR_DT, MR_DT1, MR_AMOUNT;
    public static String MR_AMOUNT1 = "";
    public String COMM_AMT;
    public String COMM_AMT1;
    public String DWB_BOOKING_BASIS;
    public static String DWB_BOOKING_BASIS1 = "";
    public String ACTUAL_WEIGHT;
    public static String ACTUAL_WEIGHT1 = "";
    public String CHARGED_WEIGHT;
    public String CHARGED_WEIGHT1;
    public String TOT_PKGS;
    public static String TOT_PKGS1 = "";
    public static String TOT_FREIGHT;
    public static String TOT_FREIGHT1 = "";
    public static String COD_YN;
    public static String COD_YN1;
    public static String COD_AMT;
    public static String COD_AMT1;

    private String CUST_CODE, CUST_MOB = "";
    Button pendingimage, podScan;
    TextView edtpendingimg, cneeCode, cneeMob, scanText, podText;
    SharedPreferences settings;
    SharedPreferences customSharedPreference, customSharedPreferences;
    List<String> listWithoutDuplicates;
    SimpleCursorAdapter adap;
    private String IdProofImg = "";
    private String CodProofImg = "";
    static String MY_PREFS_NAME = "TCI_PREF";
    LinearLayout l1, l2, l3, l4, l5, l6, l7, l8, l9, l10, l11, l12, l13,
            pendingimagelayout, pending_rah_101, pending_upload_102, llCneeCall, id_proof_img_xps, Cod_proof_img;
    private RelativeLayout rl_click_to_door_img;
    public static ImageView iv_click_to_capture_img, iv_click_to_check_location, id_proof_image, cod_image;
    TextView tv0_tpkt, tv1_twt, tv_cnee_mobile, tv2_basis, tv3_tfrt, tv4_dly_rmk, tv5, tv6,
            tv7, tv8, tv_imageSize, img_title;

    EditText edtUtr, chqNo, bankName;
    Button btnVerifyUPI;
    String as = null;
    String ab = null;

    String dcnodata = null;
    String dwbnodata = null;
    String idget = null;
    DBHandler_Cl dbhand;
    String StringUrl = ""; // test
    private ImageView track_consign, branch, freightCalculator, callCnee;

    String decodehole; // url
    String[] actions = new String[]{"Bookmark", "Subscribe", "Share"};
    DBHandler_Delivery handler;
    StringBuffer details = new StringBuffer();
    boolean isFromdcno = false;
    public static final String TAG = "Delivery_Data_View_DWS";
    RadioButton radioButton_yes, radiocash;
    RadioButton radioButton_no, radiochq;
    String from = "", userType;
    public BarcodeDetector barcodeDetector;
    public BarcodeDetector barcodeDetectorNew;
    private CameraSource cameraSource;
    private boolean podImageValidate = false;
    private boolean passToTakeCamera = true;
    private String docketNoFromImage = "";
    SurfaceView surfaceView;
    RelativeLayout ll_surfaceView;
    TextView tv_barcodeVal;
    // UPI QR for COD collection
    LinearLayout upiQrLayout;
    ImageView ivUpiQr;
    TextView tvUpiQrAmount;
    TextView tvUpiPayStatus;
    TextView tvUpiHint;
    Button btnUpiRefresh;
    UpiPaymentPoller upiPoller;
    /** Docket number whose UPI payment is confirmed; "" if none. */
    String upiPaidDocket = "";
    /** tranId from UPI-QR-INFO for upiTranDocket; goes into the QR "tr" and the status check transactionNo. */
    String upiTranId = "";
    String upiTranDocket = "";
    /** When the QR for upiTranId was created. */
    Date upiTranCreatedAt;
    /** In-flight UPI-QR-INFO call, if any. */
    okhttp3.Call upiQrInfoCall;
    /** Last UPI-QR-INFO error for the current docket, shown under the QR area. */
    String upiQrInfoError = "";
    private int countVal = 0, countAlternate = 0;
    private String OTP_for_verify_delivery, photoCaptureOrNot = "", WheelType;
    private CheckUnDlyLocationGeofencingHelper geofencingHelper;
    private String CNEEMOBILE = "0", FEEDBACK = "", Dc_date, IdProofCompulsory = "", PodProof = "";
    private LocationRequest locationRequest;
    private boolean allowGalleryImage = false;
    private static final int REQUEST_CAMERA = 101;
    private static final int REQUEST_GALLERY = 102;
    private Spinner spin_idProofType;
    private EditText et_idProofNum;
    String finalmsg = "POD Matched";
//    private DocumentProcessor docProcessor;
//    private TciImageProcessor tciImageProcessor;


    /**
     * Shows a UPI QR for the COD amount when payment mode is UPI and the docket has COD > 0.
     */
    private void refreshUpiQr() {
        if (upiQrLayout == null || cashMode == null) return;
        // Shown again below only while the QR is up and we are waiting for payment.
        if (btnUpiRefresh != null) btnUpiRefresh.setVisibility(View.GONE);

        String amount = null;
        // No QR when DLY = N (not delivered): nothing to collect.
        boolean dlyNo = radioButton_no != null && radioButton_no.isChecked();
        if (!dlyNo
                && cod_yes != null && cod_yes.isChecked()
                && !"N".equalsIgnoreCase(COD_YN1)
                && cashMode.getCheckedRadioButtonId() == R.id.UPI_NO) {
            amount = UpiQrHelper.normalizeAmount(codamt.getText().toString());
        }

        if (amount == null) {
            if (upiPoller != null) upiPoller.stop();
            upiQrLayout.setVisibility(View.GONE);
            ivUpiQr.setImageDrawable(null);
            return;
        }

        // Already paid for this docket: show confirmation, no QR, no more API calls.
        if (isUpiPaidForCurrentDocket()) {
            if (upiPoller != null) upiPoller.stop();
            ivUpiQr.setImageDrawable(null);
            ivUpiQr.setVisibility(View.GONE);
            tvUpiHint.setVisibility(View.GONE);
            codamt.setEnabled(false);
            tvUpiQrAmount.setText("\u20B9 " + amount);
            setUpiStatus("Payment received \u2714", "#2E7D32");
            upiQrLayout.setVisibility(View.VISIBLE);
            return;
        }

        // Need a transaction id from UPI-QR-INFO for this docket before the QR can be shown.
        final String docket = holddwbno == null ? "" : holddwbno.trim();
        if (upiTranId.isEmpty() || !docket.equals(upiTranDocket)) {
            if (upiPoller != null) upiPoller.stop();
            ivUpiQr.setImageDrawable(null);
            ivUpiQr.setVisibility(View.GONE);
            tvUpiHint.setVisibility(View.GONE);
            tvUpiQrAmount.setText("\u20B9 " + amount);
            upiQrLayout.setVisibility(View.VISIBLE);
            if (!upiQrInfoError.isEmpty() && upiQrInfoCall == null) {
                setUpiStatus(upiQrInfoError + "\nTap here to try again", "#C62828");
                tvUpiPayStatus.setOnClickListener(v -> {
                    upiQrInfoError = "";
                    refreshUpiQr();
                });
                return;
            }
            tvUpiPayStatus.setOnClickListener(null);
            requestUpiTranId(docket, amount);
            showUpiGenerating();
            return;
        }
        tvUpiPayStatus.setOnClickListener(null);

        Date createdAt = upiTranCreatedAt != null ? upiTranCreatedAt : new Date();
        String upiUrl = UpiQrHelper.buildUpiUrl(amount, upiTranId, docket, CUST_CODE, createdAt);
        Log.d("UPI_QR", upiUrl);
        int sizePx = (int) (220 * getResources().getDisplayMetrics().density);
        Bitmap qr = UpiQrHelper.createQrBitmap(upiUrl, sizePx);
        if (qr == null) {
            if (upiPoller != null) upiPoller.stop();
            upiQrLayout.setVisibility(View.GONE);
            Toast.makeText(context, "Unable to generate UPI QR", Toast.LENGTH_SHORT).show();
            return;
        }
        ivUpiQr.setImageBitmap(qr);
        ivUpiQr.setVisibility(View.VISIBLE);
        tvUpiHint.setVisibility(View.VISIBLE);
        tvUpiQrAmount.setText("\u20B9 " + amount);
        setUpiStatus("Waiting for payment...", "#E65100");
        upiQrLayout.setVisibility(View.VISIBLE);
        if (btnUpiRefresh != null) btnUpiRefresh.setVisibility(View.VISIBLE);

        // Check payment status every 15 sec until SUCCESS (transactionNo = tranId, the QR's "tr").
        upiPoller.start(upiTranId, docket, Double.parseDouble(amount));
    }

    /** Sets the UPI status text in a rounded pill tinted with the same colour. */
    private void setUpiStatus(String text, String colorHex) {
        int color = Color.parseColor(colorHex);
        tvUpiPayStatus.setTextColor(color);
        tvUpiPayStatus.setText(text);
        android.graphics.drawable.GradientDrawable pill = new android.graphics.drawable.GradientDrawable();
        pill.setCornerRadius(50 * getResources().getDisplayMetrics().density);
        pill.setColor((color & 0x00FFFFFF) | 0x1F000000); // ~12% tint of the text colour
        tvUpiPayStatus.setBackground(pill);
    }

    /** When the current UPI-QR-INFO call started, to show elapsed seconds while generating. */
    long upiQrInfoStartedAt;

    /** Updates "Generating UPI QR... Ns" every second while UPI-QR-INFO is in flight. */
    private final Runnable upiGeneratingTicker = new Runnable() {
        @Override
        public void run() {
            showUpiGenerating();
        }
    };

    private void showUpiGenerating() {
        if (tvUpiPayStatus == null) return;
        tvUpiPayStatus.removeCallbacks(upiGeneratingTicker);
        if (upiQrInfoCall == null) return; // finished, refreshUpiQr() has set the status
        long secs = (System.currentTimeMillis() - upiQrInfoStartedAt) / 1000;
        setUpiStatus("Generating UPI QR... " + secs + "s", "#0B63A5");
        tvUpiPayStatus.postDelayed(upiGeneratingTicker, 1000);
    }

    /** Calls UPI-QR-INFO once for the docket; on success stores the tranId and redraws the QR. */
    private void requestUpiTranId(final String docket, final String amount) {
        if (upiQrInfoCall != null) return; // already waiting for this
        String branch = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE, "").trim();
        if (docket.isEmpty() || branch.isEmpty()) {
            upiQrInfoError = docket.isEmpty() ? "Docket number missing" : "Branch code missing, please log in again";
            refreshUpiQr();
            return;
        }
        upiQrInfoError = "";
        upiQrInfoStartedAt = System.currentTimeMillis();
        upiQrInfoCall = UpiQrInfoApi.request(docket, branch, Double.parseDouble(amount), new UpiQrInfoApi.Callback2() {
            @Override
            public void onTranId(String tranId) {
                upiQrInfoCall = null;
                if (isFinishing()) return;
                upiTranId = tranId;
                upiTranDocket = docket;
                upiTranCreatedAt = new Date();
                upiQrInfoError = "";
                refreshUpiQr();
            }

            @Override
            public void onError(String message) {
                upiQrInfoCall = null;
                if (isFinishing()) return;
                upiQrInfoError = "Could not generate UPI QR: " + message;
                refreshUpiQr();
            }
        });
    }

    /** Forget the current tranId so the next UPI QR asks UPI-QR-INFO again. */
    private void resetUpiTranId() {
        if (upiQrInfoCall != null) {
            upiQrInfoCall.cancel();
            upiQrInfoCall = null;
        }
        upiTranId = "";
        upiTranDocket = "";
        upiTranCreatedAt = null;
        upiQrInfoError = "";
    }

    private boolean isUpiPaidForCurrentDocket() {
        return holddwbno != null && !upiPaidDocket.isEmpty() && upiPaidDocket.equals(holddwbno.trim());
    }

    // oncreate START
    @SuppressLint("NewApi")
    protected void onCreate(Bundle savedInstanceState) {
        this.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.delevery_data_layout);
        context = this;
        invoiceCal = Calendar.getInstance();
        invoiceCal.setTimeInMillis(System.currentTimeMillis());

//      setBarcodeDetector();
        StringUrl = Util.TestURL(this);
        //Log.d("onCreate=>","onCreate");
        track_consign = (ImageView) findViewById(R.id.main_consignment_tracking);
        branch = (ImageView) findViewById(R.id.main_branch_locator);
        freightCalculator = (ImageView) findViewById(R.id.main_freight_calculator);
        callCnee = (ImageView) findViewById(R.id.iv_call_cnee);
        tv_imageSize = (TextView) findViewById(R.id.tv_imageSize);

        track_consign.setOnClickListener(this);
        branch.setOnClickListener(this);
        freightCalculator.setOnClickListener(this);
        callCnee.setOnClickListener(this);

        Intent intent = getIntent();

        customSharedPreference = getSharedPreferences(MY_PREFS_NAME, MODE_PRIVATE);
        try {
            branch_code = intent.getExtras().getString("BRANCH_CODE");
            ba_rcode = intent.getExtras().getString("BA_CODE");
            ba_rs_name = intent.getExtras().getString("BA_NAME");
            from = intent.getExtras().getString("from");
        } catch (Exception e) {
            // TODO: handle exception
        }
        //Log.e("onCreate HArman",""+customSharedPreference.getString("723158962.jpg", ""));
        //Log.d("onCreate",branch_code+" : "+ba_rcode+" : "+ba_rs_name);
        ActionBar actionBar = getActionBar();

        actionBar.setIcon(R.drawable.tci_express_logo_main);

        actionBar.show();

        actionBar.setDisplayShowTitleEnabled(false);

        getActionBar().setDisplayHomeAsUpEnabled(true);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));

        TelephonyManager tManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            Imei = Util.imeiQ(this);
            simId = Util.imeiQ(this);
        } else {
            simId = tManager.getSimSerialNumber();
            tnumber = tManager.getLine1Number();
            Imei = tManager.getDeviceId();
        }
        userType = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "");
        radioButton_yes = (RadioButton) findViewById(R.id.like_ramjane_101Button);
        radioButton_no = (RadioButton) findViewById(R.id.dislike_ramjane_102Button);
        radiocash = (RadioButton) findViewById(R.id.cash);
        radiochq = (RadioButton) findViewById(R.id.UPI_NO);
//        cod_amt_dt = null;
//        fod_amt_dt = null;
        spinner1 = (Spinner) findViewById(R.id.spinner_10_rs);
        dwnconfirmclick = (Spinner) findViewById(R.id.spinner_101);
        spinner2 = (Spinner) findViewById(R.id.spinner_ok_short_101);
        dcno = (Spinner) findViewById(R.id.spinner_dcno_1001);
        rmks = (EditText) findViewById(R.id.dlyrem_manual);
        Shortage_amt = (EditText) findViewById(R.id.tv_baxps_1022211);
        typename = (EditText) findViewById(R.id.tv_baxps_rs_1022211);
        typemobile = (EditText) findViewById(R.id.tv_baxps_rsmob_1022211);
        codamt = (EditText) findViewById(R.id.tv_baxps_cod_1022211);
        fodamt = (EditText) findViewById(R.id.tv_baxps_fod_1022211);
        dmg = (EditText) findViewById(R.id.xps1);
        edtpendingimg = (TextView) findViewById(R.id.total_img_101);
        pendingimage = (Button) findViewById(R.id.btn_rs_pndbutton101);
        fliprage = (EditText) findViewById(R.id.xps1_10101_fliprage);
        tv_short = (TextView) findViewById(R.id.tv_baxps_1020211);
        amt_recv = (EditText) findViewById(R.id.tv_amt_1021);
        tv0_tpkt = (TextView) findViewById(R.id.tv_ba_103);
        tv1_twt = (TextView) findViewById(R.id.tv_ba_104);
        tv_cnee_mobile = (TextView) findViewById(R.id.tv_cnee_mobile);
        tv2_basis = (TextView) findViewById(R.id.tv_ba_10301);
        tv3_tfrt = (TextView) findViewById(R.id.tv_ba_10222);
        visibility1 = (TextView) findViewById(R.id.tv_dcno_101);
        // pod_imge_textview = (TextView);
        // findViewById(R.id.ramjane_pod_img_101);
        Util.saveStringPreferences(context, "url", "");
        pending_rah_101 = (LinearLayout) findViewById(R.id.pending_rah_101);
        pending_upload_102 = (LinearLayout) findViewById(R.id.pending_upload_102);
        dwblayout = (LinearLayout) findViewById(R.id.rahul_lay_101);
        okdwb = (LinearLayout) findViewById(R.id.ok_slick);
        cod_yes = (CheckBox) findViewById(R.id.like_rahul_101Button);
        fod_yes = (CheckBox) findViewById(R.id.like_rahul_501Button);
        l11 = (LinearLayout) findViewById(R.id.ok_visibilty_101);
        dlyto = (LinearLayout) findViewById(R.id.rahul_lay_tcixps09876);
        utr = (LinearLayout) findViewById(R.id.linearUPI);
        thirdLinear = (LinearLayout) findViewById(R.id.thirdlinear);
        cash_chq = (LinearLayout) findViewById(R.id.cash_chq);

        pendingimagelayout = (LinearLayout) findViewById(R.id.pending_upload_101);
        btn_otp_resend = (Button) findViewById(R.id.btn_otp_resend);
        submit = (Button) findViewById(R.id.btn_rs_Submit_dwb101);
        podText = findViewById(R.id.PodText);
        canceldata = (Button) findViewById(R.id.btn_rs_Cancel_dwb102);
        dwbconfirmation = (Button) findViewById(R.id.btn_rsok);
        dcok = (Button) findViewById(R.id.btn_visi_102);
        dlyto.setVisibility(View.GONE);
        l1 = (LinearLayout) findViewById(R.id.rahul_lay_tcixps01);
        l12 = (LinearLayout) findViewById(R.id.amt_rec_101);
        l3 = (LinearLayout) findViewById(R.id.rahul_lay_tcixps_rs_011);
        l4 = (LinearLayout) findViewById(R.id.rahul_lay_tcixps_rsmob_011);
        l5 = (LinearLayout) findViewById(R.id.rahul_lay_tcixps_cod_011);
        l6 = (LinearLayout) findViewById(R.id.rahul_lay_tcixps_fod_011);
        l7 = (LinearLayout) findViewById(R.id.xps_rahul_101);
        l8 = (LinearLayout) findViewById(R.id.xps_rahul_501);
        l9 = (LinearLayout) findViewById(R.id.rahul_img_xps);
        id_proof_img_xps = (LinearLayout) findViewById(R.id.id_proof_img_xps);
        Cod_proof_img = (LinearLayout) findViewById(R.id.Cod_proof_im);
        l10 = (LinearLayout) findViewById(R.id.last_layout_101);
        l13 = (LinearLayout) findViewById(R.id.ll_DLY_no_openCamera);
        l13 = (LinearLayout) findViewById(R.id.ll_DLY_no_openCamera);
        iv_click_to_capture_img = (ImageView) findViewById(R.id.iv_click_to_capture_img);
        iv_click_to_check_location = (ImageView) findViewById(R.id.iv_click_to_check_location);
        img_title = (TextView) findViewById(R.id.img_title);
        spin_idProofType = (Spinner) findViewById(R.id.spin_idProof_type);
        et_idProofNum = (EditText) findViewById(R.id.et_id_proof_no);
        podScan = (Button) findViewById(R.id.podScan);

        llCneeCall = findViewById(R.id.ll_call_cnee);
        dly_status_view = (LinearLayout) findViewById(R.id.exception_layout);

        totpkt_wt = (LinearLayout) findViewById(R.id.rahul_lay_102);
        cneeMob_lay = (LinearLayout) findViewById(R.id.cneeMob_lay_10301);
        basis_layout = (LinearLayout) findViewById(R.id.rahul_lay_10301);
        tot_frt_layout = (LinearLayout) findViewById(R.id.rahul_lay_1030201);
        lay_otp = (LinearLayout) findViewById(R.id.lay_otp);
        lay_ID_or_Otp = (LinearLayout) findViewById(R.id.otp_or_id);
        dly_y_n = (LinearLayout) findViewById(R.id.rahul_autotext_1030201);

        dly_remarks = (LinearLayout) findViewById(R.id.lageraho_xps101);
        // edit by Dev
        scanText = findViewById(R.id.scanText);
        cneeCode = (TextView) findViewById(R.id.tv_cnee_code);
        cneeMob = (TextView) findViewById(R.id.tv_cnee_mob);
        edit_ba_otp = (EditText) findViewById(R.id.edit_ba_otp);
        chqdate = (EditText) findViewById(R.id.chqdate);
        chqNo = (EditText) findViewById(R.id.chqNo);
        bankName = (EditText) findViewById(R.id.bankName);
        edtUtr = (EditText) findViewById(R.id.EDT_UPI);
        btnVerifyUPI = findViewById(R.id.VerifyUPI);

        //l1.setVisibility(View.GONE);
        //dlyto.setVisibility(View.VISIBLE);
        //l3.setVisibility(View.VISIBLE);
        //l4.setVisibility(View.VISIBLE);
        ///l5.setVisibility(View.VISIBLE);
        //l6.setVisibility(View.VISIBLE);
        //l7.setVisibility(View.VISIBLE);
        //l8.setVisibility(View.VISIBLE);
        //l9.setVisibility(View.VISIBLE);
        //dlyto.setVisibility(View.GONE);


        dwblayout.setVisibility(View.GONE);
        okdwb.setVisibility(View.GONE);
        dly_status_view.setVisibility(View.GONE);
        l11.setVisibility(View.GONE);

        totpkt_wt.setVisibility(View.GONE);
        basis_layout.setVisibility(View.GONE);
        cneeMob_lay.setVisibility(View.GONE);
        tot_frt_layout.setVisibility(View.GONE);
        dly_y_n.setVisibility(View.GONE);
        cash_chq.setVisibility(View.GONE);
        utr.setVisibility(View.GONE);
        thirdLinear.setVisibility(View.GONE);
        dly_remarks.setVisibility(View.GONE);
        l1.setVisibility(View.GONE);
        dlyto.setVisibility(View.GONE);
        l3.setVisibility(View.GONE);
        l4.setVisibility(View.GONE);
        lay_otp.setVisibility(View.GONE);
        lay_ID_or_Otp.setVisibility(View.GONE);
        l5.setVisibility(View.GONE);
        l6.setVisibility(View.GONE);
        l7.setVisibility(View.GONE);
        l8.setVisibility(View.GONE);
        l9.setVisibility(View.GONE);
        l12.setVisibility(View.GONE);
        l10.setVisibility(View.GONE);
        llCneeCall.setVisibility(View.GONE);
        id_proof_img_xps.setVisibility(View.GONE);
        Cod_proof_img.setVisibility(View.GONE);


        /////   upload pending data///////  arun
        pendingimagelayout.setVisibility(View.GONE);
        pending_rah_101.setVisibility(View.GONE);
        pending_upload_102.setVisibility(View.GONE);


        // amt_recv.setEnabled(false);
        // fod_yes.setEnabled(false);

        imageView = (ImageView) this.findViewById(R.id.image_xps_101);
        id_proof_image = (ImageView) this.findViewById(R.id.id_proof_image);
        cod_image = (ImageView) this.findViewById(R.id.Cod_image);

        rgOpinion = (RadioGroup) findViewById(R.id.radioGender);
        OTP_ID = (RadioGroup) findViewById(R.id.OTP_ID);
        cashMode = (RadioGroup) findViewById(R.id.cashMode);

        surfaceView = findViewById(R.id.surfaceView);
        ll_surfaceView = findViewById(R.id.ll_surfaceView);
        tv_barcodeVal = findViewById(R.id.tv_barcodeVal);
        upiQrLayout = findViewById(R.id.upi_qr_layout);
        ivUpiQr = findViewById(R.id.iv_upi_qr);
        tvUpiQrAmount = findViewById(R.id.tv_upi_qr_amount);
        tvUpiPayStatus = findViewById(R.id.tv_upi_pay_status);
        tvUpiHint = findViewById(R.id.tv_upi_hint);
        btnUpiRefresh = findViewById(R.id.btn_upi_refresh);
        btnUpiRefresh.setOnClickListener(v -> {
            if (upiPoller == null || !upiPoller.isRunning()) return;
            setUpiStatus("Checking payment...", "#0B63A5");
            upiPoller.refreshNow();
        });
        upiPoller = new UpiPaymentPoller(new UpiPaymentPoller.Listener() {
            @Override
            public void onPaymentSuccess(String refNo) {
                // refNo is the tranId; remember the docket it was paid for.
                upiPaidDocket = holddwbno == null ? "" : holddwbno.trim();
                Toast.makeText(context, "UPI payment received", Toast.LENGTH_LONG).show();
                refreshUpiQr();
            }

            @Override
            public void onPaymentPending(String message) {
                setUpiStatus(message, "#E65100");
            }
        });
        codamt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                refreshUpiQr();
            }
        });

        CountImages();
        // created by dev
        processor = new TciImageProcessor(this);
        podScan.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
//                Toast.makeText(context, "Button pressed.. Please wait", Toast.LENGTH_LONG).show();
                podcheck();
//                ImageProcessor();
            }
        });

        btnVerifyUPI.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                String edt_UPI = edtUtr.getText().toString();
                if (edt_UPI != null) {
                    new PickupProposedActivity.VerifyUpiPayment(Delivery_Data_View_DWS.this, edt_UPI).execute();
                } else {
                    Toast.makeText(context, "Please Enter UPI No", Toast.LENGTH_LONG).show();
                }
            }
        });


        chqdate.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                selectChequeDate();
            }
        });

        pendingimage.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                if (Util.isNetworkAvailable(Delivery_Data_View_DWS.this)) {
                    String lat = Util.getStringPreferences(context, Util.PREFS_DELIVERY_LATITUDE, "0.0");
                    if (lat.isEmpty()) lat = "0.0";
                    String lon = Util.getStringPreferences(context, Util.PREFS_DELIVERY_LONGITUDE, "0.0");
                    if (lon.isEmpty()) lon = "0.0";
                    String address = Util.getStringPreferences(context, Util.PREFS_DELIVERY_ADDRESS, "");
                    if (address.isEmpty() || address.equals("NA")) {
                        String geoAddress = Util.getUserAddress(Delivery_Data_View_DWS.this, Double.valueOf(lat), Double.valueOf(lon));
//                        GpsLocationTracker locationTracker = new GpsLocationTracker(Delivery_Data_View_DWS.this);
//                        String geoAddress = locationTracker.getUserAddress(Double.valueOf(lat), Double.valueOf(lon));
                        if (geoAddress == null)
                            address = "NA";
                        else
                            address = geoAddress;
                    }
                    new AsyncTaskUploadPending(context, lat, lon, address).execute();
                } else {
                    String title = getResources().getString(R.string.title_internet_connection);
                    String message = getResources().getString(R.string.check_internet_connection);
                    Util.showAlertMessage(Delivery_Data_View_DWS.this, title, message, R.drawable.wirelessntwrk);
                }
            }
        });

        dwnconfirmclick.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                CUST_MOB = "";
                //Log.e("UtilImage.getStringPreferences(context,","URI : "+UtilImage.getStringPreferences(context,"uri", ""));
                if (Util.getStringPreferences(context, "uri", "").equals("")) {
                    dwnconfirmclick_pos = "" + position;
                    clickedItem = parent.getItemAtPosition(position).toString();
                    holddwbno = clickedItem.toString();
                    if (clickedItem.equalsIgnoreCase("DWB NO")) {
                        l11.setVisibility(View.GONE);
                        // dwblayout.setVisibility(View.GONE);
                        okdwb.setVisibility(View.GONE);
                        totpkt_wt.setVisibility(View.GONE);
                        basis_layout.setVisibility(View.GONE);
                        cneeMob_lay.setVisibility(View.GONE);
                        tot_frt_layout.setVisibility(View.GONE);
                        dly_y_n.setVisibility(View.GONE);
                        rgOpinion.clearCheck();
                        OTP_ID.clearCheck();
                        l1.setVisibility(View.GONE);
                        dlyto.setVisibility(View.GONE);
                        l3.setVisibility(View.GONE);
                        l4.setVisibility(View.GONE);
                        lay_otp.setVisibility(View.GONE);
                        lay_ID_or_Otp.setVisibility(View.GONE);
                        l5.setVisibility(View.GONE);
                        l6.setVisibility(View.GONE);
                        l7.setVisibility(View.GONE);
                        l8.setVisibility(View.GONE);
                        l9.setVisibility(View.GONE);
                        l12.setVisibility(View.GONE);
                        l10.setVisibility(View.GONE);
                        llCneeCall.setVisibility(View.GONE);
                        dly_remarks.setVisibility(View.GONE);
                        dly_status_view.setVisibility(View.GONE);
                        cash_chq.setVisibility(View.GONE);
                        thirdLinear.setVisibility(View.GONE);
                        id_proof_img_xps.setVisibility(View.GONE);

                    } else {

                        totpkt_wt.setVisibility(View.VISIBLE);
                        basis_layout.setVisibility(View.VISIBLE);
                        cneeMob_lay.setVisibility(View.VISIBLE);
                        tot_frt_layout.setVisibility(View.VISIBLE);
                        dly_y_n.setVisibility(View.VISIBLE);
                        rgOpinion.clearCheck();
                        OTP_ID.clearCheck();
                        l1.setVisibility(View.GONE);
                        dlyto.setVisibility(View.GONE);
                        l3.setVisibility(View.GONE);
                        l4.setVisibility(View.GONE);
                        lay_otp.setVisibility(View.GONE);
                        lay_ID_or_Otp.setVisibility(View.GONE);
                        l5.setVisibility(View.GONE);
                        cash_chq.setVisibility(View.GONE);
                        thirdLinear.setVisibility(View.GONE);
                        l6.setVisibility(View.GONE);
                        l7.setVisibility(View.GONE);
                        l8.setVisibility(View.GONE);
                        l9.setVisibility(View.GONE);
                        l12.setVisibility(View.GONE);
                        l10.setVisibility(View.GONE);
                        id_proof_img_xps.setVisibility(View.GONE);
                        Cod_proof_img.setVisibility(View.GONE);
//                        llCneeCall.setVisibility(View.VISIBLE);
                        dly_remarks.setVisibility(View.GONE);
                        dly_status_view.setVisibility(View.GONE);
                        dwb_listtest = handler.getAllNameVO1(clickedItem);
                        // List<dc_dwb_Class> nameVOList =
                        // handler.getAllNameVO1(clickedItem);
                        Log.e("Name_Item", dwb_listtest.toString());

//                        dwbdetaildata = dwb_listtest
//                                .toString().trim()
//                                .split("\\,");

                        Object[] arr = dwb_listtest.toArray();
                        String[] dwbdetaildata = Arrays.copyOf(arr, arr.length, String[].class);

                        if (dwbdetaildata.length < 3) {
                            // Do not initialize if array length small
                            // Cause of crash
                        } else {
                            idno = dwbdetaildata[0].toString();

                            MR_NO = dwbdetaildata[1].toString(); // 0
                            MR_DT1 = dwbdetaildata[2].toString();
                            MR_AMOUNT1 = dwbdetaildata[3].toString();
                            COMM_AMT1 = dwbdetaildata[4].toString();
                            DWB_BOOKING_BASIS1 = dwbdetaildata[5].toString();
                            ACTUAL_WEIGHT1 = dwbdetaildata[6].toString();
                            CHARGED_WEIGHT1 = dwbdetaildata[7].toString();
                            TOT_PKGS1 = dwbdetaildata[8].toString();
                            TOT_FREIGHT1 = dwbdetaildata[9].toString();
                            COD_YN1 = dwbdetaildata[10].toString();
                            COD_AMT1 = dwbdetaildata[11].toString();// 1
                            COD_YN1 = dwbdetaildata[10].toString();
                            COD_AMT1 = dwbdetaildata[11].toString();// 1
                            CUST_CODE = dwbdetaildata[12].toString();
                            CUST_MOB = dwbdetaildata[13].toString();// 1

                            OTP_for_verify_delivery = dwbdetaildata[14].toString();
                            CNEEMOBILE = dwbdetaildata[15].toString();
                            FEEDBACK = dwbdetaildata[16].toString();
                            Dc_date = dwbdetaildata[17].toString();
                            IdProofCompulsory = dwbdetaildata[18].toString();

                            // changes PodProof
                            PodProof = dwbdetaildata[19].toString();
                            WheelType = dwbdetaildata[20].toString();
                            Log.e("Wheel_Item", dwbdetaildata[20].toString());
                            if (PodProof.equals("Y")) {
                                podText.setVisibility(View.VISIBLE);
                                imageView.setVisibility(View.GONE);
                            } else {
//                                submit.setVisibility(View.GONE);
                                podText.setVisibility(View.GONE);
                                imageView.setVisibility(View.VISIBLE);
                            }
                            if (codamt.equals("0")) {
                                thirdLinear.setVisibility(View.GONE);
//                                Cod_proof_img.setVisibility(View.GONE);
                            } else {
                                thirdLinear.setVisibility(View.VISIBLE);
                                Cod_proof_img.setVisibility(View.VISIBLE);
                            }

                        }

                        tv0_tpkt.setText(TOT_PKGS1);
                        tv1_twt.setText(ACTUAL_WEIGHT1);
                        tv_cnee_mobile.setText(CNEEMOBILE);
                        tv2_basis.setText(DWB_BOOKING_BASIS1);
                        tv3_tfrt.setText(TOT_FREIGHT1);
                        fodamt.setText(MR_AMOUNT1);
                        amt_recv.setText(MR_AMOUNT1);
                        cneeCode.setText(CUST_CODE);
                        cneeMob.setText(CUST_MOB.replaceAll("]", ""));

                        fodamt.setEnabled(false);
                        fodamt.setBackgroundResource(R.drawable.shapechange);

                        /**
                         * Data from webservice => DocketDeliveryDetailsData_Vndr
                         *  NEW conditions COD, fod check (V1.0.0.9)
                         */

                        try {
                            // COD Amount
                            if (COD_YN1.equalsIgnoreCase("N")) {
                                codamt.setEnabled(false);
                                cod_yes.setChecked(false);
                                cod_yes.setEnabled(false);
                                codamt.setText("0");
                                thirdLinear.setVisibility(View.GONE);
                                Cod_proof_img.setVisibility(View.GONE);

                            } else {
                                cod_yes.setChecked(true);
                                codamt.setEnabled(true);
                                cod_yes.setEnabled(true);

                                if (COD_AMT1.contains("]")) {
                                    COD_AMT1 = COD_AMT1.replace("]", "");
                                }
                                codamt.setText(COD_AMT1);
                                thirdLinear.setVisibility(View.VISIBLE);
                                Cod_proof_img.setVisibility(View.VISIBLE);
                            }

                            // FOD Amount
                            if (MR_AMOUNT1.equals("0")) {
                                fod_yes.setChecked(false);
                                fod_yes.setEnabled(false);
                            } else {
                                fod_yes.setChecked(true);
                                fod_yes.setEnabled(true);
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        /***  end of condition  *******************/

                        rmks.setText("");
                        typename.setText("");
                        typemobile.setText("");
                        amt_recv.setText("");
                    }
                } else {
                    clickedItem = parent.getItemAtPosition(position).toString();
                    holddwbno = clickedItem.toString();
                    totpkt_wt.setVisibility(View.VISIBLE);
                    basis_layout.setVisibility(View.VISIBLE);
                    cneeMob_lay.setVisibility(View.VISIBLE);
                    tot_frt_layout.setVisibility(View.VISIBLE);
                    dly_y_n.setVisibility(View.VISIBLE);
                    rgOpinion.clearCheck();
                    OTP_ID.clearCheck();
                    l1.setVisibility(View.GONE);
                    dlyto.setVisibility(View.GONE);
                    l3.setVisibility(View.GONE);
                    l4.setVisibility(View.GONE);
                    lay_otp.setVisibility(View.GONE);
                    lay_ID_or_Otp.setVisibility(View.GONE);
                    l5.setVisibility(View.GONE);
                    cash_chq.setVisibility(View.GONE);
                    thirdLinear.setVisibility(View.GONE);
                    l6.setVisibility(View.GONE);
                    l7.setVisibility(View.GONE);
                    l8.setVisibility(View.GONE);
                    l9.setVisibility(View.GONE);
                    l12.setVisibility(View.GONE);
                    l10.setVisibility(View.GONE);
                    id_proof_img_xps.setVisibility(View.GONE);
                    Cod_proof_img.setVisibility(View.GONE);
//                    llCneeCall.setVisibility(View.GONE);
                    dly_remarks.setVisibility(View.GONE);
                    dly_status_view.setVisibility(View.GONE);
                    dwb_listtest = handler.getAllNameVO1(clickedItem);
                    // List<dc_dwb_Class> nameVOList =
                    // handler.getAllNameVO1(clickedItem);
                    Log.e("Name_item1", dwb_listtest.toString());

                    dwbdetaildata = dwb_listtest.toString().trim().split("\\,");

                    ///
//			        NameVO [id=1,
//					MR_NO=479270485,
//					MR_DT1=01-APR-2013,
//					MR_AMOUNT1=0,
//					COMM_AMT1=25,
//					DWB_BOOKING_BASIS1=TBB,
//					ACTUAL_WEIGHT1=15,
//					CHARGED_WEIGHT1=15,
//					TOT_PKGS1=1, `
//					TOT_FREIGHT1=330.34,
//					COD_YN1=Y,
//					COD_AMT1=17607],

                    ///

                    if (dwbdetaildata.length < 3) {
                        // Do not initialize if array length small
                        // Cause of crash
                    } else {
                        idno = dwbdetaildata[0].toString();

                        MR_NO = dwbdetaildata[1].toString(); // 0

                        MR_DT1 = dwbdetaildata[2].toString();
                        MR_AMOUNT1 = dwbdetaildata[3].toString();
                        COMM_AMT1 = dwbdetaildata[4].toString();
                        DWB_BOOKING_BASIS1 = dwbdetaildata[5].toString();
                        ACTUAL_WEIGHT1 = dwbdetaildata[6].toString();
                        CHARGED_WEIGHT1 = dwbdetaildata[7].toString();
                        TOT_PKGS1 = dwbdetaildata[8].toString();
                        TOT_FREIGHT1 = dwbdetaildata[9].toString();
                        COD_YN1 = dwbdetaildata[10].toString();
                        COD_AMT1 = dwbdetaildata[11].toString();
                    }

                    tv0_tpkt.setText(TOT_PKGS1);
                    tv1_twt.setText(ACTUAL_WEIGHT1);
                    tv2_basis.setText(DWB_BOOKING_BASIS1);
                    tv3_tfrt.setText(TOT_FREIGHT1);
                    fodamt.setText(MR_AMOUNT1);
                    amt_recv.setText(MR_AMOUNT1);
                    fodamt.setEnabled(false);
                    fodamt.setBackgroundResource(R.drawable.shapechange);


                    rmks.setText("");
                    typename.setText("");
                    typemobile.setText("");
                    //amt_recv.setText("");
                    if (isFromdcno) {
                        isFromdcno = false;
                    } else
                        visibleAllFieldWithData();
                }
                // CHECK IF, CUST MOBILE NO IS valid....NOT EMPTY
                if (CUST_MOB.length() < 10)
                    llCneeCall.setVisibility(View.GONE);
                else
                    llCneeCall.setVisibility(View.VISIBLE);

                refreshUpiQr();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        imageView.setOnClickListener(v -> {

            FreightCalculatorXPS.hideKeypad(Delivery_Data_View_DWS.this);
            podScan.setVisibility(View.GONE);

            String strAmountReceived = amt_recv.getText().toString().trim();
            String strFodAmount = fodamt.getText().toString().trim();

            double amountReceived = strAmountReceived.isEmpty() ? 0 : Double.parseDouble(strAmountReceived);
            double fodAmount = strFodAmount.isEmpty() ? 0 : Double.parseDouble(strFodAmount);

            // 1. Delivered To Whom validation
            if (typename.getText().toString().trim().isEmpty()) {
                showAlert("Please Type Delivered To Whom");
                highlightField(typename);
                return;
            }

            // 2. OTP validation
            if (OTP_ID.getCheckedRadioButtonId() == R.id.OTP) {
                String enteredOtp = edit_ba_otp.getText().toString().trim();

                if (!OTP_for_verify_delivery.equals("-") && !OTP_for_verify_delivery.equals(enteredOtp)) {
                    showAlert("OTP is not correct!");
                    highlightField(edit_ba_otp);
                    edit_ba_otp.setText("");
                    return;
                }
            }

            // 3. COD validation
            if (cod_yes.isChecked() && codamt.getText().toString().trim().isEmpty()) {
                showAlert("Please Type COD Amount");
                codamt.requestFocus();
                return;
            }

            // 3a. UPI COD payment must be confirmed before delivery
            if (cod_yes.isChecked()
                    && cashMode.getCheckedRadioButtonId() == R.id.UPI_NO
                    && UpiQrHelper.normalizeAmount(codamt.getText().toString()) != null
                    && !isUpiPaidForCurrentDocket()) {
                showAlert("UPI payment not received yet. Please wait for the customer to pay.");
                return;
            }

            // 4. FOD validation
            if (fod_yes.isChecked() && strAmountReceived.isEmpty()) {
                showAlert("Please Type Received Amount");
                amt_recv.requestFocus();
                return;
            }

            // 5. Amount validation (FIXED CONDITION)
            if (amountReceived > fodAmount) {
                showAlert("Received Amount should be Equal or Smaller than FOD amount");
                return;
            }

            // ✅ Final step
            saveAllDataInPref();

            if (allowGalleryImage) {
                openCameraOption(REQUEST_GALLERY);
            } else {
                checkPODImageIsValid();
            }
        });

        cod_image.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                CodProofImg = "COD_Image";
                takePicture();
//                podcheck();
            }
        });


        id_proof_image.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (spin_idProofType.getSelectedItem().toString().equals("Select ID Proof")) {
                    Util.showAlertMessage(context, "", "Please Select Id proof type!", 0);
                    return;
                } else if (isEmpty(et_idProofNum.getText().toString().trim())) {
                    Util.showAlertMessage(context, "", "Please enter Id proof number!", 0);
                    et_idProofNum.requestFocus();
                    et_idProofNum.setError("Please enter Id No.");
                    return;
                } else {
                    IdProofImg = "ID_Proof_Image";
                    takePicture();
//                    podcheck();
                }
            }
        });


        spinner2.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent, View view,
                                       int position, long id) {
                Util.saveIntPreferences(context, "click_data", position);
                click_data = parent.getItemAtPosition(position).toString();

                if (click_data == parent.getItemAtPosition(1).toString()) {

                    dlyto.setVisibility(View.VISIBLE);
                    tv_short.setText("DLVD PKT");
                    dmg.setVisibility(View.GONE);
                    fliprage.setVisibility(View.GONE);
                    Shortage_amt.setVisibility(View.VISIBLE);
                } else if (click_data == parent.getItemAtPosition(2).toString()) {
                    dlyto.setVisibility(View.VISIBLE);
                    dmg.setVisibility(View.VISIBLE);
                    Shortage_amt.setVisibility(View.GONE);
                    tv_short.setText("DMG PKT");
                    fliprage.setVisibility(View.GONE);
                } else if (click_data == parent.getItemAtPosition(3).toString()) {
                    dlyto.setVisibility(View.VISIBLE);
                    dmg.setVisibility(View.GONE);
                    Shortage_amt.setVisibility(View.GONE);
                    tv_short.setText("Pilferage");
                    fliprage.setVisibility(View.VISIBLE);
                    damageamt = fliprage.getText().toString();
                } else {
                    Shortage_amt.setText("");
                    fliprage.setText("");
                    dmg.setText("");
                    dlyto.setVisibility(View.GONE);
                    // Shortage_amt.setText().toString().
                    click_data = parent.getItemAtPosition(position).toString();

                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }

        });

        rgOpinion.setOnCheckedChangeListener(new OnCheckedChangeListener() {

            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // Condition common => If MOBILE no. empty  => call_button.Invisible else call button.VISIBLE
//                llCneeCall.setVisibility(View.VISIBLE);
//                if(CUST_MOB.length() < 10)
//                    llCneeCall.setVisibility(View.GONE);
//                else
//                    llCneeCall.setVisibility(View.VISIBLE);

                switch (checkedId) {
                    case R.id.like_ramjane_101Button:
                        Util.saveBoolPreferences(context, "Y", true);
                        numeral = "Y";
                        dly_status_view.setVisibility(View.VISIBLE);

                        if (PodProof.toString().equals("Y")) {
                            l10.setVisibility(View.VISIBLE);
                        } else {
                            l10.setVisibility(View.GONE);
                        }
                        if (COD_YN1.equals("N") || codamt.getText().toString().equals("0")) {
                            thirdLinear.setVisibility(View.GONE);
                            Cod_proof_img.setVisibility(View.GONE);
                        } else {
                            thirdLinear.setVisibility(View.VISIBLE);
                            Cod_proof_img.setVisibility(View.VISIBLE);
                        }

//                        String DC_NO = dcno.getSelectedItem().toString();
//                        String DWB_NO = dwnconfirmclick.getSelectedItem().toString();
//                        String podStatus = handler.getPODFlag(DC_NO,DWB_NO);
//                        Log.d("POD_FLAG", "POD Flag: " + podStatus);

                        adapter2 = new ArrayAdapter<String>(context, R.layout.simple_spinner, R.id.spinnerTarget_101, doo);
                        spinner1.setAdapter(adapter2);
                        l1.setVisibility(View.VISIBLE);
                        dlyto.setVisibility(View.VISIBLE);
                        l3.setVisibility(View.VISIBLE);
                        l4.setVisibility(View.VISIBLE);
                        cash_chq.setVisibility(View.VISIBLE);

                        if (WheelType.equals("2")) {
                            lay_ID_or_Otp.setVisibility(View.VISIBLE);
                            lay_otp.setVisibility(View.VISIBLE);
                            typemobile.setText(CUST_MOB);
                            typemobile.setEnabled(false);
                        } else {
                            lay_ID_or_Otp.setVisibility(View.GONE);
                            lay_otp.setVisibility(View.GONE);

                        }

                        if (OTP_for_verify_delivery.equals("-")) {
                            lay_otp.setVisibility(View.GONE);
                            edit_ba_otp.setText("");
                            typemobile.setText("");
                            typemobile.setEnabled(true);
                        } else {
                            lay_otp.setVisibility(View.VISIBLE);
                            typemobile.setText(CUST_MOB);
                            typemobile.setEnabled(false);
                        }

//                        thirdLinear.setVisibility(View.VISIBLE);
                        l5.setVisibility(View.VISIBLE);
                        l6.setVisibility(View.VISIBLE);
                        l7.setVisibility(View.VISIBLE);
                        l8.setVisibility(View.VISIBLE);
                        l9.setVisibility(View.VISIBLE);
                        l12.setVisibility(View.VISIBLE);
                        dlyto.setVisibility(View.GONE);
                        dly_remarks.setVisibility(View.VISIBLE);
                        id_proof_img_xps.setVisibility(View.VISIBLE);
                        break;

                    case R.id.dislike_ramjane_102Button:
                        Util.saveBoolPreferences(context, "Y", false);
                        numeral = "N";
                        dbhand = new DBHandler_Cl(context);
                        dly_status_view.setVisibility(View.VISIBLE);
                        StringBuffer decode = new StringBuffer();
                        List<NameVO> namedecoder = dbhand.getAllNameVOdwb();
                        Log.d("namedecoder", namedecoder.toString());
                        for (NameVO name : namedecoder) {
                            decodehole = name.getLastName() + "-" + name.getFirstName();
                            simplifiedList.add(decodehole.toString());
                            imageCaptureOrNot.add(name.getPHOTO_YES_NO());
                            decode.append(
                                    "Id: " + name.getId() + " ,First Name: "
                                            + name.getLastName() + " ,Last Name: "
                                            + name.getFirstName()).append("\n");
                            adapter2 = new ArrayAdapter<String>(context, R.layout.spinner_layout_view, R.id.spinnerTarget, simplifiedList);
                            spinner1.setAdapter(adapter2);
                        }
                        Log.d("Decode", decode.toString());

                        l1.setVisibility(View.GONE);
                        dlyto.setVisibility(View.GONE);
                        l3.setVisibility(View.GONE);
                        l4.setVisibility(View.GONE);
                        lay_otp.setVisibility(View.GONE);
                        l5.setVisibility(View.GONE);
                        cash_chq.setVisibility(View.GONE);
                        thirdLinear.setVisibility(View.GONE);
                        l6.setVisibility(View.GONE);
                        l7.setVisibility(View.GONE);
                        l8.setVisibility(View.GONE);
                        l9.setVisibility(View.GONE);
                        l12.setVisibility(View.GONE);
                        id_proof_img_xps.setVisibility(View.GONE);
                        Cod_proof_img.setVisibility(View.GONE);
//                        l10.setVisibility(View.VISIBLE);     ////////////// arun
                        dly_remarks.setVisibility(View.GONE);
                        break;

                }
                // Hide the UPI QR (and stop status checks) for DLY = N; show it again for Y if UPI is selected.
                refreshUpiQr();
            }
        });

        OTP_ID.setOnCheckedChangeListener(new OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                switch (i) {
                    case R.id.OTP:
                        lay_otp.setVisibility(View.VISIBLE);
                        typemobile.setText(CUST_MOB);
                        break;
                    case R.id.ID:
                        lay_otp.setVisibility(View.GONE);
                        break;
                }
            }
        });

        cashMode.setOnCheckedChangeListener(new OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                // Every time UPI is selected, get a fresh tranId from UPI-QR-INFO.
                if (i == R.id.UPI_NO && !isUpiPaidForCurrentDocket()) resetUpiTranId();
                refreshUpiQr();
                switch (i) {
                    case R.id.cash:
                        utr.setVisibility(View.GONE);
                        btnVerifyUPI.setVisibility(View.GONE);
                        break;

                    case R.id.UPI_NO:
                        // UPI: customer pays via the generated QR, no manual UPI no entry
                        edtUtr.setText("");
                        utr.setVisibility(View.GONE);
                        btnVerifyUPI.setVisibility(View.GONE);
                        break;

                    case R.id.NEFT:
                        utr.setVisibility(View.VISIBLE);
                        btnVerifyUPI.setVisibility(View.GONE);
                }
            }
        });

        spinner1.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(final AdapterView<?> parent, View view, final int position, long id) {

                Util.saveIntPreferences(context, "clickedItem1", position);
                clickedItem1 = parent.getItemAtPosition(position).toString();

                if (clickedItem1.equalsIgnoreCase("D00")) {
                    messg = clickedItem1.toString();
                    Log.d("Hell", messg.toString());
                    l13.setVisibility(View.GONE);

                } else {
                    photoCaptureOrNot = imageCaptureOrNot.get(simplifiedList.indexOf(clickedItem1));
                    // Log.d("val=>",photoCaptureOrNot);
                    String[] mr = clickedItem1.toString().split("\\-");
                    messg = mr[0];

                    if (photoCaptureOrNot.equalsIgnoreCase("PHOTO_YES")) {
                        l13.setVisibility(View.VISIBLE);
                        l10.setVisibility(View.GONE);
                        img_title.setText("Capture " + mr[1] + " Image");
                    } else {
                        l13.setVisibility(View.GONE);
                        l10.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }

        });


        iv_click_to_check_location.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                geofenceXcrp();

                //takePicture();
                //l10.setVisibility(View.VISIBLE);
            }
        });
        iv_click_to_capture_img.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                //geofenceXcrp();

                takePicture();
                //l10.setVisibility(View.VISIBLE);
            }
        });


        if (cod_yes.isChecked()) {
            codFlag = 0;
            checkdata_cod = "Y";
        } else {
            codFlag = 1;
            checkdata_cod = "N";

        }

        if (fod_yes.isChecked()) {
            checkdata_fod = "Y";
        } else {
            checkdata_fod = "N";

        }
        cod_yes.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {

                if (((CheckBox) v).isChecked()) {
                    checkdata_cod = "Y";
                    // Toast.makeText(Delivery_Data_View_DWS.this,
                    // "Bro, try Android :)", Toast.LENGTH_LONG).show();
                } else {
                    checkdata_cod = "N";
                }

            }
        });
        fod_yes.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {

                if (((CheckBox) v).isChecked()) {
                    checkdata_fod = "Y";
                    // Toast.makeText(Delivery_Data_View_DWS.this,
                    // "Bro, try Android :)", Toast.LENGTH_LONG).show();
                } else {
                    checkdata_fod = "N";
                }

            }
        });

        short_adapter = new ArrayAdapter<String>(context, R.layout.spinnerdown,
                R.id.spinnerTarget_909, detail);
        spinner2.setAdapter(short_adapter);

        btn_otp_resend.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                new getOTPforDeliveryVerify(Delivery_Data_View_DWS.this, btn_otp_resend, customSharedPreference.getString("new_branch_code", ""),
                        customSharedPreference.getString("NEW_BA_CODE", ""), clickeddc.toString(), holddwbno.toString()).execute();
            }
        });

        submit.setOnClickListener(new OnClickListener() {
            @SuppressWarnings("deprecation")
            @Override
            public void onClick(View v) {
                try {

                    tracker = new LocationPlayServiceTracker(context);
                    tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
                        @Override
                        public void onConnect(Location lastLocation) {
                            if (lastLocation != null) {
                                lat = lastLocation.getLatitude();
                                lon = lastLocation.getLongitude();
                            }
                            latitude = String.valueOf(lat);
                            longitude = String.valueOf(lon);
                        }
                    };

//                    Toast.makeText(Delivery_Data_View_DWS.this, "Delivery--" +latit +longit, Toast.LENGTH_LONG).show();

                    if (numeral.toString().equalsIgnoreCase("Y")) {
                        if (clickeddc.equalsIgnoreCase("Select DC")) {
                            AlertDialog.Builder builder1 = new AlertDialog.Builder(
                                    context);
                            builder1.setMessage("Please Select Valid DC & DWB No");
                            builder1.setCancelable(true);
                            builder1.setPositiveButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(
                                                DialogInterface dialog, int id) {
                                            dialog.cancel();
                                        }
                                    });

                            AlertDialog alert11 = builder1.create();
                            alert11.show();
                        }
                        Log.d(TAG, "POD Check======>" + chng);


                        if (IdProofCompulsory.equals("Y")) {
                            if (spin_idProofType.getSelectedItem().toString().equals("Select ID Proof")) {
                                Util.showAlertMessage(context, "", "Please Select Id proof type!", 0);
                                return;
                            }
                            if (isEmpty(et_idProofNum.getText().toString().trim())) {
                                Util.showAlertMessage(context, "", "Please enter Id proof number!", 0);
                                return;
                            }
                            File file_idProof = new File(Environment.getExternalStorageDirectory().getAbsolutePath().toString() + "/TCIXPS/" + holddwbno + "ID.jpg");
                            boolean size_idProof = file_idProof.isFile();
                            if (!size_idProof) {
                                Util.showAlertMessage(context, "", "ID Proof image is compulsory!", 0);
                                return;
                            }
                        }

                        // POD image is mandatory: block submit unless a POD image of this DWB is captured and matched
                        if (!"Y".equals(PodProof) && !isPodImageReady()) {
                            Util.showAlertMessage(context, "", "POD image is compulsory! Please capture and scan POD image.", 0);
                            l10.setVisibility(View.GONE);
                            return;
                        }

                        if (Shortage_amt.getText().toString().equals(TOT_PKGS1.toString()) || Shortage_amt.getText().toString().equals("0")) {
                            Shortage_amt.setError("Please input valid short amount.Equal and Zero not applicable");
                            Shortage_amt.requestFocus();
                        } else if (x_axis > y_axis) {
                            Shortage_amt.setError("Please input valid short amount.");
                            Shortage_amt.requestFocus();
                        } else if (x_axis_rcv > y_axisrcv) {
                            amt_recv.setError("Please Type Valid Amount");

//                            amt_recv.requestFocus();
                        } else {
                            nest();

                            if (alfa == 2) {

                                if (isNetworkAvailable(context)) {
                                    String latit = Util.getStringPreferences(context, Util.PREFS_SESSION_LAT, "0.0");
                                    String longi = Util.getStringPreferences(context, Util.PREFS_SESSION_LON, "0.0");
                                    double prefLat = safeParseDouble(latit);
                                    double prefLon = safeParseDouble(longi);

                                    double distance = Util.calculateDistance(lat, lon, prefLat, prefLon);
                                    double distancess = Util.calculateDistan(lat, lon, prefLat, prefLon);
                                    Log.d("dev_lat", latit + longi + "my" + lat + lon);

                                    tracker = new LocationPlayServiceTracker(context);
                                    tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
                                        @Override
                                        public void onConnect(Location lastLocation) {
                                            if (lastLocation != null) {
                                                lat = lastLocation.getLatitude();
                                                lon = lastLocation.getLongitude();
                                            }
                                            latitude = String.valueOf(lat);
                                            longitude = String.valueOf(lon);
                                        }
                                    };

                                    customSharedPreferences = getSharedPreferences(SHARED_PREFS_DC, MODE_PRIVATE);
                                    String distanceForDC = customSharedPreferences.getString("distanceDC", null);
                                    if (distanceForDC == null || distanceForDC.isEmpty()) {
                                        distanceForDC = "0.0";
                                    }

                                    double webServicesDistance;
                                    try {
                                        webServicesDistance = Double.parseDouble(distanceForDC);
                                    } catch (NumberFormatException e) {
                                        Log.e("Error_Parsing", "Invalid number format for distanceDC: " + distanceForDC, e);
                                        webServicesDistance = 0.0; // Fallback to default value.
                                    }

                                    if (webServicesDistance == 0) {
                                        finalDistance = 800;
                                    } else {
                                        finalDistance = webServicesDistance - 40;
                                    }

                                    Toast.makeText(Delivery_Data_View_DWS.this, "Distance Need " + " " + finalDistance + " Current dis " + distancess, Toast.LENGTH_LONG).show();

                                    if (distancess > finalDistance) {
                                        if (userType.equals("B")) {
                                            if (DWB_BOOKING_BASIS1.toString().equals("PAID") || DWB_BOOKING_BASIS1.toString().equals("FOD")) {
                                                if (distance > 0) {
                                                    if (latitude != null) {
                                                        new AsyncTaskUploadRunner(context).execute();
                                                    } else {
                                                        tracker = new LocationPlayServiceTracker(context);
                                                        tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
                                                            @Override
                                                            public void onConnect(Location lastLocation) {
                                                                if (lastLocation != null) {
                                                                    lat = lastLocation.getLatitude();
                                                                    lon = lastLocation.getLongitude();
                                                                }
                                                                latitude = String.valueOf(lat);
                                                                longitude = String.valueOf(lon);
                                                            }
                                                        };
                                                        new AsyncTaskUploadRunner(context).execute();
                                                    }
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
                                                                }
                                                            }).show();

                                                    //Util.showAlertMessage(context, "", "Not a customer location!"+"\nDistance: "+distance+"\nBLocation:"+latitude+","+longitude+"\nCLocation:"+lat+","+lon, 0);
                                                    tracker = new LocationPlayServiceTracker(context);
                                                    tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
                                                        @Override
                                                        public void onConnect(Location lastLocation) {
                                                            if (lastLocation != null) {
                                                                lat = lastLocation.getLatitude();
                                                                lon = lastLocation.getLongitude();
                                                            }
                                                        }
                                                    };
                                                    tracker.stopLocationUpdates();
                                                    return;
                                                }

                                            } else {
                                                if (latitude != null) {
                                                    new AsyncTaskUploadRunner(context).execute();
                                                } else {
                                                    tracker = new LocationPlayServiceTracker(context);
                                                    tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
                                                        @Override
                                                        public void onConnect(Location lastLocation) {
                                                            if (lastLocation != null) {
                                                                lat = lastLocation.getLatitude();
                                                                lon = lastLocation.getLongitude();
                                                            }
                                                            latitude = String.valueOf(lat);
                                                            longitude = String.valueOf(lon);
                                                        }
                                                    };
                                                    new AsyncTaskUploadRunner(context).execute();
                                                }
                                            }
                                        } else {
                                            new AsyncTaskUploadRunner(context).execute();
                                        }
                                    } else {
//                                        Toast.makeText(Delivery_Data_View_DWS.this, "" + distance + "Branched" + branch.toString(), Toast.LENGTH_LONG).show();
                                        Toast.makeText(Delivery_Data_View_DWS.this, "Close DC/NDR at Customer Location.", Toast.LENGTH_SHORT).show();
                                    }

                                } else {
                                    handler.deletedocketid(holddwbno);
                                    AlertDialog alertDialog = new AlertDialog.Builder(context).create();
                                    alertDialog.setTitle("Internet Connection Not Availabe !");
                                    alertDialog.setMessage("Please Check Internet Connection for Upload or!" + " "
                                            + " " + "OK to Save Data");
                                    alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int which) {
                                            //   Log.d("HArman check database", holddwbno+""+handler.deletedocketid(holddwbno));
                                            Delivery_Data_View_DWS.this.finish();
                                        }
                                    });
                                    // Set the Icon for the Dialog
                                    alertDialog.setIcon(R.drawable.ntw);
                                    alertDialog.show();
                                }
                            } else {
//                                Toast.makeText(context, "Please On Location", Toast.LENGTH_SHORT).show();
                            }
                        }
                    } else {
                        //if delivery no
                        nest();

                        tracker = new LocationPlayServiceTracker(context);
                        tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
                            @Override
                            public void onConnect(Location lastLocation) {

                                if (lastLocation == null) {
                                    Toast.makeText(context, "Unable to fetch location", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                lat = lastLocation.getLatitude();
                                lon = lastLocation.getLongitude();

                                latitude = String.valueOf(lat);
                                longitude = String.valueOf(lon);

                                Toast.makeText(Delivery_Data_View_DWS.this,
                                        "CurrentLatLon: " + latitude + "," + longitude,
                                        Toast.LENGTH_LONG).show();

                                if (alfa == 2) {
                                    if (isNetworkAvailable(context)) {

                                        String prefLatStr = Util.getStringPreferences(context, Util.PREFS_SESSION_LAT, "0.0");
                                        String prefLonStr = Util.getStringPreferences(context, Util.PREFS_SESSION_LON, "0.0");

                                        double prefLat = safeParseDouble(prefLatStr);
                                        double prefLon = safeParseDouble(prefLonStr);

                                        double distance = Util.calculateDistance(lat, lon, prefLat, prefLon);

                                        Toast.makeText(Delivery_Data_View_DWS.this,
                                                "Distance: " + distance,
                                                Toast.LENGTH_LONG).show();

                                        if (distance > 0) {
                                            new AsyncTaskUploadRunner(context).execute();
                                        } else {
                                            Util.showAlertMessage(context, "", "Not a customer location!", 0);
                                        }

                                    } else {
                                        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
                                        alertDialog.setTitle("Internet Connection Not Available!");
                                        alertDialog.setMessage("Please Check Internet Connection!");
                                        alertDialog.setButton("OK", (dialog, which) -> {
                                            Delivery_Data_View_DWS.this.finish();
                                            saveAllDataInPref();
                                            addpendingImage();
                                        });
                                        alertDialog.setIcon(R.drawable.ntw);
                                        alertDialog.show();
                                    }
                                }
                            }
                        };
                    }

                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        });


        canceldata.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                backButtonHandler();

            }
        });


        if (!isDeviceSupportCamera()) {
            Toast.makeText(getApplicationContext(),
                    "Sorry! Your device doesn't support camera",
                    Toast.LENGTH_LONG).show();
            // will close the app if the device does't have camera
            finish();
        }
        try {
            getDataFromDB();
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();

        }

        dcno.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent, View view,
                                       int position, long id) {
                // Calling cnee
                llCneeCall.setVisibility(View.GONE);
                CUST_MOB = "";

                //Log.e(UtilImage.getStringPreferences(context,+"URI : "+UtilImage.getStringPreferences(context,"uri", ""));
                if (Util.getStringPreferences(context, "uri", "").equals("")) {
                    clickeddc = parent.getItemAtPosition(position).toString();
                    clickeddc_pos = "" + position;
                    if (clickeddc == parent.getItemAtPosition(0).toString()) {
                        l11.setVisibility(View.GONE);
                        dwblayout.setVisibility(View.GONE);
                        okdwb.setVisibility(View.GONE);
                        // pendingimagelayout.setVisibility(View.GONE);

                    } else {

                        pendingimagelayout.setVisibility(View.GONE);
                        pending_rah_101.setVisibility(View.GONE);
                        pending_upload_102.setVisibility(View.GONE);
                        totpkt_wt.setVisibility(View.GONE);
                        basis_layout.setVisibility(View.GONE);
                        cneeMob_lay.setVisibility(View.GONE);
                        tot_frt_layout.setVisibility(View.GONE);
                        dly_y_n.setVisibility(View.GONE);
                        dly_remarks.setVisibility(View.GONE);
                        l1.setVisibility(View.GONE);

                        dlyto.setVisibility(View.GONE);
                        l3.setVisibility(View.GONE);
                        l4.setVisibility(View.GONE);
                        lay_otp.setVisibility(View.GONE);
                        l5.setVisibility(View.GONE);
                        cash_chq.setVisibility(View.GONE);
                        thirdLinear.setVisibility(View.GONE);
                        l6.setVisibility(View.GONE);
                        l7.setVisibility(View.GONE);
                        l8.setVisibility(View.GONE);
                        l9.setVisibility(View.GONE);
                        l12.setVisibility(View.GONE);
                        l10.setVisibility(View.GONE);
                        llCneeCall.setVisibility(View.GONE);
                        l11.setVisibility(View.GONE);
                        id_proof_img_xps.setVisibility(View.GONE);
                        Cod_proof_img.setVisibility(View.GONE);
                        // okdwb.setVisibility(View.GONE);
                        dwblayout.setVisibility(View.VISIBLE);
                        dly_status_view.setVisibility(View.GONE);


                        dwb_list = handler.getAllNameVO(clickeddc);
                        dwb_list.add(0, "DWB NO");
                        //dwb_list.set(1, "162058304");
                        adapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, dwb_list);
                        adapter.setDropDownViewResource(android.R.layout.simple_list_item_checked);
                        dwnconfirmclick.setAdapter(adapter);

                        //Log.e("dwb_list",dwb_list.toString());
                        // dwblayout.setVisibility(View.VISIBLE);
                        okdwb.setVisibility(View.GONE);

                    }

                } else {
                    clickeddc = parent.getItemAtPosition(position).toString();
                    pendingimagelayout.setVisibility(View.GONE);
                    pending_rah_101.setVisibility(View.GONE);
                    pending_upload_102.setVisibility(View.GONE);
                    totpkt_wt.setVisibility(View.GONE);
                    basis_layout.setVisibility(View.GONE);
                    cneeMob_lay.setVisibility(View.GONE);
                    tot_frt_layout.setVisibility(View.GONE);
                    dly_y_n.setVisibility(View.GONE);
                    dly_remarks.setVisibility(View.GONE);
                    l1.setVisibility(View.GONE);
                    dlyto.setVisibility(View.GONE);
                    l3.setVisibility(View.GONE);
                    l4.setVisibility(View.GONE);
                    lay_otp.setVisibility(View.GONE);
                    l5.setVisibility(View.GONE);
                    cash_chq.setVisibility(View.GONE);
                    thirdLinear.setVisibility(View.GONE);
                    l6.setVisibility(View.GONE);
                    l7.setVisibility(View.GONE);
                    l8.setVisibility(View.GONE);
                    l9.setVisibility(View.GONE);
                    l12.setVisibility(View.GONE);
                    l10.setVisibility(View.GONE);
                    llCneeCall.setVisibility(View.GONE);
                    l11.setVisibility(View.GONE);
                    id_proof_img_xps.setVisibility(View.GONE);
                    Cod_proof_img.setVisibility(View.GONE);
                    // okdwb.setVisibility(View.GONE);
                    dwblayout
                            .setVisibility(View.VISIBLE);
                    dly_status_view
                            .setVisibility(View.GONE);


                    dwb_list = handler
                            .getAllNameVO(clickeddc);
                    dwb_list.add(0, "DWB NO");
                    adapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, dwb_list);
                    adapter.setDropDownViewResource(android.R.layout.simple_list_item_checked);
                    dwnconfirmclick.setAdapter(adapter);

                    Log.e("dwb_list", dwb_list.toString());
                    // dwblayout.setVisibility(View.VISIBLE);
                    okdwb.setVisibility(View.GONE);
                    isFromdcno = true;
                    String clickPos = Util.getStringPreferences(context, "dwnconfirmclick_pos", "");
                    if (clickPos.isEmpty()) {
                        finish();
                    } else {
                        dwnconfirmclick.setSelection(Integer.parseInt(clickPos));
                    }
                    //dwblayout.setVisibility(View.VISIBLE);
                }


            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }

        });

        // Change by harman on 25 march 2015\
        Shortage_amt.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // TODO Auto-generated method stub

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
                // TODO Auto-generated method stub

            }

            @Override
            public void afterTextChanged(Editable s) {
                // TODO Auto-generated method stub
                String str_dlevrdPacket = Shortage_amt.getText().toString().trim();
                String str_totalPacket = tv0_tpkt.getText().toString().trim();
                int int_dlevrdPacket = 0;
                int int_totalPacket = 0;

                try {
                    int_dlevrdPacket = Integer.parseInt(str_dlevrdPacket);
                    int_totalPacket = Integer.parseInt(str_totalPacket);
                    if (int_dlevrdPacket >= int_totalPacket || int_dlevrdPacket <= 0) {
                        AlertDialog.Builder alertDialog = new AlertDialog.Builder(
                                Delivery_Data_View_DWS.this);
                        // Setting Dialog Title
                        alertDialog.setTitle("Error");
                        // Setting Dialog Message
                        alertDialog.setMessage("Shortage packet should be less than total packet and not equal to 0");
                        // Setting Icon to Dialog

                        // Setting Positive "Yes" Button
                        alertDialog.setPositiveButton("OK",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.dismiss();
                                        Shortage_amt.setText("");
                                    }
                                });
                        // Setting Negative "NO" Button

                        // Showing Alert Message
                        alertDialog.show();
                    }
                } catch (Exception e) {
                    // TODO: handle exception
                }
            }
        });

        //saveAllDataInPref();

        // galleryPermission
        getAllowGalleryForGetPODImg();

    }


    /**
     * True only when a POD image captured for the currently selected DWB exists on disk
     * and it has passed the POD scan/match.
     */
    private boolean isPodImageReady() {
        String path = Util.getStringPreferences(context, "opd_url", "");
        if (path == null || path.isEmpty() || holddwbno == null) return false;
        File pod = new File(path);
        if (!pod.isFile() || pod.length() == 0) return false;
        if (!pod.getName().equals(holddwbno + ".jpg")) return false;
        return "POD Image Matched".equals(scanText.getText().toString());
    }

    private void selectChequeDate() {
        int year = invoiceCal.get(Calendar.YEAR);
        int month = invoiceCal.get(Calendar.MONTH);
        int dayOfMonth = invoiceCal.get(Calendar.DAY_OF_MONTH);

        // Create a DatePickerDialog and set the dateSetListener
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, dateSetListener, year, month, dayOfMonth);
        datePickerDialog.show();
    }

    private double safeParseDouble(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private DatePickerDialog.OnDateSetListener dateSetListener = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            // Update the calendar with the selected date
            invoiceCal.set(year, month, dayOfMonth);

            // Set the formatted date to the EditText
            chqdate.setText(Util.getFormattedDate(invoiceCal.getTime()));
        }
    };


    private void geofenceXcrp() {
        // Init Geofence helper
        geofencingHelper = new CheckUnDlyLocationGeofencingHelper(this);
//        Toast.makeText(this, "Day started", Toast.LENGTH_SHORT).show();
        String pickupBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        String lat = Util.getStringPreferences(this, Util.PREFS_SESSION_LAT, "0.0");
        String lon = Util.getStringPreferences(this, Util.PREFS_SESSION_LON, "0.0");

        geofencingHelper.addGeofence(new GeofenceModel(pickupBrn, Double.valueOf(lat), Double.valueOf(lon)));
    }

    public void TackImageFromGeofence(Context context, String a) {
        captureImgShowForUnDLY(a);
    }

    public void captureImgShowForUnDLY(String val) {
        if (val.equalsIgnoreCase("NO")) {
            iv_click_to_check_location.setVisibility(View.VISIBLE);
        } else {
            iv_click_to_check_location.setVisibility(View.GONE);
            iv_click_to_capture_img.performClick();
        }
    }

    private void showAlert(String message) {
        new AlertDialog.Builder(this)
                .setMessage(message)
                .setCancelable(true)
                .setPositiveButton("OK", (dialog, id) -> dialog.dismiss())
                .show();
    }

    private void highlightField(EditText field) {
        field.requestFocus();
        field.setBackgroundResource(R.drawable.shapechange);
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


    private boolean isScannedDwbNoValid() {
        // Scan dwb No.
        return false;
    }

    private void setBarcodeDetector() {
        barcodeDetector = new BarcodeDetector.Builder(this)
                .setBarcodeFormats(Barcode.ALL_FORMATS | Barcode.QR_CODE)
                .build();
    }

    private String scannedBarcodeInImg(Bitmap bitmap) {
        if (isBarcodeDetectorOperational()) {
            return decodeBarcode(detectBarcode(bitmap));
        }
        return "";
    }

    private boolean isBarcodeDetectorOperational() {
        if (!barcodeDetector.isOperational()) {
            Toast.makeText(context, "Could not set up detector", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private SparseArray<Barcode> detectBarcode(Bitmap bitmap) {
        Frame frame = new Frame.Builder()
                .setBitmap(bitmap)
                .build();
        return barcodeDetector.detect(frame);
    }

    private String decodeBarcode(SparseArray<Barcode> barcodes) {
        if (barcodes.size() == 0) {
//            Toast.makeText(context, "", Toast.LENGTH_SHORT).show();
            return "";
        }
        Barcode barcode = barcodes.valueAt(0);
        return barcode.rawValue;
    }

    @Override
    public void onClick(View v) {
        if (v == track_consign) {
            Intent tr = new Intent(Delivery_Data_View_DWS.this, TciExpressConsignmentTracking.class);
            startActivity(tr);
        } else if (v == branch) {
            Intent tr = new Intent(Delivery_Data_View_DWS.this, TciExpressBranchLocator.class);
            startActivity(tr);
        } else if (v == freightCalculator) {
//            Intent tr = new Intent(Delivery_Data_View_DWS.this, TciExpressFreightCalculator.class);
            Intent tr = new Intent(this, MsrHelpEnquiryActivity.class);
            tr.putExtra("baName", Util.getStringPreferences(context,
                    Util.PREFS_SESSION_BA_NAME, ""));
            tr.putExtra("branch", Util.getStringPreferences(context,
                    Util.PREFS_SESSION_BRANCH_CODE, ""));
            tr.putExtra("baCode", Util.getStringPreferences(context,
                    Util.PREFS_SESSION_BA_CODE, ""));
            startActivity(tr);
        } else if (v == callCnee) {
            checkIfUserHasPermission();

//            Intent intent = new Intent(this, CallPhoneNoActivity.class);
//            intent.putExtra(CallPhoneNoActivity.EXTRAS_MOBILE_NO, CUST_MOB);
//            startActivity(intent);
        }
    }

    private void checkIfUserHasPermission() {
        int permissionStatus = ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE);
        if (permissionStatus == PackageManager.PERMISSION_GRANTED) {
            startCalling();
        } else {
            askUserForCallingPermission();
        }
    }

    private void askUserForCallingPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALL_CODE) {
            startCalling();
        }
    }

    private void startCalling() {
        int responseCode = ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE);
        if (responseCode == PackageManager.PERMISSION_GRANTED) {
//            Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode("9643276226,372306")));
            Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode(CUST_MOB)));
            startActivity(intent);
        } else {
            Util.showAlertMessage(this, "Note:", "You should provide necessary " +
                    "permission for Calling Phone Number", 0);
        }
    }


    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString(STATE_ID_NO, idno);
        outState.putString(STATE_MR_NO, MR_NO);
        outState.putString(STATE_MR_DT1, MR_DT1);
        outState.putString(STATE_MR_AMOUNT1, MR_AMOUNT1);
        outState.putString(STATE_COMM_AMT1, COMM_AMT1);
        outState.putString(STATE_DWB_BOOKING_BASIS1, DWB_BOOKING_BASIS1);
        outState.putString(STATE_ACTUAL_WEIGHT1, ACTUAL_WEIGHT1);
        outState.putString(STATE_CHARGED_WEIGHT1, CHARGED_WEIGHT1);
        outState.putString(STATE_TOTAL_PACKETS, TOT_PKGS1);
        outState.putString(STATE_TOTAL_FREIGHT, TOT_FREIGHT1);
        outState.putString(STATE_COD, COD_YN1);
        outState.putString(STATE_COD_AMNT, COD_AMT1);

        outState.putStringArray(STATE_DWB_DETAIL, dwbdetaildata);

        // Always call the superclass so it can save the view hierarchy state
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        // Always call the superclass so it can restore the view hierarchy
        super.onRestoreInstanceState(savedInstanceState);

        idno = savedInstanceState.getString(STATE_ID_NO);
        MR_NO = savedInstanceState.getString(STATE_MR_NO);
        MR_DT1 = savedInstanceState.getString(STATE_MR_DT1);
        MR_AMOUNT1 = savedInstanceState.getString(STATE_MR_AMOUNT1);
        COMM_AMT1 = savedInstanceState.getString(STATE_COMM_AMT1);
        DWB_BOOKING_BASIS1 = savedInstanceState.getString(STATE_DWB_BOOKING_BASIS1);
        ACTUAL_WEIGHT1 = savedInstanceState.getString(STATE_ACTUAL_WEIGHT1);
        CHARGED_WEIGHT1 = savedInstanceState.getString(STATE_CHARGED_WEIGHT1);
        TOT_PKGS1 = savedInstanceState.getString(STATE_TOTAL_PACKETS);
        TOT_FREIGHT1 = savedInstanceState.getString(STATE_TOTAL_FREIGHT);
        COD_YN1 = savedInstanceState.getString(STATE_COD);
        COD_AMT1 = savedInstanceState.getString(STATE_COD_AMNT);

        dwbdetaildata = savedInstanceState.getStringArray(STATE_DWB_DETAIL);
    }

    private boolean isDeviceSupportCamera() {
        if (getApplicationContext().getPackageManager().hasSystemFeature(
                PackageManager.FEATURE_CAMERA)) {
            // this device has a camera
            return true;
        } else {
            // no camera on this device
            return false;
        }
    }

    private void addpendingImage() {
        File f = null;
        String state = Environment.getExternalStorageState();
        savealldata = holddwbno.toString() + "|"
                + TOT_PKGS1.toString() + "|" + ACTUAL_WEIGHT1.toString()
                + "|" + DWB_BOOKING_BASIS1.toString() + "|"
                + TOT_FREIGHT1.toString() + "|" + messg.toString() + "|"
                + Remarks.toString() + "|" + click_data.toString()
                + "|" + shortamt.toString() + "|"
                + damageamt.toString() + "|"
                + Name.toString() + "|"
                + Mobile.toString() + "|"
                + checkdata_cod.toString() + "|" + checkdata_fod.toString()
                // + "|" + codamt.getText().toString() + "|" + MR_AMOUNT1 + "|"
                + receive_amt + "|" + damageamt + "|" + "|" + branch_code + "|" + holddwbno.toString();

        Log.d("HOL", savealldata);

        //savealldata=savealldata.replaceAll("|","~");
        TEMP_PHOTO_FILE_NAME = holddwbno + ".jpg";
        Editor editor = customSharedPreference.edit();
        editor.putString(TEMP_PHOTO_FILE_NAME, savealldata);
        editor.putString(TEMP_PHOTO_FILE_NAME + "_DC", clickeddc.toString());
        editor.commit();

        if (Environment.MEDIA_MOUNTED.equals(state)) {
            // File path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);


            //mFileTemp = new File(extStorageDirectory, TEMP_PHOTO_FILE_NAME);
            try {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                Bitmap largeIcon = BitmapFactory.decodeResource(getResources(), R.drawable.ic_launcher);
                largeIcon.compress(Bitmap.CompressFormat.JPEG, 40, bytes);

                //you can create a new file name "test.jpg" in sdcard folder.
                f = new File(Environment.getExternalStorageDirectory()
                        + "/TCIXPS" + File.separator + TEMP_PHOTO_FILE_NAME);
                f.createNewFile();
                //write the bytes in file
                FileOutputStream fo = new FileOutputStream(f);
                fo.write(bytes.toByteArray());

                // remember close de FileOutput
                fo.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            // mFileTemp = new
            // File(Environment.getExternalStorageDirectory().getAbsolutePath()+"/Android/data/"+getApplicationContext().getPackageName()+"/files/Receipt",
            // TEMP_PHOTO_FILE_NAME);
        } else {
            mFileTemp = new File(getFilesDir(), TEMP_PHOTO_FILE_NAME);
            Log.e("Capture", "capture");
        }
        Util.saveStringPreferences(context, "uri", f.getPath());
    }

    public void createImagePath() {
        String state = Environment.getExternalStorageState();
        savealldata = holddwbno.toString() + "|"
                + TOT_PKGS1.toString() + "|" + ACTUAL_WEIGHT1.toString()
                + "|" + DWB_BOOKING_BASIS1.toString() + "|"
                + TOT_FREIGHT1.toString() + "|" + messg.toString() + "|"
                + Remarks.toString() + "|" + click_data.toString()
                + "|" + shortamt.toString() + "|"
                + damageamt.toString() + "|"
                + Name.toString() + "|"
                + Mobile.toString() + "|"
                + checkdata_cod.toString() + "|" + checkdata_fod.toString()
//                + "|" + codamt.getText().toString() + "|" + MR_AMOUNT1 + "|"
                + receive_amt + "|" + damageamt + "|" + "|" + branch_code + "|" + holddwbno.toString();

        Log.d("HOL", savealldata);

        //savealldata=savealldata.replaceAll("|","~");
        TEMP_PHOTO_FILE_NAME = holddwbno + ".jpg";

        if (Environment.MEDIA_MOUNTED.equals(state)) {
            // File path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);

            File folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/TCIXPS");
            if (!folder.exists()) {
                folder.mkdirs();
            }

            // Save the path as a string value
            String extStorageDirectory = folder.toString();

            // Create New file and name it Image2.PNG

            mFileTemp = new File(extStorageDirectory, TEMP_PHOTO_FILE_NAME);

        } else {
            mFileTemp = new File(getFilesDir(), TEMP_PHOTO_FILE_NAME);
            Log.e("Capture", "capture");
        }
        Log.d("mFileTemp=>", mFileTemp.getPath().toString());
        Util.saveStringPreferences(context, "uri", mFileTemp.getPath());
        Util.saveStringPreferences(context, "url", mFileTemp.getPath());
    }

    /*    private void saveImageQ(Bitmap bitmap, @NonNull String name) throws IOException {
            boolean saved;
            OutputStream fos;

            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
                ContentResolver resolver = getContentResolver();
                ContentValues contentValues = new ContentValues();
                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/png");
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, "DCIM/" + IMAGES_FOLDER_NAME);
                Uri imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
                fos = resolver.openOutputStream(imageUri);
            } else {
                String imagesDir = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DCIM).toString() + File.separator + IMAGES_FOLDER_NAME;

                File file = new File(imagesDir);

                if (!file.exists()) {
                    file.mkdir();
                }

                File image = new File(imagesDir, name + ".png");
                fos = new FileOutputStream(image);
            }

            saved = bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();
        }*/
    @Override
    protected void onPause() {
        super.onPause();
        /*if (cameraSource != null) {
            try {
                cameraSource.release();
            } catch (NullPointerException ignored) {  }
            cameraSource = null;
        }*/
        Log.d(TAG, "onPause: called..");
    }

    private void checkPODImageIsValid() {
        try {
            barcodeDetectorNew = new BarcodeDetector.Builder(Delivery_Data_View_DWS.this)
                    .setBarcodeFormats(Barcode.ALL_FORMATS)
                    .build();
            cameraSource = new CameraSource.Builder(Delivery_Data_View_DWS.this, barcodeDetectorNew)
                    .setRequestedPreviewSize(480, 720)
                    // .setRequestedPreviewSize(1920, 1080)
                    .setAutoFocusEnabled(true) //you should add this feature
                    .build();

            ll_surfaceView.setVisibility(View.VISIBLE);
            surfaceView.setVisibility(View.VISIBLE);
            surfaceView.getHolder().addCallback(new SurfaceHolder.Callback() {
                @Override
                public void surfaceCreated(SurfaceHolder holder) {
                    try {
                        if (ActivityCompat.checkSelfPermission(Delivery_Data_View_DWS.this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {

                            cameraSource.start(surfaceView.getHolder());
                        } else {
                            ActivityCompat.requestPermissions(Delivery_Data_View_DWS.this, new
                                    String[]{Manifest.permission.CAMERA}, REQUEST_CALL_CODE);
                        }

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
                }

                @Override
                public void surfaceDestroyed(SurfaceHolder holder) {
                    cameraSource.stop();
                }
            });

            barcodeDetectorNew.setProcessor(new Detector.Processor<Barcode>() {
                @Override
                public void release() {
                    //Toast.makeText(getApplicationContext(), "To prevent memory leaks barcode scanner has been stopped", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void receiveDetections(Detector.Detections<Barcode> detections) {
                    final SparseArray<Barcode> barcodes = detections.getDetectedItems();
                    if (barcodes.size() != 0) {
                        docketNoFromImage = barcodes.valueAt(0).displayValue;
                        //Log.d("docketNoFromImage1==> ",docketNoFromImage);
                        if (passToTakeCamera) {
                            if (docketNoFromImage.trim().equalsIgnoreCase(dwnconfirmclick.getSelectedItem().toString().trim())) {//dwnconfirmclick.getSelectedItem().toString().trim())
                                passToTakeCamera = false;
                                //Log.d("docketNoFromImage==> ",docketNoFromImage);
                                podImageValidate = true;
                                takePicture(); //dwnconfirmclick.getSelectedItem().toString().trim()

                            } else {
                                tv_barcodeVal.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        tv_barcodeVal.setText("Not a valid docket image please try again!\n");
                                    }
                                });
                                //Log.d("docketNoFromImage3==> ", docketNoFromImage);

                            }
                        }
                    } else {
                        countVal++;
                        if (countVal == 20) {
                            //Log.d("docketNoFromImage2==> ", String.valueOf(barcodes.size()));
                            passToTakeCamera = false;
                            podImageValidate = false;
                            //sourab
                            takePicture();
                        } else {
                            tv_barcodeVal.post(new Runnable() {
                                @Override
                                public void run() {
                                    tv_barcodeVal.setText("Not a valid docket image please try again!");
                                }
                            });
                        }
                    }
                }
            });
        } catch (NullPointerException e) {
            //Log.d("exp=> ",e.getMessage());
        }

    }

    //Created for getting POD image
    public void ImageProcessor() {
        if (bitmap == null) {
            Toast.makeText(this, "Bitmap is null. Load an image first.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show progress before starting background task
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Processing image, please wait...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        // Run heavy work off the main thread
        new Thread(() -> {
            // Convert bitmap to Uri using internal cache
            Uri podImageUri = bitmapToUriConverterAI(bitmap);

            // Run image processor on UI thread after conversion
            runOnUiThread(() -> {
                if (podImageUri == null) {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Failed to prepare image for processing.", Toast.LENGTH_SHORT).show();
                    return;
                }

                processor.processImage(podImageUri, holddwbno,
                        new TciImageProcessor.ResultCallback() {
                            @Override
                            public void onResult(JSONObject finalResult, String processingTime) {
                                progressDialog.dismiss();
                                try {
                                    Log.d("FullResult", finalResult.toString());
                                    GrNumber = finalResult.optString("GrNumber", "");
                                    HasStamp = finalResult.optBoolean("HasStamp", false);
                                    HasSignature = finalResult.optBoolean("HasSignature", false);
                                    fulRemarks = finalResult.optString("FullRemarks", "");
                                    verifiedDwb = finalResult.optBoolean("ValidatedDWBNo", false);

                                    Toast.makeText(context, "REMARK - " + fulRemarks + " DWB NO - " + GrNumber, Toast.LENGTH_LONG).show();

                                    if (!GrNumber.isEmpty()) {
                                        if (verifiedDwb && (HasSignature || HasStamp)) {
                                            l10.setVisibility(View.VISIBLE);
                                            scanText.setText("POD Image Matched");
                                            chng = 2;
                                            podScan.setText("POD Matched");
                                            podScan.setTextColor(Color.parseColor("#61b31b"));
                                            scanText.setTextColor(Color.parseColor("#61b31b"));
                                        } else {
                                            l10.setVisibility(View.GONE);
                                            podScan.setText("Click again POD image");
                                            scanText.setText("POD Image is not matching with this DWB no");
                                            chng = 3;
                                            podScan.setTextColor(Color.parseColor("#e61410"));
                                            scanText.setTextColor(Color.parseColor("#e61410"));
                                            imageView.setImageDrawable(getResources().getDrawable(R.drawable.img_capture));
                                            Toast.makeText(context, "POD image is not Matching, please click again POD!", Toast.LENGTH_LONG).show();
                                        }
                                    } else {
                                        Toast.makeText(context, "POD MisMatched, Please Capture Vaild POD", Toast.LENGTH_LONG).show();
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    Toast.makeText(Delivery_Data_View_DWS.this, "Error parsing result", Toast.LENGTH_SHORT).show();
                                }
                            }
                        },
                        new TciImageProcessor.ErrorCallback() {
                            @Override
                            public void onError(ImageMatcherError error, String processingTime) {
                                progressDialog.dismiss();
                                String message;
                                switch (error.getCode()) {
                                    case 1001:
                                        message = "Please check your internet connection and try again.";
                                        break;
                                    case 1024:
                                        message = "The image is too blurry. Please capture a clearer image.";
                                        break;
                                    case 1002:
                                        message = "Request timed out. Please try again.";
                                        break;
                                    default:
                                        message = error.getMessage();
                                        break;
                                }
                                showErrorDialog(message);
                            }
                        },
                        new TciImageProcessor.ProgressCallback() {
                            @Override
                            public void onProgress(String progress) {
                                Log.d("ProcessingProgress", "Progress: " + progress);
                            }
                        }
                );
            });
        }).start();
    }

    /*public void ImageProcessor() {
        if (bitmap == null) {
            Toast.makeText(this, "Bitmap is null. Load an image first.", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri podImageUri = bitmapToUriConverterAI(bitmap);

        // Show progress dialog before starting processing
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Processing image, please wait...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        processor.processImage(podImageUri, holddwbno,
                new TciImageProcessor.ResultCallback() {
                    @Override
                    public void onResult(JSONObject finalResult, String processingTime) {
                        dismissProgressDialog();
                        try {
                            Log.d("FullResult", finalResult.toString());
                            GrNumber = finalResult.optString("GrNumber", "");
                            HasStamp = finalResult.optBoolean("HasStamp", false);
                            HasSignature = finalResult.optBoolean("HasSignature", false);
                            fulRemarks = finalResult.optString("FullRemarks", "");
                            verifiedDwb = finalResult.optBoolean("ValidatedDWBNo",false);
                            Toast.makeText(context, "REMARK - " + fulRemarks + " DWB NO - " + GrNumber, Toast.LENGTH_LONG).show();

                            if (!GrNumber.isEmpty()) {
                                if (verifiedDwb) {
                                    l10.setVisibility(View.VISIBLE);
                                    scanText.setText("POD Image Matched");
                                    chng = 2;
                                    podScan.setText("POD Matched");
                                    podScan.setTextColor(Color.parseColor("#61b31b"));
                                    scanText.setTextColor(Color.parseColor("#61b31b"));
                                } else {
                                    l10.setVisibility(View.GONE);
                                    podScan.setText("Click again POD image");
                                    scanText.setText("POD Image is not matching with this DWB no");
                                    chng = 3;
                                    podScan.setTextColor(Color.parseColor("#e61410"));
                                    scanText.setTextColor(Color.parseColor("#e61410"));
                                    imageView.setImageDrawable(getResources().getDrawable(R.drawable.img_capture));
                                    Toast.makeText(context, "POD image is not Matching please click again POD!", Toast.LENGTH_LONG).show();
                                }
                            } else {
                                Toast.makeText(context, "grnumber is empty", Toast.LENGTH_LONG).show();
                            }

                        }catch (Exception e){
                            e.printStackTrace();
                            Toast.makeText(Delivery_Data_View_DWS.this, "Error parsing result", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new TciImageProcessor.ErrorCallback() {
                    @Override
                    public void onError(ImageMatcherError error, String processingTime) {
                        dismissProgressDialog();
                        String message;
                        switch (error.getCode()) {
                            case 1001:
                                message = "Please check your internet connection and try again.";
                                break;
                            case 1024:
                                message = "The image is too blurry. Please capture a clearer image.";
                                break;
                            case 1002:
                                message = "Request timed out. Please try again.";
                                break;
                            default:
                                message = error.getMessage();
                                break;
                        }
                        showErrorDialog(message);
                    }
                },
                new TciImageProcessor.ProgressCallback() {
                    @Override
                    public void onProgress(String progress) {
                        Log.d("ProcessingProgress", "Progress: " + progress);
                        // You can also update a progress bar here if needed
                    }
                }
        );
    }*/

    private void dismissProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    private void updateUIWithResult(boolean isVerified, double confidence) {
        String resultMessage = isVerified
                ? "Image verified. Confidence: " + confidence
                : "Verification failed. Confidence: " + confidence;

        Toast.makeText(this, resultMessage, Toast.LENGTH_LONG).show();
        Log.d("ImageProcessingResult", resultMessage);
    }

    // Stub for showing error
    private void showErrorDialog(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        Log.e("OCR Error", message);
    }

    public void podcheck() {
        scanText.setText("...");
        podScan.setText("Scan POD");
        if (bitmap != null) {
            String targetnumber = dwnconfirmclick.getSelectedItem().toString().trim();
            TextRecognizer textRecognizer = new TextRecognizer.Builder(getApplicationContext()).build();
            Frame imageFrame = new Frame.Builder().
                    setBitmap(bitmap).
                    build();
            SparseArray<TextBlock> textBlocks = textRecognizer.detect(imageFrame);

            // Create a progress dialog
            ProgressDialog progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Comparing numbers...");
            progressDialog.setMax(textBlocks.size());
            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            progressDialog.show();
            String barcodeValue = "";
            String extractnumber = "";
            StringBuilder extractedText = new StringBuilder();

            // Loop through each detected text block and extract the numeric characters
            for (int i = 0; i < textBlocks.size(); i++) {
                TextBlock textBlock = textBlocks.valueAt(i);
                for (Text line : textBlock.getComponents()) {
                    for (Text element : line.getComponents()) {
                        /*String text = element.getValue().replaceAll("[^0-9]", "");
                        if (!text.isEmpty()) {
                            extractnumber += text + "";
                        }*/

                        String textOnly = element.getValue().replaceAll("[^a-zA-Z]", "");
                        if (!textOnly.isEmpty()) {
                            extractedText.append(textOnly).append(" ");

                        }

                    }
                }

                // Update progress dialog
                progressDialog.setProgress(i + 1);
            }

            //start barcode detection
            BarcodeDetector barcodeDetector = new BarcodeDetector.Builder(this)
                    .setBarcodeFormats(Barcode.ALL_FORMATS)
                    .build();
            if (!barcodeDetector.isOperational()) {
                //error
            }
            Frame frame = new Frame.Builder().setBitmap(bitmap).build();
            SparseArray<Barcode> barcodes = barcodeDetector.detect(frame);
            //check if barcode detect
            if (barcodes != null && barcodes.size() > 0) {
//                Get the first barcode (you can iterate over the SparseArray for multiple barcodes)
                Barcode barcode = barcodes.valueAt(0);
                barcodeValue = barcode.rawValue;
            }
            //end barcode process
            // Dismiss progress dialog
            progressDialog.dismiss();

            if (barcodeValue.equals(targetnumber)) {
                if (barcodeValue.equals(targetnumber) && (extractedText.toString().trim().contains("Pkgs") || extractedText.toString().trim().contains("Wt"))) {

                    if ((COD_YN1.equals("Y") && codamt.getText().toString() != "") || (!cod_image.equals(null))) {
                        Cod_proof_img.setVisibility(View.VISIBLE);
                        l10.setVisibility(View.VISIBLE);
                    } else {
                        Cod_proof_img.setVisibility(View.GONE);
                        l10.setVisibility(View.VISIBLE);
                    }
                    scanText.setText("POD Image Matched");
                    chng = 2;
                    podScan.setText("POD Matched");
                    podScan.setTextColor(Color.parseColor("#61b31b"));
                    scanText.setTextColor(Color.parseColor("#61b31b"));
                } else {
                    l10.setVisibility(View.GONE);
                    podScan.setText("Click again POD image");
                    scanText.setText("POD Image is not matching with this DWB no");
                    chng = 3;
                    podScan.setTextColor(Color.parseColor("#e61410"));
                    scanText.setTextColor(Color.parseColor("#e61410"));
                    imageView.setImageDrawable(getResources().getDrawable(R.drawable.img_capture));
                    Toast.makeText(context, "POD image is not Matching please click again POD!", Toast.LENGTH_LONG).show();
                    Toast.makeText(context, "" + extractedText + " barcode " + barcodeValue, Toast.LENGTH_LONG).show();
                }
//                Toast.makeText(context, "POD is matching found!", Toast.LENGTH_LONG).show();
//                Toast.makeText(context,""+ extractedText +" barcode "+ barcodeValue, Toast.LENGTH_LONG).show();

            } else {
                l10.setVisibility(View.GONE);
                podScan.setText("Click again POD image");
                scanText.setText("POD Image is not matching with this DWB no");
                chng = 3;
                podScan.setTextColor(Color.parseColor("#e61410"));
                scanText.setTextColor(Color.parseColor("#e61410"));
                imageView.setImageDrawable(getResources().getDrawable(R.drawable.img_capture));
                Toast.makeText(context, "POD image is not Matching please click again POD!", Toast.LENGTH_LONG).show();
//                Toast.makeText(context,""+ extractedText +" barcode "+ barcodeValue, Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(context, "Please capture POD!!", Toast.LENGTH_SHORT).show();
        }
    }

    private void nest() {
        locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(3000);
        locationRequest.setFastestInterval(2000);

        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest);
        builder.setAlwaysShow(true);

        Task<LocationSettingsResponse> result = LocationServices.getSettingsClient(getApplicationContext())
                .checkLocationSettings(builder.build());

        result.addOnCompleteListener(new OnCompleteListener<LocationSettingsResponse>() {
            @Override
            public void onComplete(@NonNull Task<LocationSettingsResponse> task) {

                try {
                    LocationSettingsResponse response = task.getResult(ApiException.class);
                    Toast.makeText(context, "GPS is on", Toast.LENGTH_SHORT).show();
                    alfa = 2;


                } catch (ApiException e) {
                    switch (e.getStatusCode()) {

                        case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:


                            try {
                                ResolvableApiException resolvableApiException = (ResolvableApiException) e;
                                resolvableApiException.startResolutionForResult(Delivery_Data_View_DWS.this, REQUEST_CHECK_SETTING);
                            } catch (IntentSender.SendIntentException ex) {

                            }
                            break;

                        case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                            break;
                    }
                }

            }
        });
    }


    public void takePicture() {
        try {
            //Intent takePicture = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            //startActivityForResult(takePicture, REQUEST_CODE_TAKE_PICTURE);
            Intent takePicture = new Intent(Delivery_Data_View_DWS.this, CustomCameraActivity.class);
            startActivity(takePicture);

        } catch (Exception e) {
            e.getMessage();
        }

    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (backTocameraScreen) {
            if (podImageBitmap != null) {
                // imageView.setImageBitmap(podImageBitmap);
                if (cameraSource != null) {
                    try {
                        cameraSource.stop();
                    } catch (RuntimeException e) {
                        Log.e("Delivery_Data_View_DWS", "Failed to stop camera source", e);
                    }
                }
                new BitmapImageProcessToSendCrop(Delivery_Data_View_DWS.this, podImageBitmap).execute();
            } else {
                backTocameraScreen = false;
                Util.showAlertMessage(context, "", "Not capture image please try again!", 0);
            }
        }
        // Log.d("onCall=>", "onRestart");
    }


    public Uri handleFileProviderUri(Context context, File file) {
        return FileProvider.getUriForFile(context,
                context.getApplicationContext().getPackageName() + ".tcixps.delevery.provider", file);
    }

    /// ////////// get text from pod image and check docate no //////////////////

    public Boolean checkPodImageIsOk(Bitmap bitmap) {
        // Shortcut: Always return true, skip actual processing
        return true;
    }


    public Boolean checkPodImageIsCheckAgain(Bitmap bitmap) {
        ExifInterface exif;
        String filePath = getRealPathFromURI(Util.getStringPreferences(context, "uri", ""));
        Bitmap scaledBitmap = null;
        /*try {
            exif = new ExifInterface(filePath);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 0);
            Matrix matrix = new Matrix();
            if (orientation == 0) {
                matrix.postRotate(90);
            }
            scaledBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        } catch (IOException e) {
            e.printStackTrace();
        }
        TextRecognizer textRecognizer = new TextRecognizer.Builder(getApplicationContext()).build();
        Frame imageFrame = new Frame.Builder().
                setBitmap(scaledBitmap).
                build();
        SparseArray<TextBlock> textBlocks = textRecognizer.detect(imageFrame);
        for (int i = 0; i < textBlocks.size(); i++) {
            TextBlock textBlock = textBlocks.get(textBlocks.keyAt(i));
            String imageText = textBlock.getValue().replaceAll("\\s+", "");
            Log.d("text:==> ", imageText);
            //Toast.makeText(context, "capture image: " + textBlock.getValue(), Toast.LENGTH_LONG).show();
            if (textBlock.getValue().replaceAll("\\s+", "").equalsIgnoreCase(dwnconfirmclick.getSelectedItem().toString().trim())) {
                //  if(textBlock.getValue().replaceAll("\\s+", "").equalsIgnoreCase("162058304")){
//                startCropImage();
//                imageView.setImageBitmap(bitmap);
                return true;
            }
        }*/
        /*String finalValueMsg = "POD image not matching with this DWB Number!";*/
        runOnUiThread(new Runnable() {
            public void run() {
                podImageBitmap = null;
                l10.setVisibility(View.GONE);
                imageView.setImageDrawable(getResources().getDrawable(R.drawable.img_capture));
                tv_imageSize.setTextColor(getResources().getColor(R.color.red));
                tv_imageSize.setTextSize(15);
                /* tv_imageSize.setText(finalValueMsg);*/
            }
        });


        return false;
    }


    public String getRealPathFromURI(String contentURI) {
        Uri contentUri = Uri.parse(contentURI);
        Cursor cursor = getContentResolver().query(contentUri, null, null, null, null);
        if (cursor == null) {
            return contentUri.getPath();
        } else {
            cursor.moveToFirst();
            int index = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
            return cursor.getString(index);
        }
    }

    private void startCropImage() {
        pendingimagelayout.setVisibility(View.GONE);
        pending_rah_101.setVisibility(View.GONE);
        pending_upload_102.setVisibility(View.GONE);

        Intent intent = new Intent(this, CropImage.class);
        intent.putExtra(CropImage.IMAGE_PATH, Util.getStringPreferences(context, "uri", ""));
        intent.putExtra(CropImage.SCALE, true);
        intent.putExtra(CropImage.ASPECT_X, -3);
        intent.putExtra(CropImage.ASPECT_Y, -2);
        //intent.putExtra("return-data", true);
        startActivityForResult(intent, REQUEST_CODE_CROP_IMAGE);
        l10.setVisibility(View.GONE);
    }

    public void saveAllDataInPref() {

        cod_amt_dt = codamt.getText().toString();
        fod_amt_dt = fodamt.getText().toString();
        Name = typename.getText().toString();
        Mobile = typemobile.getText().toString();
        Remarks = rmks.getText().toString();
        shortamt = Shortage_amt.getText().toString();
        damageamt = dmg.getText().toString();
        receive_amt = amt_recv.getText().toString();
        flipragedata = fliprage.getText().toString();

//        GpsLocationTracker tracker = new GpsLocationTracker(this);
        tracker = new LocationPlayServiceTracker(this);
        tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
            @Override
            public void onConnect(Location lastLocation) {
                if (lastLocation != null) {
                    lat = lastLocation.getLatitude();
                    lon = lastLocation.getLongitude();
                }

                latitude = String.valueOf(lat);
                longitude = String.valueOf(lon);
                address = tracker.getUserAddress(lat, lon);
                address = (address == null) ? "NA" : address;
                //locDate = DateFormat.getDateTimeInstance().format(new Date());
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.US);
                locDate = sdf.format(new Date());


                //       ***********************************************

                Util.saveStringPreferences(context, "clickeddc_pos", clickeddc_pos);
                Util.saveStringPreferences(context, "dwnconfirmclick_pos", dwnconfirmclick_pos);

                //save all data
                Util.saveStringPreferences(context, "exception_code", messg.toString());
                Util.saveStringPreferences(context, "remarks", Remarks);
                Util.saveStringPreferences(context, "dly_status", click_data.toString());
                Util.saveStringPreferences(context, "short_pkt", shortamt);
                Util.saveStringPreferences(context, "damage_amt", damageamt);
                Util.saveStringPreferences(context, "dlvd_to", Name);
                Util.saveStringPreferences(context, "mobile_no", Mobile);

                Util.saveStringPreferences(context, "tot_cod_collect", checkdata_cod.toString());
                Util.saveStringPreferences(context, "tot_pod_colect", checkdata_fod.toString());
                Util.saveStringPreferences(context, "cod_amt", cod_amt_dt.toString());
                Util.saveStringPreferences(context, "fod_amt", MR_AMOUNT1.toString());
                Util.saveStringPreferences(context, "Recv_amt", receive_amt.toString());
                Util.saveStringPreferences(context, "PILFERAGE_AMT", damageamt);
                //request.addProperty("image", ImageByte(mFileTemp));
                // request.addProperty("",byte[] resizeImage(mediaFile));
                Util.saveStringPreferences(context, "file_name", holddwbno.toString());

                Util.saveStringPreferences(context, "brn", branch_code.toString());

                // Locations
                Util.saveStringPreferences(context, Util.PREFS_DELIVERY_LATITUDE, latitude);
                Util.saveStringPreferences(context, Util.PREFS_DELIVERY_LONGITUDE, longitude);
                Util.saveStringPreferences(context, Util.PREFS_DELIVERY_ADDRESS, address);
                Util.saveStringPreferences(context, Util.PREFS_DELIVERY_LOC_DATE, locDate);
            }
        };
    }

    public void visibleAllFieldWithData() {
        // check yes
        if (Util.getBoolPreferences(context, "Y")) {
            numeral = "Y";
            radioButton_yes.setChecked(true);
            radioButton_no.setChecked(false);
            spinner1.setSelection(Util.getIntPreferences(context, "clickedItem1", 0));
            spinner2.setSelection(Util.getIntPreferences(context, "click_data", 0));

            typemobile.setText(Util.getStringPreferences(context, "mobile_no", ""));
            Mobile = typemobile.getText().toString();

            codamt.setText(Util.getStringPreferences(context, "cod_amt", ""));
            cod_amt_dt = codamt.getText().toString();

            rmks.setText(Util.getStringPreferences(context, "remarks", ""));
            Remarks = rmks.getText().toString();

            fodamt.setText(Util.getStringPreferences(context, "fod_amt", ""));
            fod_amt_dt = fodamt.getText().toString();

            dmg.setText(Util.getStringPreferences(context, "damage_amt", ""));
            damageamt = dmg.getText().toString();

            Shortage_amt.setText(Util.getStringPreferences(context, "short_pkt", ""));
            shortamt = Shortage_amt.getText().toString();

            amt_recv.setText(Util.getStringPreferences(context, "Recv_amt", ""));
            receive_amt = amt_recv.getText().toString();

            fliprage.setText(Util.getStringPreferences(context, "PILFERAGE_AMT", ""));
            flipragedata = fliprage.getText().toString();


            typename.setText(Util.getStringPreferences(context, "dlvd_to", ""));
            Name = typename.getText().toString();

            l10.setVisibility(View.VISIBLE);


        } else {
            numeral = "N";
            radioButton_yes.setChecked(false);
            radioButton_no.setChecked(true);
        }

        Util.saveStringPreferences(context, "uri", "");

        //
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.e("onActivityResult", "onActivityResult");
        if (resultCode != RESULT_OK) {
            l10.setVisibility(View.GONE);
            pendingimagelayout.setVisibility(View.GONE);
            pending_rah_101.setVisibility(View.GONE);
            pending_upload_102.setVisibility(View.GONE);
            return;
        } else {
            //l10.setVisibility(View.GONE);
            Log.d("er", "eRRORR MAMS");
        }
        switch (requestCode) {
            case REQUEST_CODE_GALLERY:
                try {
                    InputStream inputStream = getContentResolver().openInputStream(
                            data.getData());
                    FileOutputStream fileOutputStream = new FileOutputStream(mFileTemp);
                    copyStream(inputStream, fileOutputStream);
                    fileOutputStream.close();
                    inputStream.close();
                    l10.setVisibility(View.VISIBLE);
                    pendingimagelayout.setVisibility(View.GONE);
                    pending_rah_101.setVisibility(View.GONE);
                    pending_upload_102.setVisibility(View.GONE);
                    startCropImage();

                } catch (Exception e) {
                    Log.e(TAG, "Error while creating temp file", e);
                }

                break;
            case REQUEST_CODE_TAKE_PICTURE:

                try {
                    if (cameraSource != null) {
                        cameraSource.stop();
                    }
                    Bundle extras = data.getExtras();
                    Bitmap podImageBitmap1 = (Bitmap) extras.get("data");
                    //imageView.setImageBitmap(podImageBitmap1);
                    runOnUiThread(new Runnable() {
                        public void run() {
                            bitmapToUriConverter(podImageBitmap1);
                        }
                    });
                    if (photoCaptureOrNot.equalsIgnoreCase("PHOTO_YES")) {
                        startCropImage();
                    } else {
                        /////////////////////////////////  barcode scan //////////////////////////
                        if (podImageValidate) {
                            ll_surfaceView.setVisibility(View.GONE);
                            surfaceView.setVisibility(View.GONE);
                            if (cameraSource != null) {
                                cameraSource.stop();
                            }
                            startCropImage();
                        } else {
                            ll_surfaceView.setVisibility(View.GONE);
                            surfaceView.setVisibility(View.GONE);
                            if (cameraSource != null) {
                                cameraSource.stop();
                            }
                            checkPodImageIsOk(BitmapFactory.decodeFile(Util.getStringPreferences(context, "uri", "")));
                        }
                    }
                } catch (Exception e) {
                    runOnUiThread(new Runnable() {
                        public void run() {
                            Toast.makeText(context, "capture image: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }

                break;
            case REQUEST_CODE_CROP_IMAGE:

                String uriPath = Util.getStringPreferences(context, "uri", "");
                if (uriPath == null || uriPath.isEmpty()) return;

                bitmap = BitmapFactory.decodeFile(uriPath);
                if (photoCaptureOrNot.equalsIgnoreCase("PHOTO_YES")) {
                    bitmap = BitmapFactory.decodeFile(Util.getStringPreferences(context, "uri", ""));
                    iv_click_to_capture_img.setImageBitmap(bitmap);
                    l10.setVisibility(View.VISIBLE);
                } else if (IdProofImg.equalsIgnoreCase("ID_Proof_Image")) {
                    bitmap = BitmapFactory.decodeFile(Util.getStringPreferences(context, "uri", ""));
                    id_proof_image.setImageBitmap(bitmap);
                    // Do not show submit here: it is enabled only after POD image is matched
                    IdProofImg = "";
                } else if (CodProofImg.equalsIgnoreCase("COD_Image")) {
                    bitmap = BitmapFactory.decodeFile(Util.getStringPreferences(context, "uri", ""));
                    cod_image.setImageBitmap(bitmap);
                    Util.saveStringPreferences(context, "Cod_url", uriPath);
                    // Do not show submit here: it is enabled only after POD image is matched
                    CodProofImg = "";
                } else {
                    passToTakeCamera = true;
                    //Log.e("REQUEST_CODE_CROP_IMAGE", "URI : " + Util.getStringPreferences(context, "uri", ""));
                    String path = data.getStringExtra(CropImage.IMAGE_PATH);
                    if (path == null) {
                        return;
                    }
                    //Log.e("CropImage.CROP_IMAGE", "URI : " + Util.getStringPreferences(context, "uri", ""));
                    bitmap = BitmapFactory.decodeFile(Util.getStringPreferences(context, "uri", ""));


                    File file1 = new File(Util.getStringPreferences(context, "uri", ""));
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(new File(file1.getPath()).getAbsolutePath(), options);
                    int imageHeight1 = options.outHeight;
                    int imageWidth1 = options.outWidth;
                    tv_imageSize.setText("Size: " + getFileSize(file1) + "\nHeight: " + imageHeight1 + "\nWidth: " + imageWidth1);
                    imageView.setImageBitmap(bitmap);

                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            podScan.setVisibility(View.VISIBLE);
                        }
                    }, 3000);

                    //created by dev
                    scanText.setText("...");
                    podScan.setText("Scan POD");
                    podScan.setTextColor(Color.parseColor("#050505"));
                    scanText.setTextColor(Color.parseColor("#050505"));
                    Toast.makeText(context, "Please click on scan button for POD", Toast.LENGTH_LONG).show();
                    if (scanText.equals("POD Image Matched")) {
                        l10.setVisibility(View.VISIBLE);
                    }
                    pendingimagelayout.setVisibility(View.GONE);
                    pending_rah_101.setVisibility(View.GONE);
                    pending_upload_102.setVisibility(View.GONE);


                }
                break;
            case REQUEST_GALLERY:
                Uri returnUri = data.getData();
                // Bitmap bitmapImage = null;
                try {
                    podImageBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), returnUri);
                    //imageView.setImageBitmap(podImageBitmap);
                    backTocameraScreen = true;
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;


        }

    }

     /* if (CodProofImg.equals("COD_Image")) {
            TEMP_PHOTO_FILE_NAME = holddwbno + "COD.jpg";
        }*/

   /* public void bitmapToUriConverter(Bitmap mBitmap) {
        //Bitmap mBitmap = scaleBitmap(mBitmap1,900,1000);
        String state = Environment.getExternalStorageState();
        if (IdProofImg.equals("ID_Proof_Image")) {
            TEMP_PHOTO_FILE_NAME = holddwbno + "ID.jpg";
        } else if (CodProofImg.equals("COD_Image")) {
            TEMP_PHOTO_FILE_NAME = holddwbno + "COD.jpg";
        } else {
            TEMP_PHOTO_FILE_NAME = holddwbno + ".jpg";
        }
        if (Environment.MEDIA_MOUNTED.equals(state)) {

            File folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/TCIXPS");
            if (!folder.exists()) {
                folder.mkdirs();
            }
            try {
                String extStorageDirectory = folder.toString();
                mFileTemp = new File(extStorageDirectory, TEMP_PHOTO_FILE_NAME);
                //File tempFile = File.createTempFile(title, ".jpg", folder);

                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                mBitmap.compress(CompressFormat.PNG, 100, bytes);
                byte[] bitmapData = bytes.toByteArray();

                //write the bytes in file
                FileOutputStream fos = new FileOutputStream(mFileTemp);
                fos.write(bitmapData);
                fos.flush();
                fos.close();

            } catch (Exception e) {
                Log.d("Your Error Message", e.getMessage());
            }
        } else {
            mFileTemp = new File(getFilesDir(), TEMP_PHOTO_FILE_NAME);
        }
        //file path format print
        Log.d("Your uri=>", mFileTemp.getPath().toString());
        Util.saveStringPreferences(context, "uri", mFileTemp.getPath());
        Util.saveStringPreferences(context, "url", mFileTemp.getPath());
        if (IdProofImg.equals("ID_Proof_Image")) {
            Util.saveStringPreferences(context, "Id_url", mFileTemp.getPath());
        } else if (CodProofImg.equals("COD_Image")) {
            Util.saveStringPreferences(context, "Cod_url", mFileTemp.getPath());
        } else {
            Util.saveStringPreferences(context, "opd_url", mFileTemp.getPath());
        }

    }*/


    public void bitmapToUriConverter(Bitmap mBitmap) {
        String state = Environment.getExternalStorageState();

        String type = "";
        if ("ID_Proof_Image".equals(IdProofImg)) {
            type = "ID";
        } else if ("COD_Image".equals(CodProofImg)) {
            type = "COD";
        } else {
            type = "OPD";
        }

        TEMP_PHOTO_FILE_NAME = holddwbno + type + ".jpg";

        if (Environment.MEDIA_MOUNTED.equals(state)) {
            File folder = new File(Environment.getExternalStorageDirectory(), "TCIXPS");
            if (!folder.exists()) folder.mkdirs();

            try {
                mFileTemp = new File(folder, TEMP_PHOTO_FILE_NAME);

                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                mBitmap.compress(Bitmap.CompressFormat.PNG, 100, bytes);
                byte[] bitmapData = bytes.toByteArray();

                FileOutputStream fos = new FileOutputStream(mFileTemp);
                fos.write(bitmapData);
                fos.flush();
                fos.close();

            } catch (Exception e) {
                Log.e("BitmapSaveError", e.getMessage(), e);
            }
        } else {
            mFileTemp = new File(getFilesDir(), TEMP_PHOTO_FILE_NAME);
        }

        String path = mFileTemp.getPath();
        Log.d("Your uri=>", path);
        Util.saveStringPreferences(context, "uri", path);
        Util.saveStringPreferences(context, "url", path);

        switch (type) {
            case "ID":
                Util.saveStringPreferences(context, "Id_url", path);
                break;
            case "COD":
                Util.saveStringPreferences(context, "Cod_url", path);
                break;
            default:
                Util.saveStringPreferences(context, "opd_url", path);
                break;
        }
        Log.d("bitmapToUriConverter", "IdProofImg=" + IdProofImg + " CodProofImg=" + CodProofImg);
    }



    /*public Uri bitmapToUriConverterAI(Bitmap mBitmap) {
        String state = Environment.getExternalStorageState();

        if (IdProofImg.equals("COD_Image")) {
            TEMP_PHOTO_FILE_NAME = holddwbno + "COD.jpg";
        } else {
            TEMP_PHOTO_FILE_NAME = holddwbno + ".jpg";
        }

        if (Environment.MEDIA_MOUNTED.equals(state)) {
            File folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/TCIXPS");
            if (!folder.exists()) {
                folder.mkdirs();
            }
            try {
                String extStorageDirectory = folder.toString();
                mFileTemp = new File(extStorageDirectory, TEMP_PHOTO_FILE_NAME);

                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                mBitmap.compress(Bitmap.CompressFormat.PNG, 100, bytes);
                byte[] bitmapData = bytes.toByteArray();

                FileOutputStream fos = new FileOutputStream(mFileTemp);
                fos.write(bitmapData);
                fos.flush();
                fos.close();
            } catch (Exception e) {
                Log.d("Your Error Message", e.getMessage());
            }
        } else {
            mFileTemp = new File(getFilesDir(), TEMP_PHOTO_FILE_NAME);
        }

        Log.d("Your uri=>", mFileTemp.getPath());
        Util.saveStringPreferences(context, "uri", mFileTemp.getPath());
        Util.saveStringPreferences(context, "url", mFileTemp.getPath());

        if (IdProofImg.equals("COD_Image")) {
            Util.saveStringPreferences(context, "Id_url", mFileTemp.getPath());
        } else {
            Util.saveStringPreferences(context, "opd_url", mFileTemp.getPath());
        }

        // ✅ Return the Uri
        return Uri.fromFile(mFileTemp);
    }*/

    public Uri bitmapToUriConverterAI(Bitmap mBitmap) {
        try {
            // Set file name based on image type
            String fileName = holddwbno + (IdProofImg.equals("COD_Image") ? "COD.jpg" : ".jpg");

            // Use internal cache directory (much faster than external storage)
            File cacheDir = new File(getCacheDir(), "temp_images");
            if (!cacheDir.exists()) {
                cacheDir.mkdirs();
            }

            File imageFile = new File(cacheDir, fileName);

            // Compress the bitmap using JPEG (faster & smaller than PNG)
            try (FileOutputStream out = new FileOutputStream(imageFile)) {
                mBitmap.compress(Bitmap.CompressFormat.JPEG, 60, out); // 60% = smaller + fast
                out.flush();
            }

            // Save file path to preferences (optional, as per your usage)
            String path = imageFile.getAbsolutePath();
            Util.saveStringPreferences(context, "uri", path);
            Util.saveStringPreferences(context, "url", path);
            if (IdProofImg.equals("COD_Image")) {
                Util.saveStringPreferences(context, "Id_url", path);
            } else {
                Util.saveStringPreferences(context, "opd_url", path);
            }

            return FileProvider.getUriForFile(this, getPackageName() + ".provider", imageFile);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to create image Uri", Toast.LENGTH_SHORT).show();
            return null;
        }
    }


    public static void copyStream(InputStream input, OutputStream output)
            throws IOException {

        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = input.read(buffer)) != -1) {
            output.write(buffer, 0, bytesRead);
        }
    }

    // //camera activity end

    @Override
    public void onBackPressed() {
        // Display alert message when back button has been pressed
        if (ll_surfaceView.isShown()) {
            ll_surfaceView.setVisibility(View.GONE);
            surfaceView.setVisibility(View.GONE);
            cameraSource.stop();
            passToTakeCamera = true;
        } else {
            backButtonHandler();
        }
        return;
    }

    private void backButtonHandler() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(
                Delivery_Data_View_DWS.this);
        // Setting Dialog Title
        alertDialog.setTitle("Back!");
        // Setting Dialog Message
        alertDialog.setMessage("Do You Want To Go Back ?");
        // Setting Icon to Dialog
        alertDialog.setIcon(R.drawable.invalid);
        // Setting Positive "Yes" Button
        alertDialog.setPositiveButton("YES",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        File file = new File(Util.getStringPreferences(context, "url", ""));
                        if (file != null) {
                            file.delete();
                        }
                        Delivery_Data_View_DWS.this.finish();
                    }
                });
        // Setting Negative "NO" Button
        alertDialog.setNegativeButton("NO",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // Write your code here to invoke NO event
                        dialog.cancel();
                    }
                });
        // Showing Alert Message
        alertDialog.show();

    }

    public boolean onCreateOptionsMenu(Menu menu) {

        menu.add(ba_rs_name.toString()).setShowAsAction(1);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                File file = new File(Util.getStringPreferences(context, "url", ""));
                if (file != null) {
                    file.delete();
                }
                Delivery_Data_View_DWS.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public boolean isNetworkAvailable(Context ctx) {
        ConnectivityManager cm = (ConnectivityManager) ctx
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting()
                && cm.getActiveNetworkInfo().isAvailable()
                && cm.getActiveNetworkInfo().isConnected()) {
            return true;
        } else {
            return false;
        }
    }


    public class AsyncTaskUploadRunner extends AsyncTask<String, String, ArrayList<String>> {

        final String NAMESPACE = "http://tempuri.org/";
        //private final String SOAP_ACTION = "http://www.tempuri.org/BA_TransactionData";
        //final String METHOD = MethodsConstants.METHOD_DELIVERY_BA_TRANSACTION_LOCATION;
        final String METHOD = MethodsConstants.METHOD_DELIVERY_BA_DLY_UNDLY_PHOTO_SUBMIT_IdProof;
        public ArrayList<String> values;
        public Context context;
        boolean status = false;
        public File file;

        public AsyncTaskUploadRunner(Context context) {
            this.context = context;
            //tracker.stopLocationUpdates();
        }

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            dialog = new ProgressDialog(context);
            dialog.setMessage("File is uploading.. Please wait..");
            dialog.setCancelable(false);
            dialog.show();
        }

        protected ArrayList<String> doInBackground(String... arg0) {
            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                new MarshalBase64().register(envelop);
                //Log.d(TAG, "doInBackground:METHOD:>> ======> " + METHOD);

                file = new File(Util.getStringPreferences(context, "opd_url", ""));
                File fileId_proof = new File(Util.getStringPreferences(context, "Id_url", ""));
                File fileCod_proof = new File(Util.getStringPreferences(context, "Cod_url", ""));
                // Log.d("fileSizeInsert===>", getFileSize(file));

                request.addProperty("dc_no", clickeddc.toString());
                request.addProperty("dwb_no", holddwbno.toString());
                request.addProperty("tot_pkgs", TOT_PKGS1.toString());
                request.addProperty("weight", ACTUAL_WEIGHT1.toString());
                request.addProperty("basis", DWB_BOOKING_BASIS1.toString());
                request.addProperty("tot_frt", TOT_FREIGHT1.toString());
                request.addProperty("exception_code", messg.toString());
                request.addProperty("remarks", fulRemarks);
                request.addProperty("dly_status", click_data.toString());
                request.addProperty("short_pkt", shortamt);
                request.addProperty("damage_amt", damageamt);
                request.addProperty("dlvd_to", Name);
                request.addProperty("mobile_no", Mobile);
                request.addProperty("tot_cod_collect", checkdata_cod.toString());
                request.addProperty("tot_pod_colect", checkdata_fod.toString());
                request.addProperty("cod_amt", codamt.getText().toString());
                request.addProperty("fod_amt", MR_AMOUNT1.toString());
                request.addProperty("UPIRefNO", edtUtr.getText().toString());
                //Log.e("fod_amt_dt",MR_AMOUNT1 );
                request.addProperty("Recv_amt", receive_amt.toString());
                request.addProperty("CQNo", chqNo.getText().toString());
                request.addProperty("CQDt", chqdate.getText().toString());
                request.addProperty("BankName", bankName.getText().toString());
                request.addProperty("PILFERAGE_AMT", flipragedata);
                // pod image file
                if (numeral.equalsIgnoreCase("Y")) {
                    if (PodProof.toString().equals("Y")) {
                        request.addProperty("image", null);
                        request.addProperty("POD_EMP_App", "Y");
                        if (COD_YN1.equals("Y")) {
                            request.addProperty("COD_Id", ImageByte(fileCod_proof));
                        } else {
                            request.addProperty("COD_Id", null);
                        }
                        request.addProperty("file_name", holddwbno);
                        request.addProperty("Id_proof", ImageByte(fileId_proof));
                    } else {
                        request.addProperty("image", ImageByte(file));
                        if (COD_YN1.equals("Y")) {
                            request.addProperty("COD_Id", ImageByte(fileCod_proof));
                        } else {
//                            request.addProperty("COD_Id", ImageByte(fileCod_proof));
                            request.addProperty("COD_Id", null);
                        }
                        request.addProperty("POD_EMP_App", "N");
                        request.addProperty("file_name", holddwbno);
                        request.addProperty("Id_proof", ImageByte(fileId_proof));
                    }
                } else {
                    request.addProperty("image", null);
                    request.addProperty("file_name", "");
                }
                // not Delivery Image
                if (numeral.equalsIgnoreCase("N")) {
                    request.addProperty("img_undly", ImageByte(file));
                    request.addProperty("file_name_undly", holddwbno);
                } else {
                    request.addProperty("img_undly", null);
                    request.addProperty("file_name_undly", "");
                }
                request.addProperty("brn", customSharedPreference.getString("new_branch_code", ""));
//               request.addProperty("ba_code", customSharedPreference.getString("NEW_BA_CODE", ""));
                request.addProperty("ba_code", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));
                // Location requests
                request.addProperty("imei_no", Util.getStringPreferences(Delivery_Data_View_DWS.this, Util.PREFS_IMEI, ""));
                if (numeral.equalsIgnoreCase("N")) {
                    request.addProperty("latitude", latitude);
                    request.addProperty("longitude", longitude);
                } else {
                    request.addProperty("latitude", latitude);
                    request.addProperty("longitude", longitude);
                }
                request.addProperty("location", Util.getStringPreferences(Delivery_Data_View_DWS.this, Util.PREFS_DELIVERY_ADDRESS, ""));
                request.addProperty("loc_date", Util.getStringPreferences(Delivery_Data_View_DWS.this, Util.PREFS_DELIVERY_LOC_DATE, ""));
                request.addProperty("mobile_ba", customSharedPreference.getString("NEW_BA_CODE", ""));
                if (spin_idProofType.getSelectedItem().toString().equals("Select ID Proof")) {
                    request.addProperty("IdType", "");
                } else {
                    request.addProperty("IdType", spin_idProofType.getSelectedItem().toString());
                }
                request.addProperty("IdNumber", et_idProofNum.getText().toString().trim());


                Log.d("data_request===>", request.toString());
                envelop.dotNet = true;
                envelop.setAddAdornments(false);
                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                // AndroidHttpTransport httpTransport = new AndroidHttpTransport(StringUrl);

                httpTransport.debug = true;
                httpTransport.setXmlVersionTag("<?xml version=\"1.0\" encoding=\"utf-8\"?>");

                httpTransport.call(NAMESPACE + METHOD, envelop);

                // Log.d(TAG, "doInBackground:requestDump:>> ======> " + httpTransport.requestDump);
                // Log.d(TAG, "doInBackground:responseDump:>> ======> " + httpTransport.responseDump);


                if (envelop.bodyIn instanceof SoapObject) {
                    // if(envelop.bodyIn instanceof SoapFault) {
                    // final SoapFault result1 = (SoapFault) envelop.bodyIn;
                    // Log.d(TAG, "doInBackground:RESPONSE:>> ======> " + result1.toString());

                    SoapObject result = (SoapObject) envelop.bodyIn;
                    msg = result.getProperty(0).toString();
                    // msg = result.getProperty(0).toString();
                    Log.d("MSZ", msg.toString());
                    if (msg.equalsIgnoreCase("FILE_UPLOAD_SUCCESS") && file != null) {
                        file.delete();
//			            int myNum = 0;
//			            myNum = Integer.parseInt(idno.toString());
                        handler.delete_byID(holddwbno);
                    }

                    //Log.d("MSZ", msg.toString());
                }

            } catch (IOException e) {
                Log.d(TAG, "doInBackground: EXP===> 1");
                e.printStackTrace();
            } catch (XmlPullParserException e) {
                Log.d(TAG, "doInBackground: EXP===> 2");
                e.printStackTrace();
            } catch (Exception e) {
                Log.d(TAG, "doInBackground: EXP===> 3");
                e.printStackTrace();
            }
            return values;
        }

        protected void onPostExecute(ArrayList<String> result) {
            // TODO Auto-generated method stub
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();
            if (msg != null) {
                String resultmsz = msg.toString();
                //String resultmsz = "FILE_UPLOAD_SUCCESS";
                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                if (resultmsz.toString().equalsIgnoreCase("FILE_UPLOAD_SUCCESS")) {
                    alertDialogBuilder.setTitle("Upload Successfully!");
                    try {
                        if (CNEEMOBILE.length() == 10 && FEEDBACK.equalsIgnoreCase("OPT") && spinner1.getSelectedItem().equals("D00")) {
                            alertDialogBuilder.setMessage("Do you want to take consignee feedback?");
                            alertDialogBuilder.setCancelable(false)
                                    .setNegativeButton("Yes", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            uploadedImageDeleteToPhone(holddwbno.toString());
                                            new DLY_Feedback_Customer(Delivery_Data_View_DWS.this, customSharedPreference.getString("new_branch_code", ""),
                                                    customSharedPreference.getString("NEW_BA_CODE", ""), clickeddc.toString(), Dc_date, holddwbno.toString()).execute();
                                            dialog.dismiss();
                                            //Log.d("response1=>","feedback Yes:"+FEEDBACK);
                                            Delivery_Data_View_DWS.this.finish();
                                        }
                                    })
                                    .setPositiveButton("No", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int i) {
                                            uploadedImageDeleteToPhone(holddwbno.toString());
                                            dialog.dismiss();
                                            //Log.d("response1=>","feedback No:"+FEEDBACK);
                                            Delivery_Data_View_DWS.this.finish();
                                        }
                                    });
                        } else if (CNEEMOBILE.length() == 10 && FEEDBACK.equalsIgnoreCase("COMP") && spinner1.getSelectedItem().equals("D00")) {
                            alertDialogBuilder.setMessage("Click OK to Close!")
                                    .setCancelable(false)
                                    .setNegativeButton("OK", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            uploadedImageDeleteToPhone(holddwbno.toString());
                                            new DLY_Feedback_Customer(Delivery_Data_View_DWS.this, customSharedPreference.getString("new_branch_code", ""),
                                                    customSharedPreference.getString("NEW_BA_CODE", ""), clickeddc.toString(), Dc_date, holddwbno.toString()).execute();
                                            dialog.dismiss();
                                            //Log.d("response2=>","feedback OK:"+FEEDBACK);
                                            Delivery_Data_View_DWS.this.finish();

                                        }
                                    });
                        } else {
                            alertDialogBuilder.setMessage("Click OK to Close!")
                                    .setCancelable(false)
                                    .setNegativeButton("OK", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            uploadedImageDeleteToPhone(holddwbno.toString());
                                            dialog.dismiss();
                                            //Log.d("response3=>","feedback OK:"+FEEDBACK);
                                            Delivery_Data_View_DWS.this.finish();
                                        }
                                    });
                        }
                        AlertDialog alertDialog = alertDialogBuilder.create();
                        alertDialog.show();
                    } catch (Exception e) {
                        AlertDialog alertDialog1 = alertDialogBuilder.create();
                        alertDialog1.dismiss();
                    }

                } else {
                    alertDialogBuilder.setTitle("Please Check All Field!All Field Mandatory");
                    alertDialogBuilder
                            .setMessage(resultmsz.toString())
                            .setCancelable(false)
                            .setNegativeButton("Cancel",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int id) {
                                            // if this button is clicked, just close
                                            // the dialog box and do nothing
                                            dialog.cancel();
                                        }
                                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();
                }
            } else {
                Toast.makeText(context, "File not uploaded..Please try again", Toast.LENGTH_SHORT).show();
            }
        }
    }


    // ////////////////////////////////////////////////
/*
    class AsyncTaskUploadRunner_NO extends
            AsyncTask<String, String, ArrayList<String>> {
        // String URL_Ba_Transaction =
        // "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        // String
        // URL_Ba_Transaction="http://124.7.209.84/BA_WebService/service.asmx";//Test
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_DELIVERY_BA_TRANSACTION;
        public ArrayList<String> values;
        public Context context;
        boolean status = false;

        public AsyncTaskUploadRunner_NO(Context context) {
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            // dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("File is uploading.. Please wait..");
            dialog.setCancelable(false);
            dialog.show();
            Log.d("Get Text", clickeddc.toString() + "#######" + customSharedPreference.getString("NEW_BA_CODE", ""));
        }

        protected ArrayList<String> doInBackground(String... arg0) {
            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                        SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                new MarshalBase64().register(envelop);

                request.addProperty("dc_no", clickeddc.toString());
                request.addProperty("dwb_no", holddwbno.toString());

                request.addProperty("tot_pkgs", TOT_PKGS1.toString());

                request.addProperty("weight", ACTUAL_WEIGHT1.toString());

                request.addProperty("basis", DWB_BOOKING_BASIS1.toString());

                request.addProperty("tot_frt", TOT_FREIGHT1.toString());

                request.addProperty("exception_code", messg.toString());

                request.addProperty("remarks", "");

                request.addProperty("dly_status", "");

                request.addProperty("short_pkt", "");

                request.addProperty("damage_amt", "");

                request.addProperty("dlvd_to", "");

                request.addProperty("mobile_no", "");

                request.addProperty("tot_cod_collect", "");

                request.addProperty("tot_pod_colect", "");

                request.addProperty("cod_amt", "");

                request.addProperty("fod_amt", "");

                request.addProperty("Recv_amt", "");

                request.addProperty("PILFERAGE_AMT", "");

                request.addProperty("image", "rahul");

                request.addProperty("file_name", holddwbno.toString());

                request.addProperty("brn", customSharedPreference.getString("new_branch_code", ""));
                request.addProperty("ba_code", customSharedPreference.getString("NEW_BA_CODE", ""));


                Log.d("Request ", request.toString());
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request);
                //
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                //AndroidHttpTransport httpTransport = new AndroidHttpTransport(
                //	StringUrl);

                httpTransport.call(NAMESPACE + METHOD, envelop);

                SoapObject result = (SoapObject) envelop.bodyIn;

                msg = result.getProperty(0).toString();

                Log.d("MSZ", msg.toString());

            } catch (IOException e) {

                e.printStackTrace();
            } catch (XmlPullParserException e) {

                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
                msg = null;
            }

            return simplifiedList;
        }

        protected void onPostExecute(ArrayList<String> result) {
            // TODO Auto-generated method stub
            super.onPostExecute(result);
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
            if (msg != null) {
                String resultmsz = msg.toString();
                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                if (resultmsz.toString().equalsIgnoreCase("FILE_UPLOAD_SUCCESS")) {
                    alertDialogBuilder.setTitle("Upload Successfully !");
                    alertDialogBuilder
                            .setMessage("Click OK to Close!")
                            .setCancelable(false)
                            .setNegativeButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int id) {
                                            Delivery_Data_View_DWS.this.finish();

                                        }

                                    });

                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();
                    // mediaFile.delete();
                    // mediaFile=null;

                } else {
                    alertDialogBuilder.setTitle(resultmsz.toString());
                    alertDialogBuilder
                            .setMessage(
                                    "Some Error Occur try again later!!")
                            .setCancelable(false)
                            .setNegativeButton("Cancel",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int id) {
                                            // if this button is clicked, just close
                                            // the dialog box and do nothing
                                            dialog.cancel();
                                        }

                                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();
                }
            } else {
                String msg = getResources().getString(R.string.alert_someting_wrong);
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            }
            // String resultmsz = msg.toString();
            // AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
            // context);
            // if (resultmsz.toString().equalsIgnoreCase("FILE_UPLOAD_SUCCESS"))
            // {
            // alertDialogBuilder.setTitle("Upload Successfully !");
            // alertDialogBuilder
            // .setMessage("Click OK to Close!")
            // .setCancelable(false)
            // .setNegativeButton("OK",
            // new DialogInterface.OnClickListener() {
            //
            // public void onClick(DialogInterface dialog,
            // int id) {
            // // mediaFile.delete();
            // Delivery_Data_View_DWS.this.finish();
            //
            // //
            // //
            // //
            // // ll_driver.setVisibility(View.GONE);
            // // ll_vehicle.setVisibility(View.VISIBLE);
            // // ll_driver.setVisibility(View.VISIBLE);
            // // ll_vehicle.setVisibility(View.GONE);
            // // onResume();
            // // dialog.cancel();
            //
            // }
            // });
            //
            // AlertDialog alertDialog = alertDialogBuilder.create();
            //
            // // show it
            // alertDialog.show();
            // // mediaFile.delete();
            // // mediaFile=null;
            //
            // } else {
            // alertDialogBuilder.setTitle("File Not Upload Successfully!");
            // alertDialogBuilder
            // .setMessage(resultmsz.toString())
            // .setCancelable(false)
            // .setNegativeButton("Cancle",
            // new DialogInterface.OnClickListener() {
            // public void onClick(DialogInterface dialog,
            // int id) {
            // // if this button is clicked, just close
            // // the dialog box and do nothing
            // dialog.cancel();
            // }
            //
            // });
            // AlertDialog alertDialog = alertDialogBuilder.create();
            //
            // // show it
            // alertDialog.show();
            // }
        }
    }
*/

    class FileFilter implements FilenameFilter {
        private String fileExtension;

        public FileFilter(String fileExtension) {
            this.fileExtension = fileExtension;
        }

        @Override
        public boolean accept(File directory, String fileName) {
            return (fileName.endsWith(this.fileExtension));
        }
    }

    public byte[] ImageByte(File file) {
        try {
            FileInputStream inputStreamJpg = new FileInputStream(file);

            byte[] byteImage = new byte[inputStreamJpg.available()];

            inputStreamJpg.read(byteImage, 0, byteImage.length);

            inputStreamJpg.close();
            int a = (byteImage.length) / 1024;
            //Log.d("SixeByte==> ", String.valueOf(a));
            return byteImage;
        } catch (Exception ex) {
            return null;
        }
    }

    // public String converttobase64(String picturePath)
    // {
    // String b64 = null;
    // if (!picturePath.equals("")) {
    //
    // Bitmap bm = BitmapFactory.decodeFile(picturePath);
    // ByteArrayOutputStream baos = new ByteArrayOutputStream();
    // bm.compress(Bitmap.CompressFormat.JPEG, 50, baos);
    //
    // byte[] b = baos.toByteArray();
    // b64 = Base64.encodeToString(b, Base64.DEFAULT);
    //
    // }
    //
    // return b64;
    // }

    // public static Bitmap drawableToBitmap (Drawable drawable)
    // {
    // if (drawable instanceof BitmapDrawable)
    // {
    // return ((BitmapDrawable)drawable).getBitmap();
    // }
    //
    // Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
    // drawable.getIntrinsicHeight(), Config.ARGB_8888);
    // Canvas canvas = new Canvas(bitmap);
    // drawable.setBounds(0, 0, 400, 200);
    // drawable.draw(canvas);
    //
    // return bitmap;
    // }

    public void CountImages() {
        try {

            //File localFile1 = new File(
            //		"/storage/sdcard0/Pictures/XPS_Directory");

            File folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath()
                    .toString() + "/TCIXPS");
            FileFilter fileFilter_driver = new FileFilter(".jpg");

            File[] arrayOfFile_driver = folder.listFiles(fileFilter_driver);

            rs1 = arrayOfFile_driver.length;

            int TotalFile = rs1;

            n = 0;
            // int totalfile=arrayOfFile.toString().length();

            Log.d("rs1 ", String.valueOf(TotalFile));

            Log.d("Total File ", String.valueOf(TotalFile));

            // NOTE:: If there are already showing pending images..then it must be in TCIXPS folder
            edtpendingimg.setText(String.valueOf(TotalFile));

            if (TotalFile == 0) {
                pendingimage.setClickable(false);
            } else {
                pendingimage.setClickable(true);
            }
            // edt1.setText(String.valueOf(0));

        } catch (Exception ex) {
            ex.getMessage();
        }
    }

    public byte[] ImageBytePending(String path) {

        try {
            File imagefile = new File(path);
            FileInputStream fis = null;
            try {
                fis = new FileInputStream(imagefile);
            } catch (FileNotFoundException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

            Bitmap bm = BitmapFactory.decodeStream(fis);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bm.compress(CompressFormat.JPEG, 70, stream);
            return stream.toByteArray();
            /*File fileJpg = new File(path);
            FileInputStream inputStreamJpg = new FileInputStream(fileJpg);
			byte[] byteImage = new byte[inputStreamJpg.available()];
			inputStreamJpg.read(byteImage, 0, byteImage.length);

			inputStreamJpg.close();

			return byteImage;*/
        } catch (Exception ex) {
            return null;
        }
    }


    class AsyncTaskUploadPending extends AsyncTask<String, String, ArrayList<String>> {
        boolean backgroundException = false;
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_DELIVERY_BA_TRANSACTION_LOCATION;
        public ArrayList<String> values;
        public Context context;
        boolean status = false;
        String dwb_no, tot_pkgs, weight, basis, tot_frt, exception_code,
                remarks, dly_status, short_pkt, damage_amt, dlvd_to, mobile_no,
                tot_cod_collect, tot_pod_colect, cod_amt, fod_amt, Recv_amt,
                PILFERAGE_AMT, file_name, brn;
        private String lat, lon, address;

        public AsyncTaskUploadPending(Context context, String lat, String lon, String address) {
            this.context = context;
            this.lat = lat;
            this.lon = lon;
            this.address = address;
        }

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            // dialog = new ProgressDialog(context);
//            dialog = new ProgressDialog(context, R.style.MyTheme);
//            dialog.setMessage("File is uploading.. Please wait..");
//            dialog.setCancelable(false);
//            dialog.show();

            pDialog = progressDisplay.showProgressDialog(Delivery_Data_View_DWS.this, pDialog);
        }

        protected ArrayList<String> doInBackground(String... arg0) {
            try {

                // String timestamp1 = new SimpleDateFormat("yyyyMMdd",
                // Locale.getDefault()).format(new Date());
                // TODO Auto-generated method stub

                //File localFile1 = new File("/storage/sdcard0/Pictures/XPS_Directory");
                File folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath()
                        .toString() + "/TCIXPS/");

                Log.e("Folder", folder.toString());
                FileFilter fileFilter = new FileFilter(".jpg");

                File[] arrayOfFile = folder.listFiles(fileFilter);
                Log.d("ERROR---->", String.valueOf(arrayOfFile));
                //	ArrayList<File> arrayList = new ArrayList<File>();
                n = 0;
                TotalFile = arrayOfFile.length;
                Log.d("Total ", String.valueOf(TotalFile));
                if (TotalFile <= 0) {
                    msgdata = "No Data File Found to Upload !";
                    Log.e("MM", msgdata);
                    status = false;
                } else {
                    for (int i = 0; i < arrayOfFile.length; i++) {
                        byte[] byteImg = null;
                        Log.d("Total harman1 ", arrayOfFile[i] + "" + arrayOfFile.length);
                        //arrayList.add(arrayOfFile[i]);
                        File file = arrayOfFile[i];
//						File file = arrayList.get(i);

                        String docketDAta = customSharedPreference.getString(file.getName(), "");
                        Log.d("Total harman ", docketDAta + " ####" + file.getName());
                        if (file.getName().contains(".jpg")) {
                            folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath()
                                    .toString() + "/TCIXPS/");
                            byteImg = ImageBytePending(arrayOfFile[i].toString());

                            String arrFileName[] = docketDAta.split("\\|");

                            datadetail = arrFileName[0].toString() + "|"
                                    + arrFileName[1].toString() + "|"
                                    + arrFileName[2].toString() + "|"
                                    + arrFileName[3].toString() + "|"
                                    + arrFileName[4].toString() + "|"
                                    + arrFileName[5].toString() + "|"
                                    + arrFileName[6].toString() + "|"
                                    + arrFileName[7].toString() + "|"
                                    + arrFileName[8].toString() + "|"
                                    + arrFileName[9].toString() + "|"
                                    + arrFileName[10].toString() + "|"
                                    + arrFileName[11].toString() + "|"
                                    + arrFileName[12].toString() + "|"
                                    + arrFileName[13].toString() + "|"
                                    + arrFileName[14].toString() + "|"
                                    + arrFileName[15].toString() + "|"
                                    + arrFileName[16].toString();

                            Log.e("MM", datadetail);
                            // String z1,z2,z3,z4,z5,z6,z7,z8,z9,z10,z11;

                            dwb_no = arrFileName[0].toString();
                            tot_pkgs = arrFileName[1].toString();
                            weight = arrFileName[2].toString();
                            basis = arrFileName[3].toString();
                            tot_frt = arrFileName[4].toString();
                            exception_code = arrFileName[5].toString();
                            remarks = arrFileName[6].toString();
                            dly_status = arrFileName[7].toString();
                            short_pkt = arrFileName[8].toString();
                            damage_amt = arrFileName[9].toString();
                            dlvd_to = arrFileName[10].toString();
                            mobile_no = arrFileName[11].toString();
                            tot_cod_collect = arrFileName[12].toString();
                            tot_pod_colect = arrFileName[13].toString();
                            cod_amt = arrFileName[14].toString();
                            fod_amt = arrFileName[15].toString();
                            Recv_amt = arrFileName[16].toString();
                            PILFERAGE_AMT = arrFileName[17].toString();
                            file_name = arrFileName[18].toString();
                            brn = arrFileName[19].toString();
                            Log.e("GGGG", dwb_no + "/" + tot_pkgs + "/"
                                    + weight + "/" + basis + "/" + tot_frt
                                    + "/" + exception_code + "/" + remarks
                                    + "/" + dly_status + "/" + short_pkt + "/"
                                    + damage_amt + "/" + dlvd_to + "/"
                                    + mobile_no + "/" + tot_cod_collect + "/"
                                    + tot_pod_colect + "/" + cod_amt + "/"
                                    + fod_amt + "/" + Recv_amt + "/"
                                    + PILFERAGE_AMT + "/" + file_name + "/"
                                    + brn);

                            // arrfile=arrayOfFile[1].toString();

                            Log.d("1-arrfile---->", datadetail);

                            // SimpleDateFormat dFormat = new
                            // SimpleDateFormat("yyyyMMdd");

                            SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                                    SoapEnvelope.VER11);
                            SoapObject request = new SoapObject(NAMESPACE,
                                    METHOD);

                            new MarshalBase64().register(envelop);
                            request.addProperty("dc_no", customSharedPreference.getString(file.getName() + "_DC", ""));
                            request.addProperty("dwb_no", dwb_no);
                            request.addProperty("tot_pkgs", tot_pkgs);
                            request.addProperty("weight", weight);
                            request.addProperty("basis", basis);
                            request.addProperty("tot_frt", tot_frt);
                            request.addProperty("exception_code",
                                    exception_code);
                            request.addProperty("remarks", remarks);
                            if (exception_code.equalsIgnoreCase("D00")) {
                                request.addProperty("dly_status", dly_status);
                            } else {
                                request.addProperty("dly_status", "");
                            }

                            request.addProperty("short_pkt", short_pkt);
                            request.addProperty("damage_amt", damage_amt);
                            request.addProperty("dlvd_to", dlvd_to);
                            request.addProperty("mobile_no", mobile_no);
                            request.addProperty("tot_cod_collect",
                                    tot_cod_collect);
                            request.addProperty("tot_pod_colect",
                                    tot_pod_colect);
                            request.addProperty("cod_amt", cod_amt);
                            request.addProperty("fod_amt", fod_amt);
                            request.addProperty("Recv_amt", Recv_amt);
                            request.addProperty("PILFERAGE_AMT", PILFERAGE_AMT);
                            request.addProperty("image", byteImg);
                            request.addProperty("file_name", dwb_no);
                            request.addProperty("brn", customSharedPreference.getString("new_branch_code", ""));
                            request.addProperty("ba_code", customSharedPreference.getString("NEW_BA_CODE", ""));

                            // Location requests
                            request.addProperty("imei_no", Util.getStringPreferences(Delivery_Data_View_DWS.this, Util.PREFS_IMEI, ""));
                            request.addProperty("latitude", lat);
                            request.addProperty("longitude", lon);
                            request.addProperty("location", address);
                            request.addProperty("loc_date", Util.getStringPreferences(context, Util.PREFS_DELIVERY_LOC_DATE, ""));
                            request.addProperty("mobile_ba", customSharedPreference.getString("NEW_BA_CODE", ""));


                            envelop.dotNet = true;
                            envelop.setOutputSoapObject(request);
                            envelop.dotNet = true;
                            envelop.setOutputSoapObject(request);
                            // Log.d("request---is->", request + "");
                            HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                        /*	AndroidHttpTransport httpTransport = new AndroidHttpTransport(
                                    StringUrl);*/

                            httpTransport.call(NAMESPACE + METHOD, envelop);
                            //Log.d(TAG, "doInBackground:requestDump:>> ======> " + httpTransport.requestDump);
                            //Log.d(TAG, "doInBackground:responseDump:>> ======> " + httpTransport.responseDump);
                            SoapObject result = (SoapObject) envelop.bodyIn;
                            Log.d("result---is->", String.valueOf(result));
                            msgdata = result.toString();
                            byteImg = null;

                            if (msgdata.toString().trim().contains("FILE_UPLOAD_SUCCESS")) {
                                status = true;
                                file.delete();
                                n = n + 1;
                                if (exception_code.equalsIgnoreCase("D00")) {
                                    handler.delete_byID(holddwbno);
                                }
                            } else {
                                status = false;
                                //	break;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                backgroundException = true;
            }
            return values;
        }

        protected void onPostExecute(ArrayList<String> result) {
            // TODO Auto-generated method stub
            super.onPostExecute(result);
            if (Delivery_Data_View_DWS.this.isFinishing()) {
                return;
            }
            progressDisplay.dismissProgressDialog(pDialog);
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                    context);
            if (status) {
                alertDialogBuilder.setTitle("Upload Successfully !");
                alertDialogBuilder
                        .setMessage(n + "/"
                                + TotalFile
                                + " File/s Uploaded Successfully ! \n\n Click OK to Close !")
                        .setCancelable(false)
                        .setNegativeButton("OK",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int id) {
                                        // file1.delete();
                                        onResume();
                                        // dialog.cancel();
                                        // edt1.setText("0");
                                        Delivery_Data_View_DWS.this.finish();

                                    }
                                });

                AlertDialog alertDialog = alertDialogBuilder.create();

                alertDialog.show();
            } else {
                alertDialogBuilder.setTitle("Upload Failed !");
                alertDialogBuilder
                        .setMessage(
                                msgdata + " \n\n" + n + "/" + TotalFile
                                        + " File/s Uploaded !")
                        .setCancelable(false)
                        .setNegativeButton("Cancel",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int id) {

                                        dialog.cancel();
                                    }
                                });
                AlertDialog alertDialog = alertDialogBuilder.create();

                alertDialog.show();
            }
            CountImages();

        }

    }

    @Override
    protected void onResume() {
        super.onResume();

        Log.d(TAG, "onResume: called..");

        if (!Util.getStringPreferences(context, "uri", "").equals("")) {
            dcno.setEnabled(false);
            dwnconfirmclick.setEnabled(false);
        }

        if (!passToTakeCamera) {
            ll_surfaceView.setVisibility(View.GONE);
            surfaceView.setVisibility(View.GONE);
            if (cameraSource != null) {
                try {
                    cameraSource.stop();
                } catch (Exception e) {
                    Log.e(TAG, "Error stopping camera source", e);
                }
            }
            passToTakeCamera = true;
            countVal = 0;
        }
    }


    public void getDataFromDB() {

        handler = new DBHandler_Delivery(this);

        // BA_Entity im=handler.retriveEmpDetails();

        // Log.e("IM", im.toString());
        // FileInputStream fis = null;
        // //FileInputStream fisi = null;
        // try {
        // fis = new FileInputStream(im.toString());
        // }
        // catch (FileNotFoundException e) {
        // e.printStackTrace();
        // }
        // Bitmap bm = BitmapFactory.decodeStream(fis);
        // ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // bm.compress(Bitmap.CompressFormat.JPEG, 100 , baos);
        // byte[] b = baos.toByteArray();
        // String encImage = Base64.encodeToString(b, Base64.DEFAULT);
        // imageView.setImageURI(encImage.getBytes());
        // Execute GetNotes Asynctask on return to MapsMainActivity
        StringBuffer details = new StringBuffer();

        List<dc_dwb_Class> nameVOList = handler.getAllNameVOdwb();

        Log.e("Name_getDataFromDB", nameVOList.toString());

        // ArrayList<String> namedecode = handler.getAllDecode();
        // Log.e("Decode", namedecode.toString());
        HashSet<String> hashSet = null;
        //dc_detail_data.add(0, "Select DC");
        for (dc_dwb_Class name : nameVOList) {
            @SuppressWarnings("unused")
            int id = name.getId();
            dwbnodata = name.getLastName().toString();
            dcnodata = name.getFirstName().toString();

            ///Change by harman on 9march2015

            dc_detail_data.add(dcnodata);

            //change end
        }
        hashSet = new HashSet<String>(dc_detail_data);
        // arrayList2.add("Select DC");
        List<String> arrayList12 = new ArrayList<String>(hashSet);
        List<String> arrayList2 = new ArrayList<String>();
        arrayList2.add(0, "Select DC");
        arrayList2.addAll(arrayList12);

        ///dc_no_adpt = new ArrayAdapter<String>(context,android.R.layout.simple_spinner_item, arrayList2);

        dc_no_adpt = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, arrayList2);

        dc_no_adpt.setDropDownViewResource(android.R.layout.simple_list_item_checked);
        dcno.setAdapter(dc_no_adpt);
        Log.e("ARR", arrayList2.toString());

        //Log.e("Details", details.toString());
    }


    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop: called..");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: called..");
        if (upiPoller != null)
            upiPoller.stop();
        if (upiQrInfoCall != null)
            upiQrInfoCall.cancel();
        if (progressDisplay != null)
            progressDisplay.dismissProgressDialog(pDialog);
        if (tracker != null)
            tracker.stopLocationUpdates();
        if (processor != null) {
            processor.cleanup();
        }
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        // check login date
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (Util.checkLoginSession(Delivery_Data_View_DWS.this)) {
                    return;
                }
            }
        }, 1000);
        Log.d(TAG, "onStart: called..");

    }

    class getOTPforDeliveryVerify extends AsyncTask<Void, Void, String> {

        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_RESEND_OTP_FOR_DELIVERY;
        public Context context;
        private String status;
        private ProgressDialog pd = null;
        String dly_branch, dly_ba, challan_no, dwb_no;
        Button resend_btn;

        public getOTPforDeliveryVerify(Context activity, Button button, String dly_branch, String dly_ba, String challan_no, String dwb_no) {
            this.context = activity;
            this.dly_branch = dly_branch;
            this.dly_ba = dly_ba;
            this.challan_no = challan_no;
            this.dwb_no = dwb_no;
            this.resend_btn = button;
        }

        @Override
        protected void onPreExecute() {
            pd = new ProgressDialog(context);
            pd.setMessage("Please wait.. your OTP resend...");
            pd.setCancelable(false);
            pd.show();
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(Void... voids) {
            SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            SoapObject soapObject = new SoapObject(NAMESPACE, METHOD);
            soapObject.addProperty("imei_no", Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
            soapObject.addProperty("sim_no", Util.getStringPreferences(context, Util.PREFS_SIMID, ""));
            soapObject.addProperty("dly_branch", dly_branch);
            soapObject.addProperty("dly_ba", dly_ba);
            soapObject.addProperty("challan_no", challan_no);
            soapObject.addProperty("dwb_no", dwb_no);
            envelope.dotNet = true;
            envelope.setAddAdornments(false);
            envelope.setOutputSoapObject(soapObject);
            HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
            try {
                httpTransport.call(NAMESPACE + METHOD, envelope);

                if (envelope.bodyIn instanceof SoapObject) {
                    SoapObject result = (SoapObject) envelope.bodyIn;
                    status = result.getProperty(0).toString();
                }
            } catch (IOException e) {
                e.printStackTrace();
            } catch (XmlPullParserException e) {
                e.printStackTrace();
            }
            return status;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            pd.dismiss();
            if (status != null) {
                try {
                    JSONObject jsonObject = new JSONObject(status);
                    String message = jsonObject.getString("MESSAGE");
                    String success = jsonObject.getString("SUCCESS");
                    if (success.equals("FALSE")) {
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
                    } else {
                        resend_btn.setVisibility(View.GONE);
                        OTP_for_verify_delivery = message;
                        Toast.makeText(context, "OTP send Successfully!", Toast.LENGTH_LONG).show();
                    }

                } catch (Exception e) {
                    e.getMessage();
                }
            } else {
                Toast.makeText(context, "Server not responding.. Please try again!", Toast.LENGTH_SHORT).show();
            }

        }
    }


    class verifyPod extends AsyncTask<Void, Void, String> {
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_RESEND_OTP_FOR_DELIVERY;
        public Context context;
        private String status;
        private ProgressDialog pd = null;
        String DC_NO, dly_ba, dwb_no;

        public verifyPod(String DC_NO, String dly_ba, String dwb_no) {
            this.DC_NO = DC_NO;
            this.dly_ba = dly_ba;
            this.dwb_no = dwb_no;
        }

        @Override
        protected String doInBackground(Void... voids) {
            SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            SoapObject soapObject = new SoapObject(NAMESPACE, METHOD);
            soapObject.addProperty("imei_no", Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
            soapObject.addProperty("sim_no", Util.getStringPreferences(context, Util.PREFS_SIMID, ""));
//            soapObject.addProperty("dly_branch", dly_branch);
            soapObject.addProperty("dly_ba", dly_ba);
            soapObject.addProperty("dwb_no", dwb_no);
            envelope.dotNet = true;
            envelope.setAddAdornments(false);
            envelope.setOutputSoapObject(soapObject);
            HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
            try {
                httpTransport.call(NAMESPACE + METHOD, envelope);

                if (envelope.bodyIn instanceof SoapObject) {
                    SoapObject result = (SoapObject) envelope.bodyIn;
                    status = result.getProperty(0).toString();
                }
            } catch (IOException e) {
                e.printStackTrace();
            } catch (XmlPullParserException e) {
                e.printStackTrace();
            }
            return status;
        }
    }


    public void uploadedImageDeleteToPhone(String dwbno) {
        try {
            File folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath().toString() + "/TCIXPS/" + dwbno + ".jpg");
            File folder1 = new File(Environment.getExternalStorageDirectory().getAbsolutePath().toString() + "/TCIXPS/" + dwbno + "ID.jpg");
            //Log.e("Folder==>", folder.toString());
            if (folder.exists()) {
                folder.delete();
                folder1.delete();
            }
        } catch (Exception e) {
            e.getMessage();
        }
    }

    class DLY_Feedback_Customer extends AsyncTask<String, Void, String> {
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_DLY_Feedback_Customer;
        public Context context;
        private String status;
        private ProgressDialog pd = null;
        String imei_no, dly_branch, dly_ba, challan_no, challan_date, dwb_no;
        Button resend_btn;

        public DLY_Feedback_Customer(Context context, String dly_branch, String dly_ba, String challan_no, String challan_date, String dwb_no) {
            this.context = context;
            this.dly_branch = dly_branch;
            this.dly_ba = dly_ba;
            this.challan_no = challan_no;
            this.challan_date = challan_date;
            this.dwb_no = dwb_no;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... strings) {

            SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            SoapObject soapObject = new SoapObject(NAMESPACE, METHOD);
            soapObject.addProperty("imei_no", Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
            soapObject.addProperty("dly_branch", dly_branch);
            soapObject.addProperty("dly_ba", dly_ba);
            soapObject.addProperty("challan_no", challan_no);
            soapObject.addProperty("challan_date", challan_date);
            soapObject.addProperty("dwb_no", dwb_no);
            envelope.dotNet = true;
            envelope.setAddAdornments(false);
            envelope.setOutputSoapObject(soapObject);
            HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
            try {
                httpTransport.call(NAMESPACE + METHOD, envelope);

                if (envelope.bodyIn instanceof SoapObject) {
                    SoapObject result = (SoapObject) envelope.bodyIn;
                    status = result.getProperty(0).toString();
                }
            } catch (IOException e) {
                e.printStackTrace();
            } catch (XmlPullParserException e) {
                e.printStackTrace();
            }
            return status;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            //Log.d("responce=>",s);
        }
    }

    /// /--------------------Image capture after process to send crop activity------------//
    /*class BitmapImageProcessToSendCrop extends AsyncTask<String, String, String> {
        private Bitmap bitmapImg;
        private Context mContext;
        boolean response = false;
        private ProgressDialog pd = null;

        public BitmapImageProcessToSendCrop(Context context, Bitmap bitmap) {
            mContext = context;
            bitmapImg = bitmap;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            scanText.setText("...");
            podScan.setText("Scan POD");
            podScan.setTextColor(Color.parseColor("#050505"));
            scanText.setTextColor(Color.parseColor("#050505"));
            pd = new ProgressDialog(mContext);
            pd.setMessage("Processing Image Please wait..");
            pd.setCancelable(false);
            pd.show();
        }

        @Override
        protected String doInBackground(String... strings) {
            try {
                bitmapToUriConverter(podImageBitmap);
                if (!photoCaptureOrNot.equalsIgnoreCase("PHOTO_YES") && !IdProofImg.equals("COD_Image")) {
                    /////////////////////////////////  barcode scan //////////////////////////
                    if (podImageValidate) {
                        ll_surfaceView.setVisibility(View.GONE);
                        surfaceView.setVisibility(View.GONE);
                    } else {
                        ll_surfaceView.setVisibility(View.GONE);
                        surfaceView.setVisibility(View.GONE);
                        response = checkPodImageIsOk(podImageBitmap);
                        if (response != true) {
                            response = checkPodImageIsCheckAgain(podImageBitmap);
                        }
                    }
                }
            } catch (Exception e) {
                runOnUiThread(new Runnable() {
                    public void run() {
                        Toast.makeText(mContext, "capture image: " + e.getMessage() + "\nPlz Try Again", Toast.LENGTH_LONG).show();
                    }
                });
            }
            return "response";
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            pd.dismiss();
            if (response) {
                podImageBitmap = null;
                startCropImage();
            } else if (podImageValidate) {
                podImageBitmap = null;
                startCropImage();
            } else if (photoCaptureOrNot.equalsIgnoreCase("PHOTO_YES")) {
                podImageBitmap = null;
                startCropImage();
            } else if (IdProofImg.equalsIgnoreCase("COD_Image")) {
                podImageBitmap = null;
                startCropImage();
            } else {
                runOnUiThread(new Runnable() {
                    public void run() {
                        podImageBitmap = null;
                        Toast.makeText(mContext, "POD image not matching with this DWB Number!", Toast.LENGTH_LONG).show();
                    }
                });
            }
        }
    }*/

    class BitmapImageProcessToSendCrop extends AsyncTask<String, String, String> {
        private Bitmap bitmapImg;
        private Context mContext;
        private boolean response = false;
        private ProgressDialog pd = null;

        public BitmapImageProcessToSendCrop(Context context, Bitmap bitmap) {
            mContext = context;
            bitmapImg = bitmap;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            scanText.setText("...");
//            podScan.setText("Wait for Image process");
            podScan.setTextColor(Color.parseColor("#050505"));
            scanText.setTextColor(Color.parseColor("#050505"));

            pd = new ProgressDialog(mContext);
            pd.setMessage("Processing Image, please wait...");
            pd.setCancelable(false);
            pd.show();
        }

        @Override
        protected String doInBackground(String... strings) {
            try {
                // ✅ Use local variable here if you don’t need it elsewhere
                Uri podImageUri = bitmapToUriConverterAI(bitmapImg); // Fast version

                if (!photoCaptureOrNot.equalsIgnoreCase("PHOTO_YES") && !IdProofImg.equals("COD_Image")) {
                    runOnUiThread(() -> {
                        ll_surfaceView.setVisibility(View.GONE);
                        surfaceView.setVisibility(View.GONE);
                    });

                    if (!podImageValidate) {
                        response = checkPodImageIsOk(bitmapImg);
                        if (!response) {
                            response = checkPodImageIsCheckAgain(bitmapImg);
                        }
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(mContext, "Capture error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
            return "response";
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            pd.dismiss();

            if (response || podImageValidate || photoCaptureOrNot.equalsIgnoreCase("PHOTO_YES") || IdProofImg.equalsIgnoreCase("ID_Proof_Image")
                    || CodProofImg.equalsIgnoreCase("COD_Image")) {
                podImageBitmap = null;
                startCropImage();
            } else {
                runOnUiThread(() -> {
                    podImageBitmap = null;
                    Toast.makeText(mContext, "POD image not matching with this DWB Number!", Toast.LENGTH_LONG).show();
                });
            }
        }
    }


    private void getAllowGalleryForGetPODImg() {
        new GetAllowGalleryImageAccessSync(Delivery_Data_View_DWS.this, new StringResponseAsync() {
            @Override
            public void onApiResult(String result) {
                try {
                    if (result.equals("Y")) {
                        allowGalleryImage = true;
                    } else {
                        allowGalleryImage = false;
                    }
                } catch (Exception e) {
                    e.getMessage();
                }
            }
        }).execute();
    }

    private void openCameraOption(int gallery) {
        final Dialog dialog = new Dialog(Delivery_Data_View_DWS.this);
        dialog.setCancelable(true);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.option_take_picture);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        final TextView tv_take_picture = dialog.findViewById(R.id.tv_take_picture);
        final TextView tv_select_picture = dialog.findViewById(R.id.tv_select_picture);


        tv_take_picture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.hide();
                //Intent intent = new Intent(Delivery_Data_View_DWS.this, CustomCameraActivity.class);
                //startActivity(intent);
                checkPODImageIsValid();
            }
        });


        tv_select_picture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.hide();
                selectPicture(gallery);

            }
        });

        dialog.show();
        dialog.getWindow().setGravity(Gravity.BOTTOM);

    }

    private void selectPicture(int gallery) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT) {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(Intent.createChooser(intent, "Select Picture"), gallery);
        } else {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, gallery);
        }
    }


}
