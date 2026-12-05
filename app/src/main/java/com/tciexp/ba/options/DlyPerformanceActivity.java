package com.tciexp.ba.options;

import android.app.ActionBar;
import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputType;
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


import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.options.model.BaPerformanceNameValModel;
import com.tciexp.ba.options.model.BaPerformanceSeparatorModel;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 1/16/2018.
 */

public class DlyPerformanceActivity extends Activity {
    private ListView dlyPerformanceList;
    private DlyPerformanceListAdapter adapter;
    private SearchView searchBaDetails;
    private TextView heading;
    private ArrayList<ArrayList<BaPerformanceNameValModel>> performanceList;
    private String branchCode;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.generic_listview);

        dlyPerformanceList = (ListView) findViewById(R.id.generic_listview);

        searchBaDetails = (SearchView) findViewById(R.id.search_damrage_list);
        searchBaDetails.setInputType(InputType.TYPE_CLASS_TEXT);
//        searchBaDetails.setQueryHint("Search BA Name");
        searchBaDetails.setOnSearchClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                heading.setText("");
            }
        });
        searchBaDetails.setOnCloseListener(onCloseListener);
        searchBaDetails.setOnQueryTextListener(queryTextListener);

        heading = (TextView) findViewById(R.id.txt_generic_heading);
//        heading.setText("Search BA Name");

        setCustomActionBar();

        // Get Extras (Redirected from BaDataMainMenuActivity)
//        Intent extras = getIntent();
//        String baCode = extras.getStringExtra(AppConstants.LOC_BA_CODE);
//        String brnCode = extras.getStringExtra(AppConstants.LOC_BRANCH_CODE);
//        String imeiNo = extras.getStringExtra(AppConstants.LOC_IMEI_NO);

//        ArrayList<BaPerformanceSeparatorModel> performanceList = (ArrayList<BaPerformanceSeparatorModel>) getIntent().getSerializableExtra("baPerformanceList");
//        adapter = new DlyPerformanceListAdapter(performanceList);

        performanceList = (ArrayList<ArrayList<BaPerformanceNameValModel>>)
                getIntent().getSerializableExtra("baPerformanceList");
        adapter = new DlyPerformanceListAdapter(performanceList);
        dlyPerformanceList.setAdapter(adapter);

        branchCode = getIntent().getStringExtra("branchCode");

        heading.setText(new StringBuilder(branchCode).append("  (").append(performanceList.size()).append(")"));

        // optionType -> Vehicle wise = VH, Ba wise = BA
        String optionType = getIntent().getStringExtra("optionType");
        if (optionType.equals("VH")) {
            searchBaDetails.setVisibility(View.VISIBLE);
            searchBaDetails.setQueryHint("Search Vehicle No.");
        } else if (optionType.equals("BA")){
            searchBaDetails.setVisibility(View.GONE);
        }
    }

    // Start -- Set title bar
    private void setCustomActionBar() {
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowTitleEnabled(false);
            actionBar.setIcon(R.drawable.tci_express_logo_main);
            actionBar.setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.white)));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        String userName = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_NAME, "");
        menu.add(userName).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    // END -- TITLEBAR set

    SearchView.OnQueryTextListener queryTextListener = new SearchView.OnQueryTextListener() {
        @Override
        public boolean onQueryTextSubmit(String query) {
            return false;
        }

        @Override
        public boolean onQueryTextChange(String newText) {
            adapter.filter(newText);
            return false;
        }
    };

    SearchView.OnCloseListener onCloseListener = new SearchView.OnCloseListener() {
        @Override
        public boolean onClose() {
//            heading.setText("Search Vehicle No.");
            if (branchCode != null && performanceList != null) {
                heading.setText(new StringBuilder(branchCode).append("  (").append(performanceList.size()).append(")"));
            }
            return false;
        }
    };


    ////////////////////////////////////////////

    public class DlyPerformanceListAdapter extends BaseAdapter {
//        private ArrayList<BaPerformanceSeparatorModel> performanceList;
//        private ArrayList<BaPerformanceSeparatorModel> filteredList;

        ArrayList<ArrayList<BaPerformanceNameValModel>> performanceList;
        ArrayList<ArrayList<BaPerformanceNameValModel>> filteredList;

        private DlyPerformanceListAdapter(ArrayList<ArrayList<BaPerformanceNameValModel>> performanceList) {
            this.performanceList = performanceList;
            this.filteredList = performanceList;
        }

        @Override
        public int getCount() {
            return filteredList.size();
        }

        @Override
        public Object getItem(int position) {
            return filteredList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            DlyPerformanceHolder holder;

            holder = new DlyPerformanceHolder();
            convertView = LayoutInflater.from(DlyPerformanceActivity.this).inflate(R.layout.ba_data_ba_details_row, parent, false);
            holder.layoutDetails = (LinearLayout) convertView.findViewById(R.id.layout_ba_details);
            holder.baName = (TextView) convertView.findViewById(R.id.txt_dtls_ba_name);

            ArrayList<BaPerformanceNameValModel> performanceLst = filteredList.get(position);
            for (int i = 0; i < performanceLst.size(); i++) {
                BaPerformanceNameValModel model = performanceLst.get(i);
                String name = model.getName();
                String value = model.getValue();
                if (name.equals("BA Name")) {
                    holder.baName.setText(value);
                } else {
                    LinearLayout layoutDetailRow = new LinearLayout(DlyPerformanceActivity.this);
                    layoutDetailRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT));

                    TextView txtTitle = new TextView(DlyPerformanceActivity.this);
                    txtTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 50));
//                txtTitle.setBackgroundColor(getResources().getColor(R.color.orange));
                    txtTitle.setTextSize(12);
                    txtTitle.setText(name);
                    txtTitle.setTextColor(getResources().getColor(R.color.grey_row_title));
//                    txtTitle.setGravity(Gravity.CENTER);
                    layoutDetailRow.addView(txtTitle);

                    TextView txtValue = new TextView(DlyPerformanceActivity.this);
                    txtValue.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 50));
                    txtValue.setTextSize(12);
                    txtValue.setText(value);
//                    txtValue.setGravity(Gravity.CENTER);
                    layoutDetailRow.addView(txtValue);

                    holder.layoutDetails.addView(layoutDetailRow);
                }
            }

            return convertView;
        }

        private void filter(String text) {
            text = text.toUpperCase();

            if (!text.isEmpty()) {
                filteredList = null;
                filteredList = new ArrayList<>();

                for (int i = 0; i < performanceList.size(); i++) {
                    ArrayList<BaPerformanceNameValModel> performanceLst = performanceList.get(i);
                    for (int j = 0; j < performanceLst.size(); j++) {
                        String name = performanceLst.get(j).getName();
                        String val = performanceLst.get(j).getValue();
                        if (name.toUpperCase().equalsIgnoreCase("Vehicle No.")) {
                            if (val.contains(text)) {
                                filteredList.add(performanceLst);
                            }
                        }
                    }
                }
            } else {
                filteredList = performanceList;
            }
            notifyDataSetChanged();
        }

//        private void filterOld(String text) {
//            text = text.toUpperCase();
//            filteredList = null;
//            filteredList = new ArrayList<>();
//
//            if (!text.isEmpty()) {
//                for (BaPerformanceSeparatorModel model : performanceList) {
//                    if (model.getBaName().toUpperCase().contains(text)) {
//                        filteredList.add(model);
//                    }
//                }
//            } else {
//                filteredList = performanceList;
//                notifyDataSetChanged();
//            }
//            notifyDataSetChanged();
//        }

        class DlyPerformanceHolder {
            TextView baName, baCode, challanDate, lorryName, driverName, totDwb, dlyDwb, undlyDwb, baPerformance;
            TextView tBaName, tBaCode, tChallanDate, tLorryNo, tDriverName, tTotDwb, tDlyDwb, tUndlyDwb, tBaPerformance;
            LinearLayout lastLayout;

            TextView titleExtra1, titleExtra2, titleExtra3, titleExtra4, titleExtra5, titleExtra6;
            TextView extra1, extra2, extra3, extra4, extra5, extra6;
            LinearLayout llExtra1, llExtra2, llExtra3, llExtra4, llExtra5, llExtra6;

            LinearLayout layoutDetails;
        }
    }


    ////////////////////////////////////////


    /**
     * Set Dly performance data
     */
    public class DlyPerformanceListAdapte extends BaseAdapter {
        private ArrayList<BaPerformanceSeparatorModel> performanceList;
        private ArrayList<BaPerformanceSeparatorModel> filteredList;

        public DlyPerformanceListAdapte(ArrayList<BaPerformanceSeparatorModel> performanceList) {
            this.performanceList = performanceList;
            this.filteredList = performanceList;
        }

        @Override
        public int getCount() {
            return filteredList.size();
        }

        @Override
        public Object getItem(int position) {
            return filteredList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            DlyPerformanceHolder holder;
            if (convertView == null) {
                holder = new DlyPerformanceHolder();
                convertView = LayoutInflater.from(DlyPerformanceActivity.this).inflate(R.layout.ba_data_ba_performance_row, parent, false);
                holder.baName = (TextView) convertView.findViewById(R.id.txt_p_ba_name);
                holder.baCode = (TextView) convertView.findViewById(R.id.txt_p_ba_code);
                holder.challanDate = (TextView) convertView.findViewById(R.id.txt_p_challan_date);
                holder.lorryName = (TextView) convertView.findViewById(R.id.txt_p_lorry_name);
                holder.driverName = (TextView) convertView.findViewById(R.id.txt_p_driver_name);
                holder.totDwb = (TextView) convertView.findViewById(R.id.txt_p_tot_dwb);
                holder.dlyDwb = (TextView) convertView.findViewById(R.id.txt_p_tot_dly);
                holder.undlyDwb = (TextView) convertView.findViewById(R.id.txt_p_undly_dwb);
                holder.baPerformance = (TextView) convertView.findViewById(R.id.txt_p_ba_performance);
                convertView.setTag(holder);
            } else {
                holder = (DlyPerformanceHolder) convertView.getTag();
            }


            BaPerformanceSeparatorModel model = filteredList.get(position);

//            holder.baName.setText(model.getBaName());
//            holder.challanDate.setText(model.getChallanDate());
//            holder.lorryName.setText(model.getLorryNo());
//            holder.driverName.setText(model.getDriverName());
//            holder.totDwb.setText(model.getTotDwb());
//            holder.dlyDwb.setText(model.getTotDly());
//            holder.undlyDwb.setText(model.getTotUndly());
//            holder.baPerformance.setText(model.getBaPerformance());

            return convertView;
        }

        private void filter(String text) {
            text = text.toUpperCase();

//            filteredList = null;
//            filteredList = new ArrayList<>();
//
//            if (!text.isEmpty()) {
//                for (BaPerformanceSeparatorModel model : performanceList) {
//                    if (model.getBaName().toUpperCase().contains(text)) {
//                        filteredList.add(model);
//                    }
//                }
//            } else {
//                filteredList = performanceList;
//                notifyDataSetChanged();
//            }
//            notifyDataSetChanged();
        }

        class DlyPerformanceHolder {
            TextView baName, baCode, challanDate, lorryName, driverName, totDwb, dlyDwb, undlyDwb, baPerformance;
        }
    }
}
