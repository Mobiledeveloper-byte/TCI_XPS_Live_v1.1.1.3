package com.tciexp.ba.user.ba.day_activity;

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

public class BaMarkAttendanceAsync extends AsyncTask<Void, Void, String> {
    private static final String TAG = "BaMarkAttendanceAsync";
    private static final String METHOD = MethodsConstants.METHOD_MARK_BA_ATTENDANCE;
    private ProgressDialog pd;
    private WeakReference<Context> ref;
    private DelegateStringOnlyResponse response;
    private String inOutUser;

    public BaMarkAttendanceAsync(ProgressDialog pd, Context context, String inOutUser, DelegateStringOnlyResponse response) {
        ref = new WeakReference<Context>(context);
        this.response = response;
        this.inOutUser = inOutUser;
        this.pd = pd;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        if (pd != null)
            pd.show();
//        Toast.makeText(ref.get(), "STARTING DAY.....", Toast.LENGTH_SHORT).show();
//        pd = Util.showProgressDialog(ref.get(), "Staring day..");
    }

    @Override
    protected String doInBackground(Void... voids) {
        String url = Util.TestURL(ref.get());
        String nameSpace = Util.NameSpace();
        HashMap<String, String> inputParams = new HashMap<>();

        Context context = ref.get();
        String imei = Util.getStringPreferences(context, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String sim = Util.getStringPreferences(context, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String branch = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, "");
        String baCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, "");
        String mobileNo = Util.getStringPreferences(context, Util.PREFS_SESSION_MOBILE_NO, "");
        String user_type = Util.getStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, "");

        inputParams.put("imei_no", imei);
        inputParams.put("sim_no", sim);
        inputParams.put("branch_code", branch);
        inputParams.put("ba_code", baCode);
        inputParams.put("mobile_no", mobileNo);
        inputParams.put("user_type", user_type);
        inputParams.put("in_out", inOutUser);
        CRMSoapCall crmSoapCall = new CRMSoapCall();
        String result = crmSoapCall.SoapCallingTimeout20Sec(url, METHOD, nameSpace, inputParams);
        Log.d(TAG, "doInBackground: =============> " + inputParams + result);
        return result;
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);

        if (pd != null)
            pd.dismiss();

//        if (ref.get().isFinishing()) {
//            pd.dismiss();
//            return;
//        }

        if (result != null) {
            response.apiResponse(result);
            Log.d(TAG, "doInBackground: Mark Response" + response.toString());
        } else {
//            Util.showAlertNoInternetConnection(ref.get());
            response.apiResponse(null);
        }
    }
}
