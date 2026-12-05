package com.tciexp.ba.user.ba.split_sync;

import android.app.IntentService;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.user.ba.Data_Sync_Submenu;
import com.tciexp.ba.user.ba.datasync_async.IntlCountriesAsync;
import com.tciexp.ba.user.ba.datasync_async.IntlGatewaysAsync;
import com.tciexp.ba.util.Util;

/**
 *  Not in use
 */
public class SplitSyncService extends IntentService {
    private static final String TAG = "SplitSyncService";
    private DBHandler_Delivery db;
    private Handler mHandler;

    public SplitSyncService() {
        super(SplitSyncService.class.getName());
        mHandler = new Handler();
    }


    @Override
    protected void onHandleIntent(@Nullable Intent intent) {
        db = new DBHandler_Delivery(this);

        if (Util.isNetworkAvailable(this)) {
            if (intent != null) {
                if (intent.getExtras().getBoolean(SplitSyncConstants.SYNC_DOCKETS)) {
                    Log.d(TAG, "onHandleIntent: =====> SYNC_DOCKETS");
                    syncDockets();
                }
                if (intent.getExtras().getBoolean(SplitSyncConstants.SYNC_CUSTOMERS)) {
                    Log.d(TAG, "onHandleIntent: =====> SYNC_CUSTOMERS");
                    syncCustomers();
                }
                if (intent.getExtras().getBoolean(SplitSyncConstants.SYNC_BASIS)) {
                    Log.d(TAG, "onHandleIntent: =====> SYNC_BASIS");
                    syncBasis();
                }
                if (intent.getExtras().getBoolean(SplitSyncConstants.SYNC_INTERNATIONAL_DATA)) {
                    Log.d(TAG, "onHandleIntent: =====> SYNC_INTERNATIONAL_DATA");
                    syncInternationalData();
                }
                if (intent.getExtras().getBoolean("Saved Customers")) {
//                    syncSavedCustomers();
                }
            }
            if (!intent.getExtras().getBoolean(SplitSyncConstants.SYNC_DOCKETS) &&
                    !intent.getExtras().getBoolean(SplitSyncConstants.SYNC_CUSTOMERS) &&
                    !intent.getExtras().getBoolean(SplitSyncConstants.SYNC_BASIS) &&
                    !intent.getExtras().getBoolean(SplitSyncConstants.SYNC_INTERNATIONAL_DATA)) {
                Handler mHandler = new Handler(getMainLooper());
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(getApplicationContext(), "Please Select Sync item.", Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        Util.showToast("Syncing..");
                    }
                });
            }
        } else {
            Handler mHandler = new Handler(getMainLooper());
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(getApplicationContext(), "Please connect to internet...", Toast.LENGTH_LONG).show();
                }
            });

        }
    }

    private void syncDockets() {
        // DATA SYNC - Dockets
        TelephonyManager tManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        String imei, simId;
//        if (Build.VERSION_CODES.Q <= Build.VERSION.SDK_INT) {
//            imei = Util.imeiQ(this);
//        } else {
//            simId = tManager.getSimSerialNumber();
//            imei = tManager.getDeviceId();
//        }
        //        new Data_Sync_Submenu.AsyncTaskPickUpSumm(this, simId, imei).execute();
    }

    private void syncCustomers() {
        // DATA SYNC - Customers
        new Data_Sync_Submenu.AsyncTaskCust(this).execute();
    }

    private void syncBasis() {
        // DATA SYNC - Basis
        new Data_Sync_Submenu.AsyncTaskBookingCode(this).execute();
    }

    private void syncInternationalData() {
        // DATA SYNC - International
        db.deleteAllIntlCountries();
        db.deleteAllIntlGateways();

        new IntlCountriesAsync(this).execute();
        new IntlGatewaysAsync(this).execute();
    }
}
