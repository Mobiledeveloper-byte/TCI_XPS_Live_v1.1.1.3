package com.tciexp.ba.activity;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.gps.LocationPlayServiceTracker;
import com.tciexp.ba.soap_sync_data.GetBkgDlyCustForLocationAsync;
import com.tciexp.ba.user.ba.pickup.helper.AllCustomerSearchActivity;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.MarshalBase64;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;

import static android.text.TextUtils.isEmpty;

public class CustomerLocationActivity extends AppCompatActivity {
    public static final int REQUEST_CUST_CODE_HELP = 13;
    Button custCodeHelp,submitLocation;
    ImageButton reload_location_btn;
    EditText search_branch,customerName,et_latitude,et_longitude,customerAddress,et_address;
    private String custAddress,address;
    private double latitude = 0.0, longitude = 0.0;
    private LocationPlayServiceTracker tracker;
    AlertDialog dialog;
    private static final String TAG = "CustomerLocation";
    String StringUrl = "";
    String custCode,custName,msg,branch_code,staff_code;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_location);

        inits();
        setAction();
        getCustNameDetails(this,search_branch.getText().toString().trim());
    }

    private void inits(){
        custCodeHelp = (Button) findViewById(R.id.btn_cust_code_help);
        custCodeHelp.setText("?");
        search_branch = (EditText) findViewById(R.id.search_branch);
        customerName = (EditText) findViewById(R.id.customerName);
        et_latitude = (EditText) findViewById(R.id.et_latitude);
        et_longitude = (EditText) findViewById(R.id.et_longitude);
        et_address = (EditText) findViewById(R.id.et_address);
        customerAddress = (EditText) findViewById(R.id.customerAddress);
        submitLocation = (Button) findViewById(R.id.submitLocation);
        reload_location_btn = (ImageButton) findViewById(R.id.reload_location_btn);
    }


    private void setAction(){
        Intent intent = getIntent();
        staff_code = intent.getExtras().getString("BA_CODE_dt");
        StringUrl = Util.TestURL(this);


//        if (Util.getStringPreferences(CustomerLocationActivity.this, Util.PREFS_SESSION_USER_TYPE, "").equals("C")){
//            search_branch.setText(Util.getStringPreferences(CustomerLocationActivity.this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));
//        }else {
            search_branch.setText(Util.getStringPreferences(CustomerLocationActivity.this, Util.PREFS_SESSION_BRANCH_CODE, ""));
       // }

        Util.saveStringPreferences( this,"searchBranch_forLocation",search_branch.getText().toString().trim());

        custCodeHelp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertAllCustomersList();
            }
        });

        submitLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                branch_code = search_branch.getText().toString().trim();

                if(isEmpty(customerName.getText().toString()) || isEmpty(et_latitude.getText().toString()) || isEmpty(et_longitude.getText().toString()) || isEmpty(et_address.getText().toString())){
                    Toast.makeText(CustomerLocationActivity.this, "All fields are mandatory", Toast.LENGTH_LONG).show();
                    return ;
                }else if(et_latitude.getText().toString().equals("0.0") || et_longitude.getText().toString().equals("0.0") || et_address.getText().toString().equals("NA") || et_address.getText().toString().equals(null)){
                    Toast.makeText(CustomerLocationActivity.this, "Please try again location not null!!", Toast.LENGTH_LONG).show();
                    return ;
                }else if(isEmpty(search_branch.getText().toString())){
                    Toast.makeText(CustomerLocationActivity.this, "Please enter branch!", Toast.LENGTH_LONG).show();
                    return ;
                } else {
                    String lat = Util.getStringPreferences(CustomerLocationActivity.this, Util.PREFS_SESSION_LAT, "0.0");
                    String lon = Util.getStringPreferences(CustomerLocationActivity.this, Util.PREFS_SESSION_LON, "0.0");
                    int distance = Util.CalculationByDistance(latitude,longitude,Double.parseDouble(lat),Double.parseDouble(lon));
                    Log.d("distance=>", String.valueOf(distance));
                    if (distance>10){
                        //Toast.makeText(CustomerLocationActivity.this, "OK", Toast.LENGTH_LONG).show();
                        new CustomerLocationActivity.AsyncTaskUploadCustomerLocation(CustomerLocationActivity.this).execute();
                    }else {
                        Toast.makeText(CustomerLocationActivity.this, "Not a customer location!", Toast.LENGTH_LONG).show();
                        return ;
                    }
                }
            }
        });

        customerName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                try{
                    getCurrentLocation();
                }catch (Exception e){
                    Toast.makeText(CustomerLocationActivity.this, "Please try again location not null!!!", Toast.LENGTH_LONG).show();
                }

            }
        });

        reload_location_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getCurrentLocation();
            }
        });

    }

    public void alertAllCustomersList() {
        branch_code = search_branch.getText().toString().trim();
        Intent intent = new Intent(CustomerLocationActivity.this, AllCustomerSearchActivity.class);
        intent.putExtra("customersType", branch_code);
        intent.putExtra("custForLocation","custForLocationFlag");
        startActivityForResult(intent, REQUEST_CUST_CODE_HELP);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
         if (requestCode == REQUEST_CUST_CODE_HELP) {
            if (resultCode == RESULT_OK) {
                custName = data.getStringExtra("custName");
                custCode = data.getStringExtra("custCode");
                address = data.getStringExtra("custAddress");
                customerName.setText(custName);
                customerAddress.setText(address);
            }
        }
    }

    private void getCurrentLocation(){
        tracker = new LocationPlayServiceTracker(this);
        tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
            @Override
            public void onConnect(Location lastLocation) {
                if (lastLocation != null) {
                    latitude = lastLocation.getLatitude();
                    longitude = lastLocation.getLongitude();
                }

                custAddress = tracker.getUserAddress(latitude, longitude);
                //custAddress = (custAddress == null) ? "NA" : custAddress;

                et_latitude.setText(String.valueOf(latitude));
                et_longitude.setText(String.valueOf(longitude));
                et_address.setText(custAddress);

                if((latitude == 0.0) || (longitude == 0.0)){
                    reload_location_btn.setVisibility(View.VISIBLE);
                }else {
                    reload_location_btn.setVisibility(View.GONE);
                }
            }
        };
    }


    private void getCustNameDetails(Context context, String custSearchType){
        new GetBkgDlyCustForLocationAsync(context, custSearchType, new StringResponseAsync() {
            @Override
            public void onApiResult(String result) {
                if(!result.equals("null")) {
                    Util.customToastView(CustomerLocationActivity.this,result);
                    search_branch.setFocusable(true);
                }else {
                    search_branch.setFocusable(false);
                }
            }
        }).execute();
    }


    public class AsyncTaskUploadCustomerLocation extends AsyncTask<String, String,String> {

        final String NAMESPACE = "http://tempuri.org/";
        //private final String SOAP_ACTION = "http://www.tempuri.org/BA_TransactionData";
        final String METHOD = MethodsConstants.METHOD_Customer_Location_Save;
        public Context context;
        boolean status = false;


        public AsyncTaskUploadCustomerLocation(Context context) {
            this.context = context;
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

        protected String doInBackground(String... arg0) {
            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                        SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                new MarshalBase64().register(envelop);

                request.addProperty("imei_no",  Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
                request.addProperty("branch", branch_code);
                request.addProperty("cust_code", custCode);
                request.addProperty("cnor_name", custName);
                request.addProperty("latitude", String.valueOf(latitude));
                request.addProperty("longitude", String.valueOf(longitude));
                request.addProperty("location",custAddress);
                request.addProperty("entry_user",Util.getStringPreferences(context, Util.PREFS_BA_CODE, ""));
                request.addProperty("user_type",Util.getStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, ""));

                envelop.dotNet = true;
                envelop.setAddAdornments(false);
                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                //AndroidHttpTransport httpTransport = new AndroidHttpTransport(StringUrl);
                //Log.d(TAG, "request:>> ======> " + request.toString());
                httpTransport.debug = true;
                httpTransport.setXmlVersionTag("<?xml version=\"1.0\" encoding=\"utf-8\"?>");

                httpTransport.call(NAMESPACE + METHOD, envelop);

                //Log.d(TAG, "doInBackground:requestDump:>> ======> " + httpTransport.requestDump);
                //Log.d(TAG, "doInBackground:responseDump:>> ======> " + httpTransport.responseDump);


                if (envelop.bodyIn instanceof SoapObject) {
                    SoapObject result = (SoapObject) envelop.bodyIn;
                    msg = result.getProperty(0).toString();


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

            return msg;
        }

        protected void onPostExecute(String result) {
            // TODO Auto-generated method stub
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();
            if (msg != null) {
                String resultmsz = msg.toString();
                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                if (resultmsz.toString().equalsIgnoreCase("SUCCESS")) {
                    alertDialogBuilder.setTitle("Upload Successfully !");
                    alertDialogBuilder
                            .setMessage("Click OK to Close!")
                            .setCancelable(false)
                            .setNegativeButton("OK",
                                    new DialogInterface.OnClickListener() {

                                        public void onClick(DialogInterface dialog,
                                                            int id) {


                                           finish();


                                        }
                                    });

                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();
                    // mediaFile.delete();
                    // mediaFile=null;
                } else {
                    alertDialogBuilder.setTitle(msg);
                    alertDialogBuilder
                            .setMessage("Click Cancel to Close!")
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

    @Override
    protected void onStart() {
        super.onStart();
        // check login date
        Handler handler=new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if(Util.checkLoginSession(CustomerLocationActivity.this)){
                    return;
                }
            }
        },1000);

    }
}
