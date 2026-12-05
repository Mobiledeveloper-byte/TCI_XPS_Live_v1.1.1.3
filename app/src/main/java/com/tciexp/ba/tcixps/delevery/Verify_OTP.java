package com.tciexp.ba.tcixps.delevery;

import java.nio.channels.AsynchronousCloseException;
import java.util.ArrayList;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.util.Util;

import com.tciexp.ba.R;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;

import androidx.core.app.ActivityCompat;

public class Verify_OTP extends Activity {
    Button submit, cancel;
    EditText edt1;
    String y = "Y";
    String n = "N";
    public String simId, tnumber, Imei;
    String temp_otp;
    String very_OTP;
    String r, r1, r2, r3, r4, r5;
    String r_otp;
    Context context;
    String br_code;
    String userType;
    String message_appr;
    public static String smsapproval;
    // String StringUrl="http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";//live url
    String StringUrl = "";//test url
    // String StringUrl="http://210.210.3.65/Android_Mobile_Application_Testing_Live/Service.asmx";
    WebView webotp;
    public static boolean stopApp12 = false;
    SoapObject responseBodyRaw, responseBody, table, tableRow;
    public ArrayList<String> simplifiedList = new ArrayList<String>();

    @SuppressLint("NewApi")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.otp_verify);

        StringUrl = Util.TestURL(this);

        context = this;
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
        }

//        dev
        else {
            simId = tManager.getSimSerialNumber();
            tnumber = tManager.getLine1Number();
            Imei = tManager.getDeviceId();
        }

//        else {
//            simId = tManager.getSimSerialNumber();
//            tnumber = tManager.getLine1Number();
//            Imei = tManager.getDeviceId();
//        }

        Intent intent = getIntent();
        userType = intent.getStringExtra("userType");

        webotp = (WebView) findViewById(R.id.otp_veryfy);
        edt1 = (EditText) findViewById(R.id.edit_otp_ver101);
        submit = (Button) findViewById(R.id.otp_101_ok);
        cancel = (Button) findViewById(R.id.otp_can_102);


        submit.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                try {
                    if (edt1.getText().toString().equals("") || edt1.getText().toString().length() < 5) {

                        edt1.setError("Please enter correct User Code ");
                        edt1.requestFocus();
                        edt1.setCursorVisible(true);
                    } else if (edt1.getText().toString().equalsIgnoreCase("INVALID")) {
                        new AsyncTask_OTP(context).execute();
                        //ed1.setError(resultSoap.toString());
                        edt1.requestFocus();
                        edt1.setCursorVisible(true);
                    } else if (edt1.getText().toString().equalsIgnoreCase("VALID")) {

                        Intent intent = new Intent(Verify_OTP.this, Activation_Pending.class);
                        startActivity(intent);

                    } else {
                        new AsyncTask_Send_SMS(context).execute();
                        new AsyncTask_OTP(context).execute();
                    }
                    webotp.setVisibility(View.INVISIBLE);
                    webotp.setEnabled(false);
                } catch (Exception e) {
                    e.printStackTrace();
                    e.getMessage();
                }


            }
        });

        cancel.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                edt1.setText("");
                edt1.requestFocus();
                edt1.setCursorVisible(true);

            }
        });
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                MainActivity.stopApp = true;

                onDestroy();

                Verify_OTP.this.onDestroy();

                System.exit(0);

                android.os.Process.killProcess(android.os.Process.myPid());
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        onStop(); //call onStop
        backButtonHandler();
        return;
    }

    private void backButtonHandler() {

        MainActivity.stopApp = true;

        onDestroy();

        Verify_OTP.this.onDestroy();

    }

    public class AsyncTask_OTP extends AsyncTask<String, String, ArrayList<String>> {

        //String URL_OTP_Verify = "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        //  String URL_OTP_Verify="http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        //final String METHOD = "OTP_Verify";
        final String METHOD = MethodsConstants.METHOD_OTPVerify_UserType;
        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;

        public AsyncTask_OTP(Context context) {
            this.context = context;
        }

        //
        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            simplifiedList = new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
           //Log.d("rahul branch", "in Do in background");
            publishProgress("Lorry Image"); // Calls onProgressUpdate()
            try {
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;

                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;

                PropertyInfo pi = new PropertyInfo();
                pi.setName("imei_no");
                pi.setValue(Imei.toString());
//                pi.setValue(MapsUtils.HARDCODE_IMEI);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("sim_no");
                pi.setValue(simId);
//                pi.setValue("11111111111111111111");    // HARDCODED
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("otp");
                pi.setValue(edt1.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("user_type");
                pi.setValue(userType);
                pi.setType(String.class);
                request.addProperty(pi);

                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);
                Log.d("request", "result is: " + request.toString());
                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                httpTransport.debug = true;
                //ArrayList<String> response=null;
               try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    SoapObject result = (SoapObject) envelop.bodyIn;
                    //Log.d("EMpResult", "result is: " + result.getProperty(0));
                    message_appr = result.getProperty(0).toString();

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
                String appr = message_appr.toString();
                Log.d("message_appr", "result is: " + message_appr);
                if (appr.toString().equalsIgnoreCase("VALID")) {
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                    alertDialogBuilder.setTitle("Activation Pending");
                    alertDialogBuilder.setCancelable(false);
                    alertDialogBuilder.setMessage("ThanK You for Registring! Please Wait for Approval!").setCancelable(true).setNegativeButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            webotp.loadUrl(smsapproval);
                            //Log.d("smsapproval11", "result is: " + smsapproval);
                            MainActivity.stopApp = true;
                            onDestroy();
                            Verify_OTP.this.onDestroy();
                            //System.exit(0);

                            android.os.Process.killProcess(android.os.Process.myPid());
                        }
                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();

//					Intent i=new Intent(Verify_OTP.this,MapsMainActivity.class);
//					startActivity(i);
                } else {
                    edt1.setError("Invalid OTP");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                ex.getMessage();
            }
        }
    }

    ///////////second api

    public class AsyncTask_Send_SMS extends AsyncTask<String, String, ArrayList<String>> {

        // String URL_OTP_Verify = "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        //   String URL_OTP_Verify="http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "Send_SMS_Approval";
        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;

        public AsyncTask_Send_SMS(Context context) {
            this.context = context;
        }

        //
        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            simplifiedList = new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            Log.d("rahul branch", "in Do in background");
            publishProgress("Lorry Image"); // Calls onProgressUpdate()

            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;

                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;

                PropertyInfo pi = new PropertyInfo();
                pi.setName("imei_no");
                pi.setValue(Imei.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                httpTransport.debug = true;

                //ArrayList<String> response=null;
                try {

                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    SoapObject result = (SoapObject) envelop.bodyIn;
                    Log.d("EMpResult", "result is: " + result.getProperty(0));
                    smsapproval = result.getProperty(0).toString();
                    //Log.d("smsapproval", "result is: " + smsapproval);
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

//   				String appr=message_appr.toString();
//   				
//   				if(appr.toString().equalsIgnoreCase("VALID"))
//   				{
//   					AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
//   					alertDialogBuilder.setTitle("Activation Pending");
//   					alertDialogBuilder.setMessage("ThanK You for Registring! Please Wait for Approval!").setCancelable(true).setNegativeButton("OK",new DialogInterface.OnClickListener() 
//   					{
//   						public void onClick(DialogInterface dialog,int id)
//   						{
//   							
//   							MapsMainActivity.stopApp = true;
//   						       
//   							onDestroy();
//   							
//   							Verify_OTP.this.onDestroy();
//   							
//   							//System.exit(0);
//   							
//   							android.os.Process.killProcess(android.os.Process.myPid());
//   							
//   							
//   											
//   						}
//   					});
//   					AlertDialog alertDialog = alertDialogBuilder.create();
//
//   					// show it
//   					alertDialog.show();	
//   					
////   					Intent i=new Intent(Verify_OTP.this,MapsMainActivity.class);
////   					startActivity(i);
//   				}
//   				else
//   				{
//   					edt1.setError("Invalid OTP");
//   				}

            } catch (Exception ex) {

                ex.printStackTrace();
                ex.getMessage();

            }


        }
    }
    //////////end api


}