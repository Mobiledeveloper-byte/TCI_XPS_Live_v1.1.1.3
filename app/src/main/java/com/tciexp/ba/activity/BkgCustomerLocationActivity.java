package com.tciexp.ba.activity;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.gps.LocationPlayServiceTracker;
import com.tciexp.ba.soap_sync_data.GetBkgDlyCustForLocationAsync;
import com.tciexp.ba.tab.pager.DBHandler_Cl;
import com.tciexp.ba.user.ba.pickup.helper.AllCustomerSearchActivity;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupProposedActivity;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.SoapFault;
import org.ksoap2.serialization.MarshalBase64;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;

import static android.text.TextUtils.isEmpty;

public class BkgCustomerLocationActivity extends AppCompatActivity {

    public static final int REQUEST_CUST_CODE_HELP = 13;
    Button custCodeHelp,submitLocation;
    EditText search_branch,customerName,et_latitude,et_longitude,customerAddress,et_address;
    private String custAddress,address;
    private double latitude = 0.0, longitude = 0.0;
    private LocationPlayServiceTracker tracker;
    AlertDialog dialog;
    private static final String TAG = "CustomerLocation";
    String StringUrl = "";
    String custCode,custName,msg,branch_code,staff_code,code;
    String callCustListFlag="custForLocationFlag";
    ImageButton reload_location_btn;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bkg_customer_location);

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
        code = intent.getExtras().getString("brnch_cde");
        staff_code = intent.getExtras().getString("BA_CODE_dt");
        StringUrl = Util.TestURL(this);

        if(code.length()==7){
            callCustListFlag="pickupCustLocation";
        }


        search_branch.setText(Util.getStringPreferences(BkgCustomerLocationActivity.this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));

        Util.saveStringPreferences( this,"searchBranch_forLocation",search_branch.getText().toString().trim());

        custCodeHelp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertAllCustomersList(search_branch.getText().toString().trim(),callCustListFlag);
            }
        });

        submitLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                branch_code = search_branch.getText().toString().trim();

                if(isEmpty(customerName.getText().toString()) || isEmpty(et_latitude.getText().toString()) || isEmpty(et_longitude.getText().toString()) || isEmpty(et_address.getText().toString())){
                    Toast.makeText(BkgCustomerLocationActivity.this, "All fields are mandatory", Toast.LENGTH_LONG).show();
                    return ;
                }else if(et_latitude.getText().toString().equals("0.0") || et_longitude.getText().toString().equals("0.0") || et_address.getText().toString().equals("NA") || et_address.getText().toString().equals(null)){
                    Toast.makeText(BkgCustomerLocationActivity.this, "Please try again location not null!!", Toast.LENGTH_LONG).show();
                    return ;
                }else if(isEmpty(search_branch.getText().toString())){
                    Toast.makeText(BkgCustomerLocationActivity.this, "Please enter branch!", Toast.LENGTH_LONG).show();
                    return ;
                } else {
                    String lat = Util.getStringPreferences(BkgCustomerLocationActivity.this, Util.PREFS_SESSION_LAT, "0.0");
                    String lon = Util.getStringPreferences(BkgCustomerLocationActivity.this, Util.PREFS_SESSION_LON, "0.0");
                    int distance = Util.CalculationByDistance(latitude,longitude,Double.parseDouble(lat),Double.parseDouble(lon));
                    //Log.d("distance=>", String.valueOf(distance));
                    if(distance>10){
                        new  AsyncTaskUploadCustomerLocation(BkgCustomerLocationActivity.this).execute();
                    }else {
                        Toast.makeText(BkgCustomerLocationActivity.this, "Not a customer location!", Toast.LENGTH_LONG).show();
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
                    //getCurrentLocation();
                    if (android.os.Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                        if (ContextCompat.checkSelfPermission( BkgCustomerLocationActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                                ContextCompat.checkSelfPermission(BkgCustomerLocationActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                                ContextCompat.checkSelfPermission(BkgCustomerLocationActivity.this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                            Util.customToastView(BkgCustomerLocationActivity.this,"Please 'Allow all the time' location permissions!");
                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            Uri uri = Uri.fromParts("package", getPackageName(), null);
                            intent.setData(uri);
                            startActivity(intent);
                        }else {
                            getCurrentLocation();
                        }
                    }else {
                        if (ContextCompat.checkSelfPermission( BkgCustomerLocationActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                                ContextCompat.checkSelfPermission(BkgCustomerLocationActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED ) {
                            Util.customToastView(BkgCustomerLocationActivity.this,"Please Allow location permissions!");
                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            Uri uri = Uri.fromParts("package", getPackageName(), null);
                            intent.setData(uri);
                            startActivity(intent);
                        }else {
                            getCurrentLocation();
                        }
                    }
                }catch (Exception e){
                    Toast.makeText(BkgCustomerLocationActivity.this, "Please try again location not null!!!", Toast.LENGTH_LONG).show();
                }

            }
        });
        reload_location_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (android.os.Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                    if (ContextCompat.checkSelfPermission( BkgCustomerLocationActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                            ContextCompat.checkSelfPermission(BkgCustomerLocationActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                            ContextCompat.checkSelfPermission(BkgCustomerLocationActivity.this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        Util.customToastView(BkgCustomerLocationActivity.this,"Please 'Allow all the time' location permissions!");
                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        Uri uri = Uri.fromParts("package", getPackageName(), null);
                        intent.setData(uri);
                        startActivity(intent);
                    }else {
                        //tracker.stopLocationUpdates();
                        getCurrentLocation();
                    }
                }else {
                    if (ContextCompat.checkSelfPermission( BkgCustomerLocationActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                            ContextCompat.checkSelfPermission(BkgCustomerLocationActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED ) {
                        Util.customToastView(BkgCustomerLocationActivity.this,"Please Allow location permissions!");
                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        Uri uri = Uri.fromParts("package", getPackageName(), null);
                        intent.setData(uri);
                        startActivity(intent);
                    }else {
                        getCurrentLocation();
                    }
                }

            }
        });

    }

    public void alertAllCustomersList(String branch_code, String flag) {
        branch_code = search_branch.getText().toString().trim();
        Intent intent = new Intent(BkgCustomerLocationActivity.this, AllCustomerSearchActivity.class);
        intent.putExtra("customersType", branch_code);
        intent.putExtra("custForLocation",flag);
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
                tracker.stopLocationUpdates();
                if((latitude == 0.0) || (longitude == 0.0)){
                    reload_location_btn.setVisibility(View.VISIBLE);
                    Util.showAlertMessage(BkgCustomerLocationActivity.this, "", "Please try again not get your location!", 0);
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
                try{
                    if(!result.equals("null")) {
                        Util.customToastView(BkgCustomerLocationActivity.this,result);
                        search_branch.setFocusable(true);
                    }else {
                        search_branch.setFocusable(false);
                    }
                }catch (Exception e){
                    e.getMessage();
                }
            }
        }).execute();
    }

    public class AsyncTaskUploadCustomerLocation extends AsyncTask<String, String, String> {

        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_Customer_Location_Save;

        public Context context;

        private ProgressDialog dialog;

        // This will contain either SUCCESS / API response / ERROR message
        private String responseMessage = null;

        // Used to identify whether an actual exception occurred
        private boolean isError = false;

        public AsyncTaskUploadCustomerLocation(Context context) {
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            try {
                if (context != null) {
                    dialog = new ProgressDialog(context);
                    dialog.setMessage("Location is uploading..\nPlease wait..");
                    dialog.setCancelable(false);
                    dialog.show();
                }
            } catch (Exception e) {

                Log.e(TAG, "ProgressDialog Error", e);

                isError = true;
                responseMessage = "Unable to show upload dialog.\n\n"
                        + "Error: " + e.getClass().getSimpleName()
                        + "\n" + e.getMessage();
            }
        }

        @Override
        protected String doInBackground(String... arg0) {

            try {

                SoapSerializationEnvelope envelope =
                        new SoapSerializationEnvelope(SoapEnvelope.VER11);

                SoapObject request =
                        new SoapObject(NAMESPACE, METHOD);

                new MarshalBase64().register(envelope);
                request.addProperty("imei_no", Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
                request.addProperty("branch", branch_code);
                request.addProperty("cust_code", custCode);
                request.addProperty("cnor_name", custName);
                request.addProperty("latitude", String.valueOf(latitude));
                request.addProperty("longitude", String.valueOf(longitude));
                request.addProperty("location", custAddress);
                request.addProperty("entry_user", staff_code);
                request.addProperty("user_type", Util.getStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, ""));

                envelope.dotNet = true;
                envelope.setAddAdornments(false);
                envelope.setOutputSoapObject(request);

                HttpTransportSE httpTransport =
                        new HttpTransportSE(StringUrl);

                httpTransport.debug = true;

                httpTransport.setXmlVersionTag(
                        "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
                );

                Log.d(TAG, "SOAP URL: " + StringUrl);
                Log.d(TAG, "SOAP METHOD: " + METHOD);


                httpTransport.call(NAMESPACE + METHOD, envelope);

                Log.d(TAG, "SOAP REQUEST:\n" + httpTransport.requestDump);
                Log.d(TAG, "SOAP RESPONSE:\n" + httpTransport.responseDump);

                if (envelope.bodyIn instanceof SoapFault) {

                    SoapFault soapFault =
                            (SoapFault) envelope.bodyIn;

                    String faultMessage =
                            soapFault.getMessage();

                    if (faultMessage == null ||
                            faultMessage.trim().isEmpty()) {

                        faultMessage = soapFault.toString();
                    }

                    isError = true;
                    responseMessage = "Server returned a SOAP error.\n\n" + faultMessage;
                    Log.e(TAG, "SOAP FAULT: " + faultMessage);
                    return responseMessage;
                }

                if (envelope.bodyIn instanceof SoapObject) {
                    SoapObject result = (SoapObject) envelope.bodyIn;
                    Log.d(TAG, "SOAP RESULT: " + result.toString());


                    if (result.getPropertyCount() > 0) {
                        Object property = result.getProperty(0);
                        if (property != null) {
                            responseMessage = property.toString();
                        } else {
                            isError = true;
                            responseMessage = "Server returned an empty response.";}
                    } else {
                        isError = true;
                        responseMessage = "Server returned no data.\n\n" + "SOAP response:\n" + result.toString();
                    }
                } else {
                    isError = true;
                    responseMessage = "Invalid server response.\n\n" + "Response:\n" + String.valueOf(envelope.bodyIn);
                }

            } catch (IOException e) {

                isError = true;
                responseMessage = "Network error while uploading location.\n\n" + "Error: "
                                + e.getClass().getSimpleName()
                                + "\n"
                                + String.valueOf(e.getMessage());

                Log.e(TAG, "IOException in AsyncTaskUploadCustomerLocation", e);
            } catch (XmlPullParserException e) {
                isError = true;
                responseMessage =
                        "Invalid SOAP response received from server.\n\n"
                                + "Error: "
                                + e.getClass().getSimpleName()
                                + "\n"
                                + String.valueOf(e.getMessage());

                Log.e(TAG, "XmlPullParserException in AsyncTaskUploadCustomerLocation", e);

            } catch (Exception e) {

                isError = true;
                responseMessage =
                        "Unexpected error while uploading location.\n\n"
                                + "Error Type: "
                                + e.getClass().getSimpleName()
                                + "\n\n"
                                + "Message: "
                                + String.valueOf(e.getMessage());

                Log.e(TAG, "Unexpected Exception in AsyncTaskUploadCustomerLocation", e);
            }
            return responseMessage;
        }

        @Override
        protected void onPostExecute(String result) {

            super.onPostExecute(result);

            try {

                if (dialog != null &&
                        dialog.isShowing()) {

                    dialog.dismiss();
                }

            } catch (Exception e) {

                Log.e(
                        TAG,
                        "ProgressDialog dismiss error",
                        e
                );
            }

            if (result == null ||
                    result.trim().isEmpty()) {

                showErrorDialog(
                        "Location Upload Failed",
                        "Location was not uploaded.\n\n"
                                + "The server returned an empty response."
                );

                return;
            }


            if (!isError &&
                    result.trim().equalsIgnoreCase("SUCCESS")) {
                showSuccessDialog();
            } else {

                showErrorDialog(
                        "Location Upload Failed",
                        result
                );
            }
        }

        private void showSuccessDialog() {

            try {
                if (context == null) {return;}

                AlertDialog.Builder alertDialogBuilder =
                        new AlertDialog.Builder(context);

                alertDialogBuilder
                        .setTitle("Upload Successful!")
                        .setMessage(
                                "Customer location has been uploaded successfully."
                        )
                        .setCancelable(false)
                        .setPositiveButton(
                                "OK",
                                new DialogInterface.OnClickListener() {

                                    @Override
                                    public void onClick(
                                            DialogInterface dialog,
                                            int id) {

                                        try {

                                            // Update local database
                                            new DBHandler_Cl(context)
                                                    .updateCustLocationFlag(
                                                            custCode
                                                    );

                                            dialog.dismiss();

                                            // Finish Activity safely
                                            if (context instanceof Activity) {

                                                Activity activity =
                                                        (Activity) context;

                                                if (!activity.isFinishing()
                                                        && !activity.isDestroyed()) {

                                                    activity.finish();
                                                }
                                            }

                                        } catch (Exception e) {

                                            Log.e(
                                                    TAG,
                                                    "Error after successful upload",
                                                    e
                                            );

                                            Toast.makeText(
                                                    context,
                                                    "Upload succeeded, but local update failed:\n"
                                                            + e.getMessage(),
                                                    Toast.LENGTH_LONG
                                            ).show();
                                        }
                                    }
                                }
                        );

                AlertDialog alertDialog =
                        alertDialogBuilder.create();

                alertDialog.show();

            } catch (Exception e) {

                Log.e(
                        TAG,
                        "Success Dialog Error",
                        e
                );

                Toast.makeText(
                        context,
                        "Upload successful.\n\n"
                                + "Dialog Error: "
                                + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        }

        // =============================================================
        // ERROR DIALOG
        // =============================================================

        private void showErrorDialog(
                String title,
                String message) {

            try {

                if (context == null) {
                    return;
                }

                AlertDialog.Builder alertDialogBuilder =
                        new AlertDialog.Builder(context);

                alertDialogBuilder
                        .setTitle(title)
                        .setMessage(message)
                        .setCancelable(false)
                        .setPositiveButton(
                                "OK",
                                new DialogInterface.OnClickListener() {

                                    @Override
                                    public void onClick(
                                            DialogInterface dialog,
                                            int which) {

                                        dialog.dismiss();
                                    }
                                }
                        );

                AlertDialog alertDialog =
                        alertDialogBuilder.create();

                alertDialog.show();

            } catch (Exception e) {

                Log.e(
                        TAG,
                        "Error Dialog Error",
                        e
                );

                // Last fallback so the user still sees something
                try {

                    Toast.makeText(
                            context,
                            title + "\n\n" + message,
                            Toast.LENGTH_LONG
                    ).show();

                } catch (Exception ignored) {
                    Log.e(
                            TAG,
                            "Unable to show Toast",
                            ignored
                    );
                }
            }
        }
    }


}