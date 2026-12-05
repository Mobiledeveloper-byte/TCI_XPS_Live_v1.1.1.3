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
import com.tciexp.ba.model.DFSCDiscountReportModel;
import com.tciexp.ba.model.UPIPaymentEnquiryModel;

import java.util.ArrayList;

public class DFSCDiscountReportAdapter extends RecyclerView.Adapter<DFSCDiscountReportAdapter.ViewHolder>   {

    private ArrayList<DFSCDiscountReportModel> taskModels;
    private Context context;

    public DFSCDiscountReportAdapter(Context context,ArrayList<DFSCDiscountReportModel> taskModels){
        this.context = context;
        this.taskModels = taskModels;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.upi_payment_enquery_item,parent,false);

        return new DFSCDiscountReportAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DFSCDiscountReportAdapter.ViewHolder holder, int position) {
        DFSCDiscountReportModel data = taskModels.get(position);
        try{
            holder.branch.setVisibility(View.GONE);
            holder.approved_dicnt.setText("Approved DICNT: "+data.getAPPROVED_DICNT()+"%");
            /*if(data.getSTATUS().equals("SUCCESS")){
                holder.approve_status.setTextColor(Color.parseColor("#006400"));
            }else */if(data.getAPPROVE_STATUS().equalsIgnoreCase("APPROVED")){
                holder.approve_status.setTextColor(Color.parseColor("#006400"));
            }else {
                holder.approve_status.setTextColor(Color.parseColor("#DC143C"));
            }
            holder.approve_status.setText("Status: "+data.getAPPROVE_STATUS());
            holder.cust_code.setText("CUST Code: "+data.getCUST_CODE()+"("+data.getCUST_NAME()+")");
            holder.charge_weight.setText("Charge Weight: "+data.getCHARGE_WEIGHT());
            holder.pincode_dest.setText("PinCode: "+data.getPINCODE_DEST());
            holder.charge_dfsc_amt.setVisibility(View.GONE);
        }catch (Exception e){
            e.getMessage();
        }
    }

    @Override
    public int getItemCount() {
        return taskModels.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public TextView branch,cust_code,charge_weight,pincode_dest,approved_dicnt,approve_status,charge_dfsc_amt;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            charge_weight = itemView.findViewById(R.id.bill_no);
            branch = itemView.findViewById(R.id.status);
            approved_dicnt = itemView.findViewById(R.id.amount);
            charge_dfsc_amt = itemView.findViewById(R.id.branch_code);
            approve_status = itemView.findViewById(R.id.branch_date);
            pincode_dest = itemView.findViewById(R.id.recv_dt);
            cust_code = itemView.findViewById(R.id.amount_received);
        }
    }
}
