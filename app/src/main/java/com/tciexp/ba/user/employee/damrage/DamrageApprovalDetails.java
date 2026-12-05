package com.tciexp.ba.user.employee.damrage;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.commons.ProgressDisplay;
import com.tciexp.ba.user.employee.damrage.model.DamrageListModel;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 8/22/2017.
 */

public class DamrageApprovalDetails extends Activity implements View.OnClickListener {
    private static final String TAG = "DamrageApprovalDetails";
    private LinearLayout mLayoutRmAmnt, mLayoutRmCmnt, mLayoutCfoAmnt, mLayoutCfoCmnt;
    private TextView mDocketNo, mBookingBrn, mDeliveryBrn, mBasis, mActualDmr, mBrnDmr, mBrnRemarks;
    private EditText mCmDmr, mCmRemarks, mRmDmr, mRmRemarks, mCfoDmr, mCfoRemarks;
    private TextView mCmDmrTxt, mCmRemarksTxt, mRmDmrTxt, mRmRemarksTxt;
    private Button mApprove, mReject;
    private ProgressDisplay progressDisplay = new ProgressDisplay();
    private ProgressDialog pDialog;
    private String userType = "", mEmpCode = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.damrage_list_detail);

        mDocketNo = (TextView) findViewById(R.id.txt_dmr_docket_no);
        mBookingBrn = (TextView) findViewById(R.id.txt_dmr_booking_brn);
        mDeliveryBrn = (TextView) findViewById(R.id.txt_dmr_delivery_brn);
        mBasis = (TextView) findViewById(R.id.txt_dmr_basis);
        mActualDmr = (TextView) findViewById(R.id.txt_dmr_actual_dmr);
        mBrnDmr = (TextView) findViewById(R.id.txt_dmr_brn_dmr);
        mBrnRemarks = (TextView) findViewById(R.id.txt_dmr_brn_remarks);

        // Hidden texts for CM and RM
        mCmDmrTxt = (TextView) findViewById(R.id.txt_cm_dmr_amt);
        mCmRemarksTxt = (TextView) findViewById(R.id.txt_cm_dmr_remarks);
        mRmDmrTxt = (TextView) findViewById(R.id.txt_rm_dmr_amt);
        mRmRemarksTxt = (TextView) findViewById(R.id.txt_rm_dmr_remarks);

        mCmDmr = (EditText) findViewById(R.id.etxt_dmr_cm_dmr);
        mCmRemarks = (EditText) findViewById(R.id.etxt_dmr_cm_remarks);
        mRmDmr = (EditText) findViewById(R.id.etxt_dmr_rm_dmr);
        mRmRemarks = (EditText) findViewById(R.id.etxt_dmr_rm_remarks);
        mCfoDmr = (EditText) findViewById(R.id.etxt_dmr_cfo_dmr);
        mCfoRemarks = (EditText) findViewById(R.id.etxt_dmr_cfo_remarks);

        mLayoutRmAmnt = (LinearLayout) findViewById(R.id.layout_rm_amount);
        mLayoutRmCmnt = (LinearLayout) findViewById(R.id.layout_rm_remarks);
        mLayoutCfoAmnt = (LinearLayout) findViewById(R.id.layout_cfo_amount);
        mLayoutCfoCmnt = (LinearLayout) findViewById(R.id.layout_cfo_remarks);

        mApprove = (Button) findViewById(R.id.btn_damrage_approve);
        mReject = (Button) findViewById(R.id.btn_damrage_reject);
        mApprove.setOnClickListener(this);
        mReject.setOnClickListener(this);

        Intent extra = getIntent();
        userType = extra.getStringExtra("userTypeDtl");
        mEmpCode = extra.getStringExtra("empCode");

        // Setting layout visibility Acc. to userType
        setLayoutVisiblityByUserType();

        @SuppressWarnings("unchecked")
        ArrayList<DamrageListModel> damrageList = (ArrayList<DamrageListModel>) extra.getSerializableExtra("damrageDetails");
        int itemPosition = extra.getIntExtra("damrageItemPos", 0);
        setDamrageDetails(damrageList, itemPosition);
    }

    public void setLayoutVisiblityByUserType() {
        if (userType.equals("CM")) {
            // Hide RM/ CFO ==> WE ARE at first level
            mLayoutRmAmnt.setVisibility(View.GONE);
            mLayoutRmCmnt.setVisibility(View.GONE);
            mLayoutCfoAmnt.setVisibility(View.GONE);
            mLayoutCfoCmnt.setVisibility(View.GONE);
        } else if (userType.equals("RM")) {
            // Hide CM edittext for Dmr amnt and remarks ==> 2nd level
            mCmDmr.setVisibility(View.GONE);
            mCmRemarks.setVisibility(View.GONE);
            // show textviews for CM non-editable
            mCmDmrTxt.setVisibility(View.VISIBLE);
            mCmRemarksTxt.setVisibility(View.VISIBLE);
            // Change 1st LEVEL visibility
//            mLayoutRmAmnt.setVisibility(View.VISIBLE);
//            mLayoutRmCmnt.setVisibility(View.VISIBLE);
            mLayoutCfoAmnt.setVisibility(View.GONE);
            mLayoutCfoCmnt.setVisibility(View.GONE);
        } else if (userType.equals("CFO")) {
            // Hide edittext for CM, RM
            mCmDmr.setVisibility(View.GONE);
            mCmRemarks.setVisibility(View.GONE);
            mRmDmr.setVisibility(View.GONE);
            mRmRemarks.setVisibility(View.GONE);
            // show textviews for CM, RM non-editable
            mCmDmrTxt.setVisibility(View.VISIBLE);
            mCmRemarksTxt.setVisibility(View.VISIBLE);
            mRmDmrTxt.setVisibility(View.VISIBLE);
            mRmRemarksTxt.setVisibility(View.VISIBLE);
        } else {
            // Hiding buttons.. don't know user type
            mApprove.setVisibility(View.GONE);
            mReject.setVisibility(View.GONE);
        }
    }

    public void setDamrageDetails(ArrayList<DamrageListModel> damrageList, int itemPosition) {
        if (damrageList == null || damrageList.isEmpty()) {
            Toast.makeText(this, "No details found", Toast.LENGTH_SHORT).show();
        } else {
            DamrageListModel model = damrageList.get(itemPosition);
//            mDocketNo.setText(model.getDocketNo());
            String docketNoAndDate = model.getDocketNo() + " ( " + model.getDocketDate() + " ) ";
            mDocketNo.setText(docketNoAndDate);
            mBookingBrn.setText(model.getBookingBrn());
            mDeliveryBrn.setText(model.getDeliveryBrn());
            mBasis.setText(model.getAppLevl());
            mActualDmr.setText(model.getActualDamrage());
            mBrnDmr.setText(model.getBrnDmrAmt());
            mBrnRemarks.setText(model.getBrnDmrRemarks());
            if (userType.equals("RM")) {
                mCmDmrTxt.setText(model.getCmDmrAmt());
                mCmRemarksTxt.setText(model.getCmDmrRemarks());
            } else if (userType.equals("CFO")) {
                mCmDmrTxt.setText(model.getCmDmrAmt());
                mCmRemarksTxt.setText(model.getCmDmrRemarks());
                mRmDmrTxt.setText(model.getRmDmrAmt());
                mRmRemarksTxt.setText(model.getRmDmrRemarks());
            }
        }
    }

    @Override
    public void onClick(View v) {
        String reqApproval = "";
        if (v == mApprove) {
            // Approve flag = A
            reqApproval = "A";
        } else if (v == mReject) {
            // Reject flag = R
            reqApproval = "R";
        }
        if (userType.equals("CM")) {
            approveOrRejectDamrageRequest(reqApproval);
        } else {
            approveOrRejectReq(reqApproval);
        }
    }

    public void approveOrRejectReq(String flagApproval) {
        if (Util.isNetworkAvailable(this)) {
            String dwbNo = mDocketNo.getText().toString();
            if (dwbNo.contains(" ")) {
                dwbNo = dwbNo.substring(0, dwbNo.indexOf(" "));
            }
            String staffCode = mEmpCode;
            String empCode = Util.getStringPreferences(this, Util.PREFS_EMP_CODE, "0");
            //Log.d(TAG, "onClick: ========>" + empCode);
            String actualAmnt = mActualDmr.getText().toString();

            String userDmrAmnt = "", userRemarks = "";
            EditText etxtUserDmr = null, etxtUserRemarks = null;
            if (userType.equals("RM")) {
                etxtUserDmr = mRmDmr;
                etxtUserRemarks = mRmRemarks;
                userDmrAmnt = mRmDmr.getText().toString();
                userRemarks = mRmRemarks.getText().toString();
            } else if (userType.equals("CFO")){
                etxtUserDmr = mCfoDmr;
                etxtUserRemarks = mCfoRemarks;
                userDmrAmnt = mCfoDmr.getText().toString();
                userRemarks = mCfoRemarks.getText().toString();
            } else {
                Toast.makeText(this, "Error processing request", Toast.LENGTH_SHORT).show();
                return;
            }
            if (flagApproval.equals("R") || !userDmrAmnt.isEmpty()) {
                if (!userRemarks.isEmpty()) {
                    if (flagApproval.equals("R")) {
                        new DemurrageCmSubmitAsync(this, dwbNo, staffCode, actualAmnt, userDmrAmnt, userRemarks, flagApproval).execute();
                    } else {
                        actualAmnt = actualAmnt.isEmpty() ? "0" : actualAmnt;
                        userDmrAmnt = userDmrAmnt.isEmpty() ? "0" : userDmrAmnt;
                        int actualDmrAmnt = Integer.parseInt(actualAmnt);
                        int cmApprovedAmnt = Integer.parseInt(userDmrAmnt);
                        if (cmApprovedAmnt <= actualDmrAmnt) {
                            new DemurrageCmSubmitAsync(this, dwbNo, staffCode, actualAmnt, userDmrAmnt, userRemarks, flagApproval).execute();
                        } else {
                            Util.showAlertMessage(this, "", "Please enter an amount less than DEM AMT", 0);
                        }
                    }
                } else {
                    etxtUserDmr.clearFocus();
                    etxtUserRemarks.requestFocus();
                    Util.forceShowKeyboard(DamrageApprovalDetails.this, etxtUserRemarks);
                    Util.showAlertMessage(this, "", "Please enter your remarks", 0);
                }
            } else {
                etxtUserRemarks.clearFocus();
                etxtUserDmr.requestFocus();
                Util.forceShowKeyboard(DamrageApprovalDetails.this, etxtUserDmr);
                Util.showAlertMessage(this, "", "Please enter your DEM AMT", 0);
            }
        } else {
            String title = getResources().getString(R.string.title_internet_connection);
            String msg = getResources().getString(R.string.check_internet_connection);
            Util.showAlertMessage(this, title, msg, 0);
        }
    }

    public void approveOrRejectDamrageRequest(String flagApproval) {
        if (Util.isNetworkAvailable(this)) {
            String dwbNo = mDocketNo.getText().toString();
            if (dwbNo.contains(" ")) {
                dwbNo = dwbNo.substring(0, dwbNo.indexOf(" "));
            }
            String staffCode = mEmpCode;
            String empCode = Util.getStringPreferences(this, Util.PREFS_EMP_CODE, "0");
            //Log.d(TAG, "onClick: ========>" + empCode);
            String actualAmnt = mActualDmr.getText().toString();
            String cmDmrAmnt = mCmDmr.getText().toString();
            String cmRemarks = mCmRemarks.getText().toString();
            if (flagApproval.equals("R") || !cmDmrAmnt.isEmpty()) {
                if (!cmRemarks.isEmpty()) {
                    if (flagApproval.equals("R")) {
                        new DemurrageCmSubmitAsync(this, dwbNo, staffCode, actualAmnt, cmDmrAmnt, cmRemarks, flagApproval).execute();
                    } else {
                        actualAmnt = actualAmnt.isEmpty() ? "0" : actualAmnt;
                        cmDmrAmnt = cmDmrAmnt.isEmpty() ? "0" : cmDmrAmnt;
                        int actualDmrAmnt = Integer.parseInt(actualAmnt);
                        int cmApprovedAmnt = Integer.parseInt(cmDmrAmnt);
                        if (cmApprovedAmnt <= actualDmrAmnt) {
                            new DemurrageCmSubmitAsync(this, dwbNo, staffCode, actualAmnt, cmDmrAmnt, cmRemarks, flagApproval).execute();
                        } else {
                            Util.showAlertMessage(this, "", "Please enter an amount less than DEM AMT", 0);
                        }
                    }
                } else {
                    mCmDmr.clearFocus();
                    mCmRemarks.requestFocus();
                    Util.forceShowKeyboard(DamrageApprovalDetails.this, mCmRemarks);
                    Util.showAlertMessage(this, "", "Please enter your remarks", 0);
                }
            } else {
                mCmRemarks.clearFocus();
                mCmDmr.requestFocus();
                Util.forceShowKeyboard(DamrageApprovalDetails.this, mCmDmr);
                Util.showAlertMessage(this, "", "Please enter your DEM AMT", 0);
            }
        } else {
            String title = getResources().getString(R.string.title_internet_connection);
            String msg = getResources().getString(R.string.check_internet_connection);
            Util.showAlertMessage(this, title, msg, 0);
        }
    }

    public class DemurrageCmSubmitAsync extends AsyncTask<Void, Void, String> {
        Context context;
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_DEMURRAGE_CM_SUBMIT;
        final String URL = Util.TestURL(DamrageApprovalDetails.this);
        String docketNo, staffCode, actualAmnt, approvedAmnt, userRemarks, flagApproval;

        public DemurrageCmSubmitAsync(Context context, String docketNo, String staffCode, String actualAmnt, String approvedAmnt,
                                      String userRemarks, String flagApproval) {
            this.context = context;
            this.docketNo = docketNo;
            this.staffCode = staffCode;
            this.actualAmnt = actualAmnt;
            this.approvedAmnt = approvedAmnt;
            this.userRemarks = userRemarks;
            this.flagApproval = flagApproval;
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
            nameValue.put("docketno", docketNo);
            nameValue.put("staffcode", staffCode);
            nameValue.put("actualAmt", actualAmnt);
            nameValue.put("appAmt", approvedAmnt);
            nameValue.put("cm_remarks", userRemarks);
            nameValue.put("app_rej", flagApproval);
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
            if (DamrageApprovalDetails.this.isFinishing()) {
                return;
            }
            progressDisplay.dismissProgressDialog(pDialog);

            try {
                JSONObject jObj = new JSONObject(result);
                //Log.d(TAG, "onPostExecute: result =====>" + result);
                String status = jObj.getString("SUCCESS");
                String msg = jObj.getString("MESSAGE");
                if (status.equals("TRUE")) {
                    showAlertAction(msg);
                } else {
                    Util.showAlertMessage(context, "", msg, 0);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        public void showAlertAction(String msg) {
            AlertDialog alert = new AlertDialog.Builder(context).create();
            alert.setMessage(msg);
            alert.setCanceledOnTouchOutside(false);
            alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
//                    Intent damrageList = new Intent(DamrageApprovalDetails.this, DamrageApprovalList.class);
//                    damrageList.putExtra("userType", userType);
//                    damrageList.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    damrageList.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(damrageList);
                    Intent returnIntent = new Intent();
                    returnIntent.putExtra("userType", userType);
                    setResult(RESULT_OK, returnIntent);
                    finish();
                }
            });
            alert.show();
        }
    }

    @Override
    protected void onDestroy() {
        if (progressDisplay != null)
            progressDisplay.dismissProgressDialog(pDialog);
        super.onDestroy();
    }
}