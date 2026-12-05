package com.tciexp.ba.user.employee.newbranch;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.commons.ProgressDisplay;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Created by IT_NAVDEEP on 7/13/2017.
 */

public class ChangeBranchList extends Activity implements AdapterView.OnItemClickListener, View.OnClickListener {
    private static final String TAG = "ChangeBranchList";
    private ListView mList;
    private ArrayList<HashMap<String, String>> mNewBranchList;
    private ArrayList<NewBranchModel> docketBranchList;
    private ArrayList<NewBranchModel> selectedDocketBranchList = new ArrayList<>();
    private Button mSubmit;
    private String mNewBranch = "";
    private ProgressDisplay progressDisplay = new ProgressDisplay();
    private ProgressDialog pDialog;
    private NewBranchListAdapter listAdapter;
    private boolean isUserCM;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.change_branch_list);

        Util.setActionBar(this);

        mSubmit = (Button) findViewById(R.id.btn_cb_submit);
        mSubmit.setOnClickListener(this);
        Intent intent = getIntent();
        mNewBranchList = (ArrayList<HashMap<String, String>>) intent.getSerializableExtra("newBranchList");
        mNewBranch = intent.getStringExtra("newBranch");

        isUserCM = intent.getBooleanExtra("isUserCM", false);
//        initDocketBranchList();

//        mList = (ListView) findViewById(R.id.list_change_branch);
//        mList.setAdapter(new NewBranchList());
//        model = new NewBranchModel();
//        mList.setOnItemClickListener(this);

        listAdapter = new NewBranchListAdapter();
        mList = (ListView) findViewById(R.id.list_change_branch);
        mList.setAdapter(listAdapter);
        mList.setOnItemClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v == mSubmit) {
            if (mNewBranchList.isEmpty()) {
                Toast.makeText(this, "No item in List", Toast.LENGTH_SHORT).show();
            } else {
                //Log.d(TAG, "onClick: New Branch: ===> " + mNewBranchList.toString());
                ArrayList<LinkedHashMap<String, String>> docketListToSubmit = new ArrayList<>();
                for (int i = 0; i < mNewBranchList.size(); i++) {
                    HashMap<String, String> itemsDetails = mNewBranchList.get(i);
                    String isChecked = itemsDetails.get("checked");
                    if (isChecked.equals("Y")) {
//                        itemsDetails.put("newBrn", mNewBranch);
                        LinkedHashMap<String, String> docketDtls = new LinkedHashMap<>();
                        docketDtls.put("docketNo", itemsDetails.get("dwb"));
                        docketDtls.put("oldBrn", itemsDetails.get("brn"));
                        docketDtls.put("newBrn", mNewBranch);
                        docketListToSubmit.add(docketDtls);
                    }
                }
                if (!docketListToSubmit.isEmpty()) {
                    // Json Request Type
                    // (-- OLD --) "status":"OK | NOT_OK", "dockets":[{"docketNo":"453399750"},{"docketNo":"453399750"}]
                    // (-- NEW --) [{"docketNo":"453399750","oldBrn":"XGGB","newBrn":"XGGN"},{"docketNo":"453399750","oldBrn":"XGGZ","newBrn":"XGGN"}]
                    String[] keys = {"docketNo", "oldBrn", "newBrn"};
                    JSONArray reqJArray = Util.createJsonArrayFromList(keys, docketListToSubmit);
                    //Log.d(TAG, "onClick: reqArr:: ====> " + reqJArray.toString());
                    checkBeforeFinalSubmit(reqJArray);
                } else {
                    Toast.makeText(this, "Please Select an item from List", Toast.LENGTH_SHORT).show();
                }


//                if (!docketsToSubmit.isEmpty()) {
//                    // Json Request Type
//                    // "status":"OK | NOT_OK", "dockets":[{"docketNo":"453399750"},{"docketNo":"453399750"}]
//                    final String DOCKET_NO = "docketNo";
//                    JSONArray reqJsonArr = MapsUtils.createJsonArrayFromList(DOCKET_NO, docketsToSubmit);
//                    Log.d(TAG, "onClick: req:: " + reqJsonArr.toString());
//
//                    checkBeforeFinalSubmit(reqJsonArr);
//                } else {
//                    Toast.makeText(this, "Please Select an item from List", Toast.LENGTH_SHORT).show();
//                }
            }
        }
    }

    public void checkBeforeFinalSubmit(JSONArray reqJsonArr) {
        if (reqJsonArr != null) {
            String empCode = Util.getStringPreferences(this, Util.PREFS_EMP_CODE, "");
            String empBranch = Util.getStringPreferences(this, Util.PREFS_EMP_BRANCH, "");
            String userType = Util.getStringPreferences(this, Util.PREFS_NEW_BRANCH_USER, "");
            if (empCode.isEmpty() || empBranch.isEmpty() || userType.isEmpty()) {
                Toast.makeText(this, "An error occured while submitting details", Toast.LENGTH_SHORT).show();
            } else {
                new NewBranchSubmitAsync(reqJsonArr, empCode, empBranch, userType).execute();
            }
        } else {
            Toast.makeText(this, "An error occured while submitting Dockets", Toast.LENGTH_SHORT).show();
        }
    }

    // Listview Item selection
    public void initDocketBranchList() {
        docketBranchList = new ArrayList<>();
        if (mNewBranchList != null) {
            int len = mNewBranchList.size();
            for (int i = 0; i < len; i++) {
                NewBranchModel branchModel = new NewBranchModel();
                branchModel.setSelected(false);
                docketBranchList.add(branchModel);
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
//        NewBranchModel model = docketBranchList.get(position);
//        model.setSelected(!model.isSelected());
//        view.setBackgroundColor(model.isSelected() ? getResources().getColor(R.color.blue_highlight) : Color.WHITE);
    }

    public class NewBranchListAdapter extends BaseAdapter {
        ArrayList<Integer> pos = new ArrayList<>();

        public NewBranchListAdapter() {
        }

        @Override
        public int getCount() {
            int dwbNotInWebserviceCount = 0;
            //Log.d(TAG, "getCount: ===>" + mNewBranchList.size() + dwbNotInWebserviceCount);
            return mNewBranchList.size() + dwbNotInWebserviceCount;
        }

        @Override
        public Object getItem(int position) {
            return null;
        }

        @Override
        public long getItemId(int position) {
            return 0;
        }

        @Override
        public boolean isEnabled(int position) {
            // Note: Non clickable flag in ChangeDocketBranch
            String status = mNewBranchList.get(position).get("status");
            if (!status.equals("OK")) {
                return false;
            }
            return super.isEnabled(position);
        }

        @Override
        public View getView(final int position, View convertView, ViewGroup parent) {
            final NewBranchViewHolder holder;
            if (convertView == null) {
                convertView = LayoutInflater.from(ChangeBranchList.this).
                        inflate(R.layout.change_branch_list_row, parent, false);
                holder = new NewBranchViewHolder();
                holder.docketNo = (TextView) convertView.findViewById(R.id.txt_cb_docket_no);
                holder.oldBranch = (TextView) convertView.findViewById(R.id.txt_cb_old_branch);
                holder.chkStatus = (CheckBox) convertView.findViewById(R.id.chk_status);
                holder.errorMsg = (TextView) convertView.findViewById(R.id.txt_error_msg);
                convertView.setTag(holder);
            } else {
                holder = (NewBranchViewHolder) convertView.getTag();
            }
            holder.mView = convertView;
            holder.docketNo.setText(mNewBranchList.get(position).get("dwb"));
            holder.oldBranch.setText(mNewBranchList.get(position).get("brn"));
            holder.errorMsg.setText("" + mNewBranchList.get(position).get("msg"));

            final HashMap<String, String> newBranchDetail = mNewBranchList.get(position);
            holder.chkStatus.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (holder.chkStatus.isChecked()) {
                        newBranchDetail.put("checked", "Y");
                        pos.add((Integer) position);
                    } else {
                        newBranchDetail.put("checked", "N");
                        pos.remove((Integer) position);
                    }
                }
            });

            String status = mNewBranchList.get(position).get("status");
            if (holder.oldBranch.getText().toString().equals(mNewBranch)) {
                status = "NOTOK";
                holder.errorMsg.setText("Same as Old branch");
                holder.errorMsg.setTextColor(getResources().getColor(R.color.red));
            }
            if (status.equals("NOTOK")) {
                // Hide checkbox
                holder.chkStatus.setVisibility(View.INVISIBLE);
//                holder.status.setBackgroundResource(R.drawable.invalid);
            } else {
                holder.chkStatus.setVisibility(View.VISIBLE);
//                if (pos != null) {
//                    if (pos.contains(position)) {
//                        holder.chkStatus.setChecked(true);
//                    }
//                }
            }
            return convertView;
        }

        public class NewBranchViewHolder {
            private TextView docketNo, oldBranch, errorMsg;
            private CheckBox chkStatus;
            private View mView;
        }
    }

    public class NewBranchSubmitAsync extends AsyncTask<Void, Void, String> {
        private final String METHOD = MethodsConstants.METHOD_DELIVERY_BRANCH_SUBMIT;
        private final String URL = Util.TestURL(ChangeBranchList.this);
        private final String NAMESPACE = Util.NameSpace();
        private JSONArray reqJsonArr;
        private String staff, staffBrn, cm_rit;

        public NewBranchSubmitAsync(JSONArray reqJsonArr, String staff, String staffBrn, String cm_rit) {
            this.reqJsonArr = reqJsonArr;
            this.staff = staff;
            this.staffBrn = staffBrn;
            this.cm_rit = cm_rit;
        }

        @Override
        protected void onPreExecute() {
            pDialog = progressDisplay.showProgressDialog(ChangeBranchList.this, pDialog);
        }

        @Override
        protected String doInBackground(Void... params) {
            CRMSoapCall soapCall = new CRMSoapCall();
            HashMap<String, String> pairs = new HashMap<>();
            pairs.put("app_data", reqJsonArr.toString());
            pairs.put("staff", staff);
            pairs.put("staffbrn", staffBrn);
            pairs.put("cm_rit", cm_rit);
            return soapCall.SoapCallingSTR(URL, METHOD, NAMESPACE, pairs);
        }

        @Override
        protected void onPostExecute(String s) {
            if (ChangeBranchList.this.isFinishing()) {
                return;
            }
            progressDisplay.dismissProgressDialog(pDialog);
            if (s != null) {
                try {
                    //Log.d(TAG, "onPostExecute: RESPONSE---> " + s);
                    JSONArray resultArr = new JSONArray(s);
                    int responseListLen = resultArr.length();
                    if (responseListLen > 0) {
                        ArrayList<String> docketsSubmitted = new ArrayList<>();
                        for (int i = 0; i < responseListLen; i++) {
                            JSONObject resultObj = resultArr.getJSONObject(i);
                            String dwbNo = resultObj.getString("DWB_NO");
                            String msg = resultObj.getString("MESSAGE_DISP");
                            if (msg.equals("SUCCESS")) {
                                docketsSubmitted.add(dwbNo);

/*                                int noOfItems = listAdapter.getCount();
                                for (int items = 0; items < noOfItems; items++) {
                                    View item = mList.getChildAt(items);
//                                    View item = (View) listAdapter.getItem(items);
                                    if (item != null) {
                                        TextView txtDocket = (TextView) item.findViewById(R.id.txt_cb_docket_no);
                                        String docketNo = txtDocket.getText().toString();
                                        if (docketNo.equals(dwbNo)) {
//                                        mList.removeView(item);
                                            mNewBranchList.remove(items);
                                            docketsSubmitted.add(docketNo);
                                        }
                                    }

                                }*/
                            }
                        }
                        listAdapter.notifyDataSetChanged();
                        // Show message on Submit
                        showSubmitAlert(docketsSubmitted);
                    } else {
                        Toast.makeText(ChangeBranchList.this, "Cannot update new branch for Dockets", Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                String serverMsg = getResources().getString(R.string.alert_msg_server_error);
                Toast.makeText(ChangeBranchList.this, serverMsg, Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void showSubmitAlert(ArrayList<String> docketsSubmitted) {
        if (docketsSubmitted != null && !docketsSubmitted.isEmpty()) {
            String successDockets = docketsSubmitted.toString();
            showAlert("Dockets submitted successfully \n" + successDockets);
        } else {
            Toast.makeText(ChangeBranchList.this, "No dockets branch updated!", Toast.LENGTH_SHORT).show();
        }
    }

    public void showAlert(String msg) {
        AlertDialog alertDialog = new AlertDialog.Builder(ChangeBranchList.this).create();
//        alertDialog.setTitle("");
        alertDialog.setMessage(msg);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setCancelable(false);
        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                Intent intent = new Intent(ChangeBranchList.this, ChangeDocketBranch.class);
                intent.putExtra("isUserCM", isUserCM);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
//                finish();
            }
        });
        alertDialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (progressDisplay != null)
            progressDisplay.dismissProgressDialog(pDialog);
    }
}