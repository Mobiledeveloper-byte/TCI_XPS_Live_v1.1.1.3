package com.tciexp.ba.adapter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tciexp.ba.R;
import com.tciexp.ba.model.FreightData;

import java.util.List;

public class FreightDataAdapter extends RecyclerView.Adapter<FreightDataAdapter.ViewHolder> {

    private List<FreightData> dataList;

    public FreightDataAdapter(List<FreightData> dataList) {
        this.dataList = dataList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_freight_data, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
//        FreightData data = dataList.get(position);
//        holder.dwbNoTextView.setText("DWB_NO: " + data.getDwbNo());
//        holder.cneeNameTextView.setText("CNEE_NAME: " + data.getCneeName());
//        holder.stickerTextView.setText("STICKER: " + data.getSticker());
//        holder.scannedTextView.setText("SCANNED: " + data.getScanned());
//        holder.pendingTextView.setText("PENDING: " + data.getPending());
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public void updateData(List<FreightData> newDataList) {
        this.dataList = newDataList;
        notifyDataSetChanged(); // Notify the adapter that the data has changed
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
//        final TextView dwbNoTextView;
//        final TextView cneeNameTextView;
//        final TextView stickerTextView;
//        final TextView scannedTextView;
//        final TextView pendingTextView;

        ViewHolder(View itemView) {
            super(itemView);
//            dwbNoTextView = itemView.findViewById(R.id.dwbNoTextView);
//            cneeNameTextView = itemView.findViewById(R.id.cneeNameTextView);
//            stickerTextView = itemView.findViewById(R.id.stickerTextView);
//            scannedTextView = itemView.findViewById(R.id.scannedTextView);
//            pendingTextView = itemView.findViewById(R.id.pendingTextView);
        }
    }
}
