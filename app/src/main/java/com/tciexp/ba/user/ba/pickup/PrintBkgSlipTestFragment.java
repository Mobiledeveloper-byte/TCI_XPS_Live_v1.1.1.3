package com.tciexp.ba.user.ba.pickup;

import android.app.Activity;
import android.app.Fragment;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.App;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.printing.bluetooth.booking_slip.BluetoothPrintingService;
import com.tciexp.ba.printing.bluetooth.booking_slip.TestPrintBookingSlip;
import com.tciexp.ba.printing.bluetooth.connectivity.ScanBluetoothDevice;
import com.tciexp.ba.util.CRMAlertBox;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONObject;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.UUID;

public class PrintBkgSlipTestFragment extends Fragment {
    private static final String TAG = PrintStickerFragment.class.getName();
    private static final int REQUEST_CONNECT_DEVICE_SECURE = 1;
    private static final int MESSAGE_ERROR_CONNECTING = 3;
    private BluetoothAdapter mBluetoothAdapter = null;
    private static BluetoothSocket mmSocket = null;
    private PrinterConnection mPrintCallback;
    public static Handler mHandler;
    private static WebView webView;

    @Override
    public void onAttach(Context context) {
        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        mPrintCallback = (TestPrintBookingSlip) context;
//        Toast.makeText(getActivity(), "ATTACHING", Toast.LENGTH_SHORT).show();
        super.onAttach(context);
    }

    @Override
    public void onDetach() {
//        Toast.makeText(getActivity(), "DETACHING", Toast.LENGTH_SHORT).show();
        super.onDetach();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent searchPrinter = new Intent(getActivity(), ScanBluetoothDevice.class);
        startActivityForResult(searchPrinter, REQUEST_CONNECT_DEVICE_SECURE);

        handlePrintingCommunication();
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
//        return super.onCreateView(inflater, container, savedInstanceState);
        View root = LayoutInflater.from(getActivity()).inflate(R.layout.bkg_slip_webview, container, true);
        // Create a WebView object specifically for printing
        webView = (WebView) root.findViewById(R.id.bkg_slip_webview);
        return root;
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
                } else if (msg.what == MESSAGE_ERROR_CONNECTING) {
                    CRMAlertBox alert = new CRMAlertBox(getActivity());
                    alert.setMessage("Please make sure Printer's Bluetooth is On");
                    alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    alert.show();
                } else {
                    CRMAlertBox alert = new CRMAlertBox(getActivity());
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

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case REQUEST_CONNECT_DEVICE_SECURE:
                if (resultCode == Activity.RESULT_OK) {
                    // Get the device MAC address
                    String address = data.getExtras()
                            .getString(ScanBluetoothDevice.EXTRA_DEVICE_ADDRESS);
                    // Get the BluetoothDevice object
                    try {
                        BluetoothDevice bluetoothDevice = mBluetoothAdapter.getRemoteDevice(address);
                        ConnectThread connectThread = new ConnectThread(getActivity(), bluetoothDevice);
                        connectThread.start();
                    } catch (Exception e) {
                        e.printStackTrace();
                        Util.showAlertMessage(getActivity(), "", e.getMessage(), 0);
//                        Toast.makeText(getActivity(), "Please select valid bluetooth device", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e("PRINT ERROR ", "onActivityResult: ===> 1");
                    CRMAlertBox alert = new CRMAlertBox(getActivity());
                    String blutoothError = getResources().getString(R.string.printing_blutooth_error);
                    alert.setCanceledOnTouchOutside(false);
                    alert.setMessage(blutoothError);
                    alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    alert.show();

                    mPrintCallback.isPrinterConnectedSuccessfully(false);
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
            // Cancel discovery because it otherwise slows down the connection.
            mBluetoothAdapter.cancelDiscovery();

            try {
                // Connect to the remote device through the socket. This call blocks
                // until it succeeds or throws an exception.
                mmSocket.connect();
            } catch (IOException connectException) {
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Log.e("PRINT ERROR ", "Connect Thread: ===> 2");
                        CRMAlertBox alert = new CRMAlertBox(getActivity());
                        String blutoothError = getResources().getString(R.string.printing_blutooth_error);
                        alert.setMessage(blutoothError);
                        alert.setCanceledOnTouchOutside(false);
                        alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        });
                        alert.show();

                        // Update Activity that printer not connected
                        mPrintCallback.isPrinterConnectedSuccessfully(false);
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

            getActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(getActivity(), "Printer Connected Successfully", Toast.LENGTH_LONG).show();

                    // Update Activity that connection created successfully at this stage
                    mPrintCallback.isPrinterConnectedSuccessfully(true);
                }
            });

//            mHandler.obtainMessage(BluetoothPrintingService.MessageConstants.MESSAGE_PRINT);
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

    public interface PrinterConnection {
        void isPrinterConnectedSuccessfully(boolean isPrinterConnected);
    }


/*    public static class GenerateDocketBookingSlip extends AsyncTask<Void, Void, String> {
        private ProgressDialog progressDialog;
        private String jsonStickerPkts, docketNo, dwbDate, fromBrn, toBrn, cnor;
        private WeakReference<Activity> ref;

        public GenerateDocketBookingSlip(String docketNo, String dwbDate, String fromBrn,
                                         String toBrn, String cnor, String jsonStickerPkts,
                                         Activity activity) {
            this.jsonStickerPkts = jsonStickerPkts;
            this.docketNo = docketNo;
            this.dwbDate = dwbDate;
            this.fromBrn = fromBrn;
            this.toBrn = toBrn;
            this.cnor = cnor;
            this.ref = new WeakReference<Activity>(activity);
        }

        @Override
        protected void onPreExecute() {
            progressDialog = new ProgressDialog(ref.get());
            progressDialog.setCancelable(false);
            progressDialog.setMessage("Please wait");
            progressDialog.show();
        }

        @Override
        protected String doInBackground(Void... params) {
            String response = null;
            try {
                String url = Util.TestURL(ref.get());
                String method = MethodsConstants.METHOD_PRINTING_BKG_SLIP;
                String nameSpace = Util.NameSpace();
                HashMap<String, String> inputParams = new HashMap<>();
                inputParams.put("dwb_no", docketNo);
                inputParams.put("dwb_dt", dwbDate);
                inputParams.put("from", fromBrn);
                inputParams.put("to", toBrn);

                // This is json object Format
                // [{"sticker_no":"5000064090","pkgs":"1/2"},{"sticker_no":"5000064012","pkgs":"2/2"}]

                inputParams.put("json_docketNo", jsonStickerPkts);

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
                    ArrayList<String> printLangList = new ArrayList<>();
                    ArrayList<String> alreadyPrintedStickers = new ArrayList<>();
                    String error = null;

                    JSONArray respArray = new JSONArray(response);
                    for (int i = 0; i < respArray.length(); i++) {
                        String msg = respArray.getJSONObject(i).getString("MESSAGE");
                        JSONObject jObj = respArray.getJSONObject(i);

                        if (msg.toUpperCase().equals("OK")) {
                            String printerLang = jObj.getString("CPCL_PRINT");
                            printLangList.add(printerLang);
                        } else if (msg.toUpperCase().equals("NOTOK")) {
                            String stickerNo = jObj.getString("CPCL_PRINT");
                            alreadyPrintedStickers.add(stickerNo);
                        } else {
                            error = jObj.getString("CPCL_PRINT");
                        }
                    }

                    if (!printLangList.isEmpty()) {
                        startPrintingService(printLangList);
                    }
                    if (!alreadyPrintedStickers.isEmpty()) {
                        String msg = "Bkg Slip already printed : ";
                        Util.showAlertMessage(ref.get(), "Alert!", msg + alreadyPrintedStickers.toString(), 0);
                    }
                    if (error != null) {
                        String msg = "No Bkg Slip available to print";
                        Util.showAlertMessage(ref.get(), "", msg, 0);
                    }

                    // UPDATE print status of Stickers according to response message
//                    updateResponseStatusOfStickers(respArray);


//                    Log.d(TAG, "onPostExecute: " + response);
//                    JSONArray respArray = new JSONArray(response);
//                    String msg = respArray.getJSONObject(0).getString("MESSAGE");
//                    if (msg.toUpperCase().equals("OK")) {
//                        ArrayList<String> printLangList = new ArrayList<>();
//
//                        for (int i = 0; i < respArray.length(); i++) {
//                            JSONObject jObj = respArray.getJSONObject(i);
//                            String printerLang = jObj.getString("CPCL_PRINT");
//                            printLangList.add(printerLang);
//                        }
//                        if (!printLangList.isEmpty()) {
//                            startPrintingService(printLangList);
//                        } else {
//                            Toast.makeText(ref.get(), "No Sticker available to print", Toast.LENGTH_SHORT).show();
//                        }
//                    } else if (msg.toUpperCase().equals("NOTOK")) {
//
//                    } else {
//                        Toast.makeText(ref.get(), msg, Toast.LENGTH_SHORT).show();
//                    }


                } else {
                    Toast.makeText(ref.get(), "No response from server", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(ref.get(), "An error occured", Toast.LENGTH_SHORT).show();
            }
        }

        private void updateResponseStatusOfStickers(JSONArray responseArr) {
            DBHandler_Delivery dbHandler = new DBHandler_Delivery(ref.get());
//            dbHandler.updatePrintStatusAfterPrinting();

            for (int i = 0; i < responseArr.length(); i++) {

            }
        }

        private void startPrintingService(ArrayList<String> printLangList) {
            for (String printerLang : printLangList) {
                if (!printerLang.isEmpty()) {
                    String printFormat = printerLang.replaceAll("n\\s+", "");
                    String printThis = printFormat + "\r\n";
                    Log.d(TAG, "onPageFinished: LANG==> " + printerLang);
                    int noOfCopies = 1;

                    new BluetoothPrintingService(ref.get(), mHandler, mmSocket, printThis.getBytes(), noOfCopies);
                } else {
                    Toast.makeText(ref.get(), "No printer language found!", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }*/


    public static class GenerateDocketBookingSlip extends AsyncTask<Void, Void, String> {
        private ProgressDialog progressDialog;
        private String branchCode;
        private String docketNo;
        private WeakReference<Activity> ref;
        private WebView webviewHtml;

        public GenerateDocketBookingSlip(Activity activity, String branchCode, String docketNo, WebView webviewHtml) {
            this.branchCode = branchCode;
            this.docketNo = docketNo;
            this.ref = new WeakReference<>(activity);
            this.webviewHtml = webviewHtml;
        }

        @Override
        protected void onPreExecute() {
            progressDialog = new ProgressDialog(ref.get());
            progressDialog.setCancelable(false);
            progressDialog.setMessage("Validating Docket No.");
            progressDialog.show();
        }

        @Override
        protected String doInBackground(Void... params) {
            String response = null;
            try {
                String url = Util.TestURL(ref.get());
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
                    Toast.makeText(App.context, response, Toast.LENGTH_LONG).show();
                    JSONObject resposeObj = new JSONObject(response);
                    String msg = resposeObj.getString("MESSAGE");
                    if (msg.equals("OK")) {
                        String html = resposeObj.getString("HTML");
                        String printerLang = resposeObj.getString("CPCL_PRINT");

                        doWebViewPrint(html, printerLang, ref.get(), webviewHtml);
                    } else {
                        Toast.makeText(ref.get(), msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ref.get(), "No response", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    //  Webview printing
    private static void doWebViewPrint(final String html, final String printerLang,
                                       final Activity activity, WebView webviewHtml) {
        try {
            //webView.loadDataWithBaseURL(null, htmlDocument, "text/HTML", "UTF-8", null);
            webviewHtml.loadDataWithBaseURL(null,html, "text/HTML", "UTF-8",null);

            webviewHtml.setWebViewClient(new WebViewClient() {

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
                            int noOfCopies = 1;

                            // NOTE:: Uncomment, if apply LIMIT no_of_copies

//                            if (!printCopies.isEmpty()) {
//                                noOfCopies = Integer.valueOf(printCopies);
//                                int MAX_ALLOWED_PRINT_COPIES = 2;
//                                if (noOfCopies > MAX_ALLOWED_PRINT_COPIES) {
//                                    noOfCopies = 2;
//                                    Toast.makeText(LivePrintBookingSlip.this, "Maximum of " + MAX_ALLOWED_PRINT_COPIES + " prints are allowed", Toast.LENGTH_SHORT).show();
//                                }
//                            }

                            // UNCOMMENT BELOW FOR PRINT!! - Actual printing commented
                            new BluetoothPrintingService(activity, mHandler, mmSocket, printThis.getBytes(), noOfCopies);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "doWebViewPrint: ", e);
        }
    }
}

