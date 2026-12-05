package com.tciexp.ba.user.ba.sticker_scanning.async;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 10/22/2018.
 */

public class OutscanB2hCustomerReportAsync extends AsyncTask<Void, Void, ArrayList<ArrayList<NameValueModel>>> {
    private String TAG = "B2hReportAsync";
    private String IS_SUCCESS = "";
    private String ERROR_MSG = "";
    Exception error = null;
    private WeakReference<Activity> ref;
    private DelegateStringResponse response;
    private ProgressDialog pd;
    private String NAMESPACE = Util.NameSpace();
    private String URL = Util.outscanTestUrl();
    private String METHOD = MethodsConstants.METHOD_OUTSCAN_B2H_CUST_STCIKER_REPORT;
    private String imeiNo, simNo, baBranch, baCode, userType, version, lorryNo, scanDate;

    public OutscanB2hCustomerReportAsync(Activity activity, DelegateStringResponse response,
                                 String imeiNo, String simNo, String baBranch, String baCode,
                                 String userType, String version, String lorryNo, String scanDate) {
        this.ref = new WeakReference<>(activity);
        this.response = response;
        this.imeiNo = imeiNo;
        this.simNo = simNo;
        this.baBranch = baBranch;
        this.baCode = baCode;
        this.userType = userType;
        this.version = version;
        this.lorryNo = lorryNo;
        this.scanDate = scanDate;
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
    protected ArrayList<ArrayList<NameValueModel>> doInBackground(Void... voids) {
        CRMSoapCall soapCall = new CRMSoapCall();
        HashMap<String, String> params = new HashMap<>();
        params.put("imei_no", imeiNo);
        params.put("sim_no", simNo);
        params.put("ba_branch_code", baBranch);
        params.put("ba_code", baCode);
        params.put("user_type", userType);
        params.put("version", version);
        params.put("lorry_no", lorryNo);
        params.put("scan_dt", scanDate);


        CRMSoapCall request = new CRMSoapCall();
        String responseStr = request.SoapCallingSTR(URL, METHOD, NAMESPACE, params);

        String tcsDetailArr = null;
        int tcsColumnCount = 0;
        try {
            JSONObject respObj = new JSONObject(responseStr);
            IS_SUCCESS = respObj.getString("FLAG");
            tcsDetailArr = respObj.getString("ARRAY1");
            tcsColumnCount = respObj.getInt("ARRAY1_COLUMN_COUNT");
        } catch (JSONException e) {
            e.printStackTrace();
            error = e;
        }

        return parseResultList(tcsDetailArr, tcsColumnCount);
    }

    @Override
    protected void onPostExecute(ArrayList<ArrayList<NameValueModel>> s) {
        if (ref.get().isFinishing()) {
            return;
        }
        if (pd != null)
            pd.dismiss();

        Context context = ref.get();
        if (s != null) {
            try {
                if (error == null) {
                    if (!IS_SUCCESS.equals("SUCCESS")) {
                        Toast.makeText(context, ERROR_MSG, Toast.LENGTH_SHORT).show();
                    } else {
                        //Log.d(TAG, "onPostExecute:======> " + s.toString());
                        response.apiDynamicResponse(s);
                    }
                } else {
                    String msg = context.getResources().getString(R.string.alert_someting_wrong);
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            String msg = ref.get().getResources().getString(R.string.alert_msg_server_error);
            Toast.makeText(ref.get(), msg, Toast.LENGTH_SHORT).show();
        }
    }

    private ArrayList<ArrayList<NameValueModel>> parseResultList(String resultJsonArray, int columnsCount) {
        ArrayList<ArrayList<NameValueModel>> resultList = new ArrayList<>();

        if (resultJsonArray == null) {
            return null;
        }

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
//                    if (i+1 == len) {
//                        break;
//                    }

                    JSONObject resultObj = resultArr.getJSONObject(i);

                    String key = resultObj.getString("NAME");
                    String val = resultObj.getString("VALUE");
                    NameValueModel model = new NameValueModel(key, val);
                    messageContents.add(model);

//                    count++;
                }

//                i = count;
                resultList.add(messageContents);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return resultList;
    }
}
