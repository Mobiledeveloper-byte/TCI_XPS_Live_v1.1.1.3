package com.tciexp.ba.user.ba.pickup.adapter;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.App;
import com.tciexp.ba.user.ba.pickup.PrintStickerFragment;
import com.tciexp.ba.user.ba.pickup.PrintStickerWiseListActivity;
import com.tciexp.ba.user.ba.pickup.model.PrintSoftStickersListModel;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;

public class PrintStickerAdapter extends BaseAdapter implements Filterable {
    private Context context;
    private ArrayList<PrintSoftStickersListModel> stickersData;
    private ArrayList<PrintSoftStickersListModel> stickersDataFilter;
    private ProgressDialog printOneStickerPd;
    PrintStickerWiseListActivity printStickerWiseListActivity = new PrintStickerWiseListActivity();

    public PrintStickerAdapter(Context context, ArrayList<PrintSoftStickersListModel> stickerData) {
        this.context = context;
        this.stickersData = stickerData;
        stickersDataFilter = new ArrayList<>(stickersData);
    }

    @Override
    public int getCount() {
        return stickersData.size();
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
    public View getView(final int position, View convertView, ViewGroup parent) {
        final StickerItemHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.sticker_print_row, null);
            holder = new PrintStickerAdapter.StickerItemHolder();
            holder.date = convertView.findViewById(R.id.txt_sticker_date);
            holder.time = convertView.findViewById(R.id.txt_sticker_time);
            holder.stickerNo = convertView.findViewById(R.id.txt_sticker_no);
            holder.docketNo = convertView.findViewById(R.id.txt_sticker_dwb_no);
            holder.printBtn = convertView.findViewById(R.id.btn_print_sticker);
            convertView.setTag(holder);
        } else {
            holder = (PrintStickerAdapter.StickerItemHolder) convertView.getTag();
        }
        holder.stickerNo.setText(stickersData.get(position).getStickerNo());
        holder.docketNo.setText(stickersData.get(position).getDocketNo());
        holder.date.setText(stickersData.get(position).getDateOnly());
        holder.time.setText(stickersData.get(position).getTimeOnly());
        holder.printBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                    holder.printBtn.setEnabled(false);
//                    holder.printBtn.setBackgroundColor(getResources().getColor(R.color.btn_disabled));

                if (!((App)context.getApplicationContext()).isPrinterConnected()) {
                    // This is for Printer connection
                    printStickerWiseListActivity.startStickerFragment();
                } else {
                    // Show Progress
                    final ProgressDialog pd = Util.showProgressDialog(context);

                    // Print one sticker
                    Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (!((App)context.getApplicationContext()).isPrinterConnected()) {
                                // This is for Printer connection
                                printStickerWiseListActivity.startStickerFragment();
                            } else {
                                printCurrentSticker(stickersData.get(position));

                            }
                            // Dismiss Progress
                            Util.dismissProgressDialog(pd);
                        }
                    }, 5000);
                }
            }
        });
        return convertView;
    }

    @Override
    public Filter getFilter() {
        return exampleFilter;
    }

    private Filter exampleFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            ArrayList<PrintSoftStickersListModel> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(stickersDataFilter);
            } else {
                String val[]= constraint.toString().split(",");
                int fromLength = Integer.parseInt(val[0]);
                int toLength = Integer.parseInt(val[1]);
                for (int i = fromLength-1; i < toLength; i++) {
                    filteredList.add(stickersDataFilter.get(i));

                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }
        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            stickersData.clear();
            stickersData.addAll((ArrayList) results.values);
            notifyDataSetChanged();
        }
    };

    public class StickerItemHolder {
        private TextView date, time, stickerNo, docketNo;
        private Button printBtn;
    }

    private void   printCurrentSticker(PrintSoftStickersListModel model) {
        // Wait before printing, because of Connection status update in BroadcastReceiver
//            waitForConnectionStatusBeforePrinting();

        printOneStickerPd = new ProgressDialog(context);
        printOneStickerPd.setCancelable(false);
        printOneStickerPd.setMessage("Printing All Stickers..");
        printOneStickerPd.setCanceledOnTouchOutside(false);
        printOneStickerPd.show();

        ArrayList<PrintSoftStickersListModel> oneSticker = new ArrayList<>();
        oneSticker.add(model);

        String jsonSticker = printStickerWiseListActivity.getJsonStickersPkts(oneSticker).toString();
        String dwbNo = model.getDocketNo();
        String fromBrn = model.getFromBrn();
        String toBrn = model.getToBrn();
        String date = model.getDateOnly();
        String cust = model.getCustNme();

        new PrintStickerFragment.GenerateDocketBookingSlip("",dwbNo, date, fromBrn, toBrn,cust, jsonSticker, ((Activity)context)).execute();

        printOneStickerPd.dismiss();
    }
}