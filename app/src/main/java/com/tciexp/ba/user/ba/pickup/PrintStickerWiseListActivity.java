package com.tciexp.ba.user.ba.pickup;

import android.app.ActionBar;
//import android.app.FragmentManager;
//import android.app.FragmentTransaction;
import android.app.Activity;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.App;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.commons.PrinterConnection;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.user.ba.pickup.model.PrintSoftStickersListModel;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;

import static android.text.TextUtils.isEmpty;

/**
 * Created by IT_NAVDEEP on 6/26/2018.
 */

public class PrintStickerWiseListActivity extends FragmentActivity implements View.OnClickListener, PrinterConnection {
    private static final String TAG = "PrintStickerWiseList";
    private Button printAllStickers, btn_print_selected_stickers, btn_usb_Print;
    private ArrayList<PrintSoftStickersListModel> stickerDtlList;
    public ArrayList<PrintSoftStickersListModel> stickerDtlListValue = new ArrayList<>();
    private static final int REQUEST_CONNECT_DEVICE_SECURE = 1;
    //    private boolean isPrinterConnected;
//    make new var date 20 dec
    private UsbManager usbManager;
    private UsbDevice printerDevice;
    private PendingIntent permissionIntent;
    private static final String ACTION_USB_PERMISSION = "com.example.USB_PERMISSION";
    //    end //
    private PrintStickerAdapter adapter;
    private PrintStickerFragment frag;
    private ProgressDialog pd;
    private ProgressDialog printAllPd;
    private ProgressDialog printOneStickerPd;
    private ImageButton resetBtn;
    private LinearLayout ll_selected_view;
    private EditText et_to_selected_rang, et_from_selected_rang;
    private boolean selectedItemPrint;
    public int listSizeValue;
    ListView stickerListview;
    public SwipeRefreshLayout swipeRefresh;
    String docketNo;
    private Spinner spin_sticker_type;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.generic_listview);

        stickerListview = findViewById(R.id.generic_listview);
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) stickerListview.getLayoutParams();
        params.setMargins(10, 0, 10, 80);

        resetBtn = findViewById(R.id.ibtn_generic_titlebar);
        resetBtn.setVisibility(View.VISIBLE);
        resetBtn.setOnClickListener(this);

        btn_print_selected_stickers = findViewById(R.id.btn_print_selected_stickers);
        btn_print_selected_stickers.setOnClickListener(this);
        btn_print_selected_stickers.setVisibility(View.VISIBLE);

        ll_selected_view = findViewById(R.id.ll_selected_view);
        et_to_selected_rang = findViewById(R.id.et_to_selected_rang);
        et_from_selected_rang = findViewById(R.id.et_from_selected_rang);

        printAllStickers = findViewById(R.id.btn_print_all_stickers);
        btn_usb_Print = findViewById(R.id.usb);
        printAllStickers.setOnClickListener(this);

        /*changes by operation team to hide print all stickers on 8-july-25(Dev)
          setVisibility(View.VISIBLE)*/
        printAllStickers.setVisibility(View.GONE);

        spin_sticker_type = findViewById(R.id.spin_sticker_type);
        spin_sticker_type.setVisibility(View.VISIBLE);

        swipeRefresh = findViewById(R.id.swipeRefresh);
        swipeRefresh.setColorSchemeResources(R.color.red);

        Intent extras = getIntent();
        docketNo = extras.getStringExtra("docketNo");
        new GetStickerFromDbAsync(PrintStickerWiseListActivity.this, docketNo, false).execute();

        ActionBar actionBar = getActionBar();
        setCustomActionBar(actionBar);

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        permissionIntent = PendingIntent.getBroadcast(this, 0, new Intent(ACTION_USB_PERMISSION), 0);


        //renderViews(stickerDtlListValue);

        registerRcvrForPrinterStateChange();
//        registerRcvrForPrinterStateChanges();

        new GetStickerSize(PrintStickerWiseListActivity.this).execute();

        /*btn_usb_Print.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleUSBClick();
            }
        });

        logConnectedUsbDevices();*/

        setAction();
    }

    private void handleUSBClick() {
        if (printerDevice != null) {
            usbManager.requestPermission(printerDevice, permissionIntent);
        } else {
            Toast.makeText(this, "No USB printer connected", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupUSB() {
        findAndConnectUSBPrinter();
    }

    private void findAndConnectUSBPrinter() {
        for (UsbDevice device : usbManager.getDeviceList().values()) {
            if (isTSCPrinter(device)) {
                printerDevice = device;
                usbManager.requestPermission(printerDevice, permissionIntent);
                break;
            }
        }
    }

    private boolean isTSCPrinter(UsbDevice device) {

        Log.d("USB_TEST", "Vendor ID: " + device.getVendorId() + ", Product ID: " + device.getProductId());
        return device.getVendorId() == 4611 && device.getProductId() == 628;
    }

    private void logConnectedUsbDevices() {
        UsbManager usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();

        for (UsbDevice device : deviceList.values()) {
            Log.d("UsbDevice", "Device Name: " + device.getDeviceName());
            Log.d("UsbDevice", "Vendor ID: " + device.getVendorId());
            Log.d("UsbDevice", "Product ID: " + device.getProductId());
        }
    }


    public void startStickerFragment() {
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
                    Util.customToastView(PrintStickerWiseListActivity.this, "RESET Printing");
                    //Toast.makeText(PrintStickerWiseListActivity.this, "RESET printing", Toast.LENGTH_SHORT).show();
                }
            }
        }, 20000);

        FragmentManager mgr = getSupportFragmentManager();         //getSupport();
        FragmentTransaction ft = mgr.beginTransaction();
        frag = (PrintStickerFragment) mgr.findFragmentByTag("stickerFrag");
        frag = null;
        frag = new PrintStickerFragment();
        ft.add(frag, "stickerFrag");
        ft.commit();
    }

    private void setAction() {
        et_from_selected_rang.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                String val = String.valueOf(charSequence);
                if (val.equals("0") || val.equals(0)) {
                    et_from_selected_rang.setText("");
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
                //Log.d("arraySize==>", String.valueOf(listSizeValue));
                try {
                    if ((1 <= Integer.parseInt(editable.toString()) && Integer.parseInt(editable.toString()) <= listSizeValue) && !et_from_selected_rang.getText().toString().trim().equals("")) {
                        if (!isEmpty(et_to_selected_rang.getText().toString().trim()) && (1 <= Integer.parseInt(et_to_selected_rang.getText().toString().trim()) && Integer.parseInt(et_from_selected_rang.getText().toString().trim()) <= Integer.parseInt(et_to_selected_rang.getText().toString().trim()))) {
                            adapter.getFilter().filter(et_from_selected_rang.getText().toString().trim() + "," + et_to_selected_rang.getText().toString().trim());
                            stickerListview.setVisibility(View.VISIBLE);
                            printAllStickers.setVisibility(View.VISIBLE);
                            printAllStickers.setText("Print Partial");
                        } else {
                            stickerListview.setVisibility(View.GONE);
                            printAllStickers.setVisibility(View.GONE);
                            Util.customToastView(PrintStickerWiseListActivity.this, "Please enter To value greater then or equal to 1 and less then To value!");
                            //Toast.makeText(PrintStickerWiseListActivity.this,"Please enter To value greater then or equal to 2 and less then To value!",Toast.LENGTH_LONG).show();
                        }

                    } else {
                        stickerListview.setVisibility(View.GONE);
                        printAllStickers.setVisibility(View.GONE);
                        Util.customToastView(PrintStickerWiseListActivity.this, "Please enter greater than or equal 1 and less then " + String.valueOf(listSizeValue));
                        //Toast.makeText(PrintStickerWiseListActivity.this,"Please enter greater than or equal 2 and less then "+String.valueOf(listSizeValue),Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    e.toString();
                }

            }
        });

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                validateRange();
            }
        };

        et_from_selected_rang.addTextChangedListener(watcher);
        et_to_selected_rang.addTextChangedListener(watcher);


        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefresh.setRefreshing(false);
                stickerDtlListValue.clear();
                ll_selected_view.setVisibility(View.GONE);
                et_from_selected_rang.setText("");
                et_to_selected_rang.setText("");
                new GetStickerFromDbAsync(PrintStickerWiseListActivity.this, docketNo, false).execute();
            }
        });
    }

    private void validateRange() {
        try {
            String fromStr = et_from_selected_rang.getText().toString().trim();
            String toStr = et_to_selected_rang.getText().toString().trim();

            if (fromStr.isEmpty() || toStr.isEmpty()) return;

            int fromVal = Integer.parseInt(fromStr);
            int toVal = Integer.parseInt(toStr);

            if (fromVal < 1 || toVal < 1 ||
                    fromVal > listSizeValue || toVal > listSizeValue) {

                Util.customToastView(this,
                        "Values must be between 1 and " + listSizeValue);
                return;
            }

            if (fromVal > toVal) {
                Util.customToastView(this,
                        "From value should be less than or equal to To");
                return;
            }

            int totalItems = toVal - fromVal + 1;

            // 20 allowed
            if (totalItems > 20) {

                Util.customToastView(this,
                        "Maximum 20 items allowed at a time");

                et_to_selected_rang.setText("");

                return;
            }

            adapter.getFilter().filter(fromVal + "," + toVal);
            stickerListview.setVisibility(View.VISIBLE);
            printAllStickers.setVisibility(View.VISIBLE);
            printAllStickers.setText("Print Partial");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }




    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_print_all_stickers:
                printAllPd = new ProgressDialog(PrintStickerWiseListActivity.this);
                printAllPd.setCancelable(false);
                printAllPd.setMessage("Printing All Stickers..");
                printAllPd.setCanceledOnTouchOutside(false);
                printAllPd.show();

                if (selectedItemPrint) {
                    String fromStr = et_from_selected_rang.getText().toString().trim();
                    String toStr = et_to_selected_rang.getText().toString().trim();

                    if (fromStr.isEmpty() || toStr.isEmpty()) {
                        Util.customToastView(PrintStickerWiseListActivity.this, "Please enter both From and To values");
                        et_from_selected_rang.setText("");
                        et_to_selected_rang.setText("");
                        printAllPd.dismiss(); // Dismiss to prevent hanging dialog
                        return;
                    }

                    int fromVal = Integer.parseInt(fromStr);
                    int toVal = Integer.parseInt(toStr);

                    if (fromVal <= listSizeValue && toVal <= listSizeValue) {
                        printAllStickersOneByOne();
                    } else {
                        Util.customToastView(PrintStickerWiseListActivity.this, "Please enter values less than or equal to total stickers");
                        et_from_selected_rang.setText("");
                        et_to_selected_rang.setText("");
                    }
                } else {
                    printAllStickersOneByOne();
                }

                printAllPd.dismiss();
                break;

            case R.id.ibtn_generic_titlebar:
                ((App) getApplication()).setPrinterConnected(false);
                App.resetPrinterConnectivity();
                Util.customToastView(PrintStickerWiseListActivity.this, "Reset Printer plz connect again!");

                break;
            case R.id.btn_print_selected_stickers:
                if (ll_selected_view.isShown()) {
                    if ((!et_to_selected_rang.getText().toString().equals("")) &&
                            (!et_from_selected_rang.getText().toString().equals(""))) {
                        Toast.makeText(this, "Value cannot be null", Toast.LENGTH_SHORT).show();
                    }
                    printAllStickers.setVisibility(View.GONE);
                    ll_selected_view.setVisibility(View.GONE);
                    btn_print_selected_stickers.setText("Print Partial");
                    printAllStickers.setText("Print All");
                    et_from_selected_rang.setText("");
                    et_to_selected_rang.setText("");
                    selectedItemPrint = false;
                    adapter.getFilter().filter(null);
                } else {
                    printAllStickers.setVisibility(View.GONE);
                    ll_selected_view.setVisibility(View.VISIBLE);
                    btn_print_selected_stickers.setText("Cancel Partial");
                    selectedItemPrint = true;
                }
                break;

        }
    }

    private void printAllStickersOneByOne() {
        // Wait before printing, because of Connection status update in BroadcastReceiver
        if (stickerDtlListValue.isEmpty()) {
            Util.customToastView(PrintStickerWiseListActivity.this, "No sticker found to print");
            //Toast.makeText(this, "No sticker found to print", Toast.LENGTH_SHORT).show();
            return;
        }
        if (spin_sticker_type.getSelectedItem().toString().equals("Sticker Size")) {
            Util.customToastView(PrintStickerWiseListActivity.this, "Please Select Sticker print size for printing");
            return;
        }

        if (!((App) this.getApplication()).isPrinterConnected()) {
            // This is for Printer connection
            startStickerFragment();
        } else {
            // Show Progress
            final ProgressDialog pd = Util.showProgressDialog(PrintStickerWiseListActivity.this);
            // You are READY to PRINT.....WOOHOOO

            // Get only first sticker details..all other stickers share common DWB details
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!((App) PrintStickerWiseListActivity.this.getApplication()).isPrinterConnected()) {
                        startStickerFragment();
                    } else {
                        PrintSoftStickersListModel model = stickerDtlListValue.get(0);

                        String date = model.getDateOnly();
                        String fromBrn = model.getFromBrn();
                        String toBrn = model.getToBrn();
                        String dwbNo = model.getDocketNo();
                        String custName = model.getCustNme();

                        JSONArray jsonStickers = getJsonStickersPkts(stickerDtlListValue);
                        Log.d("sendDataPrint==>", jsonStickers.toString());
                        new PrintStickerFragment.GenerateDocketBookingSlip(spin_sticker_type.getSelectedItem().toString(), dwbNo, date, fromBrn,
                                toBrn, custName, jsonStickers.toString(),
                                PrintStickerWiseListActivity.this).execute();
                    }
                    // Dismiss Progress
                    Util.dismissProgressDialog(pd);
                }
            }, 5000);
        }
    }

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
                PrintStickerWiseListActivity.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void renderViews(ArrayList<PrintSoftStickersListModel> stickerDtlListCount) {
        // Hide Searchview
        SearchView searchView = findViewById(R.id.search_damrage_list);
        TextView title = findViewById(R.id.txt_generic_heading);

        searchView.setVisibility(View.GONE);
        StringBuilder builder = new StringBuilder();
        builder.append("Stickers ").append("(").append(stickerDtlListCount.size()).append(")");
        title.setText(builder);
    }

    private void setCustomActionBar(ActionBar actionBar) {
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        getActionBar().setDisplayHomeAsUpEnabled(true);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
    }

    public class PrintStickerAdapter extends BaseAdapter implements Filterable {
        private ArrayList<PrintSoftStickersListModel> stickersData;
        private ArrayList<PrintSoftStickersListModel> stickersDataFilter;

        private PrintStickerAdapter(ArrayList<PrintSoftStickersListModel> stickerData) {
            this.stickersData = stickerData;
            stickersDataFilter = new ArrayList<>(stickersData);
            listSizeValue = stickersDataFilter.size();
        }

        @Override
        public int getCount() {
            return stickersData.size();
        }

        @Override
        public Object getItem(int position) {
            return null;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(final int position, View convertView, ViewGroup parent) {
            final StickerItemHolder holder;
            if (convertView == null) {
                convertView = LayoutInflater.from(PrintStickerWiseListActivity.this).inflate(R.layout.sticker_print_row, null);
                holder = new StickerItemHolder();
                holder.tv_list_sno = convertView.findViewById(R.id.tv_list_sno);
                holder.date = convertView.findViewById(R.id.txt_sticker_date);
                holder.time = convertView.findViewById(R.id.txt_sticker_time);
                holder.stickerNo = convertView.findViewById(R.id.txt_sticker_no);
                holder.docketNo = convertView.findViewById(R.id.txt_sticker_dwb_no);
                holder.printBtn = convertView.findViewById(R.id.btn_print_sticker);
                convertView.setTag(holder);
            } else {
                holder = (StickerItemHolder) convertView.getTag();
            }
            holder.tv_list_sno.setText(String.valueOf(stickersData.get(position).getStickerCountNo()));
            holder.stickerNo.setText(stickersData.get(position).getStickerNo());
            holder.docketNo.setText(stickersData.get(position).getDocketNo());
            holder.date.setText(stickersData.get(position).getDateOnly());
            holder.time.setText(stickersData.get(position).getTimeOnly());
            holder.printBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!((App) PrintStickerWiseListActivity.this.getApplication()).isPrinterConnected()) {
                        // This is for Printer connection
                        startStickerFragment();
                    } else {
                        // Show Progress
                        final ProgressDialog pd = Util.showProgressDialog(PrintStickerWiseListActivity.this);
                        // Print one sticker
                        Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (!((App) PrintStickerWiseListActivity.this.getApplication()).isPrinterConnected()) {
                                    // This is for Printer connection
                                    startStickerFragment();
                                } else {
                                    if (spin_sticker_type.getSelectedItem().toString().equals("Sticker Size")) {
                                        Util.customToastView(PrintStickerWiseListActivity.this, "Please Select Sticker print size for printing");
                                        return;
                                    } else {
                                        printCurrentSticker(stickersData.get(position));
                                    }
                                }
                                // Dismiss Progress
                                Util.dismissProgressDialog(pd);
                            }
                        }, 5000);
                    }
                }
            });
            return convertView;
        }

        @Override
        public Filter getFilter() {
            return exampleFilter;
        }

        private Filter exampleFilter = new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                ArrayList<PrintSoftStickersListModel> filteredList = new ArrayList<>();
                // Log.d("DataFilter size=>", String.valueOf(stickersDataFilter.size())+", "+ String.valueOf(filteredList.size()));
                if (constraint == null || constraint.length() == 0) {
                    filteredList.addAll(stickersDataFilter);
                } else {
                    int fromLength = Integer.parseInt(et_from_selected_rang.getText().toString().trim());
                    int toLength = Integer.parseInt(et_to_selected_rang.getText().toString().trim());
                    for (int i = fromLength - 1; i < toLength; i++) {
                        filteredList.add(stickersDataFilter.get(i));

                    }
                }
                FilterResults results = new FilterResults();
                results.values = filteredList;
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                stickersData.clear();
                stickersData.addAll((ArrayList) results.values);
                notifyDataSetChanged();
            }
        };

        public class StickerItemHolder {
            private TextView date, time, stickerNo, docketNo, tv_list_sno;
            private Button printBtn;
        }

        private void printCurrentSticker(PrintSoftStickersListModel model) {
            // Wait before printing, because of Connection status update in BroadcastReceiver
//            waitForConnectionStatusBeforePrinting();
            printOneStickerPd = new ProgressDialog(PrintStickerWiseListActivity.this);
            printOneStickerPd.setCancelable(false);
            printOneStickerPd.setMessage("Printing All Stickers..");
            printOneStickerPd.setCanceledOnTouchOutside(false);
            printOneStickerPd.show();

            ArrayList<PrintSoftStickersListModel> oneSticker = new ArrayList<>();
            oneSticker.add(model);

            String jsonSticker = getJsonStickersPkts(oneSticker).toString();
            String dwbNo = model.getDocketNo();
            String fromBrn = model.getFromBrn();
            String toBrn = model.getToBrn();
            String date = model.getDateOnly();
            String cust = model.getCustNme();

            new PrintStickerFragment.GenerateDocketBookingSlip(spin_sticker_type.getSelectedItem().toString(), dwbNo, date, fromBrn, toBrn,
                    cust, jsonSticker, PrintStickerWiseListActivity.this).execute();

            printOneStickerPd.dismiss();
        }
    }


    public JSONArray getJsonStickersPkts(ArrayList<PrintSoftStickersListModel> stickersList) {
        JSONArray jArray = new JSONArray();

        int totStickers = stickerDtlListValue.size();
        if (selectedItemPrint) {
            int fromLength = Integer.parseInt(et_from_selected_rang.getText().toString().trim());
            int toLength = Integer.parseInt(et_to_selected_rang.getText().toString().trim());
            int length = stickersList.size();
            for (int i = fromLength - 1; i < toLength; i++) {
                //for (int i = 0; i < length; i++) {
                JSONObject jObj = new JSONObject();
                try {
                    jObj.put("sticker_no", stickersList.get(i).getStickerNo());
                    String stickerOutOfTotStcikers = stickersList.get(i).getStickerCountNo() + "/" + totStickers;
                    jObj.put("pkgs", stickerOutOfTotStcikers);
//                jObj.put("pkgs", pktsList.get(i));
                } catch (JSONException e) {
                    e.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                jArray.put(jObj);
            }
        } else {
            int length = stickersList.size();
            for (int i = 0; i < length; i++) {
                JSONObject jObj = new JSONObject();
                try {
                    jObj.put("sticker_no", stickersList.get(i).getStickerNo());
                    String stickerOutOfTotStcikers = stickersList.get(i).getStickerCountNo() + "/" + totStickers;
                    jObj.put("pkgs", stickerOutOfTotStcikers);
//                jObj.put("pkgs", pktsList.get(i));
                } catch (JSONException e) {
                    e.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                jArray.put(jObj);
            }
        }

        return jArray;
    }

    // Printer is connected Successfully Now..Do Sticker printing code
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
                ((App) PrintStickerWiseListActivity.this.getApplication()).setPrinterConnected(false);
            } else if (BluetoothDevice.ACTION_ACL_CONNECTED.equals(action)) {
                // Added on ::  TODO: 9/11/2018
                ((App) PrintStickerWiseListActivity.this.getApplication()).setPrinterConnected(true);
            }
        }
    };


    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Unregister broadcast listeners
        unregisterReceiver(mReceiver);
//        unregisterReceiver(usbReceiver);
    }

    /**
     * ********************* END - connectivity ******************************
     */


    public class GetStickerFromDbAsync extends AsyncTask<Void, Void, ArrayList<PrintSoftStickersListModel>> {
        private WeakReference<Activity> ref;
        private ProgressDialog dialog;
        private String dwbNo;
        private boolean wantToFinishActivity;
        ArrayList<PrintSoftStickersListModel> stickersList;

        public GetStickerFromDbAsync(Activity activity, String dwbNo, boolean wantToFinishActivity) {
            this.ref = new WeakReference<Activity>(activity);
            this.dwbNo = dwbNo;
            this.wantToFinishActivity = wantToFinishActivity;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(ref.get());
            dialog.setMessage("Getting stickers of docket..");
            dialog.setCancelable(false);
            dialog.show();
        }

        @Override
        protected ArrayList<PrintSoftStickersListModel> doInBackground(Void... voids) {

            try {
                DBHandler_Delivery handler = new DBHandler_Delivery(ref.get());
                stickersList = handler.getAllStickersOfADocket(dwbNo);

            } catch (Exception e) {
                e.printStackTrace();
            }

            return stickersList;
        }

        @Override
        protected void onPostExecute(ArrayList<PrintSoftStickersListModel> stickers_List) {
            super.onPostExecute(stickers_List);
            if (ref.get().isFinishing()) return;

            dialog.dismiss();

            // Stickers List Logic
            if (stickers_List != null) {
                if (!stickers_List.isEmpty()) {             //Arun
                    // Refresh Activity if needed
                    if (wantToFinishActivity) {
//                    ref.get().finish();
                        Activity activity = ref.get();
                        Intent intent = activity.getIntent();
                        activity.finish();
                        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                        activity.startActivity(intent);
                    }
                    getDataFromInternalDocket(stickers_List);

                } else {
                    Toast.makeText(ref.get(), "Please swipe down to refresh this page!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(ref.get(), "Error getting stickers", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void getDataFromInternalDocket(ArrayList<PrintSoftStickersListModel> stickerDtlList) {
        stickerDtlListValue.addAll(stickerDtlList);
        listSizeValue = stickerDtlList.size();
        adapter = new PrintStickerAdapter(stickerDtlList);
        stickerListview.setAdapter(adapter);
        renderViews(stickerDtlListValue);
    }

    public class GetStickerSize extends AsyncTask<String, String, String> {
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_GetStickerSize;
        public Context context;
        private String status;
        private ProgressDialog pd = null;

        public GetStickerSize(Context context) {
            this.context = context;
        }

        @Override
        protected String doInBackground(String... string) {
            SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            SoapObject soapObject = new SoapObject(NAMESPACE, METHOD);
            soapObject.addProperty("dly_ba", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));
            soapObject.addProperty("dly_branch", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));

            envelope.setOutputSoapObject(soapObject);
            HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
            try {
                httpTransport.call(NAMESPACE + METHOD, envelope);

                if (envelope.bodyIn instanceof SoapObject) {
                    SoapObject result = (SoapObject) envelope.bodyIn;
                    status = result.getProperty(0).toString();
                }
            } catch (IOException e) {
                e.printStackTrace();
            } catch (XmlPullParserException e) {
                e.printStackTrace();
            }
            return status;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            // Log.d("responce_Size=>",s);
            try {
                ArrayList<String> stickerSize = new ArrayList<>();
                stickerSize.clear();
                stickerSize.add("Sticker Size");
                JSONObject object = new JSONObject(s);
                if (object.getString("Status").equals("Success")) {
                    JSONArray jArr = new JSONArray(object.getString("Stickers"));

                    for (int i = 0; i < jArr.length(); i++) {
                        JSONObject jObj = jArr.getJSONObject(i);
                        stickerSize.add("Sticker " + jObj.getString("StickerSizeDtl"));
                    }

                    ArrayAdapter<String> divCodeAdapter = new ArrayAdapter<String>(context, R.layout.spinner_item, stickerSize);
                    spin_sticker_type.setAdapter(divCodeAdapter);
                    spin_sticker_type.setSelection(1);
                }
            } catch (Exception e) {

            }
        }
    }
}
