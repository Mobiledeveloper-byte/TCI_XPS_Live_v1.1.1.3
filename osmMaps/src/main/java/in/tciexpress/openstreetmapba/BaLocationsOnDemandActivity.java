package in.tciexpress.openstreetmapba;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import in.tciexpress.openstreetmapba.commons.AppConstants;

/**
 * Created by IT_NAVDEEP on 12/28/2017.
 */

public class BaLocationsOnDemandActivity extends Activity implements View.OnClickListener {
    private EditText brnCode, baCode, etxtDate;
    private DatePickerDialog dialog;
    private Calendar cal;
    private Button ok;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.location_on_demand);

        brnCode = findViewById(R.id.etxt_brn_code);
        baCode = findViewById(R.id.etxt_ba_code);
        etxtDate = findViewById(R.id.etxt_dte);
        ok = findViewById(R.id.btn_ok);

        brnCode.setOnClickListener(this);
        baCode.setOnClickListener(this);
        etxtDate.setOnClickListener(this);
        ok.setOnClickListener(this);

        // Current Calendar DATE
        cal = Calendar.getInstance();
        Date date = cal.getTime();
        showFormattedDate(date);

        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);
//        showDate(year, month, day);

        dialog = new DatePickerDialog(this, dateSetListener, year, month, day);
    }

    @Override
    public void onClick(View v) {
        if (R.id.etxt_brn_code == v.getId()) {

        } else if (R.id.etxt_ba_code == v.getId()) {

        } else if (R.id.etxt_dte == v.getId()) {
            dialog.show();
        } else if (R.id.btn_ok == v.getId()) {
            if (brnCode.getText().toString().isEmpty()) {
                Toast.makeText(this, "Enter BRN code", Toast.LENGTH_SHORT).show();
                return;
            }
            if (baCode.getText().toString().isEmpty()) {
                Toast.makeText(this, "Enter BA code", Toast.LENGTH_SHORT).show();
                return;
            }
            if (etxtDate.getText().toString().isEmpty()) {
                Toast.makeText(this, "Select Date", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent returnIntent = new Intent();
            returnIntent.putExtra(AppConstants.LOC_BRANCH_CODE, brnCode.getText().toString());
            returnIntent.putExtra(AppConstants.LOC_BA_CODE, baCode.getText().toString());
            returnIntent.putExtra(AppConstants.LOC_DATE, etxtDate.getText().toString());
            setResult(RESULT_OK, returnIntent);
            finish();

        }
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
