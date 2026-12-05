package com.tciexp.ba.user.ba.pickup.pickup_proposed;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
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
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.tciexp.ba.R;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.db.PickupOperations;
import com.tciexp.ba.user.ba.pickup.PickupAdapter;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;

import java.util.ArrayList;
import java.util.HashMap;

/*
 //Receiving Intents 
 i.putExtra("brnch_cde", branch_name_d.toString());
 i.putExtra("BA_CODE_dt", ba_code_d.toString());
 i.putExtra("BA_Name_dt", ba_name_dt.toString());*/

public class UploadProposedPickups extends Activity implements View.OnClickListener {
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


            arrayPickup = new ArrayList<>();
            //arrayPickup = db.getPickUpSubmit();
            adapter = new PickupAdapter(this, arrayPickup, "edit");
            listUploadPickup.setAdapter(adapter);
        } catch (Exception e) {
            // TODO: handle exception
        }



       /* listUploadPickup.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> parent, View view,
                                    int position, long id) {
                Intent i;

                String dwb = arrayPickup.get(position).get(DBHandler_Delivery.pickup_docketNo);
                String oldOrNew = Util.getStringPreferences(UploadProposedPickups.this, Util.PREFS_PICKUP_TYPE, "");
                if (oldOrNew.equals("NEW") || dwb.isEmpty()) {
                    i = new Intent(UploadProposedPickups.this, PickupProposedActivity.class);
//                    i = new Intent(UploadProposedPickups.this, PickupRoomActivity.class);
                } else {
                    i = new Intent(UploadProposedPickups.this, PickupNewActivity.class);
                }
                i.putExtra("brnch_cde", pickupbranch);
                i.putExtra("BA_CODE_dt", strBACode);
                i.putExtra("BA_Name_dt", strUserName);
                String basis = arrayPickup.get(position).get(DBHandler_Delivery.pickup_basis);
                i.putExtra("BasisCode", basis);

                // FOR old and new pickup
                String pickupType = Util.getStringPreferences(UploadProposedPickups.this, Util.PREFS_PICKUP_TYPE, "");

                String dwbNo;
                if (pickupType.equals("NEW") || dwb.isEmpty()) {
                    dwbNo = arrayPickup.get(position).get(DBHandler_Delivery.pickup_id);
                } else {
                    dwbNo = arrayPickup.get(position).get(DBHandler_Delivery.pickup_docketNo);
                }

                i.putExtra(strDocketNo, dwbNo);
                *//**
                 *  NOTE:: Invoice no. is temporarily empty, uncomment below if needed
                 *//*
//                i.putExtra(INVOICE_JSON_STRING, addInvoiceDetails(null, null, dwbNo));
                i.putExtra(INVOICE_JSON_STRING, "");
                startActivity(i);

                // Finish current Activity
                UploadProposedPickups.this.finish();
            }
        });*/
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
        if (!isNetworkAvailable(UploadProposedPickups.this)) {
            AlertDialog.Builder alert = new AlertDialog.Builder(UploadProposedPickups.this);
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
            if (Util.isNetworkAvailable(UploadProposedPickups.this)) {
                //new UploadPending(UploadProposedPickups.this).execute();  Arun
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
        String String_URL = Util.TestURL(UploadProposedPickups.this);// Test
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
                //METHOD = MethodsConstants.METHOD_DOCKET_ENTRY_SUBMIT;     ///arun
                METHOD = MethodsConstants.METHOD_DOCKET_ENTRY_SUBMIT_TDS;
            }
        }

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            txt_upload.setVisibility(View.GONE);
            ll_upload.setVisibility(View.VISIBLE);
            adapter = new PickupAdapter(UploadProposedPickups.this, arrayPickup, "upload");
            listUploadPickup.setAdapter(adapter);
            super.onPreExecute();
        }

        @Override
        protected Void doInBackground(Void... params) {
            // TODO Auto-generated method stub

            try {
               // arrayPickup = db.getPickUpSubmit();


                for (int i = 0; i < arrayPickup.size(); i++) {
                    SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                            SoapEnvelope.VER11);
                    SoapObject request = new SoapObject(NAMESPACE, METHOD);

                    /////////////////////
                    PropertyInfo pi = new PropertyInfo();

                    String custCode = arrayPickup.get(i).get(DBHandler_Delivery.pickup_CustCode);
                    String pincode = arrayPickup.get(i).get(DBHandler_Delivery.pickup_pinNo);
                    String dlyBrn = arrayPickup.get(i).get(DBHandler_Delivery.pickup_dlyStatus);
                    String basis = arrayPickup.get(i).get(DBHandler_Delivery.pickup_basis);
                    String totPkt = arrayPickup.get(i).get(DBHandler_Delivery.pickup_totalPAkt);
                    String actWt = arrayPickup.get(i).get(DBHandler_Delivery.pickup_actualWT);
                    String chgWt = arrayPickup.get(i).get(DBHandler_Delivery.pickup_chargeWT);
                    String totFrt = arrayPickup.get(i).get(DBHandler_Delivery.pickup_totalFRT);
                    String codYn = arrayPickup.get(i).get(DBHandler_Delivery.pickup_cod);
                    String codAmt = arrayPickup.get(i).get(DBHandler_Delivery.pickup_codAMT);
                    String attachment = arrayPickup.get(i).get(DBHandler_Delivery.pickup_attachment);
                    String baCode = customSharedPreference.getString("pickupBA", "");
                    String divCode = arrayPickup.get(i).get(DBHandler_Delivery.pickup_divCode);
                    String fromSer = arrayPickup.get(i).get(DBHandler_Delivery.pickup_flag);
                    String cneeMob = arrayPickup.get(i).get(DBHandler_Delivery.pickup_cneeMobile);
                    String invoiceVal = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_INVOICE_VALUE);
                    String cnorMob = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_CNOR_MOB);
                    String docketNo = arrayPickup.get(i).get(DBHandler_Delivery.pickup_docketNo);
                    String softSticker = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_IS_E_STICKER);
                    String pickupBA = customSharedPreference.getString("pickupBA", "");
                    String frt = arrayPickup.get(i).get(DBHandler_Delivery.pickup_FRT);
                    String tbbFlag = arrayPickup.get(i).get(DBHandler_Delivery.pickup_cust_tbb);
                    String cneeName = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_CNEE_NAME);
                    String pickupId = arrayPickup.get(i).get(DBHandler_Delivery.pickup_id);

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
                    pi.setName("branch_code");
                    pi.setValue(pickupbranch);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("cust_code");
                    pi.setValue(custCode);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("pincode");
                    pi.setValue(pincode);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("dlybrn");
                    pi.setValue(dlyBrn);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("basis");
                    pi.setValue(basis);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("tot_pk");
                    pi.setValue(totPkt);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("actwt");
                    pi.setValue(actWt);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("chgwt");
                    pi.setValue(chgWt);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("totfrt");
                    pi.setValue(totFrt);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("codyn");
                    pi.setValue(codYn);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("codamt");
                    pi.setValue(codAmt);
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
                    pi.setName("attachment");
                    pi.setValue(attachment);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("aud_user");
                    pi.setValue(strBACode);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("bacode");
                    pi.setValue(baCode);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("division_code");
                    pi.setValue(divCode);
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
                    pi.setName("from_ser");
                    pi.setValue(fromSer);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    String totSticker = arrayPickup.get(i).get(DBHandler_Delivery.pickup_label);
                    try {
                        pi = new PropertyInfo();
                        pi.setName("totalsticker");
                        pi.setValue(totSticker);
                        pi.setType(String.class);
                    } catch (Exception e) {
                        totSticker = "";
                        pi = new PropertyInfo();
                        pi.setName("totalsticker");
                        pi.setValue(totSticker);
                        pi.setType(String.class);
                        // TODO: handle exception
                    }
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("cnee_mobile");
                    pi.setValue(cneeMob);
                    pi.setType(String.class);
                    request.addProperty(pi);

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

                    pi = new PropertyInfo();
                    pi.setName("inv_value");
                    pi.setValue(invoiceVal);
                    Log.d(TAG, "doInBackground: " + arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_CNOR_MOB));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi.setName("cnor_mob");
                    pi.setValue(cnorMob);
                    Log.d(TAG, "doInBackground: " + arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_CNOR_MOB));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    *//**
                     *   Add  INVOICE Json ,
                     *   Note:: Invoice details is temporarily not needed(SENDING BLANK), uncomment if needed
                     *//*

                    // NOTE:: in case of NEW Docket No. is not there
                    if (!pickupType.equals("NEW")) {
                        pi = new PropertyInfo();
                        pi.setName("docket_no");
                        pi.setValue(docketNo);
                        //	pi.setValue("");
                        pi.setType(String.class);
                        request.addProperty(pi);
                    }

                    if (pickupType.equals("NEW")) {
                        pi = new PropertyInfo();
                        pi.setName("dwb_no");
                        pi.setValue(docketNo);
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
                    pi.setName("soft_sticker");
                    pi.setValue(softSticker);
                    pi.setType(String.class);
                    request.addProperty(pi);


                    // LOCATIONS fields

//                    ===============================================================================
                    String lat = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_LOC_LAT);
                    String lon = arrayPickup.get(i).get(DBHandler_Delivery.PICKUP_LOC_LON);

                   *//* GpsLocationTracker tracker = new GpsLocationTracker(UploadPickups.this);
                    String address = tracker.getUserAddress(Double.valueOf(lat), Double.valueOf(lat));*//*

                    String address = Util.getUserAddress(context, Double.valueOf(lat), Double.valueOf(lon));
                    address = (address == null) ? "NA" : address;

                    String imei = Util.getStringPreferences(UploadProposedPickups.this, Util.PREFS_IMEI, "");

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
                    String locDate = Util.dateFormatWebservice(dbDate);
                    Log.d(TAG, "doInBackground: dbDate ========>" + dbDate);
                    pi = new PropertyInfo();
                    pi.setName("loc_date");
                    pi.setValue(locDate);
                    Log.d(TAG, "doInBackground:date ==========> " + Util.dateFormatWebservice(dbDate));
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("mobile_ba");
                    pi.setValue(pickupBA);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("frt");
                    pi.setValue(frt);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    pi = new PropertyInfo();
                    pi.setName("tbb_flag");
                    pi.setValue(tbbFlag);
                    pi.setType(String.class);
                    request.addProperty(pi);

                    if (pickupType.equals("NEW")) {
                        pi = new PropertyInfo();
                        pi.setName("cnee_name");
                        pi.setValue(cneeName);
                        pi.setType(String.class);
                        request.addProperty(pi);
                    } else {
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
//                   ===========================================================================

                    envelop.dotNet = true;

                    envelop.setOutputSoapObject(request);

                    Log.d("EResult==========> ", "" + request.toString());
                    HttpTransportSE httpTransport = new HttpTransportSE(String_URL);
                    // ArrayList<String> response=null;
                    try {
                        httpTransport.call(NAMESPACE + METHOD, envelop);
                        SoapPrimitive response = (SoapPrimitive) envelop.getResponse();
                        Log.d(TAG, "doInBackground: ==========> " + response.toString());
                        String[] responce = response.toString().split("\\|");
                        ///  Log.d("Login", responce[0]);
                        if (responce[0].equalsIgnoreCase("error")) {
                            // Show message
                            if (pickupType.equals("NEW")) {
                                //db.updatePickMessageById(arrayPickup.get(i).get(DBHandler_Delivery.pickup_id), responce[1]);
                            } else {
                               // db.updatePickMessage(arrayPickup.get(i).get(DBHandler_Delivery.pickup_docketNo), responce[1]);
                            }
                        } else if (responce[0].equalsIgnoreCase("success")) {
                            // Show message
                            if (pickupType.equals("NEW")) {
                                //db.updatePickMessageById(arrayPickup.get(i).get(DBHandler_Delivery.pickup_id), responce[1] + ", Submitted Successfully");
                            } else {
                                //db.updatePickMessage(arrayPickup.get(i).get(DBHandler_Delivery.pickup_docketNo), responce[1] + ", Submitted Successfully");
                            }

                            String dwbNo = "";
                            if (responce[3] != null) {
                                dwbNo = responce[3];
                            } else {
                                Toast.makeText(context, "DWB No. not found in server response", Toast.LENGTH_LONG).show();
                            }

                            // Entry for Booking Slip
                            insertSlipDetailsToDb(custCode, docketNo, pincode, dlyBrn, basis, totPkt, actWt,
                                    chgWt, frt, totFrt, goodsCode, attachment, codYn, codAmt, "", totSticker,
                                    "", pickupbranch, divCode, cneeMob, "NA", cnorMob, invoiceVal,
                                    lat, lon, address, imei, tbbFlag, softSticker, "", "",
                                    cneeName, invDate, "", invoiceJson, "");

//                            db.deletePickUpSubmit(arrayPickup.get(i).get(DBHandler_Delivery.pickup_docketNo));
                            db.deletePickUpSubmitById(pickupId);
                            finish();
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
            //arrayPickup = db.getPickUpSubmit();
            adapter = new PickupAdapter(UploadProposedPickups.this, arrayPickup, "edit");
            listUploadPickup.setAdapter(adapter);
            super.onPostExecute(result);
        }

        private void insertSlipDetailsToDb(String CustCode, String DocketNo, String PinNo,
                                           String DlyStatus, String Basis, String totalPkt,
                                           String ActualWt, String ChargeWt, String frt, String TotFrt,
                                           String GoodsCode, String Attachment, String COD,
                                           String CODAmt, String permit, String label,
                                           String flag, String branch, String divCode, String cneeMobile, String message,
                                           String cnorMob, String invoiceVal,
                                           // Locations
                                           String lat, String lon, String address, String imei,
                                           String custTbbFlag, String iseSticker,
                                           String ewayBillNo, String ewayBillDate,
                                           String cneeName, String invoiceDate, String invoiceNoFlag,
                                           String invoiceNo, String custName) {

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
