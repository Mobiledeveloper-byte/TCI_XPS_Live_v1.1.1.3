package com.tciexp.ba.adapter;
//SubDwbAdapter
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tciexp.ba.R;
import com.tciexp.ba.model.DwbData;

import java.util.List;

public class SubDwbAdapter extends RecyclerView.Adapter<SubDwbAdapter.ViewHolder> {
    private List<DwbData> dwbDataList;

    public SubDwbAdapter(List<DwbData> dwbDataList) {
        this.dwbDataList = dwbDataList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_freight_data, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DwbData data = dwbDataList.get(position);
        holder.textView.setText(data.getDwbNo());
    }

    @Override
    public int getItemCount() {
        return dwbDataList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public ViewHolder(View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.textView_1);
        }
    }
}
