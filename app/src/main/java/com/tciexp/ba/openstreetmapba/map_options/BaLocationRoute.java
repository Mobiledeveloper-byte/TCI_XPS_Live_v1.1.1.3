package com.tciexp.ba.openstreetmapba.map_options;

import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Point;
import android.os.Handler;
import android.os.SystemClock;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.widget.Toast;

import com.tciexp.ba.openstreetmapba.model.BaLocationsModel;
import com.tciexp.ba.openstreetmapba.osm_helper.MapUtils;

import org.osmdroid.api.IGeoPoint;
import org.osmdroid.api.IMapController;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.Projection;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;


/**
 * Created by IT_NAVDEEP on 1/2/2018.
 */

public class BaLocationRoute {
    private Context mContext;
    private MapView map;
    private IMapController mapController;
    private ArrayList<BaLocationsModel> baRouteDetails = new ArrayList<>();
    private ArrayList<GeoPoint> geoPoints = new ArrayList<>();
    private ProgressDialog pd;


    public BaLocationRoute(Context context, MapView map, IMapController mapController) {
        this.mContext = context;
        this.map = map;
        this.mapController = mapController;

//      new RoadRouteAsync().execute();

        initBaRoute();
    }

    public BaLocationRoute(Context mContext, MapView map, IMapController mapController,
                           ArrayList<BaLocationsModel> baRouteDetails, ArrayList<GeoPoint> geoPoints,
                           ProgressDialog pd) {
        this.mContext = mContext;
        this.map = map;
        this.mapController = mapController;
        this.baRouteDetails = baRouteDetails;
        this.geoPoints = geoPoints;

        if (baRouteDetails.size() != 0) {
            new MapUtils.RoadRouteAsync(mContext, map, mapController, MapUtils.MAP_OPTION_BA_ROUTE,
                    baRouteDetails, geoPoints, pd).execute();
        } else {
            Toast.makeText(mContext, "No Ba Route to show", Toast.LENGTH_SHORT).show();
        }
    }

    private void initBaRoute() {
        /**
         *  Note:: BaLocationsOnDemandActivity Data
         */
        ArrayList<BaLocationsModel> baLocationDetails = new ArrayList<>();
        baLocationDetails.add(new BaLocationsModel("28.4814514", "77.032878",
                "sector 1, gurugram", "01-JAN-2018 07:00", ""));
        baLocationDetails.add(new BaLocationsModel("28.4266083", "77.3003783",
                "sector 2, gurugram", "01-JAN-2018 08:00", ""));
        baLocationDetails.add(new BaLocationsModel("28.4079999", "77.1720619",
                "sector 3, gurugram", "01-JAN-2018 09:00", ""));
        baLocationDetails.add(new BaLocationsModel("28.5081149", "77.0900816",
                "sector 4, gurugram", "01-JAN-2018 10:00", ""));
        baLocationDetails.add(new BaLocationsModel("28.5084042", "77.0893623",
                "sector 5, gurugram", "01-JAN-2018 11:00", ""));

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

        new MapUtils.RoadRouteAsync(mContext, map, mapController, MapUtils.MAP_OPTION_BA_ROUTE,
                baLocationDetails, geoPts, pd).execute();
    }


    /**
     * Async task to get the road in a separate thread.
     */
/*    private class RoadRouteAsync extends AsyncTask<Void, Void, Road> {
        private int countHandler = 1;
        private ProgressDialog pd = null;
        private ArrayList<BaLocationsModel> baLocationDetails = null;
        private ArrayList<GeoPoint> intersectionPts = null;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pd = new ProgressDialog(mContext);
            MapsUtils.showProgressDialog(pd);
        }

        @Override
        protected Road doInBackground(Void... voids) {
            //First, get a road manager:

//            RoadManager roadManager = new OSRMRoadManager(context);
            OSRMRoadManagerHelper roadManager = new OSRMRoadManagerHelper(mContext);


            //  Note:: BaLocationsOnDemandActivity Data
            baLocationDetails = new ArrayList<>();
            baLocationDetails.add(new BaLocationsModel("28.4814514", "77.032878",
                    "sector 1, gurugram", "01-JAN-2018 07:00"));
            baLocationDetails.add(new BaLocationsModel("28.4266083", "77.3003783",
                    "sector 2, gurugram", "01-JAN-2018 08:00"));
            baLocationDetails.add(new BaLocationsModel("28.4079999", "77.1720619",
                    "sector 3, gurugram", "01-JAN-2018 09:00"));
            baLocationDetails.add(new BaLocationsModel("28.5081149", "77.0900816",
                    "sector 4, gurugram", "01-JAN-2018 10:00"));
            baLocationDetails.add(new BaLocationsModel("28.5084042", "77.0893623",
                    "sector 5, gurugram", "01-JAN-2018 11:00"));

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

//            Log.d(TAG, "doInBackground: " + roadManager.roadIntersections(geoPts, false));

            intersectionPts = roadManager.roadIntersections(geoPts, false);

            return roadManager.getRoad(geoPts);
        }

        @Override
        protected void onPostExecute(Road road) {
            if (((Activity) mContext).isFinishing()) {
                return;
            }
            MapsUtils.dismissProgressDialog(pd);
            MapUtils.setBaRouting(mContext, baLocationDetails, road, map, mapController);

//            setUserMovingAnimation();
        }


*/

    /************************   MOVING USER ANIMATION -- STARTS -- ***********************/

/*        private void setUserMovingAnimation() {
            if (intersectionPts != null) {
                if (intersectionPts.size() > 0) {
                    // Set moving marker_redd initial position on Map
                    String lat = baLocationDetails.get(0).getLat().isEmpty() ? "0.0" : baLocationDetails.get(0).getLat();
                    String lon = baLocationDetails.get(0).getLon().isEmpty() ? "0.0" : baLocationDetails.get(0).getLon();

                    double latitude = Double.parseDouble(lat);
                    double longitude = Double.parseDouble(lon);

                    GeoPoint markerCurrPosPt = new GeoPoint(latitude, longitude);

                    // The Pegman - MOVING MARKER
                    Marker movingMarker = new Marker(map);
                    movingMarker.setPosition(markerCurrPosPt);
                    movingMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                    movingMarker.setIcon(mContext.getResources().getDrawable(R.drawable.marker_pegman));

                    // Marker Animation Handler
                    animateMarkerHandler(movingMarker, intersectionPts);

//                    map.invalidate();

                    map.postInvalidate();
                }
            }
        }

        private void animateMarkerHandler(final Marker movingMarker, final ArrayList<GeoPoint> intersectionPts) {
            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    GeoPoint toGeoPt = intersectionPts.get(countHandler);
                    animateMarker(movingMarker, toGeoPt);

                    map.getOverlays().add(movingMarker);

                    if (countHandler++ < intersectionPts.size() - 1)
                        handler.postDelayed(this, 50);
                }
            }, 100);
        }
        */

    /**
     * Animate the marker_redd moving through a route
     */
    private void animateMarker(final Marker marker, final GeoPoint toPosition) {
        final Handler handler = new Handler();
        final long start = SystemClock.uptimeMillis();
        Projection proj = map.getProjection();
        Point startPoint = proj.toPixels(marker.getPosition(), null);
        final IGeoPoint startGeoPoint = proj.fromPixels(startPoint.x, startPoint.y);
        // Note:: on duration = 100, marker_redd movement performs BEST on polyline
        final long duration = 100;
        final Interpolator interpolator = new LinearInterpolator();
        handler.post(new Runnable() {
            @Override
            public void run() {
                long elapsed = SystemClock.uptimeMillis() - start;
                float t = interpolator.getInterpolation((float) elapsed / duration);
                double lng = t * toPosition.getLongitude() + (1 - t) * startGeoPoint.getLongitude();
                double lat = t * toPosition.getLatitude() + (1 - t) * startGeoPoint.getLatitude();
                marker.setPosition(new GeoPoint(lat, lng));
                if (t < 1.0) {
                    handler.postDelayed(this, 15);
                }
                map.postInvalidate();
            }
        });

    }

    /************************   MOVING USER ANIMATION -- END -- ***********************/
}

