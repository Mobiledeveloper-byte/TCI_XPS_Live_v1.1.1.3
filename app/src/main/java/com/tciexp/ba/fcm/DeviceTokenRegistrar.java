package com.tciexp.ba.fcm;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.firebase.messaging.FirebaseMessaging;
import com.tciexp.ba.commons.App;

import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Sends the logged-in user's mobile number + FCM token to the backend so it can push to this device.
 * Runs in the background; failures are only logged and never block login.
 *
 * The result of the last attempt is saved (see {@link #STATUS_PREFS}) so screens can show
 * whether this device is registered for push notifications.
 */
public final class DeviceTokenRegistrar {

    private static final String TAG = "FCM_REGISTER";
    private static final String REGISTER_URL =
            "https://agentcalling.tciexpress.in/api/Notification/RegisterDeviceToken";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    /** Registration status store. Screens can listen to changes on this file. */
    public static final String STATUS_PREFS = "fcm_register_status";
    public static final String KEY_STATUS = "status";
    private static final String KEY_MOBILE = "mobile";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_TIME = "time";
    private static final String KEY_MESSAGE = "message";

    public static final String STATUS_REGISTERED = "REGISTERED";
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_FAILED = "FAILED";

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build();

    private DeviceTokenRegistrar() {
    }

    /** Fetches the current FCM token and registers it with the given mobile number. */
    public static void register(final Context context, final String mobileNo) {
        final Context app = context.getApplicationContext();
        final String mobile = normalizeMobile(mobileNo);
        if (mobile == null) {
            Log.w(TAG, "Skipping registration, invalid mobile: " + mobileNo);
            saveStatus(app, STATUS_FAILED, mobileNo, null, "Invalid mobile number: " + mobileNo);
            return;
        }
        saveStatus(app, STATUS_PENDING, mobile, null, "Getting Firebase token...");
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            String token = task.isSuccessful() ? task.getResult() : null;
            if (token == null || token.isEmpty()) {
                // Fall back to the last token saved by MyFirebaseMessagingService.
                token = MyFirebaseMessagingService.getSavedToken(app);
            } else {
                MyFirebaseMessagingService.saveToken(app, token);
            }
            if (token == null || token.isEmpty()) {
                Log.w(TAG, "No FCM token available", task.getException());
                saveStatus(app, STATUS_FAILED, mobile, null, "Firebase token not available"
                        + (task.getException() != null ? ": " + task.getException().getMessage() : ""));
                return;
            }
            send(app, mobile, token);
        });
    }

    /** Registers an already known token (used from onNewToken). */
    public static void register(String mobileNo, String token) {
        String mobile = normalizeMobile(mobileNo);
        if (mobile == null || token == null || token.isEmpty()) return;
        send(App.getContext(), mobile, token);
    }

    private static void send(final Context app, final String mobile, final String token) {
        JSONObject body = new JSONObject();
        try {
            body.put("mobileNo", mobile);
            body.put("deviceToken", token);
            body.put("deviceType", "ANDROID");
        } catch (Exception e) {
            Log.e(TAG, "body build failed", e);
            saveStatus(app, STATUS_FAILED, mobile, token, "Could not build request: " + e.getMessage());
            return;
        }

        Request request = new Request.Builder()
                .url(REGISTER_URL)
                .addHeader("accept", "application/json")
                .post(RequestBody.create(body.toString(), JSON))
                .build();

        Log.d(TAG, "register -> " + body);
        saveStatus(app, STATUS_PENDING, mobile, token, "Sending token to server...");
        CLIENT.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "register failed", e);
                saveStatus(app, STATUS_FAILED, mobile, token, "Network error: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) {
                String text = "";
                try {
                    text = response.body() != null ? response.body().string() : "";
                    JSONObject json = new JSONObject(text);
                    String message = json.optString("message");
                    if (json.optBoolean("success", false)) {
                        Log.d(TAG, "registered (" + json.optString("action") + "): " + message);
                        saveStatus(app, STATUS_REGISTERED, mobile, token,
                                message + " (" + json.optString("action") + ")");
                    } else {
                        Log.w(TAG, "register rejected " + response.code() + ": " + text);
                        saveStatus(app, STATUS_FAILED, mobile, token,
                                "Server error " + response.code() + ": "
                                        + (message.isEmpty() ? text : message));
                    }
                } catch (Exception e) {
                    Log.e(TAG, "register response error, HTTP " + response.code(), e);
                    saveStatus(app, STATUS_FAILED, mobile, token,
                            "Unreadable server response (HTTP " + response.code() + "): " + text);
                } finally {
                    response.close();
                }
            }
        });
    }

    // ------------------------------- status -------------------------------

    private static void saveStatus(Context app, String status, String mobile, String token, String message) {
        if (app == null) return;
        SharedPreferences.Editor ed = app.getSharedPreferences(STATUS_PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_STATUS, status)
                .putString(KEY_MOBILE, mobile == null ? "" : mobile)
                .putString(KEY_TIME, new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.US).format(new Date()))
                .putString(KEY_MESSAGE, message == null ? "" : message);
        if (token != null) ed.putString(KEY_TOKEN, token);
        ed.apply(); // listeners are notified on the main thread
    }

    /** Snapshot of the last registration attempt. */
    public static final class Status {
        public final String status;   // REGISTERED / PENDING / FAILED / "" (never tried)
        public final String mobile;
        public final String token;
        public final String time;
        public final String message;

        Status(String status, String mobile, String token, String time, String message) {
            this.status = status;
            this.mobile = mobile;
            this.token = token;
            this.time = time;
            this.message = message;
        }
    }

    /**
     * Current status for the given logged-in mobile. A registration done for a different mobile
     * or an older token counts as not registered.
     */
    public static Status getStatus(Context context, String loggedInMobile) {
        Context app = context.getApplicationContext();
        SharedPreferences sp = app.getSharedPreferences(STATUS_PREFS, Context.MODE_PRIVATE);
        String status = sp.getString(KEY_STATUS, "");
        String mobile = sp.getString(KEY_MOBILE, "");
        String token = sp.getString(KEY_TOKEN, "");
        String time = sp.getString(KEY_TIME, "");
        String message = sp.getString(KEY_MESSAGE, "");

        if (STATUS_REGISTERED.equals(status)) {
            String current = MyFirebaseMessagingService.getSavedToken(app);
            String wanted = normalizeMobile(loggedInMobile);
            if (wanted != null && !wanted.equals(mobile)) {
                status = STATUS_FAILED;
                message = "Registered for a different mobile (" + mobile + "). Tap Retry.";
            } else if (current != null && !current.equals(token)) {
                status = STATUS_FAILED;
                message = "Firebase token has changed since registration. Tap Retry.";
            }
        }
        return new Status(status, mobile, token, time, message);
    }

    /** Keeps the last 10 digits (drops +91 / 0 / spaces). Returns null if not a 10-digit number. */
    static String normalizeMobile(String raw) {
        if (raw == null) return null;
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.length() > 10) digits = digits.substring(digits.length() - 10);
        return digits.length() == 10 ? digits : null;
    }
}
