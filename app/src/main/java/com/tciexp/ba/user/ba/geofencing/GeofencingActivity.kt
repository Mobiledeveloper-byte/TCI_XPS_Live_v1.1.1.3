package com.tciexp.ba.user.ba.geofencing

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.tciexp.ba.R


const val GEOFENCE_ID = "TCI_GEOFENCE"
const val LAT = 28.448610
const val LON = 77.039150
const val GEOFENCE_RADIUS_IN_METERS = 100f
const val GEOFENCE_EXPIRATION_DURATION_MILLIS = 1000 * 60 * 10L

class GeofencingActivity : AppCompatActivity() {

    private lateinit var add: Button
    private lateinit var remove: Button
    private lateinit var geofencingClient: GeofencingClient

//    private lateinit var geofence: Geofence
    private var geofenceList = ArrayList<Geofence>()

    private val geoFencePendingIntent: PendingIntent by lazy {
        val intent = Intent(this, GeofenceBroadcastReceiver::class.java)

        // We use FLAG_UPDATE_CURRENT so that we get same pending intent back when
        // calling addGeofences() and removeGeofences()
        PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.geofencing_activity)
//        setSupportActionBar(toolbar)

        add = findViewById(R.id.add)
        remove = findViewById(R.id.remove)

        add.setOnClickListener { v -> addGeofence() }
        remove.setOnClickListener { v -> removeGeofence() }

        geofencingClient = LocationServices.getGeofencingClient(this)

        geofenceList.add(Geofence.Builder()
                // Set request ID of geofence; String to identify the geofence
                .setRequestId(GEOFENCE_ID)
                .setCircularRegion(LAT, LON, GEOFENCE_RADIUS_IN_METERS)

                // Sets expiration duration of geofence, this Geofence gets automatically removed
                // after this period of time
                .setExpirationDuration(GEOFENCE_EXPIRATION_DURATION_MILLIS)

                // Tracking entry and exit transition, Alerts are only generated for these transitions
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT)
                // Create the geofence
                .build())

        // Add a geofence
//        addGeofence()
    }

    // Add a geofence
    private fun addGeofence() {
        geofencingClient.addGeofences(getGeofencingRequest(), geoFencePendingIntent)?.run {
            addOnSuccessListener {
                // Geofence added
                Toast.makeText(this@GeofencingActivity, "Geofence added successfully", Toast.LENGTH_SHORT).show()
            }
            addOnFailureListener {
                // Failed to addd geofences
                Toast.makeText(this@GeofencingActivity, "Failed to add Geofence", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Remove a geofence
    private fun removeGeofence() {
        geofencingClient.removeGeofences(geoFencePendingIntent)?.run {
            addOnSuccessListener {
                // Geofence remove
                Toast.makeText(this@GeofencingActivity, "Geofence removed successfully", Toast.LENGTH_SHORT).show()
            }
            addOnFailureListener {
                // Failed to remove geofences
                Toast.makeText(this@GeofencingActivity, "Failed to remove Geofence", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Specify Geofences to monitor
    private fun getGeofencingRequest(): GeofencingRequest {
        return GeofencingRequest.Builder().apply {
            setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            addGeofences(geofenceList)
        }.build()
    }
}
