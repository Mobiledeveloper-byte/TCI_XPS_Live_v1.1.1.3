package com.tciexp.ba.gps;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.tciexp.ba.commons.App;
import com.tciexp.ba.util.Util;

/**
 * Created by IT_NAVDEEP on 7/5/2017.
 */

public class GpsOnReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (GpsAlertActivity.alert != null) {
            if (!GpsAlertActivity.alert.isShowing()) {
                showGpsDialog(context);
            }
        }
        else {
            showGpsDialog(context);
        }
    }

    public void showGpsDialog(Context context) {
        if (Util.isAppIsForeground(App.context)) {
            if (!Util.isGpsEnabled(App.context)) {
                Intent gpsActivity = new Intent(context, GpsAlertActivity.class);
                gpsActivity.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                gpsActivity.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                context.startActivity(gpsActivity);
            }
        }
    }
}
