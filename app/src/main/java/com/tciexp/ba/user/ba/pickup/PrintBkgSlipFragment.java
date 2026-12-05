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
import com.tciexp.ba.commons.PrinterConnection;
import com.tciexp.ba.commons.PrinterConnectivity;
import com.tciexp.ba.printing.bluetooth.booking_slip.BluetoothPrintingService;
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

public class PrintBkgSlipFragment extends Fragment {
    private static final String TAG = PrintBkgSlipFragment.class.getName();
    private static final int REQUEST_CONNECT_DEVICE_SECURE = 1;
    private static final int MESSAGE_ERROR_CONNECTING = 3;
    private BluetoothAdapter mBluetoothAdapter = null;
    private static BluetoothSocket mmSocket = null;
//    private PrinterConnection mPrintCallback;
    public static Handler mHandler;
    private static WebView webView;
    private static PrinterConnectivity mPrinterConnectivity;

    @Override
    public void onAttach(Context context) {
//        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        mPrinterConnectivity = ((App) getActivity().getApplicationContext()).getPrinterConnectivity();
        mBluetoothAdapter = mPrinterConnectivity.getbAdapter();

        // Common Printer connection acknowledgement message for both Sticker / BKG Slip
        App.setPrintCallBack((PrinterConnection) context);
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

        if (!((App) getActivity().getApplication()).isPrinterConnected()) {
            Intent searchPrinter = new Intent(getActivity(), ScanBluetoothDevice.class);
            startActivityForResult(searchPrinter, REQUEST_CONNECT_DEVICE_SECURE);
        }

//        handlePrintingCommunication();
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
                    // Update status of printer
                    ((App) getActivity().getApplication()).setPrinterConnected(true);

                    // Get the device MAC address
                    String address = data.getExtras()
                            .getString(ScanBluetoothDevice.EXTRA_DEVICE_ADDRESS);
                    // Get the BluetoothDevice object
                    try {
                        BluetoothDevice bluetoothDevice = mBluetoothAdapter.getRemoteDevice(address);
                        if (mPrinterConnectivity.getMmSocket() == null) {
                            mPrinterConnectivity.setConnectThread(bluetoothDevice);
                        }
//                        ConnectThread connectThread = new ConnectThread(getActivity(), bluetoothDevice);
//                        connectThread.start();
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

                    App.getPrintCallBack().isPrinterConnectedSuccessfully(false);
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
                //Log.d(TAG, "ConnectThread:uuid====> " + MY_UUID);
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
                        App.getPrintCallBack().isPrinterConnectedSuccessfully(false);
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
                    App.getPrintCallBack().isPrinterConnectedSuccessfully(true);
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

        public GenerateDocketBookingSlip(Activity activity ,String branchCode, String docketNo, WebView webviewHtml) {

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

                //Log.d(TAG, "doInBackground: " + "docketNo " + docketNo + "\n" + "booking_brn " + branchCode);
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



    //  WebView printing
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
//                            String appLink = "https://play.google.com/store/apps/details?id=com.customerapp.tciexpressCustomer";

                           /* String printThis ="SIZE 92 mm, 220 mm\n" +
                                    "       GAP 0mm, 0mm\n" +
                                    "                                DIRECTION 0,0\n" +
                                    "                                REFERENCE 0,0\n" +
                                    "                                OFFSET 0 mm\n" +
                                    "                                SET PEEL OFF\n" +
                                    "                                SET CUTTER OFF\n" +
                                    "                                SET PARTIAL_CUTTER OFF\n" +
                                    "                                SET TEAR ON\n" +
                                    "                                CLS\n" +
                                    "                                CODEPAGE 1252  \n" +

                                    // QR CODE - FAR BOTTOM
                                    "                                QRCODE 50,1420,M,5,A,0,\"" + appLink + "\"\n" +

                                    "                                TEXT 147,28,\"ROMAN.TTF\",0,1,14,\"TCI Express Ltd.\"\n" +
                                    "                                TEXT 38,227,\"ARIAL9B.VF1\",0,1,1,\"E-way NO:\"\n" +
                                    "                                TEXT 244,227,\"ARIAL9B.VF1\",0,1,1,\"314000260422\"\n" +
                                    "                                TEXT 38,281,\"ARIAL9B.VF1\",0,1,1,\"DWB DT:\"\n" +
                                    "                                TEXT 244,281,\"ARIAL9B.VF1\",0,1,1,\"22-SEP-2023\"\n" +
                                    "                                TEXT 38,336,\"ARIAL9B.VF1\",0,1,1,\"BKG BRN:\"\n" +
                                    "                                TEXT 244,336,\"ARIAL9B.VF1\",0,1,1,\"XGGB GURGAON BKG\"\n" +
                                    "                                TEXT 38,390,\"ARIAL9B.VF1\",0,1,1,\"DLY: \"\n" +
                                    "                                TEXT 244,390,\"ARIAL7B.VF1\",0,1,1,\"XMBS MUMBAI-SOUTH\"\n" +
                                    "                                TEXT 38,438,\"ARIAL9B.VF1\",0,1,1,\"*WGT:\"\n" +
                                    "                                TEXT 244,438,\"ARIAL9B.VF1\",0,1,1,\"ACT 20  CHG 20\"\n" +
                                    "                                TEXT 33,486,\"ARIAL9B.VF1\",0,1,1,\"BASIS / PKT:\"\n" +
                                    "                                TEXT 244,486,\"ARIAL9B.VF1\",0,1,1,\"PAID / 1\"\n" +
                                    "                                TEXT 33,533,\"ARIAL9B.VF1\",0,1,1,\"CNOR CODE:\"\n" +
                                    "                                TEXT 244,533,\"ARIAL9B.VF1\",0,1,1,\"1195216\"\n" +
                                    "                                TEXT 33,583,\"ARIAL9B.VF1\",0,1,1,\"CNOR:\"\n" +
                                    "                                TEXT 244,583,\"ARIAL9B.VF1\",0,1,1,\"3C SALES & SERVICE\"\n" +
                                    "                                TEXT 244,626,\"ARIAL9B.VF1\",0,1,1,\"(  )\"\n" +
                                    "                                TEXT 31,676,\"ARIAL9B.VF1\",0,1,1,\"CNEE:\"\n" +
                                    "                                TEXT 244,678,\"ARIAL9B.VF1\",0,1,1,\"\"\n" +
                                    "                                TEXT 33,736,\"ARIAL9B.VF1\",0,1,1,\"SCH DLY DT:\"\n" +
                                    "                                TEXT 244,736,\"ARIAL9B.VF1\",0,1,1,\"21-JUN-2023\"\n" +
                                    "                                TEXT 30,786,\"ARIAL9B.VF1\",0,1,1,\"INV NO:\"\n" +
                                    "                                TEXT 244,786,\"ARIAL9B.VF1\",0,1,1,\"\"\n" +
                                    "                                TEXT 244,766,\"ARIAL9B.VF1\",0,1,1,\"\"\n" +
                                    "                                TEXT 33,835,\"ARIAL9B.VF1\",0,1,1,\"INV VAL / DT:\"\n" +
                                    "                                TEXT 244,835,\"ARIAL9B.VF1\",0,1,1,\"1\"\n" +
                                    "                                TEXT 364,835,\"ARIAL9B.VF1\",0,1,1,\"/\"\n" +
                                    "                                TEXT 402,835,\"ARIAL9B.VF1\",0,1,1,\"21-JUN-2023\"\n" +
                                    "                                TEXT 33,890,\"ARIAL9B.VF1\",0,1,1,\"COD\"\n" +
                                    "                                TEXT 244,890,\"ARIAL9B.VF1\",0,1,1,\"  \"\n" +
                                    "                                TEXT 25,940,\"ARIAL9B.VF1\",0,1,1,\"TOT FRT:\"\n" +
                                    "                                TEXT 244,941,\"ARIAL9B.VF1\",0,1,1,\"1200 CASH\"\n" +
                                    "                                TEXT 25,981,\"ARIAL9B.VF1\",0,1,1,\"FIRST STCKR:\"\n" +
                                    "                                TEXT 244,981,\"ARIAL9B.VF1\",0,1,1,\"2641838485\"\n" +
                                    "                                TEXT 25,1048,\"ARIAL9B.VF1\",0,1,1,\"PACK TYPE:\"\n" +
                                    "                                TEXT 239,1047,\"ARIAL9B.VF1\",0,1,1,\"CARTON BOX\"\n" +
                                    "                                TEXT 27,1100,\"ARIAL9B.VF1\",0,1,1,\"GOODS DESC:\"\n" +
                                    "                                TEXT 244,1100,\"ARIAL9B.VF1\",0,0.7,0.7,\"\"\n" +

                                    "                                BAR 2,977, 570, 3\n" +
                                    "                                BAR 2,72, 572, 3\n" +
                                    "                                BAR 204,265, 3, 873\n" +
                                    "                                BAR 0,770, 574, 3\n" +
                                    "                                BAR 0,320, 575, 3\n" +
                                    "                                BAR 0,372, 573, 3\n" +
                                    "                                BAR 0,425, 572, 3\n" +
                                    "                                BAR 1,476, 573, 3\n" +
                                    "                                BAR 0,522, 573, 3\n" +
                                    "                                BAR 0,569, 573, 3\n" +
                                    "                                BAR 1,818, 572, 3\n" +
                                    "                                BAR 0,878, 573, 3\n" +
                                    "                                BAR 0,931, 573, 3\n" +
                                    "                                BAR 0,1180, 573, 3\n" +

                                    "                                TEXT 27,1298,\"ARIAL9B.VF1\",0,1,1,\"GSTIN: 06AADCT0663J1ZC\"\n" +
                                    "                                TEXT 10,1345,\"ARIAL7B.VF1\",0,1,1,\"4. THIS COMPUTER GENERATED SLIP IS AN INTEGRAL \"\n" +
                                    "                                TEXT 8,1301,\"ROMAN.TTF\",0,1,8,\"3.\"\n" +
                                    "                                TEXT 31,1371,\"ARIAL7B.VF1\",0,1,1,\"PART OF DWBCOPY AND DOES NOT REQUIRE ANY \"\n" +

                                    // OUTER BORDER EXTENDED DOWN
                                    "                                BOX 0,16,572,2600,3\n" +

                                    "                                TEXT 8,1187,\"ARIAL7B.VF1\",0,1,1,\"1. *CHG WGT WILL BE CORRECTED AFTER VERIFICATION\"\n" +
                                    "                                TEXT 8,1233,\"ARIAL7B.VF1\",0,1,1,\"2. FOR TERMS & CONDITIONS AND PRINTING FULL DWB \"\n" +
                                    "                                TEXT 27,1258,\"ARIAL7B.VF1\",0,1,1,\"COPY, PLEASE VISIT WWW.TCIEXPRESS.IN\"\n" +
                                    "                                TEXT 27,1395,\"ARIAL7B.VF1\",0,1,1,\"SIGNATURE & STAMP                        BA CODE: A47A\"\n" +

                                    "                                BAR 1,267, 572, 3\n" +
                                    "                                BAR 1,214, 573, 3\n" +
                                    "                                BAR 0,669, 574, 3\n" +
                                    "                                BAR 2,1087, 570, 3\n" +
                                    "                                BAR 2,1033, 570, 3\n" +
                                    "                                BAR 3,1136, 570, 3\n" +
                                    "                                BAR 1,719, 574, 3\n" +

                                    "                                PRINT 1,1\n";*/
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
//                            BluetoothSocket socket = mPrinterConnectivity.getMmSocket();
//                            Handler handler = mPrinterConnectivity.getmConnectivityHandler();

                            BluetoothSocket socket = App.getPrinterConnectivity().getMmSocket();
                            Handler handler = App.getPrinterConnectivity().getmConnectivityHandler();
                           // Log.d(TAG, "onPageFinished: ========> socket: " + socket + ", handler: " + handler);
                            new BluetoothPrintingService(App.getContext(), handler, socket, printThis.getBytes(), noOfCopies);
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
