package com.tciexp.ba.user.ba.datasync_async;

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

public class IntlCountriesAsync extends AsyncTask<Void, String, String> {
    private static final String TAG = "IntlCountriesAsync";
    private String method = MethodsConstants.METHOD_GET_ALL_COUNTRY_INTL;
    private WeakReference<Context> ref;
    private Throwable throwable = null;
    private ProgressDialog pd;

    public IntlCountriesAsync(Context context) {
        ref = new WeakReference<Context>(context);
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();

        pd = Util.showProgressDialog(ref.get());
    }

    @Override
    protected String doInBackground(Void... voids) {
        String response = null;
        try {
            String url = Util.TestURL(ref.get());
            String nameSpace = Util.NameSpace();
            HashMap<String, String> inputParams = new HashMap<>();
            CRMSoapCall crmSoapCall = new CRMSoapCall();
            response = crmSoapCall.SoapCallingSTR(url, method, nameSpace, inputParams);
           // Log.d(TAG, "doInBackground: =============> " + response);
            parseJsonResponse(response);
        } catch (Exception e) {
            e.printStackTrace();
            throwable = e.getCause();
        }
        return response;
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        Context context = ref.get();

        if (((Activity) context).isFinishing())
            return;

        if (pd != null)
            pd.dismiss();

        if (throwable != null && context != null)
            Toast.makeText(context, throwable.getMessage(), Toast.LENGTH_SHORT).show();

        if (result == null && context != null)
            Toast.makeText(context, "No response from server..Not Synced", Toast.LENGTH_SHORT).show();
    }

    private void parseJsonResponse(String response) {
        try {
            DBHandler_Delivery db = new DBHandler_Delivery(ref.get());
            JSONArray jArr = new JSONArray(response);
            for (int i = 0; i < jArr.length(); i++) {
                JSONObject jObj = jArr.getJSONObject(i);
                db.insertIntlCountries(jObj.getString("NAME"), jObj.getString("CODE"));
            }
            db = null;
        } catch (JSONException e) {
            Log.d(TAG, "parseJsonResponse: =========> " + e.getMessage());
            //Toast.makeText(ref.get(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
