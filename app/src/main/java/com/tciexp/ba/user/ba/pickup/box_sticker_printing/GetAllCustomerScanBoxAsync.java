package com.tciexp.ba.user.ba.pickup.box_sticker_printing;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.widget.Toast;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.user.ba.pickup.box_sticker_printing.model.CustomerModel;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateArrayListResponse;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;

public class GetAllCustomerScanBoxAsync extends AsyncTask<Void, Void, String> {

    private static final String TAG = "StickerPrintBoxAsync";
    private ProgressDialog progressDialog;
    private String imeiNo, simNo, bkgBrn, baCode;
    private WeakReference<Activity> ref;
    private DelegateArrayListResponse delegate;

    public GetAllCustomerScanBoxAsync(String imeiNo, String simNo, String bkgBrn,
                                      String baCode, Activity activity, DelegateArrayListResponse delegate) {
        this.imeiNo = imeiNo;
        this.simNo = simNo;
        this.bkgBrn = bkgBrn;
        this.baCode = baCode;
        this.ref = new WeakReference<Activity>(activity);
        this.delegate = delegate;
    }

    @Override
    protected void onPreExecute() {
        progressDialog = new ProgressDialog(ref.get());
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Please wait");
        progressDialog.show();
    }

    @Override
    protected String doInBackground(Void... params) {
        String response = null;
        try {
            String url = Util.TestURL(ref.get());
            String method = MethodsConstants.METHOD_GET_ALL_CUSTOMERS_SCAN_BOX;
            String nameSpace = Util.NameSpace();
            HashMap<String, String> inputParams = new HashMap<>();
            inputParams.put("imei_no", imeiNo);
            inputParams.put("sim_no", simNo);
            inputParams.put("ba_Code", baCode);
            inputParams.put("branch_code", bkgBrn);

            CRMSoapCall crmSoapCall = new CRMSoapCall();
            response = crmSoapCall.SoapCallingSTR(url, method, nameSpace, inputParams);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return response;
    }

    @Override
    protected void onPostExecute(String response) {
        super.onPostExecute(response);
        progressDialog.dismiss();
        try {
            if (response != null) {
                ArrayList<CustomerModel> custList = new ArrayList<>();

                JSONArray jArr = new JSONArray(response);
                String errorResp = jArr.getJSONObject(0).getString("FLAG");

                if (errorResp.equals("OK")) {
                    for (int i = 0; i < jArr.length(); i++) {
                        CustomerModel model = new CustomerModel();

                        JSONObject jObj = jArr.getJSONObject(i);
                        model.setCustCode(jObj.getString("CUST_CODE"));
                        model.setCustName(jObj.getString("CUST_NAME"));

                        custList.add(model);
                    }
                    delegate.onApiResult(custList);
                } else {
                    String msg = jArr.getJSONObject(0).getString("MESSAGE");
                    Util.showAlertMessage(ref.get(), "ALERT!", "" + msg, 0);
                }
            } else {
                Toast.makeText(ref.get(), "No response from server", Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException json) {
            json.printStackTrace();
            Toast.makeText(ref.get(), "Json Exception", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(ref.get(), "An error occured", Toast.LENGTH_SHORT).show();
        }
    }
}
