package com.tciexp.ba.printing.bluetooth.booking_slip;

import android.app.ActionBar;
import android.app.Activity;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.Html;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.App;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.printing.bluetooth.connectivity.ScanBluetoothDevice;
import com.tciexp.ba.user.ba.pickup.PrintBkgSlipTestFragment;
import com.tciexp.ba.util.CRMAlertBox;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.UUID;

/**
 * Currently active from Pickup_Summary_Report.java
 */
public class TestPrintBookingSlip extends Activity implements View.OnClickListener, PrintBkgSlipTestFragment.PrinterConnection {
    private final String TAG = "TestPrintBookingSlip";
    private static final int REQUEST_CONNECT_DEVICE_SECURE = 1;
    private static final int REQUEST_CONNECT_DEVICE_INSECURE = 2;
    private static final int MESSAGE_ERROR_CONNECTING = 3;
    private BluetoothAdapter mBluetoothAdapter = null;
    private BluetoothSocket mmSocket = null;
    private Handler mHandler;
    private Button submit, print, searchPrinter, printSlip;
    private ImageView sample;
    WebView webView;
//    private WebView mWebView;

    private ImageView image;
    private ImageView resetBtn;
    private Bitmap bitmap;
    private EditText mNoOfCopies, docketNo, mStickerNo, mBranch;
    private String branchCode = "";
    private TextView mNoOfCopiesTitle;

    // Advanced Bkg slip
    private PrintBkgSlipTestFragment frag;
    private ProgressDialog pd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.bt_docket_entry);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);

        if (Build.VERSION.SDK_INT > 20)
            WebView.enableSlowWholeDocumentDraw();

        ActionBar actionBar = getActionBar();
        setCustomActionBar(actionBar);

        findAllViews();

        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        docketNo.setEnabled(true);
        mBranch.setEnabled(true);
        mStickerNo.setEnabled(false);

        Intent intent = getIntent();
        String dwb = intent.getStringExtra("dwbNo");
        branchCode = intent.getStringExtra("branch");

        dwb = "455404552";
        branchCode = "XGGB";

        mBranch.setText(branchCode);
        docketNo.setText(dwb);

//        docketNo.setEnabled(true);
//        mStickerNo.setEnabled(false);

        /**
         *   Temp method for printing TEST, on finalize delete..
         */
        tempJunkLayout();

        handlePrintingCommunication();

        registerRcvrForPrinterStateChange();

        // Printer connection status false
//        ((App) this.getApplication()).setPrinterConnected(false);
    }

    private void findAllViews() {
        webView = (WebView) findViewById(R.id.bitmap_webview);
        docketNo = (EditText) findViewById(R.id.etxt_docket_no);
        mNoOfCopies = (EditText) findViewById(R.id.etxt_print_copies);
        mNoOfCopiesTitle = (TextView) findViewById(R.id.txt_print_copies);
        mStickerNo = (EditText) findViewById(R.id.etxt_print_sticker_no);
        mBranch = (EditText) findViewById(R.id.etxt_bkg_slip_branch_code);
        submit = (Button) findViewById(R.id.btn_docket_submit);
        //print = (Button) findViewById(R.id.btn_docket_print);
        sample = (ImageView) findViewById(R.id.bitmap);
        searchPrinter = (Button) findViewById(R.id.btn_search_printer);
        printSlip = (Button) findViewById(R.id.btn_bkg_slip_print);

        resetBtn = findViewById(R.id.ibtn_bkg_slip_reset);
        resetBtn.setVisibility(View.VISIBLE);
        resetBtn.setOnClickListener(this);

        // Initially Disable Submit button, because Printer connection not created yet
        submit.setEnabled(false);
        submit.setBackgroundColor(getResources().getColor(R.color.btn_disabled));
        searchPrinter.setEnabled(true);
        searchPrinter.setBackgroundColor(getResources().getColor(R.color.orange));

        submit.setOnClickListener(this);

        searchPrinter.setOnClickListener(this);
        printSlip.setOnClickListener(this);

        mNoOfCopies.requestFocus();

        mNoOfCopiesTitle.setVisibility(View.GONE);
        mNoOfCopies.setVisibility(View.GONE);
    }

    private void tempJunkLayout() {
        //image = (ImageView) findViewById(R.id.webview_image);

      /*  print.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String htmlDocument = "<html><body><h1>Test Content</h1><p>Testing, " +
                        "testing, testing...</p></body></html>";

                new BluetoothPrintingService(TestPrintBookingSlip.this, mHandler, mmSocket, Html.fromHtml(htmlDocument).toString().getBytes());
            }
        });*/
    }

    @Override
    public void onClick(View v) {
        if (v == submit) {
            // Search docket in DB
            String isDocketNoValid = docketNo.getText().toString();
            branchCode = mBranch.getText().toString();

//                String isDocketNoValid = "455591371";
            int docketNoLength = isDocketNoValid.length();

            if (docketNoLength == 0) {
                CRMAlertBox alert = new CRMAlertBox(TestPrintBookingSlip.this);
                alert.setMessage("Please enter Docket No.");
                alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                alert.show();
            } else if (docketNoLength == 9 || docketNoLength == 12 || docketNoLength == 10) {
                /**
                 *  IN onPostExecute if success call doWebviewPrint
                 */
                //doWebViewPrint();
                if (Util.isNetworkAvailable(TestPrintBookingSlip.this)) {
                    if (branchCode != null && !branchCode.isEmpty()) {
                        branchCode = mBranch.getText().toString();
                        isDocketNoValid = docketNo.getText().toString();
                        GenerateDocketBookingSlip bookingSlip = new GenerateDocketBookingSlip(branchCode, isDocketNoValid);
                        bookingSlip.execute();
                    } else {
                        String msg = getResources().getString(R.string.alert_msg_print_booking_slip);
                        Toast.makeText(TestPrintBookingSlip.this, msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String title = getResources().getString(R.string.title_internet_connection);
                    String msg = getResources().getString(R.string.check_internet_connection);
                    Util.showAlertMessage(TestPrintBookingSlip.this, title, msg, R.drawable.wirelessntwrk);
                }
            } else {
                CRMAlertBox alert = new CRMAlertBox(TestPrintBookingSlip.this);
                alert.setMessage("Please enter a valid Docket No.");
                alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                alert.show();
            }
        } else if (v == searchPrinter) {
            Intent searchPrinter = new Intent(TestPrintBookingSlip.this, ScanBluetoothDevice.class);
            startActivityForResult(searchPrinter, REQUEST_CONNECT_DEVICE_SECURE);
        } else if (v == resetBtn) {
            Intent intent = this.getIntent();
            this.finish();
            startActivity(intent);

            ((App) this.getApplication()).setPrinterConnected(false);
        } else if(v == printSlip) {
            checkBlutoothAndPrint();
        }
    }

    /********************** Booking Slip printing - Avanced (START) **************************/

    private void checkBlutoothAndPrint() {
        if (!((App) getApplication()).isPrinterConnected()) {
            // This is for Printer connection
            startStickerFragment();
        } else {
            // Show Progress
            final ProgressDialog pd = Util.showProgressDialog(this);

            // Print one sticker
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!((App) getApplication()).isPrinterConnected()) {
                        // This is for Printer connection
                        startStickerFragment();
                    } else {
                        // Go ahead with printing..Already connected
                        printBkgSlip();
                    }
                    // Dismiss Progress
                    Util.dismissProgressDialog(pd);
                }
            }, 5000);
        }
    }

    private void printBkgSlip() {
        String dwbNo = docketNo.getText().toString();
        branchCode = mBranch.getText().toString();

        if (Util.isNetworkAvailable(TestPrintBookingSlip.this)) {
            if (branchCode != null && !branchCode.isEmpty()) {
                PrintBkgSlipTestFragment.GenerateDocketBookingSlip bookingSlip =
                        new PrintBkgSlipTestFragment.GenerateDocketBookingSlip(this, branchCode, dwbNo, webView);
                bookingSlip.execute();

//                new GenerateDocketBookingSlip(branchCode, dwbNo).execute();
            } else {
                String msg = getResources().getString(R.string.alert_msg_print_booking_slip);
                Toast.makeText(TestPrintBookingSlip.this, msg, Toast.LENGTH_SHORT).show();
            }
        } else {
            String title = getResources().getString(R.string.title_internet_connection);
            String msg = getResources().getString(R.string.check_internet_connection);
            Util.showAlertMessage(TestPrintBookingSlip.this, title, msg, R.drawable.wirelessntwrk);
        }
    }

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
                    Toast.makeText(TestPrintBookingSlip.this, "RESET printing", Toast.LENGTH_SHORT).show();
                }
            }
        }, 20000);

        FragmentManager mgr = getFragmentManager();              //getSupportFragmentManager();         //getSupport();
        FragmentTransaction ft = mgr.beginTransaction();
        frag = (PrintBkgSlipTestFragment) mgr.findFragmentByTag("stickerFrag");
        frag = null;
        frag = new PrintBkgSlipTestFragment();
        ft.add(frag, "stickerFrag");
        ft.commit();
    }


    /********************** Booking Slip printing - Avanced (END) **************************/

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        String userName = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_NAME, "");
        menu.add(userName).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                TestPrintBookingSlip.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setCustomActionBar(ActionBar actionBar) {
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        getActionBar().setDisplayHomeAsUpEnabled(true);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
    }

    private void doWebViewPrint(final String html, final String printerLang) {
        try {
            //webView.loadDataWithBaseURL(null, htmlDocument, "text/HTML", "UTF-8", null);
            webView.loadDataWithBaseURL(null,html, "text/HTML", "UTF-8",null);

            webView.setWebViewClient(new WebViewClient() {

                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    return false;
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    try {
                        String print = Html.fromHtml(html).toString();
                        Log.d(TAG, "onPageFinished: " + print);

                        if (!printerLang.isEmpty()) {
                            String printFormat = printerLang.replaceAll("n\\s+", "");
                            String printThis = printFormat + "\r\n";

//                            String printThis = "\\u003cxpml\\u003e\\u003cpage quantity=\\u00270\\u0027 pitch=\\u002750.3 mm\\u0027\\u003e\\u003c/xpml\\u003eSIZE 72 mm, 50.3 mm\\r\\nDIRECTION 0,0\\r\\nREFERENCE 0,0\\r\\nOFFSET 0 mm\\r\\nSET PEEL OFF\\r\\nSET CUTTER OFF\\r\\nSET PARTIAL_CUTTER OFF\\r\\n\\u003cxpml\\u003e\\u003c/page\\u003e\\u003c/xpml\\u003e\\u003cxpml\\u003e\\u003cpage quantity=\\u00271\\u0027 pitch=\\u002750.3 mm\\u0027\\u003e\\u003c/xpml\\u003eSET TEAR ON\\r\\nCLS\\r\\nCODEPAGE 1252\\r\\nTEXT 425,357,\\\"VERDANAR.TTF\\\",180,11,8,\\\"TCI EXPRESS LTD\\\"\\r\\nBARCODE 438,325,\\\"128M\\\",51,0,180,3,6,\\\"!1052872900590\\\"\\r\\nBOX 5,7,565,376,2\\r\\nTEXT 552,253,\\\"VERDANAR.TTF\\\",180,8,8,\\\"PACKET NO :\\\"\\r\\nTEXT 377,253,\\\"VERDANAR.TTF\\\",180,11,8,\\\"2872900590\\\"\\r\\nTEXT 552,217,\\\"VERDANAR.TTF\\\",180,8,8,\\\"DWB NO :\\\"\\r\\nTEXT 416,217,\\\"VERDANAR.TTF\\\",180,11,8,\\\"453391750\\\"\\r\\nTEXT 184,217,\\\"VERDANAR.TTF\\\",180,8,8,\\\"PKGS :\\\"\\r\\nTEXT 91,217,\\\"VERDANAR.TTF\\\",180,11,8,\\\"1/1\\\"\\r\\nTEXT 552,179,\\\"VERDANAR.TTF\\\",180,8,8,\\\"DWB DT :\\\"\\r\\nTEXT 416,180,\\\"VERDANAR.TTF\\\",180,11,8,\\\"07-Sep-2018\\\"\\r\\nTEXT 552,141,\\\"VERDANAR.TTF\\\",180,8,8,\\\"CNOR :\\\"\\r\\nTEXT 425,141,\\\"VERDANAR.TTF\\\",180,8,8,\\\"A & A LABELS\\\"\\r\\nTEXT 552,103,\\\"VERDANAR.TTF\\\",180,8,8,\\\"FROM :\\\"\\r\\nTEXT 425,103,\\\"VERDANAR.TTF\\\",180,8,8,\\\"XGGB\\\"\\r\\nTEXT 222,103,\\\"VERDANAR.TTF\\\",180,8,8,\\\"TO :\\\"\\r\\nTEXT 146,103,\\\"VERDANAR.TTF\\\",180,8,8,\\\"XGGN\\\"\\r\\nBARCODE 438,71,\\\"128M\\\",51,0,180,3,6,\\\"!1052872900590\\\"\\r\\nPRINT 1,1\\r\\n\\u003cxpml\\u003e\\u003c/page\\u003e\\u003c/xpml\\u003e\\u003cxpml\\u003e\\u003cend/\\u003e\\u003c/xpml\\u003e";
//                            printFormat = printFormat.replaceAll("n\\s", "");

                            Log.d(TAG, "onPageFinished: LANG==> " + printerLang);
                            String printCopies = mNoOfCopies.getText().toString();
                            int noOfCopies = 1;

                            // NOTE:: Uncomment, if apply LIMIT no_of_copies

//                            if (!printCopies.isEmpty()) {
//                                noOfCopies = Integer.valueOf(printCopies);
//                                int MAX_ALLOWED_PRINT_COPIES = 2;
//                                if (noOfCopies > MAX_ALLOWED_PRINT_COPIES) {
//                                    noOfCopies = 2;
//                                    Toast.makeText(TestPrintBookingSlip.this, "Maximum of " + MAX_ALLOWED_PRINT_COPIES + " prints are allowed", Toast.LENGTH_SHORT).show();
//                                }
//                            }
                            new BluetoothPrintingService(TestPrintBookingSlip.this, mHandler, mmSocket, printThis.getBytes(), noOfCopies);
                        }

//                        mWebView = null;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });

            // Keep a reference to WebView object until you pass the PrintDocumentAdapter
            // to the PrintManager
//            mWebView = webView;
        } catch (Exception e) {
            Log.e(TAG, "doWebViewPrint: ", e);
        }
    }

    private void handlePrintingCommunication() {
        mHandler = new Handler() {
            @Override
            public void handleMessage(Message msg) {
                if (msg.what == BluetoothPrintingService.MessageConstants.MESSAGE_WRITE) {
                    // DO nothing
                } else if (msg.what == BluetoothPrintingService.MessageConstants.MESSAGE_READ) {
                    // DO nothing
                } else if (msg.what == BluetoothPrintingService.MessageConstants.MESSAGE_TOAST) {
                    // DO nothing
                } else if (msg.what == BluetoothPrintingService.MessageConstants.MESSAGE_PRINT) {
                    // DO nothing
                } else if (msg.what == TestPrintBookingSlip.MESSAGE_ERROR_CONNECTING) {
                    CRMAlertBox alert = new CRMAlertBox(TestPrintBookingSlip.this);
                    alert.setMessage("Please make sure Printer's Bluetooth is On");
                    alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    alert.show();
                } else {
                    CRMAlertBox alert = new CRMAlertBox(TestPrintBookingSlip.this);
                    alert.setMessage("An Error occured while printing.");
                    alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    alert.show();
                }
            }
        };
    }


    private void searchDocketNo(String isDocketValid) {
        /*Intent searchPrinter = new Intent(TestPrintBookingSlip.this, ScanBluetoothDevice.class);
        startActivityForResult(searchPrinter, REQUEST_CONNECT_DEVICE_SECURE);*/

        if (mBluetoothAdapter != null) {
            byte[] byteArr = new byte[100];
            try {
                Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.logout);
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
                byteArr = outputStream.toByteArray();
            } catch (Exception e) {
                Log.e(TAG, "searchDocketNo: ", e);
            }
            if (mmSocket != null) {
                new BluetoothPrintingService(TestPrintBookingSlip.this, mHandler, mmSocket, byteArr, 0);
            } else {
                Toast.makeText(this, "Bluetooth connection lost", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Printer not connected", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case REQUEST_CONNECT_DEVICE_SECURE:
                if (resultCode == Activity.RESULT_OK) {
                    // Get the device MAC address
                    String address = data.getExtras()
                            .getString(ScanBluetoothDevice.EXTRA_DEVICE_ADDRESS);
                    // Get the BluetoothDevice object
                    BluetoothDevice bluetoothDevice = null;
                    try {
                        bluetoothDevice = mBluetoothAdapter.getRemoteDevice(address);
                    } catch (Exception e) {
                        Toast.makeText(this, "Error Connecting printer", Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }
                    ConnectThread connectThread = new ConnectThread(TestPrintBookingSlip.this, bluetoothDevice);
                    connectThread.start();
                } else {
                    CRMAlertBox alert = new CRMAlertBox(TestPrintBookingSlip.this);
                    String blutoothError = getResources().getString(R.string.printing_blutooth_error);
                    alert.setMessage(blutoothError);
                    alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    alert.show();
                }
                break;
        }
    }


    public class ConnectThread extends Thread {
        private final BluetoothDevice mmDevice;
        private final String TAG = "ConnectThread";
        private Context context;

        public ConnectThread(Context context, BluetoothDevice device) {
            // Use a temporary object that is later assigned to mmSocket
            // because mmSocket is final.
            this.context = context;
            BluetoothSocket tmp = null;
            mmDevice = device;

            try {
                // Get a BluetoothSocket to connect with the given BluetoothDevice.
                // MY_UUID is the app's UUID string, also used in the server code.

                //UUID MY_UUID = UUID.randomUUID();
                UUID MY_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
                Log.d(TAG, "ConnectThread:uuid====> " + MY_UUID);
                //tmp = device.createRfcommSocketToServiceRecord(MY_UUID);
                Method m = device.getClass().getMethod("createRfcommSocket", new Class[]{int.class});
                tmp = (BluetoothSocket) m.invoke(device, 1);
            }/* catch (IOException e) {
                Log.e(TAG, "Socket's create() method failed", e);
            }*/ catch (Exception e) {
                Log.e(TAG, "Socket's create() method failed", e);
            }
            mmSocket = tmp;
        }

        public void run() {
            // Cancel discovery because it otherwise slows down the connection
            mBluetoothAdapter.cancelDiscovery();

            try {
                // Connect to the remote device through the socket. This call blocks
                // until it succeeds or throws an exception.
                mmSocket.connect();
            } catch (IOException connectException) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        CRMAlertBox alert = new CRMAlertBox(TestPrintBookingSlip.this);
                        String blutoothError = getResources().getString(R.string.printing_blutooth_error);
                        alert.setMessage(blutoothError);
                        alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        });
                        alert.show();
                    }
                });

                Log.e(TAG, "Could not close the client socket", connectException);
                // Unable to connect; close the socket and return.
                try {
                    mmSocket.close();
                } catch (IOException closeException) {
                    Log.e(TAG, "Could not close the client socket", closeException);
                }
                return;
            }

            // The connection attempt succeeded. Perform work associated with
            // the connection in a separate thread.

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(TestPrintBookingSlip.this, "Printer Connected Successfully", Toast.LENGTH_LONG).show();
                    // connection created successfully at this stage

                    ((App) getApplication()).setPrinterConnected(true);

                    submit.setEnabled(true);
                    submit.setBackgroundColor(getResources().getColor(R.color.orange));

                    searchPrinter.setEnabled(false);
                    searchPrinter.setBackgroundColor(getResources().getColor(R.color.btn_disabled));
                }
            });

            mHandler.obtainMessage(BluetoothPrintingService.MessageConstants.MESSAGE_PRINT);
        }

        // Closes the client socket and causes the thread to finish.
        public void cancel() {
            try {
                mmSocket.close();
            } catch (IOException e) {
                Log.e(TAG, "Could not close the client socket", e);
            }
        }
    }

    public class GenerateDocketBookingSlip extends AsyncTask<Void, Void, String> {
        private ProgressDialog progressDialog;
        private String branchCode;
        private String docketNo;

        public GenerateDocketBookingSlip(String branchCode, String docketNo) {
            this.branchCode = branchCode;
            this.docketNo = docketNo;
        }

        @Override
        protected void onPreExecute() {
            progressDialog = new ProgressDialog(TestPrintBookingSlip.this);
            progressDialog.setCancelable(false);
            progressDialog.setMessage("Please wait...");
            progressDialog.show();
        }

        @Override
        protected String doInBackground(Void... params) {
            String response = null;
            try {
                String url = Util.TestURL(TestPrintBookingSlip.this);
                String method = MethodsConstants.METHOD_DOCKET_PRINT_HTML_SUPPLIER;
                String nameSpace = Util.NameSpace();
                HashMap<String, String> inputParams = new HashMap<>();
                inputParams.put("dwb_no", docketNo);
                inputParams.put("bkg_brn", branchCode);

                Log.d(TAG, "doInBackground: " + "docketNo " + docketNo + "\n" + "booking_brn " + branchCode);
                CRMSoapCall crmSoapCall = new CRMSoapCall();
                response = crmSoapCall.SoapCallingSTR(url, method, nameSpace, inputParams);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return response;
        }

        @Override
        protected void onPostExecute(String response) {
            progressDialog.dismiss();
            try {
                if (response != null) {
                    Log.d(TAG, "onPostExecute: " + response);
                    JSONObject resposeObj = new JSONObject(response);
                    String msg = resposeObj.getString("MESSAGE");
                    if (msg.equals("OK")) {
                        String html = resposeObj.getString("HTML");
                        String printerLang = resposeObj.getString("CPCL_PRINT");

                        doWebViewPrint(html, printerLang);
                    } else {
                        Toast.makeText(TestPrintBookingSlip.this, msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(TestPrintBookingSlip.this, "No response", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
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

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Unregister broadcast listeners
        this.unregisterReceiver(mReceiver);
    }
    /**
     ********************** END - connectivity ******************************
     */
}
