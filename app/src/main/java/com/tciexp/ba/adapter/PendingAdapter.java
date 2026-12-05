package com.tciexp.ba.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tciexp.ba.R;
import com.tciexp.ba.model.FreightData;

import java.util.List;

public class PendingAdapter extends RecyclerView.Adapter<PendingAdapter.ViewHolder> {
    private List<FreightData> dataList;
    private OnItemClickListener listener;
    private String selectedDate; // Store the selected date

    public interface OnItemClickListener {
        void onItemClick(String dwbNo, String date);
    }

    public PendingAdapter(List<FreightData> dataList, OnItemClickListener listener, String selectedDate) {
        this.dataList = dataList;
        this.listener = listener;
        this.selectedDate = selectedDate;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_view3, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FreightData data = dataList.get(position);
        String displayText = data.getPending();
        holder.textView.setText(displayText);
        holder.bind(data.getDwbNo(), listener, selectedDate);
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public ViewHolder(View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.textView_3);
        }

        public void bind(final String dwbNo, final OnItemClickListener listener, final String date) {
            itemView.setOnClickListener(v -> listener.onItemClick(dwbNo, date));
        }
    }
}
