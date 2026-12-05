package com.tciexp.ba.gps;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.util.Log;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.tciexp.ba.commons.App;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import static com.google.android.gms.location.LocationServices.FusedLocationApi;

/**
 * Created by IT_NAVDEEP on 7/6/2017.
 */

public class LocationPlayServiceTracker implements GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener,LocationListener  {
    private static final String TAG = "LocationPlayServicTrack";
    public OnConnectedPlayService onConnectionSuccess;
    private final static int PLAY_SERVICES_RESOLUTION_REQUEST = 1000;
    private Context mContext;
    // Google client to interact with Google API
    public static GoogleApiClient mGoogleApiClient;
    private LocationRequest mLocationRequest;

    // Location updates intervals in sec
    private static int UPDATE_INTERVAL = 10000; // 10 sec
    private static int FATEST_INTERVAL = 5000; // 5 sec
    private static int DISPLACEMENT = 10; // 10 meters

    public LocationPlayServiceTracker(Context context) {
        this.mContext = context;

        if (checkPlayServices()) {
            buildGoogleApiClient();
            createLocationRequest();
        }

        if (mGoogleApiClient != null) {
            mGoogleApiClient.connect();
        }

    }

    protected void createLocationRequest() {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(UPDATE_INTERVAL);
        mLocationRequest.setFastestInterval(FATEST_INTERVAL);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        mLocationRequest.setSmallestDisplacement(DISPLACEMENT);
    }

    /**
     * Method to verify google play services on the device
     */
    public static boolean checkPlayServices() {
        int resultCode = GooglePlayServicesUtil.isGooglePlayServicesAvailable(App.context);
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

    /**
     * Creating google api client object
     */
    protected synchronized void buildGoogleApiClient() {
        mGoogleApiClient = new GoogleApiClient.Builder(mContext)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API).build();
    }

    /**
     * Google api callback methods
     */

    @Override
    public void onConnected(@Nullable Bundle bundle) {
        try{
            if (ContextCompat.checkSelfPermission(mContext, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(mContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

                Location lastLocation = FusedLocationApi.getLastLocation(LocationPlayServiceTracker.mGoogleApiClient);
                if(lastLocation != null){
                    onConnectionSuccess.onConnect(lastLocation);
                }
                startLocationUpdates();

            }
        }catch (Exception e){
            e.getMessage();
            //Util.showAlertMessage(mContext, "", "Please allow location permission 'Allow all the time'!", 0);
        }
    }


    @Override
    public void onConnectionSuspended(int i) {
        mGoogleApiClient.connect();
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
        Log.d(TAG, "onConnectionFailed: ===> Connection Failed");
    }

    public void stopLocationUpdates() {
        if (mGoogleApiClient != null &&mGoogleApiClient.isConnected()) {
            mGoogleApiClient.disconnect();
        }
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

    protected void startLocationUpdates() {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        mLocationRequest.setInterval(UPDATE_INTERVAL);
        mLocationRequest.setFastestInterval(FATEST_INTERVAL);
        if (ActivityCompat.checkSelfPermission(mContext, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(mContext, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(mContext, "Enable Permissions", Toast.LENGTH_LONG).show();
        }

        LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleApiClient, mLocationRequest, this);

    }

    @Override
    public void onLocationChanged(Location location) {
        //if(location!=null)
         //   Toast.makeText(mContext,"Latitude : "+location.getLatitude()+" , Longitude : "+location.getLongitude(),Toast.LENGTH_LONG).show();


        Log.d(TAG, "Latitude : "+location.getLatitude()+" , Longitude : "+location.getLongitude());

    }


    public interface OnConnectedPlayService {
        void onConnect(Location lastLocation);
    }
}
