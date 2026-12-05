package com.tciexp.ba.user.ba.pickup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.adapter.CneeAdapter;
import com.tciexp.ba.adapter.DwbAdapter;
import com.tciexp.ba.adapter.PendingAdapter;
import com.tciexp.ba.adapter.ScannedAdapter;
import com.tciexp.ba.adapter.StickerAdapter;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.model.FreightData;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CalculateFreightPickup extends AppCompatActivity implements PendingAdapter.OnItemClickListener {

    private RecyclerView recyclerView1, recyclerView2, recyclerView3, recyclerView4, recyclerView5;
    private TextView dateTextView;
    private Button fetchButton;
    private EditText Cust;
    private String selectedDate;
    private List<FreightData> dataList;
    private Handler scrollHandler = new Handler(Looper.getMainLooper());
    private int lastVisiblePosition = -1;
    private int lastScrollOffset = 0;
    private boolean isSyncingScroll = false;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculate_freight_pickup);

        recyclerView1 = findViewById(R.id.recyclerView);
        recyclerView2 = findViewById(R.id.recyclerView2);
        recyclerView3 = findViewById(R.id.recyclerView3);
        recyclerView4 = findViewById(R.id.recyclerView4);
        recyclerView5 = findViewById(R.id.recyclerView5);
        dateTextView = findViewById(R.id.dateTextView);
        fetchButton = findViewById(R.id.fetchButton);
        Cust = findViewById(R.id.custCode);

        selectedDate = null;

        fetchButton.setOnClickListener(v -> {
            String custCode = Cust.getText().toString();
            if (selectedDate != null) {
                new FetchData(CalculateFreightPickup.this, result -> {
                    List<FreightData> freightDataList = parseData(result);
                    updateData(freightDataList);
                }, Cust.getText().toString()).execute(selectedDate);
            }
        });

        // Set click listener for the DatePicker
        dateTextView.setOnClickListener(v -> showDatePicker());

        setupScrollSync();
    }


    private void setupScrollSync() {
        RecyclerView.OnScrollListener syncScrollListener = new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                if (!isSyncingScroll) {
                    LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                    int currentPosition = layoutManager.findFirstVisibleItemPosition();
                    int currentOffset = getVerticalScrollOffset(recyclerView);

                    if (currentPosition != lastVisiblePosition || currentOffset != lastScrollOffset) {
                        synchronizeScrollPosition(currentPosition, currentOffset);
                        lastVisiblePosition = currentPosition;
                        lastScrollOffset = currentOffset;
                    }
                }
            }
        };

        recyclerView1.addOnScrollListener(syncScrollListener);
        recyclerView2.addOnScrollListener(syncScrollListener);
        recyclerView3.addOnScrollListener(syncScrollListener);
        recyclerView4.addOnScrollListener(syncScrollListener);
        recyclerView5.addOnScrollListener(syncScrollListener);
    }

    private void synchronizeScrollPosition(int position, int offset) {
        isSyncingScroll = true;
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(() -> {
            syncRecyclerViewScroll(recyclerView1, position, offset);
            syncRecyclerViewScroll(recyclerView2, position, offset);
            syncRecyclerViewScroll(recyclerView3, position, offset);
            syncRecyclerViewScroll(recyclerView4, position, offset);
            syncRecyclerViewScroll(recyclerView5, position, offset);
            isSyncingScroll = false;
        }, 50); // Delay to ensure smooth synchronization
    }

    private void syncRecyclerViewScroll(RecyclerView recyclerView, int position, int offset) {
        LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
        layoutManager.scrollToPositionWithOffset(position, offset);
    }

    private int getVerticalScrollOffset(RecyclerView recyclerView) {
        View firstVisibleChild = recyclerView.getChildAt(0);
        if (firstVisibleChild != null) {
            return recyclerView.getLayoutManager().getDecoratedTop(firstVisibleChild) - recyclerView.getPaddingTop();
        }
        return 0;
    }


    private void updateData(List<FreightData> dataList) {
        this.dataList = dataList;

        DwbAdapter dwbAdapter = new DwbAdapter(dataList);
        recyclerView1.setLayoutManager(new LinearLayoutManager(this));
        recyclerView1.setAdapter(dwbAdapter);

        CneeAdapter cneeAdapter = new CneeAdapter(dataList);
        recyclerView2.setLayoutManager(new LinearLayoutManager(this));
        recyclerView2.setAdapter(cneeAdapter);

        StickerAdapter stickerAdapter = new StickerAdapter(dataList);
        recyclerView3.setLayoutManager(new LinearLayoutManager(this));
        recyclerView3.setAdapter(stickerAdapter);

        ScannedAdapter scannedAdapter = new ScannedAdapter(dataList);
        recyclerView4.setLayoutManager(new LinearLayoutManager(this));
        recyclerView4.setAdapter(scannedAdapter);

        PendingAdapter pendingAdapter = new PendingAdapter(dataList, this, selectedDate);
        recyclerView5.setLayoutManager(new LinearLayoutManager(this));
        recyclerView5.setAdapter(pendingAdapter);

    }


    @Override
    public void onItemClick(String dwbNo, String date) {
        Log.d("CalculateFreightPickup", "Item clicked: " + dwbNo + " with date: " + date);
        Intent intent = new Intent(this, ShowPendingSticker.class);
        intent.putExtra("SELECTED_DATE", date);
        intent.putExtra("DWB_NO", dwbNo);
        intent.putExtra("CustCode", Cust.getText().toString());
        startActivity(intent);
        Toast.makeText(this, "Clicked: " + dwbNo, Toast.LENGTH_SHORT).show();
    }

    private List<FreightData> parseData(String result) {
        List<FreightData> dataList = new ArrayList<>();
        try {
            JSONObject jsonObject = new JSONObject(result);
            JSONArray jsonArray = jsonObject.getJSONArray("Customers");

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject item = jsonArray.getJSONObject(i);
                String dwbNo = item.getString("DWB_NO");
                String cneeName = item.getString("CNEE_NAME");
                String sticker = item.getString("STICKER");
                String scanned = item.getString("SCANNED");
                String pending = item.getString("PENDING");
                dataList.add(new FreightData(dwbNo, cneeName, sticker, scanned, pending));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return dataList;
    }

    private void showDatePicker() {
        // Create a new instance of DatePickerDialog and return it
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, monthOfYear, dayOfMonth) -> {
            // Format and display the selected date
            selectedDate = String.format("%02d-%s-%d", dayOfMonth, new SimpleDateFormat("MMM", Locale.getDefault()).format(new Date(year1 - 1900, monthOfYear, dayOfMonth)), year1);
            dateTextView.setText(selectedDate);
            clearData();
            fetchButton.setEnabled(true);
        }, year, month, day);

        datePickerDialog.show();
    }

    private void clearData() {
        // Clear data and reset the RecyclerViews
        dataList = new ArrayList<>();

        DwbAdapter dwbAdapter = new DwbAdapter(dataList);
        recyclerView1.setLayoutManager(new LinearLayoutManager(this));
        recyclerView1.setAdapter(dwbAdapter);

        CneeAdapter cneeAdapter = new CneeAdapter(dataList);
        recyclerView2.setLayoutManager(new LinearLayoutManager(this));
        recyclerView2.setAdapter(cneeAdapter);

        StickerAdapter stickerAdapter = new StickerAdapter(dataList);
        recyclerView3.setLayoutManager(new LinearLayoutManager(this));
        recyclerView3.setAdapter(stickerAdapter);

        ScannedAdapter scannedAdapter = new ScannedAdapter(dataList);
        recyclerView4.setLayoutManager(new LinearLayoutManager(this));
        recyclerView4.setAdapter(scannedAdapter);

        PendingAdapter pendingAdapter = new PendingAdapter(dataList, this, selectedDate);
        recyclerView5.setLayoutManager(new LinearLayoutManager(this));
        recyclerView5.setAdapter(pendingAdapter);
    }


    public static class FetchData extends AsyncTask<String, Void, String> {

        private final String NAMESPACE = "http://tempuri.org/";
        private final String METHOD = MethodsConstants.METHOD_PENDING_STICKER; // Replace with actual method name
        private final Context context;
        private final DataCallback callback;
        private final String custCode;
        private ProgressDialog progressDialog;

        public FetchData(Context context, DataCallback callback, String custCode) {
            this.context = context;
            this.callback = callback;
            this.custCode = custCode;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressDialog = new ProgressDialog(context);
            progressDialog.setMessage("Loading details, please wait...");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        @Override
        protected String doInBackground(String... params) {
            String resultValue = "";
            String date = params[0]; // Date passed from the activity

            try {
                // Prepare SOAP envelope
                SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                // Add the date parameter to the request
                request.addProperty("BRANCH_CODE", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
                request.addProperty("CUST_CODE", custCode);
                request.addProperty("DWB_BOOKING_DATE", date);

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
            progressDialog.dismiss();
            // Notify callback with the result
            if (result == null || result.trim().isEmpty()) {
                // Show a message if the result is null or empty
                Toast.makeText(context, "No data found at this date", Toast.LENGTH_LONG).show();
            } else if (result.equals("[]")) {
                // Show a specific message if the result is an empty list
                Toast.makeText(context, "No records available", Toast.LENGTH_LONG).show();
            }else {
                // Notify callback with the result
                callback.onDataFetched(result);
            }
        }

        public interface DataCallback {
            void onDataFetched(String result);
        }
    }
}
