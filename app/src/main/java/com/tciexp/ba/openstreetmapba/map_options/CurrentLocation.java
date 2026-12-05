package com.tciexp.ba.openstreetmapba.map_options;

import android.app.ProgressDialog;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.openstreetmapba.network.AsyncResponseJsonObject;
import com.tciexp.ba.openstreetmapba.network.BaLocationsAsync;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.api.IMapController;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;


/**
 * Created by IT_NAVDEEP on 1/2/2018.
 */

public class CurrentLocation {
    private MapView map;
    private Context context;
    private IMapController mapController;
    private ProgressDialog pd;

    public CurrentLocation(MapView map, Context context, ProgressDialog pd, IMapController mapController) {
        this.map = map;
        this.context = context;
        this.mapController = mapController;
        this.pd = pd;

        initCurrentLocation();
    }

    private void initCurrentLocation() {
        String baCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, "");
        String brnCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, "");
        String imeiNo = Util.getStringPreferences(context, Util.PREFS_IMEI, "");
        String locDate = Util.mapsCurrentDate();

//        String baCode = "C79A";
//        String brnCode = "XSKH";
//        String imeiNo = "353131062667783";
//        String locDate = "04-Jan-2018";

        new BaLocationsAsync(context, brnCode, baCode, locDate, "LL", imeiNo, pd, new AsyncResponseJsonObject() {
            @Override
            public void onProcessFinished(JSONObject res) {
                if (res != null) {
                    try {
                        String status = res.getString("FLAG");
                        if (status.equals("NOTOK")) {
                            Toast.makeText(context, "No record exits", Toast.LENGTH_SHORT).show();
                        } else if (status.equals("SUCCESS")) {
                            String finalResp = res.getString("FINAL");
                            JSONArray jArr = new JSONArray(finalResp);

                            JSONObject jObj = jArr.getJSONObject(0);
                            String latitude = jObj.getString("latitude").isEmpty() ? "0.0" : jObj.getString("latitude");
                            String longitude = jObj.getString("longitude").isEmpty() ? "0.0" : jObj.getString("longitude");

                            double lat = Double.parseDouble(latitude);
                            double lon = Double.parseDouble(longitude);
                            GeoPoint currLocGeoPt = new GeoPoint(lat, lon);

                            String address = jObj.getString("address");
                            String datetime = jObj.getString("locdate");

                            setCurrentLocation(address, datetime, currLocGeoPt);

                            Log.d("CurrLoc ", "onProcessFinished: resp:: " + finalResp);
                        } else if (status.equals("ERROR")) {
                            Toast.makeText(context, "An error ocurred", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "No details found", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(context, "An error occured while processing request", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String msg = context.getResources().getString(R.string.alert_msg_server_error);
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                }
            }
        }).execute();
    }

    public void setCurrentLocation(String address, String dateTime, GeoPoint currLocGeoPt) {
        Marker currMarker = new Marker(map);
        currMarker.setPosition(currLocGeoPt);
        currMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        currMarker.setIcon(context.getResources().getDrawable(R.drawable.last_location_icon));
        currMarker.setSnippet("" + address);
        currMarker.setSubDescription("" + dateTime);
        map.getOverlays().add(currMarker);

        mapController.setCenter(currLocGeoPt);
        mapController.setZoom(15);

        map.invalidate();
    }


 /*   public static void setCurrentLocation(Context context, MapView map, IMapController mapController) {
        double latitude = 28.4472372;
        double longitude = 77.04061469999999;

        GeoPoint currPoint = new GeoPoint(latitude, longitude);  //white house
        Marker currMarker = new Marker(map);
        currMarker.setPosition(currPoint);
        currMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        currMarker.setIcon(context.getResources().getDrawable(R.drawable.marker_blue));
//            startMarker.setTitle("White House");
//        currMarker.setSnippet("Address = " + "sector 32, gurugram");
//        currMarker.setSubDescription("Time = " + "02-JAN-2018 04:00");
        currMarker.setSnippet("" + "sector 32, gurugram");
        currMarker.setSubDescription("" + "02-JAN-2018 04:00");
        map.getOverlays().add(currMarker);

        mapController.setCenter(currPoint);
        mapController.setZoom(15);

        map.invalidate();
    }*/
}
