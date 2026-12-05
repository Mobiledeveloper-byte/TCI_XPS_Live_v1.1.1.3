package com.tciexp.ba.user.ba.sticker_scanning.adapter;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tciexp.ba.R;
import com.tciexp.ba.model.NameValueModel;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 10/8/2018.
 */

public class GenericDynamicAdapter extends BaseAdapter {
    private Context context;
    private ArrayList<ArrayList<NameValueModel>> reportList;

    public GenericDynamicAdapter(Context context, ArrayList<ArrayList<NameValueModel>> reportList) {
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
        convertView = LayoutInflater.from(context).inflate(R.layout.generic_dynamic_name_value_row, parent, false);
        holder.layoutDetails = (LinearLayout) convertView.findViewById(R.id.layout_ba_details);
        holder.baName = (TextView) convertView.findViewById(R.id.txt_dtls_ba_name);
        holder.itemNo = (TextView) convertView.findViewById(R.id.txt_item_number);

        holder.baName.setVisibility(View.GONE);
        holder.itemNo.setVisibility(View.GONE);

        holder.layoutDetails.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);

        holder.layoutDetails.setLayoutParams(params);

        TextView rowCount = new TextView(context);
        LinearLayout.LayoutParams paramsCounter = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        paramsCounter.setMargins(30, 0, 0, 0);
        rowCount.setLayoutParams(paramsCounter);
        rowCount.setTextColor(context.getResources().getColor(R.color.dark_sky_blue));
        rowCount.setText("" + (position + 1));

        // ROWCOUNT visibility - Currently GONE
        rowCount.setVisibility(View.GONE);
        holder.layoutDetails.addView(rowCount);

        ArrayList<NameValueModel> mktDetailsList = reportList.get(position);
        for (int i = 0; i < mktDetailsList.size(); i++) {
            NameValueModel model = mktDetailsList.get(i);
            String name = model.getName();
            String value = model.getValue();

            LinearLayout layoutDetailRow = new LinearLayout(context);
            layoutDetailRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            TextView txtTitle = new TextView(context);
            txtTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 40));
//                txtTitle.setBackgroundColor(getResources().getColor(R.color.orange));
            txtTitle.setTextSize(16);
            txtTitle.setText(name);
            txtTitle.setTextColor(context.getResources().getColor(R.color.grey_row_title));
            layoutDetailRow.addView(txtTitle);

            TextView txtValue = new TextView(context);
            txtValue.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 60));
            txtValue.setTextSize(16);
            txtValue.setText(value);
            layoutDetailRow.addView(txtValue);

            // Underline - because this is docket number
//            if (i == 0) {
//                txtValue.setTextColor(context.getResources().getColor(R.color.dark_sky_blue));
//                txtValue.setPaintFlags(txtValue.getPaintFlags()| Paint.UNDERLINE_TEXT_FLAG);
//            }
            if(i == mktDetailsList.size() - 2) {
                if (!value.equals("0")) {
                    txtValue.setTypeface(Typeface.DEFAULT_BOLD);
                    txtValue.setTextColor(context.getResources().getColor(R.color.red));
                }
            }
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