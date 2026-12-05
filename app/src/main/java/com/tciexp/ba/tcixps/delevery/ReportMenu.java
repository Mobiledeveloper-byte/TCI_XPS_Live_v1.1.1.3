package com.tciexp.ba.tcixps.delevery;

import java.util.ArrayList;
import java.util.HashMap;


import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.activity.StickerEnquiryActivity;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.main_menu.bod_customer.InputBodBranchCodeActivity;
import com.tciexp.ba.main_menu.menu_fod_bd.activity.FodToBodDateSelectActivity;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import static com.tciexp.ba.tcixps.delevery.MainMenu_VBA.REQUEST_FROM_TO_DATE;

/**
 * NOTE:: FOD TO BOD async is in MainMenu_VBA   -->   MainMenu_VBA.FodToBodAsync
 */

public class ReportMenu extends Activity implements View.OnClickListener {

    TextView txtHead;
    ListView list;
    private ImageView track_consign, branch, freightCalculator;
    private String mBaName, mBaCode, mBranchCode;

    @Override
    @SuppressLint("NewApi")
    protected void onCreate(Bundle savedInstanceState) {
        // TODO Auto-generated method stub
        super.onCreate(savedInstanceState);
        setContentView(R.layout.transaction_submenu);

        track_consign = (ImageView) findViewById(R.id.main_consignment_tracking);
        branch = (ImageView) findViewById(R.id.main_branch_locator);
        freightCalculator = (ImageView) findViewById(R.id.main_freight_calculator);

        track_consign.setOnClickListener(this);
        branch.setOnClickListener(this);
        freightCalculator.setOnClickListener(this);

        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color
                .parseColor("#FFFFFF")));
        getActionBar().setDisplayHomeAsUpEnabled(true);

        txtHead = (TextView) findViewById(R.id.tranc_head);
        txtHead.setText("REPORT");

        list = (ListView) findViewById(R.id.rs_listViewid_sublist_012_rahul_101);

        // Get Intent Extras
        Intent extras = getIntent();
        mBranchCode = extras.getStringExtra("brnch_cde") == null ? "" : extras.getStringExtra("brnch_cde");
        mBaCode = extras.getStringExtra("BA_CODE_dt") == null ? "" : extras.getStringExtra("BA_CODE_dt");
        mBaName = extras.getStringExtra("BA_Name_dt") == null ? "" : extras.getStringExtra("BA_Name_dt");
//        extras.getStringExtra("CHECKED");

        list.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> parent, View view,
                                    int position, long id) {
                // TODO Auto-generated method stub
                String clickedItem = (String) parent.getItemAtPosition(position);
                if (clickedItem.equalsIgnoreCase("Pincode Enquiry")) {
                    Intent intent = new Intent(ReportMenu.this, PinCodeEnqury.class);
                    startActivity(intent);
                }
                if (clickedItem.equalsIgnoreCase("Freight Calculator")) {
//                    Intent i = new Intent(ReportMenu.this, TciExpressFreightCalculator.class);
                    Intent tr = new Intent(ReportMenu.this, MsrHelpEnquiryActivity.class);
                    tr.putExtra("baName", Util.getStringPreferences(ReportMenu.this,
                            Util.PREFS_SESSION_BA_NAME, ""));
                    tr.putExtra("branch", Util.getStringPreferences(ReportMenu.this,
                            Util.PREFS_SESSION_BRANCH_CODE, ""));
                    tr.putExtra("baCode", Util.getStringPreferences(ReportMenu.this,
                            Util.PREFS_SESSION_BA_CODE, ""));
                    startActivity(tr);
                }
                if (clickedItem.equalsIgnoreCase("MSR RATE ENQUIRY")) {
                    Intent msrHelp = new Intent(ReportMenu.this, MsrHelpEnquiryActivity.class);
                    msrHelp.putExtra("branch", mBranchCode);
                    msrHelp.putExtra("baCode", mBaCode);
                    msrHelp.putExtra("baName", mBaName);
                    startActivity(msrHelp);
                }
                if (clickedItem.equalsIgnoreCase("BOD CUSTOMER ENQUIRY")) {
                    Intent msrHelp = new Intent(ReportMenu.this, InputBodBranchCodeActivity.class);
                    msrHelp.putExtra("branch", mBranchCode);
                    msrHelp.putExtra("baCode", mBaCode);
                    msrHelp.putExtra("baName", mBaName);
                    startActivity(msrHelp);
                }
                if (clickedItem.equalsIgnoreCase("SDC CUSTOMER ENQUIRY")) {
                    Intent msrHelp = new Intent(ReportMenu.this, InputBodBranchCodeActivity.class);
                    msrHelp.putExtra("branch", mBranchCode);
                    msrHelp.putExtra("baCode", mBaCode);
                    msrHelp.putExtra("baName", mBaName);
                    msrHelp.putExtra("sdcCust", "sdcCust");
                    startActivity(msrHelp);
                }
                if (parent.getItemAtPosition(position).equals("6")) {
                    Intent msrHelp = new Intent(ReportMenu.this, StickerEnquiryActivity.class);
                    msrHelp.putExtra("branch", mBranchCode);
                    msrHelp.putExtra("baCode", mBaCode);
                    startActivity(msrHelp);
                }
                if (clickedItem.equalsIgnoreCase("FOD TO BOD CONVERSION")) {
                    Intent frmDateToDate = new Intent(ReportMenu.this, FodToBodDateSelectActivity.class);
                    startActivityForResult(frmDateToDate, REQUEST_FROM_TO_DATE);
                }
            }
        });

        if (Util.isNetworkAvailable(this)) {
            new getData().execute();
        } else {
            String title = getResources().getString(R.string.title_internet_connection);
            String msg = getResources().getString(R.string.check_internet_connection);
            Util.showAlertMessage(this, title, msg, R.drawable.wirelessntwrk);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (mBaName != null) {
            menu.add("" + mBaName).setShowAsAction(1);
        }
        return true;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
            if (REQUEST_FROM_TO_DATE == requestCode) {
                // Get from/To Date
                String frmDate = data.getStringExtra(FodToBodDateSelectActivity.FROM_DATE);
                String toDate = data.getStringExtra(FodToBodDateSelectActivity.TO_DATE);

                new MainMenu_VBA.FodToBodAsync(this, mBaName, mBranchCode, mBaCode, frmDate, toDate).execute();
            }
        }
//        else {
//            Toast.makeText(context, "Please select date", Toast.LENGTH_SHORT).show();
//        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onClick(View v) {
        if (v == track_consign) {
            Intent tr = new Intent(ReportMenu.this, TciExpressConsignmentTracking.class);
            startActivity(tr);
        } else if (v == branch) {
            Intent tr = new Intent(ReportMenu.this, TciExpressBranchLocator.class);
            startActivity(tr);
        } else if (v == freightCalculator) {
//            Intent tr = new Intent(ReportMenu.this, TciExpressFreightCalculator.class);
            Intent tr = new Intent(this, MsrHelpEnquiryActivity.class);
            tr.putExtra("baName", Util.getStringPreferences(this,
                    Util.PREFS_SESSION_BA_NAME, ""));
            tr.putExtra("branch", Util.getStringPreferences(this,
                    Util.PREFS_SESSION_BRANCH_CODE, ""));
            tr.putExtra("baCode", Util.getStringPreferences(this,
                    Util.PREFS_SESSION_BA_CODE, ""));
            startActivity(tr);
        }
    }

    @Override
    public boolean onMenuItemSelected(int featureId, MenuItem item) {
        int itemId = item.getItemId();
        switch (itemId) {
            case android.R.id.home:
                finish();

                // Toast.makeText(this, "home pressed", Toast.LENGTH_LONG).show();
                break;

        }
        return super.onMenuItemSelected(featureId, item);
    }

    class getData extends AsyncTask<Void, Void, Void> {
        CRMSoapCall call;
        String resp[];
        ArrayList<String> responce;
        ProgressDialog pDialog;
        private String METHOD = MethodsConstants.METHOD_APP_SUBMENU_SDC;

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            pDialog = new ProgressDialog(ReportMenu.this);
            pDialog.setMessage("Please wait..");
            pDialog.setCancelable(false);
            pDialog.show();
            responce = new ArrayList<>();
            super.onPreExecute();
        }

        @Override
        protected Void doInBackground(Void... params) {
            // TODO Auto-generated method stub
            call = new CRMSoapCall();


            HashMap<String, String> map1 = new HashMap<String, String>();
            map1.put("SubMenuType", "REPORT");
            responce = call.SoapCalling(Util.TestURL(ReportMenu.this), METHOD, "http://tempuri.org/", map1);
            // resp=responce.split("-");

            //	Log.d("length", responce.get(0) + "");
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            // TODO Auto-generated method stub
            if (isFinishing()) {
                return;
            }
            pDialog.dismiss();
            try {
                ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(ReportMenu.this, R.layout.list_text_layout, responce);

                list.setAdapter(arrayAdapter);

                if (responce == null || responce.isEmpty()) {
                    String msg = getResources().getString(R.string.alert_msg_server_error);
                    Toast.makeText(ReportMenu.this, msg, Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                // TODO: handle exception
                Toast.makeText(ReportMenu.this, "Server Error Try again later.. \n Please check Internet before using this option", Toast.LENGTH_LONG).show();
            }
            super.onPostExecute(result);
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
                if(Util.checkLoginSession(ReportMenu.this)){
                    return;
                }
            }
        },1000);

    }
}
