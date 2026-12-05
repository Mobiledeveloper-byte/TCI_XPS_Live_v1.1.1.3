package com.tciexp.ba.user.ba.split_sync;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.tciexp.ba.R;

import java.util.List;


/**
 * Created by ankur on 8/1/17.
 */

public class SyncOptionAdaptor extends RecyclerView.Adapter<SyncOptionAdaptor.SyncViewHolder> {

    private List<SyncOption> syncOptionList;
    private Context mContext;

    public SyncOptionAdaptor(List<SyncOption> syncOptionList, Context mContext) {

        this.syncOptionList = syncOptionList;
        this.mContext = mContext;
    }

    @Override
    public SyncViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.sync_option_row, parent, false);
        return new SyncViewHolder(view);
    }

    @Override
    public void onBindViewHolder(SyncViewHolder holder, final int position) {
        holder.tvOptionName.setText(syncOptionList.get(position).getName());
        holder.chOptionCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                syncOptionList.get(position).setChecked(isChecked);
                Log.d("IsChecked", "--> " + isChecked);
            }
        });


    }

    @Override
    public int getItemCount() {
        return syncOptionList.size();
    }

    public class SyncViewHolder extends RecyclerView.ViewHolder {
        TextView tvOptionName;
        CheckBox chOptionCheck;

        public SyncViewHolder(View itemView) {
            super(itemView);
            tvOptionName = (TextView) itemView.findViewById(R.id.sync_row_text);
            chOptionCheck = (CheckBox) itemView.findViewById(R.id.ch_sync_option);
        }
    }
}
