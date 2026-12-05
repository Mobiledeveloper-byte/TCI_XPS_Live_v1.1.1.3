package com.tciexp.ba.user.ba.pickup;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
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
import java.util.HashSet;

/**
 * Created by IT_NAVDEEP on 4/27/2017.
 */

public class PickupInvoiceNoHelperActivity extends Activity implements View.OnClickListener {
    private final String TAG = "PickupInvoiceHelper";
    private LinearLayout mLayoutMultipleInvoice, mLayoutTitle;
    private EditText mInvoiceCount;
    private Button mSubmit, mOk;
    private ListView mListViewInvoice;
    private String mDwbNoExtra;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pickup_invoice_no_helper);
        // Get extras from Pick_Up_Data_Class
        Intent pickUpIntent = getIntent();
        mDwbNoExtra = pickUpIntent.getStringExtra("dwb_no");

        mLayoutMultipleInvoice = (LinearLayout) findViewById(R.id.pickup_layout_multiple_invoice);
        mLayoutTitle = (LinearLayout) findViewById(R.id.layout_pickup_invoice_multiple);
        mInvoiceCount = (EditText) findViewById(R.id.etxt_multiple_invoice_count);
//        mListViewInvoice = (ListView) findViewById(R.id.listview_pickup_invoice_multiple);
        mSubmit = (Button) findViewById(R.id.btn_pickup_invoice_submit);
        mSubmit.setOnClickListener(this);
        mOk = (Button) findViewById(R.id.btn_pickup_invoice_ok);
        mOk.setOnClickListener(this);
        setViewsVisibility();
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
                /**
                 * DOCKET NO HARDCODED
                 */

                String docketNo = "1298314";
                HashSet<String> invoiceNoList = new HashSet<>();
                int listViewLength = mListViewInvoice.getCount();
                for (int i = 0; i < listViewLength; i++) {
                    View rowLayoutView = mListViewInvoice.getChildAt(i);
                    EditText etxtInvoiceNo = (EditText) rowLayoutView.findViewById(R.id.etxt_pickup_multiple_invoice_no);
                    String invoiceNo = etxtInvoiceNo.getText().toString();
                    if (invoiceNo.isEmpty()) {
                        Util.showAlertMessage(PickupInvoiceNoHelperActivity.this, "", "Invoice Number should not be empty", 0);
                        break;
                    }
                    // wont allow DUPLICATE invoice no. to add
                    boolean isInvoiceAlreadyInserted = invoiceNoList.add(invoiceNo);
                    if (isInvoiceAlreadyInserted) {
                        Util.showAlertMessage(PickupInvoiceNoHelperActivity.this, "", "Duplicate invoice no. not allowed", 0);
                        break;
                    }
                }
                //Log.d(TAG, "onClick:======> " + invoiceNoList.toString());
                /*
                if (listViewLength > 0) {
                    int listItemsCount = mListViewInvoice.getCount();
                    JSONArray reqArray = prepareJsonArrayRequest(listItemsCount);
                    if (UtilImage.isNetworkAvailable(PickupInvoiceNoHelperActivity.this)) {
                        // TODO Save to local DB..
                    } else {
                        new PickupInvoiceNoAsync(reqArray);
                    }
                } else {
                    Toast.makeText(PickupInvoiceNoHelperActivity.this, "List of invoice cant be created", Toast.LENGTH_SHORT).show();
                }*/
                break;
        }
    }

    private void setViewsVisibility() {
        mLayoutTitle.setVisibility(View.GONE);
        mLayoutMultipleInvoice.setVisibility(View.VISIBLE);
        mSubmit.setVisibility(View.GONE);
    }

    private void noOfInvoice() {
        String noOfInvoice = mInvoiceCount.getText().toString();
        if (!noOfInvoice.isEmpty()) {
            int invoiceCount = Integer.parseInt(noOfInvoice);
            if (invoiceCount > 1) {
                mLayoutTitle.setVisibility(View.VISIBLE);
                mSubmit.setVisibility(View.VISIBLE);
                /**
                 *   DOCKET NO hardcoded right Now!!
                 */
                mListViewInvoice.setAdapter(new PickupMultipleInvoiceAdapter(invoiceCount, mDwbNoExtra));

            } else {
                Util.showAlertMessage(PickupInvoiceNoHelperActivity.this, "", "Number of invoice must be greater than 1, otherwise select Single Invoice", 0);
            }
        } else {
            Util.showAlertMessage(PickupInvoiceNoHelperActivity.this, "", "Enter number of Invoice", 0);
        }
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
            soapCall.SoapCallingSTR(Util.TestURL(PickupInvoiceNoHelperActivity.this)
                    , METHOD, Util.NameSpace(), reqParams);
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            pDialog.dismiss();
        }
    }


    protected class PickupMultipleInvoiceAdapter extends BaseAdapter {
        private int invoiceCount;
        private String docketNo;
        private LayoutInflater inflater = null;
        private ArrayList<String> invoiceNo = new ArrayList<>();
        private PickupInvoiceViewHolder viewHolder = new PickupInvoiceViewHolder();

        public PickupMultipleInvoiceAdapter() {
        }

        public PickupMultipleInvoiceAdapter(int invoiceCount, String dwbNo) {
            this.invoiceCount = invoiceCount;
            this.docketNo = dwbNo;
            inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        }

        @Override
        public int getCount() {
            return invoiceCount;
        }

        @Override
        public Object getItem(int position) {
            return null;
        }

        @Override
        public long getItemId(int position) {
            return 0;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            /*TextView dwbNo = null;
            EditText invoiceNo = null;*/
            if (convertView == null) {
                //convertView = LayoutInflater.from(PickupInvoiceNoHelperActivity.this).inflate(R.layout.row_pickup_invoice_no, parent);
                convertView = inflater.inflate(R.layout.row_pickup_invoice_no, parent, false);

                viewHolder.dwbNo = (TextView) convertView.findViewById(R.id.txt_pickup_invoice_docket);
                viewHolder.invoiceNo = (EditText) convertView.findViewById(R.id.etxt_pickup_multiple_invoice_no);
            }
            viewHolder.dwbNo.setText(docketNo);
            //viewHolder.invoiceNo.setHint("Invoice No.");
            viewHolder.ref = position;
            viewHolder.invoiceNo.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    // TODO auto generated
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    // TODO auto generated
                }

                @Override
                public void afterTextChanged(Editable s) {

                }
            });
            return convertView;
        }
    }

    public class PickupInvoiceViewHolder extends PickupAdapter.ViewHolder {
        public TextView dwbNo;
        public EditText invoiceNo;
        int ref;
    }
}
