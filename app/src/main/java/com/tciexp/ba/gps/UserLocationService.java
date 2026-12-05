package com.tciexp.ba.gps;

import android.app.IntentService;
import android.content.Intent;
import android.location.Address;
import android.location.Location;
import android.os.Build;
import android.os.Handler;
import android.util.Log;

import androidx.annotation.Nullable;

import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.db.GpsSyncOperations;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * Created by IT_NAVDEEP on 6/15/2017.
 */

public class UserLocationService extends IntentService  {
    private static final String TAG = "UserLocationService";
    public static final String LATITUDE = "lat";
    public static final String LONGITUDE = "lon";
    private List<Address> addressList;
    private Handler handler;
    //    private GpsLocationTracker tracker;
    private LocationPlayServiceTracker tracker;

    private String address = "";
    private double lat = 0.0, lon = 0.0;
    Date currentTime = Calendar.getInstance().getTime();
    public UserLocationService() {
        super(TAG);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onConnect: ===> No Location onCreate: "+currentTime);
        handler = new Handler();
        super.onCreate();

        tracker = new LocationPlayServiceTracker(UserLocationService.this);
        tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
            @Override
            public void onConnect(Location lastLocation) {
                if (lastLocation != null) {
                    ///Log.d(TAG, "onConnect: ===> " + lastLocation.getLatitude() + " lon:: " + lastLocation.getLongitude());
                    lat = lastLocation.getLatitude();
                    lon = lastLocation.getLongitude();
                    getLocations();
                } else {
                    Log.d(TAG, "onConnect: ===> No Location");
                    saveLocationToDB("No location");
                }
            }
        };

        // Stop updates so that it did not consume battery
        tracker.stopLocationUpdates();
    }



    public void getLocations() {
        address = null;

        if (Util.isNetworkAvailable(UserLocationService.this)) {
            address = tracker.getUserAddress(lat, lon);

                /*
                 *  Dont send immediately to webservice...First put in DB
                 */

            final long insertId = saveLocationToDB("Successfully saved!");

            /*
            *  NOTE : if there is any location in local DB SYNC that with webservice
            */

            ArrayList<HashMap<String, String>> allLocationsList = GpsSyncOperations.retrieveAllLocations(UserLocationService.this);
            Log.d(TAG, "onHandleIntent: allLocations ===========> " + allLocationsList);

            ArrayList<HashMap<String, String>> dbLocationsList = GpsSyncOperations.retrieveLocationsToSync(UserLocationService.this);
            if (!dbLocationsList.isEmpty()) {
                Log.d(TAG, "onHandleIntent: dbLocationsList =======> " + dbLocationsList.toString());

                int len = dbLocationsList.size();
                for (int i = 0; i < len; i++) {
                    final String dbLat = dbLocationsList.get(i).get(DBHandler_Delivery.LOC_LATITUDE);
                    final String dbLon = dbLocationsList.get(i).get(DBHandler_Delivery.LOC_LONGITUDE);
                    final String dbAddress = dbLocationsList.get(i).get(DBHandler_Delivery.LOC_ADDRESS);
                    final String dbId = dbLocationsList.get(i).get(DBHandler_Delivery.KEY_ID);
                    final String dbDate = dbLocationsList.get(i).get(DBHandler_Delivery.LOC_CURR_DATE);

                    final String date = Util.dateFormatWebservice(dbDate);

                    if (dbAddress.isEmpty()) {
                        final String geoAddress = tracker.getUserAddress(Double.valueOf(dbLat), Double.valueOf(dbLon));
                        if (geoAddress != null && !geoAddress.isEmpty()) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    new BaLocationAsyncTask(UserLocationService.this, dbId, Double.valueOf(dbLat), Double.valueOf(dbLon), geoAddress, date).execute();
                                }
                            });
                        } else {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    new BaLocationAsyncTask(UserLocationService.this, dbId, Double.valueOf(dbLat), Double.valueOf(dbLon), "NA", date).execute();
                                }
                            });
                        }
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                new BaLocationAsyncTask(UserLocationService.this, dbId, Double.valueOf(dbLat), Double.valueOf(dbLon), dbAddress, date).execute();
                            }
                        });
                    }
                }
            }
        } else {
            saveLocationToDB("N/W not available");
        }
    }

    private long saveLocationToDB(String msg) {
        // Store the location to local DB
        Log.d(TAG, "run: MSG_flag ===>  " + msg);
        String baCode = Util.getStringPreferences(UserLocationService.this, "BA_CODE", "");
        String imei = Util.getStringPreferences(UserLocationService.this, Util.PREFS_IMEI, "");
        //String imei = "359843051338929";
        if (address == null)
            address = "";
        long insertId = GpsSyncOperations.insertLocation(UserLocationService.this, baCode, imei, String.valueOf(lat), String.valueOf(lon), address);
        Log.d(TAG, "run: isInsertLocationSuccess===> " + insertId);
        return insertId;
    }

    private void runOnUiThread(Runnable runnable) {
        handler.post(runnable);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected void onHandleIntent(@Nullable Intent intent) {
        Log.d(TAG, "run: =====> UserLocationService running!!: "+currentTime);

        // Set Another Alarm for DOZE mode
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StartAlarmReceiver.setAlarmDoze(UserLocationService.this);
        }

        // Delete 30 days old records
        GpsSyncOperations.deleteUserLocationRecord(UserLocationService.this);

        if (intent != null)
            StartAlarmReceiver.completeWakefulIntent(intent);
    }


}
