package com.tciexp.ba.user.employee.credit;

import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.tciexp.ba.R;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 6/5/2017.
 */

public class CreditListAdapter extends RecyclerView.Adapter<CreditListAdapter.CreditItemViewHolder> {
    private static final String TAG = "CreditListAdapter";
    private Context mContext;
    public static String[] mDataSet;
    public static ArrayList<CreditModel> modelList;

    public CreditListAdapter(Context context) {
        this.mContext = context;
        mDataSet = new String[2];
        Arrays.fill(mDataSet, "");
    }

    public CreditListAdapter(Context context, ArrayList<CreditModel> modelList) {
        this.mContext = context;
        this.modelList = modelList;
    }

    public CreditListAdapter(Context context, HashMap<String, String> resultData) {
        this.mContext = context;
        this.mDataSet = new String[resultData.size()];
        Arrays.fill(mDataSet, "");
    }

    @Override
    public int getItemCount() {
        return modelList.size();
    }

    @Override
    public CreditItemViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(mContext).inflate(R.layout.credit_policy_row, parent, false);
        return new CreditItemViewHolder(itemView, new CMRemarksTextWatcher());

/*        CreditListAdapter.CreditItemViewHolder vHolder = new CreditItemViewHolder(itemView, new CMRemarksTextWatcher(),
                new CreditItemViewHolder.IViewHolderClicks() {
                    @Override
                    public void itemClick(View itemView) {
                        Log.d(TAG, "itemClick: "+ " CLICKED");
                    }
                });
        return vHolder;*/
    }

    @Override
    public void onBindViewHolder(final CreditItemViewHolder holder, int position) {
        // update MyCustomEditTextListener every time we bind a new item
        // so that it knows what item in mDataset to update
        holder.mTextWatcherListener.updatePos(holder.getAdapterPosition());
//        holder.cmRemarks.setText(mDataSet[position]);
        holder.cmRemarks.setText(modelList.get(position).getCmRemarks());

        final CreditModel model = modelList.get(position);
        boolean isItemSelected = model.isSelected();
        holder.mSelection.setImageResource(isItemSelected ? R.drawable.tick : 0);
        holder.mView.setBackgroundColor(isItemSelected ? mContext.getResources().getColor(R.color.blue_highlight) : Color.WHITE);

        holder.mView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Check if Controlling Manager enter remarks !!!
                if (!model.getCmRemarks().isEmpty()) {
                    model.setSelected(!model.isSelected());
                    holder.mView.setBackgroundColor(model.isSelected() ? mContext.getResources().getColor(R.color.blue_highlight) : Color.WHITE);
                    holder.mSelection.setImageResource(model.isSelected() ? R.drawable.tick : 0);
//                holder.mView.setBackgroundColor(model.isSelected() ? Color.CYAN : Color.WHITE);
                } else {
                    String alertTitle = mContext.getResources().getString(R.string.alert_title_common);
                    String alertMsg = mContext.getResources().getString(R.string.credit_alert_msg);
                    Util.showAlertMessage(mContext, alertTitle, alertMsg, 0);
                /*  holder.cmRemarks.requestFocus();
                  holder.cmRemarks.setError("Please enter CM remarks");*/
                }
            }
        });

        /********************* Set Holder values  *********************/
        //private TextView custName, region, controlling, branch, date, remarks;
        holder.custName.setText(model.getCustomer() + " - " + model.getPan());
        holder.region.setText(model.getRegion());
        holder.controlling.setText(model.getControlling());
        holder.branch.setText(model.getBranch());
        holder.reqDate.setText(model.getReqDate());
        holder.remarks.setText(model.getRemarks());
        holder.creditDate.setText(model.getBkgUptoDate());
    }


    // we make TextWatcher to be aware of the position it currently works with
    // this way, once a new item is attached in onBindViewHolder, it will
    // update current position MyCustomEditTextListener, reference to which is kept by ViewHolder
    public static class CreditItemViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private TextView custName, region, controlling, branch, reqDate, remarks, creditDate;
        private Button approve, reject;
        private EditText cmRemarks;
        private CMRemarksTextWatcher mTextWatcherListener;
        private IViewHolderClicks mItemClickListener;
        private View mView;
        private ImageView mSelection;

        public CreditItemViewHolder(View itemView, CMRemarksTextWatcher textWatcherListener) {
            super(itemView);
            mView = itemView;
            mTextWatcherListener = textWatcherListener;
//            mItemClickListener = itemClickListener;
            custName = (TextView) itemView.findViewById(R.id.txt_credit_customer_name);
            region = (TextView) itemView.findViewById(R.id.txt_credit_region);
            controlling = (TextView) itemView.findViewById(R.id.txt_credit_controlling);
            branch = (TextView) itemView.findViewById(R.id.txt_credit_branch);
            reqDate = (TextView) itemView.findViewById(R.id.txt_credit_date);
            creditDate = (TextView) itemView.findViewById(R.id.txt_credit_days);
            remarks = (TextView) itemView.findViewById(R.id.txt_credit_remarks);
            cmRemarks = (EditText) itemView.findViewById(R.id.etxt_cm_remarks);
            cmRemarks.addTextChangedListener(mTextWatcherListener);
            //remarks = (TextView) itemView.findViewById(R.id.txt_credit_remarks);
//           approve = (Button) itemView.findViewById(R.id.btn_credit_approve);
//            reject = (Button) itemView.findViewById(R.id.btn_credit_reject);

//            mView.setOnClickListener(this);

            mSelection = (ImageView) itemView.findViewById(R.id.img_select_unselect_item);
        }

        @Override
        public void onClick(View v) {
            mItemClickListener.itemClick(v);
        }

        private static interface IViewHolderClicks {
            public void itemClick(View itemView);
        }
    }


    public class CMRemarksTextWatcher implements TextWatcher {
        private int position;

        public void updatePos(int pos) {
            this.position = pos;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
//            mDataSet[position] = s.toString();
            modelList.get(position).setCmRemarks(s.toString());
        }

        @Override
        public void afterTextChanged(Editable s) {

        }
    }
}
