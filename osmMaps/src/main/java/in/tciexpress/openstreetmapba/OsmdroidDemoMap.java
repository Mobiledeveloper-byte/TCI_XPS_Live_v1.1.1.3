package in.tciexpress.openstreetmapba;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.Nullable;

import org.osmdroid.api.IMapController;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapController;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.PathOverlay;

/**
 * Created by IT_NAVDEEP on 12/21/2017.
 */

public class OsmdroidDemoMap extends Activity {
    private MapView mMapView;
//    private MapController mMapController;
    private IMapController mMapController;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.osm_main);

        mMapView = (MapView) findViewById(R.id.mapview);
        mMapView.setTileSource(TileSourceFactory.MAPNIK);
        mMapView.setBuiltInZoomControls(true);
        mMapView.setMultiTouchControls(true);
        mMapController = mMapView.getController();
        mMapController.setZoom(13);

//        GeoPoint gPt0 = new GeoPoint(51500000, -150000);
//        GeoPoint gPt1 = new GeoPoint(gPt0.getLatitudeE6()+ mIncr, gPt0.getLongitudeE6());
//        GeoPoint gPt2 = new GeoPoint(gPt0.getLatitudeE6()+ mIncr, gPt0.getLongitudeE6() + mIncr);
//        GeoPoint gPt3 = new GeoPoint(gPt0.getLatitudeE6(), gPt0.getLongitudeE6() + mIncr);

        GeoPoint gPt0 = new GeoPoint(28.4814514,77.032878);
        GeoPoint gPt1 = new GeoPoint(28.4266083,77.3003783);
        GeoPoint gPt2 = new GeoPoint(28.4079999,77.1720619);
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
        mMapView.getOverlays().add(myPath);
    }
}
