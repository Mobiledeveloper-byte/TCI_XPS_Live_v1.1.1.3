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

public class GetUPIPaymentEnquiryAsync extends AsyncTask<Void, String, String> {
    private ArrayList<String> list = new ArrayList<>();
    private static final String METHOD = MethodsConstants.METHOD_GetUPIPaymentEnquiry;
    private ProgressDialog dialog;
    private Context context;
    String BillNo,SearchBy,BranchCode,Date;
    private StringResponseAsync responseAsync;

    public GetUPIPaymentEnquiryAsync(Context context, String BranchCode,String BillNo,String SearchBy,String Date, StringResponseAsync responseAsync){
        this.context = context;
        this.responseAsync = responseAsync;
        this.BillNo = BillNo;
        this.SearchBy = SearchBy;
        this.BranchCode = BranchCode;
        this.Date = Date;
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
            param.put("BranchCode", BranchCode);
            param.put("BillNo", BillNo);
            param.put("SearchBy", SearchBy);
            param.put("Date", Date);
            //Log.d("param=>",param.toString());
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
