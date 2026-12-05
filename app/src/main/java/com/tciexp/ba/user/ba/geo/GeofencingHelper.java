package com.tciexp.ba.user.ba.geo;

import android.Manifest;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.util.Log;
import android.view.ContextThemeWrapper;

import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;
import com.tciexp.ba.R;
import com.tciexp.ba.gps.LocationPlayServiceTracker;
import com.tciexp.ba.user.ba.day_activity.BaMarkAttendanceAsync;
import com.tciexp.ba.user.ba.geofencing.GeofenceBroadcastReceiver;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringOnlyResponse;
import com.tciexp.ba.util.Util;

import kotlin.reflect.jvm.internal.impl.descriptors.Visibilities;

public class GeofencingHelper {
    private static final String TAG = "GeofencingHelper";
    private GeofencingClient geofencingClient;
    private PendingIntent geofencePendingIntent;
    private int REQ_BROADCAST_GEOFENCE_NOTIFICATION = 1;
    //    private GeofenceModel geofenceModel;
    private Context ctx;
    private double lat,lon;

    public GeofencingHelper(Context context) {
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
                    try{
                        LocationPlayServiceTracker tracker = new LocationPlayServiceTracker(ctx);
                        tracker.stopLocationUpdates();
                        //Util.showAlertMessage(context, "", "Not a customer location!"+"\nDistance: "+distance+"\nBLocation:"+latitude+","+longitude+"\nCLocation:"+lat+","+lon, 0);
                        tracker = new LocationPlayServiceTracker(ctx);
                        tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
                            @Override
                            public void onConnect(Location lastLocation) {
                                if (lastLocation != null) {
                                    lat = lastLocation.getLatitude();
                                    lon = lastLocation.getLongitude();
                                }
                            }
                        };
                        final int distance = Util.CalculationByDistance(lat,lon,model.getLat(),model.getLon());
                        final float GEOFENCE_RADIUS = Util.getFloatPreferences(ctx, Util.PREFS_GEOFENCE_RADIUS, 100);
                        if(distance > Integer.parseInt(String.valueOf(GEOFENCE_RADIUS))){
                            new BaMarkAttendanceAsync(null, ctx, "IN", new DelegateStringOnlyResponse() {
                                @Override
                                public void apiResponse(String response) {
                                    if (response != null) {
                                        new GeofenceBroadcastReceiver().parseJsonResponse(response, ctx);
                                    } else {
                                        Util.customToastView(ctx,"Server not responding!");
                                    }
                                }
                            }).execute();
                        }
                    }catch (Exception e1){
                        e1.getMessage();
                    }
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

        GeofencingRequest.Builder geofenceReqBuilder = new GeofencingRequest.Builder();
        geofenceReqBuilder.setInitialTrigger(Geofence.GEOFENCE_TRANSITION_ENTER | Geofence.GEOFENCE_TRANSITION_EXIT);
        //geofenceReqBuilder.setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER | GeofencingRequest.INITIAL_TRIGGER_DWELL);
        geofenceReqBuilder.addGeofence(new Geofence.Builder()
                .setRequestId(model.getRequestId())
                .setCircularRegion(model.getLat(),model.getLon(),GEOFENCE_RADIUS)
                .setExpirationDuration(GeofenceConstants.GEOFENCE_EXPIRATION_IN_MILLISECONDS)
                //.setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER | Geofence.GEOFENCE_TRANSITION_EXIT )
                //.setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER | Geofence.GEOFENCE_TRANSITION_EXIT | Geofence.GEOFENCE_TRANSITION_DWELL)
                .build());
        return geofenceReqBuilder.build();
    }

    private PendingIntent getGeofencePendingIntent() {
        if (geofencePendingIntent != null) {
            return geofencePendingIntent;
        }

        Intent intent = new Intent(ctx, GeofenceBroadcastReceiver.class);
        geofencePendingIntent = PendingIntent.getBroadcast(ctx,REQ_BROADCAST_GEOFENCE_NOTIFICATION,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT);
        return geofencePendingIntent;
    }
}
