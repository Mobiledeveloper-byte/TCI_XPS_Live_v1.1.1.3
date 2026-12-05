package com.tciexp.ba.user.ba.pickup;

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
import com.tciexp.ba.commons.App;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.commons.PrinterConnection;
import com.tciexp.ba.commons.PrinterConnectivity;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.printing.bluetooth.booking_slip.BluetoothPrintingService;
import com.tciexp.ba.printing.bluetooth.connectivity.ScanBluetoothDevice;
import com.tciexp.ba.util.CRMAlertBox;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

/**
 * Created by IT_NAVDEEP on 7/2/2018.
 */

public class PrintStickerFragment extends Fragment {
    private static final String TAG = PrintStickerFragment.class.getName();
    private static final int REQUEST_CONNECT_DEVICE_SECURE = 1;
    private static final int MESSAGE_ERROR_CONNECTING = 3;
    private BluetoothAdapter mBluetoothAdapter = null;
    private static BluetoothSocket mmSocket = null;
//    private PrinterConnection mPrintCallback;
    public static Handler mHandler;
    public static String address;
    private static PrinterConnectivity mPrinterConnectivity;

    @Override
    public void onAttach(Context context) {
//        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
//        mBluetoothAdapter = ((App) getActivity().getApplicationContext()).getPrinterConnectivity().getbAdapter();
        mPrinterConnectivity = ((App) getActivity().getApplicationContext()).getPrinterConnectivity();
        mBluetoothAdapter = mPrinterConnectivity.getbAdapter();

        // Common Printer connection acknowlegement message for both Sticker / BKG Slip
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
                    address = data.getExtras()
                            .getString(ScanBluetoothDevice.EXTRA_DEVICE_ADDRESS);
//                    String macAddress = device.getAddress();

                    Log.d(TAG, "Dev's code macc====> " + address.toString());

                    // Get the BluetoothDevice object
                    BluetoothDevice bluetoothDevice = mBluetoothAdapter.getRemoteDevice(address);
                    if (mPrinterConnectivity.getMmSocket() == null) {
                        mPrinterConnectivity.setConnectThread(bluetoothDevice);
                    }
//                    ConnectThread connectThread = new ConnectThread(getActivity(), bluetoothDevice);
//                    connectThread.start();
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

    private void fetchTscSerialNumber(BluetoothSocket socket) {
        new Thread(() -> {
            try {
                OutputStream outputStream = socket.getOutputStream();
                InputStream inputStream = socket.getInputStream();

                // TSC command
                String command = "~!T\r\n";
                outputStream.write(command.getBytes());
                outputStream.flush();

                Thread.sleep(500); // Important for TSC

                byte[] buffer = new byte[1024];
                int bytes = inputStream.read(buffer);

                String response = new String(buffer, 0, bytes);
                Log.d("TSC_RESPONSE", response);

                // Extract serial number
                String serialNo = "";
                for (String line : response.split("\n")) {
                    if (line.toUpperCase().contains("SERIAL")) {
                        serialNo = line.split(":")[1].trim();
                        break;
                    }
                }

                Log.d("TSC_SERIAL", serialNo);

                // Save serial

            } catch (Exception e) {
                Log.e("TSC_ERROR", e.getMessage(), e);
            }
        }).start();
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

//    public interface PrinterConnection {
//        void isPrinterConnectedSuccessfully(boolean isPrinterConnected);
//    }


    public static class GenerateDocketBookingSlip extends AsyncTask<Void, Void, String> {
        private ProgressDialog progressDialog;
        private String jsonStickerPkts, docketNo, dwbDate, fromBrn, toBrn, cnor,sticker_type;
        private WeakReference<Activity> ref;

        public GenerateDocketBookingSlip(String sticker_type,String docketNo, String dwbDate, String fromBrn,
                                         String toBrn, String cnor, String jsonStickerPkts,
                                         Activity activity) {
            this.jsonStickerPkts = jsonStickerPkts;
            this.docketNo = docketNo;
            this.dwbDate = dwbDate;
            this.fromBrn = fromBrn;
            this.toBrn = toBrn;
            this.cnor = cnor;
            this.sticker_type = sticker_type;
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
                //String method = MethodsConstants.METHOD_PRINTING_STICKERS;
                //String method = MethodsConstants.METHOD_PRINTING_STICKERS_VERTICAL;
                String method = MethodsConstants.METHOD_Sticker_Print_Mobile_Vertical_print_Type;
                String nameSpace = Util.NameSpace();
                HashMap<String, String> inputParams = new HashMap<>();
                inputParams.put("dwb_no", docketNo);
                inputParams.put("dwb_dt", dwbDate);
                inputParams.put("cnor", cnor);
                inputParams.put("from", fromBrn);
                inputParams.put("to", toBrn);
//                inputParams.put("Printer_SR_NO", address);
                // This is json object Format
                // [{"sticker_no":"5000064090","pkgs":"1/2"},{"sticker_no":"5000064012","pkgs":"2/2"}]
                inputParams.put("json_sticker_pkgs", jsonStickerPkts);
                inputParams.put("stk_Print_Type", sticker_type);
                Log.d(TAG, "inputParamsPrint===>: " + inputParams.toString());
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
                // Below toast is temporarily commented
                Log.e(TAG, "Error: " + e.getMessage());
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
            int pos =0;
            for (String printerLang : printLangList) {
                if (!printerLang.isEmpty()) {
                    String printFormat = printerLang.replaceAll("n\\s+", "");
                    String printThis = printFormat + "\r\n";
                    /*String printThis = "<xpml><page quantity='0' pitch='76.2 mm'></xpml>SIZE 72 mm, 76.2 mm\n" +
                            " GAP 3mm, 0mm\n" +
                            " DIRECTION 0,0\n" +
                            " REFERENCE 0,0\n" +
                            " OFFSET 0 mm\n" +
                            " D8\n" +
                            " SET PEEL OFF\n" +
                            " SET CUTTER OFF\n" +
                            " SET PARTIAL_CUTTER OFF\n" +
                            " <xpml></page></xpml><xpml><page quantity='1' pitch='76.2 mm'></xpml>SET TEAR ON\n" +
                            " CLS\n" +
                            " BARCODE 545,520,\"128\",160,0,180,4,8,\"TE2641840880\"\n" +
                            " CODEPAGE 1252\n" +
                            " TEXT 554,100,\"0\",180,10,10,\"CNOR:\"\n" +
                            " TEXT 554,250,\"0\",180,13,13,\"FROM:\"\n" +
                            " TEXT 554,198,\"0\",180,13,13,\"TO:\"\n" +
                            " TEXT 450,250,\"0\",180,13,13,\"XGGB\"\n" +
                            " TEXT 460,198,\"0\",180,13,13,\"XMDS\"\n" +
                            " TEXT 340,198,\"0\",180,13,13,\"600001\"\n" +
                            " TEXT 200,198,\"0\",180,13,13,\"ODA\"\n" +
                            " BARCODE 9,336,\"128\",100,0,270,2,8,\"TE2641840880\"\n" +
                            " TEXT 554,147,\"0\",180,10,10,\"INV NO:\"\n" +
                            " TEXT 447,147,\"0\",180,11,10,\"test\"\n" +
                            " TEXT 452,100,\"0\",180,10,9,\"7 MED INDIA PRIVATE\"\n" +
                            " TEXT 175,50,\"0\",180,8,8,\"00:19:0E:A3:DA:3B\"\n" +
                            " TEXT 554,301,\"0\",180,13,13,\"DWB NO:\"\n" +
                            " TEXT 554,348,\"0\",180,10,10,\"PKT NO:\"\n" +
                            " TEXT 280,250,\"0\",180,10,10,\"16-Feb-2024\"\n" +
                            " TEXT 214,348,\"0\",180,10,10,\"1/1\"\n" +
                            " TEXT 437,348,\"0\",180,10,10,\"TE2*****0880\"\n" +
                            " TEXT 400,301,\"0\",180,13,13,\"314000048924\"\n" +
                            " \n" +
                            " PRINT 1,1\n" +
                            " <xpml></page></xpml><xpml><end/></xpml>\n";*/

                    /* Box Sticker printing
                    String printThis = "<xpml><page quantity='0' pitch='76.2 mm'></xpml>SIZE 72 mm, 76.2 mm\n" +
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
                            "BARCODE 535,520,\"128\",90,0,180,4,8,\"TE4949380225\"\n" +
                            "CODEPAGE 1252\n" +
                            "TEXT 554,175,\"0\",180,10,10,\"CNEE:\"\n" +
                            "TEXT 554,325,\"0\",180,10,10,\"FROM:\"\n" +
                            "TEXT 340,325,\"0\",180,10,10,\"TO:\"\n" +
                            "TEXT 452,325,\"0\",180,10,10,\"XSID\"\n" +
                            "TEXT 290,325,\"0\",180,10,10,\"XEKM\"\n" +
                            "TEXT 554,275,\"0\",180,10,10,\"CNEE CODE:\"\n" +
                            "TEXT 405,275,\"0\",180,10,10,\"1111111\"\n" +
                            "TEXT 554,225,\"0\",180,10,10,\"RE CARTOON N0:\"\n" +
                            "TEXT 340,225,\"0\",180,10,10,\"23345667\"\n" +
                            "BARCODE 9,425,\"128\",91,0,270,2,4,\"TE4949380225\"\n" +
                            "TEXT 452,175,\"0\",180,10,9,\"ROYAL ENFIELD \"\n" +
                            "TEXT 554,375,\"0\",180,10,10,\"DWB NO:\"\n" +
                            "TEXT 554,425,\"0\",180,10,10,\"PKT NO:\"\n" +
                            "TEXT 280,375,\"0\",180,10,10,\"03-APR-2018\"\n" +
                            "TEXT 214,425,\"0\",180,10,10,\"3/3\"\n" +
                            "TEXT 437,425,\"0\",180,10,10,\"4949380225\"\n" +
                            "TEXT 440,375,\"0\",180,10,10,\"611234293\"\n" +
                            "BARCODE 535,130,\"128\",90,0,180,4,8,\"TE4949380225\"\n" +
                            "\n" +
                            "PRINT 1,1\n" +
                            "<xpml></page></xpml><xpml><end/></xpml>\n";*/
                    Log.d(TAG, "onPageFinished: LANG==> " + printerLang);
                    int noOfCopies = 1;

                    BluetoothSocket socket = App.getPrinterConnectivity().getMmSocket();
                    Handler handler = App.getPrinterConnectivity().getmConnectivityHandler();
                    //Log.d(TAG, "onPageFinished: ========> socket: " + socket + ", handler: " + handler);
                    new BluetoothPrintingService(App.getContext(), handler, socket, printThis.getBytes(), noOfCopies);
                    //PrintStickerWiseListActivity call = new PrintStickerWiseListActivity();
                    //call.setAdapterChange(pos);
                    pos++;
                } else {
                    Toast.makeText(ref.get(), "No printer language found!", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}
