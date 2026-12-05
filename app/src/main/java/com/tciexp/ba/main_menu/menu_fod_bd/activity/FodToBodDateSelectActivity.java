package com.tciexp.ba.main_menu.menu_fod_bd.activity;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Created by IT_NAVDEEP on 1/11/2018.
 */

public class FodToBodDateSelectActivity extends Activity implements View.OnClickListener{
    private EditText frmDate, toDate;
    private Button ok;
    private Calendar cal;
    public static final String FROM_DATE = "fromDate";
    public static final String TO_DATE = "toDate";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.menu_fod_bod_date_select_activity);
        getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        frmDate = findViewById(R.id.etxt_frm_date);
        toDate = findViewById(R.id.etxt_to_date);
        ok = findViewById(R.id.btn_fod_bod_date_ok);

        frmDate.setOnClickListener(this);
        toDate.setOnClickListener(this);
        ok.setOnClickListener(this);
        // Init calander instance
        cal = Calendar.getInstance();
    }

    @Override
    public void onClick(View v) {
        // Current date
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int month = cal.get(Calendar.MONTH);
        int year = cal.get(Calendar.YEAR);

        if (v == frmDate) {
            new DatePickerDialog(this, frmDateListener, year, month, day).show();
        } else if (v == toDate) {
            new DatePickerDialog(this, toDateListener, year, month, day).show();
        } else if (v == ok) {
            String fromDt = frmDate.getText().toString();
            String toDt = toDate.getText().toString();

            if (fromDt.isEmpty() || toDt.isEmpty()) {
                Toast.makeText(this, "Please select date", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent();
            intent.putExtra(FROM_DATE, fromDt);
            intent.putExtra(TO_DATE, toDt);
            setResult(RESULT_OK, intent);
            finish();
        }
    }

    DatePickerDialog.OnDateSetListener frmDateListener = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            cal.set(year, month, dayOfMonth);
            String formattedFrmDate = showFormattedDate(cal.getTime());
            frmDate.setText(formattedFrmDate);
        }
    };

    DatePickerDialog.OnDateSetListener toDateListener = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            cal.set(year, month, dayOfMonth);
            String formattedToDate = showFormattedDate(cal.getTime());
            toDate.setText(formattedToDate);
        }
    };


    private String showFormattedDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.US);
        return sdf.format(date);
    }
}
