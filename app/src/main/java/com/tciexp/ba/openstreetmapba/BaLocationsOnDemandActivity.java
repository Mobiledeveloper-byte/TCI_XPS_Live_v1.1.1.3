package com.tciexp.ba.openstreetmapba;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.openstreetmapba.commons.AppConstants;
import com.tciexp.ba.util.Util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;


/**
 * Created by IT_NAVDEEP on 12/28/2017.
 */

public class BaLocationsOnDemandActivity extends Activity implements View.OnClickListener {
    private EditText brnCode, etxtDate;
    private Spinner baCode;
    private DatePickerDialog dialog;
    private Calendar cal;
    private Button ok;
    private String mapOptionExtra;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.location_on_demand);

        brnCode = findViewById(R.id.etxt_brn_code);
        etxtDate = findViewById(R.id.etxt_dte);
        ok = findViewById(R.id.btn_ok);

        brnCode.setOnClickListener(this);
        etxtDate.setOnClickListener(this);
        ok.setOnClickListener(this);

        // Get Map Option Extra
        mapOptionExtra = getIntent().getStringExtra(AppConstants.MAP_OPTION);

        baCode = findViewById(R.id.spn_ba_code);
        onBranchSelectListner();

        // Current Calendar DATE
        cal = Calendar.getInstance();
        Date date = cal.getTime();
        showFormattedDate(date);

        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);
//        showDate(year, month, day);

        dialog = new DatePickerDialog(this, dateSetListener, year, month, day);


        // Spinner sample data
        ArrayList<String> branchsBA = new ArrayList<>();
        branchsBA.add("Lal Singh");
        branchsBA.add("Aravind Shukla");
        baCode.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, branchsBA));
    }

    private void onBranchSelectListner() {
        baCode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.etxt_brn_code:
                break;

            case R.id.spn_ba_code:
                baCode.getSelectedItem().toString();
                break;

            case R.id.etxt_dte:
                dialog.show();
                break;

            case R.id.btn_ok:
/*                EditText[] etxt = {brnCode, baCode, etxtDate};
                String[] msg = {"Enter BRN code", "Enter BA code", "Select Date"};

                for (int i=0;i<3;i++) {
                    if (etxt[i].getText().toString().isEmpty()) {
                        Toast.makeText(this, msg[i], Toast.LENGTH_SHORT).show();
                        return;
                    }
                }*/
                if (etxtDate.getText().toString().isEmpty()) {
                    Toast.makeText(this, "Select date", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent returnIntent = new Intent();
                String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE,"");
                String brnCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE,"");

                if (baCode.isEmpty() || brnCode.isEmpty()) {
                    Toast.makeText(this, "Something went wrong!!", Toast.LENGTH_SHORT).show();
                    return;
                }
                returnIntent.putExtra(AppConstants.LOC_BRANCH_CODE, brnCode);
                returnIntent.putExtra(AppConstants.LOC_BA_CODE, baCode);
                returnIntent.putExtra(AppConstants.LOC_DATE, etxtDate.getText().toString());
                returnIntent.putExtra(AppConstants.LOC_IMEI_NO, getImeiNo(this));
                returnIntent.putExtra(AppConstants.MAP_OPTION, mapOptionExtra);
                setResult(RESULT_OK, returnIntent);
                finish();
                break;
        }
    }

    private String getImeiNo(Context context) {
        return Util.getStringPreferences(context, Util.PREFS_IMEI, "");
    }

    public void checkBranchCode() {

    }

    DatePickerDialog.OnDateSetListener dateSetListener = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            cal.set(year, month, dayOfMonth);
            Date date = cal.getTime();
            showFormattedDate(date);
//            showDate(year, month, dayOfMonth);
        }
    };

    public void showDate(int year, int month, int day) {
        etxtDate.setText(new StringBuilder().append(day).append("-").append(month).append("-").append(year));
    }

    public void showFormattedDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.US);
        String formattedDate = sdf.format(date);
        etxtDate.setText(formattedDate);
    }
}
