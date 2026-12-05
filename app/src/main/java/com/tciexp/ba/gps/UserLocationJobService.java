package com.tciexp.ba.gps;

import android.content.Context;
import android.location.Address;
import android.os.Handler;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;


import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.db.GpsSyncOperations;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

public class UserLocationJobService extends Worker {
    private static final String TAG = "UserLocationService";
    public static final String LATITUDE = "lat";
    public static final String LONGITUDE = "lon";
    private List<Address> addressList;
    private Handler handler;
    //final Handler handler = new Handler();
    //    private GpsLocationTracker tracker;
    private LocationPlayServiceTracker tracker;

    private String address = "";
    private double lat = 0.0, lon = 0.0;
    private Context context;
    public static final String TASK_DESC = "task_desc";
    Date currentTime = Calendar.getInstance().getTime();

    public UserLocationJobService(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        Log.e(TAG, "UserLocationJobService called for this worker: "+currentTime);
    }


    public void getLocations() {
        address = null;

        if (Util.isNetworkAvailable(getApplicationContext())) {
            address = tracker.getUserAddress(lat, lon);

            /*
             *  Dont send immediately to webservice...First put in DB
             */

            final long insertId = saveLocationToDB("Successfully saved!");

            /*
             *  NOTE : if there is any location in local DB SYNC that with webservice
             */

            ArrayList<HashMap<String, String>> allLocationsList = GpsSyncOperations.retrieveAllLocations(getApplicationContext());
            Log.d(TAG, "onHandleIntent: allLocations ===========> " + allLocationsList);

            ArrayList<HashMap<String, String>> dbLocationsList = GpsSyncOperations.retrieveLocationsToSync(getApplicationContext());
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
                                    new BaLocationAsyncTask(getApplicationContext(), dbId, Double.valueOf(dbLat), Double.valueOf(dbLon), geoAddress, date).execute();
                                }
                            });
                        } else {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    new BaLocationAsyncTask(getApplicationContext(), dbId, Double.valueOf(dbLat), Double.valueOf(dbLon), "NA", date).execute();
                                }
                            });
                        }
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                new BaLocationAsyncTask(getApplicationContext(), dbId, Double.valueOf(dbLat), Double.valueOf(dbLon), dbAddress, date).execute();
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
        String baCode = Util.getStringPreferences(getApplicationContext(), "BA_CODE", "");
        String imei = Util.getStringPreferences(getApplicationContext(), Util.PREFS_IMEI, "");
        //String imei = "359843051338929";
        if (address == null)
            address = "";
        long insertId = GpsSyncOperations.insertLocation(getApplicationContext(), baCode, imei, String.valueOf(lat), String.valueOf(lon), address);
        Log.d(TAG, "run: isInsertLocationSuccess===> " + insertId);
        return insertId;
    }

    private void runOnUiThread(Runnable runnable) {
        handler = new Handler();
        handler.post(runnable);
    }


    @NonNull
    @Override
    public Result doWork() {
        Log.e(TAG, "DoWork called for this worker: "+currentTime);
       /* tracker = new LocationPlayServiceTracker(getApplicationContext());
        tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
            @Override
            public void onConnect(Location lastLocation) {
                if (lastLocation != null) {
                    Log.d(TAG, "onConnect: ===> " + lastLocation.getLatitude() + " lon:: " + lastLocation.getLongitude());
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
        tracker.stopLocationUpdates();*/

        return Result.success();
    }


}
