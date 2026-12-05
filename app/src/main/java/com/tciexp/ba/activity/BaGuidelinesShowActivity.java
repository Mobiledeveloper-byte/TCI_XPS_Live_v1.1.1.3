package com.tciexp.ba.activity;

import android.app.ActionBar;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.webkit.WebView;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.HashMap;

import static com.tciexp.ba.commons.App.getContext;

public class BaGuidelinesShowActivity extends Activity {
    String branch_name_d, ba_code_d, ba_name_dt,flag_Type;
    public WebView webView;
    public static String htmlDataForAlert,htmlDataForPopupAlert;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ba_guidelines_show);

        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color
                .parseColor("#FFFFFF")));
        getActionBar().setDisplayHomeAsUpEnabled(true);


        webView = findViewById(R.id.webView);

        Intent intent = getIntent();
        branch_name_d = intent.getExtras().getString("branch_code");
        ba_code_d = intent.getExtras().getString("BA_CODE_dt");
        ba_name_dt = intent.getExtras().getString("ba_name_dt");
        flag_Type = intent.getExtras().getString("flagType");

        new GetBaGuidelinesData(BaGuidelinesShowActivity.this,branch_name_d,ba_code_d,flag_Type).execute();

    }
    @Override
    public boolean onMenuItemSelected(int featureId, MenuItem item) {
        int itemId = item.getItemId();
        switch (itemId) {
            case android.R.id.home:
                finish();
                break;
        }
        return super.onMenuItemSelected(featureId, item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(ba_name_dt.toString()).setShowAsAction(1);
        return true;
    }
    /* public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(ba_name_dt.toString()).setShowAsAction(1);
        return true;
    }*/

    public class GetBaGuidelinesData extends AsyncTask<Void, Void, String> {
        private ProgressDialog progressDialog;
        private String branchCode;
        private String dlyba;
        private WeakReference<Activity> ref;
        private String flagType;

        public GetBaGuidelinesData(Activity activity ,String dly_brn,String dly_ba, String flagType) {
            this.branchCode = dly_brn;
            this.dlyba = dly_ba;
            this.ref = new WeakReference<>(activity);
            this.flagType = flagType;
        }

        @Override
        protected void onPreExecute() {
            progressDialog = new ProgressDialog(ref.get());
            progressDialog.setCancelable(false);
            progressDialog.setMessage("Please wait...");
            progressDialog.show();
        }

        @Override
        protected String doInBackground(Void... params) {
            String response = null;
            try {
                String url = Util.TestURL(ref.get());
                String method = MethodsConstants.METHOD_BELL_BA_Guidelines;
                String nameSpace = Util.NameSpace();
                HashMap<String, String> inputParams = new HashMap<>();
                inputParams.put("imei_no", Util.getStringPreferences(ref.get(), Util.PREFS_IMEI, ""));
                inputParams.put("sim_no", Util.getStringPreferences(ref.get(), Util.PREFS_SIMID, ""));
                inputParams.put("dly_brn", branchCode);
                inputParams.put("dly_ba", dlyba);
                inputParams.put("bkg_brn", Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));
                inputParams.put("bkg_ba", Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BA_CODE_PICKUP, ""));
                inputParams.put("user_type", Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_USER_TYPE, ""));
                inputParams.put("alert", flagType);


                Log.d("TAG", inputParams.toString());
                CRMSoapCall crmSoapCall = new CRMSoapCall();
                response = crmSoapCall.SoapCallingSTR(url, method, nameSpace, inputParams);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return response;
        }

        @Override
        protected void onPostExecute(String response) {
            progressDialog.dismiss();
            try {
                if (response != null) {
                    //Log.d(TAG, "onPostExecute: " + response);
                    JSONObject resposeObj = new JSONObject(response);
                    String msg = resposeObj.getString("MESSAGE");
                    //Log.d("response=>",response.toString());
                    if (msg.equals("OK")) {
                        htmlDataForAlert = resposeObj.getString("HTML");
                        webView.getSettings().setBuiltInZoomControls(true);
                        webView.loadDataWithBaseURL(null,htmlDataForAlert, "text/HTML", "UTF-8",null);
                    }else {
                        Toast.makeText(ref.get(), "Data not found", Toast.LENGTH_SHORT).show();
                    }

                } else {
                    Toast.makeText(ref.get(), "No response", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }



}


