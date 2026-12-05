package com.tciexp.ba.user.ba.geofencing

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.text.TextUtils
import android.util.Log
import android.widget.Toast
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.tciexp.ba.user.ba.delivery.Delivery_Data_View_DWS
import com.tciexp.ba.util.Util

class UnDlyGeofenceBroadcastReceiver : BroadcastReceiver(){
    private val TAG = UnDlyGeofenceBroadcastReceiver::class.java.name
    override fun onReceive(context: Context?, intent: Intent?) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent!!)
        Log.d(TAG, "" + geofencingEvent.hasError() + " ..Receiver called... " + geofencingEvent.toString())

        if (geofencingEvent.hasError()) {
            val geofenceError = GeofenceErrorMessage.getErrorString(context!!, geofencingEvent.errorCode)
            Log.e(TAG, geofenceError)
            return
        }
        // Get the transition type
        val geofenceTransition = geofencingEvent.geofenceTransition
        Log.d(TAG, "TRANSITION ==> : " + geofenceTransition)

        // Test that the reported transition was of interest
        if (geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER) {
//                geofenceTransition == Geofence.GEOFENCE_TRANSITION_EXIT) {
            Toast.makeText(context, "Yes Connected!!", Toast.LENGTH_LONG).show()
            // Get the geofences that were triggered.
            // A single event can trigger multiple geofences
            val triggerGeofences = geofencingEvent.triggeringGeofences

            // Get the transition detail of a String
            val geofenceTransitionDetails = getGeofenceTransitionDetails(
                    geofenceTransition,
                    triggerGeofences)

            Log.d(TAG, "Geofence transition dtl: ------> " + geofenceTransitionDetails)

            // Send notification and Log the transition details (TEMPORARY)
//            sendNotification(context, geofenceTransitionDetails)

             //Delivery_Data_View_DWS().takePicture()

            val msg = "You are not at customer location!"
            //showAlertAndStartActivity(msg, context)
            //Toast.makeText(context,msg,Toast.LENGTH_LONG).show()
            Util.customToastView(context, msg)
            Delivery_Data_View_DWS().TackImageFromGeofence(context, "NO")

        } else if(geofenceTransition == Geofence.GEOFENCE_TRANSITION_EXIT) {
//            Toast.makeText(context, "You are outside of the Branch location", Toast.LENGTH_LONG).show()
            //val msg = "You are not at customer location!"
            //showAlertAndStartActivity(msg, context)
            //Toast.makeText(context,msg,Toast.LENGTH_LONG).show()
            //Util.customToastView(context,msg)
            Delivery_Data_View_DWS().TackImageFromGeofence(context, "YES")

        }
    }

    private fun getGeofenceTransitionDetails(geofenceTransition: Int, triggeringGeofences: List<Geofence>): String {

        val geofenceTransitionString = getTransitionString(geofenceTransition)

        // Get the Ids of each geofence that was triggered.
        val triggeringGeofencesIdsList = ArrayList<String>()
        for (geofence in triggeringGeofences) {
            triggeringGeofencesIdsList.add(geofence.requestId)
        }
        val triggeringGeofencesIdsString = TextUtils.join(", ", triggeringGeofencesIdsList)

        return geofenceTransitionString + ": " + triggeringGeofencesIdsString
    }

    private fun getTransitionString(transitionType: Int): String {
        when (transitionType) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> return "Geofence Enter"
            Geofence.GEOFENCE_TRANSITION_EXIT -> return "Geofence Exit"
            else -> return "Unknown Geofence Transition"
        }
    }


    private fun showAlertAndStartActivity(msg: String, context: Context?) {
        Log.d(TAG, msg)
       // Util.saveStringPreferences(context, Util.PREFS_GEOFENCE_ATTENDANCE_RES_MSG, msg)
        val intent = Intent(context, Delivery_Data_View_DWS::class.java)
//        intent.putExtra(GEOFENCE_ALERT_MESSAGE, msg)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context!!.startActivity(intent)
    }

}