package com.tciexp.ba.user.employee.newbranch;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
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
import java.util.HashSet;

/**
 * Created by IT_NAVDEEP on 7/13/2017.
 */

public class ChangeDocketBranch extends Activity implements View.OnClickListener, View.OnFocusChangeListener {
    private static final String TAG = "ChangeDocketBranch";
    private EditText mDocketChange;
    private EditText mNewBranch;
    private Button mView, mReset, mOk, mDelete;
    private LinearLayout noOfDockets;
    private int mMaxDocket = 0;
    private TextView[] mDocketCounter;
    private EditText[] mDocketNo;
    private ArrayList<String> docketList;
    private boolean isUserCM = false;
    private ArrayList<String> cmBranches;
    private ProgressDisplay progressDisplay = new ProgressDisplay();
//    private Spinner mSelectBranch;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.change_branch);
        Util.setActionBar(this);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);

        noOfDockets = (LinearLayout) findViewById(R.id.layout_cb_dockets_to_change);
        mNewBranch = (EditText) findViewById(R.id.etxt_cb_new_branch);
        mNewBranch.setOnFocusChangeListener(this);
        mDocketChange = (EditText) findViewById(R.id.etxt_cb_docket_to_change);
        mView = (Button) findViewById(R.id.btn_cb_view);
        mView.setOnClickListener(this);
        mReset = (Button) findViewById(R.id.btn_cb_reset);
        mReset.setOnClickListener(this);
        mOk = (Button) findViewById(R.id.btn_cb_dockets_count_ok);
        mOk.setOnClickListener(this);

        Intent extra = getIntent();
        isUserCM = extra.getBooleanExtra("isUserCM", false);
        if (isUserCM) {
            if (Util.isNetworkAvailable(this)) {
                new CheckDeliveryBranch().execute();
            } else {
                String title = getResources().getString(R.string.title_internet_connection);
                String msg = getResources().getString(R.string.check_internet_connection);
                Util.showAlertMessage(this, title, msg, R.drawable.wirelessntwrk);
            }
        }

//        mDelete = (Button) findViewById(R.id.btn_cb_dockets_count_delete);
//        mDelete.setOnClickListener(this);

//        new CheckDeliveryLogin().execute();
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        if (!hasFocus) {
            switch (v.getId()) {
                case R.id.etxt_cb_new_branch:
                    String newBranch = mNewBranch.getText().toString();
                    if (!newBranch.startsWith("X") && newBranch.length() != 4) {
                        mNewBranch.setError("Please enter valid branch code");
//                    Toast.makeText(this, "Please enter valid Branch code", Toast.LENGTH_SHORT).show();
                        mNewBranch.setText("");
//                        mDocketChange.clearFocus();
//                        mDocketChange.
//                        mNewBranch.requestFocus();
                    } else {
                        if (isUserCM) {
                            checkControllingMgrBranch();
                        }
                    }
                    break;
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
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_cb_view:
                if (isUserCM) {
                    checkControllingMgrBranch();
                } else {
                    viewCheck();
                }
                break;
            case R.id.btn_cb_reset:
                showResetAlert();
                break;
            case R.id.btn_cb_dockets_count_ok:
                if (mMaxDocket == 9)
                    Toast.makeText(this, "You have reached the maximum limit", Toast.LENGTH_SHORT).show();
                else
                    addNewDocketToChange();
                break;
            case R.id.btn_cb_dockets_count_delete:
//                deleteLastAddedLayout();
                break;
        }
    }

    public void checkControllingMgrBranch() {
        String newBranch = mNewBranch.getText().toString();
        if (cmBranches != null) {
            if (cmBranches.contains(newBranch))
                viewCheck();
            else {
                //Toast.makeText(this, "Delivery branch not under your controlling", Toast.LENGTH_LONG).show();
                Util.showAlertMessage(ChangeDocketBranch.this, "", "Either invalid delivery branch or not under your controlling!", 0);
            }
        } else {
            Util.showAlertMessageAndFinish(ChangeDocketBranch.this, "", "Something went wrong..Retry", 0);
        }
    }

    public void deleteLastAddedLayout() {
        int docketsLayoutCount = noOfDockets.getChildCount();
        if (docketsLayoutCount != 0) {
            for (int i = docketsLayoutCount; i > docketsLayoutCount - 1; i--) {
                View child = noOfDockets.getChildAt(docketsLayoutCount - 1);
                child.setVisibility(View.GONE);
                noOfDockets.removeViewInLayout(child);
            }
        }
    }

    public void showResetAlert() {
        final AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setTitle("Reset to Default!");
        alert.setMessage("Are you sure you want to reset?");
        alert.setNeutralButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        alert.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent refresh = getIntent();
                refresh.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                startActivity(refresh);
                finish();
            }
        });
        alert.show();
    }

    public void addNewDocketToChange() {
        LinearLayout newDocketLayout = new LinearLayout(ChangeDocketBranch.this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 16);
        newDocketLayout.setLayoutParams(params);

        EditText docketNo = new EditText(ChangeDocketBranch.this);
        docketNo.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f));
//        docketNo.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 50));
        docketNo.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});
        docketNo.setInputType(InputType.TYPE_CLASS_NUMBER);
        docketNo.setBackground(getResources().getDrawable(R.drawable.etxt_shape));
        docketNo.setPadding(16, 0, 0, 0);
        newDocketLayout.addView(docketNo);

        noOfDockets.addView(newDocketLayout);
        mMaxDocket++;
    }

 /*   public void noOfDocketsToChange(int count) {
        noOfDockets.removeAllViews();
        mDocketCounter = new TextView[count];
        mDocketNo = new EditText[count];

        for (int i = 0; i < count; i++) {
            LinearLayout newDocketLayout = new LinearLayout(ChangeDocketBranch.this);
            newDocketLayout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            mDocketCounter[i] = new TextView(ChangeDocketBranch.this);
            mDocketCounter[i].setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.5f));
            newDocketLayout.addView(mDocketCounter[i]);
            mDocketCounter[i].setTypeface(Typeface.DEFAULT_BOLD);
            mDocketCounter[i].setText(i + 1 + " :");

            mDocketNo[i] = new EditText(ChangeDocketBranch.this);
            mDocketNo[i].setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f));
            mDocketNo[i].setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});
            mDocketNo[i].setInputType(InputType.TYPE_CLASS_NUMBER);
            mDocketNo[i].setBackground(getResources().getDrawable(R.drawable.etxt_shape));
            newDocketLayout.addView(mDocketNo[i]);

            noOfDockets.addView(newDocketLayout);
        }
    }*/

    public void viewCheck() {
        HashSet<String> docketSet = new HashSet<>();
        String newBranch = mNewBranch.getText().toString().toUpperCase();
        String docketChange = mDocketChange.getText().toString();

        if (newBranch.isEmpty()) {
            Toast.makeText(this, "Please enter New Branch for Dockets", Toast.LENGTH_SHORT).show();
            return;
        } else if (!newBranch.startsWith("X")) {
            Toast.makeText(this, "Please enter valid Branch code", Toast.LENGTH_SHORT).show();
            return;
        }
        //Log.d(TAG, "viewCheck: " + " NEW Branch::  " + newBranch + "docketChange:: " + docketChange);

        int docketsLayoutCount = noOfDockets.getChildCount();
        docketList = new ArrayList<>();
        if (docketChange.isEmpty()) {
            // Do nothing
        } else if (Util.isDocketNoValid(docketChange)) {
            docketList.add(docketChange);
            docketSet.add(docketChange);
        } else {
            Toast.makeText(this, "Docket No. " + docketChange + " is not valid!", Toast.LENGTH_LONG).show();
            return;
        }
        if (docketsLayoutCount > 0) {
            for (int i = 0; i < docketsLayoutCount; i++) {
                LinearLayout layout = (LinearLayout) noOfDockets.getChildAt(i);
                int etxtCount = layout.getChildCount();
                for (int j = 0; j < etxtCount; j++) {
                    EditText etxt = (EditText) layout.getChildAt(0);
                    //Log.d(TAG, "viewCheck: =========>" + etxt.getText());

                    String docketNo = etxt.getText().toString();
                    if (docketNo.isEmpty()) {
                        // Do Nothing
                    } else if (Util.isDocketNoValid(docketNo)) {
                        docketList.add(docketNo);
                        boolean isDocketUnique = docketSet.add(docketNo);
                        if (!isDocketUnique) {
                            Util.showAlertMessage(this, "", "Duplicate Docket no. not allowed", 0);
                            return;
                        }
                    } else {
                        Toast.makeText(this, "Docket No. " + docketNo + " is not valid!", Toast.LENGTH_LONG).show();
                        return;
                    }
                }
            }
        }
        if (!docketList.isEmpty()) {
            JSONArray newBrnDockets = createJsonArrayFromdocketList(docketList);
            new GetNewBranchDocketListAsync(newBrnDockets, newBranch).execute();
        } else {
            Toast.makeText(this, "Please enter docket number", Toast.LENGTH_SHORT).show();
        }
    }

    public JSONArray createJsonArrayFromdocketList(ArrayList<String> docketList) {
        int len = docketList.size();
        JSONArray docketArr = new JSONArray();
        for (int i = 0; i < len; i++) {
            JSONObject docketNo = new JSONObject();
            try {
                docketNo.put("docketNo", docketList.get(i));
                docketArr.put(docketNo);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return docketArr;
    }

   /* public class CheckDeliveryLogin extends AsyncTask<Void, Void, String> {
        private ProgressDialog pd;
        private final String METHOD = MethodsConstants.METHOD_CHECK_DELIVERY_LOGIN;
        private final String URL = MapsUtils.TestURL();
        private final String NAMESPACE = MapsUtils.NameSpace();

        @Override
        protected void onPreExecute() {
            pd = new ProgressDialog(ChangeDocketBranch.this);
            String msg = getResources().getString(R.string.api_loading);
            pd.setMessage(msg);
            pd.setCancelable(false);
            pd.show();
        }

        @Override
        protected String doInBackground(Void... params) {
            CRMSoapCall soapCall = new CRMSoapCall();
            HashMap<String, String> pairs = new HashMap<>();
//            pairs.put("staff", UtilImage.getStringPreferences(ChangeDocketBranch.this, UtilImage.PREFS_EMP_CODE, ""));
            pairs.put("staff", MapsUtils.getStringPreferences(ChangeDocketBranch.this, MapsUtils.PREFS_EMP_CODE, ""));
            return soapCall.SoapCallingSTR(URL, METHOD, NAMESPACE, pairs);
        }

        @Override
        protected void onPostExecute(String response) {
            pd.dismiss();
            try {
                JSONObject resultObj = new JSONObject(response);
                String msg = resultObj.getString("MESSAGE");
                if (msg.equals("OK")) {
                    // Here user indicates -->  RIT = Regional IT, CM = cONTROLLING mANAGER, N = Not authorized employee
                    String user = resultObj.getString("IND");
                    MapsUtils.saveStringPreferences(ChangeDocketBranch.this, MapsUtils.PREFS_NEW_BRANCH_USER, user);
                    if (user.equals("CM")) {
                        // For only CM check branches, beacause of less in number
                        isUserCM = true;
                        new CheckDeliveryBranch().execute();
                    } else if (user.equals("N")) {
                        AlertDialog alert = new AlertDialog.Builder(ChangeDocketBranch.this).create();
                        alert.setMessage("You are not authorized to access");
                        alert.setCancelable(false);
                        alert.setCanceledOnTouchOutside(false);
                        alert.setButton(DialogInterface.BUTTON_NEUTRAL, "OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
//                                dialog.dismiss();
                                ChangeDocketBranch.this.finish();
                            }
                        });
                        alert.show();
                    } else if (user.equals("RIT")) {
                        // Do nothing
                    }
                } else {
                    Toast.makeText(ChangeDocketBranch.this, "Something went wrong..Please try again later", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }*/

    public class CheckDeliveryBranch extends AsyncTask<Void, Void, String> {
        private ProgressDialog pd;
        private final String METHOD = MethodsConstants.METHOD_CHECK_DELIVERY_BRANCH;
        private final String URL = Util.TestURL(ChangeDocketBranch.this);
        private final String NAMESPACE = Util.NameSpace();

        @Override
        protected void onPreExecute() {
            pd = new ProgressDialog(ChangeDocketBranch.this);
            String msg = getResources().getString(R.string.api_loading);
            pd.setMessage(msg);
            pd.setCancelable(false);
            pd.show();
        }

        @Override
        protected String doInBackground(Void... params) {
            CRMSoapCall soapCall = new CRMSoapCall();
            HashMap<String, String> pairs = new HashMap<>();
//            pairs.put("staff", "26901M");
            pairs.put("staff", Util.getStringPreferences(ChangeDocketBranch.this, Util.PREFS_EMP_CODE, ""));
            return soapCall.SoapCallingSTR(URL, METHOD, NAMESPACE, pairs);
        }

        @Override
        protected void onPostExecute(String response) {
            pd.dismiss();
            try {
                if (response != null) {
                    //Log.d(TAG, "onPostExecute: RESPONSE---> " + response);
                    JSONArray resultArr = new JSONArray(response);
                    int len = resultArr.length();
                    cmBranches = new ArrayList<>();
                    for (int i = 0; i < len; i++) {
                        JSONObject resultObj = resultArr.getJSONObject(i);
                        String branch = resultObj.getString("BRN");
                        cmBranches.add(branch);
                    }
                } else {
                    Toast.makeText(ChangeDocketBranch.this, "Something went wrong..Please try again later", Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }


    public class GetNewBranchDocketListAsync extends AsyncTask<Void, Void, String> {
        private ProgressDialog pd;
        private final String METHOD = MethodsConstants.METHOD_CHECK_DELIVERY_DWB;
        private final String URL = Util.TestURL(ChangeDocketBranch.this);
        private final String NAMESPACE = Util.NameSpace();
        private JSONArray newBrnDockets;
        private String newBranch;

        public GetNewBranchDocketListAsync(JSONArray newBrnDockets, String newBranch) {
            this.newBrnDockets = newBrnDockets;
            this.newBranch = newBranch;
        }

        @Override
        protected void onPreExecute() {
            pd = new ProgressDialog(ChangeDocketBranch.this);
            pd.setTitle("Validating..");
            pd.setMessage("Checking your permissions");
            pd.setCancelable(false);
            pd.show();
        }

        @Override
        protected String doInBackground(Void... params) {
            CRMSoapCall soapCall = new CRMSoapCall();
            HashMap<String, String> pairs = new HashMap<>();
//            pairs.put("staff", "26207K");
            pairs.put("staff", Util.getStringPreferences(ChangeDocketBranch.this, Util.PREFS_EMP_CODE, ""));
            pairs.put("brn", newBranch);
            pairs.put("app_data", newBrnDockets.toString());
            String user = Util.getStringPreferences(ChangeDocketBranch.this, Util.PREFS_NEW_BRANCH_USER, "");
            pairs.put("cm_rit", user);
            return soapCall.SoapCallingSTR(URL, METHOD, NAMESPACE, pairs);
        }

        @Override
        protected void onPostExecute(String response) {
            pd.dismiss();
            if (response != null) {
                //Log.d(TAG, "onPostExecute: RESPONSE---> " + response);
                try {
                    ArrayList<HashMap<String, String>> branchList = new ArrayList<>();

                    JSONArray resultArr = new JSONArray(response);
                    for (int i = 0; i < resultArr.length(); i++) {
                        HashMap<String, String> listDetail = new HashMap<>();
                        JSONObject resultObj = resultArr.getJSONObject(i);
                        listDetail.put("dwb", resultObj.getString("DWB_NO"));
                        listDetail.put("brn", resultObj.getString("DLY_BRN"));
                        listDetail.put("status", resultObj.getString("MESSAGE_RET"));
                        listDetail.put("msg", resultObj.getString("MESSAGE_DISP"));
                        listDetail.put("checked", "N");

                        if (resultObj.getString("DWB_NO").equals("null") &&
                                resultObj.getString("MESSAGE_RET").equals("NOTOK")) {
                            String msg = resultObj.getString("MESSAGE_DISP");
                            Util.showAlertMessage(ChangeDocketBranch.this, "", msg, 0);
                            return;
                        }
                        // To make few list items non-CLICKABLE
                        // Change Message of similar branches
                        if (resultObj.getString("DLY_BRN").equals(newBranch)) {
                            listDetail.put("status", "NOTOK");
                        }
                        branchList.add(listDetail);


                    }
                    ////////////////////
                    //  Adding dockets to changeBranch list, that are not found in webservice
                    ArrayList<String> webserviceDwb = new ArrayList<>();
                    for (int i = 0; i < branchList.size(); i++) {
                        webserviceDwb.add(branchList.get(i).get("dwb"));
                    }
//                    ArrayList<HashMap<String, String>> dwbNotFoundInWebservice = new ArrayList<>();
                    for (int i = 0; i < docketList.size(); i++) {
                        HashMap<String, String> docketDetail = new HashMap<>();
                        if (!webserviceDwb.contains(docketList.get(i))) {
                            // Dockets not found in webservice..Concat these docket to branchList
                            docketDetail.put("dwb", docketList.get(i));
                            docketDetail.put("brn", "");
                            docketDetail.put("status", "NOTOK");
                            docketDetail.put("msg", "");
                            branchList.add(docketDetail);
//                            dwbNotFoundInWebservice.add(docketList.get(i));
                            //Log.d(TAG, "onPostExecute: dwb==> " + branchList.toString());
                        }
                    }
                    ////////////////////
                    Intent newBranchList = new Intent(ChangeDocketBranch.this, ChangeBranchList.class);
                    newBranchList.putExtra("newBranchList", branchList);
                    // Dockets that are not changed to new Branch
                    newBranchList.putExtra("newBranch", newBranch);
                    newBranchList.putExtra("isUserCM", isUserCM);
                    //Log.d(TAG, "viewCheck: docktList:: " + branchList.toString());
                    startActivity(newBranchList);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                String serverError = getResources().getString(R.string.alert_msg_server_error);
                Toast.makeText(ChangeDocketBranch.this, serverError, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
