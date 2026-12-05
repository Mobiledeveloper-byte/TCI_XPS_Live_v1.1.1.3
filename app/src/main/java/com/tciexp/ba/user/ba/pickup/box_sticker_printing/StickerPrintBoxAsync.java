package com.tciexp.ba.user.ba.pickup.box_sticker_printing;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;

public class StickerPrintBoxAsync extends AsyncTask<Void, Void, String> {
    private static final String TAG = "StickerPrintBoxAsync";
    private ProgressDialog progressDialog;
    private String jsonStickerPkts, imeiNo, simNo, bkgBrn, baCode, custCode, reprint;
    private WeakReference<Activity> ref;

    public StickerPrintBoxAsync(String imeiNo, String simNo, String bkgBrn, String baCode,
                                String custCode, String jsonStickerPkts, String reprint,
                                Activity activity) {
        this.jsonStickerPkts = jsonStickerPkts;
        this.imeiNo = imeiNo;
        this.simNo = simNo;
        this.bkgBrn = bkgBrn;
        this.baCode = baCode;
        this.custCode = custCode;
        this.reprint = reprint;
        this.ref = new WeakReference<Activity>(activity);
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
            String method = MethodsConstants.METHOD_STICKER_PRINT_BOX_SCAN;
            String nameSpace = Util.NameSpace();
            HashMap<String, String> inputParams = new HashMap<>();
            inputParams.put("imei_no", imeiNo);
            inputParams.put("sim_no", simNo);
            inputParams.put("bkg_brn", bkgBrn);
            inputParams.put("ba_code", baCode);
            inputParams.put("customer_code", custCode);
            inputParams.put("reprint", reprint);

            // This is json object Format
            // [{"box_no":"5000064090","pkgs":"1/2"},{"box_no":"5000064012","pkgs":"2/2"}]

            inputParams.put("json_box_no", jsonStickerPkts);

            CRMSoapCall crmSoapCall = new CRMSoapCall();
            response = crmSoapCall.SoapCallingSTR(url, method, nameSpace, inputParams);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return response;
    }

    @Override
    protected void onPostExecute(String response) {
        progressDialog.dismiss();
        try {
            if (response != null) {
                Log.d(TAG, "onPostExecute: " + response);
                ArrayList<String> printLangList = new ArrayList<>();
                ArrayList<String> alreadyPrintedStickers = new ArrayList<>();
                String error = null;

                JSONArray respArray = new JSONArray(response);
                for (int i = 0; i < respArray.length(); i++) {
                    String msg = respArray.getJSONObject(i).getString("MESSAGE");
                    JSONObject jObj = respArray.getJSONObject(i);

                    if (msg.toUpperCase().equals("OK")) {
                        String printerLang = jObj.getString("CPCL_PRINT");
                        printLangList.add(printerLang);
                    } else if (msg.toUpperCase().equals("NOTOK")) {
                        String stickerNo = jObj.getString("CPCL_PRINT");
                        alreadyPrintedStickers.add(stickerNo);
                    } else {
                        error = jObj.getString("CPCL_PRINT");
                    }
                }

                if (!printLangList.isEmpty()) {
                    startPrintingService(printLangList);
                }
                if (!alreadyPrintedStickers.isEmpty()) {
                    String msg = "Stickers already printed : ";
                    Util.showAlertMessage(ref.get(), "Alert!", msg + alreadyPrintedStickers.toString(), 0);
                }
                if (error != null) {
                    String msg = "No Sticker available to print";
                    Util.showAlertMessage(ref.get(), "", msg, 0);
                }

                // UPDATE print status of Stickers according to response message
//                    updateResponseStatusOfStickers(respArray);

            } else {
                Toast.makeText(ref.get(), "No response from server", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(ref.get(), "An error occured", Toast.LENGTH_SHORT).show();
        }
    }

    private void startPrintingService(ArrayList<String> printLangList) {
        for (String printerLang : printLangList) {
            if (!printerLang.isEmpty()) {
                String printFormat = printerLang.replaceAll("n\\s+", "");
                String printThis = printFormat + "\r\n";
                Log.d(TAG, "onPageFinished: LANG==> " + printerLang);
                int noOfCopies = 1;


//               NOTE:: pRINTING SERVICE IS DISABLED TEMPORARILY

//                new BluetoothPrintingService(ref.get(), mHandler, mmSocket, printThis.getBytes(), noOfCopies);
            } else {
                Toast.makeText(ref.get(), "No printer language found!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
