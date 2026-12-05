package com.tciexp.ba.activity;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.tciexp.ba.R;
import com.tciexp.ba.commons.App;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.user.ba.pickup.PrintStickerFragment;
import com.tciexp.ba.user.ba.pickup.PrintStickerWiseListActivity;
import com.tciexp.ba.user.ba.pickup.box_sticker_printing.PrintBoxScanStickerFragment;
import com.tciexp.ba.user.ba.pickup.model.PrintSoftStickersListModel;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

public class Booking_QR extends AppCompatActivity {

    private ImageButton btnScanQr;
    private static TextView tvResultMessage;


    private Button printAllStickers, btn_print_selected_stickers, btn_usb_Print;
    private ArrayList<PrintSoftStickersListModel> stickerDtlList;
    public ArrayList<PrintSoftStickersListModel> stickerDtlListValue = new ArrayList<>();
    private static final int REQUEST_CONNECT_DEVICE_SECURE = 1;

    private static final String ACTION_USB_PERMISSION = "com.example.USB_PERMISSION";
    //    end //
    private PrintStickerWiseListActivity.PrintStickerAdapter adapter;
    private ProgressDialog pd;
    private static final UUID MY_UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    EditText edt_scan_dwb;
    /* ---------------- Bluetooth Variables ---------------- */

    private BluetoothAdapter mBluetoothAdapter;
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothSocket bluetoothSocket;
    private BluetoothDevice bluetoothDevice;

    private static final int REQUEST_ENABLE_BT = 101;
    private Handler handler = new Handler();
    private Runnable runnable;
    private boolean isPrinterConnected = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_qr);

        btnScanQr = findViewById(R.id.ScanQr);
        tvResultMessage = findViewById(R.id.tvResultMessage);
        btn_usb_Print = findViewById(R.id.btn_box_printer_connectivity);
        edt_scan_dwb = findViewById(R.id.edt_scan_dwb);


        registerRcvrForPrinterStateChange();

        /* -------- Bluetooth Initialize -------- */

        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        if (mBluetoothAdapter == null) {
            Toast.makeText(this,
                    "Bluetooth not supported",
                    Toast.LENGTH_LONG).show();
        }

        btnScanQr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startQrScan();
            }
        });


        /* -------- Printer Button -------- */

        btn_usb_Print.setOnClickListener(v -> {

            if (mBluetoothAdapter == null) {
                Toast.makeText(this,
                        "Bluetooth not available",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!mBluetoothAdapter.isEnabled()) {

                Intent enableBt =
                        new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);

                startActivityForResult(enableBt, 100);

            } else {

                showPrinterList();

            }
        });


        /* -------- Auto Scan Input -------- */
        edt_scan_dwb.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {

                if (runnable != null) handler.removeCallbacks(runnable);

                runnable = () -> {

                    String value = s.toString().trim();

                    if (!value.isEmpty()) {

                        if (!isPrinterConnected) {
                            Toast.makeText(Booking_QR.this,
                                    "Connect printer first",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        callPrintAPI(value);
                        edt_scan_dwb.setText("");
                    }
                };

                handler.postDelayed(runnable, 500);
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });
    }

    /* ---------------- SHOW BLUETOOTH PRINTER LIST ---------------- */

    /* -------- Show Printer List -------- */
    private void showPrinterList() {

        Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();

        if (pairedDevices.size() > 0) {

            String[] names = new String[pairedDevices.size()];
            BluetoothDevice[] devices = new BluetoothDevice[pairedDevices.size()];

            int i = 0;
            for (BluetoothDevice device : pairedDevices) {
                names[i] = device.getName();
                devices[i] = device;
                i++;
            }

            new AlertDialog.Builder(this)
                    .setTitle("Select Printer")
                    .setItems(names, (dialog, which) -> connectToDevice(devices[which]))
                    .show();

        } else {
            Toast.makeText(this, "No paired devices found", Toast.LENGTH_SHORT).show();
        }
    }

    /* ---------------- CONNECT PRINTER ---------------- */

    private void connectPrinter() {

        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
            return;
        }

        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();

        if (pairedDevices.size() > 0) {

            for (BluetoothDevice device : pairedDevices) {

                // 👉 Change name according to your TSC printer name
                if (device.getName().toUpperCase().contains("TSC")) {

                    bluetoothDevice = device;
                    connectToDevice(device);
                    return;
                }
            }

            Toast.makeText(this, "TSC Printer not found", Toast.LENGTH_SHORT).show();

        } else {
            Toast.makeText(this, "No paired devices found", Toast.LENGTH_SHORT).show();
        }
    }

    private void connectToDevice(BluetoothDevice device) {

        new Thread(() -> {
            try {
                bluetoothSocket = device.createRfcommSocketToServiceRecord(MY_UUID);
                bluetoothSocket.connect();

                // ✅ SET FLAG
                isPrinterConnected = true;

                // ✅ PASS SOCKET TO FRAGMENT
                PrintBoxScanStickerFragment.setSocket(bluetoothSocket);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Printer Connected", Toast.LENGTH_SHORT).show();

                    // ✅ Enable scan after connection (optional but best)
                    edt_scan_dwb.setEnabled(true);
                });

            } catch (Exception e) {
                e.printStackTrace();

                // ❌ SET FLAG FALSE
                isPrinterConnected = false;

                runOnUiThread(() -> {
                    Toast.makeText(this, "Connection Failed", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }



    /* -------- Print Data -------- */
    private void printData(String data) {
        try {

            if (bluetoothSocket == null || !bluetoothSocket.isConnected()) {
                Toast.makeText(this, "Printer not connected", Toast.LENGTH_SHORT).show();
                return;
            }

            OutputStream os = bluetoothSocket.getOutputStream();
            os.write(data.getBytes());
            os.flush();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Print Failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void startPrintingService(ArrayList<String> list) {

        try {

            if (bluetoothSocket == null || !bluetoothSocket.isConnected()) {
                Toast.makeText(this, "Connect printer first", Toast.LENGTH_SHORT).show();
                return;
            }

            OutputStream os = bluetoothSocket.getOutputStream();

            for (String data : list) {
                os.write(data.getBytes());
            }

            os.flush();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing Error", Toast.LENGTH_SHORT).show();
        }
    }
    /* -------- API Call -------- */
    private void callPrintAPI(String dwbNo) {

        try {
            String bkgBrn = Util.getStringPreferences(this,
                    Util.PREFS_SESSION_BRANCH_CODE, "");

            String baCode = Util.getStringPreferences(this,
                    Util.PREFS_SESSION_BA_CODE, "");

            JSONArray array = new JSONArray();
            JSONObject obj = new JSONObject();
            obj.put("box_no", dwbNo);
            array.put(obj);

            String imei = Util.getStringPreferences(this,
                    Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");

            String sim = Util.getStringPreferences(this,
                    Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");

            new PrintBoxScanStickerFragment.StickerPrintBoxAsync(
                    imei, sim, bkgBrn, baCode, "",
                    array.toString(), "", "", this
            ).execute();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // ---------------- QR SCAN ----------------
    private void startQrScan() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES);
        integrator.setPrompt("Scan QR Code");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.initiateScan();
    }

    /* -------- Activity Result -------- */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_ENABLE_BT && resultCode == RESULT_OK) {
            showPrinterList();
        }

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);

        if (result != null && result.getContents() != null) {
            edt_scan_dwb.setText(result.getContents());
        }

        if (result != null) {
            if (result.getContents() == null) {
                Toast.makeText(this, "Scan Cancelled", Toast.LENGTH_SHORT).show();
            } else {
                String qrValue = result.getContents();
                Log.d("QR_VALUE", qrValue);

                // Call API after scan
                new BookQR(this, qrValue).execute();
            }
        }

    }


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

    /* -------- Cleanup -------- */
    @Override
    protected void onDestroy() {
        super.onDestroy();

        try {
            if (bluetoothSocket != null) {
                bluetoothSocket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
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
                ((App) Booking_QR.this.getApplication()).setPrinterConnected(false);
            } else if (BluetoothDevice.ACTION_ACL_CONNECTED.equals(action)) {
                // Added on ::  TODO: 9/11/2018
                ((App) Booking_QR.this.getApplication()).setPrinterConnected(true);
            }
        }
    };

     // ------------- BACKEND CALL --------------- //
    private static class BookQR extends AsyncTask<Void, Void, String> {

        private static final String NAMESPACE = "http://tempuri.org/";
        private static final String METHOD = MethodsConstants.METHOD_ECOM_BARCODE_BOOKING;

        private final Context context;
        private final String barcode;
        private ProgressDialog pDialog;

        BookQR(Context context, String barcode) {
            this.context = context;
            this.barcode = barcode;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pDialog = new ProgressDialog(context);
            pDialog.setMessage("Validating QR...");
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                SoapObject soapObject = new SoapObject(NAMESPACE, METHOD);

                soapObject.addProperty("Branch_code",
                        Util.getStringPreferences(
                                context,
                                Util.PREFS_SESSION_BRANCH_CODE,
                                ""
                        ));

                soapObject.addProperty("ba_code",
                        Util.getStringPreferences(
                                context,
                                Util.PREFS_SESSION_BA_CODE,
                                ""
                        ));

                soapObject.addProperty("bar_code", barcode);

                SoapSerializationEnvelope envelope =
                        new SoapSerializationEnvelope(SoapEnvelope.VER11);
                envelope.dotNet = true;
                envelope.setOutputSoapObject(soapObject);

                HttpTransportSE httpTransport =
                        new HttpTransportSE(Util.TestURL(context));

                httpTransport.call(NAMESPACE + METHOD, envelope);

                SoapObject response = (SoapObject) envelope.bodyIn;
                return response.getProperty(0).toString();

            } catch (Exception e) {
                Log.e("API_ERROR", e.getMessage(), e);
                return "";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            pDialog.dismiss();

            try {
                JSONObject jsonObject = new JSONObject(result);

                String message = jsonObject.optString("MESSAGE", "");
                String flag = jsonObject.optString("FLAG");

                // Show message in UI
                tvResultMessage.setVisibility(View.VISIBLE);
                tvResultMessage.setText(message);

                if ("SUCCESS".equalsIgnoreCase(flag)) {
                    tvResultMessage.setTextColor(
                            context.getResources().getColor(android.R.color.holo_green_dark)
                    );
                } else {
                    tvResultMessage.setTextColor(
                            context.getResources().getColor(android.R.color.holo_red_dark)
                    );
                }

            } catch (Exception e) {
                tvResultMessage.setVisibility(View.VISIBLE);
                tvResultMessage.setText("Response parsing error");
                tvResultMessage.setTextColor(
                        context.getResources().getColor(android.R.color.holo_red_dark)
                );
            }
        }

    }

}


