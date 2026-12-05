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

public class ApplyFuelSurchargeDiscountSync extends AsyncTask<Void, Void, String> {
    private ProgressDialog pDialog;
    private Context context;
    StringResponseAsync responseAsync;
    private String cust_code,charge_wt,pincode,freight;

    public ApplyFuelSurchargeDiscountSync(Context context, String cust_code,String charge_wt, String pincode,String freight, StringResponseAsync responseAsync ){
        this.context = context;
        this.responseAsync = responseAsync;
        this.cust_code = cust_code;
        this.charge_wt = charge_wt;
        this.pincode = pincode;
        this.freight = freight;
    }
    @Override
    protected String doInBackground(Void... voids) {
        String response = null;
        try {
            final String METHOD = MethodsConstants.METHOD_DWB_Discount;
            HashMap<String, String> param = new HashMap<>();
            param.put("imei_no", Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
            param.put("sim_no", Util.getStringPreferences(context, Util.PREFS_SIMID, ""));
            param.put("BRANCH1", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));
            param.put("CUST_CODE1", cust_code);
            param.put("CHARGE_WEIGHT1", charge_wt);
            param.put("PINCODE_DEST1", pincode);
            param.put("FRT", freight);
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
