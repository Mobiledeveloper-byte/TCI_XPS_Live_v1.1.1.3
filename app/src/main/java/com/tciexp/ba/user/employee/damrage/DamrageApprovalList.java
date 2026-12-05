package com.tciexp.ba.user.employee.damrage;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.commons.ProgressDisplay;
import com.tciexp.ba.user.employee.damrage.model.DamrageListModel;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 8/22/2017.
 */

public class DamrageApprovalList extends Activity implements View.OnClickListener {
    private static final String TAG = "DamrageApprovalList";
    private static final int REQUEST_RELOAD_CURRENT_ACTIVITY = 0;
    private ListView damrageListview;
    private DamrageListAdapter adapter;
    private ArrayList<DamrageListModel> damrageDetailsLst;
    private String mEmpCode, mBranch;
    private ProgressDisplay progressDisplay = new ProgressDisplay();
    private ProgressDialog pDialog;
    private String userType = "";
    private TextView mHeading, mNoRecord;
    private SearchView mSearch;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.generic_listview);

        mHeading = (TextView) findViewById(R.id.txt_generic_heading);
        mNoRecord = (TextView) findViewById(R.id.txt_no_record);
        mHeading.setText("Demurrage Approval List");
        mSearch = (SearchView) findViewById(R.id.search_damrage_list);
        mSearch.setOnSearchClickListener(this);
        mSearch.setOnQueryTextListener(searchQueryListener);
        //  Setting search text Size
        AutoCompleteTextView searchTxt = (AutoCompleteTextView)
                mSearch.findViewById(getResources().getIdentifier("android:id/search_src_text", null, null));
        searchTxt.setTextSize(14);

        mSearch.setOnCloseListener(new SearchView.OnCloseListener() {
            @Override
            public boolean onClose() {
                mHeading.setText("Demurrage Approval List");
                if (damrageDetailsLst != null && !damrageDetailsLst.isEmpty()) {
                    adapter = null;
                    DamrageListAdapter updateAdapter = new DamrageListAdapter(damrageDetailsLst);
                    damrageListview.setAdapter(updateAdapter);
                    adapter = updateAdapter;
                }
                return false;
            }
        });
        mEmpCode = Util.getStringPreferences(this, Util.PREFS_EMP_CODE, "");
        mBranch = Util.getStringPreferences(this, Util.PREFS_EMP_BRANCH, "");

        damrageListview = (ListView) findViewById(R.id.generic_listview);

        Intent extra = getIntent();
        userType = extra.getStringExtra("userType");

        if (Util.isNetworkAvailable(this)) {
            new DemurrageCmAsync(this).execute();
//            damrageDetailsLst = getDamrageList();
//            adapter = new DamrageListAdapter(damrageDetailsLst);
//            damrageListview.setAdapter(adapter);
//            damrageListview.setOnItemClickListener(itemClickListener);
        } else {
            String title = getResources().getString(R.string.title_internet_connection);
            String msg = getResources().getString(R.string.check_internet_connection);
            Util.showAlertMessage(this, title, msg, 0);
        }
    }

    SearchView.OnQueryTextListener searchQueryListener = new SearchView.OnQueryTextListener() {
        @Override
        public boolean onQueryTextSubmit(String query) {
            if (adapter != null) {
                adapter.getFilter().filter(query);
            }
            return false;
        }

        @Override
        public boolean onQueryTextChange(String newText) {
//            adapter.filter(newText);
            if (adapter != null) {
                adapter.getFilter().filter(newText);
            }
            return false;
        }
    };

    @Override
    public void onClick(View v) {
        if (v == mSearch) {
            mHeading.setText("");
        }
    }


    AdapterView.OnItemClickListener itemClickListener = new AdapterView.OnItemClickListener() {
        @Override
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            ArrayList<DamrageListModel> fillterList = adapter.filteredList;
            Intent intent = new Intent(DamrageApprovalList.this, DamrageApprovalDetails.class);
            intent.putExtra("userTypeDtl", userType);
            intent.putExtra("empCode", mEmpCode);
            intent.putExtra("damrageDetails", fillterList);
            intent.putExtra("damrageItemPos", position);
            startActivityForResult(intent, REQUEST_RELOAD_CURRENT_ACTIVITY);
        }
    };

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        //Log.d(TAG, "onActivityResult: ===> CALLED");
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_RELOAD_CURRENT_ACTIVITY) {
                userType = data.getStringExtra("userType");

                Intent intent = new Intent(this, DamrageApprovalList.class);
                intent.putExtra("userType", userType);
                finish();
                startActivity(intent);
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    //    public ArrayList<DamrageListModel> getDamrageList() {
//        ArrayList<DamrageListModel> damarageList = new ArrayList<>();
//        for (int i = 0; i < 5; i++) {
//            damarageList.add(new DamrageListModel());
//        }
//        return damarageList;
//    }

    public class DamrageListAdapter extends BaseAdapter implements Filterable{
        ArrayList<DamrageListModel> demList;
        ArrayList<DamrageListModel> filteredList;

        public DamrageListAdapter(ArrayList<DamrageListModel> list) {
            this.demList = list;
            this.filteredList = list;
        }

        @Override
        public int getCount() {
            return filteredList.size();
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            DamrageListViewHolder holder;
            if (convertView == null) {
                convertView = LayoutInflater.from(DamrageApprovalList.this)
                        .inflate(R.layout.damrage_approval_row, null);
                holder = new DamrageListViewHolder();
                holder.docketNo = (TextView) convertView.findViewById(R.id.txt_docket_no);
                holder.actualDamrage = (TextView) convertView.findViewById(R.id.txt_actual_damrage);
                holder.settledDamrage = (TextView) convertView.findViewById(R.id.txt_settled_damrage);
                holder.cnor = (TextView) convertView.findViewById(R.id.txt_booking_cnor);
                holder.cnee = (TextView) convertView.findViewById(R.id.txt_cnee);
                holder.bkgBrn = (TextView) convertView.findViewById(R.id.txt_booking_brn);
                holder.dlyBrn = (TextView) convertView.findViewById(R.id.txt_dly_brn);

                holder.region = (TextView) convertView.findViewById(R.id.txt_dmr_region);
                holder.controlling = (TextView) convertView.findViewById(R.id.txt_dmr_controlling);
                holder.branch = (TextView) convertView.findViewById(R.id.txt_dmr_branch);
//                holder.dwbDate = (TextView) convertView.findViewById(R.id.txt_docket_date);
                convertView.setTag(holder);
            } else {
                holder = (DamrageListViewHolder) convertView.getTag();
            }
            DamrageListModel model = filteredList.get(position);
            holder.region.setText(model.getRegion());
            holder.controlling.setText(model.getControlling());
            holder.branch.setText(model.getBranch());
//            holder.docketNo.setText(model.getDocketNo());
            // Docket no. with date
            String docketNoAndDate = model.getDocketNo() + " ( " + model.getDocketDate() + " )";
            holder.docketNo.setText(docketNoAndDate);

            holder.actualDamrage.setText(model.getActualDamrage());
            holder.settledDamrage.setText(model.getSettledDmr());
            holder.cnor.setText(model.getConsigner());
            holder.cnee.setText(model.getConsignee());
            holder.bkgBrn.setText(model.getBookingBrn());
            holder.dlyBrn.setText(model.getDeliveryBrn());
//            holder.dwbDate.setText(model.getDocketDate());
            return convertView;
        }

        @Override
        public Object getItem(int position) {
            return filteredList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        class DamrageListViewHolder {
            TextView docketNo, actualDamrage, settledDamrage, region, controlling, branch,
                    cnor, cnee, bkgBrn, dlyBrn, dwbDate;
        }


        @Override
        public Filter getFilter() {
            Filter filter = new Filter() {
                @Override
                protected FilterResults performFiltering(CharSequence constraint) {
                    FilterResults results = new FilterResults();     // Holds the results of a filtering operation in values
                    ArrayList<DamrageListModel> filteredArrList = new ArrayList<DamrageListModel>();

                    if (demList == null) {
                        demList = new ArrayList<DamrageListModel>(filteredArrList);
                    }
                    /********
                     *
                     *  If constraint(CharSequence that is received) is null returns the mOriginalValues(Original) values
                     *  else does the Filtering and returns FilteredArrList(Filtered)
                     *
                     ********/
                    if (constraint == null) {
                        // set the Original result to return
                        results.count = demList.size();
                        results.values = demList;
                    } else {
                        constraint = constraint.toString().toLowerCase();
                        for (int i = 0; i < demList.size(); i++) {
                            DamrageListModel model = demList.get(i);
                            String docketNo = model.getDocketNo();
                            if (docketNo.toLowerCase().startsWith(constraint.toString())) {
                                filteredArrList.add(model);
                            }
                        }
                        // set the Filtered result to return
                        results.count = filteredArrList.size();
                        results.values = filteredArrList;
                    }
                    return results;
                }

                @Override
                protected void publishResults(CharSequence constraint, FilterResults results) {
                    filteredList = (ArrayList<DamrageListModel>) results.values; // has the filtered values
                    notifyDataSetChanged();  // notifies the data with new filtered values
                }
            };
            return filter;
        }

/*        public void filter(String searchChar) {
            searchChar = searchChar.toLowerCase(Locale.getDefault());
            if (filteredList != null) {
                filteredList.clear();
                //orignalArrayList= db.getVoucherByType("");
                if (searchChar.length() == 0) {
                    filteredList.addAll(demList);
                } else {
                    for (int i = 0; i < demList.size(); i++) {
                        DamrageListModel model = demList.get(i);
                        if (model.getDocketNo()
                                .toLowerCase(Locale.getDefault())
                                .contains(searchChar)) {
                            // Adding Events to list
                            filteredList.add(model);
                            // arrayList.add(map);
                        }
                    }
                }
                notifyDataSetChanged();
            }
        }*/
    }


/*        public void filter(String searchChar) {
            searchChar = searchChar.toLowerCase(Locale.getDefault());
            if (filteredList != null) {
                filteredList.clear();
                //orignalArrayList= db.getVoucherByType("");
                if (searchChar.length() == 0) {
                    filteredList.addAll(damrageList);
                } else {
                    for (int i = 0; i < damrageList.size(); i++) {
                        DamrageListModel model = damrageList.get(i);
                        if (model.getDocketNo()
                                .toLowerCase(Locale.getDefault())
                                .contains(searchChar)) {
                            // Adding Events to list
                            filteredList.add(model);
                            // arrayList.add(map);
                        }
                    }
                }
                notifyDataSetChanged();
            }
        }
    }*/

    public class DemurrageCmAsync extends AsyncTask<Void, Void, String> {
        Context context;
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_DEMURRAGE_CM;
        final String URL = Util.TestURL(DamrageApprovalList.this);

        public DemurrageCmAsync(Context context) {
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
            nameValue.put("staffcode", mEmpCode);
            nameValue.put("brn", mBranch);
            nameValue.put("roletype", userType);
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
            if (DamrageApprovalList.this.isFinishing()) {
                return;
            }
            progressDisplay.dismissProgressDialog(pDialog);

            try {
                JSONArray resultArr = new JSONArray(result);
                ArrayList<DamrageListModel> damrageList = new ArrayList<>();
                for (int i = 0; i < resultArr.length(); i++) {
                    JSONObject resultObj = resultArr.getJSONObject(i);
                    String status = resultObj.getString("SUCCESS");
                    if (status.equals("TRUE")) {
                        DamrageListModel model = new DamrageListModel();
                        model.setRegion(resultObj.getString("rgn"));
                        model.setControlling(resultObj.getString("cntrl"));
                        model.setBranch(resultObj.getString("brn"));
                        model.setDocketNo(resultObj.getString("dwb_no"));
                        model.setBookingBrn(resultObj.getString("bkg_brn"));
                        model.setDeliveryBrn(resultObj.getString("dly_brn"));
                        model.setConsigner(resultObj.getString("cnor_name"));
                        model.setConsignee(resultObj.getString("cnee_name"));
                        model.setActualDamrage(resultObj.getString("act_demmurage"));
                        model.setSettledDmr(resultObj.getString("settled_amt"));
                        model.setSettledRemarks(resultObj.getString("remarks"));

                        model.setBrnDmrAmt(resultObj.getString("brn_settled_amt"));
                        model.setBrnDmrRemarks(resultObj.getString("brn_remarks"));
                        model.setCmDmrAmt(resultObj.getString("cm_settled_amt"));
                        model.setCmDmrRemarks(resultObj.getString("cm_remarks"));
                        model.setRmDmrAmt(resultObj.getString("rm_settled_amt"));
                        model.setRmDmrRemarks(resultObj.getString("rm_remarks"));

                        model.setBasis(resultObj.getString("BASIS"));
                        model.setDocketDate(resultObj.getString("bkg_dt"));
                        model.setAppLevl(resultObj.getString("APP_LEVEL"));
                        damrageList.add(model);
                    } else {
                        String msg = resultObj.getString("MESSAGE");
                        Util.showAlertMessage(context, "", msg, 0);
                        break;
                    }
                }
                damrageListAction(damrageList);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    public void damrageListAction(ArrayList<DamrageListModel> dmrList) {
        if (!dmrList.isEmpty()) {
            damrageDetailsLst = dmrList;
            adapter = new DamrageListAdapter(dmrList);
            damrageListview.setAdapter(adapter);
            damrageListview.setOnItemClickListener(itemClickListener);
        } else {
//            Toast.makeText(this, "No record found!!", Toast.LENGTH_SHORT).show();
            damrageListview.setVisibility(View.GONE);
            mNoRecord.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onDestroy() {
        if (progressDisplay != null)
            progressDisplay.dismissProgressDialog(pDialog);
        super.onDestroy();
    }
}
