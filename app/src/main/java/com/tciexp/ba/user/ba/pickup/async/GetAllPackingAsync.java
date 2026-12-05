package com.tciexp.ba.user.ba.pickup.async;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.HashMap;

public class GetAllPackingAsync extends AsyncTask<Void, Void, String> {
    private static final String TAG = "GetAllPackingAsync";
    private static final String METHOD = MethodsConstants.METHOD_GET_ALL_PACKINGS;
    private WeakReference<Context> ref;
//    private DelegateStringOnlyResponse response;
    private ProgressDialog pd;
    private Throwable throwable = null;


    public GetAllPackingAsync(Context context) {
//        this.response = response;
        ref = new WeakReference<Context>(context);
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        pd = Util.showProgressDialog(ref.get());
    }

    @Override
    protected String doInBackground(Void... voids) {
        String url = Util.TestURL(ref.get());
        String nameSpace = Util.NameSpace();
        HashMap<String, String> inputParams = new HashMap<>();
        CRMSoapCall crmSoapCall = new CRMSoapCall();
        String result = crmSoapCall.SoapCallingSTR(url, METHOD, nameSpace, inputParams);
        //Log.d(TAG, "doInBackground: =============> " + result);
        parseJsonResponse(result);
        return result;
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        Context context = ref.get();

        if (context == null) return;

        if (((Activity) context).isFinishing())
            return;

        if (pd != null)
            pd.dismiss();

        if (throwable != null)
            Toast.makeText(context, throwable.getMessage(), Toast.LENGTH_SHORT).show();

        if (result == null)
            Toast.makeText(context, "No response from server..Not Synced", Toast.LENGTH_SHORT).show();
    }

    private void parseJsonResponse(String response) {
        try {
            DBHandler_Delivery db = new DBHandler_Delivery(ref.get());
            JSONArray jArr = new JSONArray(response);
            for (int i = 0; i < jArr.length(); i++) {
                JSONObject jObj = jArr.getJSONObject(i);
                db.insertPacking(jObj.getString("NAME"));
            }
            db = null;
        } catch (JSONException e) {
            Log.d(TAG, "parseJsonResponse: =========> " + e.getMessage());
            throwable = e;
//            Toast.makeText(ref.get(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
