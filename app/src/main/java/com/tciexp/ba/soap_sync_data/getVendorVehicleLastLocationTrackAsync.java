package com.tciexp.ba.soap_sync_data;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import java.util.HashMap;

public class getVendorVehicleLastLocationTrackAsync extends AsyncTask<String, String, String> {
    Context context;
    StringResponseAsync delegate;
    String imeiNo,simNo,vCode,vBranch;
    String response = null;
    public ProgressDialog dialog;


    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        dialog = new ProgressDialog(context);
        dialog.setMessage("Please wait.. Get your vehicle.");
        dialog.setCancelable(false);
        dialog.show();
    }

    public getVendorVehicleLastLocationTrackAsync(Context context, StringResponseAsync delegate){
        this.context = context;
        this.delegate = delegate;
    }

    @Override
    protected String doInBackground(String... strings) {
        try {
            final String METHOD = MethodsConstants.METHOD_GetVendorLocation;
            HashMap<String, String> param = new HashMap<>();
            param.put("imei_no", Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
            param.put("sim_no", Util.getStringPreferences(context, Util.PREFS_SIMID, ""));
            param.put("lorry_no", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));
            param.put("branch_code", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
            param.put("user_type", Util.getStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, ""));
            Log.d("result=>",param.toString());
            CRMSoapCall soapCall = new CRMSoapCall();
            response = soapCall.SoapCallingSTR(Util.TestURL(context), METHOD, Util.NameSpace(), param);
            Log.d("responseVendor",response.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }

        return response;
    }

    @Override
    protected void onPostExecute(String s) {
        super.onPostExecute(s);
        if (dialog != null && dialog.isShowing())
            dialog.dismiss();

        delegate.onApiResult(response);

    }
}
