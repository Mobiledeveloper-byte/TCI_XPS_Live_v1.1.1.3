package com.tciexp.ba.activity;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.webkit.WebView;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.HashMap;

public class BaBusiness extends AppCompatActivity {

    public WebView webView;
    public static String htmlDataForAlert,htmlDataForPopupAlert;
    String branch_name_d, ba_code_d,ba_name_dt;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ba_business);

        ActionBar actionBar = getSupportActionBar();

        if (actionBar != null) {
            actionBar.setIcon(R.drawable.tci_express_logo_main);
            actionBar.show();
            actionBar.setDisplayShowTitleEnabled(false);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }


        webView = findViewById(R.id.webViewed);
        Intent intent = getIntent();
        branch_name_d = intent.getExtras().getString("branch_code");
        ba_code_d = intent.getExtras().getString("BA_CODE_dt");
        ba_name_dt = intent.getExtras().getString("BA_Name_dt");
        new GetBaBusiness(BaBusiness.this,branch_name_d,ba_code_d).execute();

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(ba_name_dt.toString()).setShowAsAction(1);

        return true;
    }


    public class GetBaBusiness extends AsyncTask<Void, Void, String> {
        private ProgressDialog progressDialog;
        private String branchCode;
        private String dlyba;
        private WeakReference<Activity> ref;
        private String flagType;

        public GetBaBusiness(Activity activity ,String dly_brn,String dly_ba) {
            this.branchCode = dly_brn;
            this.dlyba = dly_ba;
            this.ref = new WeakReference<>(activity);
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
                String method = MethodsConstants.METHOD_BA_Business;
                String nameSpace = Util.NameSpace();
                HashMap<String, String> inputParams = new HashMap<>();
                inputParams.put("imei_no", Util.getStringPreferences(ref.get(), Util.PREFS_IMEI, ""));
                inputParams.put("sim_no", Util.getStringPreferences(ref.get(), Util.PREFS_SIMID, ""));
                inputParams.put("brn", branchCode);
                inputParams.put("ba", dlyba);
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