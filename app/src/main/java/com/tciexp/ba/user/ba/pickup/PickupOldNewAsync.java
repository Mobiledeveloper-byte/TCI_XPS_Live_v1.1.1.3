package com.tciexp.ba.user.ba.pickup;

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

public class PickupOldNewAsync extends AsyncTask<Void, Void, String> {
    private static final String TAG = "PickupOldNewAsync";
    private ProgressDialog progressDialog;
    private WeakReference<Activity> ref;
    private String method = MethodsConstants.METHOD_DOCKET_ENTRY_OPTION_TYPE;
    private String imeiNo, simNo, bkgBrn, baCode;
    private DelegateStringResponse delegate;


    public PickupOldNewAsync(Activity activity, String imeiNo, String simNo, String bkgBrn, String baCode,
                             DelegateStringResponse delegate) {
        this.imeiNo = imeiNo;
        this.simNo = simNo;
        this.bkgBrn = bkgBrn;
        this.baCode = baCode;
        ref = new WeakReference<Activity>(activity);
        this.delegate = delegate;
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

            inputParams.put("imei_no", imeiNo);
            inputParams.put("sim_no", simNo);
            inputParams.put("branch_code", bkgBrn);
            inputParams.put("ba_code", baCode);

            CRMSoapCall crmSoapCall = new CRMSoapCall();
            response = crmSoapCall.SoapCallingSTR(url, method, nameSpace, inputParams);
            //Log.d(TAG, "doInBackground: =======>REQUEST::  " + inputParams.toString());
            Log.d(TAG, "doInBackground: =======>RESPONSE::  " + response);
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
