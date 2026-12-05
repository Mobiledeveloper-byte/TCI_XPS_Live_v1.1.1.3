package com.tciexp.ba.tcixps.delevery;

//import com.crashlytics.android.Crashlytics;


import java.io.File;
import java.util.ArrayList;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.Util;

import com.tciexp.ba.R;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.KeyEvent;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;


public class MainActivity extends Activity {
    private final String TAG = "MainActivity";
    private int count = 0, countAlternate = 0;
    private static final int REQUEST_PHONE_STATE = 0;

    Button signin, signup;
    String data1, data2, data3;
    String message_appr;
    String GetData = "SELECT IMEI_NO ,SIM_NO, BA_PASSWORD From CM_CUST";
    String Cust_Name = "SELECT DISTINCT CUST_NAME  FROM CM_CUST WHERE PAN_NO='AAACL2937J'";
    String pan = "SELECT * FROM CM_CUST WHERE  CUST_TYPE='B'  AND PAN_NO='ARCPP5247M' AND  BRANCH_BRANCH_CODE='XAAR' AND STATUS='VL'";
    EditText OTP;
    Context context;
    SoapObject responseBodyRaw, responseBody, table, tableRow;
    String t2, t4;
    String appr;
    public static boolean stopApp = false;
    public static boolean stopApp1 = false;
    String imeiname, password, name, panno, otp;
    public static String t3;
    public static String t1;
    ArrayAdapter<String> arrayAdapter;
    public String simId, tnumber, Imei;
    String BA_Login_main;
    public ArrayList<String> simplifiedList = new ArrayList<String>();
    //   String StringUrl="http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";//live url
    String StringUrl = "";//test url
    public static boolean deleteUserData = false;

    //String StringUrl="http://210.210.3.65/Android_Mobile_Application_Testing_Live/Service.asmx";
    @SuppressLint("NewApi")
    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash_screen_main);
        //Fabric.with(this, new Crashlytics());
        context = this;
        //int aa = 000/1000;
        //Log.d(TAG, "onCreate: ======> " +aa);
//        String[] arr = {"This", "is", "it"};
//        arr[0].contains()

        DBHandler_Delivery db = new DBHandler_Delivery(this);
        //Log.d(TAG, "onCreate: ======> " + db.getOutscanStickers().toString());

       /* String CREATE_TABLE = "CREATE TABLE " + DBHandler_Delivery.TABLE_NAME + "(" + DBHandler_Delivery.KEY_ID + " INTEGER PRIMARY KEY," +
                DBHandler_Delivery.KEY_FIRST_DC + " TEXT," + DBHandler_Delivery.KEY_LAST_DWB + " TEXT," + DBHandler_Delivery.MR_NO + " TEXT," + DBHandler_Delivery.MR_DT + " TEXT," +
                DBHandler_Delivery.MR_AMOUNT + " TEXT," + DBHandler_Delivery.COMM_AMT + " TEXT," + DBHandler_Delivery.DWB_BOOKING_BASIS + " TEXT," +
                DBHandler_Delivery.ACTUAL_WEIGHT + " TEXT," + DBHandler_Delivery.CHARGED_WEIGHT + " TEXT," + DBHandler_Delivery.TOT_PKGS + " TEXT," +
                DBHandler_Delivery.TOT_FREIGHT + " TEXT," + DBHandler_Delivery.COD_YN + " TEXT," + DBHandler_Delivery.COD_AMT + " TEXT," + DBHandler_Delivery.Decode_Code + "TEXT," +
                DBHandler_Delivery.CUST_CODE + " TEXT," + DBHandler_Delivery.CUST_MOBILE + " TEXT," + DBHandler_Delivery.OUTSCAN_SYNC_TOT_PKTS + " TEXT" + ")";
*/


        StringUrl = Util.TestURL(this);

        if (isNetworkAvailable(this)) {
            ActionBar actionBar = getActionBar();
            actionBar.setIcon(R.drawable.tci_express_logo_main);
            actionBar.show();
            actionBar.setDisplayShowTitleEnabled(false);
            actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
        } else {
            Log.d(TAG, "onCreate: =======> NO CONNECTION");
            String title = getResources().getString(R.string.title_internet_connection);
            String msg = getResources().getString(R.string.check_internet_connection);
            Util.showAlertMsgAndKillProcess(this, title, msg, R.drawable.wirelessntwrk);
        }


        ///////////////  deleteCache ///////////////
        if (!deleteUserData) {
            //deleteCache(this);
        }


        /**
         *  Temporary added below lines...
         */
//        ArrayList<HashMap<String, String>> allLocList = GpsSyncOperations.retrieveAllLocations(this);
//        Log.d(TAG, "onCreate: LOC ====> "+ allLocList.toString());

        askRuntimePermissions();
    }


    @Override
    protected void onResume() {
        super.onResume();

        // do not ask runtime permissions in onResume()
//        askRuntimePermissions();
    }

    /**************************   Permission START  *************************************/

    protected void askRuntimePermissions() {
        String[] PERMISSION = {Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE};
//        String[] PERMISSION = {Manifest.permission.READ_PHONE_STATE,
//                Manifest.permission.WRITE_EXTERNAL_STORAGE,
//                Manifest.permission.READ_EXTERNAL_STORAGE};
        if (!hasPermissions(this, PERMISSION)) {
            // Ask for dangerous permissions
            ActivityCompat.requestPermissions(this, PERMISSION, REQUEST_PHONE_STATE);
        } else {
            userHavePermission();
        }
    }

    public boolean hasPermissions(Context context, String... permissions) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && context != null && permissions != null) {
            for (String permission : permissions) {
                if (ActivityCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }
        }
        return true;
    }


    @SuppressLint("HardwareIds")
    protected void userHavePermission() {

        /*TelephonyManager manager= (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        try {
            Class<?> telephonyClass = Class.forName(manager.getClass().getName());
            Class<?>[] parameter = new Class[1];
            parameter[0] = int.class;
            Method getFirstMethod = telephonyClass.getMethod("getDeviceId", parameter);
            Log.d("SimData", getFirstMethod.toString());
            Object[] obParameter = new Object[1];
            obParameter[0] = 0;
            String first = (String) getFirstMethod.invoke(manager, obParameter);
            Log.d("IMEI ", "first :" + first);
            obParameter[0] = 1;
            String second = (String) getFirstMethod.invoke(manager, obParameter);
            Log.d("IMEI ", "Second :" + second);
        } catch (Exception e) {
            e.printStackTrace();
        }*/

        TelephonyManager tManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            Imei = Util.imeiQ(this);
            simId = Util.imeiQ(this);
        } else {
            simId = tManager.getSimSerialNumber();
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_NUMBERS) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }
            tnumber = tManager.getLine1Number();
            Imei = tManager.getDeviceId();
        }




        Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ANDROID_ID);

        // HARDCODED TELEPHONY
//        simId = Util.HARDCODE_SIM;
//        tnumber = Util.HARDCODE_TNUM;
//        Imei = Util.HARDCODE_IMEI;

        if (isNetworkAvailable(context)) {
            //Log.d(TAG, "onCreate: ======> " + "SIM_ID: " + simId + "\n PHONE NO: " + tnumber + "\n Imei: " + Imei);
            AsyncTaskBranch runner = new AsyncTaskBranch(context);
            runner.execute();
        } else {
            //Log.d(TAG, "onCreate: =======> FAKE MSG");
            String title = getResources().getString(R.string.title_internet_connection);
            String msg = getResources().getString(R.string.check_internet_connection);
            Util.showAlertMsgAndKillProcess(this, title, msg, R.drawable.wirelessntwrk);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode) {
            case REQUEST_PHONE_STATE:
                if (grantResults.length > 0 &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // User gave permission
                    userHavePermission();
                } else {
                    // User denied the permission...Educate user that permission is necessary
                    Toast.makeText(MainActivity.this, "Please provide required permissions for registeration", Toast.LENGTH_LONG);
                    //askRuntimePermissions();
                    Intent settingsIntent = new Intent();
                    settingsIntent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    settingsIntent.setData(uri);
                    startActivity(settingsIntent);
                }
        }
    }

    /*****************************  Permission END  *************************************/

    public boolean isNetworkAvailable(Context ctx) {
        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting() && cm.getActiveNetworkInfo().isAvailable() && cm.getActiveNetworkInfo().isConnected()) {
            return true;
        } else {
            return false;
        }
    }

    public void showAlertDialog() {
        AlertDialog alertDialog = new AlertDialog.Builder(MainActivity.this).create();
        alertDialog.setTitle("Network Problem");
        alertDialog.setMessage("No Internet Connection Found ! Please Check Internet Connection");
        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                android.os.Process.killProcess(android.os.Process.myPid());
            }
        });
        alertDialog.setIcon(R.drawable.wirelessntwrk);
        alertDialog.show();
    }

//	public boolean onCreateOptionsMenu(Menu menu) 
//	{
//		// TODO Auto-generated method stub
//	//	MenuInflater inflater = getSupportMenuInflater();
//		menu.add(R.string.hello_world).setShowAsAction(1);
//		
//	    return true;
//	}

    public class AsyncTaskBranch extends AsyncTask<String, String, ArrayList<String>> {
        //String URL_Approval = "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        //  String URL_Approval="http://124.7.209.84/BA_WebService/service.asmx";//test
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_APPROVAL_VERIFY_VNDR;
        //-----rahul

        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;

        public AsyncTaskBranch(Context context) {
            this.context = context;
            StringUrl = Util.TestURL(context);
            //Log.i(TAG, "onCreate: =============> " + StringUrl);
        }

        //
        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            //dialog.show();
            //simplifiedList=new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            publishProgress("XPS Start"); // Calls onProgressUpdate()

            try {
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;

                PropertyInfo pi = new PropertyInfo();
                pi.setName("imei_no");
                // 	Imei="359843050249655";
                pi.setValue(Imei);
//                pi.setValue(MapsUtils.HARDCODE_IMEI);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("sim_no");
                //		simId="89911100181025332007";
                pi.setValue(simId);
//                pi.setValue("11111111111111111111");     // HARDCODED
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("version");
                pi.setValue(Util.APP_VERSION);
                pi.setType(String.class);
                request.addProperty(pi);

                envelop.dotNet = true;

                Log.d(TAG, "parameter " + request.toString());
               /* runOnUiThread(new Runnable() {
                    public void run() {
                        Toast.makeText(context,"Request: "+request.toString(),Toast.LENGTH_LONG).show();
                    }
                });*/

                // Prepare Request
                envelop.setOutputSoapObject(request);

                //HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl, 600000);
                httpTransport.debug = true;
                try {
                    // Send Request
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    // Get Response
                    SoapObject result = (SoapObject) envelop.bodyIn;
                    //Log.d("MainTable", ": " + result.getProperty(0));
                    message_appr = result.getProperty(0).toString();
                    Log.d(TAG, "doInBackground: ===> " + message_appr);

                } catch (Exception e) {
                    Log.d(TAG, "doInBackground: " + "1");
                    //showAlertDialog();
                    e.getMessage();
                    e.printStackTrace();
                }
            } catch (Exception e) {
                Log.d(TAG, "doInBackground: " + "2");
                //showAlertDialog();
                e.getMessage();
                e.printStackTrace();
            }
            return values;
        }

        @SuppressLint("DefaultLocale")
        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);

            if (dialog != null && dialog.isShowing())
                dialog.dismiss();
            try {
                if (message_appr != null) {
                    // String valid="PENDING";
                    String valid = message_appr.toString();
                    String URL_COMP = valid.toString().trim();
                    Log.d(TAG, "doInBackground: ===> " + valid);


                   /* runOnUiThread(new Runnable() {
                        public void run() {
                            Toast.makeText(context,"Response: "+valid,Toast.LENGTH_LONG).show();
                        }
                    });*/

                    if (URL_COMP.toString().contains(".apk")) {
                        Log.d("Entered", "link" + URL_COMP);
                        Intent i = new Intent(MainActivity.this, Download_APK.class);
                        i.putExtra("URL_APK", valid.toString());
                        startActivity(i);
                    } else {
                        if (valid.equalsIgnoreCase("NEWUSER")) {
                            Intent i = new Intent(MainActivity.this, UserRegistration_Page.class);
                            startActivity(i);
                        } else if (valid.equalsIgnoreCase("OTP_NOT_VERIFY")) {
                            Intent i = new Intent(MainActivity.this, Verify_OTP.class);
                            i.putExtra("userType",Util.getStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, ""));
                            startActivity(i);
                        } else if (valid.equalsIgnoreCase("PENDING")) {
                            Intent i = new Intent(MainActivity.this, Custome_Message.class);
                            i.putExtra("message", "Your Registration is Pending for Aprroval by Regional Office! Please contact it.");
                            startActivity(i);
                        } else if (valid.equalsIgnoreCase("REJECT")) {
                            Intent i = new Intent(MainActivity.this, Custome_Message.class);
                            i.putExtra("message", "Your Request is Rejected by Regional Office! Please contact it.");
                            startActivity(i);
                        } else if (valid.equalsIgnoreCase("INVALID")) {
                            Intent i = new Intent(MainActivity.this, Custome_Message.class);
                            i.putExtra("message", "Your Request is considered Invalid by Regional Office! Please contact it.");
                            startActivity(i);
                        } else {
                            Util.saveStringPreferences(context, "validdata", valid.toString());
                            Intent i = new Intent(MainActivity.this, BA_Login.class);
                            i.putExtra("baname", valid.toString());
                            startActivity(i);
                        }
                    }

                    // Finish Activity (Splash)
                    finish();
                } else {
                    //  Sometimes on launching app gives exception.
                    //  Counting++ upto 2 to give app 2nd chance to run
                    count++;
                    Log.d(TAG, "onPostExecute: " + "3");
                    if (count < 2) {
                        // Server Type
                        Util.saveBoolPreferences(MainActivity.this, Util.PREFS_SERVER_TYPE_ALTERNATE, false);

                        userHavePermission();
                    } else {
//                        String title = getResources().getString(R.string.alert_msg_server_error);
//                        Util.showAlertMsgAndKillProcess(context, "", title, 0);

                        // For Alternate Server Access
                        Util.saveBoolPreferences(MainActivity.this, Util.PREFS_SERVER_TYPE_ALTERNATE, true);
                        countAlternate++;
                        if (countAlternate == 1) {
                            userHavePermission();
                            return;
                        }
                        if (countAlternate < 3) {
                            userHavePermission();
                        } else {
                            String msg = "No response from primary or secondary server";
                            Util.showAlertMessageAndFinish(MainActivity.this, "", msg, 0);
                        }
                    }
                }
            } catch (Exception ex) {
                Log.d(TAG, "onPostExecute: " + "4");

                ex.printStackTrace();
                ex.getMessage();
            }
        }
    }




    public static void deleteCache(Context context) {
        try {
            File dir = context.getCacheDir();
            File appDir = new File(dir.getParent());
            if (appDir.exists()) {
                String[] children = appDir.list();
                for (String s : children) {
                    if (!s.equals("lib")) {
                        deleteDir(new File(appDir, s));
                        deleteUserData = true;
                        Log.i("TAG", "**************** File /data/data/APP_PACKAGE/" + s + " DELETED *******************");
                    }
                }
            }

        } catch (Exception e) {
            e.getMessage();
        }
    }

    public static boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            for (int i = 0; i < children.length; i++) {
                boolean success = deleteDir(new File(dir, children[i]));
                if (!success) {
                    return false;
                }
            }
            return dir.delete();
        } else if (dir != null && dir.isFile()) {
            return dir.delete();
        } else {
            return false;
        }
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            onBackPressed();
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    @Override
    public void onBackPressed() {
        //android.os.Process.killProcess(android.os.Process.myPid());
        super.onBackPressed();
    }
}
