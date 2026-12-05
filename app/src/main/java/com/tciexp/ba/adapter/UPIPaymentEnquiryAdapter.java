package com.tciexp.ba.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tciexp.ba.R;
import com.tciexp.ba.model.UPIPaymentEnquiryModel;

import java.util.ArrayList;

public class UPIPaymentEnquiryAdapter extends RecyclerView.Adapter<UPIPaymentEnquiryAdapter.ViewHolder> {
    private ArrayList<UPIPaymentEnquiryModel> taskModels;
    private Context context;

    public UPIPaymentEnquiryAdapter(Context context, ArrayList<UPIPaymentEnquiryModel> taskModels){
        this.context = context;
        this.taskModels = taskModels;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.upi_payment_enquery_item,parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UPIPaymentEnquiryAdapter.ViewHolder holder, int position) {
        UPIPaymentEnquiryModel data = taskModels.get(position);
        try{
            holder.amount.setText("Amount: "+data.getBILL_AMT());
            holder.bill_no.setText("Bill No: "+data.getBILL_NO());
            if(data.getSTATUS().equals("SUCCESS")){
                holder.status.setTextColor(Color.parseColor("#006400"));
            }else if(data.getSTATUS().equals("Not Received")){
                holder.status.setTextColor(Color.parseColor("#DC143C"));
            }else {
                holder.status.setTextColor(Color.parseColor("#000"));
            }
            holder.status.setText("Status: "+data.getSTATUS());
            holder.branch_code.setText("Branch: "+data.getBRANCH_CODE());
            holder.branch_date.setText("Bill Date: "+data.getBILL_DATE());
            holder.recv_dt.setText("Recv DT: "+data.getRECV_DT());
            holder.amount_received.setText("Recv Amount: "+data.getAMOUNT_RECEIVED());
        }catch (Exception e){
            e.getMessage();
        }
    }

    @Override
    public int getItemCount() {
        return taskModels.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public TextView bill_no,status,amount,branch_code,branch_date,recv_dt,amount_received;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            bill_no = itemView.findViewById(R.id.bill_no);
            status = itemView.findViewById(R.id.status);
            amount = itemView.findViewById(R.id.amount);
            branch_code = itemView.findViewById(R.id.branch_code);
            branch_date = itemView.findViewById(R.id.branch_date);
            recv_dt = itemView.findViewById(R.id.recv_dt);
            amount_received = itemView.findViewById(R.id.amount_received);
        }
    }
}
