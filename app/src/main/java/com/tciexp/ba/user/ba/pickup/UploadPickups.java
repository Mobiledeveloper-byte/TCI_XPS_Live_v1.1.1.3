package com.tciexp.ba.user.ba.pickup;

import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;

import com.tciexp.ba.db.PickupOperations;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupProposedActivity;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.Util;

import com.tciexp.ba.R;

import com.tciexp.ba.db.DBHandler_Delivery;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

/*
 //Receiving Intents 
 i.putExtra("brnch_cde", branch_name_d.toString());
 i.putExtra("BA_CODE_dt", ba_code_d.toString());
 i.putExtra("BA_Name_dt", ba_name_dt.toString());*/

public class UploadPickups extends Activity implements android.view.View.OnClickListener {
    private static final String TAG = "UploadPickups";
    public static final String INVOICE_JSON_STRING = "inv_json";
    DBHandler_Delivery db;
    ListView listUploadPickup;
    ArrayList<HashMap<String, String>> arrayPickup;
    PickupAdapter adapter;
    int ItEmId = 1;
    public static String strDocketNo = "DOCKET_NO";
    SharedPreferences customSharedPreference;
    TextView txt_upload;
    String strUserName, pickupbranch, strBACode;
    LinearLayout ll_upload;

    @SuppressLint("NewApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // TODO Auto-generated method stub
        super.onCreate(savedInstanceState);
        setContentView(R.layout.upload_pickups);

        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        // actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        getActionBar().setDisplayHomeAsUpEnabled(true);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color
                .parseColor("#FFFFFF")));
        customSharedPreference = getSharedPreferences(BA_Login.MY_PREFS_NAME, MODE_PRIVATE);
        db = new DBHandler_Delivery(this);
        listUploadPickup = (ListView) findViewById(R.id.list_upload_pickups);
        txt_upload = (TextView) findViewById(R.id.txt_upload_all);
        txt_upload.setOnClickListener(this);
        ll_upload = (LinearLayout) findViewById(R.id.ll_pending);
        ll_upload.setOnClickListener(this);
        try {
            strUserName = getIntent().getStringExtra("BA_Name_dt");
            //pickupbranch = getIntent().getStringExtra("brnch_cde");
            strBACode = getIntent().getStringExtra("BA_CODE_dt");

            customSharedPreference = getSharedPreferences(BA_Login.MY_PREFS_NAME,
                    MODE_PRIVATE);
            pickupbranch = customSharedPreference.getString(BA_Login.PICK_UP_BRANCH, "");
        } catch (Exception e) {
            // TODO: handle exception
        }


        arrayPickup = new ArrayList<>();
        //arrayPickup = db.getPickUpSubmit();
        adapter = new PickupAdapter(this, arrayPickup, "edit");
        listUploadPickup.setAdapter(adapter);
        listUploadPickup.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> parent, View view,
                                    int position, long id) {
                Intent i;

                String dwb = arrayPickup.get(position).get(DBHandler_Delivery.pickup_docketNo);
                String oldOrNew = Util.getStringPreferences(UploadPickups.this, Util.PREFS_PICKUP_TYPE, "");
                if (oldOrNew.equals("NEW") || dwb.isEmpty()) {
                    i = new Intent(UploadPickups.this, PickupProposedActivity.class);
//                    i = new Intent(UploadPickups.this, PickupRoomActivity.class);
                } else {
                    i = new Intent(UploadPickups.this, PickupNewActivity.class);
                }
                i.putExtra("brnch_cde", pickupbranch);
                i.putExtra("BA_CODE_dt", strBACode);
                i.putExtra("BA_Name_dt", strUserName);
                String basis = arrayPickup.get(position).get(DBHandler_Delivery.pickup_basis);
                i.putExtra("BasisCode", basis);

                // FOR old and new pickup
                String pickupType = Util.getStringPreferences(UploadPickups.this, Util.PREFS_PICKUP_TYPE, "");

                String dwbNo;
                if (pickupType.equals("NEW") || dwb.isEmpty()) {
                    dwbNo = arrayPickup.get(position).get(DBHandler_Delivery.pickup_id);
                } else {
                    dwbNo = arrayPickup.get(position).get(DBHandler_Delivery.pickup_docketNo);
                }

                i.putExtra(strDocketNo, dwbNo);
                /**
                 *  NOTE:: Invoice no. is temporarily empty, uncomment below if needed
                 */
//                i.putExtra(INVOICE_JSON_STRING, addInvoiceDetails(null, null, dwbNo));
                i.putExtra(INVOICE_JSON_STRING, "");
                startActivity(i);

                // Finish current Activity
                UploadPickups.this.finish();
            }
        });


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


    @Override
    protected void onRestart() {
        // TODO Auto-generated method stub
        if (!isNetworkAvailable(UploadPickups.this)) {
            AlertDialog.Builder alert = new AlertDialog.Builder(UploadPickups.this);
            alert.setMessage("Need an internet to upload");
            alert.setPositiveButton("Ok",
                    new DialogInterface.OnClickListener() {

                        @Override
                        public void onClick(DialogInterface dialog,
                                            int which) {
                            // TODO Auto-generated method stub
                            finish();
                        }
                    });
            alert.show();

        }
        super.onRestart();
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        if (v == txt_upload) {
            if (Util.isNetworkAvailable(UploadPickups.this)) {
               // new UploadPending(UploadPickups.this).execute();   Arun
            } else {
                String title = getResources().getString(R.string.title_internet_connection);
                String msg = getResources().getString(R.string.check_internet_connection);
                Util.showAlertMessage(this, title, msg, R.drawable.wirelessntwrk);
            }
            /**
             *  Temporary - Delete all Invoice and pickup details to UPLOAD with upload button with below code and functions
             */
            /*DBHandler_Delivery handler = new DBHandler_Delivery(UploadPickups.this);
            handler.deleteAllInvoice();
            handler.deleteAllPickupSubmit();*/
        }
    }

    /*class UploadPending extends AsyncTask<Void, Void, Void> {
        String String_URL = Util.TestURL(UploadPickups.this);// Test
        final String NAMESPACE = "http://tempuri.org/";
        //final String METHOD = "Docket_Pickup_Submit_Final";
        String METHOD;
        private Context context;
        private String pickupType;


        public UploadPending(Context context) {
            this.context = context;

            // FOR old and new pickup
            pickupType = Util.getStringPreferences(context, Util.PREFS_PICKUP_TYPE, "");
            if (pickupType.equals("NEW")) {
                METHOD = MethodsConstants.METHOD_DOCKET_ENTRY_SUBMIT_TDS;
            } else {
                // METHOD = MethodsConstants.METHOD_DOCKET_ENTRY_SUBMIT; ///arun
                METHOD = MethodsConstants.METHOD_DOCKET_ENTRY_SUBMIT_TDS;

            }
        }

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            txt_upload.setVisibility(View.GONE);
            ll_upload.setVisibility(View.VISIBLE);
            adapter = new PickupAdapter(UploadPickups.this, arrayPickup, "upload");
            listUploadPickup.setAdapter(adapter);
            super.onPreExecute();
        }

        @Override
        protected Void doInBackground(Void... params) {
            // TODO Auto-generated method stub

            try {
                //arrayPickup = db.getPickUpSubmit();


                for (int i = 0; i < arrayPickup.size(); i++) {
                    SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                            SoapEnvelope.VER11);
                    SoapObject request = new SoapObject(NAMESPACE, METHOD);

                    /////////////////////
                    PropertyInfo pi = new PropertyInfo();
                    pi.setName("cnor_mob");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_CNOR_MOB));
                    Log.d(TAG, "doInBackground: " + arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_CNOR_MOB));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    // Extra Pickup Charges(PAID/FOD) - START
                    pi = new PropertyInfo();
                    pi.setName("DIV_CODE");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.pickup_divCode));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("FUEL_CHG");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_FUEL_SURCHARGE));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("DKT_CHG");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_DKT_BASIC));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("FOV_CHG");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_FOV));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("HAND_CHG");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_HANDLING));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("FOD_CHG");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_FOD_SERVICABLE));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("COD_CHG");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_COD_SERVICABLE));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("ODA_CHG");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_ODA));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("MISC_CHG");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_MISC));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("TDS_CHG");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_TDS));
                    pi.setType(String.class);
                    request.addProperty(pi);
                    // Extra Pickup Charges(PAID/FOD) - END

                    pi = new PropertyInfo();
                    pi.setName("inv_value");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_INVOICE_VALUE));
                    Log.d(TAG, "doInBackground: " + arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_CNOR_MOB));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    *//**
                     *   Add  INVOICE Json ,
                     *   Note:: Invoice details is temporarily not needed(SENDING BLANK), uncomment if needed
                     *//*
                    pi = new PropertyInfo();

                    String invoiceJson;
                    if (pickupType.equals("NEW"))
                        invoiceJson = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_INVOICE_NO_OFFLINE);
                    else
                        invoiceJson = addInvoiceDetails(context, pi, request, arrayPickup.get(i).get(DBHandler_Delivery.pickup_docketNo));

                    pi.setName("inv");
//                    pi.setValue("");
                    pi.setValue(invoiceJson);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    //////////////////////

                    pi = new PropertyInfo();
                    pi.setName("branch_code");
                    pi.setValue(pickupbranch);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("cust_code");
                    pi.setValue(arrayPickup.get(i).get(
                            DBHandler_Delivery.pickup_CustCode));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    // NOTE:: in case of NEW Docket No. is not there
                    String dwb = arrayPickup.get(i).get(DBHandler_Delivery.pickup_docketNo);
                    dwb = (dwb == null) ? "" : dwb;
                    if (!pickupType.equals("NEW")) {
                        pi = new PropertyInfo();
                        pi.setName("docket_no");
                        pi.setValue(dwb);
                        //	pi.setValue("");
                        pi.setType(String.class);
                        request.addProperty(pi);
                    }

                    if (pickupType.equals("NEW")) {
                        pi = new PropertyInfo();
                        pi.setName("dwb_no");
                        pi.setValue(dwb);
                        pi.setType(String.class);
                        request.addProperty(pi);

                        String custType = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_CUST_TYPE);
                        pi = new PropertyInfo();
                        pi.setName("cust_type");
                        pi.setValue(custType);
                        pi.setType(String.class);
                        request.addProperty(pi);
                    }

                    pi = new PropertyInfo();
                    pi.setName("cnee_mobile");
                    pi.setValue(arrayPickup.get(i).get(
                            DBHandler_Delivery.pickup_cneeMobile));
                    pi.setType(String.class);
                    request.addProperty(pi);


                    pi = new PropertyInfo();
                    pi.setName("pincode");
                    pi.setValue(arrayPickup.get(i).get(
                            DBHandler_Delivery.pickup_pinNo));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("dlybrn");
                    pi.setValue(arrayPickup.get(i).get(
                            DBHandler_Delivery.pickup_dlyStatus));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("basis");
                    pi.setValue(arrayPickup.get(i).get(
                            DBHandler_Delivery.pickup_basis));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("tot_pk");
                    pi.setValue(arrayPickup.get(i).get(
                            DBHandler_Delivery.pickup_totalPAkt));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("actwt");
                    pi.setValue(arrayPickup.get(i).get(
                            DBHandler_Delivery.pickup_actualWT));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("chgwt");
                    pi.setValue(arrayPickup.get(i).get(
                            DBHandler_Delivery.pickup_chargeWT));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("frt");
                    pi.setValue(arrayPickup.get(i).get(
                            DBHandler_Delivery.pickup_FRT));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("totfrt");
                    pi.setValue(arrayPickup.get(i).get(
                            DBHandler_Delivery.pickup_totalFRT));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("codyn");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.pickup_cod));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("codamt");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.pickup_codAMT));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("permit");
                    *//**
                     * Note:: Permit is temporarily not used (BLANK)
                     *//*
//                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.pickup_permit));
                    pi.setValue("");
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("from_ser");
                    pi.setValue(arrayPickup.get(i)
                            .get(DBHandler_Delivery.pickup_flag));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("aud_user");
                    pi.setValue(strBACode);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("bacode");
                    pi.setValue(customSharedPreference.getString("pickupBA", ""));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("division_code");
                    pi.setValue(arrayPickup.get(i).get(
                            DBHandler_Delivery.pickup_divCode));
                    pi.setType(String.class);
                    request.addProperty(pi);


                    pi = new PropertyInfo();
                    pi.setName("attachment");
                    pi.setValue(arrayPickup.get(i).get(
                            DBHandler_Delivery.pickup_attachment));
                    pi.setType(String.class);
                    request.addProperty(pi);


                    pi = new PropertyInfo();
                    pi.setName("goods_code");
                    String goodsCode = arrayPickup.get(i).get(DBHandler_Delivery.pickup_goodCode);
                    if (goodsCode.equals("hintGoods")) {
                        pi.setValue("");
                    } else {
                        pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.pickup_goodCode));
                    }
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("tbb_flag");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.pickup_cust_tbb));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    if (pickupType.equals("NEW")) {
                        String cneeName = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_CNEE_NAME);
                        pi = new PropertyInfo();
                        pi.setName("cnee_name");
                        pi.setValue(cneeName);
                        pi.setType(String.class);
                        request.addProperty(pi);
                    } else {
                        String cneeName = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_CNEE_NAME);
                        pi = new PropertyInfo();
                        pi.setName("cneeName");
                        pi.setValue(cneeName);
                        pi.setType(String.class);
                        request.addProperty(pi);
                    }

                    String invDate = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_INVOICE_DATE);
                    pi = new PropertyInfo();
                    pi.setName("inv_date");
                    pi.setValue(invDate);
                    pi.setType(String.class);
                    request.addProperty(pi);


                    pi = new PropertyInfo();
                    pi.setName("soft_sticker");
                    pi.setValue(arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_IS_E_STICKER));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    try {
                        pi = new PropertyInfo();
                        pi.setName("totalsticker");
                        pi.setValue(arrayPickup.get(i).get(
                                DBHandler_Delivery.pickup_label));
                        pi.setType(String.class);
                    } catch (Exception e) {
                        pi = new PropertyInfo();
                        pi.setName("totalsticker");
                        pi.setValue("");
                        pi.setType(String.class);
                        // TODO: handle exception
                    }

                    request.addProperty(pi);


                    // LOCATIONS fields

//                    ===============================================================================
                    String lat = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_LOC_LAT);
                    String lon = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_LOC_LON);

                   *//* GpsLocationTracker tracker = new GpsLocationTracker(UploadPickups.this);
                    String address = tracker.getUserAddress(Double.valueOf(lat), Double.valueOf(lat));*//*

                    String address = Util.getUserAddress(context, Double.valueOf(lat), Double.valueOf(lon));
                    address = (address == null) ? "NA" : address;

                    String imei = Util.getStringPreferences(UploadPickups.this, Util.PREFS_IMEI, "");

                    lat = lat.isEmpty() ? "0.0" : lat;
                    lon = lon.isEmpty() ? "0.0" : lon;

                    pi = new PropertyInfo();
                    pi.setName("latitude");
                    pi.setValue(lat);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("longitude");
                    pi.setValue(lon);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("location");
                    pi.setValue(address);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("imei_no");
                    pi.setValue(imei);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    String dbDate = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_LOC_DATE);
                    Log.d(TAG, "doInBackground: dbDate ========>" + dbDate);
                    pi = new PropertyInfo();
                    pi.setName("loc_date");
                    pi.setValue(Util.dateFormatWebservice(dbDate));
                    Log.d(TAG, "doInBackground:date ==========> " + Util.dateFormatWebservice(dbDate));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("mobile_ba");
                    pi.setValue(customSharedPreference.getString("pickupBA", ""));
                    pi.setType(String.class);
                    request.addProperty(pi);
//                   ===========================================================================

                    envelop.dotNet = true;

                    envelop.setOutputSoapObject(request);

                    Log.d("EResult", "" + request.toString());
                    HttpTransportSE httpTransport = new HttpTransportSE(
                            String_URL);
                    // ArrayList<String> response=null;
                    try {
                        httpTransport.call(NAMESPACE + METHOD, envelop);
                        SoapPrimitive response = (SoapPrimitive) envelop.getResponse();
                        String[] responce = response.toString().split("\\|");
                        ///  Log.d("Login", responce[0]);
                        if (responce[0].equalsIgnoreCase("error")) {
                            if (pickupType.equals("NEW")) {
                                //db.updatePickMessageById(arrayPickup.get(i).get(DBHandler_Delivery.pickup_id), responce[1]);
                            } else {
                               // db.updatePickMessage(arrayPickup.get(i).get(DBHandler_Delivery.pickup_docketNo), responce[1]);
                            }
                        } else if (responce[0].equalsIgnoreCase("success")) {
                            String dwbNo = "";
                            if (responce[3] != null) {
                                dwbNo = responce[3];
                            } else {
                                Toast.makeText(context, "DWB No. not found in server response", Toast.LENGTH_LONG).show();
                            }

                            db.deletePickUpSubmit(arrayPickup.get(i).get(DBHandler_Delivery.pickup_docketNo));
//                            db.deletePickUpSubmit(dwbNo);
                            // EDIT @ Navdeep Singh
                            // DELETE invoice Value
//                            db.deletePickupInvoice(arrayPickup.get(i).get(DBHandler_Delivery.pickup_docketNo));

                        }
                        //db.deletePickUpSubmit(arrayPickup.get(i).get(DBHandler_Delivery.pickup_docketNo)); nandlal21101963@gmail.com
                    } catch (XmlPullParserException e) {
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            // TODO Auto-generated method stub
            txt_upload.setVisibility(View.VISIBLE);
            ll_upload.setVisibility(View.GONE);
            try{
                //arrayPickup = db.getPickUpSubmit();
                adapter = new PickupAdapter(UploadPickups.this, arrayPickup, "edit");
                listUploadPickup.setAdapter(adapter);
            }catch (Exception e){
                e.getMessage();
            }

            super.onPostExecute(result);
        }
    }*/

    protected static String addInvoiceDetails(Context context,
                                              PropertyInfo pi, SoapObject request, String docketNo) {
        String invoiceString = "";
        ArrayList<HashMap<String, String>> invoiceRqstData = PickupOperations.retrievePickupDocketInvoiceDetails(context, docketNo);
        int len = invoiceRqstData.size();
        JSONArray reqArray = new JSONArray();
        try {
            if (len == 1) {
                HashMap<String, String> invoiceDtl = invoiceRqstData.get(0);
                String dwbNo = invoiceDtl.get(DBHandler_Delivery.PICKUP_INVOICE_DWB_NO);
                String invoiceNo = invoiceDtl.get(DBHandler_Delivery.PICKUP_INVOICE_NO);
                JSONObject jObj = new JSONObject();
                jObj.put("dwb", dwbNo);
                jObj.put("invoice", invoiceNo);
                reqArray.put(jObj);
                Log.d(TAG, "addInvoiceDetails: " + reqArray.toString());
            } else {
                for (int i = 0; i < len; i++) {
                    HashMap<String, String> invoiceDtl = invoiceRqstData.get(i);
                    String dwbNo = invoiceDtl.get(DBHandler_Delivery.PICKUP_INVOICE_DWB_NO);
                    String invoiceNo = invoiceDtl.get(DBHandler_Delivery.PICKUP_INVOICE_NO);
                    JSONObject jObj = new JSONObject();
                    jObj.put("dwb", dwbNo);
                    jObj.put("invoice", invoiceNo);
                    reqArray.put(jObj);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        pi = new PropertyInfo();
        pi.setName("inv");
        if (len == 0) {
            pi.setValue("");
        } else {
            pi.setValue(reqArray.toString());
            invoiceString = reqArray.toString();
        }
        //pi.setValue(reqArray.toString());
        pi.setType(String.class);
        if (request != null) {
            request.addProperty(pi);
        }
        return invoiceString;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // TODO Auto-generated method stub
        menu.add(1, ItEmId, 1, strUserName).setShowAsAction(1);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // TODO Auto-generated method stub
        int itemvalue = item.getItemId();
        if (itemvalue == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

}
