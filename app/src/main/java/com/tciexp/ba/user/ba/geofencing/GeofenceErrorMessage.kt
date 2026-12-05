package com.tciexp.ba.user.ba.geofencing

import android.content.Context
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.location.GeofenceStatusCodes


internal object GeofenceErrorMessage {

    /**
     * Returns the error string for a geofencing exception.
     */
    fun getErrorString(context: Context, e: Exception): String {
        return if (e is ApiException) {
            getErrorString(context, (e as ApiException).getStatusCode())
        } else {
            "Unknown Geofence Error"
        }
    }

    /**
     * Returns the error string for a geofencing error code.
     */
    fun getErrorString(context: Context, errorCode: Int): String {
        when (errorCode) {
            GeofenceStatusCodes.GEOFENCE_NOT_AVAILABLE -> return "Geofence not available"
            GeofenceStatusCodes.GEOFENCE_TOO_MANY_GEOFENCES -> return "Too many Geofences"
            GeofenceStatusCodes.GEOFENCE_TOO_MANY_PENDING_INTENTS -> return "Too many Pending Intents"
            else -> return "Unknown Geofence Error"
        }
    }
}
/**
 * Prevents instantiation.
 */