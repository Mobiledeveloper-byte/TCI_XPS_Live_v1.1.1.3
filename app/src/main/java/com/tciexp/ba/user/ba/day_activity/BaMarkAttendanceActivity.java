package com.tciexp.ba.user.ba.day_activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;

import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.tciexp.ba.R;
import com.tciexp.ba.databinding.BaMarkAttendanceBinding;
import com.tciexp.ba.gps.LocationPlayServiceTracker;
import com.tciexp.ba.soap_sync_data.FindDistanceUsingGoogleApiAsync;
import com.tciexp.ba.user.ba.geo.GeofenceModel;
import com.tciexp.ba.user.ba.geo.GeofencingHelper;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringOnlyResponse;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.json.JSONException;
import org.json.JSONObject;

import static com.tciexp.ba.util.Util.PREFS_GEOFENCE_ATTENDANCE_RES_MSG;

public class BaMarkAttendanceActivity extends Activity {
    private static final String TAG = "BaMarkAttendanceAct";
    private BaMarkAttendanceBinding binding;
    public static final String DUMMY_TIME = "00:00";
    private GeofencingHelper geofencingHelper;
    private final int REQUEST_PERMISSIONS_REQUEST_CODE = 1;
    Double currentLat=0.0,currentLon=0.0,branchLat=0.0,branchLon=0.0;
    LocationPlayServiceTracker tracker;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

//        Util.orientationForOreo(this);

        binding = DataBindingUtil.setContentView(this, R.layout.ba_mark_attendance);

        tracker = new LocationPlayServiceTracker(this);


        // The flow of method call matters, it should not be changed
        resetDateTimeIfOldDate();
        initTime();
        setStartButtonVisibility();

        onStartClicked();
        onStartOtherClicked();
        onGoogleMapsClicked();

        // Init Geofence helper
        geofencingHelper = new GeofencingHelper(this);
        initExtras();

        if (!checkLocationServiceEnabled()) {
            showAlertToTurnOnGps();
        }




    }

    private void initExtras() {
//        String msg = getIntent().getStringExtra(GEOFENCE_ALERT_MESSAGE);
        String msg = Util.getStringPreferences(this, PREFS_GEOFENCE_ATTENDANCE_RES_MSG, "").trim();

        binding.tvEndDayMsg.setVisibility(View.GONE);
        binding.tvAttendanceLoading.setVisibility(View.GONE);
        binding.pbAttendanceLoading.setVisibility(View.GONE);

        if (msg != null) {
            binding.tvEndDayMsg.setText(msg);
            binding.tvEndDayMsg.setVisibility(View.VISIBLE);
            // Reset msg after setting text
            Util.saveStringPreferences(this, PREFS_GEOFENCE_ATTENDANCE_RES_MSG, "");
//            binding.btStart.setVisibility(View.GONE);

            if(msg.equalsIgnoreCase("Attendance Marked Successfully")){
                tracker.stopLocationUpdates();
            }
        }

    }

    public void resetAttendance(View v) {
        Intent intent = getIntent();
        startActivity(intent);
        finish();
    }

    private void resetDateTimeIfOldDate() {
        String lastDateOnly = Util.getStringPreferences(this, Util.PREFS_USER_ENTRY_DATE, "");
        String currDateOnly = Util.getSQLformattedDateOnly(Util.sqliteCurrentDate());

        // If Date is another than Current Date - reset Date/Time
        if (!lastDateOnly.equals(currDateOnly)) {
            Util.saveStringPreferences(this, Util.PREFS_USER_ENTRY_DATE, "");
            //Util.saveStringPreferences(this, Util.PREFS_USER_START_TIME, "12:21");
        }
    }

    private void initTime() {
        String lastDate = Util.getStringPreferences(this, Util.PREFS_USER_ENTRY_DATE, "");

        String startTime = Util.getStringPreferences(this,  Util.PREFS_USER_START_TIME, DUMMY_TIME);
//        String endTime = Util.getStringPreferences(this,
//                Util.PREFS_USER_END_TIME, DUMMY_TIME);

        String currDateOnly = Util.getSQLformattedDateOnly(Util.sqliteCurrentDate());

        binding.tvStartTime.setText(!currDateOnly.equals(lastDate) || !lastDate.isEmpty() ? startTime : DUMMY_TIME);
//        binding.tvStartTime.setText(!currDateOnly.equals(lastDate) || !lastDate.isEmpty() ? startTime : DUMMY_TIME);
    }

    private void onStartClicked() {
        binding.btStart.setOnClickListener(v -> {

            if (!checkLocationServiceEnabled()) {
                showAlertToTurnOnGps();
                return;
            }

            // check Geofence not Empty
            String lat = Util.getStringPreferences(this, Util.PREFS_SESSION_LAT, "0.0");
            String lon = Util.getStringPreferences(this, Util.PREFS_SESSION_LON, "0.0");



            if (lat.isEmpty() && lon.isEmpty()) {
                String msg = "Cannot mark attendance, Branch Geo-coordinates does not exist";
                Util.showAlertMessage(this, "Alert", msg, 0);
//                Toast.makeText(this, "Branch Geo-cordinates not exist", Toast.LENGTH_SHORT).show();
                return;
            }

            binding.tvEndDayMsg.setVisibility(View.VISIBLE);
            binding.tvAttendanceLoading.setVisibility(View.VISIBLE);
            binding.pbAttendanceLoading.setVisibility(View.VISIBLE);

            if(currentLat != 0.0){

                getRadiusForAttendance();
            }else {
                // Set geofence
                geofenceXcrp();
            }



            // Set geofence
            //geofenceXcrp();

//            setStartTime();
            // v.setVisibility(View.GONE);

//            finish();
        });
    }

    public void exitMarkingAttendance() {
        String msg = "Please Mark Attendance to proceed for BOOKING/DELIVERY";
        AlertDialog alertDialog = new AlertDialog.Builder(this).create();
        alertDialog.setTitle("Alert");
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setMessage(msg);
        alertDialog.setButton("EXIT", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();

                finish();

                Intent intent = new Intent(BaMarkAttendanceActivity.this, BA_Login.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("userLogoutChoice", "exit");
                startActivity(intent);
            }
        });
        alertDialog.show();
    }

    private void geofenceXcrp() {
//        Toast.makeText(this, "Day started", Toast.LENGTH_SHORT).show();
        String pickupBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        String lat = Util.getStringPreferences(this, Util.PREFS_SESSION_LAT, "0.0");
        String lon = Util.getStringPreferences(this, Util.PREFS_SESSION_LON, "0.0");

        geofencingHelper.addGeofence(new GeofenceModel(pickupBrn, Double.valueOf(lat), Double.valueOf(lon)));
    }

    private void onStartOtherClicked() {
        binding.btStartDummy.setOnClickListener(v -> {
            // Set geofence
            geofenceOthers();
        });
    }

    private void onGoogleMapsClicked() {
        binding.ibGoogleMaps.setOnClickListener(v -> showGoogleMapsLocations());
    }

    private void geofenceOthers() {
//        Toast.makeText(this, "Cannot start day, you are not at XCRP", Toast.LENGTH_SHORT).show();
        geofencingHelper.addGeofence(new GeofenceModel("Other", 28.7041, 77.1025));
    }

//    private void setStartDate() {
//        binding.tvStartDay.setText(Util.mapsCurrentDate());
//    }
//
//    private void setEndDate() {
//        binding.tvEnd.setText(Util.mapsCurrentDate());
//    }

    private void setStartTime() {
        String startTime = Util.currentTime();
        binding.tvStartTime.setText(startTime);

        Util.saveStringPreferences(this, Util.PREFS_USER_START_TIME, startTime);
        String currDateOnly = Util.getSQLformattedDateOnly(Util.sqliteCurrentDate());
        Util.saveStringPreferences(this, Util.PREFS_USER_ENTRY_DATE, currDateOnly);
    }

    private void setStartButtonVisibility() {
        String lastDate = Util.getStringPreferences(this, Util.PREFS_USER_ENTRY_DATE, "");

        // Empty, different - visible
        // else(same) - invisible

        String currDateOnly = Util.getSQLformattedDateOnly(Util.sqliteCurrentDate());
        if (lastDate.isEmpty() || !lastDate.equals(currDateOnly)) {
            binding.btStart.setVisibility(View.VISIBLE);
        } else {
            binding.btStart.setVisibility(View.GONE);
        }
    }

    private void showGoogleMapsLocations() {
        String lat = Util.getStringPreferences(this, Util.PREFS_SESSION_LAT, "");
        String lon = Util.getStringPreferences(this, Util.PREFS_SESSION_LON, "");

        if (lat.isEmpty() || lon.isEmpty() || lat.equals("0.0") || lon.equals("0.0")) {
            Toast.makeText(this, "Valid Lat, Lon does not exist", Toast.LENGTH_SHORT).show();
            return;
        }

//        String lat = "28.7041";
//        String lng = "77.1025";
        String mTitle = "TCI EXPRESS BRANCH";
        String geoUri = "http://maps.google.com/maps?q=loc:" + lat + "," + lon + " (" + mTitle + ")";
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri));
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
            @Override
            public void onConnect(Location lastLocation) {
                if (lastLocation != null) {
                    currentLat = lastLocation.getLatitude();
                    currentLon = lastLocation.getLongitude();

                }
            }
        };

        // Show Mark Attendance Button
        String startTime = Util.getStringPreferences(this,
                Util.PREFS_USER_START_TIME, DUMMY_TIME);
        if (startTime.equals(DUMMY_TIME))
            binding.btStart.setVisibility(View.VISIBLE);
    }

    @Override
    public void onBackPressed() {
        String isAttendanceCompulsory = Util.getStringPreferences(this, Util.PREFS_GEOFENCE_MARK_ATTENDANCE_COMPULAORY,"N");
        if (!isAttendanceCompulsory.equals("Y")) {
            finish();
            return;
        }

        String msg = Util.getStringPreferences(this, PREFS_GEOFENCE_ATTENDANCE_RES_MSG, "").trim();
        if(msg.equalsIgnoreCase("Attendance Marked Successfully") || msg.equals("")){
            tracker.stopLocationUpdates();
        }

        String startTime = Util.getStringPreferences(this,
                Util.PREFS_USER_START_TIME, DUMMY_TIME);

        if (startTime.equals(DUMMY_TIME)) {
            exitMarkingAttendance();
//            String msg = "Please start day to proceed for BOOKING/DELIVERY";
//            Util.showAlertMsgAndKillProcess(this, "Alert", msg, 0);

//            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
//            Util.showAlertMessage(this, "Alert", msg, 0);
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onStop() {
        super.onStop();
        //Log.d(TAG, "onStop: ======> onStop CALLED");

        if(tracker != null)
            tracker.stopLocationUpdates();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (geofencingHelper != null)
            geofencingHelper.removeGeofence();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        //Log.d(TAG, "onNewIntent: ======> NEW INTENT CALLED");
        Intent restart = new Intent(this, BaMarkAttendanceActivity.class);
        startActivity(restart);
        finish();
    }

    /**
     * LOCATION SERVICES on check
     */

    private boolean checkLocationServiceEnabled() {
        LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        boolean gps_enabled = false;

        try {
            gps_enabled = lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
        } catch (Exception ex) {
            Toast.makeText(this, "Location Provider is null", Toast.LENGTH_SHORT).show();
        }

        return gps_enabled;
    }

    private void showAlertToTurnOnGps() {
        // notify user
        String msg = "Please enable Location of device to Mark Attendance. " +
                "After turing on location, mark attendance after at least 10 seconds";
        String enableLocation = "Enable Location";
        String cancel = "Cancel";
        new AlertDialog.Builder(this)
                .setMessage(msg)
                .setPositiveButton(enableLocation, (dialog, which) -> {
                    startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                })
                .setNegativeButton(cancel, null)
                .show();
    }

    private void checkIfLocationIsOn() {
        if (LocationPlayServiceTracker.checkPlayServices()) {
            LocationPlayServiceTracker tracker = new LocationPlayServiceTracker(this);
            tracker.onConnectionSuccess = lastLocation -> {
                lastLocation.getLatitude();
                lastLocation.getLongitude();
            };
        }
    }

    private void askUserToTurnOnLocation() {
        GoogleApiClient googleApiClient = new GoogleApiClient.Builder(this)
                .addApi(LocationServices.API)
                .addConnectionCallbacks(connectionCallbacks)
                .addOnConnectionFailedListener(onConnectionFailedListener).build();
        googleApiClient.connect();

        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(5 * 1000);
        locationRequest.setFastestInterval(2 * 1000);
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest);

        //**************************
        builder.setAlwaysShow(true); //this is the key ingredient
        //**************************

        PendingResult<LocationSettingsResult> result =
                LocationServices.SettingsApi.checkLocationSettings(googleApiClient, builder.build());
        result.setResultCallback(new ResultCallback<LocationSettingsResult>() {
            @Override
            public void onResult(@NonNull LocationSettingsResult result) {
                final Status status = result.getStatus();
//                final LocationSettingsStates state = result.getLocationSettingsStates();

                switch (status.getStatusCode()) {
                    case LocationSettingsStatusCodes.SUCCESS:


                        break;
                    case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                        // Location settings are not satisfied. But could be fixed by showing the user
                        // a dialog.
                        try {
                            // Show the dialog by calling startResolutionForResult(),
                            // and check the result in onActivityResult().
                            status.startResolutionForResult(
                                    BaMarkAttendanceActivity.this, 1000);
                        } catch (IntentSender.SendIntentException e) {
                            // Ignore the error.
                        }
                        break;
                    case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                        break;
                }
            }
        });
    }

    GoogleApiClient.ConnectionCallbacks connectionCallbacks = new GoogleApiClient.ConnectionCallbacks() {
        @Override
        public void onConnected(@Nullable Bundle bundle) {
            Toast.makeText(BaMarkAttendanceActivity.this, "CONNECTED GPS", Toast.LENGTH_SHORT).show();
        }

        @Override
        public void onConnectionSuspended(int i) {
            Toast.makeText(BaMarkAttendanceActivity.this, "GPS SUSPENDED", Toast.LENGTH_SHORT).show();
        }
    };

    GoogleApiClient.OnConnectionFailedListener onConnectionFailedListener = connectionResult -> {
        // Connection Failed
        Toast.makeText(this, "GPS Connection failed", Toast.LENGTH_SHORT).show();
    };

    protected void onStart() {
        super.onStart();
        // check login date
        Handler handler=new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if(Util.checkLoginSession(BaMarkAttendanceActivity.this)){
                    return;
                }
            }
        },1000);
        //Log.e("Start:","Start flag");

    }

    private void getRadiusForAttendance(){
        final float geofence_radius = Util.getFloatPreferences(this, Util.PREFS_GEOFENCE_RADIUS, 100);
        branchLat = Double.valueOf(Util.getStringPreferences(this, Util.PREFS_SESSION_LAT, "0"));
        branchLon = Double.valueOf(Util.getStringPreferences(this, Util.PREFS_SESSION_LON, "0"));

       /* new FindDistanceUsingGoogleApiAsync(this, currentLat, currentLon, branchLat, branchLon, new StringResponseAsync() {
            @Override
            public void onApiResult(String result) {
                //Log.d("distance=>",result);0
                String[] value = result.split(" ");
                if(value[1].equalsIgnoreCase("m")){
                    if(Float.parseFloat(value[0]) <= geofence_radius){
                        tracker.stopLocationUpdates();
                        callAttendanceWebService();
                    }else {
                        String msg = "You are outside of the Branch location";
                        Util.saveStringPreferences(BaMarkAttendanceActivity.this, PREFS_GEOFENCE_ATTENDANCE_RES_MSG, msg);
                        initExtras();
                    }
                }else {
                    String msg = "You are outside of the Branch location";
                    Util.saveStringPreferences(BaMarkAttendanceActivity.this, PREFS_GEOFENCE_ATTENDANCE_RES_MSG, msg);
                    initExtras();
                }
            }
        }).execute();*/

        double distance =  Util.CalculationByDistance(currentLat, currentLon, branchLat, branchLon);
        if(distance <= geofence_radius){
            tracker.stopLocationUpdates();
            callAttendanceWebService();

//            SharedPreferences sharedPreferences = getSharedPreferences("MySharedPref", MODE_PRIVATE);
//            SharedPreferences.Editor myEdit = sharedPreferences.edit();
//
//            // write all the data entered by the user in SharedPreference and apply
//            myEdit.putString("latitudedevbiswas", ""+currentLat);
//            myEdit.putString("latitudedevbiswas", ""+currentLon);
//            myEdit.apply();

        }else {
            String msg = "You are outside of the Branch location";
            Util.saveStringPreferences(BaMarkAttendanceActivity.this, PREFS_GEOFENCE_ATTENDANCE_RES_MSG, msg);
            initExtras();
        }

    }

    private void callAttendanceWebService(){
        new BaMarkAttendanceAsync(null, this, "IN", new DelegateStringOnlyResponse() {
            @Override
            public void apiResponse(String response) {
                if (response != null) {
                    try {
                        JSONObject jObj = new JSONObject(response);
                        String inTime = jObj.getString("IN_TIME");
                        String msg = jObj.getString("MESSAGE");
                        String flag = jObj.getString("FLAG");
                        Util.saveStringPreferences(BaMarkAttendanceActivity.this, PREFS_GEOFENCE_ATTENDANCE_RES_MSG, msg);
                        if (flag.equals("SUCCESS")) {
                            Util.saveStringPreferences(BaMarkAttendanceActivity.this, Util.PREFS_USER_START_TIME, inTime.split(" ")[1]);
                            String currDateOnly = Util.getSQLformattedDateOnly(Util.sqliteCurrentDate());
                            Util.saveStringPreferences(BaMarkAttendanceActivity.this, Util.PREFS_USER_ENTRY_DATE, currDateOnly);

                            resetDateTimeIfOldDate();
                            initTime();
                            setStartButtonVisibility();
                            initExtras();
                        }else {
                            initExtras();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                } else {
                    String msg = getResources().getString(R.string.alert_msg_server_error);
                    Util.saveStringPreferences(BaMarkAttendanceActivity.this, PREFS_GEOFENCE_ATTENDANCE_RES_MSG, msg);
                    initExtras();
                }
            }
        }).execute();
    }

}
