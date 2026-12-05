package com.tciexp.ba.printing.usb;

import android.app.Activity;
import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.util.Util;

import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 4/22/2017.
 */

public class UsbConnectivity extends Activity {
    private final String TAG = "UsbConnectivity";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.usb_printing);

        discoverPrinter();
    }

    private void discoverPrinter() {
        UsbManager usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> usbDevice = usbManager.getDeviceList();
        // NOTE: change device(PRINTER) name below
        UsbDevice usbPrinter = usbDevice.get("deviceName");

        connectPrinterAndSend(usbPrinter);

        Util.showAlertMessage(UsbConnectivity.this, "Discovered USB devices:: ",  usbDevice.toString(), 0);

        /*CRMAlertBox alert = new CRMAlertBox(this);
        alert.setMessage("USB DEVICES \n"+ usbDevice.toString());
        alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        alert.show();*/

        Log.d(TAG, "discoverPrinter: " + usbDevice.toString());
    }

    private void printerUsbConnectivity() {
        UsbManager manager = (UsbManager) getSystemService(Context.USB_SERVICE);
//        UsbAccessory accessory = (UsbAccessory) intent.getParcelableExtra(UsbManager.EXTRA_ACCESSORY);
    }

    private void connectPrinterAndSend(UsbDevice usbDevice) {

    }
}