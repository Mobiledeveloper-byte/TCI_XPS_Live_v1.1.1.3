package com.tciexp.ba.soap_sync_data;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringOnlyResponse;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import java.lang.ref.WeakReference;
import java.util.HashMap;

public class GetAddedStickerWithCFTAsync extends AsyncTask<Void, Void, String>{

    private static final String TAG = "GetAddedStickerCFTAsync";
    private static final String METHOD = MethodsConstants.METHOD_Add_Sticker_Dim;
    private ProgressDialog pd;
    private WeakReference<Context> ref;
    private DelegateStringOnlyResponse response;
    private String docket_no, cust_code,tot_pkgs,FrtMSR,chrgwt,actwt;

    public GetAddedStickerWithCFTAsync(Context context,ProgressDialog pd,String docket_no,String cust_code,String tot_pkgs,String FRTMSR,String chrgwt,String actwt,
                                       DelegateStringOnlyResponse response) {

        ref = new WeakReference<Context>(context);
        this.response = response;
        this.pd = pd;
        this.docket_no = docket_no;
        this.cust_code = cust_code;
        this.tot_pkgs = tot_pkgs;
        this.FrtMSR = FRTMSR;
        this.chrgwt = chrgwt;
        this.actwt = actwt;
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
        inputParams.put("imei_no",  Util.getStringPreferences(ref.get(), Util.PREFS_IMEI, ""));
        inputParams.put("sim_no", Util.getStringPreferences(ref.get(), Util.PREFS_SIMID, ""));
        inputParams.put("bkg_branch", Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));
        inputParams.put("bkg_ba", Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BA_CODE_PICKUP, ""));
        inputParams.put("docket_no", docket_no);
        inputParams.put("cust_code", cust_code);
        inputParams.put("tot_pkgs", tot_pkgs);
        inputParams.put("dim", "");
        inputParams.put("actwt",actwt);
        inputParams.put("chrgwt",chrgwt);
        inputParams.put("flag","");
        inputParams.put("FRTMSR",FrtMSR);
        //Log.d(TAG, "inputParams: ===> " + inputParams.toString());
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
