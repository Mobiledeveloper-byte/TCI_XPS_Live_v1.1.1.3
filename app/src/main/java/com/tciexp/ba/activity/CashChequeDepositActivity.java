package com.tciexp.ba.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.soap_sync_data.SubmitCashChequeDepositAsync;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

import static android.text.TextUtils.isEmpty;
import static com.tciexp.ba.tcixps.delevery.MainMenu_VBA.checkDepositFlag;

public class CashChequeDepositActivity extends AppCompatActivity {
    private TextView mOptionTitle;
    private Toolbar toolbar;
    private EditText etxt_date,etxt_cash,etxt_cheque,etxt_rtgs;
    private Button btn_submit;
    private Calendar cal;
    private DatePickerDialog dialog;
    Calendar[] disabledDays;
    private String cashAmount="0",chequeAmount="0",rtgsAmoun="0";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cash_cheque_deposit);

        mOptionTitle = findViewById(R.id.txt_menu_title);
        etxt_date = findViewById(R.id.etxt_date);
        etxt_cash = findViewById(R.id.etxt_cash);
        etxt_cheque = findViewById(R.id.etxt_cheque);
        etxt_rtgs = findViewById(R.id.etxt_rtgs);
        btn_submit = findViewById(R.id.btn_submit);
        toolbar = findViewById(R.id.toolbar);
        toolbar.setLogo(R.drawable.tci_express_logo_main);
        toolbar.setTitle("");
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        Intent intent = getIntent();
        String optionName = intent.getStringExtra("optionName");
        mOptionTitle.setText(optionName);

        cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);
        dialog = new DatePickerDialog(this, dateSetListener, year, month, day);
        dialog.getDatePicker().setMinDate(System.currentTimeMillis()-((1000 * 60 * 60 * 24) * 2));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis()-(1000 * 60 * 60 * 24));

        setAction();
    }


    private void setAction(){
        etxt_date.setText(Util.yesterdayDate());
        etxt_date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.show();
            }
        });

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!isEmpty(etxt_date.getText().toString().trim()) && (!isEmpty(etxt_cash.getText().toString().trim()) || !isEmpty(etxt_cheque.getText().toString().trim()) || !isEmpty(etxt_rtgs.getText().toString().trim()))){
                    if(isEmpty(etxt_cash.getText().toString().trim())){
                        cashAmount = "0";
                    }else {
                        cashAmount = etxt_cash.getText().toString().trim();
                    }if(isEmpty(etxt_cheque.getText().toString().trim())){
                        chequeAmount = "0";
                    }else {
                        chequeAmount = etxt_cheque.getText().toString().trim();
                    }if(isEmpty(etxt_rtgs.getText().toString().trim())){
                        rtgsAmoun = "0";
                    }else {
                        rtgsAmoun = etxt_rtgs.getText().toString().trim();
                    }
                    submit_cash_chequeDeposit();
                }else {
                    Toast.makeText(CashChequeDepositActivity.this,"Please enter amount!",Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    DatePickerDialog.OnDateSetListener dateSetListener = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            cal.set(year, month, dayOfMonth);
            Date date = cal.getTime();
            showFormattedDate(date);
        }
    };

    public void showFormattedDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.US);
        String formattedDate = sdf.format(date);
        etxt_date.setText(formattedDate);
    }

    private void submit_cash_chequeDeposit(){
        new SubmitCashChequeDepositAsync(this, etxt_date.getText().toString().trim(), Double.parseDouble(cashAmount), Double.parseDouble(chequeAmount), Double.parseDouble(rtgsAmoun), "", "", new StringResponseAsync() {
            @Override
            public void onApiResult(String result) {
                try{
                    JSONObject jObj = new JSONObject(result);
                    if(jObj.getString("Status").equals("Success")){
                        Util.customToastView(CashChequeDepositActivity.this,"Deposit Successfully!");
                        checkDepositFlag = true;
                        finish();
                        //startActivity(getIntent());
                    }else {
                       Util.showAlertMessage(CashChequeDepositActivity.this,jObj.getString("Status")+ etxt_date.getText().toString().trim(),
                               "Cash: "+jObj.getString("Cash")
                                +"\nCheque: "+jObj.getString("Cheque")
                                +"\nRTGS: "+jObj.getString("RTGS"),0);
                    }
                }catch (Exception e){
                    Toast.makeText(CashChequeDepositActivity.this, e.getMessage(),Toast.LENGTH_LONG).show();
                }
            }
        }).execute();
    }
    public boolean onCreateOptionsMenu(Menu menu) {
        String userName = Util.getStringPreferences(this,
                Util.PREFS_SESSION_BA_NAME, "");
        menu.add(userName).setShowAsAction(1);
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



}