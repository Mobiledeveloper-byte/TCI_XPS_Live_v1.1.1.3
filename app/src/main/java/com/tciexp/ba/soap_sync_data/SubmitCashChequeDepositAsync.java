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

public class SubmitCashChequeDepositAsync extends AsyncTask<Void, Void, String> {
    private ProgressDialog pDialog;
    private Context context;
    StringResponseAsync responseAsync;
    private String BaCode,BranchCode,DepositDate,Aud_User,Aud_Branch;
    private double Cash,Cheque,RTGS;

    public SubmitCashChequeDepositAsync(Context context,  String DepositDate, double Cash, double Cheque, double RTGS, String Aud_User,String Aud_Branch, StringResponseAsync responseAsync){
        this.context = context;
        this.DepositDate = DepositDate;
        this.Cash = Cash;
        this.Cheque = Cheque;
        this.RTGS = RTGS;
        this.Aud_User = Aud_User;
        this.Aud_Branch = Aud_Branch;
        this.responseAsync = responseAsync;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        pDialog = new ProgressDialog(context);
        pDialog.setMessage("Please wait...");
        pDialog.setCancelable(false);
        pDialog.show();
    }

    @Override
    protected String doInBackground(Void... voids) {
        String response = null;
        try {
            final String METHOD = MethodsConstants.METHOD_Cash_ChequeDeposit;
            HashMap<String, String> param = new HashMap<>();
            param.put("IMEINo", Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
            param.put("SimNo", Util.getStringPreferences(context, Util.PREFS_SIMID, ""));
            param.put("BaCode", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));
            param.put("BranchCode", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
            param.put("DepositDate", DepositDate);
            param.put("Cash", String.valueOf(Cash));
            param.put("Cheque", String.valueOf(Cheque));
            param.put("RTGS", String.valueOf(RTGS));
            param.put("Aud_User", Aud_User);
            param.put("Aud_Branch", Aud_Branch);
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
        super.onPostExecute(response);
        if (pDialog != null && pDialog.isShowing())
            pDialog.dismiss();

        responseAsync.onApiResult(response);
    }
}
