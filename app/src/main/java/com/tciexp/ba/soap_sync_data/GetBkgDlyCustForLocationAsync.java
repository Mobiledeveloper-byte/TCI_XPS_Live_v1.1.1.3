package com.tciexp.ba.soap_sync_data;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.tab.pager.DBHandler_Cl;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.nio.channels.AsynchronousCloseException;
import java.util.ArrayList;


public class GetBkgDlyCustForLocationAsync extends AsyncTask<String, String, String> {
    private static final String TAG = "AllCustSearchActivity";
    final String NAMESPACE = "http://tempuri.org/";
    final String METHOD = MethodsConstants.METHOD_GetCustomerForLocation;
    Context context;
    private StringResponseAsync delegate;

    String Responce, branchCode,loginBranch,msg;
    public ArrayList<String> values;
    public ProgressDialog dialog;
    private String url,user_type;
    public static DBHandler_Cl dbhandle;

    public GetBkgDlyCustForLocationAsync(Context context, String searchBrn, StringResponseAsync delegate) {
        this.context = context;
        this.delegate = delegate;
        url = Util.TestURL(context);
        loginBranch = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, "");
        user_type = Util.getStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, "");
        branchCode = searchBrn;
        dbhandle = new DBHandler_Cl(context);
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        // dialog = new ProgressDialog(context);
        dialog = new ProgressDialog(context);
        dialog.setMessage("Please wait.. Get your customer.");
        dialog.setCancelable(false);
        dialog.show();
    }


    @Override
    protected String doInBackground(String... strings) {
        try {
            SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                    SoapEnvelope.VER11);
            SoapObject request = new SoapObject(NAMESPACE, METHOD);
            envelop.dotNet = true;
            envelop.setOutputSoapObject(request); // prepare request
            envelop.bodyOut = request;

            PropertyInfo pi = new PropertyInfo();
            pi.setName("search_brn");
            pi.setValue(branchCode);
            pi.setType(String.class);
            request.addProperty(pi);

            PropertyInfo pi1 = new PropertyInfo();
            pi1.setName("employee_brn");
            pi1.setValue(loginBranch);
            pi1.setType(String.class);
            request.addProperty(pi1);

            pi1 = new PropertyInfo();
            pi1.setName("user_type");
            pi1.setValue(user_type);
            pi1.setType(String.class);
            request.addProperty(pi1);

            envelop.dotNet = true;

            envelop.setOutputSoapObject(request);
             Log.d(TAG, "request: ========> " + request.toString());
            HttpTransportSE httpTransport = new HttpTransportSE(url);
            httpTransport.debug = true;

            try {
                httpTransport.call(NAMESPACE + METHOD, envelop);
                SoapObject result = (SoapObject) envelop.bodyIn;

                Responce = result.getProperty(0).toString();
                dbhandle.deleteAllCustCode("L");
                JSONArray jsonArray = new JSONArray(Responce);
                Log.d(TAG, "doInBackground: ========> " + jsonArray);
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    //custcodelist.add(jsonObject.getString(CUST_CODE));
                    String cust_code = jsonObject.getString("CUST_CODE");
                    if(!cust_code.equals("null") ){
                        //new change
                        dbhandle.addCustCode(jsonObject.getString("CUST_CODE"), "", "", jsonObject.getString("CUST_NAME"),"","","","L",jsonObject.getString("CUST_ADDRESS"),
                                "","","","","","","","","","");
                        msg = jsonObject.getString("MESSAGE");
                    }else {
                        msg = jsonObject.getString("MESSAGE");
                    }
                }
            } catch (AsynchronousCloseException e) {
                e.getMessage();
                Log.d(TAG, "Exception: ===> " +  e.getMessage());
            }
        } catch (Exception e) {
            e.getMessage();
            e.printStackTrace();
        }
        return msg;
    }
    @Override
    protected void onPostExecute(String s) {
        super.onPostExecute(s);
        if (dialog != null && dialog.isShowing())
            dialog.dismiss();

        delegate.onApiResult(s);
    }
}
