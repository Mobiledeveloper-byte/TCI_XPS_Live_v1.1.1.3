package com.tciexp.ba.gps;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import android.util.Log;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.tciexp.ba.commons.App;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Created by IT_NAVDEEP on 6/14/2017.
 */

public class GpsLocationTracker implements GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener, LocationListener {
    private static final String TAG = "GpsLocationTracker";
    private final Context mContext;

    // flag for GPS status
    boolean isGPSEnabled = false;

    // flag for network status
    boolean isNetworkEnabled = false;

    // flag for GPS status
    boolean canGetLocation = false;

    Location location; // location
    double latitude; // latitude
    double longitude; // longitude

    // The minimum distance to change Updates in meters
    private static final long MIN_DISTANCE_CHANGE_FOR_UPDATES = 10; // 10 meters

    // The minimum time between updates in milliseconds
    private static final long MIN_TIME_BW_UPDATES = 1000 * 60; // 1 minute
    private static int DISPLACEMENT = 10; // 10 meters
    private static int UPDATE_INTERVAL = 10000; // 10 sec
    private static int FATEST_INTERVAL = 5000; // 5 sec

    // Declaring a Location Manager
    //protected LocationManager locationManager;

    private LocationRequest locationRequest;
    private GoogleApiClient googleApiClient;


    public GpsLocationTracker(Context context) {
        this.mContext = context;


        if (checkPlayServices()) {
            createGoogleApiClient();
        }

        if (googleApiClient != null) {
            googleApiClient.connect();
        }

        getLocation();

    }

    protected void createGoogleApiClient(){
        googleApiClient = new GoogleApiClient.Builder(mContext).
                addApi(LocationServices.API).
                addConnectionCallbacks(this).
                addOnConnectionFailedListener(this).build();

        createLocationRequest();

    }

    @SuppressLint("RestrictedApi")
    protected void createLocationRequest() {
        locationRequest = new LocationRequest();
        locationRequest.setInterval(UPDATE_INTERVAL);
        locationRequest.setFastestInterval(FATEST_INTERVAL);
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setSmallestDisplacement(DISPLACEMENT);
    }
    public static boolean checkPlayServices() {
        int resultCode = GooglePlayServicesUtil
                .isGooglePlayServicesAvailable(App.context);
        if (resultCode != ConnectionResult.SUCCESS) {
//            if (GooglePlayServicesUtil.isUserRecoverableError(resultCode)) {
//                GooglePlayServicesUtil.getErrorDialog(resultCode,((Activity) context),
//                        PLAY_SERVICES_RESOLUTION_REQUEST).show();
//            } else {
//                Toast.makeText(App.context,
//                        "This device is not GPS supported.", Toast.LENGTH_LONG)
//                        .show();
//            }
            return false;
        }
        return true;
    }

    public Location getLocation() {
        try {
            if (!isGPSEnabled && !isNetworkEnabled) {
                // no network provider is enabled
                //mContext.startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
            } else {
                // Check permissions
                if (ContextCompat.checkSelfPermission(mContext, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                        ContextCompat.checkSelfPermission(mContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    this.canGetLocation = true;
                    // First get location from Network Provider

                    if (location != null) {
                        latitude = location.getLatitude();
                        longitude = location.getLongitude();
                    }

                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return location;
    }

    public String getUserAddress(double lat, double lon) {
        List<Address> addressList;
        //double lat = intent.getDoubleExtra(UserLocationService.LATITUDE, 0.0);
        //double lon = intent.getDoubleExtra(UserLocationService.LONGITUDE, 0.0);

        Geocoder geocoder = new Geocoder(mContext, Locale.getDefault());
        try {
            addressList = geocoder.getFromLocation(lat, lon, 1);
            if (addressList != null) {
                if (!addressList.isEmpty()) {
                    final String address = addressList.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
                    final String city = addressList.get(0).getLocality();
                    final String state = addressList.get(0).getAdminArea();
                    final String country = addressList.get(0).getCountryName();
                    final String postalCode = addressList.get(0).getPostalCode();

                    // Service to runOnUiThread
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            Toast.makeText(UserLocationService.this, address + "\n" + city + "\n" + state + "\n" + country + "\n" + postalCode, Toast.LENGTH_SHORT).show();
//                        }
//                    });

                    return (new StringBuilder().append(address).append(",").append(city).append(",").
                            append(state).append(",").append(country).append(",").append(postalCode)).toString();

                    //Toast.makeText(this, address + "\n" + city + "\n" + state + "\n" + country + "\n" + postalCode, Toast.LENGTH_SHORT).show();
                } else {
                    Log.d(TAG, "getUserAddress: ======> Cant get Address! ");
                    //Toast.makeText(this, "Cant get Address", Toast.LENGTH_SHORT).show();
                }
            } else {
                Log.d(TAG, "getUserAddress: ======> Cant get Address! ");
                //Toast.makeText(this, "Cant get Address! ", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Log.e(TAG, "getUserAddress: =========> ", e);
            //Toast.makeText(this, "Error getting location address!", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
        return null;
    }

    private Location getLastKnownLocation(LocationManager locationManager) {
        Location bestLocation = null;

        if (ContextCompat.checkSelfPermission(mContext, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(mContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            //locationManager = (LocationManager)getApplicationContext().getSystemService(LOCATION_SERVICE);
            List<String> providers = locationManager.getProviders(true);

            for (String provider : providers) {
                Location l = locationManager.getLastKnownLocation(provider);
                if (l == null) {
                    continue;
                }
                if (bestLocation == null || l.getAccuracy() < bestLocation.getAccuracy()) {
                    // Found best last known location: %s", l);
                    bestLocation = l;
                }
            }
        }
        return bestLocation;
    }

    /**
     * Stop using GPS listener
     * Calling this function will stop using GPS in your app
     */
    public void stopUsingGPS() {
        /*if (locationManager != null) {
            locationManager.removeUpdates(GpsLocationTracker.this);
        }*/
    }

    /**
     * Function to get latitude
     */
    public double getLatitude() {
        if (location != null) {
            latitude = location.getLatitude();
        }

        // return latitude
        return latitude;
    }

    /**
     * Function to get longitude
     */
    public double getLongitude() {
        if (location != null) {
            longitude = location.getLongitude();
        }

        // return longitude
        return longitude;
    }

    /**
     * Function to check GPS/wifi enabled
     *
     * @return boolean
     */
    public boolean canGetLocation() {
        return this.canGetLocation;
    }

    /**
     * Function to show settings alert dialog
     * On pressing Settings button will lauch Settings Options
     */
    public void showSettingsAlert() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(mContext);

        // Setting Dialog Title
        alertDialog.setTitle("GPS settings");

        // Setting Dialog Message
        alertDialog.setMessage("GPS is not enabled. Do you want to go to settings menu?");

        // On pressing Settings button
        alertDialog.setPositiveButton("Settings", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                mContext.startActivity(intent);
            }
        });

        // on pressing cancel button
        alertDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        // Showing Alert Message
        alertDialog.show();
    }

    @Override
    public void onLocationChanged(Location location) {
        if (location != null) {
            latitude = location.getLatitude();
            longitude = location.getLongitude();
            //Toast.makeText(mContext,"Latitude : " + location.getLatitude() + "\nLongitude : " + location.getLongitude(),Toast.LENGTH_LONG).show();
        }
    }


    @Override
    public void onConnected(@Nullable Bundle bundle) {
        location = LocationServices.FusedLocationApi.getLastLocation(googleApiClient);

        if (location != null) {
            latitude = location.getLatitude();
            longitude = location.getLongitude();

            //Log.d(TAG, "latitude longitude: ============>" + latitude + ", " + longitude);
        }

        LocationServices.FusedLocationApi.requestLocationUpdates(googleApiClient, locationRequest, this);
    }

    @Override
    public void onConnectionSuspended(int i) {

    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }
}
