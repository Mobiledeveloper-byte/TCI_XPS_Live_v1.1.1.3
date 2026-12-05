package com.tciexp.ba.openstreetmapba.osm_helper;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;

import com.tciexp.ba.R;
import com.tciexp.ba.openstreetmapba.MapsUtils;
import com.tciexp.ba.openstreetmapba.map_options.DeliveryLocation;
import com.tciexp.ba.openstreetmapba.model.BaLocationsModel;

import org.osmdroid.api.IMapController;
import org.osmdroid.bonuspack.routing.Road;
import org.osmdroid.bonuspack.routing.RoadManager;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;


/**
 * Created by IT_NAVDEEP on 1/2/2018.
 */

public class MapUtils {
    public static final String MAP_OPTION_BA_ROUTE = "baRoute";
    public static final String MAP_OPTION_DELIVERY_LOC = "deliveryLoc";
/*    private Context context;
    private MapView map;
    private IMapController mapController;

    public MapUtils(Context context, MapView map, IMapController mapController) {
        this.context = context;
        this.map = map;
        this.mapController = mapController;
    }*/


    /**
     * Async task to get the road in a separate thread.
     */
    public static class RoadRouteAsync extends AsyncTask<Void, Void, Road> {
        private int countHandler = 1;
        private ProgressDialog pd;
        private ArrayList<BaLocationsModel> baLocationDetails = null;
        private ArrayList<GeoPoint> intersectionPts = null;
        private ArrayList<GeoPoint> geoPts;
        private String mapOptionFlag;

        private Context context;
        private MapView map;

        private IMapController mapController;

        public RoadRouteAsync(Context context, MapView map, IMapController mapController, String mapOptionFlag,
                              ArrayList<BaLocationsModel> baLocationDetails, ArrayList<GeoPoint> geoPts, ProgressDialog pd) {
            this.context = context;
            this.map = map;
            this.mapController = mapController;
            this.baLocationDetails = baLocationDetails;
            this.geoPts = geoPts;
            this.mapOptionFlag = mapOptionFlag;
            this.pd = pd;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            MapsUtils.showProgressDialog(pd);
        }

        @Override
        protected Road doInBackground(Void... voids) {
            //First, get a road manager:

//            RoadManager roadManager = new OSRMRoadManager(context);
            OSRMRoadManagerHelper roadManager = new OSRMRoadManagerHelper(context);

//            Log.d(TAG, "doInBackground: " + roadManager.roadIntersections(geoPts, false));

            intersectionPts = roadManager.roadIntersections(geoPts, false);

            return roadManager.getRoad(geoPts);
        }

        @Override
        protected void onPostExecute(Road road) {
            if (((Activity) context).isFinishing()) {
                return;
            }
            MapsUtils.dismissProgressDialog(pd);

            if (mapOptionFlag.equals(MapUtils.MAP_OPTION_BA_ROUTE)) {
                MapUtils.setBaRouting(context, baLocationDetails, road, map, mapController);
            } else {
                setBaDeliveryRoadRoutes(context, baLocationDetails, road, map, mapController);
            }
//            setUserMovingAnimation();
        }
    }


    private static void setBaDeliveryRoadRoutes(Context context, ArrayList<BaLocationsModel> baLocationDetails,
                                                Road road, MapView map, IMapController mapController) {
        // build a Polyline with the route shape:
        Polyline polylineRoute = RoadManager.buildRoadOverlay(road);
        MapUtils.setCanvasPolyline(polylineRoute, map);

        setBaDeliveryLocationMarkers(context, baLocationDetails, map, mapController);

        map.invalidate();
    }

    private static void setBaDeliveryLocationMarkers(Context context, ArrayList<BaLocationsModel> baLocationDetails,
                                                     MapView map, IMapController mapController) {
        // Add midpoint arrow
//        addMidpointArrow(28.4814514, 77.032878, 28.4266083, 77.3003783, mMapView);

//        for (int i = 0; i < baLocationDetails.size(); i++) {
        for (int i = baLocationDetails.size() - 1; i >= 0; i--) {
            BaLocationsModel model = baLocationDetails.get(i);
            String lat = model.getLat().isEmpty() ? "0.0" : model.getLat();
            String lon = model.getLon().isEmpty() ? "0.0" : model.getLon();
            double latitude = Double.parseDouble(lat);
            double longitude = Double.parseDouble(lon);
            String address = model.getAddress();
            String time = model.getTime();


            //  Adding markers for Geopoints
            GeoPoint startPoint = new GeoPoint(latitude, longitude);

            // Text to draw on the marker
            int markerTxt = (i + 1);

            Marker deliveryMarker = new Marker(map);
            deliveryMarker.setPosition(startPoint);
            deliveryMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
//            deliveryMarker.setSnippet("Address = " + address);
//            deliveryMarker.setSubDescription("Time = " + time);
            deliveryMarker.setSnippet("" + address);
            deliveryMarker.setSubDescription("" + time);

            Drawable markerWithText = null;
            if (model.getDwbFlag().equals(DeliveryLocation.FLAG_DWB_DELIVERED)) {
                markerWithText = MapUtils.writeOnDrawable(R.drawable.balloon_green, "" + markerTxt, context);
                deliveryMarker.setIcon(markerWithText);
                // GREEN marker - DELIVERED docket
//            deliveredMarker.setTitle("White House");
            } else if (model.getDwbFlag().equals(DeliveryLocation.FLAG_DWB_NDR)) {
                // RED marker - NDR (UNDELIVERED) docket
                markerWithText = MapUtils.writeOnDrawable(R.drawable.ballon_red, "" + markerTxt, context);
                deliveryMarker.setIcon(markerWithText);
            }
            if (i == 0) {
                // Resize drawable image
                try {
//                    Bitmap bitmap = ((BitmapDrawable) markerWithText).getBitmap();
//                    // Scale it to 50 x 50
//                    Drawable resizedMarker = new BitmapDrawable(context.getResources(), Bitmap.createScaledBitmap(bitmap, 110, 186, true));
//                    deliveryMarker.setIcon(resizedMarker);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            map.getOverlays().add(deliveryMarker);

            if (i == 0) {
                // Zoom in to the view where the FIRST marker_redd is placed
                mapController.setCenter(startPoint);
                mapController.setZoom(11);

                // Resize drawable image

/*                Bitmap bitmap = ((BitmapDrawable) markerWithText).getBitmap();
                // Scale it to 50 x 50
                Drawable resizedMarker = new BitmapDrawable(context.getResources(), Bitmap.createScaledBitmap(bitmap, 110, 186, true));
                deliveryMarker.setIcon(resizedMarker);*/
            }
        }

//        setNdrDockets(context, map);

//        mMapController.setZoom(13);
        map.invalidate();
    }


    public static void setBaRouting(Context context, ArrayList<BaLocationsModel> baLocationDetails,
                                    Road road, MapView map, IMapController mapController) {
        //  retreive the road between those points, Set Waypoints:
//        Road road = roadManager.getRoad(geoPts);

        // build a Polyline with the route shape:
        Polyline polylineRoute = RoadManager.buildRoadOverlay(road);
        MapUtils.setCanvasPolyline(polylineRoute, map);

        // TODO: 12/26/2017
        // Add midpoint arrow
//        addMidpointArrow(28.4814514, 77.032878, 28.4266083, 77.3003783, map);

//        for (int i = 0; i < baLocationDetails.size(); i++) {
        for (int i = baLocationDetails.size() - 1; i >= 0; i--) {
            BaLocationsModel model = baLocationDetails.get(i);
            String lat = model.getLat().isEmpty() ? "0.0" : model.getLat();
            String lon = model.getLon().isEmpty() ? "0.0" : model.getLon();
            double latitude = Double.parseDouble(lat);
            double longitude = Double.parseDouble(lon);
            String address = model.getAddress();
            String time = model.getTime();

            //  Adding markers for Geopoints

            GeoPoint startPoint = new GeoPoint(latitude, longitude);  //white house
            Marker startMarker = new Marker(map);
//            Marker startMarker = new Marker(mMapView);
            startMarker.setPosition(startPoint);
            startMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            Drawable markerWithTxt;
            if (i == 0) {
                markerWithTxt = MapUtils.writeOnDrawable(R.drawable.balloon_blue, "" + (i + 1), context);
            } else {
                markerWithTxt = MapUtils.writeOnDrawable(R.drawable.balloon_orange, "" + (i + 1), context);
            }
            startMarker.setIcon(markerWithTxt);
//            startMarker.setSnippet("Address = " + address);
//            startMarker.setSubDescription("Time = " + time);
            startMarker.setSnippet("" + address);
            startMarker.setSubDescription("" + time);

//            mMapView.getOverlays().add(startMarker);
            map.getOverlays().add(startMarker);

            if (i == 0) {
                // Zoom in to the view where the FIRST marker_redd is placed
                mapController.setCenter(startPoint);
            }
        }

        mapController.setZoom(15);
//        mMapView.invalidate();
        map.invalidate();
    }

    /**
     * To write text on the marker_redd
     */
    public static BitmapDrawable writeOnDrawable(int drawableId, String text, Context context) {

        Bitmap bm = BitmapFactory.decodeResource(context.getResources(), drawableId).copy(Bitmap.Config.ARGB_8888, true);

        Paint paint = new Paint();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        paint.setTextSize(30);

        Canvas canvas = new Canvas(bm);
        canvas.drawText(text, bm.getWidth() / 3.0f, bm.getHeight() / 2.3f, paint);

//        return new BitmapDrawable(bm);
        return new BitmapDrawable(context.getResources(), bm);
    }

    public static void setCanvasPolyline(Polyline polylineRoute, MapView map) {
        // create and draw triangles
// use a Path object to store the 3 line segments
// use .offset to draw in many locations
// note: this triangle is not centered at 0,0
        Paint paint = new Paint();
        Canvas canvas = new Canvas();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        paint.setColor(Color.RED);
        Path path = new Path();
        path.moveTo(0, -10);
        path.lineTo(5, 0);
        path.lineTo(-5, 0);
        path.close();
        path.offset(10, 40);
        canvas.drawPath(path, paint);
        path.offset(50, 100);
        canvas.drawPath(path, paint);
// offset is cumlative
// next draw displaces 50,100 from previous
        path.offset(50, 100);
        canvas.drawPath(path, paint);

        polylineRoute.draw(canvas, map, false);
        map.getOverlays().add(polylineRoute);
    }
}
