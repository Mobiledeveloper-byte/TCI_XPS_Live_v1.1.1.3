package com.tciexp.ba.user.ba;

import java.nio.channels.AsynchronousCloseException;
import java.util.ArrayList;
import java.util.Hashtable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.db.PickupOperations;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.model.PickupDivisionCodesModel;
import com.tciexp.ba.user.ba.datasync_async.IntlCountriesAsync;
import com.tciexp.ba.user.ba.datasync_async.IntlGatewaysAsync;
import com.tciexp.ba.user.ba.delivery.Delevery_Summary_Report;
import com.tciexp.ba.user.ba.pickup.async.GetAllPackingAsync;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.user.ba.pickup.PickUp_Summary_Report;
import com.tciexp.ba.tab.pager.DBHandler_Cl;
import com.tciexp.ba.util.CRMSoapCall;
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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.AdapterView.OnItemClickListener;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

public class Data_Sync_Submenu extends AppCompatActivity implements View.OnClickListener {
    private static final String TAG = "Data_Sync_Submenu";
    Context context;
    Hashtable<String, String> hashTable = new Hashtable<String, String>();
    //public static ArrayList<String> arrayBookingCode;
    String dwnld_dws_data;
    String br_code, ba_dcode, imei;
    String branch_name_d, ba_code_d, ba_name_dt;
    private static String pickup_branch;
    private static String simId, tnumber, Imei;
    TextView picup, delevery, barcode;
    ListView mainlist;
    ArrayAdapter<String> arrayAdapter;
    String submenudata;
    String checked;
    public static final String CUST_CODE = "CUST_CODE";
    public static final String CUST_NAME = "CUST_NAME";
    public static final String FLAG = "FLAG";
    public static final String TBB = "TBB";
    public static final String MOBILE = "MOBILE";
    public static final String SHOW_DWB_NO = "SHOW_DWB_NO";
    public static final String SUPP_SHOW = "SUPP_SHOW";
    private static String StringUrl = "";// test url

    public static ArrayList<String> goodsdata = new ArrayList<String>();
    static DBHandler_Delivery handler;
    private static DBHandler_Cl dbhandle;
    String[] detail;
    //    String[] detail = new String[]{"DOWNLOAD PICKUP DATA", "DELIVERY DATA"};
    private SharedPreferences customSharedPreference;
    private ImageView track_consign, branch, freightCalculator;


    @SuppressLint("NewApi")
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.data_sync_submenu);

        // Check PICKUP layout - OLD/NEW
//        OldOrNewPickupHelper.syncOldOrNewPickup(this);

        String userType = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "");
        if (userType.equalsIgnoreCase("V")) {
            detail = new String[]{"DELIVERY DATA"};
        } else {
            detail = new String[]{"DELIVERY DATA", "DOWNLOAD PICKUP DATA"};
        }

        StringUrl = Util.TestURL(this);//test url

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
        customSharedPreference = getSharedPreferences(BA_Login.MY_PREFS_NAME, MODE_PRIVATE);

        pickup_branch = customSharedPreference.getString(BA_Login.PICK_UP_BRANCH, "");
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
        try {
            branch_name_d = intent.getExtras().getString("brnch_cde");

            Log.d("dev_branchfrv", branch_name_d);

            ba_code_d = intent.getExtras().getString("BA_CODE_dt");

            ba_name_dt = intent.getExtras().getString("BA_Name_dt");

            submenudata = intent.getExtras().getString("CHECKED");
        } catch (Exception e) {
            // TODO: handle exception
        }
        findViewsById();

        handler = new DBHandler_Delivery(this);
        dbhandle = new DBHandler_Cl(this);
        if (isNetworkAvailable(context)) {
            // AsyncTaskRunner runner = new AsyncTaskRunner();
            // runner.execute();

            AsyncTaskPickUpSumm asyn = new AsyncTaskPickUpSumm(this, simId, imei, false);
            asyn.execute();

            // DATA SYNC - Booking Basis
            new AsyncTaskBookingCode(context).execute();

//            new AsyncTaskGoodsCode(context).execute();

            // DATA SYNC - Customers
            new AsyncTaskCust(context).execute();

            // DATA SYNC - International
            handler.deleteAllIntlCountries();
            handler.deleteAllIntlGateways();

            new IntlCountriesAsync(this).execute();
            new IntlGatewaysAsync(this).execute();

            // DATA SYNC - Packings
            handler.deleteAllPackings();
            new GetAllPackingAsync(this).execute();

//            new AsyncAllDivisions().execute();
        } else {
            AlertDialog alertDialog = new AlertDialog.Builder(context).create();
            alertDialog.setTitle("Network !");
            alertDialog.setMessage("Internet Connection Not Availabe !"
                    + "Please Check Internet Connection");
            alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    // TODO Add your code for the button here.
                }
            });
            // Set the Icon for the Dialog
            alertDialog.setIcon(R.drawable.ntw);
            alertDialog.show();
        }
        arrayAdapter = new ArrayAdapter<String>(Data_Sync_Submenu.this,
                R.layout.list_text_layout, detail);

        mainlist.setAdapter(arrayAdapter);

        mainlist.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        mainlist.setOnItemClickListener(new OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view,
                                    int position, long id) {

                checked = (String) parent.getItemAtPosition(position);

                if (position == 0) {
                    Intent in = new Intent(Data_Sync_Submenu.this, Delevery_Summary_Report.class);
                    in.putExtra("BRANCH_CODE", branch_name_d.toString());
                    in.putExtra("BA_CODE", ba_code_d.toString());
                    in.putExtra("BA_NAME", ba_name_dt.toString());
                    startActivity(in);
                } else if (position == 1) {
                    Intent intent = new Intent(Data_Sync_Submenu.this, PickUp_Summary_Report.class);
                    intent.putExtra("BRANCH_CODE", branch_name_d.toString());
                    intent.putExtra("BA_CODE", ba_code_d.toString());
                    intent.putExtra("BA_NAME", ba_name_dt.toString());
                    startActivity(intent);
                }
            }

        });
    }

    @Override
    public void onClick(View v) {
        if (v == track_consign) {
            Intent tr = new Intent(Data_Sync_Submenu.this, TciExpressConsignmentTracking.class);
            startActivity(tr);
        } else if (v == branch) {
            Intent tr = new Intent(Data_Sync_Submenu.this, TciExpressBranchLocator.class);
            startActivity(tr);
        } else if (v == freightCalculator) {
//            Intent tr = new Intent(Data_Sync_Submenu.this, TciExpressFreightCalculator.class);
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
        // Log.d("Err", tableRow.getProperty(0).toString());

        return true;
    }

    private void findViewsById() {
        // TODO Auto-generated method stub
        mainlist = (ListView) findViewById(R.id.rs_listViewid_sublist_012);
    }

    public static boolean isNetworkAvailable(Context ctx) {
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

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Data_Sync_Submenu.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }


    public static class AsyncTaskPickUpSumm extends AsyncTask<String, String, ArrayList<String>> {
        final String NAMESPACE = "http://tempuri.org/";
        String METHOD;
        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;
        private String URL;
        String getpr;
        private DBHandler_Delivery db;
        private String baCode, pickupBranch, imei, simNo;
        private SharedPreferences customPreference;
        // FOR old and new pickup
        String pickupType;
        private boolean resetActivity;

        public AsyncTaskPickUpSumm(AppCompatActivity context, String simNo, String imei, boolean resetActivity) {
            this.context = context;
            this.imei = imei;
            this.simNo = simNo;
            this.resetActivity = resetActivity;

            //pickupViewModel = ViewModelProviders.of(context).get(PickupViewModel.class);

            URL = Util.TestURL(context);
            db = new DBHandler_Delivery(context);

//            baCode = Util.getStringPreferences(context, "pickupBA", "");
//            pickupBranch = Util.getStringPreferences(context, BA_Login.PICK_UP_BRANCH, "");

            baCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE_PICKUP, "");
            pickupBranch = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");

            pickupType = Util.getStringPreferences(context, Util.PREFS_PICKUP_TYPE, "");
            if (pickupType.equals("NEW")) {
                METHOD = MethodsConstants.METHOD_GET_ALL_DOCKETS_CUSTCODE;
            } else {
                METHOD = MethodsConstants.METHOD_GET_ALL_DOCKETS_MANUAL;
            }
        }

        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            dialog = new ProgressDialog(context);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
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
                pi.setValue(baCode);
//                pi.setValue("FRVBA02837");
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("branch_code");
                pi.setValue(pickupBranch);
//                pi.setValue("XKNL");
                pi.setType(String.class);
                request.addProperty(pi);


                pi = new PropertyInfo();
                pi.setName("imei_no");
                pi.setValue(imei);
//                pi.setValue("41DED77B7EB1F823");
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("sim_no");
                pi.setValue(simNo);
//                pi.setValue("41DED77B7EB1F823");
                pi.setType(String.class);
                request.addProperty(pi);

                envelop.dotNet = true;
                // "107940416"
                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(URL,600000);
                //Log.d("URL AND METHOD=>",URL+"\n"+METHOD);
                // ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    // Log.d("webservive called","called");

//                    SoapFault error = (SoapFault) envelop.bodyIn;
//                    Log.d(TAG, "doInBackground: ==========> " + error.toString());
//                    System.out.println("Error message : =======> " + error.toString());

                    SoapObject result = (SoapObject) envelop.bodyIn;
                    SoapObject array = (SoapObject) result.getProperty(0);
                    //Log.d(TAG, "doInBackground: ==========> " + array.toString());
                    db.deleteAllPickUpDocket();
                   // pickupViewModel.deleteAllPickUpDivision();

                    for (int i = 0; i < array.getPropertyCount(); i++) {
                        Log.d(TAG, "doInBackground: =========> CNT - " + array.toString());
                        String getpr[] = array.getProperty(i).toString().split("\\|");
                        pickupType = Util.getStringPreferences(context, Util.PREFS_PICKUP_TYPE, "");
//                        if (pickupType.equals("NEW")) {
                        String getdwb = getpr[0];
                        String getCODE = getpr[1];
                        String getCustCode = getpr[2];
                        db.addPickupDocket(getCODE, getdwb, getCustCode);
                       // pickupViewModel.insertPickupDivision(new Division(getCODE, getdwb, getCustCode));
//                        } else {
//                            String getdwb = getpr[0];
//                            String getCODE = getpr[1];
//                            db.addPickupDocket(getCODE, getdwb);
//                        }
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
            // Empty DB object
            if (db != null)
                db = null;

            if (dialog != null && dialog.isShowing())
                dialog.dismiss();
            try {
                if (resetActivity) {
                    Util.resetActivity((Activity) context);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }
    }

    // ////////goods async task
    public class AsyncTaskGoodsCode extends
            AsyncTask<String, String, ArrayList<String>> {
        // String URL = "http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_GOODS_CODE;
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
            // Log.d("rahul branch","in Do in background");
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

                    // Log.d("Basis", ": "+result.getProperty(0));

                    SoapObject array = (SoapObject) result.getProperty(0);

                    String goodscode = array.getProperty(0).toString();
                    // Log.d("goodscode", goodscode);
                    handler.deletePickUpGoods();
                    handler.insertPickUpGoods("hintGoods", "-- Select Goods Code --");
                    for (int i = 0; i < array.getPropertyCount(); i++) {

                        // goodsdata.add(array.getProperty(i).toString().trim());
                        String gdscode[] = array.getProperty(i).toString()
                                .split("\\|");
                        // String gds=gdscode[1];
                        // Log.d("ID", gdscode[0]);
                        // .d("Value", gdscode[1]);
                        handler.insertPickUpGoods(gdscode[0], gdscode[1]);
                        // goodsdata.add(gdscode[1]);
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
                new AsyncTaskBookingCode(context).execute();
                // ArrayAdapter<String> dataAdapter = new
                // ArrayAdapter<String>(context,android.R.layout.simple_spinner_item,
                // goodslist);
                //
                // dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                //
                // goodscodespi.setAdapter(dataAdapter);
                //

            } catch (Exception ex) {

                ex.printStackTrace();
                ex.getMessage();

            }

        }
    }


    public static class AsyncTaskBookingCode extends
            AsyncTask<String, String, ArrayList<String>> {
        // String URL = "http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_BOOKING_BASIS;
        String basisspiner;
        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;
        private String url;
        private DBHandler_Delivery db;

        public AsyncTaskBookingCode(Context context) {
            this.context = context;
            url = Util.TestURL(context);
            db = new DBHandler_Delivery(context);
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
            // Log.d("rahul branch","in Do in background");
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
                HttpTransportSE httpTransport = new HttpTransportSE(url);

                httpTransport.debug = true;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    SoapObject result = (SoapObject) envelop.bodyIn;
                    // Log.d("Basis", ": "+result.getProperty(0));
                    SoapObject array = (SoapObject) result.getProperty(0);

                    String goodscode = array.getProperty(0).toString();
                    // Log.d("goodscode", goodscode);
                    db.deletePickUpBooking();
                    db.insertPickUpBooking("hintBooking", "Select Basis","Y");
                    for (int i = 0; i < array.getPropertyCount(); i++) {

                        // goodsdata.add(array.getProperty(i).toString().trim());
                        String gdscode[] = array.getProperty(i).toString()
                                .split("\\-");

                        //Log.d(TAG, "doInBackground: BASIS:::========>  " + gdscode[0] + " , " + gdscode[1]+ " , " +gdscode[2]);

                        db.insertPickUpBooking(gdscode[0], gdscode[1],gdscode[2]);
                        // String gds=gdscode[1];
                        // Log.d("ID", gdscode[0]);
                        // .d("Value", gdscode[1]);

                        // goodsdata.add(gdscode[1]);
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


                // ArrayAdapter<String> dataAdapter = new
                // ArrayAdapter<String>(context,android.R.layout.simple_spinner_item,
                // goodslist);
                //
                // dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                //
                // goodscodespi.setAdapter(dataAdapter);
                //

            } catch (Exception ex) {

                ex.printStackTrace();
                ex.getMessage();

            }

        }
    }

    public static class AsyncTaskCust extends    AsyncTask<String, String, ArrayList<String>> {
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_GET_ALL_CUSTOMERS_AUTO_SUPPLIER;
        Context context;
        ArrayList<String> custcodelist = new ArrayList<String>();
        String Responce, branchCode;
        public ArrayList<String> values;
        public ProgressDialog dialog;
        private String url;
        private DBHandler_Cl db;

        public AsyncTaskCust(Context context) {
            this.context = context;
            db = new DBHandler_Cl(context);
            url = Util.TestURL(context);
            branchCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        }

        //
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            // Log.d("XPS Main","Rahul Task Start");
            publishProgress("XPS Start"); // Calls onProgressUpdate()
            try {
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;

                PropertyInfo pi = new PropertyInfo();
                pi.setName("branch_code");
                pi.setValue(branchCode);
                //pi.setValue("XNGD");
                pi.setType(String.class);
                request.addProperty(pi);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request);
//                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                HttpTransportSE httpTransport = new HttpTransportSE(url,600000);
                httpTransport.debug = true;

                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    SoapObject result = (SoapObject) envelop.bodyIn;

                    Responce = result.getProperty(0).toString();
                    db.deleteAllCustCode("N");
                    JSONArray jsonArray = new JSONArray(Responce);
                    Log.d(TAG, "doInBackground_Cust: ========> " + jsonArray);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        custcodelist.add(jsonObject.getString(CUST_CODE));
                        db.addCustCode(jsonObject.getString(CUST_CODE),
                                jsonObject.getString(FLAG),
                                jsonObject.getString(TBB),
                                jsonObject.getString(CUST_NAME).toUpperCase(),
                                jsonObject.getString(MOBILE),
                                jsonObject.getString(SHOW_DWB_NO),
                                jsonObject.getString(SUPP_SHOW),"N","",
                                jsonObject.getString("CFT_RATE"),
                                jsonObject.getString("CFT_COMPULSORY"),
                                jsonObject.getString("CFT_DEFAULT_RATE"),
                                jsonObject.getString("CUST_LOCATION"),
                                jsonObject.getString("CONTRACT_DATE"),
                                jsonObject.getString("LOC_DAYS"),
                                jsonObject.getString("NATIONAL_FLAG"),
                                jsonObject.getString("NAME_EDIT"),
                                jsonObject.getString("MBG_BKG"),
                                jsonObject.getString("SUNDRY_CUST")
                        );
//                                jsonObject.getString("NATIONAL_FLAG"));
                        Log.d(TAG, "doInBackground_Cust: =====> " + jsonObject.toString());
                    }
                    /*for (int i = 0; i < array.getPropertyCount(); i++) {
                        custcodelist.add(array.getProperty(i).toString().trim());

						db.addCustCode(array.getProperty(i).toString().trim());
					}*/
                    System.gc();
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
            if (db != null)
                db = null;
            if (dialog != null && dialog.isShowing())
                dialog.dismiss();
            try {

            } catch (Exception ex) {

            }

        }
    }


    // Async All Divisions
    public static class AsyncAllDivisions extends AsyncTask<Void, Void, String> {
        private ProgressDialog pDialog;
        private Context context;

        public AsyncAllDivisions(Context context){
            this.context = context;
        }
        @Override
        protected void onPreExecute() {
           /* pDialog = new ProgressDialog(Data_Sync_Submenu.this);
            pDialog.setMessage("Loading..Please wait!");
            pDialog.setCancelable(false);
            pDialog.show();*/
        }

        @Override
        protected String doInBackground(Void... params) {
            String response = null;
            try {
                final String METHOD = MethodsConstants.METHOD_ALL_DIV;
                CRMSoapCall soapCall = new CRMSoapCall();
                response = soapCall.SoapCallingSTR(Util.TestURL(context), METHOD, Util.NameSpace(), null);
            } catch (Exception e) {
                e.printStackTrace();
            }

            return response;
        }

        @Override
        protected void onPostExecute(String response) {
           // pDialog.dismiss();
            ArrayList<PickupDivisionCodesModel> divCodeList = new ArrayList<>();
            if (response != null) {
                try {
                    JSONArray resultArr = new JSONArray(response);
                    int len = resultArr.length();
                    new DBHandler_Delivery(context).deleteAllDivisionCode();
                    for (int i = 0; i < len; i++) {
                        JSONObject resultObj = resultArr.getJSONObject(i);

                        String divName = resultObj.getString("NAME");
                        String divValue = resultObj.getString("CODE");
                        String GDN_FLAG = resultObj.getString("GDN_FLAG");
                        PickupOperations.insertPickupDivDetails(context, divName, divValue,GDN_FLAG);
                        /*PickupDivisionCodesModel divisionCodes = new PickupDivisionCodesModel(divName, divValue);
                        divCodeList.add(divisionCodes);*/
                        //Log.d("division=>",divName+", "+ divValue+", "+GDN_FLAG);
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                //UtilImage.showAlertMessage(DataSync.this, "Div code not found", "Division code not found..Retry", 0);
            }
        }
    }

    //-------------------- GetAllCustomer_For Counter Booking --------------------///
    public static class GetCounterBookingCustomerAsync extends AsyncTask<String, String, ArrayList<String>> {
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_GetAllCustomers_GodownBkg;
        Context context;
        ArrayList<String> custcodelist = new ArrayList<String>();
        String Responce, branchCode;
        public ArrayList<String> values;
        public ProgressDialog dialog;
        private String url;
        private DBHandler_Cl db;

        public GetCounterBookingCustomerAsync(Context context) {
            this.context = context;
            db = new DBHandler_Cl(context);
            url = Util.TestURL(context);
            branchCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        }

        //
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            // Log.d("XPS Main","Rahul Task Start");
            publishProgress("XPS Start"); // Calls onProgressUpdate()
            try {
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                        SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;

                PropertyInfo pi = new PropertyInfo();
                pi.setName("branch_code");
                pi.setValue(branchCode);
                pi.setType(String.class);
                request.addProperty(pi);

                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

//                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                HttpTransportSE httpTransport = new HttpTransportSE(url, 600000);
                httpTransport.debug = true;

                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    SoapObject result = (SoapObject) envelop.bodyIn;

                    Responce = result.getProperty(0).toString();
                    JSONArray jsonArray = new JSONArray(Responce);
                     //Log.d(TAG, "doInBackground: ========> " + jsonArray);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        custcodelist.add(jsonObject.getString(CUST_CODE));
                        db.addCustCode(jsonObject.getString(CUST_CODE),
                                jsonObject.getString(FLAG),
                                jsonObject.getString(TBB),
                                jsonObject.getString(CUST_NAME).toUpperCase(),
                                jsonObject.getString(MOBILE),
                                jsonObject.getString(SHOW_DWB_NO),
                                jsonObject.getString(SUPP_SHOW),"Y","",
                                jsonObject.getString("CFT_RATE"),
                                jsonObject.getString("CFT_COMPULSORY"),
                                jsonObject.getString("CFT_DEFAULT_RATE"),
                                jsonObject.getString("CUST_LOCATION"),
                                jsonObject.getString("CONTRACT_DATE"),
                                jsonObject.getString("LOC_DAYS"),
                                jsonObject.getString("NATIONAL_FLAG"),
                                jsonObject.getString("NAME_EDIT"),
                                jsonObject.getString("MBG_BKG"),
                                jsonObject.getString("SUNDRY_CUST")
                        );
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
            if (db != null)
                db = null;
            if (dialog != null && dialog.isShowing())
                dialog.dismiss();


        }
    }



}