package com.tciexp.ba.user.ba.sticker_scanning;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.user.ba.sticker_scanning.adapter.GenericDynamicAdapter;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringResponse;
import com.tciexp.ba.user.ba.sticker_scanning.async.OutscanB2hReportAsync;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 10/8/2018.
 */

public class StickerOutscanReportSummaryActivity extends Activity implements View.OnClickListener {
    private String mVehicleNo;
    private ListView reportList;
    private String vehicleNo;
    private SearchView searchView;
    private TextView heading;
    private Button mSummaryDetail;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.generic_listview);

        setActionBar();
        searchView = findViewById(R.id.search_damrage_list);
        heading = findViewById(R.id.txt_generic_heading);
        reportList = findViewById(R.id.generic_listview);
        mSummaryDetail = findViewById(R.id.btn_print_all_stickers);

        heading.setText("Outscan Report Summary");
        heading.setTextSize(20);
        searchView.setVisibility(View.GONE);
        mSummaryDetail.setText("Detailed Report");
        mSummaryDetail.setOnClickListener(this);

        Intent extras = getIntent();
        mVehicleNo = extras.getStringExtra("vehicleNo");

        setReportData();
    }

    private void setReportData() {
        Intent intent = getIntent();

        final ArrayList<ArrayList<NameValueModel>> outscanReportLst = (ArrayList<ArrayList<NameValueModel>>)
                intent.getSerializableExtra("reportDetail");
        if (outscanReportLst == null || outscanReportLst.size() < 1) {
            Toast.makeText(this, "No report Summary found", Toast.LENGTH_SHORT).show();
            return;
        }
        mSummaryDetail.setVisibility(View.VISIBLE);
        reportList.setAdapter(new GenericDynamicAdapter(this, outscanReportLst));
    }


    /************* ActionBar - START *****************/

    private void setActionBar() {
        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        String baName = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_NAME, "");
        menu.add(baName).setShowAsAction(1);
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
    /************* ActionBar - END *****************/

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_print_all_stickers:
                onSummaryDetailsClick();
                break;
        }
    }

    private void onSummaryDetailsClick() {
        if (mVehicleNo == null) {
            Toast.makeText(this, "Vehicle No. not found!", Toast.LENGTH_SHORT).show();
            return;
        }
        String imeiNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String baBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE, "");
        String userType = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "");
        String version = Util.APP_VERSION;

        new OutscanB2hReportAsync(this, new DelegateStringResponse() {
            @Override
            public void apiResponse(String response) {
                // No need
            }

            @Override
            public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) {
                if (list != null && !list.isEmpty()) {
                    Intent intent = new Intent(StickerOutscanReportSummaryActivity.this,
                            StickerOutscanReportActivity.class);
                    intent.putExtra("reportDetail", list);
                    intent.putExtra("vehicleNo", mVehicleNo);
                    startActivity(intent);
                } else {
                    Toast.makeText(StickerOutscanReportSummaryActivity.this, "Report data does not exist", Toast.LENGTH_SHORT).show();
                }
            }
        }, imeiNo, simNo, baBrn, baCode, userType, version, mVehicleNo).execute();
    }
}
