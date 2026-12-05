package com.tciexp.ba.user.ba.pickup.pickup_proposed.async;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringResponse;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import java.lang.ref.WeakReference;
import java.util.HashMap;

public class FreightChargesAsync extends AsyncTask<Void, Void, String> {
    private static final String TAG = "FreightChargesAsync";
    private ProgressDialog progressDialog;
    private WeakReference<Activity> ref;
    private String method = MethodsConstants.METHOD_DOCKET_ENTRY_CHARGES;
    private DelegateStringResponse delegate;
    private String tbb_flag, cust_code, basis, division_code,
            pincode, frt, chgwt, cod_amt, TOT_PKGS, declare_value,MBG,Modes;

    public FreightChargesAsync(Activity activity, String tbb_flag, String cust_code, String basis,
                               String division_code, String pincode, String frt, String chgwt,
                               String cod_amt, String TOT_PKGS, String declare_value, String MBG,
                               String Modes,DelegateStringResponse delegate) {
        this.tbb_flag = tbb_flag;
        this.cust_code = cust_code;
        this.basis = basis;
        this.division_code = division_code;
        this.pincode = pincode;
        this.frt = frt;
        this.chgwt = chgwt;
        this.cod_amt = cod_amt;
        this.TOT_PKGS = TOT_PKGS;
        this.declare_value = declare_value;
        this.MBG = MBG;
        this.Modes = Modes;
        this.delegate = delegate;
        ref = new WeakReference<Activity>(activity);
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        progressDialog = new ProgressDialog(ref.get());
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Please wait");
        progressDialog.show();
    }

    @Override
    protected String doInBackground(Void... voids) {
        String response = null;
        try {
            String url = Util.TestURL(ref.get());
            String nameSpace = Util.NameSpace();
            HashMap<String, String> inputParams = new HashMap<>();

            String imeiNo = Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
            String simNo = Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
            String baBrn = Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
            String baCode = Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BA_CODE_PICKUP, "");

            inputParams.put("imei_no", imeiNo);
            inputParams.put("sim_no", simNo);
            inputParams.put("bkg_branch", baBrn);
            inputParams.put("ba_code", baCode);
            inputParams.put("tbb_flag", tbb_flag);
            inputParams.put("cust_code", cust_code);
            inputParams.put("basis", basis);
            inputParams.put("division_code", division_code);
            inputParams.put("pincode", pincode);
            inputParams.put("frt", frt);
            inputParams.put("chgwt", chgwt);
            inputParams.put("cod_amt", cod_amt);
            inputParams.put("TOT_PKGS", TOT_PKGS);
            inputParams.put("declare_value", declare_value);
            inputParams.put("MBG", MBG);
            inputParams.put("modes_of_tpt1", Modes);
            inputParams.put("cust_mobile", "");
            inputParams.put("bkg_pincode", "");

            Log.d(TAG, "doInBackground: =======> " + inputParams.toString());

            CRMSoapCall crmSoapCall = new CRMSoapCall();
            response = crmSoapCall.SoapCallingSTR(url, method, nameSpace, inputParams);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return response;
    }

    @Override
    protected void onPostExecute(String response) {
        if (ref.get().isFinishing())
            return;

        if (progressDialog != null)
            progressDialog.dismiss();

        try {
            if (response != null) {
                delegate.apiResponse(response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(ref.get(), "An error occured", Toast.LENGTH_SHORT).show();
        }
    }
}
