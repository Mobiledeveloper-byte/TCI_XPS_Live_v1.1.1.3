package com.tciexp.ba.user.ba.pickup;

import java.io.Serializable;
import java.lang.ref.WeakReference;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.tciexp.ba.activity.UPIPaymentEnquiryActivity;
import com.tciexp.ba.adapter.DFSCDiscountReportAdapter;
import com.tciexp.ba.databinding.PickUpSummaryBinding;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.model.DFSCDiscountReportModel;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.model.UPIPaymentEnquiryModel;
import com.tciexp.ba.room.pickup.entry.Division;
import com.tciexp.ba.room.pickup.bkg_slip.BkgSlip;
import com.tciexp.ba.room.pickup.bkg_slip.BkgSlipViewModel;
import com.tciexp.ba.room.pickup.entry.PickupViewModel;
import com.tciexp.ba.room.pickup.esticker.Esticker;
import com.tciexp.ba.room.pickup.esticker.EstickerViewModel;
import com.tciexp.ba.soap_sync_data.GetDFSCDiscountListAsync;
import com.tciexp.ba.soap_sync_data.GetRemainingStickerCountAsync;
import com.tciexp.ba.tcixps.delevery.async.SyncDwbOrStickerAsync;
import com.tciexp.ba.user.ba.pickup.model.BkgSlipDwbListModel;
import com.tciexp.ba.user.ba.pickup.model.PrintDocketDetailsListModel;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupProposedActivity;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringResponse;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.user.ba.Data_Sync_Submenu;
import com.tciexp.ba.util.StringArrayResponseAsync;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import com.tciexp.ba.R;

import com.tciexp.ba.db.DBHandler_Delivery;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;

import javax.net.ssl.TrustManager;

import static com.tciexp.ba.db.DBHandler_Delivery.div_code;

public class PickUp_Summary_Report extends AppCompatActivity implements OnClickListener {
    private static final String TAG = "PickUp_Summary_Report";
    private static final String SYNC_STICKER = "STK";
    private static final String SYNC_DWB = "DKT";
    Context context;
    Button pickup_ok, pickup_cancel, pickupbarcode, btnpickupUpload, printReceipt, mPrintBkgSlip;
    public static ArrayList<String> simplifiedList = new ArrayList<String>();
    String dwnld_dws_data;
    String br_code, ba_dcode, imei, pickupbranch;
    String branch_name_d, ba_code_d, ba_name_dt, submenuitem;
    String simId, tnumber, Imei;
    String tota_summry;
    TextView pickupsumm, txtpickUpUpload;
    String ttl;
    String cnt;
    //    private int surfaceCnt = 0, airCnt = 0, gtaCnt = 0, intlCnt = 0;
    static DBHandler_Delivery db;
    SharedPreferences customSharedPreference;
    private ImageView track_consign, branch, freightCalculator;
    private static BkgSlipViewModel bkgSlipViewModel;
    private static EstickerViewModel estickerViewModel;
    private PickupViewModel pickupViewModel;
    private ArrayList<BkgSlip> lBkgSlips = new ArrayList<>();
    private ArrayList<Esticker> lEsticker = new ArrayList<>();
    private ArrayList<Division> divisions = new ArrayList<>();
    private PickUpSummaryBinding binding;
    public static TrustManager[] trustManagers;
    private  DFSCDiscountReportAdapter dfscDiscountReportAdapter;
    ArrayList<DFSCDiscountReportModel> discountReportModels =new ArrayList<>();


    // String
    // StringUrl="http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";//live
    // url
    String StringUrl = "";// test url

    // String
    // StringUrl="http://210.210.3.65/Android_Mobile_Application_Testing_Live/Service.asmx";
    @SuppressLint("NewApi")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.pick_up_summary);
//        setContentView(R.layout.pick_up_summary);

        //bkgSlipViewModel = ViewModelProviders.of(this).get(BkgSlipViewModel.class);
       // estickerViewModel = ViewModelProviders.of(this).get(EstickerViewModel.class);
        //pickupViewModel = ViewModelProviders.of(this).get(PickupViewModel.class);
        StringUrl = Util.TestURL(this);

        track_consign = (ImageView) findViewById(R.id.main_consignment_tracking);
        branch = (ImageView) findViewById(R.id.main_branch_locator);
        freightCalculator = (ImageView) findViewById(R.id.main_freight_calculator);

        track_consign.setOnClickListener(this);
        branch.setOnClickListener(this);
        freightCalculator.setOnClickListener(this);

        context = this;
        ActionBar actionBar = getSupportActionBar();

        actionBar.setIcon(R.drawable.tci_express_logo_main);

        actionBar.show();

        actionBar.setDisplayShowTitleEnabled(false);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color
                .parseColor("#FFFFFF")));

        actionBar.setDisplayHomeAsUpEnabled(true);
        db = new DBHandler_Delivery(context);
        TelephonyManager tManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            Imei = Util.imeiQ(this);
            simId = Util.imeiQ(this);
        } else {
            simId = tManager.getSimSerialNumber();
            tnumber = tManager.getLine1Number();
            Imei = tManager.getDeviceId();
        }

        Intent intent = getIntent();
        customSharedPreference = getSharedPreferences(BA_Login.MY_PREFS_NAME,
                MODE_PRIVATE);
        pickupbranch = customSharedPreference.getString(BA_Login.PICK_UP_BRANCH, "");
        Log.d("dev_pickup", pickupbranch);
        branch_name_d = intent.getExtras().getString("BRANCH_CODE");
        ba_code_d = intent.getExtras().getString("BA_CODE");
        ba_name_dt = intent.getExtras().getString("BA_NAME");
        Log.d("dev_pickuped", branch_name_d +""+ ba_code_d);

        // submenuitem=intent.getExtras().getString("CHECKED");

        btnpickupUpload = (Button) findViewById(R.id.pickup_upload_btn);
        btnpickupUpload.setOnClickListener(this);
        txtpickUpUpload = (TextView) findViewById(R.id.pickup_uploaddocketcount);
        // Log.e("A|--A",branch_name_d+"|"+ba_code_d+"|"+ba_name_dt);

        /*if (db.getPickUpSubmit().size() > 0) {
            txtpickUpUpload.setText("Remaining Dockets to upload:"+ db.getPickUpSubmit().size());
            // btnpickupUpload.setVisibility(View.VISIBLE);   Arun
        }*/

        pickup_ok = (Button) findViewById(R.id.pick_up_click_101);

        mPrintBkgSlip = findViewById(R.id.btn_pickup_print_bkg_slip);
        printReceipt = (Button) findViewById(R.id.btn_pickup_print_receipt);
        pickup_cancel = (Button) findViewById(R.id.pick_up_cancel_102);

        mPrintBkgSlip.setOnClickListener(this);
        printReceipt.setOnClickListener(this);
        pickup_cancel.setOnClickListener(this);

        pickupsumm = (TextView) findViewById(R.id.pick_up_no_count_103);

        // if(isNetworkAvailable(context))
        //{
            // new AsyncTaskPickUpSumm(context).execute();
        //}
        // else
        // {
        pickupsumm.setText(db.getPickupDocket().size() + "");
        Log.d("branchede_ppick", branch_name_d + " " + pickupsumm);

        // }
        pickup_ok.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pickupsumm.getText().toString().equalsIgnoreCase("0")) {
                    AlertDialog.Builder alert = new AlertDialog.Builder(context);
                    alert.setMessage("You don't have any docket. Sync it before Pickup");
                    alert.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            checkPickupTypeAndSync();
                        }
                    });
                    alert.show();
                } else {
                    checkPickupFormTypeSync();
//                    pd.dismiss();
//                    new PickupTypeAsync().execute();
                }
            }
        });

        // Delete e-Stickers older than 2 days
//        db.deleteAlleSickersTwoDaysOld();
       // estickerViewModel.deleteAlleSickersTwoDaysOld();

        // Delete BKG Slips older than 2 days
//        db.deleteAllBkgSlipsTwoDaysOld();
        //bkgSlipViewModel.deleteAllBkgSlipsTwoDaysOld();

       /* bkgSlipViewModel.getAllBkgSlipDocketsDetails().observe(this, bkgSlips -> {
            for (BkgSlip slip : bkgSlips) {
                lBkgSlips.add(slip);
            }
        });*/

       /* estickerViewModel.getEstickerDwbDetails().observe(this, estickers -> {
            for (Esticker esticker : estickers) {
                lEsticker.add(esticker);
            }
        });*/
        getPickupDivisionwise();

        setBkgBa();

        //get Remaining sticker branch and Ba
        getRemainingBranchSticker();
    }

    private void setBkgBa() {
        String branch = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE_PICKUP, "");
        String name = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_NAME_PICKUP, "");
        binding.tvBkgBa.setText(branch + " / " + baCode + " / " + name);
    }

    public class PickupTypeAsync extends AsyncTask<Void, Void, String> {
        private ProgressDialog pd = null;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pd = Util.showProgressDialog(PickUp_Summary_Report.this);
        }

        @Override
        protected String doInBackground(Void... voids) {
            // Check Pickup form type 'Sync
            checkPickupFormTypeSync();
            return null;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            Util.dismissProgressDialog(pd);
        }
    }

    // SYNC open OLD/NEW pickup form
    private void checkPickupFormTypeSync() {
        String imeiNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String baBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE_PICKUP, "");
        new PickupOldNewAsync(this, imeiNo, simNo, baBrn, baCode, new DelegateStringResponse() {
            @Override
            public void apiResponse(String response) {
//                Log.d(TAG, "apiResponseD: ====> " + response);
                Log.d("responsedfrv", response);

                String oldOrNew = Util.getStringPreferences(PickUp_Summary_Report.this, Util.PREFS_PICKUP_TYPE_SUMMARY, "");
                if (!response.equals(oldOrNew)) {
                    Util.saveStringPreferences(PickUp_Summary_Report.this, Util.PREFS_PICKUP_TYPE_SUMMARY, response);
                    Util.saveStringPreferences(PickUp_Summary_Report.this, Util.PREFS_PICKUP_TYPE, response);
//                    ProgressDialog pd = Util.showProgressDialog(PickUp_Summary_Report.this);

                    ProgressDialog pd = new ProgressDialog(PickUp_Summary_Report.this);
//                    pd.setMessage("Loading. Please wait...");
                    pd.setMessage("ZZZ......");
                    pd.setIndeterminate(false);
                    pd.setCancelable(false);
                    pd.show();
                    syncDockets();
                    pd.dismiss();
//                    Util.dismissProgressDialog(pd);
                }
                if (db.getPickupDocket().size() > 0) {
                    openPickupForm();
                } else {
                    Toast.makeText(context, "Syncing...Please wait", Toast.LENGTH_SHORT).show();
//                    Toast.makeText(context, "PickupSummaryReport_263: DWB Not available", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) {
            }
        }).execute();
    }


    private void syncDockets() {
        // Delete old DWB's
        db.deleteAllPickUpDocket();
        //pickupViewModel.deleteAllPickUpDivision();

        // DATA SYNC - Dockets
        TelephonyManager tManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        String imei, simId = null;
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            imei = Util.imeiQ(this);
            simId = Util.imeiQ(this);
        } else {
            simId = tManager.getSimSerialNumber();
            imei = tManager.getDeviceId();
        }

        new Data_Sync_Submenu.AsyncTaskPickUpSumm(this, simId, imei, true).execute();    //.get();
//        Util.resetActivity(this);

/*        try {
//            ProgressDialog pd = Util.showProgressDialog(this);
            new Data_Sync_Submenu.AsyncTaskPickUpSumm(this, simId, imei).execute();    //.get();
            Util.resetActivity(this);
//            Util.dismissProgressDialog(pd);
        } catch (ExecutionException e) {
            e.printStackTrace();
            Toast.makeText(context, "PickpSummary_289: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } catch (InterruptedException e) {
            e.printStackTrace();
            Toast.makeText(context, "PickpSummary_292: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }*/
    }

    private void openPickupForm() {
        // Dockets already Sync
        String oldOrNew = Util.getStringPreferences(PickUp_Summary_Report.this, Util.PREFS_PICKUP_TYPE_SUMMARY, "");
        if (oldOrNew.equals("NEW")) {
            Intent i = new Intent(PickUp_Summary_Report.this, PickupProposedActivity.class);
//                        Intent i = new Intent(PickUp_Summary_Report.this, PickupRoomActivity.class);
            i.putExtra("brnch_cde", branch_name_d.toString());
            i.putExtra("BA_CODE_dt", ba_code_d.toString());
            i.putExtra("BA_Name_dt", ba_name_dt.toString());
            startActivity(i);
        } else if (oldOrNew.equals("OLD")) {
            Intent i = new Intent(PickUp_Summary_Report.this, PickupNewActivity.class);
            i.putExtra("brnch_cde", branch_name_d.toString());
            i.putExtra("BA_CODE_dt", ba_code_d.toString());
            i.putExtra("BA_Name_dt", ba_name_dt.toString());
            startActivity(i);
        } else {
            Toast.makeText(context, "PickupSummary_Report_312: An error occured", Toast.LENGTH_SHORT).show();
        }
    }

    private void getPickupDivisionwiseRoom() {
        pickupViewModel.getPickupDivision().observe(this, divisions -> {
           // Log.d(TAG, "getPickupDivisionwise: ======>  Divisions - " + divisions.size());
            int surface = 0, air = 0, gta = 0, intl = 0;
            int totalDummmy = 0;

            for (Division division : divisions) {
                String divCode = division.getDivCode();

                if (divCode.equals("21")) {
                    surface++;     // SUR
                } else if (divCode.equals("22") || divCode.equals("26")) {
                    air++;         // AIR
                } else if (divCode.equals("25")) {
                    gta++;         // GTA
                }
//                else if (divCode.equals("26")) {
//                    intl++;        // INTL
//                }
                totalDummmy++;
            }
            //Log.d(TAG, "getPickupDivisionwise: =========> TOTAL - " + totalDummmy);
            binding.tvSurface.setText("" + surface);
            binding.tvAir.setText("" + air);
            binding.tvGta.setText("" + gta);
//            binding.tvIntl.setText("" + intl);
        });
    }

    private void getPickupDivisionwise() {
        String pickupType = Util.getStringPreferences(context, Util.PREFS_PICKUP_TYPE, "");
        if (pickupType.equals("NEW")) {
            binding.llDwbSplitupAutoOnly.setVisibility(View.VISIBLE);
            binding.llDwbType.setVisibility(View.GONE);
            autoDwbSplitup();
        } else {
            binding.llDwbSplitupAutoOnly.setVisibility(View.GONE);
            binding.llDwbType.setVisibility(View.VISIBLE);
            manualDwbSplitup();
        }
    }

    private void manualDwbSplitup() {
        ArrayList<HashMap<String, String>> divLst = db.getPickupDocket();
        int surface = 0, air = 0, gta = 0, intl = 0;
        int totalDummmy = 0;

        //Log.d(TAG, "manualDwbSplitup: ======>  divLst_SIZE - " + divLst.size());

        for (HashMap<String, String> divMap : divLst) {
            String divCode = divMap.get(div_code);

            if (divCode.equals("21")) {
                surface++;     // SUR
            } else if (divCode.equals("22") || divCode.equals("26")) {
                air++;         // AIR
            } else if (divCode.equals("25")) {
                gta++;         // GTA
            }
//                else if (divCode.equals("26")) {
//                    intl++;        // INTL
//                }
            totalDummmy++;
        }
       // Log.d(TAG, "manualDwbSplitup: =========> TOTAL - " + totalDummmy);
        binding.tvSurface.setText("" + surface);
        binding.tvAir.setText("" + air);
        binding.tvGta.setText("" + gta);
    }

    private void autoDwbSplitup() {
        manualMode();
        autoMode();
        totalAutoInBothModes();
    }

    private void manualMode() {
        ArrayList<HashMap<String, String>> divLst = db.getPickupDocketAutoSplitManual();
        int surface = 0, air = 0, gta = 0, intl = 0;
        int totalDummmy = 0;

        //Log.d(TAG, "manualMode: ======>  divLst_SIZE - " + divLst.size());

        for (HashMap<String, String> divMap : divLst) {
            String divCode = divMap.get(div_code);

            if (divCode.equals("21")) {
                surface++;     // SUR
            } else if (divCode.equals("22") || divCode.equals("26")) {
                air++;         // AIR
            } else if (divCode.equals("25")) {
                gta++;         // GTA
            }
            totalDummmy++;
        }
        //Log.d(TAG, "manualMode: =========> TOTAL - " + totalDummmy);
        binding.tvScManualDwb.setText("" + surface);
        binding.tvAcManualDwb.setText("" + air);
        binding.tvGtaManualDwb.setText("" + gta);
    }

    private void autoMode() {
        ArrayList<HashMap<String, String>> divLst = db.getPickupDocketAutoSplitAuto();
        int surface = 0, air = 0, gta = 0, intl = 0;
        int totalDummmy = 0;

        //Log.d(TAG, "autoMode: ======>  divLst_SIZE - " + divLst.size());

        for (HashMap<String, String> divMap : divLst) {
            String divCode = divMap.get(div_code);

            if (divCode.equals("21")) {
                surface++;     // SUR
            } else if (divCode.equals("22") || divCode.equals("26")) {
                air++;         // AIR
            } else if (divCode.equals("25")) {
                gta++;         // GTA
            }
            totalDummmy++;
        }
        //Log.d(TAG, "autoMode: =========> TOTAL - " + totalDummmy);
        binding.tvScAutoDwb.setText("" + surface);
        binding.tvAcAutoDwb.setText("" + air);
        binding.tvGtaAutoDwb.setText("" + gta);
    }

    private void totalAutoInBothModes() {
        String rawScAuto = binding.tvScAutoDwb.getText().toString();
        String rawAcAuto = binding.tvAcAutoDwb.getText().toString();
        String rawGtaAuto = binding.tvGtaAutoDwb.getText().toString();

        String rawScManual = binding.tvScManualDwb.getText().toString();
        String rawAcManual = binding.tvAcManualDwb.getText().toString();
        String rawGtaManual = binding.tvGtaManualDwb.getText().toString();

        binding.tvSurface.setText("" + (Integer.parseInt(rawScAuto) + Integer.parseInt(rawScManual)));
        binding.tvAir.setText("" + (Integer.parseInt(rawAcAuto) + Integer.parseInt(rawAcManual)));
        binding.tvGta.setText("" + (Integer.parseInt(rawGtaAuto) + Integer.parseInt(rawGtaManual)));
    }

    public void syncEstickers(View v) {
        new SyncDwbOrStickerAsync(this, SYNC_STICKER, response ->
                parseSyncStickerOrDwbResponse(this,response, SYNC_STICKER, "notOpenPage")).execute();
    }

    public void syncBkgSlips(View v) {
        new SyncDwbOrStickerAsync(this, SYNC_DWB, response ->
                parseSyncStickerOrDwbResponse(this,response, SYNC_DWB,"notOpenPage")).execute();
    }


    private void parseSyncStickerOrDwbResponse(Activity activity,String response, String dwbOrStickerFlag,String openPage) {
        try {
            Log.d(TAG, "parseSyncStickerOrDwbResponse: "+ response + "openPage" + openPage);
            JSONObject jObj = new JSONObject(response);
            String flag = jObj.getString("FLAG");
            if (flag.equals("SUCCESS")) {
                //parseJsonResponse(activity,jObj, dwbOrStickerFlag,openPage);
                new InsertStickerDocketInDB(activity,jObj,dwbOrStickerFlag,openPage).execute();
               // Util.customToastView(activity,"Sync Completed");
            } else {
                String errorMsg = jObj.getString("FINAL");
                showErrorMessage(errorMsg);
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Log.e("GetPickUp_Summary_ex: ", e.getMessage());
            Toast.makeText(activity, "PickUp_Summary_Report_231: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("GetPickUp_Summary: ", e.getMessage());
            Toast.makeText(activity, "PickUp_Summary_Report_234: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    public String parseJsonResponse(Activity activity,JSONObject jObj, String dwbOrStickerFlag,String openPage) {
        try {
            String jsonStr = jObj.getString("FINAL");
            JSONArray jArr = new JSONArray(jsonStr);
            if(dwbOrStickerFlag.equals(SYNC_DWB)){
                db.deleteTodayBkgSlipsWhenSync();
            }
            if(dwbOrStickerFlag.equals(SYNC_STICKER)){
                db.deleteTodayeSickersWhenSync();
            }
            for (int i = 0; i < jArr.length(); i++) {
                JSONObject obj = jArr.getJSONObject(i);
                String dwbNo = obj.getString("dwbno");
                String bkgBrn = obj.getString("bkgbrn");
                String dlyBrn = obj.getString("dlybrn");
                String totFrt = obj.getString("totfrt");
                String totSticker = obj.getString("totstickers");
                String bkgDateTime = obj.getString("bkgdatetime");
                String custName = obj.getString("custname");
                String stickerNo = obj.getString("sticker_no");
                String cust_code = obj.getString("cust_code");
                String basis = obj.getString("basis");
                String div_code = obj.getString("divcode");
                String act_wt = obj.getString("actwt");
                String chrg_wt = obj.getString("chrgwt");
                String FRTMSR = obj.getString("FRTMSR");


                if (dwbOrStickerFlag.equals(SYNC_DWB)) {
                    insertSyncDwb(dwbNo, bkgBrn, dlyBrn, totFrt, totSticker, bkgDateTime, custName, stickerNo,cust_code);

                } else if (dwbOrStickerFlag.equals(SYNC_STICKER)) {
                    insertSyncEsticker(dwbNo, bkgBrn, dlyBrn, totFrt, totSticker, bkgDateTime, custName, stickerNo,cust_code,basis,div_code,act_wt,chrg_wt,FRTMSR);
                }
            }
           // pDialog.dismiss();
           // onClickCallNextPageGetInternalData(dwbOrStickerFlag,openPage);
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(context, "PickUp_Summary_Report_264: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return "false";
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "PickUp_Summary_Report_267: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return "false";
        }
        return "success";
    }

    public void onClickCallNextPageGetInternalData(String flag,String openPageFlag){
        if(openPageFlag.equals("openPage")){
            if(flag.equals(SYNC_DWB)){
                new GetBkgSlipDetailsFromDbAsync(this, true).execute();
            }
            if(flag.equals(SYNC_STICKER)){
                new GetStickerFromDbAsync(this).execute();
            }
        }

    }

    private void insertSyncEsticker(String dwb, String bkgBrn, String dlyBrn, String totFrt,
                                    String totSticker, String bkgDateTime, String custName,
                                    String stickerNo,String cust_code,String basis,String div_code,String act_wt,String chrg_wt,String FRTMSR) {
        if (dwb == null || bkgBrn == null || dlyBrn == null || totFrt == null || totSticker == null
                || bkgDateTime == null || custName == null || stickerNo == null) {
            Toast.makeText(context, "PickUp_Summary_Report_276: " +
                            "dwb: " + dwb + "\n" +
                            "bkgBrn: " + bkgBrn + "\n" +
                            "dlyBrn: " + dlyBrn + "\n" +
                            "totFrt: " + totFrt + "\n" +
                            "totSticker: " + totSticker + "\n" +
                            "bkgDateTime: " + bkgDateTime + "\n" +
                            "custName: " + custName + "\n" +
                            "stickerNo: " + stickerNo + "\n"
                    , Toast.LENGTH_LONG).show();
        } else {
            try {
                long id = db.insertSyncStickerDetail(context,dwb, bkgBrn, dlyBrn, totFrt, totSticker, bkgDateTime,custName, stickerNo,cust_code,basis,div_code,act_wt,chrg_wt,FRTMSR);
                //Log.d(TAG, "insertSyncEsticker: =====> " + id);
            } catch (ParseException e) {
                e.printStackTrace();
                Toast.makeText(context, "PickUp_Summary_Report_276: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void insertSyncDwb(String dwb, String bkgBrn, String dlyBrn, String totFrt, String totSticker,
                               String bkgDateTime, String custName, String stickerNo, String cust_code) {
        if (dwb == null || bkgBrn == null || dlyBrn == null || totFrt == null || totSticker == null
                || bkgDateTime == null || custName == null) {
            Toast.makeText(context, "PickUp_Summary_Report_297: " +
                            "dwb: " + dwb + "\n" +
                            "bkgBrn: " + bkgBrn + "\n" +
                            "dlyBrn: " + dlyBrn + "\n" +
                            "totFrt: " + totFrt + "\n" +
                            "totSticker: " + totSticker + "\n" +
                            "bkgDateTime: " + bkgDateTime + "\n" +
                            "custName: " + custName + "\n" +
                            "stickerNo: " + stickerNo + "\n"
                    , Toast.LENGTH_LONG).show();
        } else {
            try {
                db.insertSyncDwbDetail(context,dwb, bkgBrn, dlyBrn, totFrt, totSticker, bkgDateTime, custName, stickerNo,cust_code);
            } catch (ParseException e) {
                e.printStackTrace();
                Toast.makeText(context, "PickUp_Summary_Report_320: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void showErrorMessage(String msg) {
        Util.showAlertMessage(this, "Alert", msg, 0);
    }

    private void checkPickupTypeAndSync() {
        String imeiNo = Util.getStringPreferences(context, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(context, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String baBrn = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        String baCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE_PICKUP, "");
        new PickupOldNewAsync((Activity) context, imeiNo, simNo, baBrn, baCode, new DelegateStringResponse() {
            @Override
            public void apiResponse(String response) {
                Util.saveStringPreferences(context, Util.PREFS_PICKUP_TYPE_SUMMARY, response);
                Util.saveStringPreferences(context, Util.PREFS_PICKUP_TYPE, response);

                Intent datasync = new Intent(PickUp_Summary_Report.this, Data_Sync_Submenu.class);
                datasync.putExtra("brnch_cde", branch_name_d);
                datasync.putExtra("BA_CODE_dt", ba_code_d);
                datasync.putExtra("BA_Name_dt", ba_name_dt);
                datasync.putExtra("CHECKED", "");
                startActivity(datasync);
                finish();
            }

            @Override
            public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) {
            }
        }).execute();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PickupNewActivity.REQUEST_PICKUP_SUMMARY_REFRESH) {
            Intent intent = new Intent(PickUp_Summary_Report.this, PickUp_Summary_Report.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            finish();
            startActivity(intent);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }


    @Override
    protected void onResume() {
        // TODO Auto-generated method stub
               super.onResume();
    }

    @Override
    protected void onRestart() {
        // TODO Auto-generated method stub


        super.onRestart();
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

    public boolean onCreateOptionsMenu(Menu menu) {

        menu.add(ba_name_dt.toString()).setShowAsAction(1);
        // Log.d("Err", tableRow.getProperty(0).toString());

        return true;
    }

/*    public class AsyncTaskPickUpSumm extends
            AsyncTask<String, String, ArrayList<String>> {

        // String URL_data_summ =
        // "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        // String
        // URL_data_summ="http://124.7.209.84/BA_WebService/service.asmx";//test
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "GetAllDocket_PickUp";
        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;

        public AsyncTaskPickUpSumm(Context context) {
            this.context = context;
        }

        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            // dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            simplifiedList = new ArrayList<String>();
        }

        protected ArrayList<String> doInBackground(String... params) {
            // Log.d("rahul","in Do in background");
            publishProgress("Track"); // Calls onProgressUpdate()

            try {
                // SoapEnvelop.VER11 is SOAP Version 1.1 constant
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                        SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                PropertyInfo pi = new PropertyInfo();
                pi.setName("ba_code");

                pi.setValue(customSharedPreference.getString("pickupBA", ""));
                // pi.setValue(ba_code_d.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("branch_code");
                pi.setValue(pickupbranch);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("imei_no");
                pi.setValue(Imei.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("sim_no");
                pi.setValue(simId);
                pi.setType(String.class);
                request.addProperty(pi);
                envelop.dotNet = true;
                // "107940416"
                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                // ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    // Log.d("webservive called","called");

                    SoapObject result = (SoapObject) envelop.bodyIn;

                    // Log.d("D", result.getPropertyCount());

                    SoapObject array = (SoapObject) result.getProperty(0);

                    db.deleteAllPickUpDocket();
                    tota_summry = array.getProperty(0).toString();

                    cnt = String.valueOf(array.getPropertyCount());

                    // Log.d("PickUP Summary", array.toString());

                    // Log.e("Cpunt",String.valueOf(cnt));

                    ttl = String.valueOf(cnt);

                    for (int i = 0; i < array.getPropertyCount(); i++) {
                        String getpr[] = array.getProperty(i).toString()
                                .split("\\|");

                        // Log.d("HArmanValues",
                        // array.getProperty(i).toString());
                        String getdwb = getpr[0];
                        String getCODE = getpr[1];
                        // hashTable.put(getpr[0].trim(), getpr[1].trim());
                        // handler.addDWB(new Contact(1,getCODE,getdwb));
                        // Log.d("HArmanValues", getdwb+"   "+getCODE);
                        db.addPickupDocket(getCODE, getdwb);
                        // simplifiedList.add(array.getProperty(i).toString());

                    }
                    // Log.d("Simpl", simplifiedList.toString());
                } catch (XmlPullParserException e) {
                    e.printStackTrace();
                }
            } catch (Exception e) {
                e.printStackTrace();

            }

            return values;
        }

        protected void onPostExecute(ArrayList<String> result) {
            // TODO Auto-generated method stub

            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();
            try {
                if (tota_summry.equalsIgnoreCase("NULL")) {
                    pickupsumm.setText("0");
                } else {
                    // UtilImage.saveStringPreferences(context, "totsumm",
                    // ttl.toString());
                    pickupsumm.setText(db.getPickupDocket().size() + "");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }

    }*/

    // public void callbr()
    // {
    // List<PackageInfo> PackList = getPackageManager().getInstalledPackages(0);
    // for (int i=0; i < PackList.size(); i++)
    // {
    // PackageInfo PackInfo = PackList.get(i);
    // if ( (PackInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0)
    // {
    // String AppName =
    // PackInfo.applicationInfo.loadLabel(getPackageManager()).toString();
    // Log.e("App № " + Integer.toString(i), AppName);
    // }
    // }
    // }



    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        if (v == pickup_cancel) {
            finish();
        }
        if (v == printReceipt) {

            // sync Stickers List from server                                                 //Arun
            new SyncDwbOrStickerAsync(this, SYNC_STICKER, response ->
                    parseSyncStickerOrDwbResponse(this,response, SYNC_STICKER,"openPage")).execute();


        }
        if (v == mPrintBkgSlip) {

            // Print Booking Receipt
            new SyncDwbOrStickerAsync(this, SYNC_DWB, response ->
                    parseSyncStickerOrDwbResponse(this,response, SYNC_DWB,"openPage")).execute();

        }
        if (v == btnpickupUpload) {
            if (isNetworkAvailable(context)) {
               // uploadPickupByType();  Arun
            } else {
                AlertDialog.Builder alert = new AlertDialog.Builder(context);
                alert.setMessage("Need an internet to upload");
                alert.setPositiveButton("Ok",
                        new DialogInterface.OnClickListener() {

                            @Override
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                // TODO Auto-generated method stub
                                Intent intent = new Intent(
                                        android.provider.Settings.ACTION_WIFI_SETTINGS);
                                startActivity(intent);
                                dialog.dismiss();
                            }
                        });
                alert.show();

            }
        }
        if (v == track_consign) {
            Intent tr = new Intent(PickUp_Summary_Report.this, TciExpressConsignmentTracking.class);
            startActivity(tr);
        } else if (v == branch) {
            Intent tr = new Intent(PickUp_Summary_Report.this, TciExpressBranchLocator.class);
            startActivity(tr);
        } else if (v == freightCalculator) {
//            Intent tr = new Intent(PickUp_Summary_Report.this, TciExpressFreightCalculator.class);
            Intent tr = new Intent(this, MsrHelpEnquiryActivity.class);
            tr.putExtra("baName", Util.getStringPreferences(context,
                    Util.PREFS_SESSION_BA_NAME, ""));
            tr.putExtra("branch", Util.getStringPreferences(context,
                    Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));
            tr.putExtra("baCode", Util.getStringPreferences(context,
                    Util.PREFS_SESSION_BA_CODE_PICKUP, ""));
            startActivity(tr);
        }
    }


    /**
     * Stickers List
     */
    public static class GetStickerFromDbAsync extends AsyncTask<Void, Void, ArrayList<PrintDocketDetailsListModel>> {
        private WeakReference<Activity> ref;
        private ProgressDialog dialog;

        public GetStickerFromDbAsync(Activity activity) {
            this.ref = new WeakReference<Activity>(activity);
        }



        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            dialog = new ProgressDialog(ref.get());
            dialog.setMessage("Getting dockets..");
            dialog.setCancelable(false);
            dialog.show();
        }

        @Override
        protected ArrayList<PrintDocketDetailsListModel> doInBackground(Void... voids) {
//            ArrayList<PrintSoftStickersListModel> stickersDtls = null;
            ArrayList<PrintDocketDetailsListModel> docketDtlList = null;
            try {
                DBHandler_Delivery handler = db;
//                stickersDtls =  handler.getAllStickers();
                docketDtlList = handler.getAllDocketsDetails();

            } catch (Exception e) {
                e.printStackTrace();
            }
            return docketDtlList;
        }

        @Override
        protected void onPostExecute(ArrayList<PrintDocketDetailsListModel> docketDtlList) {
            super.onPostExecute(docketDtlList);

            if (ref.get().isFinishing()) return;

            dialog.dismiss();

            // Dockets List Logic
            if (docketDtlList != null) {
                if (!docketDtlList.isEmpty()) {
                    Intent intent = new Intent(ref.get(), PrintDocketWiseListActivity.class);
                    intent.putExtra("docketDtlList", docketDtlList);
                    ref.get().startActivity(intent);
                } else {
                    Toast.makeText(ref.get(), "No stickers available for printing!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(ref.get(), "Error getting stickers", Toast.LENGTH_SHORT).show();
            }
        }
    }


   /* public static class GetBkgSlipDetailsFromDbAsync extends AsyncTask<Void, Void, ArrayList<PrintDocketDetailsListModel>> {
        private WeakReference<Activity> ref;
        private ProgressDialog dialog;

        public GetBkgSlipDetailsFromDbAsync(Activity activity) {
            this.ref = new WeakReference<Activity>(activity);
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            dialog = new ProgressDialog(ref.get());
            dialog.setMessage("Please wait..");
            dialog.setCancelable(false);
            dialog.show();
        }

        @Override
        protected ArrayList<PrintDocketDetailsListModel> doInBackground(Void... voids) {
//            ArrayList<PrintSoftStickersListModel> stickersDtls = null;
            ArrayList<PrintDocketDetailsListModel> docketDtlList = null;
            try {
                DBHandler_Delivery handler = db;
//                stickersDtls =  handler.getAllStickers();
                docketDtlList = handler.getAllBkgSlipDocketsDetails();

            } catch (Exception e) {
                e.printStackTrace();
            }
            return docketDtlList;
        }

        @Override
        protected void onPostExecute(ArrayList<PrintDocketDetailsListModel> docketDtlList) {
            super.onPostExecute(docketDtlList);

            if (ref.get().isFinishing()) return;

            dialog.dismiss();

            if (docketDtlList != null) {
                if (!docketDtlList.isEmpty()) {
                    Intent intent = new Intent(ref.get(), PickupBkgSlipDocketListActivity.class);
                    intent.putExtra("docketDtlList", docketDtlList);
                    ref.get().startActivity(intent);
                } else {
                    Toast.makeText(ref.get(), "No Booking Slip available for printing!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(ref.get(), "Error getting Booking Slip", Toast.LENGTH_SHORT).show();
            }
        }
    }*/

    /**
     * BKG SLIP List
     */
    public static class GetBkgSlipDetailsFromDbAsync extends AsyncTask<Void, Void,ArrayList<BkgSlipDwbListModel>> {
        private WeakReference<AppCompatActivity> ref;
        private ProgressDialog dialog;
        //        private String dwbNo;
        private boolean wantToFinishActivity;
        private ArrayList<BkgSlip> bkgSlipLst = new ArrayList<>();

        public GetBkgSlipDetailsFromDbAsync(AppCompatActivity activity, boolean wantToFinishActivity) {
            this.ref = new WeakReference<AppCompatActivity>(activity);
//            this.dwbNo = dwbNo;
            this.wantToFinishActivity = wantToFinishActivity;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            dialog = new ProgressDialog(ref.get());
            dialog.setMessage("Getting stickers of docket..");
            dialog.setCancelable(false);
            dialog.show();
        }

        @Override
        protected ArrayList<BkgSlipDwbListModel> doInBackground(Void... voids) {
//            ArrayList<PrintSoftStickersListModel> stickersDtls = null;
            ArrayList<BkgSlipDwbListModel> stickersList = null;
            try {
                DBHandler_Delivery handler = new DBHandler_Delivery(ref.get());
//                stickersDtls =  handler.getAllStickers();
                stickersList = handler.getAllBkgSlipDocketsDetails();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return stickersList;
        }

        @Override
        protected void onPostExecute(ArrayList<BkgSlipDwbListModel> stickersList) {
            super.onPostExecute(stickersList);

            if (ref.get().isFinishing()) return;

            dialog.dismiss();

            // Stickers List Logic

            if (stickersList != null) {
                if (!stickersList.isEmpty()) {
                    // Refresh Activity if needed
                    if (wantToFinishActivity) {
//                    ref.get().finish();
                        Activity activity = ref.get();
                        Intent intent = activity.getIntent();
                        activity.finish();
                        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                        activity.startActivity(intent);
                    }
                    Bundle modalDataList = new Bundle();
                    modalDataList.putSerializable("ARRAYLIST",(Serializable)stickersList);
                    Intent intent = new Intent(ref.get(), PickupBkgSlipDocketListActivity.class);
//                    Intent intent = new Intent(ref.get(), BkgSlipDocketListRoomActivity.class);
                    intent.putExtra("bkgSlipData", modalDataList);
                    ref.get().startActivity(intent);

/*                    bkgSlipViewModel.getBkgSlips().observe(ref.get(), bkgSlips -> {
                        for (BkgSlip slip : bkgSlips) {
                            bkgSlipLst.add(slip);
                        }
                    });

                    Intent intent = new Intent(ref.get(), BkgSlipDocketListRoomActivity.class);
                    intent.putExtra("bkgSlipData", bkgSlipLst);
                    ref.get().startActivity(intent);*/


//                    Intent intent = new Intent(ref.get(), BkgSlipDocketListRoomActivity.class);
//                    intent.putExtra("bkgSlipData", lBkgSlips);
//                    ref.get().startActivity(intent);

/*                    bkgSlipViewModel.getBkgSlips().observe(ref.get(), bkgSlips -> {
                        ArrayList<BkgSlip> bkgSlipLst = new ArrayList<>();
                        for (BkgSlip slip: bkgSlipLst) {
                            bkgSlipLst.add(slip);
                        }
                        Intent intent = new Intent(ref.get(), BkgSlipDocketListRoomActivity.class);
                        intent.putExtra("bkgSlipData", bkgSlipLst);
//                        intent.putExtra("bkgSlipData", bkgSlips);
                        ref.get().startActivity(intent);
                    });*/
//                    BkgSlip[] bkgSlips = bkgSlipViewModel.getBkgSlips().observe();
                } else {
                    Toast.makeText(ref.get(), "No BKG Slip available for printing!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(ref.get(), "Error getting BKG Slip", Toast.LENGTH_SHORT).show();
            }
        }
    }


//    public class InsertStickerDocketInDB extends AsyncTask<String,Void ,String>{
//        public JSONObject jObj;
//        public String dwbOrStickerFlag,openPage, msg;
//        private WeakReference<AppCompatActivity> ref;
//        private ProgressDialog dialog;
//
//        public InsertStickerDocketInDB(Activity activity,JSONObject jObj,String dwbOrStickerFlag,String openPage){
//            this.jObj =jObj;
//            this.ref = new WeakReference<AppCompatActivity>((AppCompatActivity) activity);
//            this.dwbOrStickerFlag=dwbOrStickerFlag;
//            this.openPage=openPage;
//        }
//
//        @Override
//        protected void onPreExecute() {
//            super.onPreExecute();
//            dialog = new ProgressDialog(ref.get());
//            dialog.setMessage("Please wait..");
//            dialog.setCancelable(false);
//            dialog.show();
//        }
//
//        @Override
//        protected String doInBackground(String... strings) {
//
//            msg = parseJsonResponse(ref.get(),jObj, dwbOrStickerFlag,openPage);
//            return msg;
//        }
//
//        @Override
//        protected void onPostExecute(String result) {
//            super.onPostExecute(result);
//            if (ref.get().isFinishing()) return;
//            dialog.dismiss();
//            if(result.equalsIgnoreCase("success")){
//                onClickCallNextPageGetInternalData(dwbOrStickerFlag,openPage);
//                Util.customToastView(ref.get(),"Sync Completed");
//            }
//        }
//    }


    public class InsertStickerDocketInDB extends AsyncTask<String, Void, String> {
        private WeakReference<AppCompatActivity> ref;
        private ProgressDialog dialog;
        private JSONObject jObj;
        private String dwbOrStickerFlag, openPage;

        public InsertStickerDocketInDB(Activity activity, JSONObject jObj, String dwbOrStickerFlag, String openPage) {
            this.jObj = jObj;
            this.ref = new WeakReference<>((AppCompatActivity) activity);
            this.dwbOrStickerFlag = dwbOrStickerFlag;
            this.openPage = openPage;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            AppCompatActivity activity = ref.get();
            if (activity != null && !activity.isFinishing()) {
                dialog = new ProgressDialog(activity);
                dialog.setMessage("Please wait..");
                dialog.setCancelable(false);
                dialog.show();
            }
        }

        @Override
        protected String doInBackground(String... strings) {
            return parseJsonResponse(ref.get(), jObj, dwbOrStickerFlag, openPage);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            AppCompatActivity activity = ref.get();
            if (activity != null && !activity.isFinishing()) {
                if (dialog != null && dialog.isShowing()) {
                    dialog.dismiss();
                }
                if (result.equalsIgnoreCase("success")) {
                    onClickCallNextPageGetInternalData(dwbOrStickerFlag, openPage);
                    //Util.customToastView(activity, "Sync Completed");
                }
            }
        }
    }



    private void getRemainingBranchSticker(){
        new GetRemainingStickerCountAsync(PickUp_Summary_Report.this, new StringArrayResponseAsync() {
            @Override
            public void onApiResult(String[] result) {
                try {
                    String Branch = result[0];
                    String BA = result[1];
                    String[] branchVal = Branch.split("-");
                    String[] baVal = BA.split("-");
                    binding.branchStickerNoCountValue.setText(branchVal[1]);
                    binding.baStickerNoCountValue.setText(baVal[1]);
                }catch (Exception e){
                   Toast.makeText(PickUp_Summary_Report.this,"Please try again!",Toast.LENGTH_LONG).show();
                }

            }
        }).execute();
    }


    ///////------------------------------- DFSC DISCOUNT REPORT-------------------------///////

    public void pickupSummary(View view){
        binding.btnPickupShow.setTextColor(getResources().getColor(R.color.green));
        binding.btnDfscShow.setTextColor(getResources().getColor(R.color.grey));
        binding.rlPickupSummary.setVisibility(View.VISIBLE);
        binding.rlDfscReport.setVisibility(View.GONE);
    }
    public void dfscDiscount(View view){
        binding.btnPickupShow.setTextColor(getResources().getColor(R.color.grey));
        binding.btnDfscShow.setTextColor(getResources().getColor(R.color.green));
        binding.rlPickupSummary.setVisibility(View.GONE);
        binding.rlDfscReport.setVisibility(View.VISIBLE);


        getDfscDiscountList();

    }

    private void getDfscDiscountList(){
        new GetDFSCDiscountListAsync(PickUp_Summary_Report.this, Util.getStringPreferences(PickUp_Summary_Report.this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""), new StringResponseAsync() {
            @Override
            public void onApiResult(String result) {
                //Log.d("result=>",result.toString());
                try {
                    discountReportModels.clear();
                    JSONObject object = new JSONObject(result);
                    if(object.getString("Status").equalsIgnoreCase("Success")){
                        JSONArray jsonArray = object.optJSONArray("DFSC_Disc_det");
                        if(jsonArray.length()>0) {
                            for (int i = 0; i < jsonArray.length(); i++) {
                                DFSCDiscountReportModel dfscModel = new DFSCDiscountReportModel();
                                JSONObject json = jsonArray.getJSONObject(i);
                                dfscModel.setBRANCH(json.getString("BRANCH"));
                                dfscModel.setCUST_CODE(json.getString("CUST_CODE"));
                                dfscModel.setCUST_NAME(json.getString("CUST_NAME"));
                                dfscModel.setCHARGE_WEIGHT(json.getString("CHARGE_WEIGHT"));
                                dfscModel.setPINCODE_DEST(json.getString("PINCODE_DEST"));
                                dfscModel.setAPPROVED_DICNT(json.getString("APPROVED_DICNT"));
                                dfscModel.setAPPROVE_STATUS(json.getString("APPROVE_STATUS"));
                                dfscModel.setCharge_DFSC_AMT(json.getString("charge_DFSC_AMT"));
                                discountReportModels.add(dfscModel);
                            }
                            setAdapterData();
                        }
                    }else {
                        Util.showAlertMessage(PickUp_Summary_Report.this,"",object.getString("Status"),0);
                    }
                }catch (Exception e){
                    Util.showAlertMessage(PickUp_Summary_Report.this,"","Please try again! Data not found!!",0);
                }
            }
        }).execute();
    }

    private void setAdapterData(){
        dfscDiscountReportAdapter =  new DFSCDiscountReportAdapter(PickUp_Summary_Report.this,discountReportModels);
        binding.recyclerViewDFSC.setAdapter(dfscDiscountReportAdapter);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getApplicationContext(),LinearLayoutManager.VERTICAL, false);
        binding.recyclerViewDFSC.setLayoutManager(linearLayoutManager);
        dfscDiscountReportAdapter.notifyDataSetChanged();
    }

}
