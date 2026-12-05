package com.tciexp.ba.user.ba.delivery;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Polls the UPI payment status API every 15 seconds until the payment is SUCCESS
 * (or {@link #stop()} is called).
 */
public class UpiPaymentPoller {

    private static final String TAG = "UpiPaymentPoller";

    private static final String STATUS_URL = "https://customerportal.tciexpress.in/api/v1/UPISTATUS/UPI-PAYMENT-STATUS";

    private static final long POLL_INTERVAL_MS = 15_000L;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build();

    public interface Listener {
        /** Payment confirmed. Polling has stopped. Called on the main thread. */
        void onPaymentSuccess(String transactionNo);

        /** Each check that is not yet SUCCESS (pending, error, no record). Called on the main thread. */
        void onPaymentPending(String message);
    }

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Listener listener;

    private String transactionNo;
    private String docketNo;
    private double amount;
    private Call inFlight;
    private boolean running;
    /** Incremented on every start/stop so late responses from an old session are ignored. */
    private int session;

    private final Runnable pollTask = this::checkNow;

    public UpiPaymentPoller(Listener listener) {
        this.listener = listener;
    }

    /**
     * @param transactionNo tranId from UPI-QR-INFO (same value sent as "tr" in the QR)
     * @param docketNo      docket number
     * @param amount        COD amount in the QR
     */
    public void start(String transactionNo, String docketNo, double amount) {
        stop();
        this.transactionNo = transactionNo == null ? "" : transactionNo.trim();
        this.docketNo = docketNo == null ? "" : docketNo.trim();
        this.amount = amount;
        running = true;
        // Give the customer time to scan and pay before the first check.
        mainHandler.postDelayed(pollTask, POLL_INTERVAL_MS);
    }

    public void stop() {
        running = false;
        session++;
        mainHandler.removeCallbacks(pollTask);
        if (inFlight != null) {
            inFlight.cancel();
            inFlight = null;
        }
    }

    /**
     * Checks the status right now (e.g. refresh button) instead of waiting for the next 15 sec poll.
     * Any pending or in-flight check is dropped; polling continues every 15 sec afterwards.
     */
    public void refreshNow() {
        if (!running) return;
        session++; // ignore the response of a check we cancel here
        mainHandler.removeCallbacks(pollTask);
        if (inFlight != null) {
            inFlight.cancel();
            inFlight = null;
        }
        checkNow();
    }

    public boolean isRunning() {
        return running;
    }

    private void checkNow() {
        if (!running) return;
        final int mySession = session;

        JSONObject body = new JSONObject();
        try {
            body.put("transactionNo", transactionNo);
            body.put("docketNo", docketNo);
            body.put("amount", amount);
        } catch (Exception e) {
            Log.e(TAG, "body build failed", e);
            scheduleNext(mySession);
            return;
        }

        Request request = new Request.Builder()
                .url(STATUS_URL)
                .addHeader("accept", "text/plain")
                .post(RequestBody.create(body.toString(), JSON))
                .build();

        Log.d(TAG, "check -> " + body);
        inFlight = CLIENT.newCall(request);
        inFlight.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "status call failed", e);
                deliver(mySession, false, "Unable to check payment, retrying...");
            }

            @Override
            public void onResponse(Call call, Response response) {
                String text = "";
                try {
                    if (response.body() != null) text = response.body().string();
                } catch (IOException e) {
                    Log.e(TAG, "read failed", e);
                } finally {
                    response.close();
                }
                Log.d(TAG, "check <- " + response.code() + " " + text);
                deliver(mySession, isSuccess(text), "Waiting for payment...");
            }
        });
    }

    /**
     * true only when success=true and data[] has a row with status SUCCESS for our transaction.
     * A row that carries an id field (refNo / transactionNo / tranId) must match our transactionNo.
     */
    private boolean isSuccess(String text) {
        try {
            JSONObject json = new JSONObject(text);
            if (!json.optBoolean("success", false)) return false;
            JSONArray data = json.optJSONArray("data");
            if (data == null) return false;
            for (int i = 0; i < data.length(); i++) {
                JSONObject row = data.optJSONObject(i);
                if (row == null) continue;
                if (!"SUCCESS".equalsIgnoreCase(row.optString("status").trim())) continue;
                String id = firstNonEmpty(row, "transactionNo", "refNo", "tranId");
                if (id.isEmpty() || transactionNo.equals(id)) return true;
            }
        } catch (Exception e) {
            Log.e(TAG, "parse failed: " + text, e);
        }
        return false;
    }

    private static String firstNonEmpty(JSONObject row, String... keys) {
        for (String k : keys) {
            String v = row.optString(k, "").trim();
            if (!v.isEmpty() && !"null".equalsIgnoreCase(v)) return v;
        }
        return "";
    }

    private void deliver(final int mySession, final boolean paid, final String message) {
        mainHandler.post(() -> {
            if (!running || mySession != session) return; // stopped or restarted meanwhile
            inFlight = null;
            if (paid) {
                stop();
                listener.onPaymentSuccess(transactionNo);
            } else {
                listener.onPaymentPending(message);
                scheduleNext(mySession);
            }
        });
    }

    private void scheduleNext(int mySession) {
        if (running && mySession == session) {
            mainHandler.postDelayed(pollTask, POLL_INTERVAL_MS);
        }
    }
}
