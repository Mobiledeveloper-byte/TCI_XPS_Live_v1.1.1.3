package com.tciexp.ba.gps;

import android.app.AlertDialog;
import android.app.IntentService;
import android.content.DialogInterface;
import android.content.Intent;
import android.provider.Settings;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.App;
import com.tciexp.ba.util.Util;

/**
 * Created by IT_NAVDEEP on 7/5/2017.
 */

public class GpsOnService extends IntentService {
    public static AlertDialog alert = null;

    public GpsOnService() {
        super("GpsOnService");
    }

    @Override
    protected void onHandleIntent(@Nullable Intent intent) {
        checkGpsStatus();
        alert = new AlertDialog.Builder(GpsOnService.this).create();
    }

    public void checkGpsStatus() {
        if (Util.isAppIsForeground(App.context)) {
            if (!Util.isGpsEnabled(App.context)) {
                if (alert != null) {
                    if (!alert.isShowing()) {
                        //alert = new AlertDialog.Builder(context).create();
                        String title = getString(R.string.alert_title_gps);
                        String msg = getString(R.string.alert_msg_gps);
                        alert.setMessage(msg);
                        alert.setTitle(title);
                        alert.setButton(DialogInterface.BUTTON_NEUTRAL, "OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Intent myIntent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                                startActivity(myIntent);
                            }
                        });
                        alert.show();
                    }
                }
            }
        }
    }
}
