package com.tciexp.ba.user.commons;

import java.util.ArrayList;
import java.util.HashMap;

import com.tciexp.ba.R;
import com.tciexp.ba.tcixps.delevery.FreightCalculatorXPS;


import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

public class TciExpressFreightCalculatorAdapterXPS extends BaseAdapter {

    private Activity activity;
    private ArrayList<HashMap<String, String>> data;
    private static LayoutInflater inflater = null;
    int size, totalStops;

    //  public ImageLoader imageLoader;

    public TciExpressFreightCalculatorAdapterXPS(Activity a, ArrayList<HashMap<String, String>> d, int totalstop) {
        activity = a;
        data = d;
        this.totalStops = totalstop;
        size = data.size();
        inflater = (LayoutInflater) activity.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        //imageLoader=new ImageLoader(activity.getApplicationContext());
    }

    @Override
    public int getCount() {
        // TODO Auto-generated method stub
        return data.size();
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
    public int getItemViewType(int position) {
        // TODO Auto-generated method stub
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // TODO Auto-generated method stub
        View vi = convertView;
        if (convertView == null)
            vi = inflater.inflate(R.layout.freightitem_xps, null);
        //LinearLayout ll=(LinearLayout)vi.findViewById(R.id.llchange);
        TextView third = (TextView) vi.findViewById(R.id.third);
        TextView fourth = (TextView) vi.findViewById(R.id.fourth);
        HashMap<String, String> song = new HashMap<String, String>();
        song = data.get(position);


        third.setBackgroundColor(Color.WHITE);
        fourth.setBackgroundColor(Color.WHITE);
        third.setText(song.get(FreightCalculatorXPS.NAME));
        fourth.setText(song.get(FreightCalculatorXPS.VALUE));

        return vi;
    }


}
