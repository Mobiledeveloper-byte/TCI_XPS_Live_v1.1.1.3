package com.tciexp.ba.tcixps.delevery;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.printing.bluetooth.booking_slip.LivePrintBookingSlip;
import com.tciexp.ba.printing.usb.UsbConnectivity;

/**
 * Created by IT_NAVDEEP on 4/22/2017.
 */

public class PrintingRecieptSubMenu extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.transaction_submenu);

        // Getting extras from MainMenu_VBA
        Intent intent = getIntent();
        final String branchCode = intent.getStringExtra("brnch_cde");

        ListView printMenuList = (ListView) findViewById(R.id.rs_listViewid_sublist_012_rahul_101);
        TextView heading = (TextView) findViewById(R.id.tranc_head);
        heading.setText(getResources().getString(R.string.booking_receipt_heading));

        String[] printOptions = {"VIA BLUETOOTH", "VIA USB"};
        ArrayAdapter<String> printingOptionsSubmenu = new ArrayAdapter<String>(PrintingRecieptSubMenu.this, R.layout.list_text_layout, printOptions);
        printMenuList.setAdapter(printingOptionsSubmenu);

        printMenuList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    Intent bluetooth = new Intent(PrintingRecieptSubMenu.this, LivePrintBookingSlip.class);
                    bluetooth.putExtra("brnch_cde", branchCode);
                    startActivity(bluetooth);
                } else if (position == 1) {
                    Intent usb = new Intent(PrintingRecieptSubMenu.this, UsbConnectivity.class);
                    startActivity(usb);
                }
            }
        });
    }
}
