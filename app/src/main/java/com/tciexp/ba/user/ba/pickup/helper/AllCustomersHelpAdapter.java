package com.tciexp.ba.user.ba.pickup.helper;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.tciexp.ba.R;
import com.tciexp.ba.tab.pager.Cust_Code_ID;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by IT_NAVDEEP on 10/10/2017.
 */

public class AllCustomersHelpAdapter extends BaseAdapter {
    private Context context;
    private List<Cust_Code_ID> allCusts;
    private List<Cust_Code_ID> searchedList;

    public AllCustomersHelpAdapter(Context context, List<Cust_Code_ID> allCusts) {
        this.context = context;
        this.allCusts = allCusts;
        this.searchedList = allCusts;
    }

    @Override
    public int getCount() {
//        return 25;
        return searchedList.size();
    }

    @Override
    public Object getItem(int position) {
//        return "9999999";
        return searchedList.get(position);
//        return allCusts.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        CustomerHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.alert_pickup_customers_constraint_row, parent, false);

            holder = new CustomerHolder();
            holder.custId = (TextView) convertView.findViewById(R.id.txt_customer_id);
            holder.custName = (TextView) convertView.findViewById(R.id.txt_customer_name);
            holder.custTbb = (TextView) convertView.findViewById(R.id.txt_customer_tbb);
            convertView.setTag(holder);
        } else {
            holder = (CustomerHolder) convertView.getTag();
        }
        holder.custId.setText(searchedList.get(position).getCustCode());
        holder.custName.setText(searchedList.get(position).getCustName());
        holder.custTbb.setText(searchedList.get(position).getCustTbbFlag());
        return convertView;
    }

    private class CustomerHolder {
        TextView custId, custName, custTbb;
    }

    public void filter(String text) {
        if (!text.isEmpty()) {
            ArrayList<Cust_Code_ID> temp = new ArrayList<>();
            text = text.toUpperCase();

            for (Cust_Code_ID cust : allCusts) {
                String custName = cust.getCustName().toUpperCase();
                String custCode = cust.getCustCode().toUpperCase();
                if (custName.contains(text)) {
                    temp.add(cust);
                }else if(custCode.contains(text)){
                    temp.add(cust);
                }
            }
            updateList(temp);
        } else {
            if (allCusts != null) {
                updateList(allCusts);
            }
        }
    }

    public List<Cust_Code_ID> getSearchList() {
        return searchedList;
    }

    public void updateList(List<Cust_Code_ID> list){
        if (list != null) {
            searchedList = list;
        }
        notifyDataSetChanged();
    }



}
