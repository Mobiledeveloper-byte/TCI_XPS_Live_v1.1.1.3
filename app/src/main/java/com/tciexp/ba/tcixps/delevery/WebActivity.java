package com.tciexp.ba.tcixps.delevery;

import java.util.ArrayList;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import com.tciexp.ba.util.Util;

import com.tciexp.ba.R;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;


public class WebActivity extends Activity {
    private WebView webView;
    Context context;
    String openpagelink;
    String Get_ID_Val1, Staff_Code_val1, Checked_value1, namestring, valuestring;
    String xps1_staff_id, xps2_url_id, xps3;
    //   String StringUrl="http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";//live url
    String StringUrl = "";//test url

    // String StringUrl="http://210.210.3.65/Android_Mobile_Application_Testing_Live/Service.asmx";
    @SuppressWarnings("deprecation")
    @SuppressLint({"SetJavaScriptEnabled", "NewApi"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


//		 requestWindowFeature(Window.FEATURE_NO_TITLE);
//		 this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
//		 WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.web_viewactivity);

        context = this;

        StringUrl = Util.TestURL(this);

        Intent intent = getIntent();

//		     namestring = intent.getExtras().getString("ba_name_det");
//			
//			Checked_value1 = intent.getExtras().getString("checked");

        xps1_staff_id = intent.getExtras().getString("BA_CODE_dt");

        xps2_url_id = intent.getExtras().getString("Get_ID");

        Log.e("StID", xps1_staff_id);
        Log.e("URLId", xps2_url_id);


        webView = (WebView) findViewById(R.id.webView1_staff_menu_111);
        //webView.getSettings().setJavaScriptEnabled(true);
        webView.setEnabled(false);
        webView.setVisibility(View.GONE);
        //webView.loadUrl(branch_name_d);

        //webView.getSettings().setBuiltInZoomControls(true);
        //webView.setVisibility(View.GONE);
        //open();


        ActionBar actionBar = getActionBar();

        actionBar.setIcon(R.drawable.ic_launcher);

        actionBar.hide();

        actionBar.setDisplayShowTitleEnabled(false);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));


        if (isNetworkAvailable(context)) {
            AsyncTaskRunner_Web runner = new AsyncTaskRunner_Web();
            runner.execute();
        } else {
            AlertDialog alertDialog = new AlertDialog.Builder(context).create();
            alertDialog.setTitle("Network !");
            alertDialog.setMessage("Internet Connection Not Availabe !"
                    + "Please Check Internet Connection");
            alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    android.os.Process.killProcess(android.os.Process.myPid());
                }
            });
            // Set the Icon for the Dialog
            alertDialog.setIcon(R.drawable.ntw);
            alertDialog.show();
        }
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


    public class AsyncTaskRunner_Web extends AsyncTask<String, String, ArrayList<String>> {
        //String URL_Main_Menu = "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        //String URL_Main_Menu_Test="http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "OpenLink";
        //  private ArrayList<String> resp;
        public ProgressDialog dialog;
        public ArrayList<String> values;

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            //simplifiedList=new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            publishProgress("Staffweb"); // Calls onProgressUpdate()
            try {
                // SoapEnvelop.VER11 is SOAP Version 1.1 constant
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                PropertyInfo pi = new PropertyInfo();
                pi.setName("uid"); //a is the parameter which is in webservice
                pi.setValue(xps1_staff_id.toString());
                Log.e("User_Staff", xps1_staff_id.toString());//here a is the value which is passed to the parametr
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("url"); //a is the parameter which is in webservice
                pi.setValue(xps2_url_id.toString());
                Log.e("URL Data", xps2_url_id.toString());//here a is the value which is passed to the parametr
                pi.setType(String.class);
                request.addProperty(pi);
                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                //ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);

                    SoapObject result = (SoapObject) envelop.bodyIn;

                    //SoapObject array = (SoapObject)result.getProperty(0);// this is -->anyType //property 0

                    openpagelink = result.getProperty(0).toString();

                    Log.d("Web Data", openpagelink.toString());

                    Log.e("HH", openpagelink);

                } catch (XmlPullParserException e) {
                    e.printStackTrace();
                    Log.e("ERRR11", e.getMessage());

                }
            } catch (Exception e) {
                e.printStackTrace();
                Log.e("ERRR", e.getMessage());

            }
            return values;
        }


        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();

            try {
                Intent i = new Intent("android.intent.action.MAIN");
                i.setComponent(ComponentName.unflattenFromString("com.android.chrome/com.android.chrome.Main"));
                i.addCategory("android.intent.category.LAUNCHER");
                i.setData(Uri.parse(openpagelink));
                startActivity(i);
            } catch (ActivityNotFoundException e) {
                // Chrome is probably not installed
            }


        }

        /**
         * @see android.os.AsyncTask#onProgressUpdate(Progress[])
         */
        @Override
        protected void onProgressUpdate(String... text) {

        }


    }
}

