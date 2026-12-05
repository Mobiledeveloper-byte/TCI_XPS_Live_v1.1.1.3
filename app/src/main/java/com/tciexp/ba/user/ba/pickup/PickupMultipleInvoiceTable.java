package com.tciexp.ba.user.ba.pickup;

import android.app.ActionBar;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;

/**
 * Created by IT_NAVDEEP on 5/1/2017.
 */

public class PickupMultipleInvoiceTable extends Activity implements View.OnClickListener {
    private final String TAG = "PkupMltipleInvoiceTable";
    private LinearLayout mLayoutMultipleInvoice, mLayoutTitle;
    private EditText mInvoiceCount;
    private Button mSubmit, mOk;
    //    private ListView mListViewInvoice;
    private String mDwbNoExtra;
    private String mBaNameExtra;
    private TableLayout mInvoiceTable;

    // Invoice Table columns
    private TextView mDwbNo;
    private EditText mInvoiceNo;
    private TableRow invoiceTableRow;
    private ArrayList<EditText> etxtReference;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pickup_invoice_no_helper);

        setActionBarConfig();
        // Get extras from Pick_Up_Data_Class
        Intent pickUpIntent = getIntent();
        mDwbNoExtra = pickUpIntent.getStringExtra("dwb_no");
        mBaNameExtra = pickUpIntent.getStringExtra("ba_name");

        mLayoutMultipleInvoice = (LinearLayout) findViewById(R.id.pickup_layout_multiple_invoice);
        mLayoutTitle = (LinearLayout) findViewById(R.id.layout_pickup_invoice_multiple);
        mInvoiceCount = (EditText) findViewById(R.id.etxt_multiple_invoice_count);
//        mListViewInvoice = (ListView) findViewById(R.id.listview_pickup_invoice_multiple);
        mInvoiceTable = (TableLayout) findViewById(R.id.pickup_helper_invoice_table);

        mSubmit = (Button) findViewById(R.id.btn_pickup_invoice_submit);
        mSubmit.setOnClickListener(this);
        mOk = (Button) findViewById(R.id.btn_pickup_invoice_ok);
        mOk.setOnClickListener(this);
        setViewsVisibility();
    }

    protected void setActionBarConfig() {
        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color
                .parseColor("#FFFFFF")));
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.show();

        //getActionBar().setDisplayHomeAsUpEnabled(true);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (mBaNameExtra != null) {
            menu.add(mBaNameExtra.toString()).setShowAsAction(1);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home :
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_pickup_invoice_ok:
                // hide keyboard
                getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
                noOfInvoice();
                break;

            case R.id.btn_pickup_invoice_submit:
                LinkedHashSet<String> invoiceNoSet = new LinkedHashSet<>();
                if (invoiceTableRow != null) {
                    int invoiceTableRows = mInvoiceTable.getChildCount();
                    //int invoiceTableRows = invoiceTableRow.getChildCount();
                    for (int i = 0; i < invoiceTableRows; i++) {
                        //EditText etxtInvoiceNo =  (EditText) invoiceTableRow.getChildAt(1);
                        //String invoiceNo = etxtInvoiceNo.getText().toString();
                        if (etxtReference != null) {
                            String invoiceNo = etxtReference.get(i).getText().toString();
                            Log.d(TAG, "onClick: invoiceNo==> " + invoiceNo);
                            if (invoiceNo.isEmpty()) {
                                Util.showAlertMessage(this, "", "Invoice Number should not be empty", 0);
//                                break;
                                return;
                            }
                            // wont allow DUPLICATE invoice no. to add
                            boolean isDuplicate = invoiceNoSet.add(invoiceNo);
                            if (!isDuplicate) {
                                Util.showAlertMessage(this, "", "Duplicate invoice no. not allowed", 0);
//                                break;
                                return;
                            }
                        }
                    }
                    Log.d(TAG, "onClick:======> " + invoiceNoSet.toString());
                    // send data back to calling activity
                    sendResultToCalingActivity(invoiceNoSet);
                }
                break;
        }
    }

    private void sendResultToCalingActivity(LinkedHashSet<String> invoiceNo) {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("dwbNo", mDwbNoExtra);
        resultIntent.putExtra("invoiceNo", invoiceNo);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    private void setViewsVisibility() {
        mLayoutTitle.setVisibility(View.GONE);
        mLayoutMultipleInvoice.setVisibility(View.VISIBLE);
        mSubmit.setVisibility(View.GONE);
    }

    private void noOfInvoice() {
        String totalInvoice = mInvoiceCount.getText().toString();
        if (!totalInvoice.isEmpty()) {
            int invoiceCount = Integer.parseInt(totalInvoice);
            if (invoiceCount > 1) {
                // Remove old invoice count

                mInvoiceTable.removeAllViews();
                mLayoutTitle.setVisibility(View.VISIBLE);
                mSubmit.setVisibility(View.VISIBLE);
                createInvoiceTableLayout(invoiceCount, mDwbNoExtra);
            } else {
                Util.showAlertMessage(this, "", "Number of invoice must be greater than 1, otherwise select Single Invoice", 0);
            }
        } else {
            Util.showAlertMessage(this, "", "Enter number of Invoice", 0);
        }
    }

    protected void createInvoiceTableLayout(int rowsCount, String dwbNo) {
        etxtReference = new ArrayList<>();

        for (int i = 0; i < rowsCount; i++) {
            invoiceTableRow = new TableRow(this);
            TableRow.LayoutParams tableRow = new TableRow.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tableRow.setMargins(16, 0, 16, 0);
            //TableRow.LayoutParams lp = new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT);
            invoiceTableRow.setLayoutParams(tableRow);

            mDwbNo = new TextView(this);
            mDwbNo.setPadding(16, 0, 16, 0);
            TableRow.LayoutParams dwbNoParams = new TableRow.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
//            dwbNoParams.weight = 1;
            mDwbNo.setLayoutParams(dwbNoParams);
            mDwbNo.setText(dwbNo);

            mInvoiceNo = new EditText(this);
            // Add reference
            etxtReference.add(mInvoiceNo);
            mInvoiceNo.setId(i);
            mInvoiceNo.setPadding(16, 0, 16, 0);
            TableRow.LayoutParams invoiceNoParams = new TableRow.LayoutParams(350, ViewGroup.LayoutParams.WRAP_CONTENT);
//            invoiceNoParams.weight = 1;
            mInvoiceNo.setLayoutParams(invoiceNoParams);

            invoiceTableRow.addView(mDwbNo);
            invoiceTableRow.addView(mInvoiceNo);
            mInvoiceTable.addView(invoiceTableRow, i);
        }
        Log.d(TAG, "createInvoiceTableLayout: ==****>" + etxtReference.toString());
    }

    private JSONArray prepareJsonArrayRequest(int invoiceCount) {
        JSONArray reqArr = new JSONArray();
        try {
            JSONObject reqObj = null;
            for (int i = 0; i < invoiceCount; i++) {
                reqObj = new JSONObject();
                reqObj.put("dwb_no", "453391772");
            }
            reqArr.put(reqObj);
        } catch (JSONException e) {
            e.printStackTrace();
            Log.e(TAG, "noOfInvoice: ==========> ", e);
            Toast.makeText(this, "An error occured while processing request!", Toast.LENGTH_SHORT).show();
        }
        return reqArr;
    }

    protected class PickupInvoiceNoAsync extends AsyncTask<Void, Void, Void> {
        private JSONArray reqJsonArray;
        private ProgressDialog pDialog;

        public PickupInvoiceNoAsync(JSONArray reqJsonArray) {
            this.reqJsonArray = reqJsonArray;
        }

        @Override
        protected void onPreExecute() {
            pDialog.setMessage(getResources().getString(R.string.api_loading));
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected Void doInBackground(Void... params) {
            CRMSoapCall soapCall = new CRMSoapCall();
            // TODO
            final String METHOD = "";
            HashMap<String, String> reqParams = new HashMap<>();
            reqParams.put("", "");
            soapCall.SoapCallingSTR(Util.TestURL(PickupMultipleInvoiceTable.this), METHOD, Util.NameSpace(), reqParams);
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            pDialog.dismiss();
        }
    }
}
