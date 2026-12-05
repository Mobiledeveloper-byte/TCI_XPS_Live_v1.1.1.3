package com.tciexp.ba.user.ba.pickup;

import java.util.ArrayList;
import java.util.HashMap;

import com.tciexp.ba.R;

import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.util.Util;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

public class PickupAdapter extends BaseAdapter {
    ArrayList<HashMap<String, String>> array_pickup;
    LayoutInflater layoutInflater;
    Context context;
    String flag;

    public PickupAdapter(Context context, ArrayList<HashMap<String, String>> array, String value) {
        array_pickup = new ArrayList<>();
        array_pickup = array;
        this.context = context;
        layoutInflater = LayoutInflater.from(context);
        flag = value;
        // TODO Auto-generated constructor stub
    }

    @Override
    public int getCount() {
        // TODO Auto-generated method stub
        return array_pickup.size();
    }

    @Override
    public Object getItem(int position) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public long getItemId(int position) {
        // TODO Auto-generated method stub
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // TODO Auto-generated method stub
        ViewHolder viewHolder;
        if (convertView == null) {
            convertView = layoutInflater.inflate(R.layout.item_pick_up,
                    parent, false);
            viewHolder = new ViewHolder();
            viewHolder.docketNo = (TextView) convertView.findViewById(R.id.txt_pickup_docket);
            viewHolder.editImage = (ImageView) convertView.findViewById(R.id.edit_pickup_dockt);
            viewHolder.errorMessage = (TextView) convertView.findViewById(R.id.txt_pickup_error);
            viewHolder.progressBar = (ProgressBar) convertView.findViewById(R.id.progress_pickup_dockt);


        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        try {
            // FOR old and new pickup
            String pickupType = Util.getStringPreferences(context, Util.PREFS_PICKUP_TYPE, "");
            String dwbNo = array_pickup.get(position).get(DBHandler_Delivery.pickup_docketNo);
            if (pickupType.equals("NEW") || dwbNo.isEmpty()) {
                array_pickup.get(position).get(DBHandler_Delivery.KEY_ID);
                String custName = array_pickup.get(position).get(DBHandler_Delivery.PICKUP_CUST_NAME);
                String custCode = array_pickup.get(position).get(DBHandler_Delivery.pickup_CustCode);
                StringBuilder builder = new StringBuilder(custName).append("(").append(custCode).append(")");
                viewHolder.docketNo.setText(builder.toString());
            } else {
                viewHolder.docketNo.setText(array_pickup.get(position).get(DBHandler_Delivery.pickup_docketNo));
            }

            String message = array_pickup.get(position).get(DBHandler_Delivery.pickup_message);
            if (message.equalsIgnoreCase("no")) {
                viewHolder.errorMessage.setText("");
            } else {
                viewHolder.errorMessage.setText(message);
            }
            if (flag.equalsIgnoreCase("edit")) {
                viewHolder.editImage.setVisibility(View.VISIBLE);
                viewHolder.progressBar.setVisibility(View.GONE);
            } else {
                viewHolder.editImage.setVisibility(View.GONE);
                viewHolder.progressBar.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
        }


        return convertView;
    }

    static class ViewHolder {
        ImageView editImage;
        TextView docketNo;
        TextView errorMessage;
        ProgressBar progressBar;
    }

    void Filter() {
        for (int i = 0; i < array_pickup.size(); i++) {
            array_pickup.get(i).put(DBHandler_Delivery.pickup_edit, "upload");
        }
        notifyDataSetChanged();
    }
}
