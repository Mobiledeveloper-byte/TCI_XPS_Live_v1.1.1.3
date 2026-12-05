package com.tciexp.ba.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tciexp.ba.R;
import com.tciexp.ba.model.BoxData;

import java.util.List;

public class SubBoxAdapter extends RecyclerView.Adapter<SubBoxAdapter.ViewHolder> {
    private List<BoxData> boxDataList;

    public SubBoxAdapter(List<BoxData> boxDataList) {
        this.boxDataList = boxDataList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_freight_data, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BoxData data = boxDataList.get(position);
        holder.textView.setText(data.getBoxSticker());
    }

    @Override
    public int getItemCount() {
        return boxDataList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public ViewHolder(View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.textView_1);
        }
    }
}

