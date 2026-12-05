package com.tciexp.ba.user.ba.sticker_scanning;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringResponse;
import com.tciexp.ba.user.ba.sticker_scanning.async.OutscanB2hCustomerReportAsync;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 10/22/2018.
 */

public class CustomerStickerReportListActivity extends Activity {
    private String mVehicleNo, mScanDate;
    private ArrayList<ArrayList<NameValueModel>> arrList = null;
    private ListView reportList;
    private SearchView searchView;
    private TextView heading;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.generic_listview);

        setActionBar();
        setReportData();

        searchView = findViewById(R.id.search_damrage_list);
        heading = findViewById(R.id.txt_generic_heading);
        reportList = findViewById(R.id.generic_listview);

        heading.setText("Customer Outscan Report");
        heading.setTextSize(20);
        searchView.setVisibility(View.GONE);
    }

    private void setReportData() {
        // Get extra's
        Intent extras = getIntent();
        mVehicleNo = extras.getStringExtra("vehicleNo");
        mScanDate = extras.getStringExtra("scanDate");

        String imeiNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String baBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE, "");
        String userType = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "");
        String version = Util.APP_VERSION;

        new OutscanB2hCustomerReportAsync(this, new DelegateStringResponse() {
            @Override
            public void apiResponse(String response) {
                // Not needed
            }

            @Override
            public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) {
                if (list == null) {
                    Toast.makeText(CustomerStickerReportListActivity.this, "Null list", Toast.LENGTH_SHORT).show();
                    return;
                }
                arrList = list;
                reportList.setAdapter(new ReportListAdapter(CustomerStickerReportListActivity.this, arrList));
            }
        }, imeiNo, simNo, baBrn, baCode, userType, version, mVehicleNo, mScanDate).execute();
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

    public class ReportListAdapter extends BaseAdapter {
        private Context context;
        private ArrayList<ArrayList<NameValueModel>> reportList;

        public ReportListAdapter(Context context, ArrayList<ArrayList<NameValueModel>> reportList) {
            this.context = context;
            this.reportList = reportList;
        }

        @Override
        public int getCount() {
            return reportList.size();
        }

        @Override
        public Object getItem(int position) {
            return null;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            DlyPerformanceHolder holder = new DlyPerformanceHolder();
            convertView = LayoutInflater.from(CustomerStickerReportListActivity.this).inflate(R.layout.generic_dynamic_name_value_row, parent, false);
            holder.layoutDetails = (LinearLayout) convertView.findViewById(R.id.layout_ba_details);
            holder.baName = (TextView) convertView.findViewById(R.id.txt_dtls_ba_name);
            holder.itemNo = (TextView) convertView.findViewById(R.id.txt_item_number);

            holder.baName.setVisibility(View.GONE);
            holder.itemNo.setVisibility(View.GONE);

            holder.layoutDetails.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);

            holder.layoutDetails.setLayoutParams(params);

            TextView rowCount = new TextView(CustomerStickerReportListActivity.this);
            LinearLayout.LayoutParams paramsCounter = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            paramsCounter.setMargins(30, 0, 0, 0);
            rowCount.setLayoutParams(paramsCounter);
            rowCount.setTextColor(getResources().getColor(R.color.dark_sky_blue));
            rowCount.setText("" + (position + 1));
            holder.layoutDetails.addView(rowCount);

            ArrayList<NameValueModel> mktDetailsList = reportList.get(position);
            for (int i = 0; i < mktDetailsList.size(); i++) {
                NameValueModel model = mktDetailsList.get(i);
                String name = model.getName();
                String value = model.getValue();

                LinearLayout layoutDetailRow = new LinearLayout(CustomerStickerReportListActivity.this);
                layoutDetailRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));

                TextView txtTitle = new TextView(CustomerStickerReportListActivity.this);
                txtTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 40));
//                txtTitle.setBackgroundColor(getResources().getColor(R.color.orange));
                txtTitle.setTextSize(16);
                txtTitle.setText(name);
                txtTitle.setTextColor(getResources().getColor(R.color.grey_row_title));
                layoutDetailRow.addView(txtTitle);

                TextView txtValue = new TextView(CustomerStickerReportListActivity.this);
                txtValue.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 60));
                txtValue.setTextSize(16);
                txtValue.setText(value);
                layoutDetailRow.addView(txtValue);

                holder.layoutDetails.addView(layoutDetailRow);
            }
            return convertView;
        }

        class DlyPerformanceHolder {
            TextView baName, itemNo;        // panNo, city, mobile, branch, emial;
            LinearLayout layoutDetails;
        }

        class ReportListViewHolder {
            private TextView title, value;
        }
    }
}
