package com.tciexp.ba.user.ba.sticker_scanning;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputLayout;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.tciexp.ba.R;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateLocalDbResponse;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringResponse;
import com.tciexp.ba.user.ba.sticker_scanning.async.OutscanB2hCheckLorryAsync;
import com.tciexp.ba.user.ba.sticker_scanning.async.OutscanB2hLocalReportAsync;
import com.tciexp.ba.user.ba.sticker_scanning.async.OutscanB2hReportSummaryAsync;
import com.tciexp.ba.user.ba.sticker_scanning.async.OutscanB2hSubmitAsync;
import com.tciexp.ba.user.ba.sticker_scanning.model.StickerDetailsModel;
import com.tciexp.ba.user.ba.sticker_scanning.model.StickerLocalReportModel;
import com.tciexp.ba.user.ba.sticker_scanning.model.StickerSubmitModel;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;

/**
 * Created by IT_NAVDEEP on 9/21/2018.
 */

public class StickerScanningActivity extends AppCompatActivity implements View.OnClickListener {
    private String TAG = "StickerScanningActivity";
    private TextInputLayout mVehicleNoWrapper;
    private EditText mVehicleNo, mCurrScannedSticker, mAllScannedStickers, mUnscanStickerNo;
    //    private TextInputEditText mVehicleNo;
    private TextView mOptionTitle, mLastSacan, mTotalScan, mScanStatus;
    private Button mReset, mSubmit, mReport, mLocalDbReport, mVehicleOk, mUnscanSubmit, mBarcodeScan, mCustReport;
    private DBHandler_Delivery db;
    private Toolbar mToolbar;
    private ArrayList<StickerSubmitModel> outscanDtl;
    private LinearLayout llHideShowButtons, llHideShowStickerDetails, llUnscanSticker, llUnscanHeading;
    private Date startDate, stopDate;
    private IntentIntegrator mIntegrator;
    private HashSet<String> mMobileBarcodes = new HashSet<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.scanning_outscan_bkg);

        initViews();
        setActionBar();

        db = new DBHandler_Delivery(this);

        // Initalize barcode scanning integrator
        mIntegrator = new IntentIntegrator(this);
    }

    private void setActionBar() {
/*        ActionBar actionBar = getSupportActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
        actionBar.show();*/

        mToolbar.setLogo(R.drawable.tci_express_logo_main);
        mToolbar.setTitle("");
        setSupportActionBar(mToolbar);
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        String userName = Util.getStringPreferences(this,
                Util.PREFS_SESSION_BA_NAME, "");
        menu.add(userName).setShowAsAction(1);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void initViews() {
        mOptionTitle = findViewById(R.id.txt_menu_title);
        mToolbar = findViewById(R.id.toolbar_scan);
        mVehicleNo = findViewById(R.id.etxt_scan_vehicle_no);
        mCurrScannedSticker = findViewById(R.id.etxt_scan_curr_sticker_no);
        mAllScannedStickers = findViewById(R.id.etxt_scan_all_scanned_stickers);
        mLastSacan = findViewById(R.id.txt_scan_last_scanned_sticker);
        mTotalScan = findViewById(R.id.txt_scan_total_scanned_sticker);
        mScanStatus = findViewById(R.id.txt_scan_sticker_scan_status);
        mReset = findViewById(R.id.btn_outscan_reset);
        mSubmit = findViewById(R.id.btn_outscan_submit);
        mReport = findViewById(R.id.btn_outscan_report);
        mLocalDbReport = findViewById(R.id.btn_outscan_local_report);
        mVehicleOk = findViewById(R.id.btn_vehicle_ok);
        mUnscanStickerNo = findViewById(R.id.etxt_unscan_sticker_no);
        mUnscanSubmit = findViewById(R.id.btn_unscan_sticker_submit);
        mBarcodeScan = findViewById(R.id.btn_outscan_sticker_barcode);
        mCustReport = findViewById(R.id.btn_outscan_cust_report);

        llHideShowButtons = findViewById(R.id.ll_scan_btns);
        llHideShowStickerDetails = findViewById(R.id.ll_scanned_sticker_dtl);
        llUnscanHeading = findViewById(R.id.ll_unscan_heading);
        llUnscanSticker = findViewById(R.id.ll_unscan_sticker);

        mCustReport.setVisibility(View.GONE);
        llHideShowButtons.setVisibility(View.GONE);
        llHideShowStickerDetails.setVisibility(View.GONE);
        llUnscanHeading.setVisibility(View.GONE);
        llUnscanSticker.setVisibility(View.GONE);

        mBarcodeScan.setOnClickListener(this);
        mCustReport.setOnClickListener(this);
        mVehicleOk.setOnClickListener(this);
        mReset.setOnClickListener(this);
        mSubmit.setOnClickListener(this);
        mReport.setOnClickListener(this);
        mLocalDbReport.setOnClickListener(this);
        mUnscanSubmit.setOnClickListener(this);

        mCurrScannedSticker.addTextChangedListener(currentScannedSticker);

//        mVehicleNo.addTextChangedListener(vehicleNoListener);
//        mVehicleNo.setOnFocusChangeListener(vehicleFocusChangeListener);
        mScanStatus.setVisibility(View.GONE);
        mReset.setVisibility(View.GONE);

        mCurrScannedSticker.setOnTouchListener(touchListener);
        mUnscanStickerNo.setOnTouchListener(unscanTouchListener);
        mCurrScannedSticker.setOnEditorActionListener( onEditorActionListener);

        Intent intent = getIntent();
        String optionName = intent.getStringExtra("optionName");
        mOptionTitle.setText(optionName);
    }

    TextWatcher currentScannedSticker = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (startDate == null && s.toString().length() > 0) {
                startDate = new Date();
            }
        }

        @Override
        public void afterTextChanged(Editable s) {

        }
    };

    View.OnTouchListener touchListener = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View v, MotionEvent event) {
            v.onTouchEvent(event);
            InputMethodManager imm = (InputMethodManager) v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
            }

            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
            return true;
        }
    };

    View.OnTouchListener unscanTouchListener = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View v, MotionEvent event) {
            v.onTouchEvent(event);
            InputMethodManager imm = (InputMethodManager) v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
            }

            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
            return true;
        }
    };

    TextView.OnEditorActionListener onEditorActionListener = new TextView.OnEditorActionListener() {
        @Override
        public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
//            if ((event != null && (event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) || (actionId == EditorInfo.IME_ACTION_DONE)) {
//                Toast.makeText(StickerScanningActivity.this, "called!! ", Toast.LENGTH_SHORT).show();
//            }
            if (event != null && event.getAction() == KeyEvent.ACTION_DOWN) {
                String scanSticker = v.getText().toString();
                if (stopDate == null) {
                    stopDate = new Date();
                    long timeDiff = stopDate.getTime() - startDate.getTime();
                    Log.d(TAG, "onEditorAction: =========> TIMEDIFF: " + timeDiff);
                    if (timeDiff > 300) {
                        String msg = "Please use SCANNER";
//                        Util.showAlertMessage(StickerScanningActivity.this, "ALERT!", msg, 0);
                        startDate = null;
                        stopDate = null;
                    } else {
                        startDate = null;
                        stopDate = null;
                    }
                }
                checkScannedSticker(scanSticker);
//                Toast.makeText(StickerScanningActivity.this, "event called", Toast.LENGTH_SHORT).show();
            }
            v.setText("");
            v.requestFocus();
            return true;
        }
    };

    private void mobileScanSticker(String scanSticker) {
        checkScannedSticker(scanSticker);
    }

    private void checkScannedSticker(String currScannedSticker) {
        String vehicleNo = mVehicleNo.getText().toString();

        if (!currScannedSticker.isEmpty()) {
            mScanStatus.setVisibility(View.GONE);

            mCurrScannedSticker.setText("");

            long id = 0;
            // Sticker is of 10 Digits  and ( && ) contains Numerical value only

            /**
             *   NOTE:: For XMSI -> sticker length = 10; For XAMB -> sticker length = 8
             */
            if (currScannedSticker.length() == 8 && currScannedSticker.matches("[0-9]+")
                    || currScannedSticker.length() >= 8 && currScannedSticker.matches("[A-Za-z0-9]+")) {
                id = db.insertOutscanSticker(currScannedSticker, vehicleNo);
                mLastSacan.setText(currScannedSticker);
            } else {
                return;
            }
            mLastSacan.setText(currScannedSticker);

            if (id == -1) {
                mScanStatus.setVisibility(View.VISIBLE);
            }

//                String prevStickers = mAllScannedStickers.getText().toString();
//                StringBuilder builder = new StringBuilder(prevStickers).append(s.toString());
            StickerDetailsModel lastScannedSticker = db.getLastOutscanRow(vehicleNo);
            String lastSticker = lastScannedSticker.getStickerNo();

            if (id != -1) {
                String allStickers = mAllScannedStickers.getText().toString();
                StringBuilder builder = new StringBuilder(allStickers).append("\n").append(lastSticker);
                mAllScannedStickers.setText(builder);
            }

            int totalStickerOfVehicle = db.countOutscanSticker(vehicleNo, "");
            String totStickers = Integer.toString(totalStickerOfVehicle);
            mTotalScan.setText(totStickers);
        }
    }

/*    View.OnFocusChangeListener vehicleFocusChangeListener = new View.OnFocusChangeListener() {
        @Override
        public void onFocusChange(View v, boolean hasFocus) {
            String vehicleNo = mVehicleNo.getText().toString();
            if (!hasFocus) {
                if (!vehicleNo.isEmpty()) {
                    if (Util.isNetworkAvailable(StickerScanningActivity.this)) {
                        if (isVehicleNoValid(vehicleNo)) {
                            mVehicleNo.setEnabled(false);
                            mVehicleNo.setTextColor(getResources().getColor(R.color.grey));
                            isVehicleValid = true;
                        } else {
                            Toast.makeText(StickerScanningActivity.this, "Please enter valid Vehicle No.", Toast.LENGTH_SHORT).show();
                            mVehicleNo.requestFocus();
                            mVehicleNo.setText("");
                            mVehicleNo.setEnabled(true);
                            mVehicleNo.setTextColor(getResources().getColor(R.color.black));
                            mCurrScannedSticker.clearFocus();
                        }
                    } else {
                        String title = getResources().getString(R.string.title_internet_connection);
                        String msg = getResources().getString(R.string.check_internet_connection);
                        Util.showAlertMessage(StickerScanningActivity.this, title, msg, R.drawable.wirelessntwrk);
                    }
                } else {
                    Toast.makeText(StickerScanningActivity.this, "Please enter Vehicle No.", Toast.LENGTH_SHORT).show();
                    mVehicleNo.requestFocus();
                    mVehicleNo.setText("");
                    mVehicleNo.setEnabled(true);
                    mVehicleNo.setTextColor(getResources().getColor(R.color.black));
                    mCurrScannedSticker.clearFocus();
                }
            } else {
                mVehicleNo.setEnabled(true);
                mVehicleNo.setTextColor(getResources().getColor(R.color.black));
            }
        }
    };*/

    private void isVehicleNoValid(String lorryNo) {
        String imeiNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String baBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE, "");
        String userType = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "");
        String version = Util.APP_VERSION;

        OutscanB2hCheckLorryAsync async = new OutscanB2hCheckLorryAsync(this,
                new DelegateStringResponse() {
                    @Override
                    public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) {
                        // Not needed
                    }

                    @Override
                    public void apiResponse(String response) {
                        if (response != null) {
                            try {
                                JSONObject jObj = new JSONObject(response);
                                String flag = jObj.getString("FLAG");
                                if (flag.equalsIgnoreCase("VALID")) {
                                    mVehicleOk.setVisibility(View.GONE);
                                    mReset.setVisibility(View.VISIBLE);
                                    mVehicleNo.setEnabled(false);
                                    mVehicleNo.setTextColor(getResources().getColor(R.color.grey));

                                    llHideShowStickerDetails.setVisibility(View.VISIBLE);
                                    llUnscanHeading.setVisibility(View.VISIBLE);
                                    llHideShowButtons.setVisibility(View.VISIBLE);
                                    llUnscanSticker.setVisibility(View.VISIBLE);
                                    mCustReport.setVisibility(View.VISIBLE);
                                    mCurrScannedSticker.requestFocus();

                                    setAllScannedStickers();
                                } else {
                                    Toast.makeText(StickerScanningActivity.this, "Please enter valid Vehicle No.", Toast.LENGTH_SHORT).show();
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                                Toast.makeText(StickerScanningActivity.this, "Something went wrong (JSON)", Toast.LENGTH_SHORT).show();
                            } catch (Exception e) {
                                e.printStackTrace();
                                Toast.makeText(StickerScanningActivity.this, "Something went wrong", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            String msg = getResources().getString(R.string.alert_msg_server_error);
                            Toast.makeText(StickerScanningActivity.this, msg, Toast.LENGTH_SHORT).show();
                        }
                    }
                }, imeiNo, simNo, baBrn, baCode, userType, version, lorryNo);
        async.execute();
    }

    // Initialize already scanned stickers present in DB to sync
    private void setAllScannedStickers() {
        String vehicleNo = mVehicleNo.getText().toString();
        ArrayList<String> notSyncStickers = db.getAllOutscanStickers(vehicleNo);
        if (notSyncStickers != null && !notSyncStickers.isEmpty()) {
            mTotalScan.setText("" + notSyncStickers.size());
            mAllScannedStickers.setText(notSyncStickers.toString());
        }
    }

    /******** Textwatcher -> currentScanned *******/
/*    TextWatcher currentScannedSticker = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//            mCurrScannedSticker.setText("");
//            mScanStatus.setVisibility(View.GONE);
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            Log.d(TAG, "afterTextChanged: " + s.toString());

            String currScannedSticker = s.toString();
            String vehicleNo = mVehicleNo.getText().toString();

            if (!currScannedSticker.isEmpty()) {
                mScanStatus.setVisibility(View.GONE);

                long id = db.insertOutscanSticker(currScannedSticker, vehicleNo);
                if (id == -1) {
                    mScanStatus.setVisibility(View.VISIBLE);
                }

//                String prevStickers = mAllScannedStickers.getText().toString();
//                StringBuilder builder = new StringBuilder(prevStickers).append(s.toString());
                StickerDetailsModel lastScannedSticker = db.getLastOutscanRow(vehicleNo);
                String lastSticker = lastScannedSticker.getStickerNo();

                if (id != -1) {
                    String allStickers = mAllScannedStickers.getText().toString();
                    StringBuilder builder = new StringBuilder(allStickers).append("\n").append(lastSticker);
                    mAllScannedStickers.setText(builder);
                }

                mCurrScannedSticker.setText("");
                mLastSacan.setText(currScannedSticker);
                int totalStickerOfVehicle = db.countOutscanSticker(vehicleNo, "");
                String totStickers = Integer.toString(totalStickerOfVehicle);
                mTotalScan.setText(totStickers);
            }

            s.clear();
        }
    };*/

    /******** Textwatcher -> vehicleNo *******/
    TextWatcher vehicleNoListener = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {

        }

        @Override
        public void afterTextChanged(Editable s) {
            s.clear();
        }
    };

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_outscan_reset:
                onResetClick();
                break;

            case R.id.btn_outscan_submit:
                if (Util.isNetworkAvailable(this)) {
                    AlertDialog.Builder alert = new AlertDialog.Builder(this);
                    String resetMsg = "Are you sure that you want to Submit?";
                    alert.setMessage(resetMsg);
                    alert.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            onSubmitClick();
                        }
                    });
                    alert.setNegativeButton("No", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    alert.show();
                } else {
                    String title = getResources().getString(R.string.title_internet_connection);
                    String msg = getResources().getString(R.string.check_internet_connection);
                    Util.showAlertMessage(this, title, msg, R.drawable.wirelessntwrk);
                }
                break;

            case R.id.btn_outscan_report:
                onReportClick();
                break;

            case R.id.btn_outscan_local_report:
                onLocalReportClick();
                break;

            case R.id.btn_vehicle_ok:
                vehicleOkClick();
                break;

            case R.id.btn_unscan_sticker_submit:
                onUnscanSubmitClick();
                break;

            case R.id.btn_outscan_sticker_barcode:
                startScan();
                break;

            case R.id.btn_outscan_cust_report:
                showCustomerReport();
                break;
        }
    }

    private void showCustomerReport() {
        String vehicleNo = mVehicleNo.getText().toString();
        Intent intent = new Intent(this, CustomerStickerReportFormActivity.class);
        intent.putExtra("vehicleNo", vehicleNo);
        startActivity(intent);
    }

    /************ Stciker Scanning - START ***************/

    private void onBarcodeScanClick() {
//        Intent i = new Intent(this, CaptureActivity.class);
//        startActivityForResult(i, 1);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        if (resultCode == RESULT_OK) {
//            if (requestCode == 1) {
//                String stickerNo = data.getStringExtra("BarCode");
//                checkScannedSticker(stickerNo);
//            }
//        }
//        super.onActivityResult(requestCode, resultCode, data);

        IntentResult intentResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (intentResult.getContents() != null) {
            String barcode = intentResult.getContents();
//            if (barcode.length() == 10 && barcode.matches("[0-9]+")) {
                mMobileBarcodes.add(barcode);

                mobileScanSticker(barcode);
//                mCurrScannedSticker.setText(barcode);
                // TODO: 10/3/2018
//                dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK));
//            }
            Toast.makeText(this, barcode, Toast.LENGTH_SHORT).show();

            startScan();
        } else {
            super.onActivityResult(requestCode, resultCode, data);
//            Toast.makeText(this, "Done all scanning", Toast.LENGTH_SHORT).show();
        }
    }

    private void startScan() {
        mIntegrator.initiateScan();
    }

    /************ Stciker Scanning - END ***************/

    private void onUnscanSubmitClick() {
        final String stickerNo = mUnscanStickerNo.getText().toString();
        final String vehicleNo = mVehicleNo.getText().toString();

        if (stickerNo.length() != 10) {
            Toast.makeText(this, "Please enter valid sticker No.", Toast.LENGTH_SHORT).show();
            return;
        }

        final AlertDialog.Builder alert = new AlertDialog.Builder(this);
        String resetMsg = "Are you sure that you want to Unscan this sticker.";
        alert.setMessage(resetMsg);
        alert.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                int count = db.countUnscannedSticker(vehicleNo, stickerNo, "");
                if (count != 0) {
                    long unscanFlag = db.deleteOutscanSticker(vehicleNo, stickerNo, "");
                    if (unscanFlag != 0) {
                        Toast.makeText(StickerScanningActivity.this, "Sticker unscanned succesfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(StickerScanningActivity.this, "Unscan not done", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String msg = "Sticker No. you are trying to unscan does not exist!";
                    Util.showAlertMessage(StickerScanningActivity.this, "ALERT!", msg, 0).show();
                }
                mUnscanStickerNo.setText("");
                dialog.dismiss();
            }
        });
        alert.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        alert.show();
    }

    private void onLocalReportClick() {
        new OutscanB2hLocalReportAsync(this, "not_cust", new DelegateLocalDbResponse() {
            @Override
            public void onDbResponse(ArrayList<StickerLocalReportModel> localReportList) {
                if (!localReportList.isEmpty()) {
                    Intent intent = new Intent(StickerScanningActivity.this, StickerOutscanLocalReportActivity.class);
                    intent.putExtra("localDbReport", localReportList);
                    startActivity(intent);
                } else {
                    String msg = "No data exist in report";
                    Toast.makeText(StickerScanningActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }
        }).execute();
    }

    private void vehicleOkClick() {
        String vehicleNo = mVehicleNo.getText().toString();
        if (!vehicleNo.isEmpty()) {
            if (Util.isNetworkAvailable(StickerScanningActivity.this)) {
                // Hide Keyboard
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(mCurrScannedSticker.getWindowToken(), 0);
                }

                // TEMPORARY
//                llHideShowStickerDetails.setVisibility(View.VISIBLE);
//                llHideShowButtons.setVisibility(View.VISIBLE);
//                mCurrScannedSticker.requestFocus();

                // Vehicle valid - Aynsc response
                isVehicleNoValid(vehicleNo);
            } else {
                String title = getResources().getString(R.string.title_internet_connection);
                String msg = getResources().getString(R.string.check_internet_connection);
                Util.showAlertMessage(StickerScanningActivity.this, title, msg, R.drawable.wirelessntwrk);
            }
        } else {
            Toast.makeText(StickerScanningActivity.this, "Please enter Vehicle No.", Toast.LENGTH_SHORT).show();
        }
    }

    private void onResetClick() {
        AlertDialog.Builder alert = new AlertDialog.Builder(this);
        String resetMsg = getResources().getString(R.string.outscan_reset_ques);
        alert.setMessage(resetMsg);
        alert.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
//                mVehicleNo.setText("");
//                mVehicleNo.setEnabled(true);
//                mVehicleNo.requestFocus();
//                mCurrScannedSticker.clearFocus();
//                dialog.dismiss();

                mVehicleOk.setVisibility(View.VISIBLE);
                Intent intent = getIntent();
                finish();
                startActivity(intent);
                dialog.dismiss();
            }
        });
        alert.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        alert.show();
    }

    private void onSubmitClick() {
        String lorryNo = mVehicleNo.getText().toString();
        // REDUNDANT  check
        if (lorryNo.isEmpty()) {
            Toast.makeText(this, "Please enter valid vehicle number", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<String> outscanStickerLst = db.getAllOutscanStickers(lorryNo);
        if (outscanStickerLst.isEmpty()) {
            Toast.makeText(this, "Please scan valid stickers", Toast.LENGTH_SHORT).show();
            return;
        }
        // Create Stcikers json
        JSONArray stickers = outscanStickerJson(outscanStickerLst);

        String imeiNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String baBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE, "");
        String userType = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "");
        String version = Util.APP_VERSION;

        OutscanB2hSubmitAsync async = new OutscanB2hSubmitAsync(this, new DelegateStringResponse() {
            @Override
            public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) {
                // Not needed
            }

            @Override
            public void apiResponse(String response) {
                if (response != null) {
                    try {
                        JSONArray jArr = new JSONArray(response);
                        JSONObject jObj = jArr.getJSONObject(0);
                        String status = jObj.getString("status");
                        String message = jObj.getString("message");

                        //Log.d(TAG, "onCreate: ======> SUBMIT: " + db.getOutscanStickers().toString());

                        if (message != null) {
                            Util.showAlertMessage(StickerScanningActivity.this, "", message, 0);
//                            Toast.makeText(StickerScanningActivity.this, message, Toast.LENGTH_SHORT).show();
                        } else {
                            String msg = "'Null' Message from server";
                            Util.showAlertMessage(StickerScanningActivity.this, "", msg, 0);
//                            Toast.makeText(StickerScanningActivity.this, "'Null' Message from server", Toast.LENGTH_SHORT).show();
                        }
//                        if (status.equalsIgnoreCase("OK")) {
//                            parseApiResponse(response);
//                        } else {
//                            String msg = jObj.getString("message");
//                            Util.showAlertMessage(StickerScanningActivity.this,
//                                    "ALERT!", msg, 0);
//                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                } else {
                    String msg = getResources().getString(R.string.alert_msg_server_error);
                    Toast.makeText(StickerScanningActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }
        }, imeiNo, simNo, baBrn, baCode, userType, version, lorryNo, stickers);
        async.execute();
    }

    private JSONArray outscanStickerJson(ArrayList<String> outscanStickerLst) {
        JSONArray jArray = new JSONArray();
        for (String stickerNo : outscanStickerLst) {
            JSONObject jObj = new JSONObject();
            try {
                jObj.put("sticker_no", stickerNo);
                jArray.put(jObj);
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(this, "An error occured", Toast.LENGTH_SHORT).show();
            }
        }
        Log.d(TAG, "outscanStickerJson: ====> " + jArray.toString());


        // TEMPorary
//        JSONArray arr = new JSONArray();
//        try {
//            JSONObject jObj = new JSONObject();
//            jObj.put("sticker_no", "4680868883");
//            JSONObject jObj1 = new JSONObject();
//            jObj1.put("sticker_no", "4680868894");
//            JSONObject jObj2 = new JSONObject();
//            jObj2.put("sticker_no", "4680868905");
//            JSONObject jObj3 = new JSONObject();
//            jObj3.put("sticker_no", "468086856");
//            JSONObject jObj4 = new JSONObject();
//            jObj4.put("sticker_no", "4680868570");
//            arr.put(jObj);
//            arr.put(jObj1);
//            arr.put(jObj2);
//            arr.put(jObj3);
//            arr.put(jObj4);
//        } catch (JSONException e) {
//            e.printStackTrace();
//        }
//        return arr;

        return jArray;
    }

    private void parseApiResponse(String response) {
        try {
            JSONArray jArr = new JSONArray(response);
            outscanDtl = new ArrayList<>();
            for (int i = 0; i < jArr.length(); i++) {
                JSONObject jObj = jArr.getJSONObject(i);
                String dwbNo = jObj.getString("dwb_no");
                String totPkt = jObj.getString("tot_pkgs");
                String totWt = jObj.getString("tot_wgt");
                String scanPkt = jObj.getString("scan_pkt");
                String scanWt = jObj.getString("scan_wgt");
                String notScan = jObj.getString("not_scan");
                String notScanWt = jObj.getString("notscan_wgt");
                String message = jObj.getString("message");
                String status = jObj.getString("status");
                StickerSubmitModel submitModel = new StickerSubmitModel(dwbNo, totPkt, totWt,
                        scanPkt, scanWt, notScan, notScanWt, message, status);
                outscanDtl.add(submitModel);
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Something went wrong (JSON)", Toast.LENGTH_SHORT).show();
        }
    }

    private void onReportClick() {
        final String vehicleNo = mVehicleNo.getText().toString();
        String imeiNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String baBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE, "");
        String userType = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "");
        String version = Util.APP_VERSION;

        new OutscanB2hReportSummaryAsync(this, new DelegateStringResponse() {
            @Override
            public void apiResponse(String response) {
                // No need
            }

            @Override
            public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) {
                if (list != null && !list.isEmpty()) {
                    Intent intent = new Intent(StickerScanningActivity.this,
                            StickerOutscanReportSummaryActivity.class);
                    intent.putExtra("reportDetail", list);
                    intent.putExtra("vehicleNo", vehicleNo);
                    startActivity(intent);
                } else {
                    Toast.makeText(StickerScanningActivity.this, "Report data does not exist", Toast.LENGTH_SHORT).show();
                }
            }
        }, imeiNo, simNo, baBrn, baCode, userType, version, vehicleNo).execute();


//        if (outscanDtl != null) {
//            if (!outscanDtl.isEmpty()) {
//                Intent intent = new Intent(this, StickerOutscanReportActivity.class);
//                intent.putExtra("reportDetail", outscanDtl);
//                startActivity(intent);
//            } else {
//                Util.showAlertMessage(this, "ALERT!", "No details to show Report (EMPTY)", 0);
//            }
//        } else {
//            Util.showAlertMessage(this, "ALERT!", "No details to show Report", 0);
//        }
    }
}
