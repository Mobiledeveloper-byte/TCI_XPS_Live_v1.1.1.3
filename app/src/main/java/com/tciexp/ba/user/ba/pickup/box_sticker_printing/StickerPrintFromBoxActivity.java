package com.tciexp.ba.user.ba.pickup.box_sticker_printing;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.symbol.emdk.EMDKManager;
import com.symbol.emdk.EMDKResults;
import com.symbol.emdk.barcode.BarcodeManager;
import com.symbol.emdk.barcode.ScanDataCollection;
import com.symbol.emdk.barcode.Scanner;
import com.symbol.emdk.barcode.ScannerConfig;
import com.symbol.emdk.barcode.ScannerException;
import com.symbol.emdk.barcode.ScannerInfo;
import com.symbol.emdk.barcode.ScannerResults;
import com.symbol.emdk.barcode.StatusData;
import com.tciexp.ba.R;
import com.tciexp.ba.commons.App;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.user.ba.pickup.CalculateFreightPickup;
import com.tciexp.ba.user.ba.pickup.box_sticker_printing.model.CustomerModel;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateArrayListResponse;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

public class StickerPrintFromBoxActivity extends AppCompatActivity implements View.OnClickListener,
        PrintBoxScanStickerFragment.PrinterConnection,
        EMDKManager.EMDKListener, Scanner.DataListener, Scanner.StatusListener,
        BarcodeManager.ScannerConnectionListener, CompoundButton.OnCheckedChangeListener {

    private static final String TAG = "StickerPrintBoxActivity";
    private Spinner customers;
    private TextView mLastSacan, mTotalScan, mScanStatus, mTitle, textViewStatus, mSelectCust;
    private EditText mAllScannedStickers, mCurrScannedSticker,dwb_edt;
    private ImageButton mReset;
    private Button bBarcodeScan, bPrint, bConnectPrinter,pendingBtn,printBtn;
    private ProgressDialog pd;
    private DBHandler_Delivery dbHandler;
    PrintBoxScanStickerFragment frag;
    private ArrayList<? extends Serializable> mCustomerList;
    private ProgressDialog printAllPd;
    private LinearLayout llOnCustSelect;
    private HashSet<String> scannedInCurrSession = new HashSet<>();
    // Printer flag - Z = ZEBRA, T = TSC
    private String mReprintFlag = "", mLogoFlag = "L", mPrinterFlag = "Z";

    // TODO: 3/6/2019
    private RadioGroup mPrintType, mPrintOrReprintType, mLogoType, mPrinterType;

    // Barcode Scann

    private IntentIntegrator mIntegrator;
    private HashSet<String> mMobileBarcodes = new HashSet<>();
    private BoxScanDAO dao;

    // ZEBRA scanning variables

    private EMDKManager emdkManager = null;
    private BarcodeManager barcodeManager = null;
    private Scanner scanner = null;

//    private CheckBox checkBoxEAN8 = null;
//    private CheckBox checkBoxEAN13 = null;
//    private CheckBox checkBoxCode39 = null;
//    private CheckBox checkBoxCode128 = null;

    private Spinner spinnerScannerDevices = null;

    private List<ScannerInfo> deviceList = null;

    private int scannerIndex = 0; // Keep the selected scanner
    private int defaultIndex = 0; // Keep the default scanner
    private int dataLength = 0;
    private String statusString = "";

    private boolean bSoftTriggerSelected = false;
    private boolean bDecoderSettingsChanged = false;
    private boolean bExtScannerDisconnected = false;
    private final Object lock = new Object();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.box_sticker_print_activity);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);

        initViews();
        setCustomActionBar();

        pendingBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(StickerPrintFromBoxActivity.this, CalculateFreightPickup.class);
                startActivity(intent);
            }
        });

        printBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                submitDwbToPrint();
            }
        });

        // Initalize barcode scanning integrator
        mIntegrator = new IntentIntegrator(this);

        // Initialize db
        dbHandler = new DBHandler_Delivery(this);
        dao = BoxScanDAO.getInstance(dbHandler);

        bindCustListInSpinner();

        // Register for printer state
        registerRcvrForPrinterStateChange();
        setAllScannedStickers();

        zebraInit();
    }

    private void zebraInit() {
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_NOSENSOR);
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);

        deviceList = new ArrayList<ScannerInfo>();
        EMDKResults results = EMDKManager.getEMDKManager(getApplicationContext(), this);
        if (results.statusCode != EMDKResults.STATUS_CODE.SUCCESS) {
            updateStatus("EMDKManager object request failed!");
        }
        // Scanner is initialised in onOpened() once EMDK is ready
    }

    private void initViews() {
        mCurrScannedSticker = findViewById(R.id.etxt_scan_curr_sticker_no);
        mAllScannedStickers = findViewById(R.id.etxt_scan_all_scanned_stickers);
        mLastSacan = findViewById(R.id.txt_scan_last_scanned_sticker);
        mTotalScan = findViewById(R.id.txt_scan_total_scanned_sticker);
        mScanStatus = findViewById(R.id.txt_scan_sticker_scan_status);
        bBarcodeScan = findViewById(R.id.btn_outscan_sticker_barcode);
        customers = findViewById(R.id.spn_customer_name);
        mTitle = findViewById(R.id.txt_box_sticker_menu_title);
        bPrint = findViewById(R.id.btn_print_sticker);
        textViewStatus = findViewById(R.id.txt_print_box_status);
        spinnerScannerDevices = findViewById(R.id.spinnerScannerDevices);
        mSelectCust = findViewById(R.id.txt_print_select_customer);
        llOnCustSelect = findViewById(R.id.ll_show_hide_upon_cust_select);
        mReset = findViewById(R.id.ibtn_reset_btn_titlebar);
        mPrintType = findViewById(R.id.rgr_box_print_single_multiple);
        mPrinterType = findViewById(R.id.rgr_box_printer_type);
        mLogoType = findViewById(R.id.rgr_box_vendor_logo);
        mPrintOrReprintType = findViewById(R.id.rgr_box_print_reprint_scanned_box);
        bConnectPrinter = findViewById(R.id.btn_box_printer_connectivity);
        pendingBtn = findViewById(R.id.btnPending);
        dwb_edt = findViewById(R.id.dwb_edt);
        printBtn = findViewById(R.id.print_Scan);

//        mScanStatus.setVisibility(View.GONE);
        mSelectCust.setVisibility(View.GONE);
        llOnCustSelect.setVisibility(View.GONE);
        bPrint.setVisibility(View.GONE);

        addSpinnerScannerDevicesListener();

        bBarcodeScan.setOnClickListener(this);
        bConnectPrinter.setOnClickListener(this);
        bPrint.setOnClickListener(this);
        mReset.setOnClickListener(this);

//        initCustomerSpinner();
        setExtras();

        customers.setOnItemSelectedListener(itemSelectedListener);
        mPrintType.setOnCheckedChangeListener(checkedChangeListener);
        mLogoType.setOnCheckedChangeListener(logoTypeListener);
        mPrinterType.setOnCheckedChangeListener(printerTypeListener);
        mPrintOrReprintType.setOnCheckedChangeListener(printResprintBoxListener);
    }

    RadioGroup.OnCheckedChangeListener logoTypeListener = (group, checkedId) -> {
        switch (checkedId) {
            case R.id.rbtn_box_with_logo_border:
                mLogoFlag = "L";
                break;
            case R.id.rbtn_box_without_logo_border:
                mLogoFlag = "W";
                break;
        }
    };

    RadioGroup.OnCheckedChangeListener printerTypeListener = (group, checkedId) -> {
        switch (checkedId) {
            case R.id.rbtn_box_tsc_printer:
                mPrinterFlag = "T";
                break;
            case R.id.rbtn_box_zebra_printer:
                mPrinterFlag = "Z";
                break;
        }
    };

    RadioGroup.OnCheckedChangeListener checkedChangeListener = new RadioGroup.OnCheckedChangeListener() {
        @Override
        public void onCheckedChanged(RadioGroup group, int checkedId) {
            switch (checkedId) {
                case R.id.rbtn_box_single_print:
//                    onSinglePrintCheck();
                    bPrint.setVisibility(View.GONE);
                    break;
                case R.id.rbtn_box_multiple_print:
//                    onMultiplePrintCheck();
                    bPrint.setVisibility(View.VISIBLE);
                    break;
            }
        }
    };

    RadioGroup.OnCheckedChangeListener printResprintBoxListener = new RadioGroup.OnCheckedChangeListener() {
        @Override
        public void onCheckedChanged(RadioGroup group, int checkedId) {
            switch (checkedId) {
                case R.id.rbtn_box_print:
                    mReprintFlag = "";
                    break;
                case R.id.rbtn_box_reprint:
                    mReprintFlag = "Y";
                    break;
            }
        }
    };

    AdapterView.OnItemSelectedListener itemSelectedListener = new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            String selectedCustomer = parent.getAdapter().getItem(position).toString();
            if (selectedCustomer.equals("-- SELECT CUSTOMER --")) {
                llOnCustSelect.setVisibility(View.GONE);
            } else {
                // First check if USER already connected to printer
                if (((App) getApplication()).isPrinterConnected()) {
                    llOnCustSelect.setVisibility(View.VISIBLE);
                    setAllCustWiseScannedStickers();
                } else {
                    customers.setSelection(0);
                    Toast.makeText(StickerPrintFromBoxActivity.this, "Please connect to Printer", Toast.LENGTH_SHORT).show();
                }
            }
        }

        @Override
        public void onNothingSelected(AdapterView<?> parent) {

        }
    };

    private void setExtras() {
        Intent intent = getIntent();
        String title = intent.getStringExtra("title");
        mTitle.setText(title);
    }

    private void initCustomerSpinner() {
        ArrayList<String> customerList = new ArrayList<>();
        customerList.add("-- SELECT CUSTOMER --");
        customerList.add("Navdeep Singh");
        customerList.add("Ullas PAnt");
        customers.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, customerList));
    }

    private void setCustomActionBar() {
        ActionBar actionBar = getSupportActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main_resize);

        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color
                .parseColor("#FFFFFF")));
        actionBar.show();
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        String userName = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_NAME, "");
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

    @Override
    public void onClick(View v) {
        if (v == bBarcodeScan) {
            if (isSelectCustomer()) {
                startScan();
            }
        } else if (v == bPrint) {
            // Get Sticker List from Database
            printCheck();
//            scannedBoxJson();
        } else if (v == mReset) {
            resetPrinterAndScan();
        } else if (v == bConnectPrinter) {
            startStickerFragment();
        }
    }


    private void resetPrinterAndScan() {
        AlertDialog alertDialog = new AlertDialog.Builder(this).create();
        alertDialog.setTitle("Want to Reset?");
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setMessage("Please RE-START printer also");
        alertDialog.setButton(DialogInterface.BUTTON_NEGATIVE, "NO", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        alertDialog.setButton(DialogInterface.BUTTON_POSITIVE, "YES", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Release all the resources
                if (emdkManager != null) {
                    emdkManager.release();
                    emdkManager = null;
                }

//                ((App) getApplication()).setPrinterConnected(false);

                resetActivity();
            }
        });
        alertDialog.show();
    }

    private void resetActivity() {
//                finish();
//                Intent intent = new Intent(StickerPrintFromBoxActivity.this, StickerPrintFromBoxActivity.class);
//                startActivity(intent);

        Intent intent = getIntent();
        finish();
        startActivity(intent);
    }

    private void printCheck() {
        String custName = customers.getSelectedItem().toString();
        if (!isSelectCustomer()) {
            Toast.makeText(this, "Please select a valid customer", Toast.LENGTH_SHORT).show();
            return;
        }
        printAllStickers();
    }

    private void printAllStickers() {
        printAllPd = new ProgressDialog(this);
        printAllPd.setCancelable(false);
        printAllPd.setMessage("Printing All Stickers..");
        printAllPd.setCanceledOnTouchOutside(false);
        printAllPd.show();
//                printAllStickers.setEnabled(false);
//                printAllStickers.setBackgroundColor(getResources().getColor(R.color.btn_disabled));

        printAllStickersOneByOne();

        printAllPd.dismiss();
    }

    private void printAllStickersOneByOne() {
        // Wait before printing, because of Connection status update in BroadcastReceiver
//        waitForConnectionStatusBeforePrinting();

        String custName = customers.getSelectedItem().toString();
//        final ArrayList<String> unsyncStickers = dao.getCustWiseBoxScannedStickers(custName);

        final HashSet unsyncStickers = scannedInCurrSession;

        if (unsyncStickers.isEmpty()) {
            Toast.makeText(this, "No sticker found to print", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!((App) this.getApplication()).isPrinterConnected()) {
            // This is for Printer connection
            startStickerFragment();
        } else {
            // Show Progress
            final ProgressDialog pd = Util.showProgressDialog(this);
            // You are READY to PRINT.....WOOHOOO

            // Get only first sticker details..all other stickers share common DWB details
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!((App) getApplication()).isPrinterConnected()) {
                        startStickerFragment();
                    } else {

                        // INVOKE webservice and Print

                        submitStickersToPrint(unsyncStickers);
                    }
                    // Dismiss Progress
                    Util.dismissProgressDialog(pd);
                }
            }, 5000);
        }
    }

    private void submitStickersToPrint(HashSet<String> unsyncStickers) {
        JSONArray stickerJson = scannedBoxJson(unsyncStickers);

        String imei = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String bkgBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE, "");

        // Deduct 1, because first option is -- SELECT CUSTOMERS --
        int custPos = customers.getSelectedItemPosition() - 1;
        CustomerModel model = (CustomerModel) mCustomerList.get(custPos);

        new PrintBoxScanStickerFragment.StickerPrintBoxAsync(imei, simNo, bkgBrn, baCode, model.getCustCode(),
                stickerJson.toString(), mReprintFlag, mLogoFlag, this)
                .execute();
    }

    private void submitDwbToPrint() {
        String imei = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String bkgBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE, "");


        new PrintBoxScanStickerFragment.StickerPrintBoxAsyncForCustomer(imei,simNo,bkgBrn,baCode,dwb_edt.getText().toString(),
                this).execute();
    }

    private void startStickerFragment() {
        pd = new ProgressDialog(this);
        pd.setCancelable(false);
        pd.setMessage("Connecting Printer..");
        pd.show();
        pd.setCanceledOnTouchOutside(false);

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (pd != null && pd.isShowing()) {
                    pd.dismiss();
                    Toast.makeText(StickerPrintFromBoxActivity.this, "RESET printing", Toast.LENGTH_SHORT).show();
                }
            }
        }, 20000);

        FragmentManager mgr = getSupportFragmentManager();         //getSupport();
        FragmentTransaction ft = mgr.beginTransaction();
        frag = (PrintBoxScanStickerFragment) mgr.findFragmentByTag("stickerFrag");
        frag = null;
        frag = new PrintBoxScanStickerFragment();
        ft.add(frag, "stickerFrag");
        ft.commit();
    }

    // Start Barcode Scanning
    private void startScan() {
        mIntegrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (IntentIntegrator.REQUEST_CODE == requestCode) {
            IntentResult intentResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
            if (intentResult != null) {
                if (intentResult.getContents() != null) {
                    String barcode = intentResult.getContents();
//            if (barcode.length() == 10 && barcode.matches("[0-9]+")) {
                    mMobileBarcodes.add(barcode);
                    mobileScanSticker(barcode);
                    Toast.makeText(this, barcode, Toast.LENGTH_SHORT).show();

//                    startScan();
                }
            } else {
                Toast.makeText(this, "Intent result null", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void mobileScanSticker(String scanSticker) {
        checkScannedSticker(scanSticker);
    }

    private void checkScannedSticker(String currScannedSticker) {
        String custName = customers.getSelectedItem().toString();

        if (!currScannedSticker.isEmpty()) {
//            mScanStatus.setVisibility(View.GONE);

            mCurrScannedSticker.setText("");

            long id = 0;
            // Sticker is of 10 Digits  and ( && ) contains Numerical value only
            if (currScannedSticker.length() == 10 && currScannedSticker.matches("[0-9]+")
                    || currScannedSticker.length() > 10 && currScannedSticker.matches("[A-Za-z0-9]+")) {
                id = dao.insertBoxScannedSticker(currScannedSticker, custName);
                mLastSacan.setText(currScannedSticker);
            } else {
                return;
            }
            mLastSacan.setText(currScannedSticker);

/*            if (id == -1) {
                mScanStatus.setVisibility(View.VISIBLE);
            }*/
//                String prevStickers = mAllScannedStickers.getText().toString();
//                StringBuilder builder = new StringBuilder(prevStickers).append(s.toString());

/*            StickerModel lastScannedSticker = dao.getLastBoxScannedRow(custName);
            String lastSticker = lastScannedSticker.getStickerNo();

            if (id != -1) {
                String allStickers = mAllScannedStickers.getText().toString();
                StringBuilder builder = new StringBuilder(allStickers).append("\n").append(lastSticker);
                mAllScannedStickers.setText(builder);
            }

            int totalStickerOfVehicle = dao.countBoxScanSticker(custName, "");
            String totStickers = Integer.toString(totalStickerOfVehicle);
            mTotalScan.setText(totStickers);*/

            // Note: Above is commented for data inconsistency

            setAllCustWiseScannedStickers();
        }
    }

    private JSONArray scannedBoxJson(HashSet<String> boxScannedStickerLst) {
        JSONArray jArray = new JSONArray();
        for (String stickerNo : boxScannedStickerLst) {
            JSONObject jObj = new JSONObject();
            try {
                jObj.put("box_no", stickerNo);
                jArray.put(jObj);
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(this, "An error occured", Toast.LENGTH_SHORT).show();
            }
        }
        Log.d(TAG, "scannedBoxJson: ====> " + jArray.toString());
        return jArray;
    }

    private void bindCustListInSpinner() {
        String imei = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String bkgBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE, "");

        new GetAllCustomerScanBoxAsync(imei, simNo, bkgBrn,
                baCode, StickerPrintFromBoxActivity.this, new DelegateArrayListResponse() {
            @Override
            public void onApiResult(ArrayList<? extends Serializable> custList) {
                mCustomerList = custList;
                ArrayList<String> customersName = new ArrayList<>();
                customersName.add("-- SELECT CUSTOMER --");

                for (int i = 0; i < custList.size(); i++) {
                    CustomerModel model = (CustomerModel) custList.get(i);
                    customersName.add(model.getCustName());
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<String>(StickerPrintFromBoxActivity.this,
                        android.R.layout.simple_spinner_dropdown_item, customersName);
                customers.setAdapter(adapter);
            }
        }).execute();
    }


    /**
     * ******** START ********* Printer Connectivity, to look for Printer state change
     */
    public void registerRcvrForPrinterStateChange() {
        // Broadcast for device discovered
        IntentFilter filter = new IntentFilter();
        filter.addAction(BluetoothDevice.ACTION_FOUND);
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        filter.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);
        filter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
        this.registerReceiver(mReceiver, filter);
    }

    /**
     * Broadcast receiver that listens for discovered devices and changes the title when discovery is finished.
     */
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();

            if (BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(action)) {
                // Added on :: TODO: 9/11/2018
                ((App) getApplication()).setPrinterConnected(false);
            } else if (BluetoothDevice.ACTION_ACL_CONNECTED.equals(action)) {
                // Added on ::  TODO: 9/11/2018
                ((App) getApplication()).setPrinterConnected(true);
            }
        }
    };

    /**
     * ********************* END - connectivity ******************************
     */

    // Printer CONNECTED or NOT
    @Override
    public void isPrinterConnectedSuccessfully(boolean isConnected) {
        if (this.isFinishing()) {
            pd = null;
            return;
        }
        if (pd != null) pd.dismiss();

        if (isConnected) {
            // Set is Printer connected - true
            ((App) this.getApplication()).setPrinterConnected(true);
        } else {
            ((App) this.getApplication()).setPrinterConnected(false);
        }
    }

    // Initialize already scanned stickers present in DB to sync
    private void setAllCustWiseScannedStickers() {
        String custName = customers.getSelectedItem().toString();
        if (!isSelectCustomer()) {
            Toast.makeText(this, "Please select a valid customer", Toast.LENGTH_SHORT).show();
            return;
        }

        // Getting scanned boxes from Current session

        mTotalScan.setText("" + scannedInCurrSession.size());
        if (scannedInCurrSession.size() > 0)
            Log.d(TAG, "setAllCustWiseScannedStickers: ==========>" + scannedInCurrSession.toString());
        mAllScannedStickers.setText(scannedInCurrSession.toString());
    }

    private void setAllScannedStickers() {

        // Getting Scanned boxes from DB
        // Getting scanned boxes from Current session

        mTotalScan.setText("" + scannedInCurrSession.size());
        if (scannedInCurrSession.size() > 0)
            mAllScannedStickers.setText(scannedInCurrSession.toString());
    }

    private boolean isSelectCustomer() {
        String custName = customers.getSelectedItem().toString();
        if (custName.equals("-- SELECT CUSTOMER --")) {
            Toast.makeText(this, "Please select a valid customer", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    /**
     * ZEBRA STICKER SCANNING
     */


    @Override
    public void onOpened(EMDKManager emdkManager) {
        updateStatus("EMDK open success!");
        this.emdkManager = emdkManager;
        // Acquire the barcode manager resources
        initBarcodeManager();
        // Enumerate scanner devices
        enumerateScannerDevices();
        // Set default scanner
        spinnerScannerDevices.setSelection(defaultIndex);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The application is in foreground
        if (emdkManager != null) {
            // Acquire the barcode manager resources
            initBarcodeManager();
            // Enumerate scanner devices
            enumerateScannerDevices();
            // Set selected scanner
            spinnerScannerDevices.setSelection(scannerIndex);
            // Initialize scanner
            initScanner();
        }
    }

/*    private void manualResumeForStart() {
        if (emdkManager != null) {
            // Acquire the barcode manager resources
            initBarcodeManager();
            // Enumerate scanner devices
            enumerateScannerDevices();
            // Set selected scanner
            spinnerScannerDevices.setSelection(scannerIndex);
            // Initialize scanner
            initScanner();
        }
    }*/

    @Override
    protected void onPause() {
        super.onPause();
        // The application is in background
        // Release the barcode manager resources
        deInitScanner();
        deInitBarcodeManager();
    }

    @Override
    public void onClosed() {
        // Release all the resources
        if (emdkManager != null) {
            emdkManager.release();
            emdkManager = null;
        }
        updateStatus("EMDK closed unexpectedly! Please close and restart the application.");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Release all the resources
        if (emdkManager != null) {
            emdkManager.release();
            emdkManager = null;
        }

        // Unregister broadcast listeners
        this.unregisterReceiver(mReceiver);
        releaseResource();
    }

    private void releaseResource() {
        scannedInCurrSession = null;
        mMobileBarcodes = null;
    }

    @Override
    public void onData(ScanDataCollection scanDataCollection) {
        if (!isSelectCustomer()) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(StickerPrintFromBoxActivity.this, "Please select customer", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Check if single Box print or Multiple Box Print
            int checkedId = mPrintType.getCheckedRadioButtonId();
            if (checkedId == R.id.rbtn_box_single_print) {
                onSinglePrintCheck(scanDataCollection);
            } else if (checkedId == R.id.rbtn_box_multiple_print) {
                onMultiplePrintCheck(scanDataCollection);
            }
        }
    }

    private void onSinglePrintCheck(ScanDataCollection scanDataCollection) {
        if ((scanDataCollection != null) && (scanDataCollection.getResult() == ScannerResults.SUCCESS)) {
            ArrayList<ScanDataCollection.ScanData> scanData = scanDataCollection.getScanData();
            for (ScanDataCollection.ScanData data : scanData) {
                final String scannedBarcode = data.getData();
                if (!scannedBarcode.isEmpty()) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            mLastSacan.setText(scannedBarcode);
                            mMobileBarcodes.add(scannedBarcode);
                        }
                    });
//                    checkZebraScannedBoxes(scannedBarcode);
                    showProgress(scannedBarcode);

                    boxScannedInCurrentSession(scannedBarcode);
                } else {
                    Toast.makeText(this, "Please re-scan barcode", Toast.LENGTH_SHORT).show();
                }
//                updateData("<font color='gray'>" + data.getLabelType() + "</font> : " + data.getData());
            }
        }
    }

    private void showProgress(final String scannedBarcode) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                ProgressDialog pd = new ProgressDialog(StickerPrintFromBoxActivity.this);
                pd.setCancelable(false);
                pd.setMessage("Printing All Stickers..");
                pd.setCanceledOnTouchOutside(false);
                pd.show();

                checkCurrStickerToPrint(scannedBarcode);

                pd.dismiss();
            }
        });
    }

    private void checkCurrStickerToPrint(final String scannedBarcode) {
        if (!((App) this.getApplication()).isPrinterConnected()) {
            // This is for Printer connection
            startStickerFragment();
        } else {
            // Show Progress
            final ProgressDialog pd = Util.showProgressDialog(this);
            // You are READY to PRINT.....WOOHOOO

            // Get only first sticker details..all other stickers share common DWB details
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!((App) getApplication()).isPrinterConnected()) {
                        startStickerFragment();
                    } else {

                        // INVOKE webservice and Print
                        HashSet<String> barcodeLst = new HashSet<>();
                        barcodeLst.add(scannedBarcode);
                        submitStickersToPrint(barcodeLst);
                    }
                    // Dismiss Progress
                    Util.dismissProgressDialog(pd);
                }
            }, 5000);
        }
    }

    private void onMultiplePrintCheck(ScanDataCollection scanDataCollection) {
        if ((scanDataCollection != null) && (scanDataCollection.getResult() == ScannerResults.SUCCESS)) {
            ArrayList<ScanDataCollection.ScanData> scanData = scanDataCollection.getScanData();
            for (ScanDataCollection.ScanData data : scanData) {
                final String scannedBarcode = data.getData();
                if (!scannedBarcode.isEmpty()) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            mLastSacan.setText(scannedBarcode);
                            mMobileBarcodes.add(scannedBarcode);
                        }
                    });
                    checkZebraScannedBoxes(scannedBarcode);

                    boxScannedInCurrentSession(scannedBarcode);
                } else {
                    Toast.makeText(this, "Please re-scan barcode", Toast.LENGTH_SHORT).show();
                }
//                updateData("<font color='gray'>" + data.getLabelType() + "</font> : " + data.getData());
            }
        }
    }

    private void boxScannedInCurrentSession(String boxScanned) {
        final boolean isAlreadyScanned = scannedInCurrSession.add(boxScanned);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (isAlreadyScanned) {
                    mScanStatus.setVisibility(View.GONE);
                } else {
                    mScanStatus.setVisibility(View.VISIBLE);
                }
                mTotalScan.setText("" + scannedInCurrSession.size());
                if (scannedInCurrSession.size() > 0)
                    mAllScannedStickers.setText(scannedInCurrSession.toString());
            }
        });
    }

    private void checkZebraScannedBoxes(final String currScannedSticker) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                String custName = customers.getSelectedItem().toString();

                if (custName.isEmpty()) {
                    Toast.makeText(StickerPrintFromBoxActivity.this, "Please select customer", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!currScannedSticker.isEmpty()) {
//                    mScanStatus.setVisibility(View.GONE);
                    mCurrScannedSticker.setText("");
                    long id = 0;
                    // Sticker is of 10 Digits  and ( && ) contains Numerical value only
                    if (currScannedSticker.length() == 10 && currScannedSticker.matches("[0-9]+")
                            || currScannedSticker.length() > 10 && currScannedSticker.matches("[A-Za-z0-9]+")) {
                        id = dao.insertBoxScannedSticker(currScannedSticker, custName);
                        mLastSacan.setText(currScannedSticker);
                    } else {
                        return;
                    }
                    mLastSacan.setText(currScannedSticker);

/*                    if (id == -1) {
                        mScanStatus.setVisibility(View.VISIBLE);
                    }*/
                    setAllCustWiseScannedStickers();
                }
            }
        });
    }

    @Override
    public void onStatus(StatusData statusData) {
        StatusData.ScannerStates state = statusData.getState();
        switch (state) {
            case IDLE:
                statusString = statusData.getFriendlyName() + " is enabled and idle...";
                updateStatus(statusString);
                // set trigger type
                if (bSoftTriggerSelected) {
                    scanner.triggerType = Scanner.TriggerType.SOFT_ONCE;
                    bSoftTriggerSelected = false;
                } else {
                    scanner.triggerType = Scanner.TriggerType.HARD;
                }
                // set decoders
                if (bDecoderSettingsChanged) {
                    setDecoders();
                    bDecoderSettingsChanged = false;
                }
                // submit read
                if (!scanner.isReadPending() && !bExtScannerDisconnected) {
                    try {
                        scanner.read();
                    } catch (ScannerException e) {
                        updateStatus(e.getMessage());
                    }
                }
                break;
            case WAITING:
                statusString = "Scanner is waiting for trigger press...";
                updateStatus(statusString);
                break;
            case SCANNING:
                statusString = "Scanning...";
                updateStatus(statusString);
                break;
            case DISABLED:
                statusString = statusData.getFriendlyName() + " is disabled.";
                updateStatus(statusString);
                break;
            case ERROR:
                statusString = "An error has occurred.";
                updateStatus(statusString);
                break;
            default:
                break;
        }
    }

    @Override
    public void onConnectionChange(ScannerInfo scannerInfo, BarcodeManager.ConnectionState connectionState) {
        String status;
        String scannerName = "";
        String statusExtScanner = connectionState.toString();
        String scannerNameExtScanner = scannerInfo.getFriendlyName();
        if (deviceList.size() != 0) {
            scannerName = deviceList.get(scannerIndex).getFriendlyName();
        }
        if (scannerName.equalsIgnoreCase(scannerNameExtScanner)) {
            switch (connectionState) {
                case CONNECTED:
                    bSoftTriggerSelected = false;
                    synchronized (lock) {
                        initScanner();
                        bExtScannerDisconnected = false;
                    }
                    break;
                case DISCONNECTED:
                    bExtScannerDisconnected = true;
                    synchronized (lock) {
                        deInitScanner();
                    }
                    break;
            }
            status = scannerNameExtScanner + ":" + statusExtScanner;
            updateStatus(status);
        } else {
            bExtScannerDisconnected = false;
            status = statusString + " " + scannerNameExtScanner + ":" + statusExtScanner;
            updateStatus(status);
        }
    }

    private void initScanner() {
        if (scanner == null) {
            if ((deviceList != null) && (deviceList.size() != 0)) {
                if (barcodeManager != null)
                    scanner = barcodeManager.getDevice(deviceList.get(defaultIndex));
            } else {
                updateStatus("Failed to get the specified scanner device! Please close and restart the application.");
                return;
            }
            if (scanner != null) {
                scanner.addDataListener(this);
                scanner.addStatusListener(this);
                try {
                    scanner.enable();
                } catch (ScannerException e) {
                    updateStatus(e.getMessage());
                    deInitScanner();
                }
            } else {
                updateStatus("Failed to initialize the scanner device.");
            }
        }
    }

    private void deInitScanner() {
        if (scanner != null) {
            try {
                scanner.disable();
                scanner.release();
            } catch (Exception e) {
                updateStatus(e.getMessage());
            }
            scanner = null;
        }
    }

    private void initBarcodeManager() {
        barcodeManager = (BarcodeManager) emdkManager.getInstance(EMDKManager.FEATURE_TYPE.BARCODE);
        // Add connection listener
        if (barcodeManager != null) {
            barcodeManager.addConnectionListener(this);
        }
    }

    private void deInitBarcodeManager() {
        if (emdkManager != null) {
            emdkManager.release(EMDKManager.FEATURE_TYPE.BARCODE);
        }
    }

    private void initScanning() {
        scannerIndex = defaultIndex;
        bSoftTriggerSelected = false;
        bExtScannerDisconnected = false;
        deInitScanner();
        initScanner();
    }

    private void addSpinnerScannerDevicesListener() {
        spinnerScannerDevices.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View arg1, int position, long arg3) {
                if ((scannerIndex != position) || (scanner == null)) {
                    scannerIndex = position;
                    bSoftTriggerSelected = false;
                    bExtScannerDisconnected = false;
                    deInitScanner();
                    initScanner();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        });
    }

    private void enumerateScannerDevices() {
        if (barcodeManager != null) {
            List<String> friendlyNameList = new ArrayList<String>();
            int spinnerIndex = 0;
            deviceList = barcodeManager.getSupportedDevicesInfo();
            if ((deviceList != null) && (deviceList.size() != 0)) {
                Iterator<ScannerInfo> it = deviceList.iterator();
                while (it.hasNext()) {
                    ScannerInfo scnInfo = it.next();
                    friendlyNameList.add(scnInfo.getFriendlyName());
                    if (scnInfo.isDefaultScanner()) {
                        defaultIndex = spinnerIndex;
                    }
                    ++spinnerIndex;
                }
            } else {
                updateStatus("Failed to get the list of supported scanner devices! Please close and restart the application.");
            }
            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<String>(StickerPrintFromBoxActivity.this,
                    android.R.layout.simple_spinner_item, friendlyNameList);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerScannerDevices.setAdapter(spinnerAdapter);
        }
    }

    private void setDecoders() {
        if (scanner != null) {
            try {
                ScannerConfig config = scanner.getConfig();
                config.decoderParams.code128.enabled = true;
                // Set EAN8
//                config.decoderParams.ean8.enabled = checkBoxEAN8.isChecked();
                // Set EAN13
//                config.decoderParams.ean13.enabled = checkBoxEAN13.isChecked();
                // Set Code39
//                config.decoderParams.code39.enabled= checkBoxCode39.isChecked();
                //Set Code128
//                config.decoderParams.code128.enabled = checkBoxCode128.isChecked();
                scanner.setConfig(config);
            } catch (ScannerException e) {
                updateStatus(e.getMessage());
            }
        }
    }

    public void softScan(View view) {
        bSoftTriggerSelected = true;
        cancelRead();
    }

    private void cancelRead() {
        if (scanner != null) {
            if (scanner.isReadPending()) {
                try {
                    scanner.cancelRead();
                } catch (ScannerException e) {
                    updateStatus(e.getMessage());
                }
            }
        }
    }

    private void updateStatus(final String status) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                textViewStatus.setText("" + status);
            }
        });
    }

    @Override
    public void onCheckedChanged(CompoundButton arg0, boolean arg1) {
        bDecoderSettingsChanged = true;
        cancelRead();
    }


    // Update the scan data on UI
//    int dataLength = 0;

    // AsyncTask that configures the scanned data on background
// thread and updated the result on UI thread with scanned data and type of
// label
    private class AsyncDataUpdate extends AsyncTask<ScanDataCollection, Void, String> {

        @Override
        protected String doInBackground(ScanDataCollection... params) {

            // Status string that contains both barcode data and type of barcode
            // that is being scanned
            String statusStr = "";

            try {

                // Starts an asynchronous Scan. The method will NOT turn ON the
                // scanner, but puts it in a state in which the scanner can be turned
                // on automatically or by pressing a hardware trigger

                scanner.read();
                ScanDataCollection scanDataCollection = params[0];

                // The ScanDataCollection object gives scanning result and the
                // collection of ScanData. So check the data and its status

                if (scanDataCollection != null && scanDataCollection.getResult() == ScannerResults.SUCCESS) {

                    ArrayList<ScanDataCollection.ScanData> scanData = scanDataCollection
                            .getScanData();

                    // Iterate through scanned data and prepare the statusStr
                    for (ScanDataCollection.ScanData data : scanData) {

                        // Get the scanned data
                        String barcodeData = data.getData();
                        // Get the type of label being scanned
                        ScanDataCollection.LabelType labelType = data.getLabelType();
                        // Concatenate barcode data and label type
                        statusStr = barcodeData + " " + labelType;
                    }
                }

            } catch (ScannerException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

            // Return result to populate on UI thread
            return statusStr;
        }

        @Override
        protected void onPostExecute(String result) {
            // Update the dataView EditText on UI thread with barcode data and
            // its label type
            if (dataLength++ > 50) {
                // Clear the cache after 50 scans
//                dataView.getText().clear();
                dataLength = 0;
            }
//            dataView.append(result + "\n");
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }

    @Override
    public void onBackPressed() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        alertDialog.setTitle("Are you sure you want to exit Scanning / Printing");
//        alertDialog.setMessage(message);
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });
        alertDialog.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        alertDialog.show();
    }
}