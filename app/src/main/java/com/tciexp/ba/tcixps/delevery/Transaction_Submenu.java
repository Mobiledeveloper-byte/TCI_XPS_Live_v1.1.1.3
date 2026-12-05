package com.tciexp.ba.tcixps.delevery;

import java.nio.channels.AsynchronousCloseException;
import java.util.ArrayList;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.List;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import com.tciexp.ba.R;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.user.ba.Data_Sync_Submenu;
import com.tciexp.ba.user.ba.delivery.Delivery_Data_View_DWS;
import com.tciexp.ba.user.ba.pickup.OnlineMbgPickup;
import com.tciexp.ba.user.ba.pickup.PickUp_Summary_Report;
import com.tciexp.ba.tab.pager.DBHandler_Cl;
import com.tciexp.ba.tab.pager.NameVO;
import com.tciexp.ba.user.ba.pickup.PickupOldNewAsync;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringResponse;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.Util;

import com.tciexp.ba.db.Contact;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.entity.dc_dwb_Class;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.Toast;

public class Transaction_Submenu extends Activity implements View.OnClickListener{
    Context context;
    String[] detail;
//  String[] detail = new String[]{"PICKUP", "DELIVERY"};
    ProgressDialog PD;
    String adddecode;
    public ArrayList<String> simplifiedList = new ArrayList<String>();
    public ArrayList<String> decodelist = new ArrayList<String>();
    String dwnld_dws_data;
    String br_code, ba_dcode, imei;
    String branch_name_d, ba_code_d, ba_name_dt;
    String simId, tnumber, Imei;
    TextView picup, delevery;
    ListView mainlist;
    String submenudata;
    String as = null;
    String ab = null;
    ArrayAdapter<String> dc_no_adpt;
    ArrayAdapter<String> arrayAdapter;
    public ArrayList<String> dwb_list = new ArrayList<String>();
    public ArrayList<String> dc_detail_data = new ArrayList<String>();
    //String StringUrl="http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";//live url
    String StringUrl = "";//test url
    //  String StringUrl="http://210.210.3.65/Android_Mobile_Application_Testing_Live/Service.asmx";
    String checked;
    public static final String MyDCPreference = "DCDWB";
    public static final String MyDWBPreference = "DWB";
    SharedPreferences dwbdc;
    DBHandler_Delivery handler;
    public String DWB_NO = "";
    String DWB_NO1 = "";
    String MR_NO = "";
    String MR_NO1 = "";
    String MR_DT = "";
    String MR_DT1 = "";
    String MR_AMOUNT = "";
    public static String MR_AMOUNT1 = "";
    public String COMM_AMT = "";
    public String COMM_AMT1 = "";
    public String DWB_BOOKING_BASIS = "";
    public String DWB_BOOKING_BASIS1 = "";
    public String ACTUAL_WEIGHT = "";
    public String ACTUAL_WEIGHT1 = "";
    public String CHARGED_WEIGHT = "";
    public String CHARGED_WEIGHT1 = "";
    public String TOT_PKGS = "";
    public String TOT_PKGS1 = "";
    public String TOT_FREIGHT = "";
    public String TOT_FREIGHT1 = "";
    public String COD_YN = "";
    public String COD_YN1 = "";
    public String COD_AMT = "";
    public String COD_AMT1 = "";
    public String DC_NO1 = "";
    public String otp_value = "";
    public String CNEEMOBILE_value = "";
    public String FEEDBACK_value = "";
    public String DC_DATE_value = "";
    public String ID_PROOF_Flag = "";
    public String POD_IMG_Flag = "";
    public String Wheel_Flag = "";
    SharedPreferences customSharedPreference;
    public static final String SHARED_PREFS_DC = "MyDcDistances";
    public Dictionary<String, String> dict = new Hashtable<String, String>();
    DBHandler_Cl dbhand;
    private ImageView track_consign, branch, freightCalculator;

    @SuppressLint("NewApi")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.transaction_submenu);

        // Check PICKUP layout - OLD/NEW
//        OldOrNewPickupHelper.syncOldOrNewPickup(this);

        String userType = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "");
        if (userType.equalsIgnoreCase("V")) {
            detail = new String[]{"DELIVERY"};
        } else {
            detail = new String[]{ "DELIVERY", "PICKUP"};
        }
//,"ONLINE MBG PICKUP"
//        customSharedPreference = getSharedPreferences(SHARED_PREFS_DC, MODE_PRIVATE);
//        String distanceForDC = customSharedPreference.getString("distanceDC", null);
//        Toast.makeText(Transaction_Submenu.this, "" + distanceForDC, Toast.LENGTH_LONG).show();

        StringUrl = Util.TestURL(this);

        track_consign = (ImageView) findViewById(R.id.main_consignment_tracking);
        branch = (ImageView) findViewById(R.id.main_branch_locator);
        freightCalculator = (ImageView) findViewById(R.id.main_freight_calculator);

        track_consign = (ImageView) findViewById(R.id.main_consignment_tracking);
        branch = (ImageView) findViewById(R.id.main_branch_locator);
        freightCalculator = (ImageView) findViewById(R.id.main_freight_calculator);

        track_consign.setOnClickListener(this);
        branch.setOnClickListener(this);
        freightCalculator.setOnClickListener(this);

        context = this;

        ActionBar actionBar = getActionBar();

        actionBar.setIcon(R.drawable.tci_express_logo_main);

        actionBar.show();

        actionBar.setDisplayShowTitleEnabled(false);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));

        getActionBar().setDisplayHomeAsUpEnabled(true);

        dwbdc = getSharedPreferences(MyDCPreference, Context.MODE_PRIVATE);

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

        branch_name_d = intent.getExtras().getString("brnch_cde");

        ba_code_d = intent.getExtras().getString("BA_CODE_dt");

        ba_name_dt = intent.getExtras().getString("BA_Name_dt");

        submenudata = intent.getExtras().getString("CHECKED");

        findViewsById();

        if (isNetworkAvailable(context)) {

            if (!Util.PREFS_SESSION_USER_TYPE.equalsIgnoreCase("V")) {
                new AsyncTaskDwb(context).execute();
            }
            new AsyncTask_Decode(context).execute();
        } else {
            mainlist.setOnItemClickListener(new OnItemClickListener() {
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    checked = (String) parent.getItemAtPosition(position);
                    if (position == 0) {
                        Intent in = new Intent(Transaction_Submenu.this, Delivery_Data_View_DWS.class);
                        in.putExtra("BRANCH_CODE", branch_name_d.toString());
                        in.putExtra("BA_CODE", ba_code_d.toString());
                        in.putExtra("BA_NAME", ba_name_dt.toString());
                        in.putExtra("from", "yes");
                        Util.saveStringPreferences(context, "uri", "");
                        startActivity(in);
                    }
                    if (position == 1) {
                        Intent intent = new Intent(Transaction_Submenu.this, PickUp_Summary_Report.class);
                        intent.putExtra("BRANCH_CODE", branch_name_d.toString());
                        intent.putExtra("BA_CODE", ba_code_d.toString());
                        intent.putExtra("BA_NAME", ba_name_dt.toString());
                        startActivity(intent);
                    }
                    else if (position == 2){
                        Intent intent = new Intent(Transaction_Submenu.this, OnlineMbgPickup.class);
                        intent.putExtra("BRANCH_CODE", branch_name_d.toString());
                        intent.putExtra("BA_CODE", ba_code_d.toString());
                        intent.putExtra("BA_NAME", ba_name_dt.toString());
                        startActivity(intent);
                    }
                }
            });
        }
        handler = new DBHandler_Delivery(this);
        dbhand = new DBHandler_Cl(this);

        arrayAdapter = new ArrayAdapter<String>(Transaction_Submenu.this, R.layout.list_text_layout, detail);

        mainlist.setAdapter(arrayAdapter);

        mainlist.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        mainlist.setOnItemClickListener(new OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                checked = (String) parent.getItemAtPosition(position);

                if (position == 0) {
                    Intent in = new Intent(Transaction_Submenu.this, Delivery_Data_View_DWS.class);

                    in.putExtra("BRANCH_CODE", branch_name_d.toString());
                    in.putExtra("BA_CODE", ba_code_d.toString());
                    in.putExtra("BA_NAME", ba_name_dt.toString());
                    in.putExtra("from", "yes");
                    Util.saveStringPreferences(context, "uri", "");
                    startActivity(in);
                }
                if (position == 1) {
                    handler = new DBHandler_Delivery(Transaction_Submenu.this);

                    List<Contact> nameVOList = handler.getContacts();
                    if (nameVOList.size() == 0) {
                        checkPickupTypeBeforeSync();
                    } else {
                        Intent intent = new Intent(Transaction_Submenu.this, PickUp_Summary_Report.class);
                        intent.putExtra("BRANCH_CODE", branch_name_d.toString());
                        intent.putExtra("BA_CODE", ba_code_d.toString());
                        intent.putExtra("BA_NAME", ba_name_dt.toString());
                        startActivity(intent);
                    }
                }

                if (position == 2){
                    Intent intent = new Intent(Transaction_Submenu.this, OnlineMbgPickup.class);
                    intent.putExtra("BRANCH_CODE", branch_name_d.toString());
                    intent.putExtra("BA_CODE", ba_code_d.toString());
                    intent.putExtra("BA_NAME", ba_name_dt.toString());
                    startActivity(intent);
                }
            }

        });


    }

    private void checkPickupTypeBeforeSync() {
        String imeiNo = Util.getStringPreferences(context, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(context, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String baBrn = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        String baCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, "");
        new PickupOldNewAsync((Activity) context, imeiNo, simNo, baBrn, baCode, new DelegateStringResponse() {
            @Override
            public void apiResponse(String response) {
                Util.saveStringPreferences(context, Util.PREFS_PICKUP_TYPE, response);

                Intent datasync = new Intent(Transaction_Submenu.this, Data_Sync_Submenu.class);
                datasync.putExtra("brnch_cde", branch_name_d.toString());
                datasync.putExtra("BA_CODE_dt", ba_code_d.toString());
                datasync.putExtra("BA_Name_dt", ba_name_dt.toString());
                datasync.putExtra("CHECKED", checked.toString());
                startActivity(datasync);
            }

            @Override
            public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) { }
        }).execute();
    }

    @Override
    public void onClick(View v) {
        if (v == track_consign) {
            Intent tr = new Intent(Transaction_Submenu.this, TciExpressConsignmentTracking.class);
            startActivity(tr);
        } else if (v == branch) {
            Intent tr = new Intent(Transaction_Submenu.this, TciExpressBranchLocator.class);
            startActivity(tr);
        } else if (v == freightCalculator) {
//            Intent tr = new Intent(Transaction_Submenu.this, TciExpressFreightCalculator.class);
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

    public boolean onCreateOptionsMenu(Menu menu) {

        menu.add(ba_name_dt.toString()).setShowAsAction(1);


        return true;
    }

    private void findViewsById() {
        // TODO Auto-generated method stub
        mainlist = (ListView) findViewById(R.id.rs_listViewid_sublist_012_rahul_101);
    }

    public boolean isNetworkAvailable(Context ctx) {
        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting() && cm.getActiveNetworkInfo().isAvailable() && cm.getActiveNetworkInfo().isConnected()) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                Transaction_Submenu.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }


    //decode task
    public class AsyncTask_Decode extends AsyncTask<String, String, ArrayList<String>> {

        final String NAMESPACE = "http://tempuri.org/";
        //final String METHOD = MethodsConstants.METHOD_DECODE;
        final String METHOD = MethodsConstants.METHOD_DECODE_UNDLYPHOTO;

        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;

        public AsyncTask_Decode(Context context) {
            this.context = context;
        }

        //
        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            // dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            // simplifiedList=new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            //Log.d("rahul branch", "in Do in background");
            publishProgress("Decode"); // Calls onProgressUpdate()
            try {
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request);
                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                // ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);

                    SoapObject decode = (SoapObject) envelop.bodyIn;

                   // Log.d("Decode:--", decode.getProperty(0).toString());

                    SoapObject array = (SoapObject) decode.getProperty(0);
                    dbhand.deleteAllNames();
                    for (int i = 0; i < array.getPropertyCount(); i++) {

                        String[] s = array.getProperty(i).toString().trim().split("\\^");

                        adddecode = s[0].toString() + "-" + s[1].toString() + "-" + s[2].toString();
                        Log.d("ADDcode: ", adddecode);
                        dbhand.addNameVO(new NameVO(1, s[0].toString(), s[1].toString(), s[2].toString()));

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

                //StringBuffer details=new StringBuffer();
                //  List<NameVO> nameVOList = dbhand.getAllNameVOdwb();
                //Log.e("NameVO", String.valueOf(nameVOList.toString()));

            } catch (Exception ex) {

                ex.printStackTrace();
                ex.getMessage();

            }
        }
    }

    ////
    public class AsyncTaskDwb extends AsyncTask<String, String, ArrayList<String>> {

        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_DOCKET_DELIVERY_CNEE_CALL;
        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;
        String rahuyl_dwb_data;

        public AsyncTaskDwb(Context context) {
            this.context = context;
        }

        String DC_NO = "";
        String DWB_NO = "";
        String MR_NO = "";
        String MR_DT = "";
        String MR_AMOUNT = "";
        String COMM_AMT = "";
        String DWB_BOOKING_BASIS = "";
        String ACTUAL_WEIGHT = "";
        String CHARGED_WEIGHT = "";
        String TOT_PKGS = "";
        String TOT_FREIGHT = "";
        String COD_YN = "";
        String CODAMT = "";
        String CUST_CODE = "";
        String CUST_MOBILE = "";
        String OTP = "";
        String CNEEMOBILE = "";
        String FEEDBACK = "";
        String DC_DATE = "";
        String ID_PROOF = "";
        String POD_IMG = "";
        String Wheel_Type = "";

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            // dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            // simplifiedList=new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            publishProgress("Track"); // Calls onProgressUpdate()

            try {
                // SoapEnvelop.VER11 is SOAP Version 1.1 constant
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                PropertyInfo pi = new PropertyInfo();
                pi.setName("branch_code");
                pi.setValue(branch_name_d);
                //pi.setValue("XBPL");
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("ba_code");
                String userType = Util.getStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, "");
                String vendorLorryNo = Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, "");
                if (userType.equalsIgnoreCase("V")) {
                    pi.setValue(vendorLorryNo);
                } else {
                    pi.setValue(ba_code_d);
                    //pi.setValue("BA01074");
                }
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("sim_no");
                pi.setValue(simId);
                //pi.setValue("0B405703E3D1BBE2");
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("imei_no");
                pi.setValue(Imei);
                //pi.setValue("0B405703E3D1BBE2");
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("user_type");
                String sessionUserType = Util.getStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, "");
                pi.setValue(sessionUserType);
                pi.setType(String.class);
                request.addProperty(pi);

                Log.d("NameVO=>", request.toString());
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    SoapObject result1 = (SoapObject) envelop.bodyIn;
                    SoapObject array = (SoapObject) result1.getProperty(0);
                    rahuyl_dwb_data = result1.getProperty(0).toString();
                    handler.deleteAllNames();
                    Log.d("NameVO=>", String.valueOf(array.toString()));
                    for (int i = 0; i < array.getPropertyCount(); i++) {
                        String dwbtot[] = array.getProperty(i).toString().split("\\|");
                        DC_NO = dwbtot[0];
                        String r0[] = DC_NO.split("\\=");
                        DC_NO1 = r0[1];

                        DWB_NO = dwbtot[1];
                        String r1[] = DWB_NO.split("\\=");
                        DWB_NO1 = r1[1];

                        MR_NO = dwbtot[2];
                        String r2[] = MR_NO.split("\\=");
                        MR_NO1 = r2[1];

                        MR_DT = dwbtot[3];
                        String r3[] = MR_DT.split("\\=");
                        MR_DT1 = r3[1];

                        MR_AMOUNT = dwbtot[4];
                        String r4[] = MR_AMOUNT.split("\\=");
                        MR_AMOUNT1 = r4[1];

                        COMM_AMT = dwbtot[5];
                        String r5[] = COMM_AMT.split("\\=");
                        COMM_AMT1 = r5[1];

                        DWB_BOOKING_BASIS = dwbtot[6];
                        String r6[] = DWB_BOOKING_BASIS.split("\\=");
                        DWB_BOOKING_BASIS1 = r6[1];

                        ACTUAL_WEIGHT = dwbtot[7];
                        String r7[] = ACTUAL_WEIGHT.split("\\=");
                        ACTUAL_WEIGHT1 = r7[1];

                        CHARGED_WEIGHT = dwbtot[8];
                        String r8[] = CHARGED_WEIGHT.split("\\=");
                        CHARGED_WEIGHT1 = r8[1];

                        TOT_PKGS = dwbtot[9];
                        String r9[] = TOT_PKGS.split("\\=");
                        TOT_PKGS1 = r9[1];

                        TOT_FREIGHT = dwbtot[10];
                        String r10[] = TOT_FREIGHT.split("\\=");
                        TOT_FREIGHT1 = r10[1];

                        COD_YN = dwbtot[11];
                        String r11[] = COD_YN.split("\\=");
                        COD_YN1 = r11[1];

                        COD_AMT = dwbtot[12];
                        String r12[] = COD_AMT.split("\\=");
                        COD_AMT1 = r12[1];

                        CUST_CODE = dwbtot[13];
                        String r13[] = CUST_CODE.split("\\=");
                        CUST_CODE = r13[1];

                        CUST_MOBILE = dwbtot[14];
                        String r14[] = CUST_MOBILE.split("\\=");

                        if (r14.length > 1)
                            CUST_MOBILE = r14[1];
                        else
                            CUST_MOBILE = "";

                        OTP = dwbtot[15];
                        String r15[] = OTP.split("\\=");
                        otp_value = r15[1];

                        CNEEMOBILE = dwbtot[16];
                        String r16[] = CNEEMOBILE.split("\\=");
                        CNEEMOBILE_value = r16[1];

                        FEEDBACK = dwbtot[17];
                        String r17[] = FEEDBACK.split("\\=");
                        FEEDBACK_value = r17[1];

                        DC_DATE = dwbtot[18];
                        String r18[] = DC_DATE.split("\\=");
                        DC_DATE_value = r18[1];

                        ID_PROOF = dwbtot[19];
                        String r19[] = ID_PROOF.split("\\=");
                        ID_PROOF_Flag = r19[1].trim();

                        POD_IMG = dwbtot[20];
                        String r20[] = POD_IMG.split("\\=");
                        POD_IMG_Flag = r20[1].trim();

                        Wheel_Type = dwbtot[21];
                        String r21[] = Wheel_Type.split("\\=");
                        Wheel_Flag = r21[1].trim();


                        handler.addNameVO(new dc_dwb_Class(1, DC_NO1, DWB_NO1, MR_NO1, MR_DT1, MR_AMOUNT1, COMM_AMT1,
                                DWB_BOOKING_BASIS1, ACTUAL_WEIGHT1, CHARGED_WEIGHT1,
                                TOT_PKGS1, TOT_FREIGHT1, COD_YN1, COD_AMT1, CUST_CODE, CUST_MOBILE,otp_value,CNEEMOBILE_value
                                ,FEEDBACK_value,DC_DATE_value,ID_PROOF_Flag,POD_IMG_Flag,Wheel_Flag));

                    }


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
            if (isFinishing()) {
                return;
            }

            if (dialog.isShowing())
                dialog.dismiss();
            try {

            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }

    }

    @Override
    protected void onStart() {
        super.onStart();
        Handler handler=new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if(Util.checkLoginSession(Transaction_Submenu.this)){
                    return;
                }
            }
        },1000);
    }
}