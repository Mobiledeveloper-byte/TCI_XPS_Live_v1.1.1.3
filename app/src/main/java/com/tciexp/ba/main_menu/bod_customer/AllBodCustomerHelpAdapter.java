package com.tciexp.ba.main_menu.bod_customer;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.tciexp.ba.R;
import com.tciexp.ba.main_menu.bod_customer.model.BodCustomerModel;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 1/30/2018.
 */

public class AllBodCustomerHelpAdapter extends BaseAdapter{
    private ArrayList<BodCustomerModel> bodCustomerList;
    private ArrayList<BodCustomerModel> searchedCustomerList;
    private Context context;

    public AllBodCustomerHelpAdapter(Context context, ArrayList<BodCustomerModel> bodCustomerList) {
        this.context = context;
        this.bodCustomerList = bodCustomerList;
        this.searchedCustomerList = bodCustomerList;
    }

    @Override
    public int getCount() {
        return searchedCustomerList.size();
    }

    @Override
    public Object getItem(int position) {
        return position;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        BodCustomerViewholder holder;
        if (convertView == null) {
            holder = new BodCustomerViewholder();
            convertView = LayoutInflater.from(context).inflate(R.layout.alert_pickup_customers_row, parent, false);
            holder.custCode = convertView.findViewById(R.id.txt_customer_id);
            holder.custName = convertView.findViewById(R.id.txt_customer_name);
            holder.custMob = convertView.findViewById(R.id.txt_customer_tbb);
            holder.custGstin = convertView.findViewById(R.id.txt_customer_gstin);
            convertView.setTag(holder);
        } else {
            holder = (BodCustomerViewholder) convertView.getTag();
        }

        BodCustomerModel model = searchedCustomerList.get(position);
        holder.custCode.setText(model.getCustCode());
        holder.custName.setText(model.getCustName());
        holder.custGstin.setText(model.getCustGstin());
        holder.custMob.setVisibility(View.GONE);
//        holder.custMob.setText();
        return convertView;
    }

    public void filter(String text) {
        String userSearch = text.toUpperCase();
        if (!userSearch.isEmpty()) {
            searchedCustomerList = null;
            searchedCustomerList = new ArrayList<>();
            for (BodCustomerModel model : bodCustomerList) {
                if (model.getCustName().toUpperCase().startsWith(userSearch)) {
                    searchedCustomerList.add(model);
                }
            }
        } else {
            searchedCustomerList = bodCustomerList;
        }
        notifyDataSetChanged();
    }

    class BodCustomerViewholder {
        TextView custCode, custName, custMob,custGstin;
    }
}
