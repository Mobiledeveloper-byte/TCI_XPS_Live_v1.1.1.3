package com.tciexp.ba.openstreetmapba;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.tciexp.ba.BuildConfig;
import com.tciexp.ba.R;
import com.tciexp.ba.gps.LocationPlayServiceTracker;
import com.tciexp.ba.openstreetmapba.anim.ExpandCollapseViewAnim;
import com.tciexp.ba.openstreetmapba.commons.AppConstants;
import com.tciexp.ba.openstreetmapba.map_options.BaLocationRoute;
import com.tciexp.ba.openstreetmapba.map_options.CurrentLocation;
import com.tciexp.ba.openstreetmapba.map_options.DeliveryLocation;
import com.tciexp.ba.openstreetmapba.model.BaLocationsModel;
import com.tciexp.ba.openstreetmapba.network.AsyncResponseJsonObject;
import com.tciexp.ba.openstreetmapba.network.BaLocationsAsync;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.OverlayItem;
import org.osmdroid.views.overlay.PathOverlay;
import org.osmdroid.views.overlay.infowindow.InfoWindow;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by IT_NAVDEEP on 12/21/2017.
 */

public class MapsMainActivity extends Activity implements View.OnClickListener {
    private static final String TAG = "MapsMainActivity";
    private static final String MAP_TYPE_BA_VEHICLE = "BV";
    private static final String MAP_TYPE_BA_ROUTE = "BR";
    private static final String MAP_TYPE_LAST_LOC = "LL";
    private static final String MAP_TYPE_DELIVERY_LOC = "DL";
    private IMapController mMapController;
    private MapView map;
    private LinearLayout mMapOptions;
    private View mDrawer;
    private boolean alternateClick = false;
    private ProgressDialog pd = null;
    private ImageButton mOptions;
    public static final int REQUEST_LOCATION_ON_DEMAND = 1;
    // Initialize map location for DELIVERY DETAILS
    private static String mMapOption = MapsMainActivity.MAP_TYPE_DELIVERY_LOC;
    private LinearLayout llBaVehicle,llBaRoute, llLastLoc, llDeliveryLoc;
    private ImageButton baVehicleLocation,lastLocation, scheduleLocation, deliveryLocation;
    private double latitude = 0.0, longitude = 0.0;
    private LocationPlayServiceTracker tracker;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Context ctx = getApplicationContext();
        //important! set your user agent to prevent getting banned from the osm servers
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        // Setting the USER AGENT
        Configuration.getInstance().setUserAgentValue(BuildConfig.APPLICATION_ID);

        setContentView(R.layout.osm_activity_main);

        mMapOptions = (LinearLayout) findViewById(R.id.layout_map_options);
        mDrawer = findViewById(R.id.layout_drawer);
        /**
         *  Header - Map MENU options
         */
        lastLocation = findViewById(R.id.ibtn_curr_location);
        baVehicleLocation = findViewById(R.id.ibtn_ba_vehicle_location);
        scheduleLocation = findViewById(R.id.ibtn_ba_schedule_location);
        deliveryLocation = findViewById(R.id.ibtn_ba_delivery_location);
        baVehicleLocation.setOnClickListener(this);
        lastLocation.setOnClickListener(this);
        scheduleLocation.setOnClickListener(this);
        deliveryLocation.setOnClickListener(this);

        llBaVehicle = findViewById(R.id.layout_ba_vehicle);
        llBaRoute = findViewById(R.id.layout_ba_schedule);
        llLastLoc = findViewById(R.id.layout_last_location);
        llDeliveryLoc = findViewById(R.id.layout_ba_delivery);
        llBaVehicle.setOnClickListener(this);
        llBaRoute.setOnClickListener(this);
        llLastLoc.setOnClickListener(this);
        llDeliveryLoc.setOnClickListener(this);

        mOptions = (ImageButton) findViewById(R.id.btn_map_options);
        mOptions.setOnClickListener(this);

        mMapOptions.setOnClickListener(this);
        mDrawer.setOnClickListener(this);

        map = (MapView) findViewById(R.id.map);
        map.setTileSource(TileSourceFactory.MAPNIK);

        // default zoom buttons
        map.setBuiltInZoomControls(true);
        map.setMultiTouchControls(true);

        mMapController = map.getController();
        mMapController.setZoom(12);

        pd = new ProgressDialog(this);
        setViewBackgroundColour(deliveryLocation, llDeliveryLoc);

        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE, "");
        String baBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE, "");
        String imeiNo = Util.getStringPreferences(this, Util.PREFS_IMEI, "");

        mMapOption = MapsMainActivity.MAP_TYPE_DELIVERY_LOC;

        String locDate = Util.mapsCurrentDate();
        setOnDemandLocations(baBrn, baCode, locDate, imeiNo);
        map.invalidate();
        getCurrentLocation();



    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.layout_drawer:
            case R.id.btn_map_options:
                if (alternateClick) {
                    alternateClick = false;
//                    mMapOptions.setVisibility(View.VISIBLE);
                    ExpandCollapseViewAnim.expand(mMapOptions);
                    // CHANGE options button title to 'CLOSE'
                    //mOptions.setText("CLOSE");                         //arun
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        mOptions.setImageDrawable(getResources().getDrawable(R.drawable.ic_close_icon,this.getTheme()));
                    } else {
                        mOptions.setImageDrawable(getResources().getDrawable(R.drawable.ic_close_icon));
                    }
                } else {
                    alternateClick = true;
//                    mMapOptions.setVisibility(View.GONE);
                    ExpandCollapseViewAnim.collapse(mMapOptions);
                    //mOptions.setText("OPTIONS");                            //arun

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        mOptions.setImageDrawable(getResources().getDrawable(R.drawable.ic_menu_open_icon,this.getTheme()));
                    } else {
                        mOptions.setImageDrawable(getResources().getDrawable(R.drawable.ic_menu_open_icon));
                    }
                }
                break;

            case R.id.layout_map_options:
                // Last Location layout click listener
                break;

            /**
             *  OSM Header menu -
             */
            case R.id.ibtn_curr_location:
                setViewBackgroundColour(lastLocation, llLastLoc);

                mMapOption = MapsMainActivity.MAP_TYPE_LAST_LOC;
                // Close all infowindow
                InfoWindow.closeAllInfoWindowsOn(map);
                // Clear all previous map rendering
                map.getOverlays().clear();
                // Set cuurent Location
//                CurrentLocation.setCurrentLocation(this, map, mMapController);

                new CurrentLocation(map, this, pd(), mMapController);
                map.invalidate();
                break;

            case R.id.ibtn_ba_schedule_location:
                setViewBackgroundColour(scheduleLocation, llBaRoute);

                // Close all infowindow
                InfoWindow.closeAllInfoWindowsOn(map);
                // Clear all previous map rendering
                map.getOverlays().clear();
                mMapController.setZoom(15);
                // Markers with Route Polyline, Menu - Ba Schedule
//                new RoadRouteAsync(this).execute();
                //  Dummy working
//                new BaLocationRoute(this, map, mMapController);
                mMapOption = MapsMainActivity.MAP_TYPE_BA_ROUTE;
                selectDate();
                map.invalidate();
                break;

            case R.id.ibtn_ba_delivery_location:
                setViewBackgroundColour(deliveryLocation, llDeliveryLoc);

                // Close all infowindow
                InfoWindow.closeAllInfoWindowsOn(map);
                // Clear all previous map rendering
                map.getOverlays().clear();

                mMapOption = MapsMainActivity.MAP_TYPE_DELIVERY_LOC;
                selectDate();
                map.invalidate();
                // Only markers without Routes polyline
//                new DeliveryLocation(this, map, mMapController);

//                setMovingUser();
                break;
            case R.id.ibtn_ba_vehicle_location:
                setViewBackgroundColour(baVehicleLocation,llBaVehicle);
                InfoWindow.closeAllInfoWindowsOn(map);
                map.getOverlays().clear();
               // mMapController.setZoom(15);
                mMapOption = MapsMainActivity.MAP_TYPE_BA_ROUTE;

                GeoPoint startPoint = new GeoPoint(latitude, longitude);
                Marker currMarker = new Marker(map);
                currMarker.setPosition(startPoint);
                currMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                currMarker.setIcon(this.getResources().getDrawable(R.drawable.last_location_icon));
                map.getOverlays().add(currMarker);
                mMapController.setCenter(startPoint);
                mMapController.setZoom(15);

                baVehicleRouteLocation("XGGB", "BA02311", "29-Mar-2021", "911601750560545");

                //Log.d("latLong=>",String.valueOf(latitude)+", "+String.valueOf(longitude));
                //String geoUri = "http://maps.google.com/maps?daddr=28.8703159,76.3116426,28.8339884,76.3053261";
//                Uri gmmIntentUri = Uri.parse("https://www.google.co.in/maps/dir/28.8703159,76.3116426/28.8339884,76.3053261/28.8616124,76.2622599/28.4859285,77.0577598");
//                Intent intent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
//                startActivity(intent);
                map.invalidate();
                break;

/*            case R.id.layout_ba_delivery:
                setViewBackgroundColour(llDeliveryLoc);
                break;

            case R.id.layout_last_location:
                setViewBackgroundColour(llLastLoc);
                break;*/
        }
    }
    private void getCurrentLocation(){
        tracker = new LocationPlayServiceTracker(this);
        tracker.onConnectionSuccess = new LocationPlayServiceTracker.OnConnectedPlayService() {
            @Override
            public void onConnect(Location lastLocation) {
                if (lastLocation != null) {
                    latitude = lastLocation.getLatitude();
                    longitude = lastLocation.getLongitude();
                }
            }
        };
    }







    private void setViewBackgroundColour(View view, View colorView) {
        int[] selectedLayoutIds = {R.id.ibtn_ba_vehicle_location,R.id.ibtn_ba_delivery_location, R.id.ibtn_ba_schedule_location, R.id.ibtn_curr_location};
        int[] colorViewIds = {R.id.layout_ba_vehicle,R.id.layout_ba_delivery, R.id.layout_ba_schedule, R.id.layout_last_location};
        for (int i = 0; i < selectedLayoutIds.length; i++) {
            if (view.getId() == selectedLayoutIds[i]) {
                findViewById(colorView.getId()).setBackgroundColor(getResources().getColor(R.color.sky_blue));
            } else {
                findViewById(colorViewIds[i]).setBackgroundColor(getResources().getColor(R.color.white));
            }
        }
    }

    public void selectDate() {
        Intent intent = new Intent(this, BaLocationsOnDemandActivity.class);
        intent.putExtra(AppConstants.MAP_OPTION, mMapOption);
        startActivityForResult(intent, REQUEST_LOCATION_ON_DEMAND);
//        new BaLocationsAsync("XGGN", "B69A", "04-JAN-2018", mapOption).execute();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case REQUEST_LOCATION_ON_DEMAND:
                if (resultCode == RESULT_OK) {
                    String mapOption = data.getStringExtra(AppConstants.MAP_OPTION);

                    String brnCode = data.getStringExtra(AppConstants.LOC_BRANCH_CODE);
                    String baCode = data.getStringExtra(AppConstants.LOC_BA_CODE);
                    String locDate = data.getStringExtra(AppConstants.LOC_DATE);
                    String imeiNo = data.getStringExtra(AppConstants.LOC_IMEI_NO);

                    // Note:: MAPS_HARCODED ==> IMEI, ba_code, branch
//                    String imeiNo = "353131062667783";
//                    baCode = "C79A";
//                    brnCode = "XSKH";
                    if (mapOption.equals(MapsMainActivity.MAP_TYPE_BA_ROUTE)) {
                        // BR - BA Route location
                        baRouteLocation(brnCode, baCode, locDate, imeiNo);
                    } else if (mapOption.equals(MapsMainActivity.MAP_TYPE_DELIVERY_LOC)) {
                        // DL - BA Delivery Location
                        setOnDemandLocations(brnCode, baCode, locDate, imeiNo);
                    }
                }
//                else {
//                    Toast.makeText(this, "Please select date", Toast.LENGTH_SHORT).show();
//                }
                break;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    /**
     * For Ba Route location
     */
    private void baRouteLocation(String brnCode, String baCode, String locDate, String imeiNo) {
        new BaLocationsAsync(MapsMainActivity.this, brnCode, baCode, locDate, mMapOption, imeiNo, pd(), new AsyncResponseJsonObject() {
            @Override
            public void onProcessFinished(JSONObject res) {
                if (res != null) {
                    try {
                        String status = res.getString("FLAG");
                        if (status.equals("NOTOK")) {
                            Toast.makeText(MapsMainActivity.this, "No record exits", Toast.LENGTH_SHORT).show();
                        } else if (status.equals("SUCCESS")) {
                            ArrayList<BaLocationsModel> baRouteDetails = new ArrayList<>();
                            ArrayList<GeoPoint> geoPoints = new ArrayList<>();

                            String finalResp = res.getString("FINAL");
                            JSONArray jArr = new JSONArray(finalResp);
                            int noOfRecords = jArr.length();

                            for (int i = 0; i < noOfRecords; i++) {
                                JSONObject jObj = jArr.getJSONObject(i);
                                String latitude = jObj.getString("latitude").isEmpty() ? "0.0" : jObj.getString("latitude");
                                String longitude = jObj.getString("longitude").isEmpty() ? "0.0" : jObj.getString("longitude");

                                double lat = Double.parseDouble(latitude);
                                double lon = Double.parseDouble(longitude);
                                geoPoints.add(new GeoPoint(lat, lon));

                                String address = jObj.getString("address");
                                String datetime = jObj.getString("locdate");
                                baRouteDetails.add(new BaLocationsModel(latitude, longitude, address, datetime, ""));
                            }
                            new BaLocationRoute(MapsMainActivity.this, map, mMapController, baRouteDetails, geoPoints, pd());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(MapsMainActivity.this, "An error occured while processing Ba Route", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String msg = getResources().getString(R.string.alert_msg_server_error);
                    Toast.makeText(MapsMainActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }
        }).execute();
    }

    private ProgressDialog pd() {
        if (pd != null) {
            pd = new ProgressDialog(this);
        }
        return pd;
    }


    /**
     * For delivery location
     */
    private void setOnDemandLocations(String brnCode, String baCode, String locDate, String imeiNo) {
        new BaLocationsAsync(MapsMainActivity.this, brnCode, baCode, locDate, mMapOption, imeiNo, pd(), new AsyncResponseJsonObject() {
            @Override
            public void onProcessFinished(JSONObject res) {
                if (res != null) {
                    try {
                        String status = res.getString("FLAG");
                        if (status.equals("NOTOK")) {
                            Toast.makeText(MapsMainActivity.this, "No record exits", Toast.LENGTH_SHORT).show();
                        } else if (status.equals("SUCCESS")) {
                            ArrayList<BaLocationsModel> deliveredDwb = new ArrayList<>();
                            ArrayList<BaLocationsModel> ndrDwb = new ArrayList<>();
                            ArrayList<GeoPoint> geoPoints = new ArrayList<>();

                            String finalResp = res.getString("FINAL");
                            JSONArray jArr = new JSONArray(finalResp);
                            int noOfRecords = jArr.length();

                            for (int i = 0; i < noOfRecords; i++) {
                                JSONObject jObj = jArr.getJSONObject(i);
                                String latitude = jObj.getString("latitude").isEmpty() ? "0.0" : jObj.getString("latitude");
                                String longitude = jObj.getString("longitude").isEmpty() ? "0.0" : jObj.getString("longitude");

                                double lat = Double.parseDouble(latitude);
                                double lon = Double.parseDouble(longitude);
                                geoPoints.add(new GeoPoint(lat, lon));

                                String address = jObj.getString("address");
                                String datetime = jObj.getString("locdate");
                                String dwbDeliveryStatus = jObj.getString("exception_code");

                                if (dwbDeliveryStatus.equals("D00")) {
                                    dwbDeliveryStatus = DeliveryLocation.FLAG_DWB_DELIVERED;
                                    BaLocationsModel model = new BaLocationsModel(latitude, longitude, address, datetime, dwbDeliveryStatus);
                                    deliveredDwb.add(model);
                                } else {
                                    dwbDeliveryStatus = DeliveryLocation.FLAG_DWB_NDR;
                                    BaLocationsModel model = new BaLocationsModel(latitude, longitude, address, datetime, dwbDeliveryStatus);
                                    ndrDwb.add(model);
                                }
                            }
                            // Following class render MAPS for:
                            // DELIVERY = NDR + DELIVERED dockets
                            new DeliveryLocation(deliveredDwb, ndrDwb, MapsMainActivity.this, map, mMapController, geoPoints, pd());
                        } else {
                            Toast.makeText(MapsMainActivity.this, "No details found", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(MapsMainActivity.this, "An error occured while processing Delivery Location", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String msg = getResources().getString(R.string.alert_msg_server_error);
                    Toast.makeText(MapsMainActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }
        }).execute();
    }



    /**
     * For Ba Route location
     */
    private void baVehicleRouteLocation(String brnCode, String baCode, String locDate, String imeiNo) {
        new BaLocationsAsync(MapsMainActivity.this, brnCode, baCode, locDate, mMapOption, imeiNo, pd(), new AsyncResponseJsonObject() {
            @Override
            public void onProcessFinished(JSONObject res) {
                if (res != null) {
                    try {
                        String status = res.getString("FLAG");
                        if (status.equals("NOTOK")) {
                            Toast.makeText(MapsMainActivity.this, "No record exits", Toast.LENGTH_SHORT).show();
                        } else if (status.equals("SUCCESS")) {
                            ArrayList<BaLocationsModel> baRouteDetails = new ArrayList<>();
                            ArrayList<GeoPoint> geoPoints = new ArrayList<>();

                            String finalResp = res.getString("FINAL");
                            JSONArray jArr = new JSONArray(finalResp);
                            int noOfRecords = jArr.length();
                            List<OverlayItem> mItem = new ArrayList<OverlayItem>();
                            Drawable mMarker = MapsMainActivity.this.getResources().getDrawable(R.drawable.ba_vehicle_location_icon);
                            String allLatLong="";
                            for (int i = 0; i < noOfRecords; i++) {
                                JSONObject jObj = jArr.getJSONObject(i);
                                String latitude = jObj.getString("latitude").isEmpty() ? "0.0" : jObj.getString("latitude");
                                String longitude = jObj.getString("longitude").isEmpty() ? "0.0" : jObj.getString("longitude");

                                double lat = Double.parseDouble(latitude);
                                double lon = Double.parseDouble(longitude);
                                geoPoints.add(new GeoPoint(lat, lon));

                                String address = jObj.getString("address");
                                String datetime = jObj.getString("locdate");

/*
                                GeoPoint myposition = new GeoPoint( lat, lon);
                                mMapController.animateTo(myposition);
                                mMapController.setCenter(myposition);
                                mMapController.setZoom(17);
                                Marker marker = new Marker(map);
                                marker.setPosition(myposition);
                                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                                map.getOverlays().add(marker);
                                map.invalidate();*/

                                //allLatLong += latitude+","+longitude+"/";

                                baRouteDetails.add(new BaLocationsModel(latitude, longitude, address, datetime, ""));
                            }
//                            Log.d("allLatLong=>",allLatLong);
//                            Uri gmmIntentUri = Uri.parse("https://www.google.co.in/maps/dir/28.8703159,76.3116426/28.8339884,76.3053261/28.8616124,76.2622599/28.8339884,76.3053261/28.8339884,76.3053261/28.830012,76.2956058/28.8339884,76.3053261/28.822531,76.2971453/28.8339884,76.3053261/28.8339884,76.3053261/28.8339884,76.3053261/28.8339884,76.3053261/28.8339884,76.3053261/28.8339884,76.3053261/28.830012,76.2956058/28.8336978,76.3010255/28.8336978,76.3010255/28.8336978,76.3010255/28.8336978,76.3010255/28.8336978,76.3010255/28.8336978,76.3010255/28.8336978,76.3010255/28.8336978,76.3010255/28.8336978,76.3010255/28.8264946,76.2825271/28.8336978,76.3010255/28.8336978,76.3010255/28.8336978,76.3010255/28.8336978,76.3010255/28.8225247,76.2971212/28.8336978,76.3010255/28.8336978,76.3010255");
//                            Intent intent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
//                            startActivity(intent);
                            new BaLocationRoute(MapsMainActivity.this, map, mMapController, baRouteDetails, geoPoints, pd());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(MapsMainActivity.this, "An error occured while processing Ba Route", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String msg = getResources().getString(R.string.alert_msg_server_error);
                    Toast.makeText(MapsMainActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }
        }).execute();
    }


    // NO.NI.NO....JUNK BELOW :)


    private int[] findArrowPos(double length, double angle, int centerX, int centerY) {
        int[] points = new int[2];
        double theta = Math.toRadians(angle);
        points[0] = centerX + (int) (length * Math.cos(theta));
        points[1] = centerY + (int) (length * Math.sin(theta));
        return points;
    }

    private void setMovingUser() {
        MapView mMapView = map;
        /**
         *  Note:: BaLocationsOnDemandActivity Data
         */
        ArrayList<BaLocationsModel> baLocationDetails = new ArrayList<>();
        baLocationDetails.add(new BaLocationsModel("28.4814514", "77.032878",
                "sector 1, gurugram", "01-JAN-2018 07:00", ""));
        baLocationDetails.add(new BaLocationsModel("28.4266083", "77.3003783",
                "sector 2, gurugram", "01-JAN-2018 08:00", ""));
        baLocationDetails.add(new BaLocationsModel("28.4079999", "77.1720619",
                "sector 3, gurugram", "13-JAN-2018 09:00", ""));
        baLocationDetails.add(new BaLocationsModel("28.5081149", "77.0900816",
                "sector 4, gurugram", "01-JAN-2018 10:00", ""));
        baLocationDetails.add(new BaLocationsModel("28.5084042", "77.0893623",
                "sector 5, gurugram", "01-JAN-2018 11:00", ""));

/////////////////////////////////////
        GeoPoint gPt0 = new GeoPoint(28.4814514, 77.032878);
        GeoPoint gPt1 = new GeoPoint(28.4266083, 77.3003783);
        GeoPoint gPt2 = new GeoPoint(28.4079999, 77.1720619);
        GeoPoint gPt3 = new GeoPoint(28.5081149, 77.0900816);
        GeoPoint gPt4 = new GeoPoint(28.5084042, 77.0893623);
        GeoPoint gPt5 = new GeoPoint(28.4956634, 77.0724557);
        GeoPoint gPt6 = new GeoPoint(28.48119, 77.031775);
        ArrayList<GeoPoint> geoPts = new ArrayList<>();
        geoPts.add(gPt0);
        geoPts.add(gPt1);
        geoPts.add(gPt2);
        geoPts.add(gPt3);
        geoPts.add(gPt4);
        geoPts.add(gPt5);
        geoPts.add(gPt6);

        Marker startMarker = new Marker(mMapView);
        startMarker.setPosition(gPt0);
        startMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        startMarker.setIcon(getResources().getDrawable(R.drawable.ba_delivery_marker));
//            startMarker.setTitle("White House");
//        startMarker.setSnippet("Address = " + address);
//        startMarker.setSubDescription("Time = " + time);

//        new MovingCarAnim(this, startMarker, geoPts);

//        animateMarker(startMarker, gPt1);

        mMapView.getOverlays().add(startMarker);

        mMapView.invalidate();
    }

    private void addMidpointArrow(double lat1, double lon1, double lat2, double lon2, MapView mMapView) {
        double dLon = Math.toRadians(lon2 - lon1);

        //convert to radians
        lat1 = Math.toRadians(lat1);
        lat2 = Math.toRadians(lat2);
        lon1 = Math.toRadians(lon1);

        double Bx = Math.cos(lat2) * Math.cos(dLon);
        double By = Math.cos(lat2) * Math.sin(dLon);
        double lat3 = Math.atan2(Math.sin(lat1) + Math.sin(lat2), Math.sqrt((Math.cos(lat1) + Bx) * (Math.cos(lat1) + Bx) + By * By));
        double lon3 = lon1 + Math.atan2(By, Math.cos(lat1) + Bx);

        double lat = Math.toDegrees(lat3);
        double lon = Math.toDegrees(lon3);

        //print out in degrees
        Log.d(TAG, "addMidpointArrow: lat,lon:: " + lat + " " + lon);

        GeoPoint startPoint = new GeoPoint(lat, lon);
        // Add arrrow marker_redd
        Marker arrowMarker = new Marker(mMapView);
        arrowMarker.setPosition(startPoint);
        arrowMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        arrowMarker.setIcon(getResources().getDrawable(R.drawable.ic_keyboard_arrow_right_black_24dp));

        mMapView.getOverlays().add(arrowMarker);
    }

    private void initMap() {
        GeoPoint gPt0 = new GeoPoint(28.4814514, 77.032878);
        GeoPoint gPt1 = new GeoPoint(28.4266083, 77.3003783);
        GeoPoint gPt2 = new GeoPoint(28.4079999, 77.1720619);
        GeoPoint gPt3 = new GeoPoint(28.5081149, 77.0900816);
        GeoPoint gPt4 = new GeoPoint(28.5084042, 77.0893623);
        GeoPoint gPt5 = new GeoPoint(28.4956634, 77.0724557);
        GeoPoint gPt6 = new GeoPoint(28.48119, 77.031775);

        mMapController.setCenter(gPt0);
        PathOverlay myPath = new PathOverlay(Color.RED, this);
        myPath.addPoint(gPt0);
        myPath.addPoint(gPt1);
        myPath.addPoint(gPt2);
        myPath.addPoint(gPt3);
        myPath.addPoint(gPt4);
        myPath.addPoint(gPt5);
        myPath.addPoint(gPt6);
        map.getOverlays().add(myPath);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (pd != null) {
            pd.dismiss();
        }
    }

    public void onResume() {
        super.onResume();
        //this will refresh the osmdroid configuration on resuming.
        //if you make changes to the configuration, use
        //SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        //Configuration.getInstance().save(this, prefs);
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this));
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
    }


}

