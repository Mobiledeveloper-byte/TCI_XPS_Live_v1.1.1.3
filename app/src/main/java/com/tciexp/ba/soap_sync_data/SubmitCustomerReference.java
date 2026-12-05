package com.tciexp.ba.soap_sync_data;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.util.Log;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.HashMap;

public class SubmitCustomerReference extends AsyncTask<Void, Void, String> {
    final String NAMESPACE = "http://tempuri.org/";
    final String METHOD = MethodsConstants.METHOD_New_Customer_Reference;
    public Context context;
    private String status;
    private ProgressDialog pDialog;

    private String custName,ContactPers,emailID,ContactNum,MonthExpBuss,SrvProvider;

    public SubmitCustomerReference(Context context, String custName, String ContactPers,String ContactNum,String emailID, String MonthExpBuss, String SrvProvider) {
        this.context = context;
        this.custName = custName;
        this.ContactPers = ContactPers;
        this.ContactNum = ContactNum;
        this.emailID = emailID;
        this.MonthExpBuss = MonthExpBuss;
        this.SrvProvider = SrvProvider;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        pDialog = new ProgressDialog(context);
        pDialog.setMessage("Please wait...");
        pDialog.setCancelable(false);
        pDialog.show();
    }
    @Override
    protected String doInBackground(Void... voids) {


        try {
            SoapObject soapObject = new SoapObject(NAMESPACE, METHOD);
            SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            // Add properties to the soapObject
            soapObject.addProperty("imei_no",  Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
            soapObject.addProperty("BRN_CODE", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
            soapObject.addProperty("BA_CODE", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));
            soapObject.addProperty("cust_name",custName);
            soapObject.addProperty("contact_Person",ContactPers);
            soapObject.addProperty("contact_Number",ContactNum);
            soapObject.addProperty("mail_id",emailID);
            soapObject.addProperty("exp_busines_monthly",MonthExpBuss );
            soapObject.addProperty("current_ser_provider",SrvProvider);
            // ... (add your soapObject.addProperty calls)
            Log.d("CRETED DEV PARA",soapObject.toString());
            envelope.dotNet = true;
            envelope.setAddAdornments(false);
            envelope.setOutputSoapObject(soapObject);
//            Log.d("mysoap", envelope.bodyOut.toString());
            HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
            httpTransport.call(NAMESPACE + METHOD, envelope);

            if (envelope.bodyIn instanceof SoapObject) {
                SoapObject result = (SoapObject) envelope.bodyIn;
                Log.d("myresult", result.toString());
                status = result.getProperty(0).toString();
            } else {
                status = "No valid response received.";
            }
        } catch (IOException e) {
            e.printStackTrace();
            status = "IOException: " + e.getMessage();
            Log.d("myexception1",status.toString());
        } catch (XmlPullParserException e) {
            e.printStackTrace();
            status = "XmlPullParserException: " + e.getMessage();
            Log.d("myexception2",status.toString());

        } catch (Exception e) {
            e.printStackTrace();
            status = "Exception: " + e.getMessage();
            Log.d("myexception3",status.toString());

        }

        return status;
    }

    @Override
    protected void onPostExecute(String s) {
        super.onPostExecute(s);
        pDialog.dismiss();
        try {
            // Parse the JSON response to check if the operation was successful
            JSONObject responseJson = new JSONObject(s);
            String successValue = responseJson.optString("SUCCESS");

            if ("TRUE".equalsIgnoreCase(successValue)) {
                // Show a success dialog
                showSuccessDialog();
            } else {
                // Show an error dialo
            }
        } catch (JSONException e) {
            e.printStackTrace();
            // Handle JSON parsing errors or any other exceptions
        }
    }

    private void displayAlertDialog(String status) {
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
        alertDialogBuilder.setTitle("Result");
        Log.d("Mystatus",status.toString());
        alertDialogBuilder.setMessage(status)
                .setCancelable(false)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.dismiss();
                    }
                });

        AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show();
    }

    private void showSuccessDialog() {
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
        alertDialogBuilder.setTitle("Success");
        alertDialogBuilder
                .setMessage("Data submitted successfully!")
                .setCancelable(false)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.dismiss();
                    }
                });

        AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show();
    }
}
