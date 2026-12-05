package com.tciexp.ba.user.ba.pickup.box_sticker_printing;

import android.app.Activity;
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
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.printing.bluetooth.booking_slip.BluetoothPrintingService;
import com.tciexp.ba.printing.bluetooth.connectivity.ScanBluetoothDevice;
import com.tciexp.ba.util.CRMAlertBox;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

/**
 * Created by IT_NAVDEEP on 7/2/2018.
 */

public class PrintBoxScanStickerFragment extends Fragment {
    private static final String TAG = PrintBoxScanStickerFragment.class.getName();
    private static final int REQUEST_CONNECT_DEVICE_SECURE = 1;
    private static final int MESSAGE_ERROR_CONNECTING = 3;
    private BluetoothAdapter mBluetoothAdapter = null;
    private static BluetoothSocket mmSocket = null;
    private PrinterConnection mPrintCallback;
    public static Handler mHandler;


    public static void setSocket(BluetoothSocket socket) {
        mmSocket = socket;
    }


    @Override
    public void onAttach(Context context) {
        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        mPrintCallback = (StickerPrintFromBoxActivity) context;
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
                    BluetoothDevice bluetoothDevice = mBluetoothAdapter.getRemoteDevice(address);
                    ConnectThread connectThread = new ConnectThread(getActivity(), bluetoothDevice);
                    connectThread.start();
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
        super.onActivityResult(requestCode, resultCode, data);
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


    public static class StickerPrintBoxAsync extends AsyncTask<Void, Void, String> {
        private static final String TAG = "StickerPrintBoxAsync";
        private ProgressDialog progressDialog;
        private String jsonStickerPkts, imeiNo, simNo, bkgBrn, baCode, custCode, reprintBox, logoFlag;
        private WeakReference<Activity> ref;

        public StickerPrintBoxAsync(String imeiNo, String simNo, String bkgBrn, String baCode,
                                    String custCode, String jsonStickerPkts, String reprintBox,
                                    String logoFlag, Activity activity) {
            this.jsonStickerPkts = jsonStickerPkts;
            this.imeiNo = imeiNo;
            this.simNo = simNo;
            this.bkgBrn = bkgBrn;
            this.baCode = baCode;
            this.custCode = custCode;
            this.reprintBox = reprintBox;
            this.logoFlag = logoFlag;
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
                String method = MethodsConstants.METHOD_STICKER_PRINT_BOX_SCAN_LOGO;
                String nameSpace = Util.NameSpace();
                HashMap<String, String> inputParams = new HashMap<>();
                inputParams.put("imei_no", imeiNo);
                inputParams.put("sim_no", simNo);
                inputParams.put("bkg_brn", bkgBrn);
                inputParams.put("ba_code", baCode);
                inputParams.put("customer_code", custCode);
                inputParams.put("reprint", reprintBox);
                inputParams.put("logo", logoFlag);

                // This is json object Format
                // [{"box_no":"5000064090","pkgs":"1/2"},{"box_no":"5000064012","pkgs":"2/2"}]

                inputParams.put("json_box_no", jsonStickerPkts);

                Log.d(TAG, "doInBackground: ========> " + inputParams.toString());

                CRMSoapCall crmSoapCall = new CRMSoapCall();
                response = crmSoapCall.SoapCallingSTR(url, method, nameSpace, inputParams);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return response;
        }

        @Override
        protected void onPostExecute(String response) {

            try {
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }

                if (response != null && !response.isEmpty()) {

                    Log.d(TAG, "onPostExecute: " + response);

                    ArrayList<String> printLangList = new ArrayList<>();
                    ArrayList<String> alreadyPrintedStickers = new ArrayList<>();
                    String error = null;

                    JSONArray respArray = new JSONArray(response);

                    for (int i = 0; i < respArray.length(); i++) {

                        JSONObject jObj = respArray.getJSONObject(i);

                        String msg = jObj.optString("MESSAGE", "").trim(); //
                        String printerLang = jObj.optString("CPCL_PRINT", ""); //

                        Log.d("MESSAGE_CHECK", msg);

                        if ("OK".equalsIgnoreCase(msg)) {

                            printLangList.add(printerLang);

                        } else if ("NOTOK".equalsIgnoreCase(msg)) {

                            alreadyPrintedStickers.add(printerLang);

                        } else {

                            error = printerLang;
                        }
                    }

                    // Print
                    if (!printLangList.isEmpty()) {
                        startPrintingService(printLangList);
                    }

                    // Already printed
                    if (!alreadyPrintedStickers.isEmpty()) {
                        String msg = "Stickers already printed / DWB not Booked :";
                        Util.showAlertMessage(ref.get(), "Alert!",
                                msg + alreadyPrintedStickers.toString(), 0);
                    }

                    // Error
                    if (error != null) {
                        Util.showAlertMessage(ref.get(), "", "No Sticker available to print", 0);
                    }

                } else {
                    Toast.makeText(ref.get(), "No response from server", Toast.LENGTH_SHORT).show();
                }

            } catch (Exception e) {
                Log.e("PARSE_ERROR", "Error: " + e.getMessage());
                e.printStackTrace();
                Toast.makeText(ref.get(), "Parsing error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }

        private void updateResponseStatusOfStickers(JSONArray responseArr)
        {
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
                    /* String printThis = "<xpml><page quantity='0' pitch='76.2 mm'></xpml>SIZE 72 mm, 76.2 mm\n" +
                            "GAP 3mm, 0mm\n" +
                            "DIRECTION 0,0\n" +
                            "REFERENCE 0,0\n" +
                            "OFFSET 0 mm\n" +
                            "D8\n" +
                            "SET PEEL OFF\n" +
                            "SET CUTTER OFF\n" +
                            "SET PARTIAL_CUTTER OFF\n" +
                            "<xpml></page></xpml><xpml><page quantity='1' pitch='76.2 mm'></xpml>SET TEAR ON\n" +
                            "CLS\n" +
                            "BARCODE 535,544,\"128\",80,0,90,4,8,\"4949380225\"\n" +
                            "CODEPAGE 1252\n" +
                            "TEXT 554,100,\"0\",180,10,10,\"CNEE:\"\n" +
                            "TEXT 554,250,\"0\",180,10,10,\"FROM:\"\n" +
                            "TEXT 554,198,\"0\",180,10,10,\"TO:\"\n" +
                            "TEXT 452,250,\"0\",180,10,10,\"XSID 9999999\"\n" +
                            "TEXT 490,198,\"0\",180,10,10,\"XEKM\"\n" +
                            "BARCODE 9,336,\"128\",91,0,270,2,4,\"4949380225\"\n" +
                            "TEXT 554,155,\"0\",180,14,14,\"BOX NO:\"\n" +
                            "TEXT 400,155,\"0\",180,14,14,\"24657683\"\n" +
                            "TEXT 452,100,\"0\",180,10,9,\"RAYMOND LIMITED-SHIRTING \"\n" +
                            "TEXT 554,301,\"0\",180,10,10,\"DWB NO:\"\n" +
                            "TEXT 554,348,\"0\",180,10,10,\"PKT NO:\"\n" +
                            "TEXT 280,250,\"0\",180,10,10,\"03-APR-2018\"\n" +
                            "TEXT 214,348,\"0\",180,10,10,\"3/3\"\n" +
                            "TEXT 437,348,\"0\",180,10,10,\"4949380225\"\n" +
                            "TEXT 440,301,\"0\",180,10,10,\"611234293\"\n" +
                            "\n" +
                            "PRINT 1,1\n" +
                            "<xpml></page></xpml><xpml><end/></xpml>\n"; */
                    Log.d(TAG, "onPageFinished: LANG==> " + printerLang);
                    int noOfCopies = 1;

                    new BluetoothPrintingService(ref.get(), mHandler, mmSocket, printThis.getBytes(), noOfCopies);
                } else {
                    Toast.makeText(ref.get(), "No printer language found!", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }


    public static class StickerPrintBoxAsyncForCustomer extends AsyncTask<Void, Void, String> {
        private static final String TAG = "StickerPrintBoxAsyncForCustomer";
        private ProgressDialog progressDialog;
        private String jsonStickerPkts, imeiNo, simNo, bkgBrn, baCode, logoFlag;
        private WeakReference<Activity> ref;

        public StickerPrintBoxAsyncForCustomer(String imeiNo, String simNo, String bkgBrn, String baCode,
                                    String logoFlag, Activity activity) {
            this.jsonStickerPkts = jsonStickerPkts;
            this.imeiNo = imeiNo;
            this.simNo = simNo;
            this.bkgBrn = bkgBrn;
            this.baCode = baCode;
            this.logoFlag = logoFlag;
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
                String method = MethodsConstants.METHOD_STICKER_PRINT_BOX_SCAN_DWB;
                String nameSpace = Util.NameSpace();
                HashMap<String, String> inputParams = new HashMap<>();
                inputParams.put("imei_no", imeiNo);
                inputParams.put("sim_no", simNo);
                inputParams.put("bkg_brn", bkgBrn);
                inputParams.put("ba_code", baCode);
                inputParams.put("DWBNO", logoFlag);

                // This is json object Format
                // [{"box_no":"5000064090","pkgs":"1/2"},{"box_no":"5000064012","pkgs":"2/2"}]

                Log.d(TAG, "doInBackground: ========> " + inputParams.toString());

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
                        String msg = "Stickers already printed : ";
                        Util.showAlertMessage(ref.get(), "Alert!", msg + alreadyPrintedStickers.toString(), 0);
                    }
                    if (error != null) {
                        String msg = "No Sticker available to print";
                        Util.showAlertMessage(ref.get(), "", msg, 0);
                    }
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
                    /* String printThis = "<xpml><page quantity='0' pitch='76.2 mm'></xpml>SIZE 72 mm, 76.2 mm\n" +
                            "GAP 3mm, 0mm\n" +
                            "DIRECTION 0,0\n" +
                            "REFERENCE 0,0\n" +
                            "OFFSET 0 mm\n" +
                            "D8\n" +
                            "SET PEEL OFF\n" +
                            "SET CUTTER OFF\n" +
                            "SET PARTIAL_CUTTER OFF\n" +
                            "<xpml></page></xpml><xpml><page quantity='1' pitch='76.2 mm'></xpml>SET TEAR ON\n" +
                            "CLS\n" +
                            "BARCODE 535,544,\"128\",80,0,90,4,8,\"4949380225\"\n" +
                            "CODEPAGE 1252\n" +
                            "TEXT 554,100,\"0\",180,10,10,\"CNEE:\"\n" +
                            "TEXT 554,250,\"0\",180,10,10,\"FROM:\"\n" +
                            "TEXT 554,198,\"0\",180,10,10,\"TO:\"\n" +
                            "TEXT 452,250,\"0\",180,10,10,\"XSID 9999999\"\n" +
                            "TEXT 490,198,\"0\",180,10,10,\"XEKM\"\n" +
                            "BARCODE 9,336,\"128\",91,0,270,2,4,\"4949380225\"\n" +
                            "TEXT 554,155,\"0\",180,14,14,\"BOX NO:\"\n" +
                            "TEXT 400,155,\"0\",180,14,14,\"24657683\"\n" +
                            "TEXT 452,100,\"0\",180,10,9,\"RAYMOND LIMITED-SHIRTING \"\n" +
                            "TEXT 554,301,\"0\",180,10,10,\"DWB NO:\"\n" +
                            "TEXT 554,348,\"0\",180,10,10,\"PKT NO:\"\n" +
                            "TEXT 280,250,\"0\",180,10,10,\"03-APR-2018\"\n" +
                            "TEXT 214,348,\"0\",180,10,10,\"3/3\"\n" +
                            "TEXT 437,348,\"0\",180,10,10,\"4949380225\"\n" +
                            "TEXT 440,301,\"0\",180,10,10,\"611234293\"\n" +
                            "\n" +
                            "PRINT 1,1\n" +
                            "<xpml></page></xpml><xpml><end/></xpml>\n"; */
                    Log.d(TAG, "onPageFinished: LANG==> " + printerLang);
                    int noOfCopies = 1;

                    new BluetoothPrintingService(ref.get(), mHandler, mmSocket, printThis.getBytes(), noOfCopies);
                } else {
                    Toast.makeText(ref.get(), "No printer language found!", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

}
