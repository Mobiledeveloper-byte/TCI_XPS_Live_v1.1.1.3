package com.tciexp.ba.main_menu.bod_customer;

import android.app.ActionBar;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.main_menu.bod_customer.model.BodCustomerModel;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 1/19/2018.
 */

public class InputBodBranchCodeActivity extends Activity implements View.OnClickListener, View.OnFocusChangeListener {
    private static ProgressDialog pd = null;
    private EditText mBrnCode, mPincode;
    private static String sdcCustExtra;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.input_bod_branch);
        getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        setCustomActionBar();

        mBrnCode = findViewById(R.id.etxt_dtls_brn_code);
        mPincode = findViewById(R.id.etxt_dtls_pincode);

        mBrnCode.setOnFocusChangeListener(this);
        mPincode.setOnFocusChangeListener(this);

        Button ok = findViewById(R.id.btn_dtls_brn_ok);
        ok.setOnClickListener(this);

        Intent extra = getIntent();
        sdcCustExtra = extra.getStringExtra("sdcCust");
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        switch (v.getId()) {
            case R.id.etxt_dtls_brn_code:
                if (hasFocus) {
                    if (!mPincode.getText().toString().isEmpty()) {
                        mPincode.setText("");
                    }
                }
                break;

            case R.id.etxt_dtls_pincode:
                if (hasFocus) {
                    if (!mBrnCode.getText().toString().isEmpty()) {
                        mBrnCode.setText("");
                    }
                }
                break;
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_dtls_brn_ok:
                String brn = mBrnCode.getText().toString();
                String pincode = mPincode.getText().toString();

                if (brn.isEmpty() && pincode.isEmpty()) {
                    Toast.makeText(this, "Please enter BRN code Or PIN code", Toast.LENGTH_SHORT).show();
                    return;
                } else {
                    if (Util.isNetworkAvailable(this)) {
                        new AllBodCustomersAsync(brn, pincode, this).execute();
                    } else {
                        String msg = getResources().getString(R.string.check_internet_connection);
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                    }
                }
                break;
        }
    }

    // Start -- Set title bar
    private void setCustomActionBar() {
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowTitleEnabled(false);
            actionBar.setIcon(R.drawable.tci_express_logo_main);
            actionBar.setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.white)));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        String userName = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_NAME, "");
        menu.add(userName).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    // END -- TITLEBAR set


    /**
     * Async class for getting BA Details
     */
    public static class AllBodCustomersAsync extends AsyncTask<Void, Void, String> {
        private String brn, pincode;
        private WeakReference<Activity> reference;
        private String URL;

        private boolean isSdcCustomer = false;
        private String METHOD = "";

        public AllBodCustomersAsync(String brn, String pincode, Activity activity) {
            this.brn = brn;
            this.pincode = pincode;
            this.reference = new WeakReference<>(activity);

            URL = Util.TestURL(activity);

            // This differentiate SDC(Special Delivery Customers) and BOD customers

            if (sdcCustExtra != null && sdcCustExtra.equals("sdcCust")) {
                METHOD = MethodsConstants.METHOD_GET_ALL_SDC_CUSTOMER;
                isSdcCustomer = true;
            } else {
                METHOD = MethodsConstants.METHOD_ALL_BOD_CUSTOMER;
            }
        }

        @Override
        protected void onPreExecute() {
            pd = Util.showProgressDialog(reference.get());
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(Void... voids) {
            String resp = null;
            try {
                String empCode = Util.getStringPreferences(reference.get(), Util.PREFS_EMP_CODE, "");
                CRMSoapCall soapCall = new CRMSoapCall();
                HashMap<String, String> param = new HashMap<>(1);
                // HARDCODEDD
//                param.put("staff", empCode);
                param.put("branch_code", brn);
                param.put("pincode", pincode);
                resp = soapCall.SoapCallingSTR(URL, METHOD, Util.NameSpace(), param);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return resp;
        }

        @Override
        protected void onPostExecute(String resp) {
            if (reference.get().isFinishing())
                return;
            Util.dismissProgressDialog(pd);

            Context context = reference.get();
            if (resp != null) {
                Log.d("BOD=>",resp.toString());
                parseResponseAndGetDataReady(resp, reference.get());
            } else {
                String msg = context.getResources().getString(R.string.alert_msg_server_error);
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            }
        }

        private void parseResponseAndGetDataReady(String resp, Activity activity) {
            try {
                boolean IS_NULL = false;
                String ERROR_MSG = "";
                String branchCode = "";
                JSONArray jArray = new JSONArray(resp);
                if (jArray.length() != 0) {

                    ArrayList<BodCustomerModel> custList = new ArrayList<>();
                    for (int i = 0; i < jArray.length(); i++) {
                        JSONObject jObj = jArray.getJSONObject(i);

                        ERROR_MSG = jObj.getString("CUST_CODE");
                        branchCode = jObj.getString("BRN_CODE");


                        BodCustomerModel model = new BodCustomerModel();
                        model.setCustCode(jObj.getString("CUST_CODE"));
                        model.setCustName(jObj.getString("CUST_NAME"));
                        model.setCustGstin(jObj.getString("GSTIN"));

                        if (jObj.getString("CUST_NAME").equals("null")) {
                            IS_NULL = true;
                            break;
                        }
                        model.setCustMobile(jObj.getString("MOBILE"));
                        custList.add(model);
                    }

                    if (IS_NULL) {
                        Toast.makeText(activity, ERROR_MSG, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Intent bodCustList = new Intent(activity, BodCustomerListActivity.class);
                    bodCustList.putExtra("bodCustList", custList);
                    bodCustList.putExtra("branchCode", branchCode);
                    bodCustList.putExtra("isSdcCustomer", isSdcCustomer);
                    activity.startActivity(bodCustList);
                } else {
                    String msg = "No items to show";
                    Toast.makeText(reference.get(), msg, Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                Activity activityRef = reference.get();
                e.printStackTrace();
                String msg = activity.getResources().getString(R.string.alert_someting_wrong);
                Toast.makeText(activityRef, msg, Toast.LENGTH_SHORT).show();
            }
        }

    }

    @Override
    protected void onDestroy() {
        Util.dismissProgressDialog(pd);
        super.onDestroy();
    }
}
