package com.tciexp.ba.user.ba.geo;

import android.Manifest;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;
import android.view.ContextThemeWrapper;

import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;
import com.tciexp.ba.R;
import com.tciexp.ba.user.ba.geofencing.UnDlyGeofenceBroadcastReceiver;
import com.tciexp.ba.util.Util;

public class CheckUnDlyLocationGeofencingHelper {
    private static final String TAG = "GeofencingHelper";
    private GeofencingClient geofencingClient;
    private PendingIntent geofencePendingIntent;
    private int REQ_BROADCAST_GEOFENCE_NOTIFICATION = 0;
    //    private GeofenceModel geofenceModel;
    private Context ctx;

    public CheckUnDlyLocationGeofencingHelper(Context context) {
        this.ctx = context;
        geofencingClient = LocationServices.getGeofencingClient(ctx);
    }

    public void addGeofence(GeofenceModel model) {
        // Before adding new geofence, First remove previous geofence
        removeGeofence();

        if (ActivityCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        geofencingClient.addGeofences(getGeofencingRequest(model), getGeofencePendingIntent())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "addGeofence: ----------  Geofence added ---------------");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "**********  ERROR adding Geofence ******** ", e);

                    new AlertDialog.Builder(new ContextThemeWrapper(ctx, R.style.AlertDialogCustom))
                            .setTitle("Please check location permission")
                            .setMessage("Go to App info->Permissions->Location->Allow all the time")
                            .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {
                                   dialog.dismiss();
                                }
                            })
                            .setIcon(android.R.drawable.ic_dialog_alert)
                            .show();

                });
    }

    public void removeGeofence() {
        geofencingClient.removeGeofences(getGeofencePendingIntent())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "addGeofence: ----------  Geofence removed ---------------");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "**********  ERROR removing Geofence ******** ", e);
                });
    }

    private GeofencingRequest getGeofencingRequest(GeofenceModel model) {
        final float GEOFENCE_RADIUS = Util.getFloatPreferences(ctx, Util.PREFS_GEOFENCE_RADIUS, 100);
        //final float GEOFENCE_RADIUS = 200;

        GeofencingRequest.Builder geofenceReqBuilder = new GeofencingRequest.Builder();
        geofenceReqBuilder.setInitialTrigger(Geofence.GEOFENCE_TRANSITION_ENTER | Geofence.GEOFENCE_TRANSITION_EXIT);
        geofenceReqBuilder.addGeofence(new Geofence.Builder()
                .setRequestId(model.getRequestId())
                .setCircularRegion(model.getLat(),model.getLon(),GEOFENCE_RADIUS)
                .setExpirationDuration(GeofenceConstants.GEOFENCE_EXPIRATION_IN_MILLISECONDS)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER | Geofence.GEOFENCE_TRANSITION_EXIT)
                .build());
        return geofenceReqBuilder.build();
    }

    private PendingIntent getGeofencePendingIntent() {
        if (geofencePendingIntent != null) {
            return geofencePendingIntent;
        }

        Intent intent = new Intent(ctx, UnDlyGeofenceBroadcastReceiver.class);
        geofencePendingIntent = PendingIntent.getBroadcast(
                ctx,
                REQ_BROADCAST_GEOFENCE_NOTIFICATION,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT);
        return geofencePendingIntent;
    }
}
