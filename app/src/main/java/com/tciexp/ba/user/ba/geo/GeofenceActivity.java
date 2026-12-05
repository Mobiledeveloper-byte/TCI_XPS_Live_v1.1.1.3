package com.tciexp.ba.user.ba.geo;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.tciexp.ba.R;
import com.tciexp.ba.user.ba.geofencing.GeofenceBroadcastReceiver;

import java.util.ArrayList;
import java.util.Map;

public class GeofenceActivity extends AppCompatActivity {

    private GeofencingClient geofencingClient;
    private ArrayList<Geofence> geofencesList = new ArrayList<>();
    private PendingIntent geofencePendingIntent;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.geofencing_activity);

        geofencingClient = LocationServices.getGeofencingClient(this);

        initViews();
        populateGeofenceList();
    }

    private void initViews() {
        Button add = findViewById(R.id.add);
        Button remove = findViewById(R.id.remove);
        add.setOnClickListener(v -> addGeofence());
        remove.setOnClickListener(v -> removeGeofence());
    }

    private void populateGeofenceList() {
        for (Map.Entry<String, LatLng> entry : GeofenceConstants.MY_LOCATIONS_LAT_LON.entrySet()) {
            geofencesList.add(new Geofence.Builder()
                    .setRequestId(entry.getKey())
                    .setCircularRegion(entry.getValue().latitude,
                            entry.getValue().longitude,
                            GeofenceConstants.GEOFENCE_RADIUS_IN_METERS)
                    .setExpirationDuration(GeofenceConstants.GEOFENCE_EXPIRATION_IN_MILLISECONDS)
                    .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER |
                            Geofence.GEOFENCE_TRANSITION_EXIT)
                    .build());
        }
    }

    private void addGeofence() {
        geofencingClient.addGeofences(getGeofencingRequest(), getGeofencePendingIntent())
                .addOnSuccessListener(this, aVoid -> {
                    // Geofence Added
                    Toast.makeText(this, "Geofence addded", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(this, aVoid -> {
                    // Geofence failed to add
                    Toast.makeText(this, "Failed to add Geofence", Toast.LENGTH_SHORT).show();
                });
    }

    private void removeGeofence() {
        geofencingClient.removeGeofences(getGeofencePendingIntent())
                .addOnSuccessListener(this, aVoid -> {
                    // Geofence Removed
                    Toast.makeText(this, "Geofence removed successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(this, aVoid -> {
                    // Geofence failed to Removed
                    Toast.makeText(this, "Failed to remove Geofence", Toast.LENGTH_SHORT).show();
                });
    }

    private GeofencingRequest getGeofencingRequest() {
        GeofencingRequest.Builder builder = new GeofencingRequest.Builder();
        builder.setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER);
        builder.addGeofences(geofencesList);
        return builder.build();
    }

    private PendingIntent getGeofencePendingIntent() {
        if (geofencePendingIntent != null) {
            return geofencePendingIntent;
        }

        Intent intent = new Intent(this, GeofenceBroadcastReceiver.class);
        geofencePendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        return geofencePendingIntent;
    }
}
