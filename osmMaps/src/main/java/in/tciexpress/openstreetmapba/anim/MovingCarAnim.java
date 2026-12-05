package in.tciexpress.openstreetmapba.anim;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.drawable.BitmapDrawable;
import android.os.Handler;
import android.os.SystemClock;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;

import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Marker;

import java.util.List;

import in.tciexpress.openstreetmapba.R;

/**
 * Created by IT_NAVDEEP on 12/29/2017.
 */

public class MovingCarAnim {
    //    private List<LatLng> mPathPolygonPoints;
    private List<GeoPoint> mPathPolygonPoints;

    private int mIndexCurrentPoint = 0;
    private Context mContext;
    private Bitmap mMarkerIcon;
    private static final long MOVE_ANIMATION_DURATION = 1000;
    private static final long TURN_ANIMATION_DURATION = 500;
    private Marker mCarMarker;
//    com.google.android.gms.maps.model.Marker makr;

    public MovingCarAnim(Context context, Marker carMarker, List<GeoPoint> pathPolygonPoints) { //List<LatLng> pathPolygonPoints) {
        this.mContext = context;
        mCarMarker = carMarker;
        mPathPolygonPoints = pathPolygonPoints;

        mMarkerIcon = BitmapFactory.decodeResource(mContext.getResources(), R.drawable.human);

        for (int i = 0; i < mPathPolygonPoints.size(); i++) {
            if (i + 1 != mPathPolygonPoints.size()) {
                mPathPolygonPoints.get(i);
                mPathPolygonPoints.get(i + 1);

                animateCarMove(mCarMarker, mPathPolygonPoints.get(i), mPathPolygonPoints.get(i + 1), MOVE_ANIMATION_DURATION);
            }
        }

//        animateCarMove(mCarMarker, mPathPolygonPoints.get(0), mPathPolygonPoints.get(1), MOVE_ANIMATION_DURATION);
    }


/*    private void animateCarMove(final Marker marker_redd, final LatLng beginLatLng, final LatLng endLatLng, final long duration) {
        final Handler handler = new Handler();
        final long startTime = SystemClock.uptimeMillis();

        final Interpolator interpolator = new LinearInterpolator();

        // set car bearing for current part of path
        float angleDeg = (float)(180 * getAngle(beginLatLng, endLatLng) / Math.PI);
        Matrix matrix = new Matrix();
        matrix.postRotate(angleDeg);
//        marker_redd.setIcon(BitmapDescriptorFactory.fromBitmap(Bitmap.createBitmap(mMarkerIcon, 0, 0, mMarkerIcon.getWidth(), mMarkerIcon.getHeight(), matrix, true)));
        marker_redd.setIcon(new BitmapDrawable(mContext.getResources(), Bitmap.createBitmap(mMarkerIcon,
                0, 0, mMarkerIcon.getWidth(), mMarkerIcon.getHeight(), matrix, true)));

        handler.post(new Runnable() {
            @Override
            public void run() {
                // calculate phase of animation
                long elapsed = SystemClock.uptimeMillis() - startTime;
                float t = interpolator.getInterpolation((float) elapsed / duration);
                // calculate new position for marker_redd
                double lat = (endLatLng.latitude - beginLatLng.latitude) * t + beginLatLng.latitude;
                double lngDelta = endLatLng.longitude - beginLatLng.longitude;

                if (Math.abs(lngDelta) > 180) {
                    lngDelta -= Math.signum(lngDelta) * 360;
                }
                double lng = lngDelta * t + beginLatLng.longitude;

//                marker_redd.setPosition(new LatLng(lat, lng));
                marker_redd.setPosition(new GeoPoint(lat, lng));

                // if not end of line segment of path
                if (t < 1.0) {
                    // call next marker_redd position
                    handler.postDelayed(this, 16);
                } else {
                    // call turn animation
                    nextTurnAnimation();
                }
            }
        });
    }*/


    private void animateCarMove(final Marker marker, final GeoPoint beginGeoPt, final GeoPoint endGeoPt, final long duration) {
        final Handler handler = new Handler();
        final long startTime = SystemClock.uptimeMillis();

        final Interpolator interpolator = new LinearInterpolator();

        // set car bearing for current part of path
        float angleDeg = (float) (180 * getAngle(beginGeoPt, endGeoPt) / Math.PI);
        Matrix matrix = new Matrix();
        matrix.postRotate(angleDeg);
//        marker_redd.setIcon(BitmapDescriptorFactory.fromBitmap(Bitmap.createBitmap(mMarkerIcon, 0, 0, mMarkerIcon.getWidth(), mMarkerIcon.getHeight(), matrix, true)));
        marker.setIcon(new BitmapDrawable(mContext.getResources(), Bitmap.createBitmap(mMarkerIcon,
                0, 0, mMarkerIcon.getWidth(), mMarkerIcon.getHeight(), matrix, true)));

        handler.post(new Runnable() {
            @Override
            public void run() {
                double beginLat = beginGeoPt.getLatitude();
                double beginLon = beginGeoPt.getLongitude();

                double endLat = endGeoPt.getLatitude();
                double endLon = endGeoPt.getLongitude();

                // calculate phase of animation
                long elapsed = SystemClock.uptimeMillis() - startTime;
                float t = interpolator.getInterpolation((float) elapsed / duration);
                // calculate new position for marker_redd
                double lat = (endLat - beginLat) * t + beginLat;
                double lngDelta = endLon - beginLon;

                if (Math.abs(lngDelta) > 180) {
                    lngDelta -= Math.signum(lngDelta) * 360;
                }
                double lng = lngDelta * t + beginLon;

//                marker_redd.setPosition(new LatLng(lat, lng));
                marker.setPosition(new GeoPoint(lat, lng));

                // if not end of line segment of path
                if (t < 1.0) {
                    // call next marker_redd position
                    handler.postDelayed(this, 16);
                } else {
                    // call turn animation
                    nextTurnAnimation();
                }
            }
        });
    }


    private void nextTurnAnimation() {
        mIndexCurrentPoint++;

        if (mIndexCurrentPoint < mPathPolygonPoints.size() - 1) {
            GeoPoint prevGeoPt = mPathPolygonPoints.get(mIndexCurrentPoint - 1);
            GeoPoint currGeoPt = mPathPolygonPoints.get(mIndexCurrentPoint);
            GeoPoint nextGeoPt = mPathPolygonPoints.get(mIndexCurrentPoint + 1);

            float beginAngle = (float) (180 * getAngle(prevGeoPt, currGeoPt) / Math.PI);
            float endAngle = (float) (180 * getAngle(currGeoPt, nextGeoPt) / Math.PI);

            animateCarTurn(mCarMarker, beginAngle, endAngle, TURN_ANIMATION_DURATION);
        }
    }

    private void animateCarTurn(final Marker marker, final float startAngle, final float endAngle, final long duration) {
        final Handler handler = new Handler();
        final long startTime = SystemClock.uptimeMillis();
        final Interpolator interpolator = new LinearInterpolator();

        final float dAndgle = endAngle - startAngle;

        Matrix matrix = new Matrix();
        matrix.postRotate(startAngle);
        Bitmap rotatedBitmap = Bitmap.createBitmap(mMarkerIcon, 0, 0, mMarkerIcon.getWidth(), mMarkerIcon.getHeight(), matrix, true);
        marker.setIcon(new BitmapDrawable(mContext.getResources(), rotatedBitmap));

        handler.post(new Runnable() {
            @Override
            public void run() {

                long elapsed = SystemClock.uptimeMillis() - startTime;
                float t = interpolator.getInterpolation((float) elapsed / duration);

                Matrix m = new Matrix();
                m.postRotate(startAngle + dAndgle * t);
                marker.setIcon(new BitmapDrawable(mContext.getResources(),
                        Bitmap.createBitmap(mMarkerIcon, 0, 0, mMarkerIcon.getWidth(), mMarkerIcon.getHeight(), m, true)));

                if (t < 1.0) {
                    handler.postDelayed(this, 16);
                } else {
                    nextMoveAnimation();
                }
            }
        });
    }

    private void nextMoveAnimation() {
        if (mIndexCurrentPoint < mPathPolygonPoints.size() - 1) {
            animateCarMove(mCarMarker, mPathPolygonPoints.get(mIndexCurrentPoint), mPathPolygonPoints.get(mIndexCurrentPoint + 1), MOVE_ANIMATION_DURATION);
        }
    }

    private double getAngle(GeoPoint beginGeoPt, GeoPoint endGeoPt) {
        double beginLat = beginGeoPt.getLatitude();
        double beginLon = beginGeoPt.getLongitude();

        double endLat = endGeoPt.getLatitude();
        double endLon = endGeoPt.getLongitude();
        double f1 = Math.PI * beginLat / 180;
        double f2 = Math.PI * endLat / 180;
        double dl = Math.PI * (endLon - beginLon) / 180;
        return Math.atan2(Math.sin(dl) * Math.cos(f2), Math.cos(f1) * Math.sin(f2) - Math.sin(f1) * Math.cos(f2) * Math.cos(dl));
    }
}


