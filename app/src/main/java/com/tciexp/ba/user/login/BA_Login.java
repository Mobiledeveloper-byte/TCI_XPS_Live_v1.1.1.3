package com.tciexp.ba.user.login;

import java.nio.channels.AsynchronousCloseException;
import java.util.ArrayList;

import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.tciexp.ba.activity.BaChangePasswordActivity;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.gps.GpsOnReceiver;
import com.tciexp.ba.gps.StartAlarmReceiver;
import com.tciexp.ba.gps.UserLocationService;
import com.tciexp.ba.tcixps.delevery.MainMenu_VBA;
import com.tciexp.ba.user.ba.day_activity.UserEndPreviousDayActivity;
import com.tciexp.ba.user.employee.Staff_Main_Menu;
import com.tciexp.ba.util.Util;

import com.tciexp.ba.R;

import android.Manifest;
import android.app.PendingIntent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;

import android.provider.Settings;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import android.text.method.PasswordTransformationMethod;
import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import static com.tciexp.ba.tcixps.delevery.MainMenu_VBA.dialogPopupAlert;
import static com.tciexp.ba.util.Util.PREFS_SESSION_BA_CODE_PICKUP;


public class BA_Login extends Activity {
    private final String TAG = "BA_Login";
    private final String RECEIVER_IS_GPS_ON = "isGpsOn";
    public static AlertDialog alert = null;
    private GpsOnReceiver gpsOnReceiver = null;
    public final int REQUEST_PERMISSION_BA = 1;
    private final int REQUEST_PERMISSION_EMPLOYEE = 2;

    private LocationRequest locationRequest;
    public static final int REQUEST_CHECK_SETTING = 502;
    private static final int LOCATION_REQUEST_CODE = 100;
    private LocationManager locationManager;

    private String rah1 = "", BA_CODE = "", ba_br = "", rah_name = "", usertype = "", baCodePickup = "", brnCodePickup = "";
    public String simId, tnumber, Imei;
    Button submit, cancel;
    String BA_Login;
    EditText name, branchname_ver, pass, yourName;
    private TextView tvBaAssistant, showImeiSimNo;
    Context context;
    String line1_name, mobileNo, Distance_Dc;
    String message_appr, andVersion;
    public static String ba_name, ba_pass, ba_imei;
    String user_name1, user_type1, userBranch, yName, mappedBaName;

    public static String[] PERMISSION_BA = {Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.CAMERA,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
            //Manifest.permission.READ_SMS
    };

    SoapObject responseBodyRaw, responseBody, table, tableRow;
    public ArrayList<String> simplifiedList = new ArrayList<String>();
    public static final String PREFS_PRIVATE = "PREFS_PRIVATE";
    public static final String PREFS_WORLD_READ = "PREFS_WORLD_READABLE";
    public static final String PREFS_WORLD_WRITE = "PREFS_WORLD_WRITABLE";
    public static final String PREFS_WORLD_READ_WRITE = "PREFS_WORLD_READABLE_WRITABLE";
    public static final String KEY_PRIVATE = "KEY_PRIVATE";
    public static final String KEY_WORLD_READ = "KEY_WORLD_READ";
    public static final String KEY_WORLD_WRITE = "KEY_WORLD_WRITE", PICK_UP_BRANCH = "PICK_UP_BRANCH";
    public static final String KEY_WORLD_READ_WRITE = "KEY_WORLD_READ_WRITE";
    public static String MY_PREFS_NAME = "TCI_PREF";
    String branchName, password, nameba;
    SharedPreferences customSharedPreference;
//    private static final String SAMPLE_DB_NAME = "TrekBook";
//	private static final String SAMPLE_TABLE_NAME = "Info";   PAN NO -CZQPS2553D

    //LoginDataBaseAdapter loginDataBaseAdapter;
    //   String StringUrl="http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";//live url
    String StringUrl = "";//test url
    public static final int REQUEST_PENDING_LOCATION = 0;
    public static int alfa = 1;

    ///////////////////////////////////////////
    private RadioButton primarySrvr, alternateSrvr;
    private RadioGroup serverType;
    private CheckBox cb;


    //    String StringUrl="http://210.210.3.65/Android_Mobile_Application_Testing_Live/Service.asmx";
    @SuppressLint("NewApi")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ba_login_page);
        //...
        StringUrl = Util.TestURL(this);

        context = this;


        findAllIds();
        // Intent Extras
        // MODREN PACKERS & MOVERS (RAJ KUMAR)|V|XGGB

        Intent intent = getIntent();
        andVersion = String.valueOf(Build.VERSION.SDK_INT);

        String userChoice = intent.getStringExtra("userLogoutChoice");
        if (userChoice != null) {
            if (dialogPopupAlert != null) {
                dialogPopupAlert.dismiss();
            }
            finish();
            return;
        }


        line1_name = intent.getExtras().getString("baname");

        Log.i(TAG, "onCreate: =====> " + line1_name);

        // For mi.ui.
        Util.saveStringPreferences(context, Util.PREFS_SESSION_USER_DETAILS_MIUI, line1_name);

        // Session maintainance for -- Direct login
        if (sessionDirectLogin()) {
            return;
        }/* else {
            line1_name = MapsUtils.getStringPreferences(context, MapsUtils.PREFS_SESSION_BA_NAME, "");
        }*/
        //-----   end -----

        alert = new AlertDialog.Builder(context).create();
        ///////////////////////
        //Log.d(TAG, "onCreate: ======> " + DBHandler_Delivery.CREATE_TABLE_USER_LOCATION);

        customSharedPreference = getSharedPreferences(MY_PREFS_NAME, MODE_PRIVATE);

        if (line1_name == null || line1_name.contains("Oracle.DataAccess.Client.OracleException")) {
            String title = getResources().getString(R.string.alert_msg_server_error);
            Util.showAlertMsgAndKillProcess(BA_Login.this, "", title, 0);
        } else {
            String name_user[] = line1_name.split("\\|");
            if (name_user.length < 4) {
                String serverMaintainance = getResources().getString(R.string.toast_server_maintainance_timing);
                Toast.makeText(context, serverMaintainance, Toast.LENGTH_LONG).show();
            } else {
//            user_name1 = "OFFL";
//            user_type1 = "B";
                user_name1 = name_user[0];
                Log.d(TAG, "mappedBaName1: ======> " + user_name1);

                user_type1 = name_user[1];
                userBranch = name_user[2];
                yName = name_user[3];
                if (user_type1.equals("B") && name_user.length > 4) {
                    mappedBaName = name_user[4];
                    Log.d(TAG, "mappedBaName: ======> " + name_user[4]);
                }

                if (mappedBaName != null && user_type1.equals("B")) {
                    Util.saveStringPreferences(this, Util.PREFS_SESSION_BA_NAME_PICKUP, mappedBaName);
                }

                ActionBar actionBar = getActionBar();
                actionBar.setIcon(R.drawable.tci_express_logo_main);
                actionBar.show();
                actionBar.setDisplayShowTitleEnabled(false);
                getActionBar().setDisplayHomeAsUpEnabled(true);
                actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));

                TelephonyManager tManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
                    Imei = Util.imeiQ(this);
                    simId = Util.imeiQ(this);
                }
//                dev
                else {
                    simId = tManager.getSimSerialNumber();
                    tnumber = tManager.getLine1Number();
                    Imei = tManager.getDeviceId();
                }
                Log.i("TAG", "MODEL: " + Build.MODEL);
                Log.i("TAG", "brand: " + Build.BRAND);
                showImeiSimNo = (TextView) findViewById(R.id.showImeiSimNo);
                showImeiSimNo.setText(Imei.toUpperCase() + "/" + simId.toUpperCase());
                // HARDCODED TELEPHONY
//                simId = Util.HARDCODE_SIM;
//                tnumber = Util.HARDCODE_TNUM;
//                Imei = Util.HARDCODE_IMEI;

                // Save imei to persistant storage
                Util.saveStringPreferences(context, Util.PREFS_IMEI, Imei);
                Util.saveStringPreferences(context, Util.PREFS_SIMID, simId);
                name.setEnabled(false);
                branchname_ver.setFocusable(false);
                branchname_ver.setText(userBranch);

                // If userType = BA show yourName edittext; else hide
                if (user_type1.equals("B")) {
                    yourName.setVisibility(View.VISIBLE);
                    tvBaAssistant.setVisibility(View.VISIBLE);
                    if (yName.equals("NF")) {
                        yourName.setEnabled(true);
                    } else {
                        yourName.setEnabled(false);
                        yourName.setText(yName);
                    }
                } else {
                    yourName.setVisibility(View.GONE);
                    tvBaAssistant.setVisibility(View.GONE);
                }

                //user_name1=UtilImage.getStringPreferences(context, "rah_name", "");

                name.setText(user_name1.toString());

//		   SQLiteDatabase sampleDB =  this.openOrCreateDatabase(SAMPLE_DB_NAME, MODE_PRIVATE, null);
//			sampleDB.execSQL("CREATE TABLE IF NOT EXISTS " +
//	                SAMPLE_TABLE_NAME +
//	                " (LastName VARCHAR, FirstName VARCHAR," +
//	                " Rank VARCHAR);");
//	        sampleDB.execSQL("INSERT INTO " +
//	                SAMPLE_TABLE_NAME +
//	                " Values ('Kirk','James, T','Captain');");
//	        sampleDB.close();
//	        Toast.makeText(this, "DB Created!", Toast.LENGTH_LONG).show();

                cb.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        if (cb.isChecked()) {
                            pass.setTransformationMethod(null);

                        } else {
                            pass.setTransformationMethod(new PasswordTransformationMethod());
                        }
                    }
                });

                submit.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        nest();


                        if (alfa == 2) {
                            try {
                                branchName = branchname_ver.getText().toString();
                                password = pass.getText().toString();
                                //String userPass=pass.getText().toString();

                                Editor editor = customSharedPreference.edit();
                                editor.putString("new_branch_code", branchName);
                                editor.commit();
                                if (branchName.equals("") || branchname_ver.getText().toString().length() < 4) {
                                    branchname_ver.setError("Please Enter Correct Branch Code");
                                    branchname_ver.requestFocus();
                                    branchname_ver.setCursorVisible(true);
                                } else if (password.toString().equalsIgnoreCase("")) {
                                    pass.setError("Please Enter Correct Password");
                                    pass.requestFocus();
                                    pass.setCursorVisible(true);
                                } else if (yourName.getVisibility() == View.VISIBLE &&
                                        yourName.getText().toString().isEmpty()) {
                                    yourName.setError("Please Enter Your name");
                                    yourName.requestFocus();
                                    yourName.setCursorVisible(true);
                                } else {
                                    if (isNetworkAvailable(context)) {
                                        // Log.d(TAG, "doInBackground:=========> " + "Imei: " + Imei.toString() + "simId: " + simId + "user_name1: " + user_name1.toString()
                                        //        + "pass: " + pass.getText().toString() + "brnch:: " + branchname_ver.getText().toString() + "userType:: " + user_type1.toString());

                                        new AsyncTaskBranch(context).execute();
                                        registerAlarm();

                                        //{"MESSAGE":"OK","BA_CODE":"BA00119","BRANCH_CODE":"XGGN","NAME":"CHIRAG","USER_TYPE":"B","BA_CODE_PICKUP":"BA00119","BRANCH_CODE_PICKUP":"XGGN"}
                                        //VALID|BA00119|XGGN|CHIRAG|B|BA00119
//                                Intent i = new Intent(BA_Login.this, MainMenu_VBA.class);
//                                i.putExtra("baname", "OFFLINE");
//                                i.putExtra("brnch_cde", "XGGN");
//                                i.putExtra("BA_CODE_dt", "BA00119");
//                                i.putExtra("User_Type_dt", "B");
//                                startActivity(i);
                                    } else {
                                        String pref_user = Util.getStringPreferences(context, "branchnameb", "");
                                        String pref_pass = Util.getStringPreferences(context, "password", "");
                                        if (branchName.equals(pref_user) && password.equals(pref_pass)) {
//								 UtilImage.saveStringPreferences(context, "rah1", rah1.toString());
//								 UtilImage.saveStringPreferences(context, "BA_CODE", BA_CODE.toString());
//								 UtilImage.saveStringPreferences(context, "ba_br", ba_br.toString());
//								 UtilImage.saveStringPreferences(context, "rah_name", rah_name.toString());
//								 UtilImage.saveStringPreferences(context, "usertype", rah1.toString());


                                            Intent i = new Intent(BA_Login.this, MainMenu_VBA.class);
//                                        i.putExtra("baname", Util.getStringPreferences(context, "rah_name", ""));
                                            i.putExtra("baname", user_name1);
                                            i.putExtra("brnch_cde", Util.getStringPreferences(context, "BA_CODE", ""));
                                            i.putExtra("BA_CODE_dt", Util.getStringPreferences(context, "ba_br", ""));
                                            i.putExtra("User_Type_dt", Util.getStringPreferences(context, "usertype", ""));
                                            startActivity(i);
                                            finish();
                                        } else {
                                            Toast.makeText(context, "User name or password is invalid !", Toast.LENGTH_LONG).show();
                                        }
                                    }
                                    //Log.e("BR", branchname_ver.getText().toString());
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                                e.getMessage();
                            }
                        }
                    }

                });

                cancel.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        branchname_ver.setText("");
                        pass.setText("");
                    }
                });
            }
        }

        String manufacturer = "xiaomi";
        if (manufacturer.equalsIgnoreCase(android.os.Build.MANUFACTURER)) {
            Util.xiaomiSecurityBootPermission(context);
        }

        if (!Util.isGpsEnabled(BA_Login.this)) {
            Util.alertToTurnOnGps(BA_Login.this);
        }

        /**
         * Uncomment below for showing AGGRESSIVE ALERT
         */
        // No need to unregister receiver.. Automatically clean registered BroadCastReceiver on process killed.
//        gpsOnReceiver = new GpsOnReceiver();
//        LocalBroadcastManager.getInstance(context).registerReceiver(gpsOnReceiver, new IntentFilter(RECEIVER_IS_GPS_ON));


        //----------- Now, check for Primary and Alternate Server ---------------------//

        boolean isServerAlternate = Util.getBoolPreferences(BA_Login.this, Util.PREFS_SERVER_TYPE_ALTERNATE);
        if (isServerAlternate) {
            alternateSrvr.setChecked(true);
        } else {
            primarySrvr.setChecked(true);
        }

        serverType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                int checkRadioBtnId = serverType.getCheckedRadioButtonId();

                switch (checkRadioBtnId) {
                    case R.id.rbtn_primary:
                        Util.saveBoolPreferences(BA_Login.this, Util.PREFS_SERVER_TYPE_ALTERNATE, false);
                        break;

                    case R.id.rbtn_alternate:
                        Util.saveBoolPreferences(BA_Login.this, Util.PREFS_SERVER_TYPE_ALTERNATE, true);
                        break;
                }
            }
        });
        pass.requestFocus();

        // dUMMY START DAY
//        Util.saveStringPreferences(this, Util.PREFS_USER_ENTRY_DATE, "");
//        endPreviousDayToProceed();

        // Arun
        /*String currentDate = Util.currentDate();
        String saveDate = Util.getStringPreferences(context, Util.PREFS_SESSION_DATE, "");
        if(!currentDate.equals(saveDate)){
            DBHandler_Delivery abc = new DBHandler_Delivery(this);
            abc.deleteAlleSickersFourDaysOld();
            abc.deleteAllBkgSlipsFourDaysOld();
        }*/
    }


    // End previous day - START //
    private void endPreviousDayToProceed() {
        String startDay = Util.getStringPreferences(this,
                Util.PREFS_USER_ENTRY_DATE, "");
        String endDay = Util.getStringPreferences(this,
                Util.PREFS_USER_END_DATE, "");

        if ((!startDay.isEmpty() || endDay.isEmpty()) && !startDay.equals(endDay)) {
            // Set Start day same as End Day
            promptUserToEndPreviousDay();
        }
    }

    private void promptUserToEndPreviousDay() {
        Intent intent = new Intent(this, UserEndPreviousDayActivity.class);
        startActivity(intent);
    }

    // End previous day  - END //

    private void findAllIds() {
        primarySrvr = (RadioButton) findViewById(R.id.rbtn_primary);
        alternateSrvr = (RadioButton) findViewById(R.id.rbtn_alternate);
        serverType = (RadioGroup) findViewById(R.id.rgrp_primary_alternate);

        pass = (EditText) findViewById(R.id.edit_pass_ver102);
        name = (EditText) findViewById(R.id.edit_name_ver101);
        yourName = findViewById(R.id.et_your_name);
        tvBaAssistant = findViewById(R.id.tv_title_ba_assistant_name);
        branchname_ver = (EditText) findViewById(R.id.edit_branchentercode_ver102);

        cb = (CheckBox) findViewById(R.id.checkbox_pass);

        submit = (Button) findViewById(R.id.baloginok);
        cancel = (Button) findViewById(R.id.cancelba);
    }

    public boolean sessionDirectLogin() {
        String currDate = Util.currentDate();
        String savedDate = Util.getStringPreferences(context, Util.PREFS_SESSION_DATE, "");
        if (currDate.equals(savedDate)) {
            // Do Direct login
            String user = Util.getStringPreferences(context, Util.PREFS_SESSION_USER, "");
            String baName = Util.getStringPreferences(context, Util.PREFS_SESSION_BA_NAME, "");
            String branchCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, "");
            String baCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, "");
            String userType = Util.getStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, "");
            Log.d("dev_branch", branchCode);

            if (usertype.equals("B")) {
                baName = user_name1;
            }

            if (user.isEmpty()) {
                return false;
            } else if (user.equals("EMPLOYEE")) {
//                Intent intent = new Intent(BA_Login.this, StaffMainMenuGrid.class);
                Intent intent = new Intent(BA_Login.this, Staff_Main_Menu.class);
                intent.putExtra("baname", baName);
                intent.putExtra("brnch_cde", branchCode);
                intent.putExtra("BA_CODE_dt", baCode);
                intent.putExtra("User_Type_dt", userType);
                Log.d("dev_branch", branchCode);

                startActivity(intent);
                return true;
            } else if (user.equals("BA") || userType.equals("V")) {
                Intent i = new Intent(BA_Login.this, MainMenu_VBA.class);
                i.putExtra("baname", baName);
                i.putExtra("brnch_cde", branchCode);
                i.putExtra("BA_CODE_dt", baCode);
                i.putExtra("User_Type_dt", userType);
                Log.d("dev_branch", branchCode);

                startActivity(i);
                return true;
            }


        }
        return false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        sendGpsBroadcast();
    }

    public void sendGpsBroadcast() {
        Intent isGpsOn = new Intent(RECEIVER_IS_GPS_ON);
        LocalBroadcastManager.getInstance(context).sendBroadcast(isGpsOn);
    }

    /**
     * Uncomment below for showing ALERT
     */

    @Override
    protected void onStart() {

        //new Util().fetchData();
        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent onGps = new Intent(RECEIVER_IS_GPS_ON);
                LocalBroadcastManager.getInstance(context).sendBroadcast(onGps);
                handler.postDelayed(this, 8000);
            }
        }, 8000);
        super.onStart();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CHECK_SETTING) {
            switch (resultCode) {
                case Activity.RESULT_OK:
                    Toast.makeText(this, "Gps is Turned on", Toast.LENGTH_SHORT).show();
                    //task perform
                    break;

                case RESULT_CANCELED:

                    Toast.makeText(this, "GPS IS Required to turned on", Toast.LENGTH_SHORT).show();
                    nest();
                    break;


            }
        }
    }

    //biswas next
    private void nest() {
        locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(3000);
        locationRequest.setFastestInterval(2000);

        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest);
        builder.setAlwaysShow(true);

        Task<LocationSettingsResponse> result = LocationServices.getSettingsClient(getApplicationContext())
                .checkLocationSettings(builder.build());

        result.addOnCompleteListener(new OnCompleteListener<LocationSettingsResponse>() {
            @Override
            public void onComplete(@NonNull Task<LocationSettingsResponse> task) {

                try {
                    LocationSettingsResponse response = task.getResult(ApiException.class);
                    Toast.makeText(context, "GPS is on", Toast.LENGTH_SHORT).show();
                    alfa = 2;


                } catch (ApiException e) {
                    switch (e.getStatusCode()) {

                        case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:


                            try {
                                ResolvableApiException resolvableApiException = (ResolvableApiException) e;
                                resolvableApiException.startResolutionForResult(BA_Login.this, REQUEST_CHECK_SETTING);
                            } catch (IntentSender.SendIntentException ex) {

                            }
                            break;

                        case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                            break;
                    }
                }

            }
        });
    }

    private void backButtonHandler() {

        AlertDialog.Builder alertDialog = new AlertDialog.Builder(context);
        // Setting Dialog Title
        alertDialog.setTitle("LogOut?");
        // Setting Dialog Message
        alertDialog.setMessage("Are you sure you want to leave the Application ?");
        // Setting Icon to Dialog
        alertDialog.setIcon(R.drawable.logout);
        // Setting Positive "Yes" Buttonh
        alertDialog.setPositiveButton("YES",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
//                    	MapsMainActivity.stopApp = true;
//              	       
//            			onDestroy();
                        android.os.Process.killProcess(android.os.Process.myPid());

                    }
                });
        // Setting Negative "NO" Button
        alertDialog.setNegativeButton("NO",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // Write your code here to invoke NO event
                        dialog.cancel();
                    }
                });
        // Showing Alert Message
        alertDialog.show();
    }


    public boolean onCreateOptionsMenu(Menu menu) {
        // TODO Auto-generated method stub
        //	MenuInflater inflater = getSupportMenuInflater();
        menu.add(user_name1).setShowAsAction(1);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                //BA_Login.this.finish();
                AlertDialog.Builder alertDialog = new AlertDialog.Builder(context);
                // Setting Dialog Title
                alertDialog.setTitle("Exit");
                // Setting Dialog Message
                alertDialog.setMessage("Are you sure you want to leave the Application ?");
                // Setting Icon to Dialog
                alertDialog.setIcon(R.drawable.logout);
                // Setting Positive "Yes" Button
                alertDialog.setPositiveButton("YES",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
//	                    	MapsMainActivity.stopApp = true;
//	              	       
//	            			onDestroy();
                                android.os.Process.killProcess(android.os.Process.myPid());

                            }
                        });
                // Setting Negative "NO" Button
                alertDialog.setNegativeButton("NO",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                // Write your code here to invoke NO event
                                dialog.cancel();
                            }
                        });
                // Showing Alert Message
                alertDialog.show();

                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public boolean isNetworkAvailable(Context ctx) {
        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting() && cm.getActiveNetworkInfo().isAvailable() && cm.getActiveNetworkInfo().isConnected()) {
            return true;
        } else {
            return false;
        }
    }

    public class AsyncTaskBranch extends AsyncTask<String, String, ArrayList<String>> {

        final String NAMESPACE = "http://tempuri.org/";
        //	final String METHOD = "Login_Verify_New";
        final String METHOD = MethodsConstants.METHOD_LOGIN_USER_ATTENDANCE_NEW;
        public String responce;
        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;


        public AsyncTaskBranch(Context context) {
            this.context = context;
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
            dialog.show();

            StringUrl = Util.TestURL(context);
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            // Log.d("rahul branch","in Do in background");
            publishProgress("Lorry Image"); // Calls onProgressUpdate()

            try {
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;

                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;

                PropertyInfo pi = new PropertyInfo();
                pi.setName("imei_no");
//                pi.setValue(MapsUtils.HARDCODE_IMEI);
                pi.setValue(Imei.toString());
                // pi.setValue("359794051787633");
                pi.setType(String.class);
                request.addProperty(pi);


                pi = new PropertyInfo();
                pi.setName("sim_no");
                pi.setValue(simId);
//                pi.setValue("11111111111111111111");     // HARDCODED
                //pi.setValue("89915310481312976186");
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("ba_name");
                pi.setValue(user_name1.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("password");
                pi.setValue(pass.getText().toString());
                //Log.e("pass", pass.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("branch_code");
                pi.setValue(branchname_ver.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("user_type");
                pi.setValue(user_type1.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("user_name");
                pi.setValue(yourName.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("api_level");
                pi.setValue(andVersion);
                pi.setType(String.class);
                request.addProperty(pi);

                Log.d("Login=>", request.toString());

                envelop.setOutputSoapObject(request);
                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                httpTransport.debug = true;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);

                    SoapPrimitive response = (SoapPrimitive) envelop.getResponse();
                    responce = response.toString();
                    Log.d("Login", responce);
                } catch (AsynchronousCloseException e) {
                    e.getMessage();
                }
            } catch (Exception e) {
                e.getMessage();
                e.printStackTrace();
            }
            return values;
        }

        @SuppressWarnings("deprecation")
        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (isFinishing())
                return;
            if (dialog.isShowing())
                dialog.dismiss();
            if (responce != null) {
                try {
                    JSONObject jsonObj = new JSONObject(responce);

                    rah1 = jsonObj.getString("MESSAGE");
                    BA_CODE = jsonObj.getString("BA_CODE");
                    ba_br = jsonObj.getString("BRANCH_CODE");
                    rah_name = jsonObj.getString("NAME");
                    usertype = jsonObj.getString("USER_TYPE");
                    brnCodePickup = jsonObj.getString("BRANCH_CODE_PICKUP");
                    mobileNo = jsonObj.getString("MOBILE_NO");
                    Distance_Dc = jsonObj.getString("Distance_for_DC");

                    // For BA only
                    if (usertype.equals("B")) {
                        rah_name = user_name1;
                    }

                    try {
                        Editor edit = customSharedPreference.edit();
                        // customSharedPreference=getSharedPreferences(MY_PREFS_NAME, MODE_PRIVATE);
                        baCodePickup = jsonObj.getString("BA_CODE_PICKUP");
                        edit.putString("pinCodeBranch", ba_br);
                        edit.putString("pickupBA", jsonObj.getString("BA_CODE_PICKUP"));
                        edit.putString(PICK_UP_BRANCH, jsonObj.getString("BRANCH_CODE_PICKUP"));
                        edit.commit();

                        String distanceForDC = jsonObj.getString("Distance_for_DC");

                        // Store Distance_for_DC in SharedPreferences
                        SharedPreferences customSharedPref = context.getSharedPreferences("MyDcDistances", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = customSharedPref.edit();
                        editor.putString("distanceDC", distanceForDC);
                        editor.apply();

                    } catch (Exception e) {
                        // TODO: handle exception
                    }

                    Log.d("R1", rah1.toString()+"/--"+BA_CODE+ba_br+"/"+rah_name.toString() + mobileNo.toString() +"mobile");
                    if (rah1.contains("Invalid Password")) {
                        //pass.setError("Invalid Password");
                        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
                        alertDialog.setTitle("Invalid Password");
                        alertDialog.setMessage("Please input valid  password");
                        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {

                                dialog.cancel();
                                pass.setText("");
                                pass.requestFocus();
                                pass.setCursorVisible(true);
                            }
                        });
                        alertDialog.setIcon(R.drawable.invalid);
                        alertDialog.show();
                    } else if (rah1.contains("Password Expired")) {
                        //pass.setError("Password Expired");
                        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
                        alertDialog.setTitle("Password Expired");
                        alertDialog.setMessage("Please change password from MYXPS Login");
                        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {

                                dialog.cancel();
                                pass.setText("");
                                pass.requestFocus();
                                pass.setCursorVisible(true);
                            }
                        });
                        alertDialog.setIcon(R.drawable.invalid);
                        alertDialog.show();
                    } else if (rah1.contains("Invalid Branch")) {
                        //branchname_ver.setError("Password Expired");
                        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
                        alertDialog.setTitle("Invalid Branch");
                        alertDialog.setMessage("Please input valid Branch");
                        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.cancel();
                                branchname_ver.setText("");
                                branchname_ver.requestFocus();
                                branchname_ver.setCursorVisible(true);
                            }
                        });
                        alertDialog.setIcon(R.drawable.invalid);
                        alertDialog.show();
                    } else if (rah1.toString().equalsIgnoreCase("EXPIRED")) {
                        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
                        alertDialog.setTitle("Your Password Expired");
                        alertDialog.setMessage("Please Change Your Password");
                        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                Intent intent = new Intent(BA_Login.this, BaChangePasswordActivity.class);
                                intent.putExtra("baname", line1_name.toString());
                                intent.putExtra("branch_code", ba_br);
                                intent.putExtra("ba_code", BA_CODE);
                                intent.putExtra("flag", "beforeLogin");
                                startActivity(intent);
                                pass.setText("");
                                pass.requestFocus();
                                pass.setCursorVisible(true);
                            }
                        });
                        alertDialog.setIcon(R.drawable.invalid);
                        alertDialog.show();

                    } else if (rah1.toString().equalsIgnoreCase("OK")) {
                        if (usertype.trim().equalsIgnoreCase("E")) {
                            askRuntimePermissionsEmployee();
                        } else if (usertype.trim().equalsIgnoreCase("B")) {
                            askRuntimePermissionsBA("BA");
                        } else if (usertype.trim().equalsIgnoreCase("V")) {
                            askRuntimePermissionsBA("V");
                        } else if (usertype.trim().equalsIgnoreCase("C")) {
                            askRuntimePermissionsBA("C");
                        }
                    } else {
                        Util.showAlertMessage(BA_Login.this, "", rah1, 0);
                    }

                } catch (Exception ex) {
                    ex.printStackTrace();
                    ex.getMessage();
                }
            } else {
                String msg = getString(R.string.alert_msg_server_error);
                Util.showAlertMessage(BA_Login.this, "", msg, 0);
            }
        }
    }

    // ************* User Permissions  ******************//

    public void userGrantedPermissions(String userTypeFlag) {
        if (Util.isNetworkAvailable(BA_Login.this)) {
            if (userTypeFlag.equals("BA") || userTypeFlag.equals("V") || userTypeFlag.equals("C")) {

                // -- Session --
                if (userTypeFlag.equals("V")) {
                    Util.saveStringPreferences(context, Util.PREFS_SESSION_USER, "V");
                } else {
                    Util.saveStringPreferences(context, Util.PREFS_SESSION_USER, "BA");
                }

                Util.saveStringPreferences(context, Util.PREFS_SESSION_BA_NAME, user_name1);
                Util.saveStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ba_br);
                Util.saveStringPreferences(context, PREFS_SESSION_BA_CODE_PICKUP, baCodePickup);
                Util.saveStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, brnCodePickup);
                Util.saveStringPreferences(context, Util.PREFS_SESSION_BA_CODE, BA_CODE);
                Util.saveStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, usertype);
                Util.saveStringPreferences(context, Util.PREFS_SESSION_MOBILE_NO, mobileNo);
                // Register this device's FCM token against the logged-in mobile number
                com.tciexp.ba.fcm.DeviceTokenRegistrar.register(context, mobileNo);

                Util.saveStringPreferences(context, "branchnameb", branchName.toString());
                Util.saveStringPreferences(context, "password", password.toString());
                Util.saveStringPreferences(context, "rah1", rah1.toString());
                Util.saveStringPreferences(context, Util.PREFS_BA_CODE, BA_CODE.toString());
                Util.saveStringPreferences(context, "ba_br", ba_br.toString());
                Util.saveStringPreferences(context, "rah_name", rah_name.toString());
                Util.saveStringPreferences(context, "usertype", rah1.toString());
                Util.saveStringPreferences(context, Util.PREFS_SESSION_DATE, Util.currentDate());

                Editor editor = customSharedPreference.edit();
                editor.putString("NEW_BA_CODE", BA_CODE);
                editor.commit();

                Intent i = new Intent(BA_Login.this, MainMenu_VBA.class);
                i.putExtra("baname", rah_name.toString());
                i.putExtra("brnch_cde", ba_br.toString());
                i.putExtra("BA_CODE_dt", BA_CODE.toString());
                i.putExtra("User_Type_dt", usertype.toString());
                startActivity(i);
            } else if (userTypeFlag.equals("EMPLOYEE")) {
                // Save Login Employee Branch and code
                Util.saveStringPreferences(context, Util.PREFS_EMP_BRANCH, ba_br);
                Util.saveStringPreferences(context, Util.PREFS_EMP_CODE, BA_CODE);

//                Intent intent = new Intent(BA_Login.this, StaffMainMenuGrid.class);
                Intent intent = new Intent(BA_Login.this, Staff_Main_Menu.class);
                intent.putExtra("baname", rah_name.toString());
                intent.putExtra("brnch_cde", ba_br.toString());
                intent.putExtra("BA_CODE_dt", BA_CODE.toString());
                intent.putExtra("User_Type_dt", usertype.toString());

                // -- Session --
                Util.saveStringPreferences(context, Util.PREFS_SESSION_USER, "EMPLOYEE");
                Util.saveStringPreferences(context, Util.PREFS_SESSION_BA_NAME, rah_name);
                Util.saveStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ba_br);
                Util.saveStringPreferences(context, Util.PREFS_SESSION_BA_CODE, BA_CODE);
                Util.saveStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, usertype);
                Util.saveStringPreferences(context, Util.PREFS_SESSION_DATE, Util.currentDate());
                //Util.saveStringPreferences(context, Util.PREFS_SESSION_DATE, "18/12/2020");

                startActivity(intent);
            }

        } else {
            Log.d(TAG, "onCreate: =======> FAKE MSG");
            String title = getResources().getString(R.string.title_internet_connection);
            String msg = getResources().getString(R.string.check_internet_connection);
            Util.showAlertMsgAndKillProcess(this, title, msg, R.drawable.wirelessntwrk);
        }
    }

    protected void askRuntimePermissionsBA(String userFlag) {

        String[] PERMISSION_BA = {Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.CAMERA,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
        };
//        if (Build.VERSION.SDK_INT > 22) {
        if (!hasPermissions(this, PERMISSION_BA)) {
            // Ask for dangerous permissions
            ActivityCompat.requestPermissions(this, PERMISSION_BA, REQUEST_PERMISSION_BA);
        } else {
            // yayy! User granted the permissions
            userGrantedPermissions(userFlag);
        }
    }

    protected void askRuntimePermissionsEmployee() {
        String[] PERMISSION_EMPLOYEE = {Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE,
        };
//        if (Build.VERSION.SDK_INT > 22) {
        if (!hasPermissions(this, PERMISSION_EMPLOYEE)) {
            // Ask for dangerous permissions
            ActivityCompat.requestPermissions(this, PERMISSION_EMPLOYEE, REQUEST_PERMISSION_EMPLOYEE);
        } else {
            // yayy! User granted the permissions
            userGrantedPermissions("EMPLOYEE");
        }
    }

    public static boolean hasPermissions(Context context, String... permissions) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && context != null && permissions != null) {
            for (String permission : permissions) {
                if (ActivityCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode) {

            case REQUEST_PERMISSION_BA:
                if (grantResults.length > 0 &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[2] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[3] == PackageManager.PERMISSION_GRANTED) {
                    // User gave permission
                    userGrantedPermissions("BA");
                } else {

                    userGrantedPermissions("BA");
                    askUsersPermissionsAreNecessary();
                }
                break;

            case REQUEST_PERMISSION_EMPLOYEE:
                if (grantResults.length > 0 &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                    // User gave permission
                    userGrantedPermissions("EMPLOYEE");
                } else {

                    userGrantedPermissions("EMPLOYEE");
                    askUsersPermissionsAreNecessary();
                }
                break;

        }
    }

    public void askUsersPermissionsAreNecessary() {
        // User denied the permission...Educate user that permission is necessary
        //   Toast.makeText(BA_Login.this, "Please provide required permissions for registeration", Toast.LENGTH_LONG);
        // askRuntimePermissions();
        Intent settingsIntent = new Intent();
        settingsIntent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        settingsIntent.setData(uri);
        startActivity(settingsIntent);
    }

    // *****************Permissions End ***************** //

    // Alarm regiseration
    public void registerAlarm() {
        StartAlarmReceiver alarm = new StartAlarmReceiver();

        boolean isAlarmUp = Util.getBoolPreferences(BA_Login.this, Util.PREFS_IS_ALARM_SET);

        //boolean isAlarmUp = false;

        if (!isAlarmUp) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                alarm.setAlarm(BA_Login.this);
            } else {
                StartAlarmReceiver.setAlarmDoze(BA_Login.this);
            }
            Util.saveBoolPreferences(BA_Login.this, Util.PREFS_IS_ALARM_SET, true);
        }
    }

    private boolean isAlarmAlreadyActive() {
        Intent locationService = new Intent(BA_Login.this, UserLocationService.class);
        return (PendingIntent.getService(BA_Login.this,
                REQUEST_PENDING_LOCATION, locationService, PendingIntent.FLAG_NO_CREATE) != null);
    }


    @Override
    public void onBackPressed() {
        //Display alert message when back button has been pressed
//        backButtonHandler();
//        return;
        super.onBackPressed();
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            onBackPressed();
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }


}