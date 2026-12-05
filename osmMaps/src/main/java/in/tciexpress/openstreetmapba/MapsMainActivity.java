package in.tciexpress.openstreetmapba;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.ItemizedIconOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.PathOverlay;
import org.osmdroid.views.overlay.infowindow.InfoWindow;

import java.util.ArrayList;

import in.tciexpress.openstreetmapba.anim.ExpandCollapseViewAnim;
import in.tciexpress.openstreetmapba.commons.AppConstants;
import in.tciexpress.openstreetmapba.map_options.BaLocationRoute;
import in.tciexpress.openstreetmapba.map_options.CurrentLocation;
import in.tciexpress.openstreetmapba.map_options.DeliveryLocation;
import in.tciexpress.openstreetmapba.model.BaLocationsModel;
import in.tciexpress.openstreetmapba.network.BaLocationsAsync;

/**
 * Created by IT_NAVDEEP on 12/21/2017.
 */

public class MapsMainActivity extends Activity implements View.OnClickListener {
    private static final String TAG = "MapsMainActivity";
    private IMapController mMapController;
    private MapView map;
    private LinearLayout mMapOptions;
    private View mDrawer;
    private boolean alternateClick = false;
    private ProgressDialog pd = null;
    private Button mOptions;
    public static final int REQUEST_LOCATION_ON_DEMAND = 1;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Context ctx = getApplicationContext();
            //important! set your user agent to prevent getting banned from the osm servers
//        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        setContentView(R.layout.osm_activity_main);

        mMapOptions = (LinearLayout) findViewById(R.id.layout_map_options);
        mDrawer = findViewById(R.id.layout_drawer);
        /**
         *  Header - Map MENU options
         */
        ImageButton lastLocation = (ImageButton) findViewById(R.id.ibtn_curr_location);
        ImageButton scheduleLocation = (ImageButton) findViewById(R.id.ibtn_ba_schedule_location);
        ImageButton deliveryLocation = (ImageButton) findViewById(R.id.ibtn_ba_delivery_location);
        lastLocation.setOnClickListener(this);
        scheduleLocation.setOnClickListener(this);
        deliveryLocation.setOnClickListener(this);

        mOptions = (Button) findViewById(R.id.btn_map_options);
        mOptions.setOnClickListener(this);

        mMapOptions.setOnClickListener(this);
        mDrawer.setOnClickListener(this);

        map = (MapView) findViewById(R.id.map);
        map.setTileSource(TileSourceFactory.MAPNIK);

        // default zoom buttons
        map.setBuiltInZoomControls(true);
        map.setMultiTouchControls(true);

        mMapController = map.getController();
        mMapController.setZoom(9);

        /**
         *  Only markers without Routes polyline
         */
//        setBaLocationMarkers();

        /**
         *  Markers with Route Polyline, Menu - Ba Schedule
         */
        new DeliveryLocation(this, map, mMapController);
    }

    @Override
    public void onClick(View v) {
        if (R.id.btn_map_options == v.getId()) {
            if (alternateClick) {
                alternateClick = false;
//                    mMapOptions.setVisibility(View.VISIBLE);
                ExpandCollapseViewAnim.expand(mMapOptions);
                // CHANGE options button title to 'CLOSE'
                mOptions.setText("CLOSE");
            } else {
                alternateClick = true;
//                    mMapOptions.setVisibility(View.GONE);
                ExpandCollapseViewAnim.collapse(mMapOptions);
                mOptions.setText("OPTIONS");
            }
        } else if (R.id.ibtn_curr_location == v.getId()) {
            // Close all infowindow
            InfoWindow.closeAllInfoWindowsOn(map);
            // Clear all previous map rendering
            map.getOverlays().clear();
            // Set cuurent Location
            CurrentLocation.setCurrentLocation(this, map, mMapController);
        } else if (R.id.ibtn_ba_schedule_location == v.getId()) {
            // Close all infowindow
            InfoWindow.closeAllInfoWindowsOn(map);
            // Clear all previous map rendering
            map.getOverlays().clear();
            mMapController.setZoom(10);
            // Markers with Route Polyline, Menu - Ba Schedule
//                new RoadRouteAsync(this).execute();
            new BaLocationRoute(this, map, mMapController);
        } else if (R.id.ibtn_ba_delivery_location == v.getId()) {
            selectDate("..,,,,,,.........................................");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case REQUEST_LOCATION_ON_DEMAND:
                if (resultCode == RESULT_OK) {
                    String brnCode = data.getStringExtra(AppConstants.LOC_BRANCH_CODE);
                    String baCode = data.getStringExtra(AppConstants.LOC_BA_CODE);
                    String locDate = data.getStringExtra(AppConstants.LOC_DATE);

                    // TODO: 1/4/2018
                    // CALL WEBSERVICE
                } else {
                    Toast.makeText(this, "Please select date", Toast.LENGTH_SHORT).show();
                }
                break;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    public void selectDate(String mapOption) {
        Intent intent = new Intent(this, BaLocationsOnDemandActivity.class);
        startActivityForResult(intent, REQUEST_LOCATION_ON_DEMAND);
//        new BaLocationsAsync("XGGN", "B69A", "04-JAN-2018", mapOption).execute();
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
        Util.dismissProgressDialog(pd);
        super.onDestroy();
    }
}
