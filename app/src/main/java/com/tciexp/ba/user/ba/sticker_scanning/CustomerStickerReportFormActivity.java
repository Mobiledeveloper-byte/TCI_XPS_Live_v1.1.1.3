package com.tciexp.ba.user.ba.sticker_scanning;

import android.app.ActionBar;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateLocalDbResponse;
import com.tciexp.ba.user.ba.sticker_scanning.async.OutscanB2hLocalReportAsync;
import com.tciexp.ba.user.ba.sticker_scanning.model.StickerLocalReportModel;
import com.tciexp.ba.util.Util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Created by IT_NAVDEEP on 10/22/2018.
 */

public class CustomerStickerReportFormActivity extends Activity implements View.OnClickListener {
    private EditText mLorryNo, mDate;
    private Button mView;
    private Calendar cal;
    private String mVehicleNo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.scanning_cust_sticker_form);

        setActionBar();
        initViews();

        // Set current date as default date
        setCurrentDate();
    }

    private void initViews() {
        mLorryNo = findViewById(R.id.etxt_scanning_lorry_no);
        mDate = findViewById(R.id.etxt_scanning_cust_date);
        mView = findViewById(R.id.btn_scanning_cust_sticker_view);

        mDate.setOnClickListener(this);
        mView.setOnClickListener(this);

        cal = Calendar.getInstance();

        // Get extras from Activity
        Intent extras = getIntent();
        mVehicleNo = extras.getStringExtra("vehicleNo");
        if (mVehicleNo != null)
            mLorryNo.setText(mVehicleNo);
    }

    // Set ActionBar - START
    private void setActionBar() {
        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
        actionBar.show();

//        mToolbar.setLogo(R.drawable.tci_express_logo_main);
//        mToolbar.setTitle("");
//        setSupportActionBar(mToolbar);
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        String userName = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_NAME, "");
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
    // Set ActionBar - STOP

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.etxt_scanning_cust_date:
                int day = cal.get(Calendar.DAY_OF_MONTH);
                int month = cal.get(Calendar.MONTH);
                int year = cal.get(Calendar.YEAR);
                new DatePickerDialog(this, onDateSetListener, year, month, day).show();
                break;

            case R.id.btn_scanning_cust_sticker_view:
                String lorryNo = mLorryNo.getText().toString();
                if (lorryNo.isEmpty() || lorryNo.length() < 5) {
                    Toast.makeText(this, "Please enter valid " + mLorryNo.getHint().toString(), Toast.LENGTH_SHORT).show();
                    mLorryNo.requestFocus();
                    return;
                }
                // Condition - 1
                // If, user selected date from Calendar == current date  => Get data from local DB, else from Server.
                String userSelectedDate = mDate.getText().toString();
                String currDate = Util.mapsCurrentDate();
                if (userSelectedDate.equalsIgnoreCase(currDate)) {
                    // Contains Condition - 2
                    startLocalReportActivity();
                } else {
                    getDataFromServer();
                }
                break;
        }
    }

    private void startLocalReportActivity() {
        // Condition - 2
        // Get data from Local DB, if no data exist then go to server
        new OutscanB2hLocalReportAsync(this, "cust", new DelegateLocalDbResponse() {
            @Override
            public void onDbResponse(ArrayList<StickerLocalReportModel> localReportList) {
                if (!localReportList.isEmpty()) {
                    Intent intent = new Intent(CustomerStickerReportFormActivity.this, StickerOutscanLocalReportActivity.class);
                    intent.putExtra("localDbReport", localReportList);
                    startActivity(intent);
                } else {
//                    String msg = "No data exist in report";
//                    Toast.makeText(CustomerStickerReportFormActivity.this, msg, Toast.LENGTH_SHORT).show();

                    // Getting Data from Server
                    getDataFromServer();
                }
            }
        }).execute();
    }

    private void getDataFromServer() {
        Intent intent = new Intent(CustomerStickerReportFormActivity.this, CustomerStickerReportListActivity.class);
        intent.putExtra("vehicleNo", mVehicleNo);
        intent.putExtra("scanDate", mDate.getText().toString());
        startActivity(intent);
    }

    DatePickerDialog.OnDateSetListener onDateSetListener = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            cal.set(year, month, dayOfMonth);
            String viewDate = showFormattedDate(cal.getTime());
            mDate.setText(viewDate);
        }
    };

    private void setCurrentDate() {
        String currDate = showFormattedDate(cal.getTime());
        mDate.setText(currDate);
    }

    private String showFormattedDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.US);
        return sdf.format(date);
    }
}
