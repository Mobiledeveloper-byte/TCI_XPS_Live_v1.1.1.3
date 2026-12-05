package com.tciexp.ba.user.ba.pickuprequest;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.DelegateNameValuePairArrayList;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;

public class PickupReqAsync extends AsyncTask<Void, Void, ArrayList<ArrayList<NameValueModel>>> {
    private DelegateNameValuePairArrayList delegate;
    private WeakReference<Activity> ref;
    private ProgressDialog pd;
    private static final String METHOD = MethodsConstants.METHOD_PICKUP_REQ_PENDING;
    private Exception error = null;
//    final String NAMESPACE = "http://tempuri.org/";
    private String IS_SUCCESS = "", availableWeight = "", ERROR_MSG = "", StringUrl = "",
        TOAST_ERROR = "", MESSAGE = "", HEADING = "";

    public PickupReqAsync(Activity activity, DelegateNameValuePairArrayList delegate) {
        this.delegate = delegate;
        this.ref = new WeakReference<Activity>(activity);
    }

    @Override
    protected void onPreExecute() {
        pd = Util.showProgressDialog(ref.get());
    }

    @Override
    protected ArrayList<ArrayList<NameValueModel>> doInBackground(Void... voids) {
        final String NAMESPACE = Util.NameSpace();
        final String URL = Util.TestURL(ref.get());

        ArrayList<ArrayList<NameValueModel>> tcsDetailList = new ArrayList<>();
        StringUrl = Util.TestURL(ref.get());

        try {
            // Get all saved prefs
            Context context = ref.get();
            String imeiNo = Util.getStringPreferences(context, Util.PREFS_IMEI, "");
            String simNo = Util.getStringPreferences(context, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
            String branchCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
            String baCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE_PICKUP, "");

            HashMap<String, String> params = new HashMap<>();
            params.put("imei_no", imeiNo);
            params.put("sim_no", simNo);
            params.put("bkg_branch_code", branchCode);
            params.put("bkg_ba_code", baCode);

            CRMSoapCall request = new CRMSoapCall();
            String responseStr = request.SoapCallingSTR(StringUrl, METHOD, NAMESPACE, params);

            JSONObject respObj = new JSONObject(responseStr);
            IS_SUCCESS = respObj.getString("FLAG");
//            availableWeight = respObj.getString("AVAIL_WGT");
            String tcsDetailArr = respObj.getString("ARRAY");
            TOAST_ERROR = respObj.getString("ARRAY");
            MESSAGE = respObj.getString("MESSAGE");
            HEADING = respObj.getString("HEADING");
            int tcsColumnCount = respObj.getInt("ARRAY_COLUMN_COUNT");

            tcsDetailList = parseResultList(tcsDetailArr, tcsColumnCount);
        } catch (Exception e) {
            e.printStackTrace();
            error = e;
        }
        return tcsDetailList;
    }

    private ArrayList<ArrayList<NameValueModel>> parseResultList(String resultJsonArray, int columnsCount) {
        ArrayList<ArrayList<NameValueModel>> resultList = new ArrayList<>();

        // Check if contains JsonArray
        if (!resultJsonArray.contains("[")) {
            ERROR_MSG = resultJsonArray;
            return resultList;
        }

        try {
            JSONArray resultArr = new JSONArray(resultJsonArray);
            int len = resultArr.length();
            int count = 0;
            for (int i = 0; i < len; i++) {
                ArrayList<NameValueModel> messageContents = new ArrayList<>();

                // Size limit according to No. of columns
                for (int j = 0; j < columnsCount; j++) {
                    if (count == len) {
                        break;
                    }
                    JSONObject resultObj = resultArr.getJSONObject(count);
                    String key = resultObj.getString("NAME");
                    String val = resultObj.getString("VALUE");
                    NameValueModel model = new NameValueModel(key, val);
                    messageContents.add(model);

                    count++;
                }

                i = count;
                resultList.add(messageContents);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return resultList;
    }

    @Override
    protected void onPostExecute(ArrayList<ArrayList<NameValueModel>> resp) {
        if (ref.get().isFinishing()) {
            return;
        }
        if (pd != null)
            pd.dismiss();

//        if (!IS_SUCCESS.equals("SUCCESS")) {
//            Toast.makeText(ref.get(), MESSAGE, Toast.LENGTH_LONG).show();
//            return;
//        }

        delegate.onResult(resp, error, IS_SUCCESS, ERROR_MSG, TOAST_ERROR, MESSAGE, HEADING);
    }
}



