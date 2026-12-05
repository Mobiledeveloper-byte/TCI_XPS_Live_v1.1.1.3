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
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.user.ba.sticker_scanning.model.StickerLocalReportModel;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 9/26/2018.
 */

public class StickerOutscanLocalReportActivity extends Activity {
    private ListView reportList;
    private String vehicleNo;
    private SearchView searchView;
    private TextView heading;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.generic_listview);

        setActionBar();
        searchView = findViewById(R.id.search_damrage_list);
        heading = findViewById(R.id.txt_generic_heading);
        reportList = findViewById(R.id.generic_listview);

        heading.setText("Outscan Local DB Report");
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

        ArrayList<StickerLocalReportModel> localDbReportLst = (ArrayList<StickerLocalReportModel>)
                intent.getSerializableExtra("localDbReport");
        reportList.setAdapter(new ReportListAdapter(this, localDbReportLst));
    }

    public class ReportListAdapter extends BaseAdapter {
        private ArrayList<StickerLocalReportModel> localReportList;
        private Context context;

        public ReportListAdapter(Context context, ArrayList<StickerLocalReportModel> localReportList) {
            this.context = context;
            this.localReportList = localReportList;
        }

        @Override
        public int getCount() {
            return localReportList.size();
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
            LocalDbReportViewHolder holder;
            if (convertView == null) {
                holder = new LocalDbReportViewHolder();
                convertView = LayoutInflater.from(context)
                        .inflate(R.layout.outscan_local_db_report_row, parent, false);
                holder.stickerNo = convertView.findViewById(R.id.txt_outscan_local_db_sticker);
                holder.scanFlag = convertView.findViewById(R.id.txt_outscan_local_db_scan_flag);
                holder.localReportCount = convertView.findViewById(R.id.txt_local_report_number);
                convertView.setTag(holder);
            }
            holder = (LocalDbReportViewHolder) convertView.getTag();

            StickerLocalReportModel model = localReportList.get(position);
            holder.stickerNo.setText("" + model.getStickerNo());
            holder.scanFlag.setText("" + model.getStickerFlag());
            holder.localReportCount.setText("" + (position + 1));
            return convertView;
        }

        class LocalDbReportViewHolder {
            private TextView stickerNo, scanFlag, localReportCount;
        }
    }
}
