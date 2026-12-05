package com.tciexp.ba.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.tciexp.ba.R;
import com.tciexp.ba.adapter.UPIPaymentEnquiryAdapter;
import com.tciexp.ba.model.UPIPaymentEnquiryModel;
import com.tciexp.ba.model.VendorVehicleLastLocationModel;
import com.tciexp.ba.soap_sync_data.GetUPIPaymentEnquiryAsync;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import static android.text.TextUtils.isEmpty;

public class UPIPaymentEnquiryActivity extends AppCompatActivity {
    private Context context;
    public static final int REQUEST_CUST_CODE_HELP = 13;
    Button btn_show_payment;
    EditText et_branch_name,et_date,et_bill_no;
    RadioGroup radioDateWise;
    private RadioButton radioButton;
    private Toolbar toolbar;
    private TextView mOptionTitle;
    private Calendar calendar;
    private DatePickerDialog datePickerDialog;
    int year,month,day;
    String searchBy;
    private RecyclerView recyclerView;
    ArrayList<UPIPaymentEnquiryModel> paymentEnquiryModels =new ArrayList<>();
    private UPIPaymentEnquiryAdapter paymentEnquiryAdapter;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upi_payment_enquiry);

        mOptionTitle = findViewById(R.id.txt_menu_title);
        et_branch_name = findViewById(R.id.et_branch_name);
        et_date = findViewById(R.id.et_date);
        et_bill_no = findViewById(R.id.et_bill_no);
        radioDateWise=(RadioGroup)findViewById(R.id.radioDateWise);
        btn_show_payment=(Button) findViewById(R.id.btn_show_payment);
        recyclerView = (RecyclerView) findViewById(R.id.recyclerViewPayment);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setLogo(R.drawable.tci_express_logo_main);
        toolbar.setTitle("");
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        Intent intent = getIntent();
        String optionName = intent.getStringExtra("optionName");
        mOptionTitle.setText(optionName);

        calendar = Calendar.getInstance();
        year = calendar.get(Calendar.YEAR);
        month = calendar.get(Calendar.MONTH);
        day = calendar.get(Calendar.DAY_OF_MONTH);

        if(Util.getStringPreferences(UPIPaymentEnquiryActivity.this,Util.PREFS_SESSION_BRANCH_CODE,"").equals("XCRP")){
            et_branch_name.setText(Util.getStringPreferences(UPIPaymentEnquiryActivity.this,Util.PREFS_SESSION_BRANCH_CODE,""));
            et_branch_name.setFocusable(true);
            et_branch_name.setFocusableInTouchMode(true);
        }else {
            et_branch_name.setText(Util.getStringPreferences(UPIPaymentEnquiryActivity.this,Util.PREFS_SESSION_BRANCH_CODE,""));
            et_branch_name.setFocusable(false);
        }

        et_date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                datePickerDialog = new DatePickerDialog(UPIPaymentEnquiryActivity.this, VisitDateSetListener, year, month, day);
                //datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                //datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis()-((1000 * 60 * 60 * 24) * 3));
                datePickerDialog.show();
            }
        });

        btn_show_payment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int selectedId = radioDateWise.getCheckedRadioButtonId();
                radioButton = (RadioButton) findViewById(selectedId);
                if(radioButton.getText().toString().equals("Bill Date")){
                    searchBy = "BD";
                }else {
                    searchBy = "RD";
                }
                if(isEmpty(et_branch_name.getText().toString())){
                   Util.showAlertMessage(UPIPaymentEnquiryActivity.this,"","Please Enter Branch Code",0);
                }else {
                    if(!isEmpty(et_date.getText().toString()) || !isEmpty(et_bill_no.getText().toString())){
                        getPaymentData();
                    }else {
                        Util.showAlertMessage(UPIPaymentEnquiryActivity.this,"","Please Enter Date or Bill number",0);
                    }
                }
            }
        });

    }

    private void getPaymentData(){

        new GetUPIPaymentEnquiryAsync(UPIPaymentEnquiryActivity.this, et_branch_name.getText().toString().trim(), et_bill_no.getText().toString().trim(),
                searchBy,et_date.getText().toString().trim(), new StringResponseAsync() {
            @Override
            public void onApiResult(String result) {
               // Log.d("PaymentResult=>",result);
                try {
                    JSONObject object = new JSONObject(result);
                    if(object.getString("Status").equalsIgnoreCase("Success")){
                        JSONArray jsonArray = object.optJSONArray("Pay");
                        if(jsonArray.length()>0) {
                            for (int i = 0; i < jsonArray.length(); i++) {
                                UPIPaymentEnquiryModel enquiryModel = new UPIPaymentEnquiryModel();
                                JSONObject json = jsonArray.getJSONObject(i);
                                enquiryModel.setBRANCH_CODE(json.getString("BRANCH_CODE"));
                                enquiryModel.setBILL_NO(json.getString("BILL_NO"));
                                enquiryModel.setBILL_DATE(json.getString("BILL_DATE"));
                                enquiryModel.setBILL_AMT(json.getString("BILL_AMT"));
                                enquiryModel.setSTATUS(json.getString("STATUS"));
                                enquiryModel.setRECV_DT(json.getString("RECV_DT"));
                                enquiryModel.setAMOUNT_RECEIVED(json.getString("AMOUNT_RECEIVED"));
                                paymentEnquiryModels.add(enquiryModel);
                            }
                            setAdapterData();
                        }
                    }else {
                        Util.showAlertMessage(UPIPaymentEnquiryActivity.this,"",object.getString("Status"),0);
                    }
                }catch (Exception e){

                }

            }
        }).execute();
    }


    private void setAdapterData(){
        paymentEnquiryAdapter = new UPIPaymentEnquiryAdapter(UPIPaymentEnquiryActivity.this,paymentEnquiryModels);
        recyclerView.setAdapter(paymentEnquiryAdapter);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getApplicationContext(),LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(linearLayoutManager);
        paymentEnquiryAdapter.notifyDataSetChanged();
    }


    DatePickerDialog.OnDateSetListener VisitDateSetListener = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            calendar.set(year, month, dayOfMonth);
            Date date = calendar.getTime();
            showFormattedDate(date,et_date);
        }
    };
    public void showFormattedDate(Date date, EditText editText) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.US);
        String formattedDate = sdf.format(date);
        editText.setText(formattedDate);
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        String userName = Util.getStringPreferences(this,
                Util.PREFS_SESSION_BA_NAME, "");
        menu.add(userName).setShowAsAction(1);
        return true;
    }
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}