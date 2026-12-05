package com.tciexp.ba.commons;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.printing.bluetooth.booking_slip.BluetoothPrintingService;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;

public class PrinterConnectivity {
    private static final String TAG = "PrinterConnectivity";
    private Context context;
    private BluetoothAdapter bAdapter;
    public static InputStream bInputStream;
    public static OutputStream bOutputStream;
    /**
     * mmSocket is null until initalized through ConnectThread
     */
    private BluetoothSocket mmSocket = null;
    private ConnectThread connectThread;
    private Handler mConnectivityHandler, uiThreadHandler;
//    private PrinterConnection mPrintCallback;

    private static final int REQUEST_CONNECT_DEVICE_SECURE = 1;
    private static final int MESSAGE_ERROR_CONNECTING = 3;
    private static PrinterConnectivity INSTANCE = null;

    public static PrinterConnectivity getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (PrinterConnectivity.class) {
                if (INSTANCE == null) {
                    INSTANCE = new PrinterConnectivity(context);
                }
            }
        }
        return INSTANCE;
    }

    public PrinterConnectivity(Context context) {
        this.context = context;
        this.uiThreadHandler = new Handler(context.getMainLooper());
        this.bAdapter = BluetoothAdapter.getDefaultAdapter();

        mConnectivityHandler = new Handler() {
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
                    String errorMsg = "Please make sure Printer's Bluetooth is On";
                    Toast.makeText(App.getContext(), errorMsg, Toast.LENGTH_SHORT).show();
                } else {
                    String errorMsg = "An Error occured while printing.";
                    Toast.makeText(App.getContext(), errorMsg, Toast.LENGTH_SHORT).show();
                }
            }
        };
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
                Method m = device.getClass().getMethod("createRfcommSocket", new Class[]{int.class});
                tmp = (BluetoothSocket) m.invoke(device, 1);
            } catch (Exception e) {
                Log.e(TAG, "Socket's create() method failed", e);
            }
            mmSocket = tmp;
        }

        public void run() {
            // Cancel discovery because it otherwise slows down the connection.
            bAdapter.cancelDiscovery();

            try {
                // Connect to the remote device through the socket. This call blocks
                // until it succeeds or throws an exception.
                mmSocket.connect();
            } catch (IOException connectException) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Log.e("PRINT ERROR ", "Connect Thread: ===> 2");
                        //                       CRMAlertBox alert = new CRMAlertBox(getActivity());
                        String blutoothError = context.getResources().getString(R.string.printing_blutooth_error);
                        Toast.makeText(context, blutoothError, Toast.LENGTH_LONG).show();
/*                        alert.setMessage(blutoothError);
                        alert.setCanceledOnTouchOutside(false);
                        alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        });
                        alert.show();*/
                        // Update Activity that printer not connected
                        App.getPrintCallBack().isPrinterConnectedSuccessfully(false);
                    }
                });
                Log.e(TAG, "Could not close the client socket", connectException);
                // Unable to connect; close the socket and return.
//                try {
//                    mmSocket.close();
//                } catch (IOException closeException) {
//                    Log.e(TAG, "Could not close the client socket", closeException);
//                }
                return;
            }

            // The connection attempt succeeded. Perform work associated with
            // the connection in a separate thread.
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(context, "Printer Connected Successfully", Toast.LENGTH_LONG).show();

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

    public void setConnectThread(BluetoothDevice device) {
        new ConnectThread(context, device).start();
    }

    public void releaseResources() {
        try {
            // Close input stream
            if (getbInputStream() != null) getbInputStream().close();
            setbInputStream(null);

            // Close output stream
            if (getbOutputStream() != null) getbOutputStream().close();
            setbOutputStream(null);

            // Close the socket connection to disconnect device
            if (mmSocket != null) mmSocket.close();
            mmSocket = null;
        } catch (IOException e) {
            Toast.makeText(context, "Could not close the client socket" + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Could not close the client socket", e);
        }

        mConnectivityHandler = null;
        uiThreadHandler = null;
        bAdapter = null;
        connectThread = null;
        INSTANCE = null;
    }

    private void runOnUiThread(Runnable r) {
        uiThreadHandler.post(r);
    }


    public BluetoothAdapter getbAdapter() {
        return bAdapter;
    }

    public BluetoothSocket getMmSocket() {
        // NOTE:: Socket can be null, if null call @setConnectThread()
        return mmSocket;
    }

    public Handler getmConnectivityHandler() {
        return mConnectivityHandler;
    }


    /**
     * Printer Input and Output Streams
     */
    public static InputStream getbInputStream() {
        return bInputStream;
    }

    public static void setbInputStream(InputStream bInputStream) {
        PrinterConnectivity.bInputStream = bInputStream;
    }

    public static OutputStream getbOutputStream() {
        return bOutputStream;
    }

    public static void setbOutputStream(OutputStream bOutputStream) {
        PrinterConnectivity.bOutputStream = bOutputStream;
    }
}