package in.tciexpress.openstreetmapba.map_options;

import android.content.Context;

import org.osmdroid.api.IMapController;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import in.tciexpress.openstreetmapba.R;

/**
 * Created by IT_NAVDEEP on 1/2/2018.
 */

public class CurrentLocation {

    public static void setCurrentLocation(Context context, MapView map, IMapController mapController) {
        double latitude = 28.4472372;
        double longitude = 77.04061469999999;

        GeoPoint currPoint = new GeoPoint(latitude, longitude);  //white house
        Marker currMarker = new Marker(map);
        currMarker.setPosition(currPoint);
        currMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        currMarker.setIcon(context.getResources().getDrawable(R.drawable.marker_blue));
//            startMarker.setTitle("White House");
        currMarker.setSnippet("Address = " + "sector 32, gurugram");
        currMarker.setSubDescription("Time = " + "02-JAN-2018 04:00");
        map.getOverlays().add(currMarker);

        mapController.setCenter(currPoint);
        mapController.setZoom(13);

        map.invalidate();
    }
}
