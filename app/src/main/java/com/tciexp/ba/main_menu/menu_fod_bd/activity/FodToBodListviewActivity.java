package com.tciexp.ba.main_menu.menu_fod_bd.activity;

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

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.main_menu.menu_fod_bd.model.FodToBodDocketsModel;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 1/10/2018.
 */

public class FodToBodListviewActivity extends Activity {
    private ListView fodBodListView = null;
    private String baName;
    private FodBodListAdapter adapter = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.generic_listview);

        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.show();

        Intent intent = getIntent();

        @SuppressWarnings("unchecked")
        ArrayList<FodToBodDocketsModel> fodBodList =  (ArrayList<FodToBodDocketsModel>)
                intent.getSerializableExtra("fodBodList");
        baName = intent.getStringExtra("baName");

        fodBodListView = findViewById(R.id.generic_listview);
        adapter = new FodBodListAdapter(this, fodBodList);
        fodBodListView.setAdapter(adapter);

        LinearLayout searchLayout = findViewById(R.id.layout_search);
        SearchView searchView = findViewById(R.id.search_damrage_list);

        TextView heading = findViewById(R.id.txt_generic_heading);
//        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
//        params.setMargins(0,0,0,0);
//        params.gravity = Gravity.CENTER;
//        heading.setLayoutParams(params);
//        heading.setGravity(Gravity.CENTER);
        heading.setText("FOD TO BOD CONVERSION");

        searchView.setOnQueryTextListener(textListener);
        searchView.setOnCloseListener(onCloseListener);
        searchView.setVisibility(View.GONE);
        searchLayout.setVisibility(View.VISIBLE);
    }

    SearchView.OnQueryTextListener textListener = new SearchView.OnQueryTextListener() {
        @Override
        public boolean onQueryTextSubmit(String query) {
            return false;
        }

        @Override
        public boolean onQueryTextChange(String newText) {
            if (adapter != null) {
                adapter.filter(newText);
                adapter.notifyDataSetChanged();
            }
            return false;
        }
    };

    SearchView.OnCloseListener onCloseListener = new SearchView.OnCloseListener() {
        @Override
        public boolean onClose() {
            return false;
        }
    };

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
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

    private static class FodBodListAdapter extends BaseAdapter {
        private ArrayList<FodToBodDocketsModel> fodBodList;
        private ArrayList<FodToBodDocketsModel> searchedFodBodList;
        private Context context;

        private FodBodListAdapter(Context context, ArrayList<FodToBodDocketsModel> fodBodList) {
            this.fodBodList = fodBodList;
            this.searchedFodBodList = fodBodList;
            this.context = context;
        }

        @Override
        public int getCount() {
            return fodBodList.size();
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ListHolder holder;
            if (convertView == null) {
                holder = new ListHolder();
                convertView = LayoutInflater.from(context).inflate(R.layout.menu_fod_to_bod_row, parent, false);
                holder.dwbNo = convertView.findViewById(R.id.txt_fod_dwb_no);
                holder.bkgDate = convertView.findViewById(R.id.txt_fod_bkg_date);
                holder.dlyBrn = convertView.findViewById(R.id.txt_fod_dly_brn);
                holder.cnorName = convertView.findViewById(R.id.txt_fod_booking_cnor);
                holder.cneeName = convertView.findViewById(R.id.txt_fod_booking_cnee);
                holder.totFrt = convertView.findViewById(R.id.txt_fod_tot_frt);
                holder.baCommision = convertView.findViewById(R.id.txt_fod_ba_commision);
                convertView.setTag(holder);
            } else {
                holder = (ListHolder) convertView.getTag();
            }
            FodToBodDocketsModel model = searchedFodBodList.get(position);
            holder.dwbNo.setText(model.getDwbNo());
            holder.bkgDate.setText(model.getBkgDate());
            holder.dlyBrn.setText(model.getDlyBrn());
            holder.cnorName.setText(model.getCnorName());
            holder.cneeName.setText(model.getCneeName());
            holder.totFrt.setText(model.getTotFrt());
            holder.baCommision.setText(model.getBaComission());
            return convertView;
        }

        @Override
        public Object getItem(int position) {
            return position;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        private void filter(String text) {
            String userText = text.toUpperCase();
            if (!userText.isEmpty()) {
                searchedFodBodList = null;
                searchedFodBodList = new ArrayList<>();
                for (FodToBodDocketsModel model : fodBodList) {
                    String dwbNo = model.getDwbNo();
                    if (dwbNo.startsWith(userText)) {
                        searchedFodBodList.add(model);
                    }
                }
            } else {
                searchedFodBodList = fodBodList;
            }
            notifyDataSetChanged();
        }

        private static class ListHolder {
            TextView dwbNo, bkgDate, dlyBrn, cnorName, cneeName, totFrt, baCommision;
        }
    }
}
