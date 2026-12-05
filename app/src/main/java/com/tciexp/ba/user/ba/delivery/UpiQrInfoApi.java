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
 * Registers a UPI QR for a docket and returns the transaction id (tranId) to put in the QR's "tr" field.
 *
 * POST https://customerportal.tciexpress.in/api/v1/UPISTATUS/UPI-QR-INFO
 * body:     {"docketNo": "...", "branchCode": "...", "amount": 1250.00}
 * response: {"success": true, "message": "...", "data": [{"tranId": "1769", "branchCode": "XAAB", "billNo": "037590582"}]}
 */
public final class UpiQrInfoApi {

    private static final String TAG = "UPI_QR_INFO";
    private static final String URL = "https://customerportal.tciexpress.in/api/v1/UPISTATUS/UPI-QR-INFO";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            // The server often takes 15-20 sec to answer, so allow more than that.
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .build();

    public interface Callback2 {
        /** Called on the main thread with the tranId to use in the QR. */
        void onTranId(String tranId);

        /** Called on the main thread with a message the user can read. */
        void onError(String message);
    }

    private UpiQrInfoApi() {
    }

    /** @return the call, so the caller can cancel it (e.g. when the screen closes). */
    public static Call request(String docketNo, String branchCode, double amount, final Callback2 cb) {
        final Handler main = new Handler(Looper.getMainLooper());
        JSONObject body = new JSONObject();
        try {
            body.put("docketNo", docketNo);
//            body.put("branchCode", branchCode);
            body.put("amount", amount);
        } catch (Exception e) {
            main.post(() -> cb.onError("Could not build request"));
            return null;
        }

        Request request = new Request.Builder()
                .url(URL)
                .addHeader("accept", "text/plain")
                .post(RequestBody.create(body.toString(), JSON))
                .build();

        Log.d(TAG, "request -> " + body);
        Call call = CLIENT.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call c, IOException e) {
                if (c.isCanceled()) return;
                Log.e(TAG, "request failed", e);
                main.post(() -> cb.onError("Network error, check internet"));
            }

            @Override
            public void onResponse(Call c, Response response) {
                String text = "";
                try {
                    if (response.body() != null) text = response.body().string();
                } catch (IOException e) {
                    Log.e(TAG, "read failed", e);
                } finally {
                    response.close();
                }
                Log.d(TAG, "response <- " + response.code() + " " + text);

                String tranId = null;
                String error = "Server error " + response.code();
                try {
                    JSONObject json = new JSONObject(text);
                    if (json.optBoolean("success", false)) {
                        JSONArray data = json.optJSONArray("data");
                        if (data != null && data.length() > 0) {
                            String id = data.getJSONObject(0).optString("tranId", "").trim();
                            if (!id.isEmpty() && !"null".equalsIgnoreCase(id)) tranId = id;
                        }
                        if (tranId == null) {
                            // e.g. success:true but "Amount must be greater than zero" and an empty tranId
                            String msg = json.optString("message", "");
                            error = msg.isEmpty() ? "Server did not return a transaction id" : msg;
                        }
                    } else {
                        String msg = json.optString("message", "");
                        if (msg.isEmpty()) msg = json.optString("title", "");
                        if (!msg.isEmpty()) error = msg;
                    }
                } catch (Exception e) {
                    Log.e(TAG, "parse failed: " + text, e);
                }

                final String id = tranId;
                final String err = error;
                main.post(() -> {
                    if (id != null) cb.onTranId(id);
                    else cb.onError(err);
                });
            }
        });
        return call;
    }
}
