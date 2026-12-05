package com.tciexp.ba.user.ba.pickup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.TextView;

import com.tciexp.ba.R;
import com.tciexp.ba.adapter.SubBoxAdapter;
import com.tciexp.ba.adapter.SubCneeAdapter;
import com.tciexp.ba.adapter.SubDwbAdapter;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.model.BoxData;
import com.tciexp.ba.model.CneeData;
import com.tciexp.ba.model.DwbData;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.util.ArrayList;
import java.util.List;

public class ShowPendingSticker extends AppCompatActivity {
    private TextView dwbNoTextView;
    String selectedDate, dwbNo,CustCode;
    private RecyclerView recyclView1, recyclView2, recyclView3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_pending_sticker);

        recyclView1= findViewById(R.id.recy_1);
        recyclView2= findViewById(R.id.recy_2);
        recyclView3= findViewById(R.id.recy_3);

        // Retrieve dwbNo from the intent
        Intent intent = getIntent();
        selectedDate = intent.getStringExtra("SELECTED_DATE");
        dwbNo = intent.getStringExtra("DWB_NO");
        CustCode = intent.getStringExtra("CustCode");

        new PendingBoxDetail(ShowPendingSticker.this,CustCode,selectedDate,dwbNo).execute();


    }

    public static class PendingBoxDetail extends AsyncTask<String, Void, String> {

        private final String NAMESPACE = "http://tempuri.org/";
        private final String METHOD = MethodsConstants.METHOD_PENDING_BOX_DETAIL; // Replace with actual method name
        private final Context context;
        private final String custCode,bookingDate,dwbNo;

        public PendingBoxDetail(Context context, String custCode, String bookingDate, String dwbNo) {
            this.context = context;
            this.custCode = custCode;
            this.bookingDate = bookingDate;
            this.dwbNo = dwbNo;
        }

        @Override
        protected String doInBackground(String... strings) {

            String resultValue = "";
            try {
                // Prepare SOAP envelope
                SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                // Add the date parameter to the request
                request.addProperty("BRANCH_CODE", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
                request.addProperty("CUST_CODE", custCode);
                request.addProperty("DWB_BOOKING_DATE", bookingDate);
                request.addProperty("DWB_NO", dwbNo);

                envelope.dotNet = true;
                envelope.setOutputSoapObject(request);

                // Initialize HTTP transport
                HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
                httpTransport.debug = true;

                // Call the SOAP web service
                httpTransport.call(NAMESPACE + METHOD, envelope);

                // Process the response
                SoapObject result = (SoapObject) envelope.bodyIn;
                if (result instanceof SoapObject) {
                    resultValue = result.getProperty(0).toString(); // Extract the result value
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            return resultValue;
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            List<DwbData> dwbDataList = new ArrayList<>();
            List<CneeData> cneeDataList = new ArrayList<>();
            List<BoxData> boxDataList = new ArrayList<>();

            try {
                JSONArray jsonArray = new JSONArray(result);

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject item = jsonArray.getJSONObject(i);
                    String dwbNo = item.getString("DWB_NO");
                    String cneeName = item.getString("CNEE_NAME");
                    String boxSticker = item.getString("BOX_STICKER");

                    dwbDataList.add(new DwbData(dwbNo));
                    cneeDataList.add(new CneeData(cneeName));
                    boxDataList.add(new BoxData(boxSticker));
                }

                // Set adapters
                ShowPendingSticker activity = (ShowPendingSticker) context;
                activity.setAdapters(dwbDataList, cneeDataList, boxDataList);

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

    }

    private void setAdapters(List<DwbData> dwbDataList, List<CneeData> cneeDataList, List<BoxData> boxDataList) {
        SubDwbAdapter dwbAdapter = new SubDwbAdapter(dwbDataList);
        recyclView1.setLayoutManager(new LinearLayoutManager(this));
        recyclView1.setAdapter(dwbAdapter);

        SubCneeAdapter cneeAdapter = new SubCneeAdapter(cneeDataList);
        recyclView2.setLayoutManager(new LinearLayoutManager(this));
        recyclView2.setAdapter(cneeAdapter);

        SubBoxAdapter boxAdapter = new SubBoxAdapter(boxDataList);
        recyclView3.setLayoutManager(new LinearLayoutManager(this));
        recyclView3.setAdapter(boxAdapter);
    }

}