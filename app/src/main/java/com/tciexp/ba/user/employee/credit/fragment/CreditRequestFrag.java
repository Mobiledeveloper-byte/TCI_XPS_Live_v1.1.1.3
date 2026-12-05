package com.tciexp.ba.user.employee.credit.fragment;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.commons.ProgressDisplay;
import com.tciexp.ba.user.employee.credit.CreditModel;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 6/3/2017.
 */

public class CreditRequestFrag extends Fragment {
    private static final String TAG = "CreditRequestFrag";
    private ICreditRequest mCreditRequestListener = null;
    private ProgressDisplay progressDisplay = new ProgressDisplay();
    private ProgressDialog pDialog;
    private ArrayList<CreditModel> creditRequestList = new ArrayList<>();
    private RecyclerView requestList = null;
    public static CreditApprvlRequestListAdapter adapter;
    private TextView emptyList;

    public static interface ICreditRequest {
        public void creditRequestResult(ArrayList<CreditModel> creditRequestResult);
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        mCreditRequestListener = (ICreditRequest) activity;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.credit_approval, container, false);

        requestList = (RecyclerView) rootView.findViewById(R.id.credit_recyclerView);
        requestList.setLayoutManager(new LinearLayoutManager(getActivity()));

        emptyList = (TextView) rootView.findViewById(R.id.txt_credit_empty_list);

        //requestList.setAdapter(new CreditListAdapter(getActivity()));

        /**
         *  NOTE :: Use LinkedHashmap for webservice result. to maintain order.
         */
        if (Util.isNetworkAvailable(getActivity())) {
            new CreditRequestAsync(getActivity()).execute();
        } else {
            String msg = getResources().getString(R.string.check_internet_connection);
            String title = getResources().getString(R.string.title_internet_connection);
            Util.showAlertMessage(getActivity(), title, msg, 0);
        }
//        CreditListAdapter adapter = new CreditListAdapter(getActivity(), getModelList());
//        requestList.setAdapter(adapter);
//
//        mCreditRequestListener.creditRequestResult(CreditListAdapter.modelList);
        return rootView;
    }

    // com.tcil.xps.Dummy data
    public ArrayList<CreditModel> getModelList() {
        ArrayList<CreditModel> modelList = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            modelList.add(new CreditModel());
        }
        return modelList;
    }


    /****************************  REQUEST - REQ  *************************/

    public class CreditRequestAsync extends AsyncTask<Void, Void, String> {
        Context context;
        final String NAMESPACE = Util.NameSpace();
        final String METHOD = MethodsConstants.METHOD_CREDIT_POLICY_DETAIL;
        final String URL = Util.TestURL(getActivity());

        public CreditRequestAsync(Context context) {
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            pDialog = new ProgressDialog(context);
            progressDisplay.showProgressDialog(context, pDialog);
        }

        @Override
        protected String doInBackground(Void... params) {
            String response = null;
            HashMap<String, String> nameValue = new HashMap<>();

            String staffcode = Util.getStringPreferences(context, Util.PREFS_EMP_CODE, "");
            String branchCode = Util.getStringPreferences(context, Util.PREFS_EMP_BRANCH, "");

            nameValue.put("staffcode", staffcode);
            nameValue.put("brn", branchCode);
            nameValue.put("option", "REQ");
            try {
                CRMSoapCall request = new CRMSoapCall();
                response = request.SoapCallingSTR(URL, METHOD, NAMESPACE, nameValue);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return response;
        }

        @Override
        protected void onPostExecute(String result) {
            // CHECK IF **THIS** Fragment is currently added to the activity or not
            if (!isAdded()) {
                return;
            }
            progressDisplay.dismissProgressDialog(pDialog);
            if (result != null) {
                try {
                    // Clear list before adding items to list to avoid dublicacy..
                    creditRequestList.clear();
                    JSONArray resultArr = new JSONArray(result);
                    for (int i = 0; i < resultArr.length(); i++) {
                        JSONObject resultObj = resultArr.getJSONObject(i);
                        String status = resultObj.getString("SUCCESS");
                        if (status.equals("TRUE")) {
                            CreditModel model = new CreditModel();
                            model.setRegion(resultObj.getString("region_code"));
                            model.setControlling(resultObj.getString("controlling_code"));
                            model.setBranch(resultObj.getString("request_branch"));
                            model.setReqDate(resultObj.getString("request_date"));
                            model.setCustomer(resultObj.getString("cust_name"));
                            model.setPan(resultObj.getString("pan_no"));
                            model.setRemarks(resultObj.getString("request_remark"));
                            model.setBkgUptoDate(resultObj.getString("bkg_allow_upto"));
                            model.setApprovalLevel(resultObj.getString("APPROVAL_LEVEL"));
                            model.setCreditDays(resultObj.getString("APPROVED_DAYS"));
                            model.setRequestNo(resultObj.getString("request_no"));
                            model.setMessage(resultObj.getString("MESSAGE"));
                            model.setSuccess(resultObj.getString("SUCCESS"));

                            creditRequestList.add(model);

                            if (creditRequestList.isEmpty()) {
                                Toast.makeText(getActivity(), "No item in list", Toast.LENGTH_SHORT).show();
                            } else {
//                            CreditListAdapter adapter = new CreditListAdapter(getActivity(), creditRequestList);
//                            requestList.setAdapter(adapter);
//
//                            // send result to activity
//                            mCreditRequestListener.creditRequestResult(CreditListAdapter.modelList);

                                adapter = new CreditApprvlRequestListAdapter(getActivity(), creditRequestList);
                                requestList.setAdapter(adapter);

                                // send result to activity
                                mCreditRequestListener.creditRequestResult(CreditApprvlRequestListAdapter.apprvlRequestModelList);
                            }
                        } else {
                            String msg = resultObj.getString("MESSAGE");
                            if (msg.toUpperCase().equals("NO RECORD FOUND")) {
                                emptyList.setVisibility(View.VISIBLE);
                                requestList.setVisibility(View.GONE);
                                emptyList.setText(msg);
                            } else {
                                Util.showAlertMessage(context, "", msg, 0);
                            }
                            break;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                String msg = getResources().getString(R.string.alert_msg_server_error);
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            }
        }
    }


    public static class CreditApprvlRequestListAdapter extends RecyclerView.Adapter<CreditApprvlRequestListAdapter.CreditItemViewHolder> {
        private static final String TAG = "CreditListAdapter";
        private Context mContext;
        public static String[] mDataSet;
        public static ArrayList<CreditModel> apprvlRequestModelList;
        public ArrayList<CreditModel> originalList;

        public CreditApprvlRequestListAdapter(Context context) {
            this.mContext = context;
            mDataSet = new String[2];
            Arrays.fill(mDataSet, "");
        }

        public CreditApprvlRequestListAdapter(Context context, ArrayList<CreditModel> modelList) {
            this.mContext = context;
            this.apprvlRequestModelList = modelList;
            this.originalList = modelList;
        }

        public CreditApprvlRequestListAdapter(Context context, HashMap<String, String> resultData) {
            this.mContext = context;
            this.mDataSet = new String[resultData.size()];
            Arrays.fill(mDataSet, "");
        }

        @Override
        public int getItemCount() {
            return apprvlRequestModelList.size();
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
            holder.cmRemarks.setText(apprvlRequestModelList.get(position).getCmRemarks());

            final CreditModel model = apprvlRequestModelList.get(position);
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
//                        String alertTitle = mContext.getResources().getString(R.string.alert_title_common);
//                        String alertMsg = mContext.getResources().getString(R.string.credit_alert_msg);
//                        MapsUtils.showAlertMessage(mContext, alertTitle, alertMsg, 0);
                /*  holder.cmRemarks.requestFocus();
                  holder.cmRemarks.setError("Please enter CM remarks");*/

                        String alertMsg = mContext.getResources().getString(R.string.credit_alert_msg);
                        Toast.makeText(mContext, alertMsg, Toast.LENGTH_SHORT).show();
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
            holder.creditDays.setText(model.getCreditDays());
            holder.itemNo.setText("" + (position + 1));
            holder.approvalLevel.setText(model.getApprovalLevel());
            String bookingDate = model.getBkgUptoDate();
            holder.bookingUpto.setText(bookingDate);
            // Change booking date color

            if (!bookingDate.isEmpty()) {
                if (Util.compareCurrDateAndNewDate(bookingDate) == -1) {
                    holder.bookingUpto.setTextColor(mContext.getResources().getColor(R.color.red));
                } else if (Util.compareCurrDateAndNewDate(bookingDate) == 1) {
                    holder.bookingUpto.setTextColor(mContext.getResources().getColor(R.color.green));
                }
            }
        }

        public void filter(String text) {
            if (!text.isEmpty()) {
                ArrayList<CreditModel> temp = new ArrayList();
                for (CreditModel d : apprvlRequestModelList) {
                    //or use .equal(text) with you want equal match
                    //use .toLowerCase() for better matches
                    text = text.toUpperCase();
                    //Log.d(TAG, "filter: ====>" + d.getPan() + " :: customer:: " + d.getCustomer());
                    if (d.getPan().contains(text) || d.getCustomer().contains(text)) {
                        temp.add(d);
                    }
                }
                //update recyclerview
                updateList(temp);
            } else {
                if (originalList != null) {
                    updateList(originalList);
                }
            }
        }

        public void updateList(ArrayList<CreditModel> list){
            if (list != null) {
                apprvlRequestModelList = list;
            }
            notifyDataSetChanged();
        }


        // we make TextWatcher to be aware of the position it currently works with
        // this way, once a new item is attached in onBindViewHolder, it will
        // update current position MyCustomEditTextListener, reference to which is kept by ViewHolder
        public static class CreditItemViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
            private TextView custName, region, controlling, branch, reqDate, remarks, creditDays,
                    approvalLevel, bookingUpto, itemNo;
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
                creditDays = (TextView) itemView.findViewById(R.id.txt_credit_days);
                bookingUpto = (TextView) itemView.findViewById(R.id.txt_booking_upto);
                approvalLevel = (TextView) itemView.findViewById(R.id.txt_apprvl_level);
                itemNo = (TextView) itemView.findViewById(R.id.txt_item_number);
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
                apprvlRequestModelList.get(position).setCmRemarks(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        }
    }

    @Override
    public void onDestroy() {
        if (progressDisplay != null)
            progressDisplay.dismissProgressDialog(pDialog);
        super.onDestroy();
    }
}
