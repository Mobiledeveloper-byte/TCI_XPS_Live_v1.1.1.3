package com.tciexp.ba.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tciexp.ba.R;
import com.tciexp.ba.model.CneeData;

import java.util.List;

public class SubCneeAdapter extends RecyclerView.Adapter<SubCneeAdapter.ViewHolder> {
    private List<CneeData> cneeDataList;

    public SubCneeAdapter(List<CneeData> cneeDataList) {
        this.cneeDataList = cneeDataList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_freight_data, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CneeData data = cneeDataList.get(position);
        holder.textView.setText(data.getCneeName());
    }

    @Override
    public int getItemCount() {
        return cneeDataList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public ViewHolder(View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.textView_1);
        }
    }
}

