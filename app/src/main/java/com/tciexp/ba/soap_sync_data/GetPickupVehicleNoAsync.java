package com.tciexp.ba.soap_sync_data;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;
import java.util.HashMap;

public class GetPickupVehicleNoAsync extends AsyncTask<Void, String, String> {
    private ArrayList<String> list = new ArrayList<>();
    private static final String METHOD = MethodsConstants.METHOD_GetVehicleDetail;
    private ProgressDialog dialog;
    private Context context;
    private StringResponseAsync responseAsync;

    public GetPickupVehicleNoAsync(Context context, StringResponseAsync responseAsync){
        this.context = context;
        this.responseAsync = responseAsync;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        dialog = new ProgressDialog(context);
        dialog.setMessage("Please Wait...");
        dialog.show();
    }

    @Override
    protected String doInBackground(Void... voids) {    
        String response = null;
        try {
            HashMap<String,String> param = new HashMap<>();
            param.put("BranchCode", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP,""));
//            param.put("BACode", Util.getStringPreferences(context, Util.PREFS_BA_CODE,""));

            //param.put("BranchCode", "XBWL");
           Log.d("BranchCode=>",param.toString());
            CRMSoapCall soapCall = new CRMSoapCall();
            response = soapCall.SoapCallingSTR(Util.TestURL(context), METHOD, Util.NameSpace(), param);
        }catch (Exception e){

        }
        return response;
    }
    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        if (dialog != null)
            dialog.dismiss();

        responseAsync.onApiResult(result);
    }


}
