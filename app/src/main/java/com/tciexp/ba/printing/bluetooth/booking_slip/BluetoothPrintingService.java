package com.tciexp.ba.printing.bluetooth.booking_slip;

import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.PrinterConnectivity;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Created by IT_NAVDEEP on 4/17/2017.
 */

public class BluetoothPrintingService {
    private static final String TAG = "BluetoothPrintingServce";
    private Handler mHandler; // handler that gets info from Bluetooth service
    private Context context;

    public BluetoothPrintingService(Context context, Handler mHandler, BluetoothSocket socket, byte[] bytes, int noOfPrints) {
        this.mHandler = mHandler;
        this.context = context;
        ConnectedThread connectedThread = new ConnectedThread(socket);
        connectedThread.start();
        for (int i = 0; i < noOfPrints; i++) {
            connectedThread.write(bytes);
        }
    }

    // Defines several constants used when transmitting messages between the
    // service and the UI.
    public interface MessageConstants {
        public static final int MESSAGE_READ = 0;
        public static final int MESSAGE_WRITE = 1;
        public static final int MESSAGE_TOAST = 2;
        public static final int MESSAGE_PRINT = 3;
        // ... (Add other message types here as needed.)
    }

    public class ConnectedThread extends Thread {
        private final BluetoothSocket mmSocket;
        private Handler mainHandler;
//        private final InputStream mmInStream;
//        private final OutputStream mmOutStream;
        private byte[] mmBuffer; // mmBuffer store for the stream

        public ConnectedThread(BluetoothSocket socket) {
            mmSocket = socket;
            InputStream tmpIn = null;
            OutputStream tmpOut = null;
            mainHandler = new Handler(context.getMainLooper());

            // Get the input and output streams; using temp objects because
            // member streams are final.
            try {
                tmpIn = socket.getInputStream();
            } catch (IOException e) {
                Log.e(TAG, "Error occurred when creating input stream", e);
            }
            try {
                tmpOut = socket.getOutputStream();
            } catch (IOException e) {
                Log.e(TAG, "Error occurred when creating output stream", e);
            }
//            mmInStream = tmpIn;
//            mmOutStream = tmpOut;
            PrinterConnectivity.setbInputStream(tmpIn);
            PrinterConnectivity.setbOutputStream(tmpOut);
        }

        public void run() {
            mmBuffer = new byte[1024];
            int numBytes; // bytes returned from read()

            // Keep listening to the InputStream until an exception occurs.
            while (true) {
                try {
                    // Read from the InputStream.
                    numBytes = PrinterConnectivity.getbInputStream().read(mmBuffer);
                    // Send the obtained bytes to the UI activity.
                    Message readMsg = mHandler.obtainMessage(
                            MessageConstants.MESSAGE_READ, numBytes, -1,
                            mmBuffer);
                    readMsg.sendToTarget();
                } catch (IOException e) {
                    Log.d(TAG, "Input stream was disconnected", e);
                    break;
                }
            }
        }

        // Call this from the main activity to send data to the remote device.
        public void write(byte[] bytes) {
            try {
                PrinterConnectivity.getbOutputStream().write(bytes);

                // Share the sent message with the UI activity.
                Message writtenMsg = mHandler.obtainMessage(
                        MessageConstants.MESSAGE_WRITE, -1, -1, mmBuffer);
                writtenMsg.sendToTarget();

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(context, "Printing..", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException e) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        String blutoothError = context.getResources().getString(R.string.printing_blutooth_error);
                        Toast.makeText(context, blutoothError, Toast.LENGTH_LONG).show();

                        Log.e("PRINT ERROR ", "BLUETOOTH PRINT SERVICE: ===> 3");
//                        CRMAlertBox alert = new CRMAlertBox(context);
//                        alert.setMessage(blutoothError);
//                        alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
//                            @Override
//                            public void onClick(DialogInterface dialog, int which) {
//                                dialog.dismiss();
//                            }
//                        });
//                        alert.show();
                    }
                });
                Log.e(TAG, "Error occurred when sending data", e);

                // Send a failure message back to the activity.
                Message writeErrorMsg =
                        mHandler.obtainMessage(MessageConstants.MESSAGE_TOAST);
                Bundle bundle = new Bundle();
                bundle.putString("toast",
                        "Couldn't send data to the other device");
                writeErrorMsg.setData(bundle);
                mHandler.sendMessage(writeErrorMsg);
            }
        }

        // Call this method from the main activity to shut down the connection.
        public void cancel() {
            try {
                mmSocket.close();
            } catch (IOException e) {
                Log.e(TAG, "Could not close the connect socket", e);
            }
        }

        public void runOnUiThread(Runnable r) {
            mainHandler.post(r);
        }
    }
}
