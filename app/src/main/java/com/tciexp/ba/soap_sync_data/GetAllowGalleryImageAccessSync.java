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

public class GetAllowGalleryImageAccessSync extends AsyncTask<Void, Void, String> {
    private ProgressDialog pDialog;
    private Context context;
    StringResponseAsync responseAsync;

    public GetAllowGalleryImageAccessSync(Context context, StringResponseAsync responseAsync ){
        this.context = context;
        this.responseAsync = responseAsync;
    }
    @Override
    protected String doInBackground(Void... voids) {
        String response = null;
        try {

            final String METHOD = MethodsConstants.METHOD_AllowAccessGalaryimg;
            HashMap<String, String> param = new HashMap<>();
            param.put("IMEI_NO", Util.getStringPreferences(context, Util.PREFS_IMEI, "").toUpperCase());
            param.put("SIM_NO", Util.getStringPreferences(context, Util.PREFS_SIMID, "").toUpperCase());
            param.put("BA_CODE", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));
            param.put("BRANCH_CODE", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
            //Log.d("param=>",param.toString());
            CRMSoapCall soapCall = new CRMSoapCall();
            response = soapCall.SoapCallingSTR(Util.TestURL(context), METHOD, Util.NameSpace(), param);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return response;
    }
    @Override
    protected void onPostExecute(String response) {
        //if (dialog != null && dialog.isShowing())
          //  dialog.dismiss();

        responseAsync.onApiResult(response);


    }
}
