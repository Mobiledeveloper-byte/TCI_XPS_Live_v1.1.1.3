package com.tciexp.ba.user.employee.credit.activity;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.commons.ProgressDisplay;
import com.tciexp.ba.user.employee.credit.CreditModel;
import com.tciexp.ba.user.employee.credit.fragment.CreditApprovalFrag;
import com.tciexp.ba.user.employee.credit.fragment.CreditReApprovalFrag;
import com.tciexp.ba.user.employee.credit.fragment.CreditRequestFrag;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;

/**
 * Created by IT_NAVDEEP on 6/3/2017.
 */

public class CreditPolicyActivity extends AppCompatActivity implements CreditApprovalFrag.ICreditApproval,
        CreditReApprovalFrag.ICreditReApproval, CreditRequestFrag.ICreditRequest, View.OnClickListener {
    private static final String TAG = "CreditPolicyActivity";
    //Check User Type
    private static String mUserType = "";
    // Currently open Fragment
    private static final int REQUEST_CREDIT_APPROVAL = 0;
    private static final int REQUEST_CREDIT_REAPPROVAL = 1;
    private static final int REQUEST_CREDIT_REQUEST = 2;
    // Button Action
    private static final int REQUEST_ACTION_CREDIT_APPROVE = 11;
    private static final int REQUEST_ACTION_CREDIT_REJECT = 12;
    private static final int REQUEST_ACTION_CREDIT_REQUEST = 13;

    private TabLayout tabs;
    private ViewPager viewPager;
    // NOTE:: Reject button also acts as Request button
    private Button mApprove, mReject;
    private ArrayList<CreditModel> mApprovalModelList;
    private ArrayList<CreditModel> mReApprovalModelList;
    private ArrayList<CreditModel> mRequestModelList;
    // Progress bar
    private ProgressDisplay progressDisplay = new ProgressDisplay();
    private ProgressDialog pDialog;

    private String mUserSelectedOption = "", mCreditAction = "";
    private SearchView mSearch;
    private CreditRequestFrag request;
    private CreditApprovalFrag approval;
    private CreditReApprovalFrag reApproval;
    private TextView mHeading;
    private int mVisibleFragPos = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.credit_policy_main);

        mVisibleFragPos = 0;
        // Currently visible ViewPager position after Activity refresh


        // Check user of Credit Policy
        Intent extras = getIntent();
        mUserType = extras.getStringExtra("userType");

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            // Below LOLLIPOP API, we cannot change status bar color
            // Only Above Lollipop we can change status bar color
        }

        viewPager = (ViewPager) findViewById(R.id.viewPager);
        ViewPagerPageChangeListener pageChangeListener = new ViewPagerPageChangeListener();
        viewPager.addOnPageChangeListener(pageChangeListener);

        setViewPager(viewPager);

        tabs = (TabLayout) findViewById(R.id.tabs);
        tabs.setupWithViewPager(viewPager);

        mApprove = (Button) findViewById(R.id.btn_activity_approve);
        mApprove.setOnClickListener(this);

        mReject = (Button) findViewById(R.id.btn_activity_reject);
        mReject.setOnClickListener(this);

        mHeading = (TextView) findViewById(R.id.txt_heading_credit_policy);
        mHeading.setText("CREDIT POLICY");
        // Perform Search action
        mSearch = (SearchView) findViewById(R.id.search_credit_list);
        mSearch.setOnQueryTextListener(searchQueryListener);
        mSearch.setOnSearchClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mHeading.setText("");
            }
        });
        mSearch.setOnCloseListener(new SearchView.OnCloseListener() {
            @Override
            public boolean onClose() {
                mHeading.setText("CREDIT POLICY");
//                if (damrageDetailsLst != null && !damrageDetailsLst.isEmpty()) {
//                    adapter = null;
//                    DamrageListAdapter updateAdapter = new DamrageListAdapter(damrageDetailsLst);
//                    damrageListview.setAdapter(updateAdapter);
//                    adapter = updateAdapter;
//                }
                return false;
            }
        });


        ////////////////////////////
        int currentViewPagerPos = extras.getIntExtra("currentFrag", -1);
        if (currentViewPagerPos != -1) {
            mVisibleFragPos = currentViewPagerPos;
            viewPager.setCurrentItem(currentViewPagerPos);
        }
    }

    SearchView.OnQueryTextListener searchQueryListener = new SearchView.OnQueryTextListener() {
        @Override
        public boolean onQueryTextSubmit(String query) {
            return false;
        }

        @Override
        public boolean onQueryTextChange(String newText) {
            if (approval != null && mVisibleFragPos == 0) {
                if (CreditApprovalFrag.adapter != null) {
                    CreditApprovalFrag.adapter.filter(newText);
                    CreditApprovalFrag.adapter.notifyDataSetChanged();
                }
            } else if (reApproval != null && mVisibleFragPos == 1) {
                if (CreditReApprovalFrag.adapter != null) {
                    CreditReApprovalFrag.adapter.filter(newText);
                    CreditReApprovalFrag.adapter.notifyDataSetChanged();
                }
            } else if (request != null && mVisibleFragPos == 2) {
                if (CreditRequestFrag.adapter != null) {
                    CreditRequestFrag.adapter.filter(newText);
                    CreditRequestFrag.adapter.notifyDataSetChanged();
                }
            }
            return false;
        }
    };

    protected void setViewPager(ViewPager viewPager) {
        ViewPagerAdapter viewPagerAdapter = new ViewPagerAdapter(getSupportFragmentManager());
        //////////////////////////
        Bundle bundle = new Bundle();
        bundle.putString("userType", mUserType);
        approval = new CreditApprovalFrag();
        reApproval = new CreditReApprovalFrag();
        approval.setArguments(bundle);
        reApproval.setArguments(bundle);
        /////////////////////////
        viewPagerAdapter.addFrag(approval, getResources().getString(R.string.credit_approve));
        viewPagerAdapter.addFrag(reApproval, getResources().getString(R.string.credit_reapprove));
        if (!mUserType.equals("CFO")) {
            request = new CreditRequestFrag();
            viewPagerAdapter.addFrag(request, getResources().getString(R.string.credit_request));
        }
        viewPager.setAdapter(viewPagerAdapter);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_activity_approve:
                currentVisiblePageAction(REQUEST_ACTION_CREDIT_APPROVE);
                break;

            case R.id.btn_activity_reject:
                Button rejectOrRequest = (Button) v;
                String action = rejectOrRequest.getText().toString();
                if (action.equalsIgnoreCase("reject")) {
                    currentVisiblePageAction(REQUEST_ACTION_CREDIT_REJECT);
                } else if (action.equalsIgnoreCase("request")) {
                    currentVisiblePageAction(REQUEST_ACTION_CREDIT_REQUEST);
                }
                break;

            default:
                break;
        }
    }

    public class ViewPagerAdapter extends FragmentPagerAdapter {
        private ArrayList<Fragment> fragmentList = new ArrayList<>();
        private ArrayList<String> fragmentTitleList = new ArrayList<>();

        public ViewPagerAdapter(FragmentManager fragmentManager) {
            super(fragmentManager);
        }

        @Override
        public Fragment getItem(int position) {
            return fragmentList.get(position);
        }

        @Override
        public int getCount() {
            return fragmentList.size();
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return fragmentTitleList.get(position);
        }

        public void addFrag(Fragment fragment, String fragmentTitle) {
            fragmentList.add(fragment);
            fragmentTitleList.add(fragmentTitle);
        }

        @Override
        public int getItemPosition(Object object) {
            return POSITION_NONE;
            //return super.getItemPosition(object);
        }
    }

    public class ViewPagerPageChangeListener implements ViewPager.OnPageChangeListener {

        @Override
        public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

        }

        @Override
        public void onPageSelected(int position) {
            Fragment selectedFrag = getSupportFragmentManager().findFragmentByTag("android:switcher:" + R.id.viewPager + ":" + viewPager.getCurrentItem());
            if (selectedFrag != null) {
                // Refresh/Reload currently visible fragment
                FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
                ft.detach(selectedFrag);
                ft.attach(selectedFrag);
                ft.commit();
            }

            // Hide button for Request TAB
            if (position == 0) {
                mVisibleFragPos = 0;
                mApprove.setVisibility(View.VISIBLE);
                mReject.setText(getResources().getString(R.string.credit_btn_reject));
            } else if (position == 1) {
                mVisibleFragPos = 1;
                mApprove.setVisibility(View.VISIBLE);
                mReject.setText(getResources().getString(R.string.credit_btn_reject));
            } else if (position == 2) {
                mVisibleFragPos = 2;
                mApprove.setVisibility(View.GONE);
                mReject.setText(getResources().getString(R.string.credit_btn_request));
            }
        }

        @Override
        public void onPageScrollStateChanged(int state) {

        }
    }


    @Override
    public void creditApprovalResult(ArrayList<CreditModel> approvalSelectionList) {
        mApprovalModelList = approvalSelectionList;
    }

    @Override
    public void creditReApprovalResult(ArrayList<CreditModel> reApprovalSelectionList) {
        //mApprovalModelList = reApprovalSelectionList;
        mReApprovalModelList = reApprovalSelectionList;
    }

    @Override
    public void creditRequestResult(ArrayList<CreditModel> creditRequestResult) {
        mRequestModelList = creditRequestResult;
    }


    /***********************************   Helper methods   *****************************************/

    protected void currentVisiblePageAction(int requestActionFlag) {
        Fragment currentVisibleFrag = getSupportFragmentManager().findFragmentByTag("android:switcher:" + R.id.viewPager + ":" + viewPager.getCurrentItem());
        //Log.d(TAG, "onClick: currentViewPager---> " + viewPager.getCurrentItem());
                /*
                 * In tabLayout, invoking getCurrentItem(); if first tab is visible in viewPager, it returns 1
                 * second tab returns 2, third return 3 and so on..
                 */
        if (currentVisibleFrag != null) {
            int currentFrag = viewPager.getCurrentItem();
            if (currentFrag == REQUEST_CREDIT_APPROVAL) {
                mUserSelectedOption = "APP";
                userSelectedListAction(REQUEST_CREDIT_APPROVAL, requestActionFlag);
            } else if (currentFrag == REQUEST_CREDIT_REAPPROVAL) {
                mUserSelectedOption = "REAPP";
                userSelectedListAction(REQUEST_CREDIT_REAPPROVAL, requestActionFlag);
            } else if (currentFrag == REQUEST_CREDIT_REQUEST) {
                mUserSelectedOption = "REQ";
                userSelectedListAction(REQUEST_CREDIT_REQUEST, requestActionFlag);
            }
        }

//        int size = CreditListAdapter.modelList.size();
//        for (int i = 0; i < size; i++) {
//            System.out.println(TAG + " cmRemarks " + i + " == " + CreditListAdapter.modelList.get(i).getCmRemarks());
//            boolean selection = CreditListAdapter.modelList.get(i).isSelected();
//            System.out.println(TAG + " cmRemarks " + i + " ~~ " + selection);
//        }
    }

    /************************************************
     *
     * @param requestFlag --
     * @param reqActionFlag
     ***************************************************/

    protected void userSelectedListAction(int requestFlag, int reqActionFlag) {
        ArrayList<CreditModel> selectedList = null;
        ArrayList<CreditModel> creditActionList = new ArrayList<>();
        if (requestFlag == REQUEST_CREDIT_APPROVAL) {
            selectedList = CreditApprovalFrag.CreditApprovalListAdapter.approvalModelList;
        } else if (requestFlag == REQUEST_CREDIT_REAPPROVAL) {
            selectedList = CreditReApprovalFrag.CreditReApprovalListAdapter.reapprovalModelList;
        } else if (requestFlag == REQUEST_CREDIT_REQUEST) {
            selectedList = CreditRequestFrag.CreditApprvlRequestListAdapter.apprvlRequestModelList;
        }
        // Check whether any item from list is selected or not!
        if (isAnyListItemSelected(selectedList)) {
            int len = selectedList.size();
            for (int i = 0; i < len; i++) {
                // --------------- Below code For LOG's purpose ----------------------//
                String rmrks = selectedList.get(i).getCmRemarks();
                if (!rmrks.isEmpty()) {
                    System.out.println(TAG + " selectedList==> " + i + " == " + rmrks);
                }
                if (mUserType.equals("CFO")) {
                    String apprvlDays = selectedList.get(i).getCreditDays();
                    if (!apprvlDays.isEmpty()) {
                        //System.out.println(TAG + " selectedList==> APP DAYS::" + i + " ** " + apprvlDays);
                    }
                }

                // --------------- end ----------------------//


                // Controlling Manager remarks are must..Check if not empty!!
                if (selectedList.get(i).isSelected() &&
                        selectedList.get(i).getCmRemarks().isEmpty()) {
                    Util.showAlertMessage(CreditPolicyActivity.this, "", "Remarks cannot be empty", 0);
                    return;
                }
                // CFO EDITED apprvl days cannot be empty
                if (mUserType.equals("CFO") && reqActionFlag != REQUEST_ACTION_CREDIT_REJECT) {
                    if (selectedList.get(i).isSelected() &&
                            selectedList.get(i).getCreditDays().isEmpty()) {
                        Util.showAlertMessage(CreditPolicyActivity.this, "", "Approval days cannot be empty", 0);
                        return;
                    }
                }

                // Below code is just for LOG's
                boolean selection = selectedList.get(i).isSelected();
                if (selection) {
                    System.out.println(TAG + " selectedList==> " + i + " ~~ " + selection);
                    creditActionList.add(selectedList.get(i));
                }
            }
            Log.d(TAG, "userSelectedListAction: PRINT AFTER RETURNING !!!");

            if (creditActionList != null) {
                performUserAction(requestFlag, reqActionFlag, creditActionList);
            } else {
                String msg = getResources().getString(R.string.alert_someting_wrong);
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
        } else {
            Util.showAlertMessage(CreditPolicyActivity.this, "Alert!", "Please make a selection from List", 0);
            return;
        }
    }

    protected boolean isAnyListItemSelected(ArrayList<CreditModel> selectedList) {
        int count = 0;
        if (selectedList == null) {
            return false;
        }
        int len = selectedList.size();
        for (int i = 0; i < len; i++) {
            if (selectedList.get(i).isSelected()) {
                count++;
            }
        }
        if (count > 0) {
            return true;
        }
        return false;
    }

    protected void performUserAction(int requestFlag, int reqActionFlag, ArrayList<CreditModel> creditList) {
        ArrayList<Boolean> isListSelected = new ArrayList<>();
        Iterator<Boolean> itr = isListSelected.listIterator();

        if (requestFlag == REQUEST_CREDIT_APPROVAL) {
            if (reqActionFlag == REQUEST_ACTION_CREDIT_APPROVE) {
                mCreditAction = "A";
                creditApprove(creditList);
            } else if (reqActionFlag == REQUEST_ACTION_CREDIT_REJECT) {
                mCreditAction = "REJ";
                creditReject(creditList);
            }
        } else if (requestFlag == REQUEST_CREDIT_REAPPROVAL) {
            if (reqActionFlag == REQUEST_ACTION_CREDIT_APPROVE) {
                mCreditAction = "A";
                creditApprove(creditList);
            } else if (reqActionFlag == REQUEST_ACTION_CREDIT_REJECT) {
                mCreditAction = "REJ";
                creditReject(creditList);
            }
        } else if (requestFlag == REQUEST_CREDIT_REQUEST) {
            if (reqActionFlag == REQUEST_ACTION_CREDIT_REQUEST) {
                mCreditAction = "REQ";
                creditRequest(creditList);
            }
        }
    }

    // Button actions

    protected void creditApprove(ArrayList<CreditModel> approveList) {
//        Toast.makeText(CreditPolicyActivity.this, "Credit Approved", Toast.LENGTH_SHORT).show();
        commonCreditAction(approveList);
    }

    protected void creditReject(ArrayList<CreditModel> rejectList) {
//        Toast.makeText(CreditPolicyActivity.this, "Credit Rejected", Toast.LENGTH_SHORT).show();
        mUserSelectedOption = "REJ";
        commonCreditAction(rejectList);
    }

    protected void creditRequest(ArrayList<CreditModel> requestList) {
//        Toast.makeText(CreditPolicyActivity.this, "Credit Requested", Toast.LENGTH_SHORT).show();
        commonCreditAction(requestList);
    }

    public void commonCreditAction(ArrayList<CreditModel> creditList) {
        String[] keys = {"region", "controlling", "branch", "approval_user", "approval_remarks",
                "pan", "approval_level", "approved_days", "request_no"};

        ArrayList<LinkedHashMap<String, String>> selectedList = new ArrayList<>();
        for (int i = 0; i < creditList.size(); i++) {
            LinkedHashMap<String, String> selectedListItem = new LinkedHashMap<>();
            CreditModel model = creditList.get(i);
            selectedListItem.put("region", model.getRegion());
            selectedListItem.put("controlling", model.getControlling());
            selectedListItem.put("branch", model.getBranch());
            String staffCode = Util.getStringPreferences(CreditPolicyActivity.this, Util.PREFS_EMP_CODE, "");
            if (staffCode.isEmpty()) {
                String msg = getResources().getString(R.string.alert_someting_wrong);
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                return;
            }
            selectedListItem.put("approval_user", staffCode);
            selectedListItem.put("approval_remarks", model.getCmRemarks());
            selectedListItem.put("pan", model.getPan());
            selectedListItem.put("approval_level", model.getApprovalLevel());
            String appDays = model.getCreditDays().isEmpty() ? "0" : model.getCreditDays();
            selectedListItem.put("approved_days", appDays);
            selectedListItem.put("request_no", model.getRequestNo());

            selectedList.add(selectedListItem);
        }
        JSONArray reqArr = Util.createJsonArrayFromList(keys, selectedList);
        String staffcode = Util.getStringPreferences(CreditPolicyActivity.this, Util.PREFS_EMP_CODE, "");
        String brn = Util.getStringPreferences(CreditPolicyActivity.this, Util.PREFS_EMP_BRANCH, "");
        String option = mUserSelectedOption;
        String roleType = mUserType;
        String appReq = mCreditAction;

        if (Util.isNetworkAvailable(CreditPolicyActivity.this)) {
            new CreditActionSubmitAsync(staffcode, brn, option, roleType, appReq, reqArr).execute();
        } else {
            String title = getResources().getString(R.string.title_internet_connection);
            String msg = getResources().getString(R.string.check_internet_connection);
            Util.showAlertMessage(this, title, msg, R.drawable.wirelessntwrk);
        }
    }

    public class CreditActionSubmitAsync extends AsyncTask<Void, Void, String> {
        private final String METHOD = MethodsConstants.METHOD_CREDIT_POLICY_SUBMIT;
        private final String URL = Util.TestURL(CreditPolicyActivity.this);
        private final String NAMESPACE = Util.NameSpace();
        private JSONArray reqJsonArr;
        private String staffcode, brn, option, roleType, appReq;

        public CreditActionSubmitAsync(String staffcode, String brn, String option,
                                       String roletype, String appReq, JSONArray reqJsonArr) {
            this.staffcode = staffcode;
            this.brn = brn;
            this.option = option;
            this.roleType = roletype;
            this.appReq = appReq;
            this.reqJsonArr = reqJsonArr;
        }

        @Override
        protected void onPreExecute() {
            pDialog = progressDisplay.showProgressDialog(CreditPolicyActivity.this, pDialog);
        }

        @Override
        protected String doInBackground(Void... params) {
            CRMSoapCall soapCall = new CRMSoapCall();
            HashMap<String, String> pairs = new HashMap<>();

            /**
             *  option     :  Approval = APP, Reapproval = REJ [REAPP], Request = REQ
             *  roletype   :  CM, RM, CFO
             *  app_req    :  A, REJ, REQ
             */
            pairs.put("staffcode", staffcode);
            pairs.put("brn", brn);
            pairs.put("option", option);
            pairs.put("roletype", roleType);
            pairs.put("app_req", appReq);
            pairs.put("json", reqJsonArr.toString());
            return soapCall.SoapCallingSTR(URL, METHOD, NAMESPACE, pairs);
        }

        @Override
        protected void onPostExecute(String s) {
            if (CreditPolicyActivity.this.isFinishing()) {
                return;
            }
            progressDisplay.dismissProgressDialog(pDialog);
            if (s != null) {
                try {
                    JSONObject resultObj = new JSONObject(s);
                    // {"MESSAGE":"Please Enter Approval Days Greater Than 90","SUCCESS":"FALSE"}
                    String msg = resultObj.getString("MESSAGE");
                    Util.showAlertMessage(CreditPolicyActivity.this, "", msg, 0);
                    // On SUCCESS = TRUE, refresh Activity
                    if (resultObj.getString("SUCCESS").equals("TRUE")) {
                        showAlertAndPerformAction(msg);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                String msg = getResources().getString(R.string.alert_msg_server_error);
                Util.showAlertMessage(CreditPolicyActivity.this, "", msg, 0);
            }
        }

        public void showAlertAndPerformAction(String msg) {
            AlertDialog alertDialog = new AlertDialog.Builder(CreditPolicyActivity.this).create();
            alertDialog.setTitle("");
            alertDialog.setCanceledOnTouchOutside(false);
            alertDialog.setMessage(msg);
            alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                    refreshActivity();
                }
            });
            alertDialog.show();
        }

        public void refreshActivity() {
            Intent intent = getIntent();
            intent.putExtra("currentFrag", viewPager.getCurrentItem());
            intent.putExtra("userType", mUserType);
            finish();
            startActivity(intent);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (progressDisplay != null)
            progressDisplay.dismissProgressDialog(pDialog);
    }
}
