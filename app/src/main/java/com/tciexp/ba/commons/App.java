package com.tciexp.ba.commons;

import android.app.Application;
import android.content.Context;

import com.google.firebase.messaging.FirebaseMessaging;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.fcm.MyFirebaseMessagingService;
import com.tciexp.ba.tab.pager.DBHandler_Cl;
import com.tciexp.ba.user.ba.retrofit.MarkAttendanceApi;
import com.tciexp.ba.user.ba.retrofit.RetrofitClient;

import retrofit2.Retrofit;

/**
 * Created by IT_NAVDEEP on 7/5/2017.
 */
public class App extends Application {
    public static Context context;
    private MarkAttendanceApi restApi;
    private Retrofit retrofit;
    private static DBHandler_Cl dbCl;
    private static DBHandler_Delivery dbDly;

    // Printer resources
    private static PrinterConnectivity printerConnectivity;
    private static PrinterConnection printCallBack;
    private static boolean isPrinterConnected;


    public static PrinterConnection getPrintCallBack() {
        return printCallBack;
    }

    public static void setPrintCallBack(PrinterConnection printCallBack) {
        App.printCallBack = printCallBack;
    }

    public boolean isPrinterConnected() {
        return isPrinterConnected;
    }

    public void setPrinterConnected(boolean printerConnected) {
        isPrinterConnected = printerConnected;
    }

    public static Context getContext() {
        return context;
    }

    public Retrofit getRetrofit() {
        return retrofit;
    }

    public MarkAttendanceApi getRestApi() {
        return restApi;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        context = getApplicationContext();
        // The crash screen runs in its own ":crash" process: skip DB/printer/FCM setup there.
        if (CrashHandler.isCrashProcess()) return;
        // Show any crash on screen (error + where + stack trace) instead of just closing the app.
        CrashHandler.install(this);
        dbCl = new DBHandler_Cl(this);
        dbDly = new DBHandler_Delivery(this);
        retrofit = RetrofitClient.getRetrofitInstance();
        restApi = retrofit.create(MarkAttendanceApi.class);
        printerConnectivity = new PrinterConnectivity(context);
        initFcm();
    }

    /** Firebase Cloud Messaging setup: notification channel, token, and a broadcast topic. */
    private void initFcm() {
        try {
            MyFirebaseMessagingService.createNotificationChannel(this);
            MyFirebaseMessagingService.fetchToken(this);
            // Lets you send to every BA device from the Firebase console by targeting topic "all_ba"
            FirebaseMessaging.getInstance().subscribeToTopic("all_ba");
        } catch (Exception e) {
            android.util.Log.e("FCM", "FCM init failed", e);
        }
    }

    public static PrinterConnectivity getPrinterConnectivity() {
        return printerConnectivity;
    }

    public static void resetPrinterConnectivity() {
        printerConnectivity.releaseResources();
        printerConnectivity = null;
        printCallBack = null;
        printerConnectivity = new PrinterConnectivity(context);
        isPrinterConnected = false;
    }

    public static DBHandler_Cl getDbCl() {
        return dbCl;
    }

    public static DBHandler_Delivery getDbDly() {
        return dbDly;
    }
}
