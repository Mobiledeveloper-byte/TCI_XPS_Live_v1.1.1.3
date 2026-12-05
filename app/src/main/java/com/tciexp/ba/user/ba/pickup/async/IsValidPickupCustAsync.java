package com.tciexp.ba.user.ba.pickup.async;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringOnlyResponse;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import java.lang.ref.WeakReference;
import java.util.HashMap;

public class IsValidPickupCustAsync extends AsyncTask<Void, Void, String> {
    private static final String TAG = "IsValidPickupCustAsync";
   // private static final String METHOD1 = MethodsConstants.METHOD_GET_ALL_CUSTOMERS_AUTO_SUPPLIER;
    private static final String METHOD = MethodsConstants.METHOD_IS_VALID_PICKUP_CUSTOMER;
    private ProgressDialog pd;
    private WeakReference<Context> ref;
    private DelegateStringOnlyResponse response;
    private String branch_code, cust_code;

    public IsValidPickupCustAsync(Context context,
                                  ProgressDialog pd,
                                  String branch_code,
                                  String cust_code,
                                  DelegateStringOnlyResponse response) {

        ref = new WeakReference<Context>(context);
        this.response = response;
        this.pd = pd;
        this.branch_code = branch_code;
        this.cust_code = cust_code;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        if (pd != null)
            pd.show();
    }

    @Override
    protected String doInBackground(Void... voids) {
        String url = Util.TestURL(ref.get());
        String nameSpace = Util.NameSpace();
        HashMap<String, String> inputParams = new HashMap<>();
        inputParams.put("branch_code", branch_code);
        inputParams.put("cust_code", cust_code);
        //Log.d(TAG, "inputParams: ======> " + inputParams);
        CRMSoapCall crmSoapCall = new CRMSoapCall();
        String result = crmSoapCall.SoapCallingSTR(url, METHOD, nameSpace, inputParams);
        //Log.d(TAG, "doInBackground: =============> " + result);
        return result;
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);

        if (pd != null)
            pd.dismiss();

        if (result != null) {
            response.apiResponse(result);
        } else {
            response.apiResponse(null);
        }
    }
}
