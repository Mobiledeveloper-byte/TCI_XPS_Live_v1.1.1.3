package com.tciexp.ba.user.ba.sticker_scanning.async;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import java.lang.ref.WeakReference;
import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 9/24/2018.
 */

public class OutscanB2hCheckLorryAsync extends AsyncTask<Void, Void, String> {
    private String TAG = "CheckLorryAsync";
    private WeakReference<Activity> ref;
    private DelegateStringResponse response;
    private ProgressDialog pd;
    private String NAMESPACE = Util.NameSpace();
    private String URL = Util.outscanTestUrl();
    private String METHOD = MethodsConstants.METHOD_OUTSCAN_CEHECK_LORRY_NO;
    private String imeiNo, simNo, baBranch, baCode, userType, version, lorryNo;

    public OutscanB2hCheckLorryAsync(Activity activity, DelegateStringResponse response,
                                     String imeiNo, String simNo, String baBranch, String baCode,
                                     String userType, String version, String lorryNo) {
        this.ref = new WeakReference<>(activity);
        this.response = response;
        this.imeiNo = imeiNo;
        this.simNo = simNo;
        this.baBranch = baBranch;
        this.baCode = baCode;
        this.userType = userType;
        this.version = version;
        this.lorryNo = lorryNo;
    }

    @Override
    protected void onPreExecute() {
        pd = new ProgressDialog(ref.get());
        pd.setMessage("Loading..Please wait");
        pd.setCanceledOnTouchOutside(false);
        pd.setCancelable(false);
        pd.show();
    }

    @Override
    protected String doInBackground(Void... voids) {
        CRMSoapCall soapCall = new CRMSoapCall();
        HashMap<String, String> params = new HashMap<>();
        params.put("imei_no", imeiNo);
        params.put("sim_no", simNo);
        params.put("ba_branch_code", baBranch);
        params.put("ba_code", baCode);
        params.put("user_type", userType);
        params.put("version", version);
        params.put("lorry_no", lorryNo);
        return soapCall.SoapCallingSTR(URL, METHOD, NAMESPACE, params);
    }

    @Override
    protected void onPostExecute(String s) {
        if (s != null) {
            try {
                if (ref.get().isFinishing()) {
                    return;
                }
                if (pd != null)
                    pd.dismiss();

                //Log.d(TAG, "onPostExecute:======> " + s);
                response.apiResponse(s);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            String msg = ref.get().getResources().getString(R.string.alert_msg_server_error);
            Toast.makeText(ref.get(), msg, Toast.LENGTH_SHORT).show();
        }
    }
}
