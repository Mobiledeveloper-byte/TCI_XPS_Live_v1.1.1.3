package com.tciexp.ba.user.ba.split_sync;

import android.app.Dialog;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.common.GooglePlayServicesUtil;
import com.tciexp.ba.R;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.gps.LocationPlayServiceTracker;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.tab.pager.DBHandler_Cl;
import com.tciexp.ba.user.ba.Data_Sync_Submenu;
import com.tciexp.ba.user.ba.datasync_async.GetAllPincodesAsync;
import com.tciexp.ba.user.ba.datasync_async.IntlCountriesAsync;
import com.tciexp.ba.user.ba.datasync_async.IntlGatewaysAsync;
import com.tciexp.ba.user.ba.pickup.PickupOldNewAsync;
import com.tciexp.ba.user.ba.pickup.async.GetAllPackingAsync;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringResponse;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;
import java.util.List;

import static com.google.android.gms.common.ConnectionResult.SERVICE_VERSION_UPDATE_REQUIRED;

public class SplitSyncDialogActivity extends AppCompatActivity {
    private static final String TAG = "SplitSyncDialogActivity";
    private List<SyncOption> syncOptioList;
    private DBHandler_Delivery db;
    private DBHandler_Cl dbCl;
    private double lat = 0.0, lon = 0.0;
    Handler handler=new Handler();
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_sync_option);

//        Util.orientationForOreo(this);

        db = new DBHandler_Delivery(this);
        dbCl = new DBHandler_Cl(this);

        setRecyclerviewAdapter();
        onSubmitClick();
        onDoneClick();

        checkPickupFormTypeSync();


        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if(Util.checkLoginSession(SplitSyncDialogActivity.this)){
                    return;
                }
            }
        },100);
    }

    private void onDoneClick() {
        Button btnSyncOk = findViewById(R.id.btn_sync_exit);
        btnSyncOk.setOnClickListener(v -> finish());
    }

    private void setRecyclerviewAdapter() {
        syncOptioList = new ArrayList<>();
        syncOptioList.add(new SyncOption(1, SplitSyncConstants.SYNC_DOCKETS, false));
        syncOptioList.add(new SyncOption(2, SplitSyncConstants.SYNC_CUSTOMERS, false));
        syncOptioList.add(new SyncOption(3, SplitSyncConstants.SYNC_BASIS, false));
        syncOptioList.add(new SyncOption(4, SplitSyncConstants.SYNC_PICKUP_DWB_AUTO, false));
        syncOptioList.add(new SyncOption(5, SplitSyncConstants.SYNC_INTERNATIONAL_DATA, false));
        syncOptioList.add(new SyncOption(6, SplitSyncConstants.SYNC_PACKING_TYPE, false));
        if(Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "").equals("C")){
            syncOptioList.add(new SyncOption(7, SplitSyncConstants.SYNC_BRN_EXP_CUSTOMERS, false));
        }

//        syncOptioList.add(new SyncOption(4, SplitSyncConstants.SYNC_PINCODES, false));

        RecyclerView rvSyncOption = findViewById(R.id.dialog_sync_recyclerview);
        SyncOptionAdaptor syncAdaptor = new SyncOptionAdaptor(syncOptioList, this);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
        rvSyncOption.setLayoutManager(mLayoutManager);
        rvSyncOption.setAdapter(syncAdaptor);
    }

    private void onSubmitClick() {
        Button btnSyncOk = findViewById(R.id.btn_submit_sync_option);
        btnSyncOk.setOnClickListener(v -> {
            // Check network connectivity before proceeding
            if (!Util.isNetworkAvailable(this)) {
                Util.showAlertNoInternetConnection(this);
                return;
            }

            for (int i = 0; i < syncOptioList.size(); i++) {
                if (syncOptioList.get(i).isChecked()) {
                    String syncOption = syncOptioList.get(i).getName();
                    if (syncOption.equals(SplitSyncConstants.SYNC_DOCKETS)) {
                        Log.d(TAG, "onHandleIntent: =====> SYNC_DOCKETS");
                        syncDockets();
                    } else if (syncOption.equals(SplitSyncConstants.SYNC_CUSTOMERS)) {
                        Log.d(TAG, "onHandleIntent: =====> SYNC_CUSTOMERS");
                        syncCustomers();
                    } else if (syncOption.equals(SplitSyncConstants.SYNC_BASIS)) {
                        Log.d(TAG, "onHandleIntent: =====> SYNC_BASIS");
                        syncBasis();
                    } else if (syncOption.equals(SplitSyncConstants.SYNC_PICKUP_DWB_AUTO)) {
                        Log.d(TAG, "onHandleIntent: =====> SYNC_PICKUP_DWB_AUTO");
                        checkPickupFormTypeSync();
                    } else if (syncOption.equals(SplitSyncConstants.SYNC_INTERNATIONAL_DATA)) {
                        Log.d(TAG, "onHandleIntent: =====> SYNC_INTERNATIONAL_DATA");
                        syncInternationalData();
                    } else if (syncOption.equals(SplitSyncConstants.SYNC_PACKING_TYPE)) {
                        Log.d(TAG, "onHandleIntent: =====> SYNC_PACKING_TYPE");
                        syncPackingType();
                    }else if (syncOption.equals(SplitSyncConstants.SYNC_BRN_EXP_CUSTOMERS)) {
                        Log.d(TAG, "onHandleIntent: =====> SYNC_BRN_EXP_CUSTOMERS");
                        syncCounterBkgCust();
                    }
//                    else if (syncOption.equals(SplitSyncConstants.SYNC_PINCODES)) {
//                        Log.d(TAG, "onHandleIntent: =====> SYNC_PINCODES");
//                        syncPincodes();
//                    }
                }
            }
            // Finish acticity after click
//            finish();

            // Hide Sync button after click
            btnSyncOk.setVisibility(View.GONE);
        });
    }

    private void syncPincodes() {
        // Delete old pincodes
//        db.deleteAllPincodes();
        new GetAllPincodesAsync(this).execute();
    }

    private void syncDockets() {
        // Delete old DWB's
        db.deleteAllPickUpDocket();

        // DATA SYNC - Dockets
        TelephonyManager tManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        String imei, simId = null;
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            imei = Util.imeiQ(this);
            simId = Util.imeiQ(this);
        } else {
            simId = tManager.getSimSerialNumber();
            imei = tManager.getDeviceId();
        }
        new Data_Sync_Submenu.AsyncTaskPickUpSumm(this, simId, imei, false).execute();
    }

    private void syncCustomers() {
        // DATA SYNC - Customers
        dbCl.deleteAllCustCode("N");
        new Data_Sync_Submenu.AsyncTaskCust(this).execute();
    }

    private void syncBasis() {
        // DATA SYNC - Basis
        db.deletePickUpBooking();
        new Data_Sync_Submenu.AsyncTaskBookingCode(this).execute();
    }

    private void syncInternationalData() {
        // DATA SYNC - International
        db.deleteAllIntlCountries();
        db.deleteAllIntlGateways();

        new IntlCountriesAsync(this).execute();
        new IntlGatewaysAsync(this).execute();
    }

    private void syncPackingType() {
        db.deleteAllPackings();

        new GetAllPackingAsync(this).execute();
    }
    private void syncCounterBkgCust() {
        dbCl.deleteAllCustCode("Y");
        new Data_Sync_Submenu.GetCounterBookingCustomerAsync(this).execute();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (db != null)
            db = null;
    }

    // SYNC open OLD/NEW pickup form
    private void checkPickupFormTypeSync() {
        String imeiNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String baBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE_PICKUP, "");
        new PickupOldNewAsync(this, imeiNo, simNo, baBrn, baCode, new DelegateStringResponse() {
            @Override
            public void apiResponse(String response) {
                Log.d(TAG, "apiResponse: ====> " + response);
                Util.saveStringPreferences(SplitSyncDialogActivity.this, Util.PREFS_PICKUP_TYPE, response);
            }

            @Override
            public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) {
            }
        }).execute();
    }

    // User locations tracker
    private void getUserGeoLocations() {
        if (LocationPlayServiceTracker.checkPlayServices()) {
            LocationPlayServiceTracker tracker = new LocationPlayServiceTracker(SplitSyncDialogActivity.this);

            tracker.onConnectionSuccess = lastLocation -> {
                if (lastLocation != null) {
                    lat = lastLocation.getLatitude();
                    lon = lastLocation.getLongitude();
                }
                String address = Util.getUserAddress(SplitSyncDialogActivity.this, lat, lon);
                if (address == null) {
                    address = Util.getUserAddress(SplitSyncDialogActivity.this, lat, lon);
                }

                // Send User location to Server
                // TODO: 10/23/2019  
            };
        } else {
            Dialog dialog = GooglePlayServicesUtil.getErrorDialog(SERVICE_VERSION_UPDATE_REQUIRED, SplitSyncDialogActivity.this, 0);
            dialog.show();
        }
    }


}
