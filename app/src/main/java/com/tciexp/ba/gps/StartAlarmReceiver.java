package com.tciexp.ba.gps;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.os.Build;

import androidx.legacy.content.WakefulBroadcastReceiver;

import android.util.Log;

import com.tciexp.ba.user.login.BA_Login;

import java.util.List;

import static android.content.Context.ALARM_SERVICE;

/**
 * Created by IT_NAVDEEP on 6/15/2017.
 */

public class StartAlarmReceiver extends WakefulBroadcastReceiver {
    private static final String TAG = "StartAlarmReceiver";
    public static final int REQUEST_CODE = 12345;
    private List<Address> mAddressList;
    static final String PERIOD = "period";

    @Override
    public void onReceive(Context context, Intent intent) {

        Intent serviceIntent = new Intent(context, UserLocationService.class);
        startWakefulService(context, serviceIntent);
       /* long period = intent.getLongExtra(PERIOD,-1);
        if(period>0){
            scheduleExactAlarm(context,(AlarmManager)context.getSystemService(Context.ALARM_SERVICE),period);
        }*/

    }



    public void setAlarm(Context context) {
        Log.d(TAG, "setAlarm: =========> Alarm Set!!");
        long TRIGGER_AT_MILLIS = 1000;
        long INTERVAL_MILLIS = 5000;
        Intent locationService = new Intent(context, StartAlarmReceiver.class);
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(ALARM_SERVICE);
        PendingIntent pendingLocationIntent = PendingIntent.getBroadcast(context,
                BA_Login.REQUEST_PENDING_LOCATION, locationService, 0);
              /*  alarmManager.setRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, INTERVAL_MILLIS,
                        INTERVAL_MILLIS, pendingLocationIntent);*/
        alarmManager.setRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, INTERVAL_MILLIS,   //SystemClock.elapsedRealtime() + TRIGGER_AT_MILLIS* ,
                AlarmManager.INTERVAL_HALF_HOUR, pendingLocationIntent);

        // Enable {@code BootReceiver} to automatically restart the alarm when the
        // device is rebooted.
        ComponentName receiver = new ComponentName(context, BootReceiver.class);
        PackageManager pm = context.getPackageManager();

        pm.setComponentEnabledSetting(receiver,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP);
    }

    public static void setAlarmDoze(Context context) {
        //if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            long TRIGGER_AT_MILLIS = 1000 * 60 * 30;  // 30 minutes
            Log.d(TAG, "setAlarm: =========> Alarm DOZE Set!!");
            Intent locationService = new Intent(context, StartAlarmReceiver.class);
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(ALARM_SERVICE);
            PendingIntent pendingLocationIntent = PendingIntent.getBroadcast(context,
                    BA_Login.REQUEST_PENDING_LOCATION, locationService, 0);

            //alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + TRIGGER_AT_MILLIS, pendingLocationIntent);

            if(Build.VERSION.SDK_INT < 23){
                if(Build.VERSION.SDK_INT >= 19){
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + TRIGGER_AT_MILLIS, pendingLocationIntent);
                }
                else{
                    alarmManager.set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + TRIGGER_AT_MILLIS, pendingLocationIntent);
                }
            }
            else{
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + TRIGGER_AT_MILLIS, pendingLocationIntent);
            }

        //}
    }



}