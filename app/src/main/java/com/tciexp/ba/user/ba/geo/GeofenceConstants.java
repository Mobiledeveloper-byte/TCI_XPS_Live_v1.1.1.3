package com.tciexp.ba.user.ba.geo;

import com.google.android.gms.maps.model.LatLng;

import java.util.HashMap;

public class GeofenceConstants {

    /**
     * Used to set an expiration time for a geofence. After this amount of time Location Services
     * stops tracking the geofence.
     */
    private static final long GEOFENCE_EXPIRATION_IN_HOURS = 12;

    public static final String GEOFENCE_ALERT_MESSAGE = "MSG";

    /**
     * For this sample, geofences expire after twelve hours.
     */
    static final long GEOFENCE_EXPIRATION_IN_MILLISECONDS =
            GEOFENCE_EXPIRATION_IN_HOURS * 60 * 60 * 1000;

//    static final float GEOFENCE_RADIUS_IN_METERS = 1609; // 1 mile, 1.6 km
    static final float GEOFENCE_RADIUS_IN_METERS = 50; // 50 meter

    static final HashMap<String, LatLng> MY_LOCATIONS_LAT_LON = new HashMap<>();

    static {
        MY_LOCATIONS_LAT_LON.put("XCRP", new LatLng(28.4444, 77.0406));
    }

    static final String TAG_OUTPUT = "OUTPUT";
}
