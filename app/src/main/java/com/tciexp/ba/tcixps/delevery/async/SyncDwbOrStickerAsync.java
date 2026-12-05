package com.tciexp.ba.tcixps.delevery.async;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringOnlyResponse;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import java.lang.ref.WeakReference;
import java.util.HashMap;

public class SyncDwbOrStickerAsync extends AsyncTask<Void, Void, String> {
    private static final String TAG = "SyncDwbOrStickerAsync";
    private WeakReference<Activity> ref;
    private ProgressDialog pd;
    private String METHOD = MethodsConstants.METHOD_SYNC_DWB_STICKER;
    private DelegateStringOnlyResponse delegate;
    private String flagStickerOrDwb;

    public SyncDwbOrStickerAsync(Activity activity, String flagStickerOrDwb, DelegateStringOnlyResponse delegate) {
        ref = new WeakReference<>(activity);
        this.delegate = delegate;
        this.flagStickerOrDwb = flagStickerOrDwb;
    }


    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        pd = Util.showProgressDialog(ref.get());
    }

    @Override
    protected String doInBackground(Void... voids) {
        String imeiNo = Util.getStringPreferences(ref.get(), Util.PREFS_IMEI, "");
        String simNo = Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String bkgBranch = Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        String bkgBa = Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BA_CODE_PICKUP, "");

        String url = Util.TestURL(ref.get());
        String nameSpace = Util.NameSpace();
        HashMap<String, String> inputParams = new HashMap<>();
        inputParams.put("imei_no", imeiNo);
        inputParams.put("sim_no", simNo);
        inputParams.put("bkg_branch", bkgBranch);
        inputParams.put("bkg_ba", bkgBa);
        inputParams.put("sync_dkt_stk", flagStickerOrDwb);
        CRMSoapCall crmSoapCall = new CRMSoapCall();
        //Log.d(TAG, "inputParams: =====> " + inputParams);
        String result = crmSoapCall.SoapCallingSTR(url, METHOD, nameSpace, inputParams);
        //Log.d(TAG, "doInBackground: =============> " + result);
        return result;
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);

        Util.dismissProgressDialog(pd);

        if (result != null) {
            delegate.apiResponse(result);
        } else {
            String msg = ref.get().getResources().getString(R.string.alert_msg_server_error);
            Toast.makeText(ref.get(), msg, Toast.LENGTH_SHORT).show();
        }
    }
}
