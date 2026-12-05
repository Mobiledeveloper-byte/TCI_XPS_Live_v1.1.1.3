package com.tciexp.ba.gps;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.tciexp.ba.util.Util;

/**
 * Created by IT_NAVDEEP on 6/20/2017.
 */

public class NetworkChangeReceiver extends BroadcastReceiver {
    private static final String TAG = "NetworkChangeReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "onReceive:======> NetworkChangeReceiver CALLED");

//        Toast.makeText(context, "TCI express n/w change", Toast.LENGTH_SHORT).show();

        // On Receiving address send it to webservice
//        Intent serviceIntent = new Intent(context, UserLocationService.class);
//        context.startService(serviceIntent);

        if (!Util.isGpsEnabled(context)) {

        }
    }
}
