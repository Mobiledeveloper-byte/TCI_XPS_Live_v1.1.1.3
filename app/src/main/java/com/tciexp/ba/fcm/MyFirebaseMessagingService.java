package com.tciexp.ba.fcm;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.RingtoneManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.tciexp.ba.R;
import com.tciexp.ba.tcixps.delevery.MainActivity;

import java.util.Map;

/**
 * Receives Firebase Cloud Messaging push notifications.
 *
 * - "notification" payloads while the app is in the background are shown automatically by the system
 *   (using the default icon/channel declared in AndroidManifest.xml).
 * - "notification" payloads while the app is in the foreground, and all "data"-only payloads,
 *   arrive in onMessageReceived() and are shown here.
 */
public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "FCM";
    public static final String CHANNEL_ID = "tci_ba_default";
    private static final String PREFS = "fcm_prefs";
    private static final String KEY_TOKEN = "fcm_token";

    /** Called when a new FCM registration token is generated (first launch, reinstall, data clear...). */
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "New FCM token: " + token);
        saveToken(this, token);
        // Token changed while a user is logged in: update it on the backend.
        String mobileNo = com.tciexp.ba.util.Util.getStringPreferences(this,
                com.tciexp.ba.util.Util.PREFS_SESSION_MOBILE_NO, "");
        if (!mobileNo.isEmpty()) {
            DeviceTokenRegistrar.register(mobileNo, token);
        }
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Map<String, String> data = remoteMessage.getData();

        String title = null;
        String body = null;
        if (remoteMessage.getNotification() != null) {
            title = remoteMessage.getNotification().getTitle();
            body = remoteMessage.getNotification().getBody();
        }
        if (title == null) title = data.get("title");
        if (body == null) body = data.get("body");
        if (title == null && body == null) return;
        if (title == null) title = getString(R.string.app_name);

        showNotification(title, body, data);
    }

    private void showNotification(String title, String body, Map<String, String> data) {
        createNotificationChannel(this);

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        for (Map.Entry<String, String> e : data.entrySet()) {
            intent.putExtra(e.getKey(), e.getValue());
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(this, (int) System.currentTimeMillis(),
                intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications_icon)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                .setContentIntent(pendingIntent);

        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null && nm.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                        "General Notifications", NotificationManager.IMPORTANCE_HIGH);
                channel.setDescription("TCI Express BA notifications");
                nm.createNotificationChannel(channel);
            }
        }
    }

    /** Fetches the current token (also logs it so you can send a test message from the Firebase console). */
    public static void fetchToken(final Context context) {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful() || task.getResult() == null) {
                Log.w(TAG, "Fetching FCM token failed", task.getException());
                return;
            }
            String token = task.getResult();
            Log.d(TAG, "FCM token: " + token);
            saveToken(context, token);
        });
    }

    public static void saveToken(Context context, String token) {
        SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_TOKEN, token).apply();
    }

    /** Returns the last known FCM token, or null. Use this when calling your login/registration API. */
    public static String getSavedToken(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_TOKEN, null);
    }
}
