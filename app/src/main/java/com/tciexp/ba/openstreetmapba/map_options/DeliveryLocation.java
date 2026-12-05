package com.tciexp.ba.openstreetmapba.map_options;

import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.openstreetmapba.model.BaLocationsModel;
import com.tciexp.ba.openstreetmapba.osm_helper.MapUtils;

import org.osmdroid.api.IMapController;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;


/**
 * Created by IT_NAVDEEP on 1/2/2018.
 */

public class DeliveryLocation {
    private ArrayList<BaLocationsModel> deliveredDetails = new ArrayList<>();
    private ArrayList<BaLocationsModel> ndrDetails = new ArrayList<>();
    private Context context;
    private MapView map;
    private IMapController mapController;
    private ProgressDialog pd;
//    private ArrayList<GeoPoint> geoPoints;
    public static final String FLAG_DWB_DELIVERED = "delivered";
    public static final String FLAG_DWB_NDR = "ndr";


    public DeliveryLocation(Context context, MapView map, IMapController mapController) {
        this.context = context;
        this.map = map;
        this.mapController = mapController;

        initDeliveryData();
    }


    public DeliveryLocation(ArrayList<BaLocationsModel> deliveredDetails, ArrayList<BaLocationsModel> ndrDetails, Context context,
                            MapView map, IMapController mapController, ArrayList<GeoPoint> geoPoints,  ProgressDialog pd) {
        this.deliveredDetails = deliveredDetails;
        this.ndrDetails = ndrDetails;
        this.context = context;
        this.map = map;
        this.mapController = mapController;
        this.pd = pd;

        ArrayList<BaLocationsModel> locationDetails = new ArrayList<>();
        locationDetails.addAll(deliveredDetails);
        locationDetails.addAll(ndrDetails);

        if (locationDetails.size() != 0) {
            new MapUtils.RoadRouteAsync(context, map, mapController, MapUtils.MAP_OPTION_DELIVERY_LOC,
                    locationDetails, geoPoints, pd).execute();
        } else {
            Toast.makeText(context, "No Delivery details to show", Toast.LENGTH_SHORT).show();
        }
    }

    // Dummy data
    public void initDeliveryData() {
        // Note:: Dummy Data - Delivered dockets
        deliveredDetails.add(new BaLocationsModel("28.4814514", "77.032878",
                "sector 1, gurugram", "01-JAN-2018 07:00", FLAG_DWB_DELIVERED));
        deliveredDetails.add(new BaLocationsModel("28.4266083", "77.3003783",
                "sector 2, gurugram", "01-JAN-2018 08:00", FLAG_DWB_DELIVERED));
        deliveredDetails.add(new BaLocationsModel("28.4079999", "77.1720619",
                "sector 3, gurugram", "01-JAN-2018 09:00", FLAG_DWB_DELIVERED));
        deliveredDetails.add(new BaLocationsModel("28.5081149", "77.0900816",
                "sector 4, gurugram", "01-JAN-2018 10:00", FLAG_DWB_DELIVERED));
        deliveredDetails.add(new BaLocationsModel("28.5084042", "77.0893623",
                "sector 5, gurugram", "01-JAN-2018 11:00", FLAG_DWB_DELIVERED));

        GeoPoint gPt0 = new GeoPoint(28.4814514, 77.032878);
        GeoPoint gPt1 = new GeoPoint(28.4266083, 77.3003783);
        GeoPoint gPt2 = new GeoPoint(28.4079999, 77.1720619);
        GeoPoint gPt3 = new GeoPoint(28.5081149, 77.0900816);
        GeoPoint gPt4 = new GeoPoint(28.5084042, 77.0893623);
        GeoPoint gPt5 = new GeoPoint(28.4956634, 77.0724557);
        GeoPoint gPt6 = new GeoPoint(28.48119, 77.031775);
        GeoPoint gPt7 = new GeoPoint(28.453807, 77.0492504);
        GeoPoint gPt8 = new GeoPoint(28.4498494, 77.0566887);

        ArrayList<GeoPoint> geoPts = new ArrayList<>();
        geoPts.add(gPt0);
        geoPts.add(gPt1);
        geoPts.add(gPt2);
        geoPts.add(gPt3);
        geoPts.add(gPt4);
        geoPts.add(gPt5);
        geoPts.add(gPt6);
        geoPts.add(gPt7);
        geoPts.add(gPt8);

        // Undelivered Dockets
        ndrDetails.add(new BaLocationsModel("28.453807", "77.0492504",
                "sector 31, gurugram", "01-JAN-2018 01:00", FLAG_DWB_NDR));
        ndrDetails.add(new BaLocationsModel("28.4498494", "77.0566887",
                "sector 40, gurugram", "01-JAN-2018 02:00", FLAG_DWB_NDR));

        // List of both delivered and undelivered dockets
        ArrayList<BaLocationsModel> locationDetails = deliveredDetails;
        locationDetails.addAll(ndrDetails);

        new MapUtils.RoadRouteAsync(context, map, mapController, MapUtils.MAP_OPTION_DELIVERY_LOC,
                locationDetails, geoPts, pd).execute();

//        setBaLocationMarkers();
    }

    public void setBaLocationMarkers() {
        // Add midpoint arrow
//        addMidpointArrow(28.4814514, 77.032878, 28.4266083, 77.3003783, mMapView);

        for (int i = 0; i < deliveredDetails.size(); i++) {
            BaLocationsModel model = deliveredDetails.get(i);
            String lat = model.getLat().isEmpty() ? "0.0" : model.getLat();
            String lon = model.getLon().isEmpty() ? "0.0" : model.getLon();
            double latitude = Double.parseDouble(lat);
            double longitude = Double.parseDouble(lon);
            String address = model.getAddress();
            String time = model.getTime();

            //  Adding markers for Geopoints

            GeoPoint startPoint = new GeoPoint(latitude, longitude);
            Marker deliveredMarker = new Marker(map);
            deliveredMarker.setPosition(startPoint);
            deliveredMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
//            deliveredMarker.setIcon(context.getResources().getDrawable(R.drawable.marker_green));
            Drawable markerWithTxt = MapUtils.writeOnDrawable(R.drawable.balloon_green, "" + (i + 1), context);
            deliveredMarker.setIcon(markerWithTxt);
//            deliveredMarker.setTitle("White House");
//            animateMarker(movingMarker, startPoint);

            map.getOverlays().add(deliveredMarker);

            if (i == 0) {
                // Zoom in to the view where the FIRST marker_redd is placed
                mapController.setCenter(startPoint);
                mapController.setZoom(11);
            }
        }

        setNdrDockets(context, map);

//        mMapController.setZoom(13);
        map.invalidate();
    }

    private void setNdrDockets(Context context, MapView map) {
        for (int i = 0; i < ndrDetails.size(); i++) {
            BaLocationsModel model = ndrDetails.get(i);
            String lat = model.getLat().isEmpty() ? "0.0" : model.getLat();
            String lon = model.getLon().isEmpty() ? "0.0" : model.getLon();
            double latitude = Double.parseDouble(lat);
            double longitude = Double.parseDouble(lon);
            String address = model.getAddress();
            String time = model.getTime();

            GeoPoint ndrPoint = new GeoPoint(latitude, longitude);
            Marker ndrMarker = new Marker(map);
            ndrMarker.setPosition(ndrPoint);
            ndrMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
//            ndrMarker.setIcon(context.getResources().getDrawable(R.drawable.marker_redd));
            Drawable markerWithTxt = MapUtils.writeOnDrawable(R.drawable.ballon_red, "" + (i + 1), context);
            ndrMarker.setIcon(markerWithTxt);
            ndrMarker.setSnippet("Address = " + address);
            ndrMarker.setSubDescription("Time = " + time);

            map.getOverlays().add(ndrMarker);
        }
    }
}
