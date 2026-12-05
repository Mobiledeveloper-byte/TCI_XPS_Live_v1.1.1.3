package com.tciexp.ba.user.ba.sticker_scanning;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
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
import com.tciexp.ba.user.ba.sticker_scanning.async.OutscanB2hReportDetailAsync;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 9/25/2018.
 */

public class StickerOutScanReportDetailActivity extends Activity{
    private ArrayList<ArrayList<NameValueModel>> arrList = null;
    private ListView reportList;
    private SearchView searchView;
    private TextView heading;
    private String vehicleNo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.generic_listview);

        setActionBar();
        searchView = findViewById(R.id.search_damrage_list);
        heading = findViewById(R.id.txt_generic_heading);
        reportList = findViewById(R.id.generic_listview);

        heading.setText("Outscan Report Detail");
        heading.setTextSize(20);
        searchView.setVisibility(View.GONE);

        setReportData();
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

    private void setReportData() {
        Intent intent = getIntent();
        vehicleNo = intent.getStringExtra("vehicleNo");
        String docketNo = intent.getStringExtra("docketNo");

        String imeiNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String baBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE, "");
        String userType = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "");
        String version = Util.APP_VERSION;

        new OutscanB2hReportDetailAsync(this, new DelegateStringResponse() {
            @Override
            public void apiResponse(String response) {
                // Not needed
            }

            @Override
            public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) {
                if (list == null) {
                    Toast.makeText(StickerOutScanReportDetailActivity.this, "Null list", Toast.LENGTH_SHORT).show();
                    return;
                }
                arrList = list;
                reportList.setAdapter(new ReportListAdapter(StickerOutScanReportDetailActivity.this, arrList));
            }
        }, imeiNo, simNo, baBrn, baCode, userType, version, vehicleNo, docketNo).execute();
    }


    private void onItemClickHelper(String docketNo) {

    }


    private void dummyReportDetail() {
        ArrayList<ArrayList<NameValueModel>> report = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            ArrayList<NameValueModel> modelLst = new ArrayList<>();
            for (int j = 0; j < 4; j++) {
                NameValueModel model = new NameValueModel("Dynamic_key", "Dyncamic_val");
                modelLst.add(model);
            }
            report.add(modelLst);
        }
        reportList.setAdapter(new ReportListAdapter(this, report));
    }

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
            convertView = LayoutInflater.from(StickerOutScanReportDetailActivity.this).inflate(R.layout.generic_dynamic_name_value_row, parent, false);
            holder.layoutDetails = (LinearLayout) convertView.findViewById(R.id.layout_ba_details);
            holder.baName = (TextView) convertView.findViewById(R.id.txt_dtls_ba_name);
            holder.itemNo = (TextView) convertView.findViewById(R.id.txt_item_number);

            holder.baName.setVisibility(View.GONE);
            holder.itemNo.setVisibility(View.GONE);

            holder.layoutDetails.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);

            holder.layoutDetails.setLayoutParams(params);

            TextView rowCount = new TextView(StickerOutScanReportDetailActivity.this);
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

                LinearLayout layoutDetailRow = new LinearLayout(StickerOutScanReportDetailActivity.this);
                layoutDetailRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));

                TextView txtTitle = new TextView(StickerOutScanReportDetailActivity.this);
                txtTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 40));
//                txtTitle.setBackgroundColor(getResources().getColor(R.color.orange));
                txtTitle.setTextSize(16);
                txtTitle.setText(name);
                txtTitle.setTextColor(getResources().getColor(R.color.grey_row_title));
                layoutDetailRow.addView(txtTitle);

                TextView txtValue = new TextView(StickerOutScanReportDetailActivity.this);
                txtValue.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 60));
                txtValue.setTextSize(16);
                txtValue.setText(value);

                if (value.equalsIgnoreCase("Y")) {
                    txtValue.setTextColor(getResources().getColor(R.color.green));
                    txtValue.setTypeface(Typeface.DEFAULT_BOLD);
                } else if (value.equalsIgnoreCase("N")) {
                    txtValue.setTextColor(getResources().getColor(R.color.red));
                    txtValue.setTypeface(Typeface.DEFAULT_BOLD);
                }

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
