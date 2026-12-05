package com.tciexp.ba.user.ba.delivery;

import java.util.ArrayList;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.Util;

import com.tciexp.ba.R;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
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

public class Delevery_Summary_Report extends Activity implements OnClickListener{
    SoapObject responseBodyRaw, responseBody, table, tableRow;
    String ba_name_r = BA_Login.ba_name;
    Context context;
    TextView dwnld, upld;
    TextView dwb, pkg, cod, fod, tot_cod, tot_mr;
    Button submit_dwb, cancel;
    String branchrs_code, bars_rcode;
    public ArrayList<String> simplifiedList = new ArrayList<String>();
    String dwnld_dws_data;
    String br_code, ba_dcode, imei;
    String branch_name_d, ba_code_d, ba_name_dt;
    String simId, tnumber, Imei;
    String tota_summry;
    String StringUrl = "";
    private ImageView track_consign, branch, freightCalculator;

    @SuppressLint("NewApi")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.rahul);

        StringUrl = Util.TestURL(Delevery_Summary_Report.this);//test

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

        Intent intent = getIntent();

        branchrs_code = intent.getExtras().getString("BRANCH_CODE");

        bars_rcode = intent.getExtras().getString("BA_CODE");

        ba_name_dt = intent.getExtras().getString("BA_NAME");

        dwb = (TextView) findViewById(R.id.no_of_dwb_1_01);
        pkg = (TextView) findViewById(R.id.no_of_pkg_2_101);
        cod = (TextView) findViewById(R.id.no_of_cod3_101);
        fod = (TextView) findViewById(R.id.no_of_fod4_101);
        tot_cod = (TextView) findViewById(R.id.no_of_fod5_101);
        tot_mr = (TextView) findViewById(R.id.no_of_fod6_101);
        submit_dwb = (Button) findViewById(R.id.btn_summ_Submit);

        if (isNetworkAvailable(context)) {
            new AsyncTaskRunner(context).execute();
        }
        submit_dwb.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                Delevery_Summary_Report.this.finish();

            }
        });


    }

    @Override
    public void onClick(View v) {
        if (v == track_consign) {
            Intent tr = new Intent(Delevery_Summary_Report.this, TciExpressConsignmentTracking.class);
            startActivity(tr);
        } else if (v == branch) {
            Intent tr = new Intent(Delevery_Summary_Report.this, TciExpressBranchLocator.class);
            startActivity(tr);
        } else if (v == freightCalculator) {
//            Intent tr = new Intent(Delevery_Summary_Report.this, TciExpressFreightCalculator.class);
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

    public boolean isNetworkAvailable(Context ctx) {
        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting() && cm.getActiveNetworkInfo().isAvailable() && cm.getActiveNetworkInfo().isConnected()) {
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

    public class AsyncTaskRunner extends AsyncTask<String, String, ArrayList<String>> {


        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_DWB_SUMMARY_VNDR;
        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;

        public AsyncTaskRunner(Context context) {
            this.context = context;
        }


        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            simplifiedList = new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            Log.d("rahul", "in Do in background");
            publishProgress("Track"); // Calls onProgressUpdate()

            try {
                // SoapEnvelop.VER11 is SOAP Version 1.1 constant
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                PropertyInfo pi = new PropertyInfo();
                pi.setName("ba_code");
                pi.setValue(bars_rcode.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("branch_code");
                pi.setValue(branchrs_code.toString());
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

                pi = new PropertyInfo();
                pi.setName("user_type");
                String userType = Util.getStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, "");
                pi.setValue(userType);
                pi.setType(String.class);
                request.addProperty(pi);

                envelop.dotNet = true;
                // "107940416"
                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                //ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    //Log.d("webservive called","called");

                    SoapObject result = (SoapObject) envelop.bodyIn;

                    //Log.d("D", result.getProperty(0).toString());

                    tota_summry = result.getProperty(0).toString();

                    //SoapObject array = (SoapObject)result.getProperty(0);

                    // Log.d("RK", tota_summry.toString());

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

                String[] summry = tota_summry.split("\\|");


                String[] rr1 = summry[0].split("\\=");
                String r1 = rr1[1];
                //String rr1_0=rr1[0];
                //Log.d("rr1_0", rr1_0.toString()+"/"+rr1[1].toString());


                String[] rr2 = summry[1].split("\\=");
                String r2 = rr2[1];

                String[] rr3 = summry[2].split("\\=");
                String r3 = rr3[1];

                String[] rr4 = summry[3].split("\\=");
                String r4 = rr4[1];

                String[] rr5 = summry[4].split("\\=");
                String r5 = rr5[1];


                String[] rr6 = summry[5].split("\\=");
                String r6 = rr6[1];

                //dwb,pkg,cod,fod;

                dwb.setText(r1.toString());
                pkg.setText(r2.toString());
                cod.setText(r3.toString());
                fod.setText(r4.toString());
                tot_cod.setText(r5.toString());
                tot_mr.setText(r6.toString());

                //Log.d("RK", r1.toString()+"/"+r2.toString()+"/"+r3.toString()+"/"+r4.toString()+"/"+r5.toString()+"/"+r6.toString());


            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }


    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                Delevery_Summary_Report.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
