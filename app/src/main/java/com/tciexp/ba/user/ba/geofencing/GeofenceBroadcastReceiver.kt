 package com.tciexp.ba.user.ba.geofencing

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Build
import android.text.TextUtils
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.TaskStackBuilder
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.tciexp.ba.R
import com.tciexp.ba.gps.LocationPlayServiceTracker
import com.tciexp.ba.gps.LocationPlayServiceTracker.OnConnectedPlayService
import com.tciexp.ba.tcixps.delevery.MainActivity
import com.tciexp.ba.user.ba.day_activity.BaMarkAttendanceActivity
import com.tciexp.ba.user.ba.day_activity.BaMarkAttendanceAsync
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringOnlyResponse
import com.tciexp.ba.util.Util
import com.tciexp.ba.util.Util.PREFS_GEOFENCE_ATTENDANCE_RES_MSG
import org.json.JSONException
import org.json.JSONObject


const val TAG = "GeofenceReceiver"
const val CHANNEL_ID = "channel_01"

class GeofenceBroadcastReceiver : BroadcastReceiver() {
    private var lat = 0.0
    private var lon = 0.0

    override fun onReceive(context: Context?, intent: Intent?) {

        //Log.d(TAG, "Receiver called...")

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
        if (geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER || geofenceTransition == Geofence.GEOFENCE_TRANSITION_DWELL) {
//                geofenceTransition == Geofence.GEOFENCE_TRANSITION_EXIT) {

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

            markBaAttendance(context)
        } else if(geofenceTransition == Geofence.GEOFENCE_TRANSITION_EXIT) {

//            Toast.makeText(context, "You are outside of the Branch location", Toast.LENGTH_LONG).show()
            val msg = "You are outside of the Branch location"
            showAlertAndStartActivity(msg, context)
        }else{
            try {
                var tracker = LocationPlayServiceTracker(context)
                tracker.stopLocationUpdates()
                tracker = LocationPlayServiceTracker(context)
                tracker.onConnectionSuccess = OnConnectedPlayService { lastLocation ->
                    if (lastLocation != null) {
                        lat = lastLocation.latitude
                        lon = lastLocation.longitude
                    }
                }
                Log.d("latlog_else=>",lat.toString()+","+lon.toString())
                val latEnd = Util.getStringPreferences(context, Util.PREFS_SESSION_LAT, "0.0")
                val lonEnd = Util.getStringPreferences(context, Util.PREFS_SESSION_LON, "0.0")
                val distance = Util.CalculationByDistance(lat.toDouble(), lon.toDouble(), latEnd.toDouble(), lonEnd.toDouble())
                val GEOFENCE_RADIUS = Util.getFloatPreferences(context, Util.PREFS_GEOFENCE_RADIUS, 100f)
                if (distance > GEOFENCE_RADIUS.toString().toInt()) {
                    markBaAttendance(context)
                }
            } catch (e1: java.lang.Exception) {
                e1.message
            }
        }
    }


    /**
     * Posts a notification in the notification bar when a transition is detected.
     * If the user clicks the notification, control goes to the MainActivity.
     */
    private fun sendNotification(context: Context?, notificationDetails: String) {
        val context: Context = context!!.applicationContext

        // Get an instance of the Notification manager
        val mNotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager?

        // Android O requires a Notification Channel.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "BA App"
            // Create the channel for the notification
            val mChannel = NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_DEFAULT)

            // Set the Notification Channel for the Notification Manager.
            mNotificationManager!!.createNotificationChannel(mChannel)
        }

        // Create an explicit content Intent that starts the main Activity.
        val notificationIntent = Intent(context, MainActivity::class.java)

        // Construct a task stack.
        val stackBuilder = TaskStackBuilder.create(context)

        // Add the main Activity to the task stack as the parent.
        stackBuilder.addParentStack(MainActivity::class.java)

        // Push the content Intent onto the stack.
        stackBuilder.addNextIntent(notificationIntent)

        // Get a PendingIntent containing the entire back stack.
        val notificationPendingIntent = stackBuilder.getPendingIntent(0, PendingIntent.FLAG_UPDATE_CURRENT)

        // Get a notification builder that's compatible with platform versions >= 4
        val builder = NotificationCompat.Builder(context)

        // Define the notification settings.
        builder.setSmallIcon(R.drawable.bell)
                // In a real app, you may want to use a library like Volley
                // to decode the Bitmap.
                .setLargeIcon(BitmapFactory.decodeResource(context.resources,
                        R.drawable.bell))
                .setColor(Color.RED)
                .setContentTitle(notificationDetails)
                .setContentText("BA - STARTED DAY")
                .setContentIntent(notificationPendingIntent)

        // Set the Channel ID for Android O.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setChannelId(CHANNEL_ID) // Channel ID
        }

        // Dismiss notification once the user touches it.
        builder.setAutoCancel(true)

        // Issue the notification
        mNotificationManager!!.notify(0, builder.build())
    }

    // Gets transition details and returns them as a formatted string.

    private fun getGeofenceTransitionDetails(
            geofenceTransition: Int,
            triggeringGeofences: List<Geofence>): String {

        val geofenceTransitionString = getTransitionString(geofenceTransition)

        // Get the Ids of each geofence that was triggered.
        val triggeringGeofencesIdsList = ArrayList<String>()
        for (geofence in triggeringGeofences) {
            triggeringGeofencesIdsList.add(geofence.requestId)
        }
        val triggeringGeofencesIdsString = TextUtils.join(", ", triggeringGeofencesIdsList)

        return geofenceTransitionString + ": " + triggeringGeofencesIdsString
    }


    // Maps geofence transition types to their human-readable equivalents.

    private fun getTransitionString(transitionType: Int): String {
        when (transitionType) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> return "Geofence Enter"
            Geofence.GEOFENCE_TRANSITION_EXIT -> return "Geofence Exit"
            else -> return "Unknown Geofence Transition"
        }
    }

    private fun markBaAttendance(context: Context?) {
        if (Util.isNetworkAvailable(context)) {
            BaMarkAttendanceAsync(null, context, "IN", DelegateStringOnlyResponse { response ->
                Log.d(TAG, "==========> " + response)
                if (response != null) {
                    parseJsonResponse(response, context)
                } else {
                    val msg = context!!.getResources().getString(R.string.alert_msg_server_error)
                    showAlertAndStartActivity(msg, context)
                }
            }).execute()
        } else{
            val msg = context!!.getResources().getString(R.string.check_internet_connection)
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }
    
     fun parseJsonResponse(response: String, context: Context?) {
        try {
            val jObj = JSONObject(response)
//        val compulsory = jObj.getString("COMPULSORY")
//        val radius = jObj.getString("RADIUS")
            val inTime = jObj.getString("IN_TIME")
            val msg = jObj.getString("MESSAGE")
            val flag = jObj.getString("FLAG")
            if (flag.equals("SUCCESS")) {
    //            Util.saveFloatPreferences(context, Util.PREFS_GEOFENCE_RADIUS, radius.toFloat())
                Util.saveStringPreferences(context, Util.PREFS_USER_START_TIME, inTime.split(" ")[1])
                val currDateOnly = Util.getSQLformattedDateOnly(Util.sqliteCurrentDate())
                Util.saveStringPreferences(context, Util.PREFS_USER_ENTRY_DATE, currDateOnly)
            }
            showAlertAndStartActivity(msg, context)
        } catch (e: JSONException) {
            Toast.makeText(context, "GeofenceBReceiver_206_JSONException: " + e.message +
                    "\n RESPONSE - " + response, Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "GeofenceBReceivert_208_Exception: " + e.message +
                    "\n RESPONSE - " + response, Toast.LENGTH_LONG).show()
        }
    }

    private fun startBaAttendanceActivity(context: Context?) {
        val intent = Intent(context, BaMarkAttendanceActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context!!.startActivity(intent)
    }

    private fun showAlertAndStartActivity(msg: String, context: Context?) {
        Log.d(TAG, msg)
        Util.saveStringPreferences(context, PREFS_GEOFENCE_ATTENDANCE_RES_MSG, msg)
        val intent = Intent(context, BaMarkAttendanceActivity::class.java)
//        intent.putExtra(GEOFENCE_ALERT_MESSAGE, msg)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context!!.startActivity(intent)
    }
}