package com.tciexp.ba.gps;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.util.Log;

import com.tciexp.ba.user.login.BA_Login;

/**
 * Created by IT_NAVDEEP on 6/17/2017.
 */

public class BootReceiver extends BroadcastReceiver {
    private static final String TAG = "BootReceiver";
    //private StartAlarmReceiver alarm = new StartAlarmReceiver();
    MediaPlayer mp;
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals("android.intent.action.BOOT_COMPLETED")) {
//            Intent locationService = new Intent(context, UserLocationService.class);
//            context.startService(locationService);

            Log.d(TAG, "onReceive: ========> BOOT-TIME CALL");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                StartAlarmReceiver.setAlarmDoze(context);
            } else {
                StartAlarmReceiver alarm = new StartAlarmReceiver();
                alarm.setAlarm(context);
            }
        }
    }


    private boolean isAlarmAlreadyActive(Context context) {
        Intent locationService = new Intent(context, UserLocationService.class);
        return (PendingIntent.getService(context,
                BA_Login.REQUEST_PENDING_LOCATION, locationService, PendingIntent.FLAG_NO_CREATE) != null);
    }



}
