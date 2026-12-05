package com.tciexp.ba.gps;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Window;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;

/**
 * Created by IT_NAVDEEP on 7/5/2017.
 */

public class GpsAlertActivity extends Activity {
    public static AlertDialog alert = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Uncomment below to show ActionBar in dialog
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        setContentView(R.layout.gps_dialog);
        alert = new AlertDialog.Builder(this).create();
//        showAlert(this);
    }

   /* @Override
    protected void onPause() {
        super.onPause();
        finish();
    }*/

    public void showAlert(final Context context) {
        if (alert != null) {
            if (!alert.isShowing()) {
                //alert = new AlertDialog.Builder(context).create();
                String title = context.getString(R.string.alert_title_gps);
                String msg = context.getString(R.string.alert_msg_gps);
                alert.setMessage(msg);
                alert.setTitle(title);
                alert.setButton(DialogInterface.BUTTON_NEUTRAL, "OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Intent myIntent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                        context.startActivity(myIntent);
                        finish();
                    }
                });
                alert.show();
            }
        }
    }


}
