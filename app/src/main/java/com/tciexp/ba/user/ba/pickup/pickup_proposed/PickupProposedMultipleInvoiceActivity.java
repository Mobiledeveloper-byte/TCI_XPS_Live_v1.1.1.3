package com.tciexp.ba.user.ba.pickup.pickup_proposed;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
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
import android.widget.DatePicker;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;

/**
 * Created by IT_NAVDEEP on 5/1/2017.
 */

public class PickupProposedMultipleInvoiceActivity extends Activity implements View.OnClickListener {
    private final String TAG = "PkupMltipleInvoiceTable";
    private LinearLayout mLayoutMultipleInvoice, mLayoutTitle;
    private EditText mInvoiceCount;
    private Button mSubmit, mOk, pick_date_show_up;
    //    private ListView mListViewInvoice;
    private String mDwbNoExtra;
    private String mBaNameExtra;
    public static String datevalue;
    private TableLayout mInvoiceTable;

    // Invoice Table columns
    private TextView mDwbNo, mTitleDwbNo, showupor, showerror;
    private EditText mInvoiceNo;
    public TextView datetextview;
    private TableRow invoiceTableRow;
    private ArrayList<EditText> etxtReference;

    @SuppressLint("MissingInflatedId")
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

        mTitleDwbNo = findViewById(R.id.tv_title_dwb_no);
        showerror = findViewById(R.id.showerror);
        datetextview = findViewById(R.id.datetextview);
        pick_date_show_up = findViewById(R.id.pick_date_show_up);
        showupor = findViewById(R.id.showupor);
        mTitleDwbNo.setVisibility(View.GONE);

        mSubmit = (Button) findViewById(R.id.btn_pickup_invoice_submit);
        mSubmit.setOnClickListener(this);
        mOk = (Button) findViewById(R.id.btn_pickup_invoice_ok);
        mOk.setOnClickListener(this);
        setViewsVisibility();


        pick_date_show_up.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // the instance of our calendar.
                final Calendar c = Calendar.getInstance();

                // on below line we are getting
                // our day, month and year.
                int year = c.get(Calendar.YEAR);
                int month = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);

                // on below line we are creating a variable for date picker dialog.
                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        // on below line we are passing context.
                        PickupProposedMultipleInvoiceActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                datetextview.setVisibility(View.VISIBLE);
                                // on below line we are setting date to our text view.


                                String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
//                                Toast.makeText(PickupProposedMultipleInvoiceActivity.this, "date1"+date, Toast.LENGTH_SHORT).show();

                                String datefirst = null, monthfirst = null, yearfirst = null;

                                //defining a String object

                                //split strinelimited by comma
                                String[] datestringarray = date.split("-");    //we can use dot, whitespace, any character
                                //iterate over string array
                                for (int i = 0; i < datestringarray.length; i++) {
                                    //prints the tokens
                                   //  Toast.makeText(PickupProposedMultipleInvoiceActivity.this, ""+datestringarray[i], Toast.LENGTH_SHORT).show();
                                    datefirst = datestringarray[0];
                                    monthfirst = datestringarray[1];
                                    yearfirst = datestringarray[2];


                                }
//                                Toast.makeText(PickupProposedMultipleInvoiceActivity.this, "whole"+datefirst+monthfirst+yearfirst, Toast.LENGTH_LONG).show();

                                assert datefirst != null;
                                Integer alfa = Integer.parseInt(datefirst.toString()) - 1;



//                                 Toast.makeText(PickupProposedMultipleInvoiceActivity.this, ""+alfa, Toast.LENGTH_LONG).show();


                                datetextview.setText("" + (dayOfMonth < 10 ? ("0" + dayOfMonth) : (dayOfMonth)) + "-" + ((monthOfYear + 1) < 10 ? ("0" + (monthOfYear + 1)) : (monthOfYear + 1)) + "-" + year);
                                // Toast.makeText(PickupProposedMultipleInvoiceActivity.this, ""+datetextview.getText().toString().trim() + "  "+(alfa<10?("0"+alfa):(alfa))+"/"+monthfirst+"/"+yearfirst, Toast.LENGTH_SHORT).show();
                                String a = (datetextview.getText().toString().trim());
                                String b = ((alfa < 10 ? ("0" + alfa) : (alfa)) + "-" + monthfirst + "-" + yearfirst);
                                //Toast.makeText(PickupProposedMultipleInvoiceActivity.this, "currentdate" + a, Toast.LENGTH_SHORT).show();
                                //Toast.makeText(PickupProposedMultipleInvoiceActivity.this, "previousdate" + b, Toast.LENGTH_SHORT).show();

                                if (a.equals(b)) {
                                    datetextview.setVisibility(View.VISIBLE);
                                    datetextview.setText("" + (dayOfMonth < 10 ? ("0" + dayOfMonth) : (dayOfMonth)) + "-" + (monthOfYear + 1) + "-" + year);
                                    showerror.setVisibility(View.GONE);
                                    datevalue = datetextview.getText().toString().trim();

                                } else if (date.equals(datetextview.getText().toString().trim())) {

                                    datetextview.setVisibility(View.VISIBLE);
                                    datetextview.setText("" + (dayOfMonth < 10 ? ("0" + dayOfMonth) : (dayOfMonth)) + "-" + (monthOfYear + 1) + "-" + year);
                                    showerror.setVisibility(View.GONE);
                                    datevalue = datetextview.getText().toString().trim();

                                }

//                                else if(date.equals(datao.toString())){
//                                    datetextview.setVisibility(View.VISIBLE);
//                                    datetextview.setText((dayOfMonth-1) + "/" + (monthOfYear + 1) + "/" + year);
//
//                                }
                                else {
                                    datetextview.setVisibility(View.GONE);
                                    datetextview.setText("");
//                                    datetextview.setText("" + (dayOfMonth < 10 ? ("0" + dayOfMonth) : (dayOfMonth)) + "/" + (monthOfYear + 1) + "/" + year);
                                    // Util.showAlertMessage(getBaseContext(), "", "Invoice Date can be Yesterday or Today Only.", 0);
//
                                   Toast.makeText(PickupProposedMultipleInvoiceActivity.this, "Invoice Date can be \nYesterday or Today Only.", Toast.LENGTH_LONG).show();
                                   showerror.setVisibility(View.VISIBLE);
                                }

                            }
                        },

                        year, month, day);
                // at last we are calling show to
                // display our date picker dialog.
                datePickerDialog.show();


            }
        });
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
            case android.R.id.home:
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_pickup_invoice_ok:
                // hide keyboard
                getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
                noOfInvoice();
                break;

            case R.id.btn_pickup_invoice_submit:
//                if(datetextview.getText().toString().trim().equals("")){
//                    Toast.makeText(this, "Please Pick Date to submit.", Toast.LENGTH_SHORT).show();
//                    return;
//                }else{
//
//                }

                LinkedHashSet<String> invoiceNoSet = new LinkedHashSet<>();
                if (invoiceTableRow != null) {
                    int invoiceTableRows = mInvoiceTable.getChildCount();
                    //int invoiceTableRows = invoiceTableRow.getChildCount();
                    for (int i = 0; i < invoiceTableRows; i++) {
                        //EditText etxtInvoiceNo =  (EditText) invoiceTableRow.getChildAt(1);
                        //String invoiceNo = etxtInvoiceNo.getText().toString();
                        if (etxtReference != null) {


                            String invoiceNo = etxtReference.get(i).getText().toString();
                            //  String invoiceNo = etxtReference.get(i).getText().toString()+"#$"+datetextview.toString().trim();
                            Log.d(TAG, "onClick: invoiceNo==> " + invoiceNo);
                            if (etxtReference.get(i).getText().toString().isEmpty()) {
                                Util.showAlertMessage(this, "", "Invoice Number should not be empty", 0);
                                // Toast.makeText(this, ""+datetextview.getText().toString(), Toast.LENGTH_SHORT).show();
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

                            if (datetextview.getText().toString().trim().equals("")) {
                                Util.showAlertMessage(this, "", "Please select INV Date.", 0);
//                                break;
                                return;
                            }


                        }
                    }
                    Log.d(TAG, "onClick:======> " + invoiceNoSet.toString());
                    // send data back to calling activity


                    //dev roy

                    String[] datestringarray = datetextview.getText().toString().trim().split("-");    //we can use dot, whitespace, any character
                    //iterate over string array
                    String dateroy = "";
                    String monthroy = "";
                    String yearroy = "";
                    for (int i = 0; i < datestringarray.length; i++) {
                        //prints the tokens
                        //  Toast.makeText(PickupProposedMultipleInvoiceActivity.this, ""+datestringarray[i], Toast.LENGTH_SHORT).show();
                        dateroy = datestringarray[0];
                        monthroy = datestringarray[1];
                        yearroy = datestringarray[2];


                    }

                    if(monthroy.equals("1")){
                        monthroy = "Jan";
                    }
                    else if(monthroy.equals("2")){
                        monthroy = "Feb";
                    }
                    else if(monthroy.equals("3")){
                        monthroy = "Mar";
                    }
                    else if(monthroy.equals("4")){
                        monthroy = "Apr";
                    }
                    else if(monthroy.equals("5")){
                        monthroy = "May";
                    }
                    else if(monthroy.equals("6")){
                        monthroy = "Jun";
                    }
                    else if(monthroy.equals("7")){
                        monthroy = "Jul";
                    }
                    else if(monthroy.equals("8")){
                        monthroy = "Aug";
                    }
                    else if(monthroy.equals("9")){
                        monthroy = "Sep";
                    }
                    else if(monthroy.equals("10")){
                        monthroy = "Oct";
                    }
                    else if(monthroy.equals("11")){
                        monthroy = "Nov";
                    }
                    else if(monthroy.equals("12")){
                        monthroy = "Dec";
                    }



//                    PickupProposedActivity.invoiceDate.setText("" + datetextview.getText().toString().trim());
                    PickupProposedActivity.invoiceDate.setText("" + dateroy+"-"+monthroy+"-"+yearroy);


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
                pick_date_show_up.setVisibility(View.VISIBLE);
                // datetextview.setVisibility(View.VISIBLE);
                //showupor.setVisibility(View.VISIBLE);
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


//            invoiceTableRow.addView(mDwbNo);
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
            soapCall.SoapCallingSTR(Util.TestURL(PickupProposedMultipleInvoiceActivity.this), METHOD, Util.NameSpace(), reqParams);
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            pDialog.dismiss();
        }
    }
}
