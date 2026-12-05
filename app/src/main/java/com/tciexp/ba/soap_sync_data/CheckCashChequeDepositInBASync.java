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

public class CheckCashChequeDepositInBASync extends AsyncTask<Void, Void, String> {
    private ProgressDialog pDialog;
    private Context context;
    StringResponseAsync responseAsync;

    public CheckCashChequeDepositInBASync(Context context,  StringResponseAsync responseAsync ){
        this.context = context;
        this.responseAsync = responseAsync;
    }
    @Override
    protected String doInBackground(Void... voids) {
        String response = null;
        try {
            final String METHOD = MethodsConstants.METHOD_BA_Deposit_Verify;
            HashMap<String, String> param = new HashMap<>();
            param.put("imei_no", Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
            param.put("sim_no", Util.getStringPreferences(context, Util.PREFS_SIMID, ""));
            param.put("BACode", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));
            param.put("BranchCode", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
            param.put("DepositDate", Util.yesterdayDate());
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
