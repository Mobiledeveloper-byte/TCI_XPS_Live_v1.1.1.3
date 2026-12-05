package com.tciexp.ba.room.pickup.bkg_slip;

import android.app.ActionBar;
import android.app.Activity;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import com.tciexp.ba.R;
import com.tciexp.ba.commons.App;
import com.tciexp.ba.commons.PrinterConnection;
import com.tciexp.ba.printing.bluetooth.booking_slip.LivePrintBookingSlip;
import com.tciexp.ba.user.ba.pickup.PrintBkgSlipFragment;
import com.tciexp.ba.util.Util;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;

public class BkgSlipDocketListRoomActivity extends FragmentActivity implements View.OnClickListener,
        PrinterConnection {
    private static final String TAG = "PickupBkgSlipDocketList";
    private Button printAllStickers;
    private ArrayList<BkgSlip> stickerDtlList;
    private BkgSlip[] bkgSlips;
    private static final int REQUEST_CONNECT_DEVICE_SECURE = 1;
    private PrintBkgSlipAdapter adapter;
    private PrintBkgSlipFragment frag;
    private ProgressDialog pd;
    private ProgressDialog printAllPd;
    private ProgressDialog printOneStickerPd;
    private ImageButton resetBtn;
    private ListView docketsListview;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.generic_listview);

        docketsListview = findViewById(R.id.generic_listview);
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) docketsListview.getLayoutParams();
        params.setMargins(10, 0, 10, 80);

        resetBtn = findViewById(R.id.ibtn_generic_titlebar);
        resetBtn.setVisibility(View.GONE);
        resetBtn.setOnClickListener(this);

        printAllStickers = findViewById(R.id.btn_print_all_stickers);
        printAllStickers.setOnClickListener(this);
        // NOTE:: print all button hidden
        printAllStickers.setVisibility(View.GONE);

        Intent extras = getIntent();
        stickerDtlList = (ArrayList<BkgSlip>) extras.getSerializableExtra("bkgSlipData");

        adapter = new PrintBkgSlipAdapter(stickerDtlList);
        docketsListview.setAdapter(adapter);

        ActionBar actionBar = getActionBar();
        setCustomActionBar(actionBar);

        renderViews(stickerDtlList);
        registerRcvrForPrinterStateChange();
        docketsListview.setOnItemClickListener(itemClickListener);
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
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void renderViews(ArrayList<BkgSlip> stickerDtlList) {
        // Hide Searchview
        SearchView searchView = findViewById(R.id.search_damrage_list);
        TextView title = findViewById(R.id.txt_generic_heading);

        searchView.setVisibility(View.GONE);
        StringBuilder builder = new StringBuilder();
        builder.append("Booked Dockets").append("(").append(stickerDtlList.size()).append(")");
        title.setText(builder);
    }

    private void setCustomActionBar(ActionBar actionBar) {
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        getActionBar().setDisplayHomeAsUpEnabled(true);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
    }

    // Printer is connected Successfully Now..Do BKg slip Printing
    @Override
    public void isPrinterConnectedSuccessfully(boolean isConnected) {
//        Toast.makeText(this, "MSG IS CONNECTED SUCCESSFULLY:: " + isPrinterConnected, Toast.LENGTH_SHORT).show();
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

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_print_all_stickers:
                printAllPd = new ProgressDialog(BkgSlipDocketListRoomActivity.this);
                printAllPd.setCancelable(false);
                printAllPd.setMessage("Printing All Stickers..");
                printAllPd.setCanceledOnTouchOutside(false);
                printAllPd.show();

                printAllStickersOneByOne();

                printAllPd.dismiss();

            case R.id.ibtn_generic_titlebar:
                Intent intent = this.getIntent();
                this.finish();
                startActivity(intent);

                ((App) this.getApplication()).setPrinterConnected(false);
                break;
        }
    }

    private void printAllStickersOneByOne() {
        // Wait before printing, because of Connection status update in BroadcastReceiver
//        waitForConnectionStatusBeforePrinting();

        if (stickerDtlList.isEmpty()) {
            Toast.makeText(this, "No Bkg Slip found to print", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!((App) this.getApplication()).isPrinterConnected()) {
            // This is for Printer connection
            startBkgSlipFragment();
        } else {
            // Show Progress
            final ProgressDialog pd = Util.showProgressDialog(BkgSlipDocketListRoomActivity.this);
            // You are READY to PRINT.....WOOHOOO

            // Get only first sticker details..all other stickers share common DWB details
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!((App) BkgSlipDocketListRoomActivity.this.getApplication()).isPrinterConnected()) {
                        startBkgSlipFragment();
                    } else {
                        BkgSlip model = stickerDtlList.get(0);

                        String date = model.getDate().toString();
                        String fromBrn = model.getBranch();
                        String toBrn = model.getDlyStatus();
                        String dwbNo = model.getDwbNo();

                        JSONArray jsonStickers = getJsonStickersPkts(stickerDtlList);

//                        new PrintBkgSlipFragment.GenerateDocketBookingSlip(dwbNo, date, fromBrn,
//                                toBrn, "", jsonStickers.toString(),
//                                PickupBkgSlipDocketListActivity.this).execute();

                        new PrintBkgSlipFragment.GenerateDocketBookingSlip(BkgSlipDocketListRoomActivity.this,
                                fromBrn, dwbNo, null).execute();
                    }
                    // Dismiss Progress
                    Util.dismissProgressDialog(pd);
                }
            }, 5000);
        }
    }

    private void startBkgSlipFragment() {
        pd = new ProgressDialog(this);
        pd.setCancelable(false);
        pd.setMessage("Connecting Printer..");
        pd.show();
        pd.setCanceledOnTouchOutside(false);

        FragmentManager mgr = getFragmentManager();         //getSupport();
        FragmentTransaction ft = mgr.beginTransaction();
        frag = (PrintBkgSlipFragment) mgr.findFragmentByTag("stickerFrag");
        frag = null;
        frag = new PrintBkgSlipFragment();
        ft.add(frag, "stickerFrag");
        ft.commit();
    }

    AdapterView.OnItemClickListener itemClickListener = new AdapterView.OnItemClickListener() {
        @Override
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            BkgSlip model = (BkgSlip) adapter.getItem(position);

            Intent intent = new Intent(BkgSlipDocketListRoomActivity.this, LivePrintBookingSlip.class);
            intent.putExtra("dwbNo", model.getDwbNo());
            intent.putExtra("branch", model.getBranch());
            startActivity(intent);
        }
    };

    public class PrintBkgSlipAdapter extends BaseAdapter {
        private ArrayList<BkgSlip> stickersData;
        private Context context;

        private PrintBkgSlipAdapter(ArrayList<BkgSlip> stickerData) {
            this.stickersData = stickerData;
            this.context = BkgSlipDocketListRoomActivity.this;
        }

        @Override
        public int getCount() {
            return stickersData.size();
        }

        @Override
        public Object getItem(int position) {
            return stickersData.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(final int position, View convertView, ViewGroup parent) {
            final StickerItemHolder holder;
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.bkg_slip_dwb_details_row, null);
                convertView = LayoutInflater.from(context).inflate(R.layout.bkg_slip_dwb_details_row, null);
                holder = new StickerItemHolder();
                holder.date = convertView.findViewById(R.id.txt_bkg_date);
                holder.time = convertView.findViewById(R.id.txt_bkg_time);
                holder.docketNo = convertView.findViewById(R.id.txt_bkg_dwb_no);
                holder.bkgBrn = convertView.findViewById(R.id.txt_bkg_bkg_branch);
                holder.dlyBrn = convertView.findViewById(R.id.txt_bkg_dly_branch);
                holder.totFrt = convertView.findViewById(R.id.txt_bkg_tot_frt);
                holder.totStickers = convertView.findViewById(R.id.txt_bkg_tot_stickers);
                holder.custName = convertView.findViewById(R.id.txt_cust_name);
                holder.printBtn = convertView.findViewById(R.id.btn_print_sticker);
                holder.printCurrDwb = convertView.findViewById(R.id.img_bkg_print_next);
                convertView.setTag(holder);
            } else {
                holder = (StickerItemHolder) convertView.getTag();
            }
            holder.docketNo.setText(stickersData.get(position).getDwbNo());

            // Get formatted date
            holder.date.setText(Util.getFormattedDate(stickersData.get(position).getDate()));
//            holder.time.setText(stickersData.get(position).getDate().toString());
            holder.bkgBrn.setText(stickersData.get(position).getBranch());
//            holder.dlyBrn.setText(stickersData.get(position).getb);
            holder.totFrt.setText(stickersData.get(position).getTotFrt());
            holder.totStickers.setText(stickersData.get(position).getTotPkt());
            holder.custName.setText(stickersData.get(position).getCustName());

            holder.printBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
//                    holder.printBtn.setEnabled(false);
//                    holder.printBtn.setBackgroundColor(getResources().getColor(R.color.btn_disabled));

                    if (!((App) getApplication()).isPrinterConnected()) {
                        // This is for Printer connection
                        startStickerFragment();
                    } else {
                        // Show Progress
                        final ProgressDialog pd = Util.showProgressDialog(context);

                        // Print one sticker
                        Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (!((App) getApplication()).isPrinterConnected()) {
                                    // This is for Printer connection
                                    startStickerFragment();
                                } else {
                                    printCurrentSticker(stickersData.get(position));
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

        private void startStickerFragment() {
            pd = new ProgressDialog(BkgSlipDocketListRoomActivity.this);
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
                        Toast.makeText(BkgSlipDocketListRoomActivity.this, "RESET printing", Toast.LENGTH_SHORT).show();
                    }
                }
            }, 20000);

            FragmentManager mgr = getFragmentManager();         //getSupport();
            FragmentTransaction ft = mgr.beginTransaction();
            frag = (PrintBkgSlipFragment) mgr.findFragmentByTag("stickerFrag");
            frag = null;
            frag = new PrintBkgSlipFragment();
            ft.add(frag, "stickerFrag");
            ft.commit();
        }

        public class StickerItemHolder {
            private TextView date, time, docketNo, bkgBrn, dlyBrn, totFrt, totStickers, custName;
            private Button printBtn;
            private ImageView printCurrDwb;
        }

        private void printCurrentSticker(BkgSlip model) {
            // Wait before printing, because of Connection status update in BroadcastReceiver
//            waitForConnectionStatusBeforePrinting();
            printOneStickerPd = new ProgressDialog(context);
            printOneStickerPd.setCancelable(false);
            printOneStickerPd.setMessage("Printing BKG Slip..");
            printOneStickerPd.setCanceledOnTouchOutside(false);
            printOneStickerPd.show();

            ArrayList<BkgSlip> oneSticker = new ArrayList<>();
            oneSticker.add(model);

            String jsonSticker = getJsonStickersPkts(oneSticker).toString();
            String dwbNo = model.getDwbNo();
            String fromBrn = model.getBranch();
            String toBrn = model.getDlyStatus();
            String date = model.getDate().toString();

            new PrintBkgSlipFragment.GenerateDocketBookingSlip((Activity) context, fromBrn, dwbNo, null).execute();

            printOneStickerPd.dismiss();
        }
    }

    private JSONArray getJsonStickersPkts(ArrayList<BkgSlip> docketList) {
//        ArrayList<String> stickersList = new ArrayList<>();
//        stickersList.add("5000064090");
//        stickersList.add("5000064012");

        JSONArray jArray = new JSONArray();

        int length = docketList.size();
        for (int i = 0; i < length; i++) {
            JSONObject jObj = new JSONObject();
            try {
                jObj.put("docket_no", docketList.get(i).getDwbNo());
            } catch (JSONException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
            jArray.put(jObj);
        }
        return jArray;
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
                ((App) getApplication()).setPrinterConnected(false);
            } else if (BluetoothDevice.ACTION_ACL_CONNECTED.equals(action)) {
                // Added on ::  TODO: 9/11/2018
                ((App) getApplication()).setPrinterConnected(true);
            }
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Unregister broadcast listeners
        this.unregisterReceiver(mReceiver);
    }
    /**
     ********************** END - connectivity ******************************
     */
}
