package com.tciexp.ba.user.commons;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONObject;

import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 7/13/2017.
 */

public class TciExpressConsignmentTracking extends Activity implements View.OnClickListener{
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    String URL = Util.LiveUrl();
    String NAMESPACE = "http://tempuri.org/";
    String METHOD = "Docket_Enquiry", strConsignmentNo;
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    EditText editConsignment;
    Button btnTrack;
    public static String CNS_NO = "CNS_NO";
    public static String CNS_DATE = "CNS_DATE";
    public static String ORIGIN = "ORIGIN";
    public static String DESTINATION = "DESTINATION";
    public static String STATUS = "STATUS";
    public static String ORIGIN_EMAIL_ID = "EMAIL";
    public static String DESTINATION_EMAIL_ID = "DESTINATION_EMAIL";
    public static String TOLL_FREE_NUMBER = "TOLL_FREE_NO";
    public static String TRACK_URL = "ENQUIRY_LINK";
    public static String EXPECT_DLY_DT = "EXPECT_DLY_DT";
    public static String MESSAGE_CHK = "MESSAGE_CHK";
    public static String MESSAGE_DISPLAY = "MESSAGE_DISPLAY";
    public static String DLY_FLAG = "DLY_FLAG";
    public static String POD_FLAG = "POD_FLAG";
    public static String POD_LINK = "POD_LINK";


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tci_express_consignment_tracking);

        Util.setActionBar(TciExpressConsignmentTracking.this);

        btnTrack = (Button) findViewById(R.id.btn_consignment_track);
        btnTrack.setOnClickListener(this);
        editConsignment = (EditText) findViewById(R.id.edit_consignment_number);
    }

    @Override
    public void onClick(View v) {
        if (v == btnTrack) {

            strConsignmentNo = editConsignment.getText().toString();
            if (strConsignmentNo.length() == 9 || strConsignmentNo.length() == 12 || strConsignmentNo.length() == 10) {
                if (Util.isNetworkAvailable(this)) {
                    new GetConsignmentDetails().execute();
                } else {
                    String msg = getResources().getString(R.string.check_internet_connection);
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                }
            } else {
                editConsignment.setError("Invalid Consignment Number");
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    class GetConsignmentDetails extends AsyncTask<Void, Void, Void> {
        String strResponse;
        ProgressDialog progressDialog;
        String strCnsNo, strCnsDate, strOrigin, strDestination, strStatus, strOriginEmail,
                strDestinationEmail, strTollFree, strTrackUrl, strExpected, strMessageCheck,
                strMessageDisplay, strDlyStatus, strPodStatus, strPodLink;

        @Override
        protected void onPreExecute() {

            progressDialog = new ProgressDialog(TciExpressConsignmentTracking.this);
            progressDialog.setMessage("Tracking your Consignment no:" + strConsignmentNo);
            progressDialog.setCancelable(false);
            progressDialog.show();
            super.onPreExecute();
        }

        @Override
        protected Void doInBackground(Void... params) {
            try {
                HashMap<String, String> map = new HashMap<String, String>();
                try {
                    map.put("dwb_no", editConsignment.getText().toString());
                } catch (Exception e1) {
                    // TODO Auto-generated catch block
                    e1.printStackTrace();
                }
                Log.d("Map", map.toString());
                CRMSoapCall call = new CRMSoapCall();
                try {
                    strResponse = call.SoapCallingSTR(Util.LiveUrl(), "Docket_Enquiry", Util.NameSpace(), map);
                    // Soa newResponse=(SoapObject)response.getProperty(0);
                    JSONObject jsonObject = new JSONObject(strResponse.toString());

                    strCnsNo = jsonObject.getString(CNS_NO);
                    strCnsDate = jsonObject.getString(CNS_DATE);
                    strOrigin = jsonObject.getString(ORIGIN);
                    strDestination = jsonObject.getString(DESTINATION);
                    strStatus = jsonObject.getString(STATUS);
                    strOriginEmail = jsonObject.getString(ORIGIN_EMAIL_ID).toLowerCase();
                    //  strDestinationEmail=jsonObject.getString(DESTINATION_EMAIL_ID).toLowerCase();
                    strTollFree = jsonObject.getString(TOLL_FREE_NUMBER);
                    strTrackUrl = jsonObject.getString(TRACK_URL);
                    strExpected = jsonObject.getString(EXPECT_DLY_DT);
                    strMessageCheck = jsonObject.getString(MESSAGE_CHK);
                    strMessageDisplay = jsonObject.getString(MESSAGE_DISPLAY);
                    strDlyStatus = jsonObject.getString(DLY_FLAG);
                    strPodStatus = jsonObject.getString(POD_FLAG);
                    strPodLink = jsonObject.getString(POD_LINK);

                    //  Log.d("Count from class",newResponse.getProperty("CNS_DATE")+"");

                } catch (Exception e) {
                    e.printStackTrace();

                    Log.d("Tracking Details", ": " + strResponse);
                }
            } catch (Exception e) {
                e.getMessage();
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            progressDialog.dismiss();
            try {
                if (strMessageCheck.equalsIgnoreCase("Ok")) {
                    Intent intent = new Intent(TciExpressConsignmentTracking.this, TciExpressConsignmentTrackingDetails.class);
                    intent.putExtra(CNS_NO, strCnsNo);
                    intent.putExtra(CNS_DATE, strCnsDate);
                    intent.putExtra(ORIGIN, strOrigin);
                    intent.putExtra(DESTINATION, strDestination);
                    intent.putExtra(STATUS, strStatus);
                    intent.putExtra(ORIGIN_EMAIL_ID, strOriginEmail);
                    intent.putExtra(DESTINATION_EMAIL_ID, strDestinationEmail);
                    intent.putExtra(TOLL_FREE_NUMBER, strTollFree);
                    intent.putExtra(TRACK_URL, strTrackUrl);
                    intent.putExtra(EXPECT_DLY_DT, strExpected);
                    intent.putExtra(DLY_FLAG, strDlyStatus);
                    intent.putExtra(POD_FLAG, strPodStatus);
                    intent.putExtra(POD_LINK, strPodLink);
                    startActivityForResult(intent, 0);
                } else {
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(TciExpressConsignmentTracking.this);
                    alertDialogBuilder.setMessage(strMessageDisplay).setCancelable(false).setNegativeButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                        }
                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();
                }


            } catch (Exception e) {
                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(TciExpressConsignmentTracking.this);
                alertDialogBuilder.setMessage("Some error occur,Try Again.. Or check your internet connection").setCancelable(false).setNegativeButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                    }
                });
                AlertDialog alertDialog = alertDialogBuilder.create();
                // show it
                alertDialog.show();
            }

            super.onPostExecute(aVoid);
        }
    }

    @Override
    public void onBackPressed() {
        finish();
        super.onBackPressed();
    }
}
