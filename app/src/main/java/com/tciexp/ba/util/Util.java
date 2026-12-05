package com.tciexp.ba.util;

import android.app.ActionBar;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.crashlytics.internal.network.HttpResponse;
import com.tciexp.ba.BuildConfig;
import com.tciexp.ba.R;
import com.tciexp.ba.commons.App;
import com.tciexp.ba.user.login.BA_Login;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;

import javax.net.ssl.HttpsURLConnection;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

public class Util {
    private static final String TAG = "UtilImage";
    public static final String APP_VERSION = "V1.0.7.1";     //     // Live
    //public static final String APP_VERSION = "V1.0.3.3";                   // Trial
    /**
     * NOTE:: HARDCODED imei on files
     * Ba_Login              -   578
     * MapsMainActivity      -   265
     * UserRegisteration     -   636
     * Verify_otp            -   213
     */
    // HARDCODED TELEPHONY
    public static final String HARDCODE_IMEI = "111111111111111";
    public static final String HARDCODE_SIM = "99999999999999999999";
    public static final String HARDCODE_TNUM = "0123456789";

    public static final String PREFS_IMEI = "imei";
    public static final String PREFS_SIMID = "simId";
    public static final String PREFS_BA_CODE = "ba_code";
    public static final String PREFS_XIAOMI_ALERT = "oneTimePermission";
    public static final String PREFS_DOZE_INSTANT_ALARM = "dozeFirstAlarm";

    public static final String PREFS_DELIVERY_LATITUDE = "latitude";
    public static final String PREFS_DELIVERY_LONGITUDE = "longitude";
    public static final String PREFS_DELIVERY_ADDRESS = "address";
    public static final String PREFS_DELIVERY_LOC_DATE = "date";
    public static final String PREFS_IS_ALARM_SET = "isRegistered";

    public static final String PREFS_EMP_BRANCH = "empBranch";
    public static final String PREFS_EMP_CODE = "empCode";
    public static final String PREFS_NEW_BRANCH_USER = "userType";
    
    // Session USER login
    public static final String PREFS_USER_CODE = "userCode";
    public static final String PREFS_SESSION_BA_NAME = "baname";
    public static final String PREFS_SESSION_BA_NAME_PICKUP = "banamePickup";
    public static final String PREFS_SESSION_BRANCH_CODE = "branchCode";
    public static final String PREFS_SESSION_BA_CODE_PICKUP = "baCodePickup";
    public static final String PREFS_SESSION_BRANCH_CODE_PICKUP = "branchCodePickup";
    // BA code of Pickup
    public static final String PREFS_SESSION_BA_CODE = "BA_CODE_dt";
    public static final String PREFS_SESSION_USER_TYPE = "User_Type_dt";
    public static final String PREFS_SESSION_DATE = "session_date";
    public static final String PREFS_SESSION_USER = "session_user";

    public static final String PREFS_SESSION_OUTSCAN_IMEI_NO = "imei_no";
    public static final String PREFS_SESSION_OUTSCAN_SIM_NO = "sim_no";

    public static final String PREFS_SESSION_USER_DETAILS_MIUI = "session_userDetails";

    // Alternate, Primary  - Server Type
    public static final String PREFS_SERVER_TYPE_ALTERNATE = "server_type";

    // PICKUP form type - OLD, NEW
    public static final String PREFS_PICKUP_TYPE = "pickup_type";

    public static final String PREFS_PICKUP_TYPE_SUMMARY = "pickupTypeSummary";
    public static final String PREFS_PICKUP_TYPE_SAVED_FLAG = "pickup_type_flag";

    // USER start, End Time
    public static final String PREFS_USER_ENTRY_DATE = "user_entry_date";
    public static final String PREFS_USER_END_DATE = "user_end_date";
    public static final String PREFS_USER_START_DATE = "user_start_date";
    public static final String PREFS_USER_START_TIME = "user_start_time";
    public static final String PREFS_USER_END_TIME = "user_end_time";
    public static final String PREFS_SESSION_MOBILE_NO = "mobileNo";
    public static final String PREFS_SESSION_LAT = "branch_lat";
    public static final String PREFS_SESSION_LON = "branch_lon";
    public static final String PREFS_GEOFENCE_RADIUS = "geofenceRadius";
    public static final String PREFS_GEOFENCE_MARK_ATTENDANCE_COMPULAORY = "geofenceCompulsory";
    public static final String PREFS_GEOFENCE_ATTENDANCE_RES_MSG = "attendanceResMsg";

    public static final String PREFS_BELL_MSG_COUNTER_INVISIBILE = "bellCounterVisibility";

    // Retrofit
    public static final String RETROFIT_WEBSERVICE_CLASS = "/service.asmx";


    public static String NameSpace() {
        return "http://tempuri.org/";
    }

    /*public static String TestURL(Context context) {
       //return "http://223.31.53.244/BA_WebService_Testing_Trial/service.asmx";           // trial
       //return "https://baapk.tciexpress.in/Service.asmx";
        return "http://223.31.53.244/BA_WebService_Testing_Trial/service.asmx";
    }*/

    public static String TestURL(Context context) {
        boolean serverTypeAlternate = Util.getBoolPreferences(context, Util.PREFS_SERVER_TYPE_ALTERNATE);
        if (!serverTypeAlternate) {
            // LIVE PRIMARY

            return BuildConfig.Primary;

            // return "https://bamobileapi.tciexpress.in/Service.asmx";
            //return "http://10.10.1.6/bamobileapi.tciexpress.in/Service.asmx";

        } else {
            // LIVE SECONDARY
            return BuildConfig.Secondary;

            //return "https://bamobileapi2.tciexpress.in/Service.asmx";
           // return "http://10.10.1.6/bamobileapi2.tciexpress.in/Service.asmx";
        }
    }

    public static void saveBoolPreferences(Context context, String key, boolean value) {
        SharedPreferences faves = PreferenceManager.getDefaultSharedPreferences(context);

        SharedPreferences.Editor editor = faves.edit();
        editor.putBoolean(key, value);
        editor.commit();
    }

    public static boolean getBoolPreferences(Context context, String key) {
        SharedPreferences myPrefs = PreferenceManager.getDefaultSharedPreferences(context);
        boolean rtn = myPrefs.getBoolean(key, false);
        return rtn;
    }

    public static void saveIntPreferences(Context context, String key, Integer value) {
        SharedPreferences faves = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = faves.edit();
        editor.putInt(key, value);
        editor.commit();
    }


    public static void orientationForOreo(Activity activity) {
        //android O fix bug orientation
//        if (android.os.Build.VERSION.SDK_INT == Build.VERSION_CODES.O) {
//            activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
//        }
    }

    public static int getIntPreferences(Context context, String key, int defaultValue) {
        SharedPreferences myPrefs = PreferenceManager.getDefaultSharedPreferences(context);
        int rtn = myPrefs.getInt(key, defaultValue);
        return rtn;
    }

    public static void saveFloatPreferences(Context context, String key, float value) {
        SharedPreferences faves = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = faves.edit();
        editor.putFloat(key, value);
        editor.commit();
    }

    public static float getFloatPreferences(Context context, String key, float defaultValue) {
        SharedPreferences myPrefs = PreferenceManager.getDefaultSharedPreferences(context);
        float rtn = myPrefs.getFloat(key, defaultValue);
        return rtn;
    }

    public static void saveStringPreferences(Context context, String key, String value) {
        SharedPreferences faves = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = faves.edit();
        editor.putString(key, value);
        editor.commit();
    }

    public static String getStringPreferences(Context context, String key, String defaultstr) {
        SharedPreferences myPrefs = PreferenceManager.getDefaultSharedPreferences(context);
        String rtn = myPrefs.getString(key, defaultstr);
        return rtn;
    }

    public static String imeiQ(Activity activity) {
        return Settings.Secure.getString(activity.getContentResolver(),Settings.Secure.ANDROID_ID);
    }


    public static String LiveUrl() {
        return "https://customerapp.tciexpress.in/service.asmx";          /// live
    }

    public static String outscanTestUrl() {
        return "https://tabletscan.tciexpress.in/Service.asmx";                        // LIVE
    }

    public static String stickerEnquiryUrl() {
        return "https://empapp.tciexpress.in/service.asmx";                         // LIVE
    }


    public static boolean isNetworkAvailable(Context ctx) {
        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting()
                && cm.getActiveNetworkInfo().isAvailable()
                && cm.getActiveNetworkInfo().isConnected()) {
            return true;
        } else {
            return false;
        }
    }

    public static AlertDialog showAlertMessage(Context context, String title, String message, int icon) {
        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
        alertDialog.setTitle(title);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setMessage(message);
        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        if (icon != 0) {
            alertDialog.setIcon(icon);
        }
        alertDialog.show();
        return alertDialog;
    }

    public static AlertDialog showAlertMessages(Context context, String title, String message) {
        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
        alertDialog.setTitle(title);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setMessage(message);
        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        alertDialog.show();
        return alertDialog;
    }

    public static AlertDialog showAlertMessageAndFinish(final Context context, String title, String message, int icon) {
        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
        alertDialog.setTitle(title);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setMessage(message);
        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                ((Activity) context).finish();
            }
        });
        if (icon != 0) {
            alertDialog.setIcon(icon);
        }
        alertDialog.show();
        return alertDialog;
    }

    public static void showAlertMsgAndKillProcess(final Context context, String title, String message, int icon) {
        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
        alertDialog.setTitle(title);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setMessage(message);
        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                android.os.Process.killProcess(android.os.Process.myPid());
            }
        });
        if (icon != 0) {
            alertDialog.setIcon(icon);
        }
        alertDialog.show();
    }

    public static void showAlertNoInternetConnection(Context context) {
        if (!Util.isNetworkAvailable(context)) {
            String title = context.getResources().getString(R.string.title_internet_connection);
            String msg = context.getResources().getString(R.string.check_internet_connection);
            Util.showAlertMessage(context, title, msg, R.drawable.wirelessntwrk);
        }
    }

    public static void showNoResponseFromServer(Context context) {
        String msg = context.getResources().getString(R.string.alert_msg_server_error);
        Util.showAlertMessage(context, "", msg, R.drawable.wirelessntwrk);
    }

    public static boolean validMobileNo(String phoneString) {


        if (phoneString.length() == 10 &&
                !phoneString.equalsIgnoreCase("9999999999") &&
                !phoneString.equalsIgnoreCase("8888888888") &&
                !phoneString.equalsIgnoreCase("7777777777") &&
                !phoneString.equalsIgnoreCase("6666666666")) {
            char start = phoneString.charAt(0);

            //Log.d("Cnee Number length", phoneString.length()+" "+start );
            if (start != '6' && start != '7' && start != '8' && start != '9') {
                return false;
            } else {
                return true;
            }
        } else {
            return false;
        }

    }

    public static AlertDialog showAlertAndSetDefaultEtxt(Context context, final EditText etxt, String title, String message, int icon) {
        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
        alertDialog.setTitle(title);
        alertDialog.setMessage(message);
        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                etxt.setText("");
                etxt.requestFocus();
            }
        });
        if (icon != 0) {
            alertDialog.setIcon(icon);
        }
        alertDialog.show();
        return alertDialog;
    }

    public static void setActionBar(Activity activity) {
        ActionBar actionBar = activity.getActionBar();
        if (actionBar != null) {
            actionBar.setIcon(R.drawable.tci_express_logo_main);
            actionBar.setDisplayShowTitleEnabled(false);
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setBackgroundDrawable(new ColorDrawable(activity.getResources().getColor(R.color.white)));
            actionBar.show();
        }
    }

    public static void setCustomNewActionBar(ActionBar actionBar) {
        if (actionBar != null) {
            actionBar.setIcon(R.drawable.tci_express_logo_main);

            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setDisplayShowTitleEnabled(false);
            actionBar.setBackgroundDrawable(new ColorDrawable(Color
                    .parseColor("#FFFFFF")));
            actionBar.show();
        }
    }

    public static void setCustomNewActionBar(androidx.appcompat.app.ActionBar actionBar) {
        if (actionBar != null) {
            actionBar.setIcon(R.drawable.tci_express_logo_main);

            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setDisplayShowTitleEnabled(false);
            actionBar.setBackgroundDrawable(new ColorDrawable(Color
                    .parseColor("#FFFFFF")));
            actionBar.show();
        }
    }

    public static boolean isServiceRunning(Class<?> serviceClass, Context context) {
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo serviceInfo : activityManager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceInfo.service.getClassName().equals(serviceClass.getName())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isGpsEnabled(Context context) {
        boolean isGpsOn = false;
        try {
            LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            isGpsOn = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return isGpsOn;
    }

    /*public static void gpsEnableHandler(Context context) {
        if (isGpsEnabled(context))
    }*/

    // Turn On Gps
    public static void alertToTurnOnGps(final Context context) {
        AlertDialog.Builder alert = new AlertDialog.Builder(context);
        String title = context.getString(R.string.alert_title_gps);
        String msg = context.getString(R.string.alert_msg_gps);
        alert.setMessage(msg);
        alert.setTitle(title);
        alert.setNeutralButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent myIntent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                context.startActivity(myIntent);
            }
        });
        alert.show();
    }

    public static void xiaomiSecurityBootPermission(final Context context) {
        if (!Util.getBoolPreferences(context, Util.PREFS_XIAOMI_ALERT)) {
            Util.saveBoolPreferences(context, Util.PREFS_XIAOMI_ALERT, true);
            AlertDialog alert = new AlertDialog.Builder(context).create();
            alert.setCancelable(false);
            alert.setCanceledOnTouchOutside(false);
            String msg = "Please make sure TCI Express permission is ON.To check press OK";
            alert.setMessage(msg);
            alert.setButton(DialogInterface.BUTTON_NEUTRAL, "OK", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    //this will open auto start screen where user can enable permission for your app
                    Intent intent = new Intent();
                    intent.setComponent(new ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"));
                    context.startActivity(intent);
                }
            });
            alert.show();
        }
    }

    public static boolean isAppIsForeground(Context context) {
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> appProcesses = activityManager.getRunningAppProcesses();
        if (appProcesses == null) {
            return false;
        }
        final String packageName = context.getPackageName();
        for (ActivityManager.RunningAppProcessInfo appProcess : appProcesses) {
            if (appProcess.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND && appProcess.processName.equals(packageName)) {
                return true;
            }
        }
        return false;
    }

    public static String getUserAddress(Context context, double lat, double lon) {
        List<Address> addressList;

        //double lat = intent.getDoubleExtra(UserLocationService.LATITUDE, 0.0);
        //double lon = intent.getDoubleExtra(UserLocationService.LONGITUDE, 0.0);
        //Log.d(TAG, "getUserAddress: ============> " + lat + ", " + lon);

        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        try {
            addressList = geocoder.getFromLocation(lat, lon, 1);
            if (addressList != null) {
                if (!addressList.isEmpty()) {
                    final String address = addressList.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
                    final String city = addressList.get(0).getLocality();
                    final String state = addressList.get(0).getAdminArea();
                    final String country = addressList.get(0).getCountryName();
                    final String postalCode = addressList.get(0).getPostalCode();

                    // Service to runOnUiThread
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            Toast.makeText(UserLocationService.this, address + "\n" + city + "\n" + state + "\n" + country + "\n" + postalCode, Toast.LENGTH_SHORT).show();
//                        }
//                    });

                    return (new StringBuilder().append(address).append(",").append(city).append(",").
                            append(state).append(",").append(country).append(",").append(postalCode)).toString();

                    //Toast.makeText(this, address + "\n" + city + "\n" + state + "\n" + country + "\n" + postalCode, Toast.LENGTH_SHORT).show();
                } else {
                    Log.d(TAG, "getUserAddress: ======> Cant get Address! ");
                    //Toast.makeText(this, "Cant get Address", Toast.LENGTH_SHORT).show();
                }
            } else {
                Log.d(TAG, "getUserAddress: ======> Cant get Address! ");
                //Toast.makeText(this, "Cant get Address! ", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Log.e(TAG, "getUserAddress: =========> ", e);
            //Toast.makeText(this, "Error getting location address!", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
        return null;
    }

    public static void resetActivity(Activity activity) {
        Intent intent = activity.getIntent();
        activity.finish();
        activity.startActivity(intent);
    }

    public static ProgressDialog showProgressDialog(Context context) {
        ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.setMessage("Loading. Please wait...");
        pDialog.setIndeterminate(false);
        pDialog.setCancelable(false);
        pDialog.show();
        return pDialog;
    }

    public static ProgressDialog showProgressDialog(Context context, String msg) {
        ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.setMessage(msg);
        pDialog.setIndeterminate(false);
        pDialog.setCancelable(false);
        pDialog.show();
        return pDialog;
    }

    public static ProgressDialog showProgressDialog(Context context, ProgressDialog pDialog) {
        if (pDialog == null) {
            pDialog = new ProgressDialog(context);
            pDialog.setMessage("Loading. Please wait...");
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
        }
        pDialog.show();
        return pDialog;
    }

    public static void dismissProgressDialog(ProgressDialog pDialog) {
        if (pDialog != null && pDialog.isShowing()) {
            pDialog.dismiss();
        }
    }

    public static boolean isDocketNoValid(String docketNo) {
        int len = docketNo.length();
        if ((len >= 9 && len <= 12)) {
            String rawDocket = docketNo.substring(0, len - 1);
            String lastDwbDigit = docketNo.substring(len - 1, len);
            long lastDigit = Long.parseLong(lastDwbDigit);
            long beforeMod = Long.parseLong(rawDocket);
            long mod7 = beforeMod % 7;
            if (lastDigit == mod7)
                return true;
        }
        return false;
    }

    public static JSONArray createJsonArrayFromList(String key, ArrayList<String> docketList) {
        int len = docketList.size();
        JSONArray docketArr = new JSONArray();
        for (int i = 0; i < len; i++) {
            JSONObject docketNo = new JSONObject();
            try {
                docketNo.put(key, docketList.get(i));
                docketArr.put(docketNo);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return docketArr;
    }

    public static JSONArray createJsonArrayFromList(String[] keys, ArrayList<LinkedHashMap<String, String>> values) {
        /**
         *   Note:: Keys name in String[] array, and keys name in LinkedHashmap should be same
         */
        int valuesLen = values.size();
        int keysLen = keys.length;
        JSONArray jArray = new JSONArray();
        JSONObject jObj = null;
        for (int i = 0; i < valuesLen; i++) {
            LinkedHashMap<String, String> detailsMap = values.get(i);
            jObj = new JSONObject();
            for (int j = 0; j < keysLen; j++) {
                String key = keys[j];
                String value = detailsMap.get(key);
                try {
                    jObj.put(key, value);
                } catch (JSONException e) {
                    e.printStackTrace();
                    return null;
                }
            }
            jArray.put(jObj);
        }
        //Log.d(TAG, "createJsonArrayFromList: " + jArray.toString());
        return jArray;
    }

    public static void forceShowKeyboard(Context context, EditText yourEditText) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(yourEditText, InputMethodManager.SHOW_IMPLICIT);
    }

    /************************************   Date  ***************************/

/*    public static String getformatteDateOnly(String date) {
        String time = "";
        SimpleDateFormat originalDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            Date originalDt = originalDate.parse(date);
            SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.US);
            time = timeFormat.format(originalDt);
        } catch (ParseException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return time;
    }*/
    public static String getSQLformattedTimeOnly(String date) {
        String time = "";
        SimpleDateFormat originalDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            Date originalDt = originalDate.parse(date);
            SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.US);
            time = timeFormat.format(originalDt);
        } catch (ParseException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return time;
    }

    public static String getSQLformattedDateOnly(String date) { //yyyy-MM-dd HH:mm:ss
        String time = "";
        SimpleDateFormat originalDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            Date originalDt = originalDate.parse(date);
            SimpleDateFormat timeFormat = new SimpleDateFormat("dd-MMM-yyyy", Locale.US);
            time = timeFormat.format(originalDt);
        } catch (ParseException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return time;
    }

    // -- Yesterday date - START --  //
    private static Date yesterday() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -1);
        return cal.getTime();
    }

    public static String yesterdayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.US);
        return sdf.format(yesterday());
    }

    // -- yesterday date - END -- //

    public static String mapsCurrentDate() {
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.US);
        return sdf.format(cal.getTime());
//        cal.getTime()
    }

    public static String currentDate() {
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        return sdf.format(cal.getTime());
//        cal.getTime()
    }
    public static String currentDate_format() {
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
        return sdf.format(cal.getTime());
//        cal.getTime()
    }

    public static String currentTime() {
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm a", Locale.US);
        return sdf.format(cal.getTime());
    }

    public static String sqliteCurrentDate() {
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        return sdf.format(cal.getTime());
//        cal.getTime()
    }

    public static String changeAsCurrentDate(String date) {
        String resultDate = null;
        SimpleDateFormat originalFormat = new SimpleDateFormat("dd-MMM-yyyy", Locale.US);
        try {
            Date rawDate = originalFormat.parse(date);
//            String formattedDate = originalFormat.format(rawDate);
            SimpleDateFormat changedFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
            resultDate = changedFormat.format(rawDate);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return resultDate;
    }

    // For credit policy
    public static int compareCurrDateAndNewDate(String dateToCompareWith) {
        // CONDITIONS ==>
        // If curr date > dateToCompare = -1
        // If curr date < dateToCompare = +1
        // If curr date = dateToCompare = 0

        /***  dateToCompareWith format ~~ dd-MM-yyyy  *****/
        String currDate = Util.currentDate();
        String compareDate = changeAsCurrentDate(dateToCompareWith);
        String dateFormat = "dd/MM/yyyy";
        Date currDateObj = Util.convertDate(currDate, dateFormat);
        Date compareDateObj = Util.convertDate(compareDate, dateFormat);
        if (currDateObj.after(compareDateObj)) {
            return -1;
        } else if (currDateObj.before(compareDateObj)) {
            return 1;
        } else {
            return 0;
        }
    }

    public static Date convertDate(String dateString, String dateFormat) {
        Date date = null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(dateFormat, Locale.US);
            date = sdf.parse(dateString);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return date;
    }

    /**
     * Retuned Date format is dd-MMM-yyyy
     */
    public static String getFormattedDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.US);
        return sdf.format(date);
    }

    public static String dateFormatDb(String webserviceDate) throws ParseException {
        //String webserviceDate = "18-DEC-2019:11:15:18";
        SimpleDateFormat sdf = null;
        Date date = null;
        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy:HH:mm:ss", Locale.US);
        try {
            date = df.parse(webserviceDate);
            sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            //Log.d(TAG, "dateFormatWebservice: >>> " + sdf.format(date));
        } catch (ParseException e) {
            Log.e(TAG, "dateFormatWebservice: ===> ", e);
            e.printStackTrace();
            throw e;
//            return null;
        }
        return sdf.format(date);
    }

    public static String dateFormatWebservice(String dbDate) {
        //String dbDate = "2017-06-24 11:42:39";
        SimpleDateFormat sdf = null;
        Date date = null;
        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy:HH:mm:ss", Locale.US);
        try {
            date = df.parse(dbDate);
            sdf = new SimpleDateFormat("dd-MMM-yyyy:HH:mm:ss", Locale.US);
           // Log.d(TAG, "onCreate: >>> " + sdf.format(date));
        } catch (ParseException e) {
            Log.e(TAG, "dateFormatWebservice: ===> ", e);
            e.printStackTrace();
            return null;
        }
        return sdf.format(date);
    }

    public static Date currentDateObj() {
        return Calendar.getInstance().getTime();
    }

    /*************************************  Date   **************************/

//    public static JSONArray createJsonArrayFromList(ArrayList<String> keys, ArrayList<LinkedHashMap<String, String>> values) {
//        int len = docketList.size();
//        JSONArray docketArr = new JSONArray();
//        for (int i = 0; i < len; i++) {
//            JSONObject docketNo = new JSONObject();
//            try {
//                docketNo.put(key, docketList.get(i));
//                docketArr.put(docketNo);
//            } catch (JSONException e) {
//                e.printStackTrace();
//            }
//        }
//        return docketArr;
//    }

//    public static boolean isDocketNoValid(String docketNo) {
//        int len = docketNo.length();
//        if ((len >= 9 && len <= 12)) {
//            return true;
//        }
//        return false;
//    }

    public static void backButtonHandler(Context context) {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(context);
        // Setting Dialog Title
        alertDialog.setTitle("Back!");
        // Setting Dialog Message
        alertDialog.setMessage("Do You Want To Go Back ?");
        // Setting Icon to Dialog
        alertDialog.setIcon(R.drawable.invalid);
        // Setting Positive "Yes" Button
        alertDialog.setPositiveButton("YES", (dialog, which) -> {
            File file = new File(Util.getStringPreferences(context, "url", ""));
            if (file != null) {
                file.delete();
            }
            ((Activity) context).finish();
        });
        // Setting Negative "NO" Button
        alertDialog.setNegativeButton("NO", (dialog, which) -> {
            // Write your code here to invoke NO event
            dialog.cancel();
        });
        // Showing Alert Message
        alertDialog.show();
    }

    public static void showToast(String msg) {
        Toast.makeText(App.getContext(), msg, Toast.LENGTH_SHORT).show();
    }

    public static void customToastView(Context context, String msg){
        Toast toast = Toast.makeText(context, msg, Toast.LENGTH_LONG);
        View toastView = toast.getView();
        TextView toastMessage = (TextView) toastView.findViewById(android.R.id.message);
        toastMessage.setTextSize(18);
        toastMessage.setTextColor(Color.WHITE);
        toastMessage.setGravity(Gravity.CENTER);
        toastMessage.setCompoundDrawablePadding(16);
        toastView.setBackgroundColor(Color.BLACK);
        toast.show();
    }

    public static boolean checkLoginSession(Context context) {
        String currDate = Util.currentDate();
        String savedDate = Util.getStringPreferences(context, Util.PREFS_SESSION_DATE, "");
        if(currDate.equals(savedDate)){
            return false;
        }else {
            Util.saveStringPreferences(context, Util.PREFS_SESSION_DATE, "");
            Intent intent = new Intent(context, BA_Login.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra("baname", Util.getStringPreferences(context, Util.PREFS_SESSION_USER_DETAILS_MIUI, ""));
            context.startActivity(intent);
            return true;
        }
    }

    public static int CalculationByDistance(double StartLat, double StartLong ,double EndLat, double EndLong) {

        int meterInDec;

            int Radius = 6371000;// radius of earth in meter
            //int Radius = Integer.parseInt(" 3958.75");// radius of earth in meter
            double lat1 = StartLat;
            double lat2 = EndLat;
            double lon1 = StartLong;
            double lon2 = EndLong;
            double dLat = Math.toRadians(lat2 - lat1);
            double dLon = Math.toRadians(lon2 - lon1);
            double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                    + Math.cos(Math.toRadians(lat1))
                    * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2)
                    * Math.sin(dLon / 2);
            double c = 2 * Math.asin(Math.sqrt(a));
            double valueResult = Radius * c;
            //  double km = valueResult / 1;
            DecimalFormat newFormat = new DecimalFormat("####");
            //int kmInDec = Integer.valueOf(newFormat.format(km));
            double meter = valueResult % 1000;
            //double meter1 = kmInDec * 1000;
            meterInDec = Integer.valueOf(newFormat.format(meter));


        return meterInDec;
    }


    public static double calculateDistance(double startLat, double startLong, double endLat, double endLong) {
        double radius = 6371000; // Earth's radius in meters
        double lat1 = Math.toRadians(startLat);
        double lat2 = Math.toRadians(endLat);
        double lon1 = Math.toRadians(startLong);
        double lon2 = Math.toRadians(endLong);

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.asin(Math.sqrt(a));

        double distance = radius * c;
        double distanceInKilometers = distance / 1000;
        return distanceInKilometers;
    }

    public static double calculateDistan(double startLat, double startLong, double endLat, double endLong) {
        double radius = 6371000; // Earth's radius in meters
        double lat1 = Math.toRadians(startLat);
        double lat2 = Math.toRadians(endLat);
        double lon1 = Math.toRadians(startLong);
        double lon2 = Math.toRadians(endLong);

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.asin(Math.sqrt(a));

        double distance = radius * c;
        return distance; // Returning distance in meters
    }



    public static String GetDaysBetweenTowDate(String CurrentDate, String FinalDate) {
        String dayDifference = null;
        try {
            Date date1;
            Date date2;
            SimpleDateFormat dates = new SimpleDateFormat("dd-MM-yyyy");
            date1 = dates.parse(CurrentDate);
            date2 = dates.parse(FinalDate);
            long difference = Math.abs(date1.getTime() - date2.getTime());
            long differenceDates = difference / (24 * 60 * 60 * 1000);
            dayDifference = Long.toString(differenceDates);
        } catch (Exception exception) {
            Log.d("DateException=>",exception.getMessage());
            dayDifference ="5";
        }

        return dayDifference;
    }





}
