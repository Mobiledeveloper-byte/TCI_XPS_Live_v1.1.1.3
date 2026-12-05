package com.tciexp.ba.soap_sync_data;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import java.util.HashMap;

public class OtpGenerateForCounterBkgSync extends AsyncTask<Void, Void, String> {
    private ProgressDialog pDialog;
    private Context context;
    StringResponseAsync responseAsync;
    private String cnor_mob;
    private String resendOtpFlag;

    public OtpGenerateForCounterBkgSync(Context context,String cnor_mob,String resendOtpFlag, StringResponseAsync responseAsync ){
        this.context = context;
        this.responseAsync = responseAsync;
        this.cnor_mob = cnor_mob;
        this.resendOtpFlag = resendOtpFlag;
    }
    @Override
    protected String doInBackground(Void... voids) {
        String response = null;
        try {
            final String METHOD = MethodsConstants.METHOD_Cnor_Mobile_Verify;
            HashMap<String, String> param = new HashMap<>();
            param.put("imei_no", Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
            param.put("sim_no", Util.getStringPreferences(context, Util.PREFS_SIMID, ""));
            param.put("bkg_ba_code", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE_PICKUP, ""));
            param.put("bkg_brn", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));
            param.put("cnor_mob", cnor_mob);
            param.put("resend", resendOtpFlag);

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
