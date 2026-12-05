package com.tciexp.ba.tcixps.delevery;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;

import com.symbol.emdk.EMDKManager;
import com.tciexp.ba.R;
import com.tciexp.ba.activity.BAGuidelinesSubMenuActivity;
import com.tciexp.ba.activity.BaBusiness;
import com.tciexp.ba.activity.BaChangePasswordActivity;
import com.tciexp.ba.activity.BkgCustomerLocationActivity;
import com.tciexp.ba.activity.Booking_QR;
import com.tciexp.ba.activity.CashChequeDepositActivity;
import com.tciexp.ba.activity.CircularActivity;
import com.tciexp.ba.activity.ConrFeedbackActivity;
import com.tciexp.ba.activity.CustomerLocationActivity;
import com.tciexp.ba.activity.CustomerReferForm;
import com.tciexp.ba.activity.CustomerReference;
import com.tciexp.ba.activity.DamageDocketEntryActivity;
import com.tciexp.ba.activity.Delivery_Token;
import com.tciexp.ba.activity.MainMenu_VBAActivity;
import com.tciexp.ba.activity.SundryFreightCalculator;
import com.tciexp.ba.activity.UPIPaymentEnquiryActivity;
import com.tciexp.ba.activity.VehicleLocationInMapActivity;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.main_menu.BellMessagesActivity;
import com.tciexp.ba.main_menu.menu_fod_bd.activity.FodToBodListviewActivity;
import com.tciexp.ba.main_menu.menu_fod_bd.model.FodToBodDocketsModel;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.options.InputForBaPerformanceActivity;
import com.tciexp.ba.soap_sync_data.CheckCashChequeDepositInBASync;
import com.tciexp.ba.user.ba.Data_Sync_Submenu;
import com.tciexp.ba.user.ba.day_activity.BaMarkAttendanceActivity;
import com.tciexp.ba.user.ba.day_activity.BaMarkAttendanceAsync;
import com.tciexp.ba.user.ba.pickup.PickupOldNewAsync;
import com.tciexp.ba.user.ba.pickup.box_sticker_printing.StickerPrintFromBoxActivity;
import com.tciexp.ba.user.ba.pickuprequest.PickupRequestActivity;
import com.tciexp.ba.user.ba.split_sync.SplitSyncDialogActivity;
import com.tciexp.ba.user.ba.sticker_scanning.StickerScanningActivity;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringResponse;
import com.tciexp.ba.user.ba.sticker_scanning.async.OutscanB2hOptionShowAsync;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.CRMAlertBox;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;


import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.CallLog;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.Toast;


public class MainMenu_VBA extends Activity {
    private static final String TAG = "MainMenu_VBA";
    private static ProgressDialog pd = null;
    //String ba_name_r=BA_Login.ba_name;
    ImageView track_consign, branch, freightCalculator,change_password,cutomer_ref;
    private LinearLayout ll_change_password_view,ll_cust_Ref;
    TextView datasync, transaction, reports,showImeiSimNo;
    @SuppressWarnings("unused")
    private ArrayAdapter<String> listAdapter;
    public static final int REQUEST_FROM_TO_DATE = 1;
    public static final int REQUEST_START_DAY_TO_PROCEED = 201;
    SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
    SoapObject request;
    private static android.widget.AbsListView mainlist;
    private ImageButton splitSync;
    private static ArrayAdapter<String> arrayAdapter;
    String name;
    String[] mainlistdata;    //, "BOOKING RECEIPT"};//    String[] mainlistdata = {"DATA SYNC", "TRANSACTION", "REPORT", "FOD to BOD DWB", "MAPS"};     //, "BOOKING RECEIPT"};
    String hold;
    String StringUrl = "";
    String ba_deatl;
    String[] detail = new String[]{"Data Sync", "Transaction", "Report"};
    ArrayList<String> detailList = new ArrayList<String>();
    public String simId, tnumber, Imei;
    public ArrayList<String> simplifiedList = new ArrayList<String>();
    SoapObject responseBodyRaw, responseBody, table, tableRow;
    Context context;
    String checked;
    String ba_name_det, brnch_name, ba_cde;
    private static int alertMsgCount = 0;
    private static TextView mMsgCount;
    private ImageButton mBellMessage;
    private static ArrayList<String> menuList;
    private static String userType = "";
    private AlertDialog syncOptionDialog;
    final String DUMMY_TIME = "00:00";
    final String DUMMY_DATE = "00:000:00";
    private ComponentName mServiceComponent;
    private static String htmlDataForAlert,htmlDataForPopupAlert;
    public static Dialog dialogPopupAlert;
    private static  String CashChequeDepositFlag;
    public static boolean checkDepositFlag = false;

    @SuppressLint("NewApi")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mainmenu);

        // Temp line
//        Util.saveStringPreferences(this, Util.PREFS_USER_ENTRY_DATE, "12-Nov-2019");


        findViewsById();

        deleteAKPFile();
//        showYoutubeDialog();



        userType = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "");
        Log.d("user_dev", userType);
        if (userType.equals("V")) {
//            mainlistdata = new String[]{"DATA SYNC", "TRANSACTION"};
            menuList = new ArrayList<>();
            menuList.add("DATA SYNC");
            menuList.add("TRANSACTION");
            menuList.add("VEHICLE LOCATION");
            //arrayAdapter = new MainMenuAdapter(MainMenu_VBA.this, menuList);
           // mainlist.setAdapter(arrayAdapter);
        }else if(userType.equals("B")){
            arrayAdapter = null;
            mainlist.setAdapter(null);
            menuList = null;
            menuList = new ArrayList<>();
            menuList.add("DATA SYNC");
            menuList.add("TRANSACTION");
            menuList.add("REPORT");
            //menuList.add("LOCATION DATA");
            menuList.add("DLY PERFORMANCE");
            menuList.add("BOX SCAN / PRINT");
            menuList.add("PICKUP REQUEST");
            menuList.add("DLY CUSTOMER LOCATION");
            menuList.add("DAMAGE DOCKET ENTRY");
            menuList.add("BA GUIDELINES");
            menuList.add("CIRCULAR");
            menuList.add("BA BUSINESS Vs TARGET");
            menuList.add("VEHICLE LOCATION");
            menuList.add("CASH/CHEQUE DEPOSIT");
            menuList.add("UPI PAYMENT ENQUIRY");
            menuList.add("APPOINTMENT DELIVERY");
            menuList.add("BOOKING QR");
        }else if(userType.equals("C")){
            arrayAdapter = null;
            mainlist.setAdapter(null);
            menuList = null;
            menuList = new ArrayList<>();
            menuList.add("DATA SYNC");
            menuList.add("TRANSACTION");
            menuList.add("REPORT");
            //menuList.add("LOCATION DATA");
            menuList.add("DLY PERFORMANCE");
            menuList.add("BOX SCAN / PRINT");
            menuList.add("PICKUP REQUEST");
            menuList.add("BKG CUSTOMER LOCATION");
            menuList.add("DAMAGE DOCKET ENTRY");
            menuList.add("BA GUIDELINES");
            menuList.add("BOOKING QR");
        }
        try{
            arrayAdapter = new MainMenuAdapter(MainMenu_VBA.this, menuList);
            arrayAdapter.notifyDataSetChanged();
            mainlist.setAdapter(arrayAdapter);
        }catch (Exception e){
            Toast.makeText(MainMenu_VBA.this,"Please try again and login again!",Toast.LENGTH_LONG).show();
        }
        // 30.716015,76.815292,30.7164575,76.8154633,30.71645,76.81548
         //int distance = Util.CalculationByDistance(30.716115, 76.815308,30.716606, 76.815930);
        // Log.d("distance=>", String.valueOf(distance));



/*
        else {
//            mainlistdata = new String[]{"DATA SYNC", "TRANSACTION", "REPORT", "LOCATION DATA", "DLY PERFORMANCE", "OUTSCAN BOOKING"};
            menuList.add("DATA SYNC");
            menuList.add("TRANSACTION");
            menuList.add("REPORT");
            menuList.add("LOCATION DATA");
            menuList.add("DLY PERFORMANCE");
//            menuList.add("OUTSCAN BOOKING");
            menuList.add("BOX SCAN / PRINT");
        }
*/

        StringUrl = Util.TestURL(this);

        context = this;

        ActionBar actionBar = getActionBar();

        actionBar.setIcon(R.drawable.tci_express_logo_main);

        // The hero header shows the logo/user info now, so the old white action bar is hidden.
        actionBar.hide();

        actionBar.setDisplayShowTitleEnabled(false);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));

//        getActionBar().setDisplayHomeAsUpEnabled(true);

        Intent intent = getIntent();

        ba_name_det = intent.getExtras().getString("baname");

        brnch_name = intent.getExtras().getString("brnch_cde");
        Log.d("dev_branchED", brnch_name);

        ba_cde = intent.getExtras().getString("BA_CODE_dt");
        fillHeroHeader();

        track_consign = (ImageView) findViewById(R.id.main_consignment_tracking);
        branch = (ImageView) findViewById(R.id.main_branch_locator);
        freightCalculator = (ImageView) findViewById(R.id.main_freight_calculator);
        change_password = (ImageView) findViewById(R.id.change_password);
        cutomer_ref = (ImageView)findViewById(R.id.customer_ref);
        ll_change_password_view = (LinearLayout) findViewById(R.id.ll_change_password_view);
        ll_change_password_view.setVisibility(View.VISIBLE);
        ll_cust_Ref = (LinearLayout) findViewById(R.id.ll_cust_Ref);
        ll_cust_Ref.setVisibility(View.VISIBLE);
        datasync = (TextView) findViewById(R.id.data_sync101);
        transaction = (TextView) findViewById(R.id.data_sync102);
        reports = (TextView) findViewById(R.id.data_sync103);
        showImeiSimNo = (TextView) findViewById(R.id.showImeiSimNo);


        TelephonyManager tManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            Imei = Util.imeiQ(this);
            simId = Util.imeiQ(this);
        } else {
            simId = tManager.getSimSerialNumber();
            tnumber = tManager.getLine1Number();
            Imei = tManager.getDeviceId();
        }
        showImeiSimNo.setText(Imei.toUpperCase()+"/"+simId.toUpperCase());
        // HARDCODED TELEPHONY
//        simId = Util.HARDCODE_SIM;
//        tnumber = Util.HARDCODE_TNUM;
//        Imei = Util.HARDCODE_IMEI;

        Util.saveStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, Imei);
        Util.saveStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, simId);


        mainlist.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        mainlist.setOnItemClickListener(new OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                checked = (String) parent.getItemAtPosition(position);

                if (position == 0) {
                    showSplitSyncOptions();
//                  checkPickupFormTypeAndSync();
                } else if (position == 1) {
                    try{
                        if(userType.equals("B") && CashChequeDepositFlag.equals("VALID")){
                            Intent datasync = new Intent(MainMenu_VBA.this, Transaction_Submenu.class);
                            datasync.putExtra("brnch_cde", brnch_name.toString());
                            datasync.putExtra("BA_CODE_dt", ba_cde.toString());
                            datasync.putExtra("BA_Name_dt", ba_name_det.toString());
                            datasync.putExtra("CHECKED", checked.toString());
                            startActivity(datasync);
                        }else if(userType.equals("V") || userType.equals("C")){
                            Intent datasync = new Intent(MainMenu_VBA.this, Transaction_Submenu.class);
                            datasync.putExtra("brnch_cde", brnch_name.toString());
                            datasync.putExtra("BA_CODE_dt", ba_cde.toString());
                            datasync.putExtra("BA_Name_dt", ba_name_det.toString());
                            datasync.putExtra("CHECKED", checked.toString());
                            startActivity(datasync);
                        } else {
                            new AlertDialog.Builder(context)
                                    .setMessage("You have not entered cash/cheque/RTGS of Y'day "+Util.yesterdayDate()+", pl enter detail first!")
                                    .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int which) {
                                            Intent payment = new Intent(MainMenu_VBA.this, CashChequeDepositActivity.class);
                                            payment.putExtra("branch_code", brnch_name.toString());
                                            payment.putExtra("BA_CODE_dt", ba_cde.toString());
                                            int length = menuList.size();
                                            payment.putExtra("optionName", menuList.get(length - 2));
                                            startActivity(payment);
                                        }
                                    })
                                    .setIcon(android.R.drawable.ic_dialog_alert)
                                    .show();
                        }
                    }catch (Exception e){
                       // Toast.makeText(context,e.getMessage(),Toast.LENGTH_LONG).show();
                    }
                } else if (position == 2) {
                    if(userType.equals("V")){
                        Intent mapsActivity = new Intent(MainMenu_VBA.this, VehicleLocationInMapActivity.class);
                        mapsActivity.putExtra("branch_code", brnch_name.toString());
                        mapsActivity.putExtra("BA_CODE_dt", ba_cde.toString());
                        mapsActivity.putExtra("BA_Name_dt", ba_name_det.toString());
                        startActivity(mapsActivity);
                    }else{
                        if (isNetworkConnected()) {
                            Intent datasync = new Intent(MainMenu_VBA.this, ReportMenu.class);
                            datasync.putExtra("brnch_cde", brnch_name.toString());
                            datasync.putExtra("BA_CODE_dt", ba_cde.toString());
                            datasync.putExtra("BA_Name_dt", ba_name_det.toString());
                            datasync.putExtra("CHECKED", checked.toString());
                            startActivity(datasync);
                        } else {
                            CRMAlertBox alert = new CRMAlertBox(context);
                            alert.setMessage("Need an internet connection");
                            alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    // TODO Auto-generated method stub
                                    dialog.dismiss();
                                }
                            });
                            alert.show();
                        }
                    }
                } /*else if (position == 3) {
                    //Intent mapsActivity = new Intent(MainMenu_VBA.this, MapsMainActivity.class);
                    Intent mapsActivity = new Intent(MainMenu_VBA.this, BAGuidelinesSubMenuActivity.class);
                    mapsActivity.putExtra("branch_code", brnch_name.toString());
                    mapsActivity.putExtra("BA_CODE_dt", ba_cde.toString());
                    mapsActivity.putExtra("BA_Name_dt", ba_name_det.toString());
                    startActivity(mapsActivity);
                } */else if (position == 3) {
                    Intent baPerformance = new Intent(MainMenu_VBA.this, InputForBaPerformanceActivity.class);
                    startActivity(baPerformance);
                } else if (position == 4) {
                    try {
                        // This line is to intentionally cause exception in devices other than ZEBRA TC 25
                        // Hide below for generating Apk for TC 25
//                        EMDKManager.getEMDKManager(getApplicationContext(), null);
                        Intent stickerPrintFrmBox = new Intent(MainMenu_VBA.this, StickerPrintFromBoxActivity.class);
                        stickerPrintFrmBox.putExtra("title", menuList.get(5));
                        startActivity(stickerPrintFrmBox);
                    } catch (Exception e) {
                        Util.showAlertMessage(MainMenu_VBA.this, "Alert!", "You cannot authorized to access BOX scanning", 0);
                        e.printStackTrace();
                    }
                }
                // For BA only
                else if (position == 5) {
                    Intent stickerPrintFrmBox = new Intent(MainMenu_VBA.this, PickupRequestActivity.class);
                    startActivity(stickerPrintFrmBox);
                }
                else if (position == 6) {
                    Intent customerLocation;
                    if(userType.equals("C")){
                        customerLocation = new Intent(MainMenu_VBA.this, BkgCustomerLocationActivity.class);
                    }else {
                        customerLocation = new Intent(MainMenu_VBA.this, CustomerLocationActivity.class);
                    }
                    customerLocation.putExtra("brnch_cde", brnch_name.toString());
                    startActivity(customerLocation);
                }
                else if (position == 7) {
                    Intent DamageDocket = new Intent(MainMenu_VBA.this, DamageDocketEntryActivity.class);
                    DamageDocket.putExtra("brnch_cde", brnch_name.toString());
                    DamageDocket.putExtra("BA_CODE_dt", ba_cde.toString());
                    startActivity(DamageDocket);

                }else if (position == 8) {
                    //Intent mapsActivity = new Intent(MainMenu_VBA.this, MapsMainActivity.class);
                    Intent mapsActivity = new Intent(MainMenu_VBA.this, BAGuidelinesSubMenuActivity.class);
                    mapsActivity.putExtra("branch_code", brnch_name.toString());
                    mapsActivity.putExtra("BA_CODE_dt", ba_cde.toString());
                    mapsActivity.putExtra("BA_Name_dt", ba_name_det.toString());
                    startActivity(mapsActivity);
                }else if (position == 9) {
                    Intent DamageDocket = new Intent(MainMenu_VBA.this, Booking_QR.class);
                    DamageDocket.putExtra("brnch_cde", brnch_name.toString());
                    DamageDocket.putExtra("BA_CODE_dt", ba_cde.toString());
                    startActivity(DamageDocket);
                }else if (position == 11) {
                    Intent mapsActivity = new Intent(MainMenu_VBA.this, VehicleLocationInMapActivity.class);
                    mapsActivity.putExtra("branch_code", brnch_name.toString());
                    mapsActivity.putExtra("BA_CODE_dt", ba_cde.toString());
                    mapsActivity.putExtra("BA_Name_dt", ba_name_det.toString());
                    startActivity(mapsActivity);
                }else if (position == 12) {
                    //Intent payment = new Intent(MainMenu_VBA.this, MainMenu_VBAActivity.class);
                    Intent payment = new Intent(MainMenu_VBA.this, CashChequeDepositActivity.class);
                    payment.putExtra("branch_code", brnch_name.toString());
                    payment.putExtra("BA_CODE_dt", ba_cde.toString());
                    int length = menuList.size();
                    payment.putExtra("optionName", menuList.get(length - 3));
                    startActivity(payment);
                }/*else if (position == 12) {
                    Intent payment = new Intent(MainMenu_VBA.this, ConrFeedbackActivity.class);
                    payment.putExtra("branch_code", brnch_name.toString());
                    payment.putExtra("BA_CODE_dt", ba_cde.toString());
                    int length = menuList.size();
                    payment.putExtra("optionName", menuList.get(length - 1));
                    startActivity(payment);
                }*/
                else if (position == 13) {
                    Intent payment = new Intent(MainMenu_VBA.this, UPIPaymentEnquiryActivity.class);
                    payment.putExtra("branch_code", brnch_name.toString());
                    payment.putExtra("BA_CODE_dt", ba_cde.toString());
                    int length = menuList.size();
                    payment.putExtra("optionName", menuList.get(length - 2));
                    startActivity(payment);
                }
                else if (position == 14) {
                    Intent deliveryToken = new Intent(MainMenu_VBA.this, Delivery_Token.class);
                    deliveryToken.putExtra("brnch_cde", brnch_name.toString());
                    deliveryToken.putExtra("BA_CODE_dt", ba_cde.toString());
                    int length = menuList.size();
                    deliveryToken.putExtra("optionName", menuList.get(length - 1));
                    startActivity(deliveryToken);
                }else if (position == 15) {
                    Intent DamageDocket = new Intent(MainMenu_VBA.this, Booking_QR.class);
                    DamageDocket.putExtra("brnch_cde", brnch_name.toString());
                    DamageDocket.putExtra("BA_CODE_dt", ba_cde.toString());
                    startActivity(DamageDocket);
                }

                // OUTSCAN BOOKING (SPECIAL CUSTOMER) - closed for general BA's
//                else if (position == 13) {
//                    Intent outscan = new Intent(MainMenu_VBA.this, StickerScanningActivity.class);
//                    int length = menuList.size();
//                    outscan.putExtra("optionName", menuList.get(length - 1));
//                    startActivity(outscan);
//                }
                // OUTSCAN BOOKING (SPECIAL CUSTOMER) - closed for general BA's

                else if (position == 10) {
                    //Intent mapsActivity = new Intent(MainMenu_VBA.this, MapsMainActivity.class);
                    Intent mapsActivity = new Intent(MainMenu_VBA.this, BaBusiness.class);
                    int length = menuList.size();
                    mapsActivity.putExtra("branch_code", brnch_name.toString());
                    mapsActivity.putExtra("BA_CODE_dt", ba_cde.toString());
                    mapsActivity.putExtra("BA_Name_dt", ba_name_det.toString());
                    mapsActivity.putExtra("BA_Name_dt", ba_name_det.toString());

//                    mapsActivity.putExtra("optionName", menuList.get(length - 1));
                    startActivity(mapsActivity);
                }
                // Un-comment for printing menu
                /*else if (position == 3) {
                    Intent printingOptions = new Intent(MainMenu_VBA.this, PrintingRecieptSubMenu.class);
                    printingOptions.putExtra("brnch_cde", brnch_name.toString());
                    printingOptions.putExtra("BA_CODE_dt", ba_cde.toString());
                    printingOptions.putExtra("BA_Name_dt", ba_name_det.toString());
                    printingOptions.putExtra("CHECKED", checked.toString());
                    startActivity(printingOptions);
                }*/
            }

        });



        track_consign.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent tr = new Intent(MainMenu_VBA.this, TciExpressConsignmentTracking.class);
                tr.putExtra("BA_Name_dt", ba_name_det.toString());
                startActivity(tr);
            }
        });
        branch.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent tr = new Intent(MainMenu_VBA.this, TciExpressBranchLocator.class);
                tr.putExtra("BA_Name_dt", ba_name_det.toString());
                startActivity(tr);
            }
        });
        freightCalculator.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
//                Intent tr = new Intent(MainMenu_VBA.this, TciExpressFreightCalculator.class);
                Intent tr = new Intent(MainMenu_VBA.this, SundryFreightCalculator.class);
                //Intent tr = new Intent(MainMenu_VBA.this, FreightCalculatorActivity.class);
//                tr.putExtra("BA_Name_dt", ba_name_det.toString());
//                tr.putExtra("baName", Util.getStringPreferences(context,
//                        Util.PREFS_SESSION_BA_NAME, ""));
//                tr.putExtra("branch", Util.getStringPreferences(context,
//                        Util.PREFS_SESSION_BRANCH_CODE, ""));
//                tr.putExtra("baCode", Util.getStringPreferences(context,
//                        Util.PREFS_SESSION_BA_CODE, ""));
                startActivity(tr);
            }
        });

        cutomer_ref.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainMenu_VBA.this, CustomerReferForm.class);
                startActivity(intent);
            }
        });

        change_password.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainMenu_VBA.this, BaChangePasswordActivity.class);
                intent.putExtra("baname", ba_name_det.toString());
                intent.putExtra("branch_code", brnch_name.toString());
                intent.putExtra("ba_code", ba_cde.toString());
                intent.putExtra("flag", "afterLogin");
                startActivity(intent);
            }
        });

        // Bell Messages Alert
        alertBellMessages();
        setupPushStatusBadge();
        styleMainMenuFooter();

        // OUTSCAN - sticker scanning
        if (Util.isNetworkAvailable(this)) {
            outscanOptionShow();
        } else {
            String title = getResources().getString(R.string.title_internet_connection);
            String msg = getResources().getString(R.string.check_internet_connection);
            Util.showAlertMessage(this, title, msg, R.drawable.wirelessntwrk);
        }

        // Sync Pickup form type Auto/manual first time only
        syncPickupFormType();

        // Forcefully, start day if compulasory
        checkIfStartDayCompulasory();

        // Get All Division Code
       // new AsyncTaskGetDivision(this).execute();
        new Data_Sync_Submenu.AsyncAllDivisions(MainMenu_VBA.this).execute();


        // Get BA Cash cheque Deposit variable
        checkBADeposit();

        HashMap<String,String> obj = new HashMap<>();
        obj.put("Name","Android");
        obj.put("Name","Studio");



    }


    private void checkIfStartDayCompulasory() {
        if (Util.isNetworkAvailable(context)) {
            ProgressDialog pd = new ProgressDialog(this);
            String msg = getResources().getString(R.string.api_loading);
            pd.setMessage(msg);
            pd.setCancelable(false);
            new BaMarkAttendanceAsync(pd, this, "", response -> {
                if (response != null) {
                    parseJsonStringResponse(response);
                } else {
                    Util.showNoResponseFromServer(this);
                }
            }).execute();
        } else {
            String msg = context.getResources().getString(R.string.check_internet_connection);
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
        }
    }

    private void parseJsonStringResponse(String response) {
        JSONObject jObj = null;
        String branchLat = null;
        String branchLon = null;
        try {
            jObj = new JSONObject(response);
            String flag = jObj.getString("FLAG");
            String msg = jObj.getString("MESSAGE");

            if (flag.equals("ERROR")) {
                if(!Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "").equals("C")){
                    Toast.makeText(context, "MainMenu_VBA409- " + msg, Toast.LENGTH_SHORT).show();
                }
            } else {
                String isCompulsory = jObj.getString("COMPULSORY");
                String radius = jObj.getString("RADIUS");
                branchLat = jObj.getString("LAT");
                branchLon = jObj.getString("LONG");
                Log.d(TAG, "parseJsonStringResponse: ============>" + isCompulsory + ", " + radius);

                branchLat = (branchLat == null) ? "0.0" : branchLat;
                branchLon = (branchLon == null) ? "0.0" : branchLon;
//                branchLat = "28.499354";
//                branchLon = "76.989758";

                String inTime = jObj.optString("IN_TIME", "").trim();
                Log.d(TAG, "parseJsonStringResponse: IN_TIME=[" + inTime + "]");
                String[] inTimeParts = inTime.split(" ");
                // IN_TIME can come as "", "null" or without time part -> treat as attendance not marked
                if (inTime.isEmpty() || inTime.equalsIgnoreCase("null") || inTimeParts.length < 2) {
                    Util.saveStringPreferences(context, Util.PREFS_USER_START_DATE, DUMMY_DATE);
                    Util.saveStringPreferences(context, Util.PREFS_USER_START_TIME, DUMMY_TIME);
                } else {
                    Util.saveStringPreferences(context, Util.PREFS_USER_START_DATE, inTimeParts[0]);
                    Util.saveStringPreferences(context, Util.PREFS_USER_START_TIME, inTimeParts[1]);
                }
                Util.saveStringPreferences(this, Util.PREFS_GEOFENCE_MARK_ATTENDANCE_COMPULAORY, isCompulsory);
                Util.saveFloatPreferences(this, Util.PREFS_GEOFENCE_RADIUS, Float.valueOf(radius));
                Util.saveStringPreferences(context, Util.PREFS_SESSION_LAT, branchLat);
                Util.saveStringPreferences(context, Util.PREFS_SESSION_LON, branchLon);
                checkIfStartDayCompulsory();
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(context, "JSONException/MainMenu_VBA421: " + "Lat: "
                    + branchLat + ", Lon: " + branchLon + "\n" + e.getMessage(), Toast.LENGTH_LONG).show();
        } catch (NumberFormatException ex) {
            ex.printStackTrace();
            Toast.makeText(context, "NumberFormatException//MainMenu_VBA424: " + "Lat: "
                    + branchLat + ", Lon: " + branchLon + "\n" + ex.getMessage(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.getStackTrace();
            Toast.makeText(context, "Exception/MainMenu_VBA431: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        //// check cash deposit yes or not
        if(checkDepositFlag){
            checkBADeposit();
        }

        // Check if start day compulsory to proceed Attendance
        checkIfStartDayCompulsory();
        // Update notification according to flag
        //setBellMsgVisibility();

        // Push registration badge: refresh now and whenever the status changes.
        getSharedPreferences(com.tciexp.ba.fcm.DeviceTokenRegistrar.STATUS_PREFS, MODE_PRIVATE)
                .registerOnSharedPreferenceChangeListener(pushStatusListener);
        updatePushStatusBadge();
    }

    @Override
    protected void onPause() {
        super.onPause();
        getSharedPreferences(com.tciexp.ba.fcm.DeviceTokenRegistrar.STATUS_PREFS, MODE_PRIVATE)
                .unregisterOnSharedPreferenceChangeListener(pushStatusListener);
        if (pushDotPulse != null) {
            pushDotPulse.cancel();
            pushDotPulse = null;
        }
    }

    /**
     * Gives the shared footer (shortcut bar + version/IMEI line) a clean look on this screen only.
     * Done in code so the other screens that include the same footer layouts are not affected.
     */
    /** Hero header: avatar initials, greeting, name, branch and BA code. */
    private void fillHeroHeader() {
        try {
            String full = ba_name_det == null ? "" : ba_name_det.trim();   // e.g. "XRAJ / BA02315 / SUNIL KU - TESTER"
            String[] parts = full.split("\\s*/\\s*");
            String name = parts.length >= 3 ? parts[parts.length - 1] : full;
            String branch = brnch_name != null && !brnch_name.trim().isEmpty() ? brnch_name.trim()
                    : (parts.length >= 3 ? parts[0] : "");
            String code = ba_cde != null && !ba_cde.trim().isEmpty() ? ba_cde.trim()
                    : (parts.length >= 3 ? parts[1] : "");

            // "SUNIL KU - TESTER" -> name "Sunil Ku" + role pill "TESTER"
            String role = "";
            int dash = name.lastIndexOf(" - ");
            if (dash > 0) {
                role = name.substring(dash + 3).trim();
                name = name.substring(0, dash).trim();
            }
            ((TextView) findViewById(R.id.txt_hero_name)).setText(MainMenuAdapter.titleCase(name));
            TextView tvRole = (TextView) findViewById(R.id.txt_hero_role);
            tvRole.setText(role.toUpperCase(java.util.Locale.US));
            tvRole.setVisibility(role.isEmpty() ? View.GONE : View.VISIBLE);

            ((TextView) findViewById(R.id.txt_hero_branch)).setText(branch.isEmpty() ? "-" : branch);
            ((TextView) findViewById(R.id.txt_hero_code)).setText(code.isEmpty() ? "-" : code);
            ((TextView) findViewById(R.id.txt_hero_date)).setText(
                    new java.text.SimpleDateFormat("dd MMM", java.util.Locale.US).format(new java.util.Date()));

            StringBuilder ini = new StringBuilder();
            for (String w : name.replaceAll("[^A-Za-z ]", " ").trim().split("\\s+")) {
                if (!w.isEmpty() && ini.length() < 2) ini.append(Character.toUpperCase(w.charAt(0)));
            }
            ((TextView) findViewById(R.id.txt_hero_avatar)).setText(ini.length() > 0 ? ini.toString() : "BA");

            int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
            ((TextView) findViewById(R.id.txt_hero_greeting)).setText(
                    hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening");
        } catch (Exception e) {
            Log.w("MainMenu_VBA", "hero header skipped", e);
        }
    }

    private void styleMainMenuFooter() {
        try {
            // Footer shortcuts: each action has its own color in a soft circle (this screen only).
            //   {view id, icon, icon color, circle color}
            int[][] footerIcons = {
                    {R.id.main_consignment_tracking, R.drawable.ic_mm_search, 0xFF0B63A5, 0xFFE7F0F9}, // blue
                    {R.id.main_branch_locator, R.drawable.ic_mm_place, 0xFFDE3344, 0xFFFDEBED},       // red
                    {R.id.main_freight_calculator, R.drawable.ic_mm_receipt, 0xFFE07A10, 0xFFFFF1E0}, // orange
                    {R.id.customer_ref, R.drawable.ic_mm_people, 0xFF1F9254, 0xFFE3F5EA},            // green
                    {R.id.change_password, R.drawable.ic_mm_lock, 0xFF7A3FD1, 0xFFF0E8FD}};          // purple
            float dp = getResources().getDisplayMetrics().density;
            for (int[] fi : footerIcons) {
                ImageView iv = (ImageView) findViewById(fi[0]);
                if (iv == null) continue;
                iv.setImageResource(fi[1]);
                iv.setImageTintList(android.content.res.ColorStateList.valueOf(fi[2]));
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                android.graphics.drawable.GradientDrawable circle = new android.graphics.drawable.GradientDrawable();
                circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                circle.setColor(fi[3]);
                iv.setBackground(circle);
                int pad = (int) (8 * dp);
                iv.setPadding(pad, pad, pad, pad);
                ViewGroup.LayoutParams lp = iv.getLayoutParams();
                lp.width = (int) (38 * dp);
                lp.height = (int) (38 * dp);
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ((ViewGroup.MarginLayoutParams) lp).topMargin = (int) (7 * dp);
                    ((ViewGroup.MarginLayoutParams) lp).bottomMargin = (int) (3 * dp);
                }
                iv.setLayoutParams(lp);
            }
            View bar = findViewById(R.id.layout_footer_menu);
            if (bar instanceof ViewGroup) {
                bar.setBackgroundColor(0xFFFFFFFF);
                bar.setElevation(8 * getResources().getDisplayMetrics().density);
                tintFooterLabels((ViewGroup) bar);
            }
            View footer = findViewById(R.id.footer1);
            if (footer != null) footer.setBackgroundColor(0xFFFFFFFF);
            TextView version = (TextView) findViewById(R.id.tv_version);
            if (version != null) {
                version.setTextColor(0xFF6B7A90);
                version.setTypeface(android.graphics.Typeface.DEFAULT);
            }
            if (showImeiSimNo != null) {
                showImeiSimNo.setTextColor(0xFF9AA5B8);
                showImeiSimNo.setTextSize(10);
                showImeiSimNo.setPadding(0, 0, 0, (int) (4 * getResources().getDisplayMetrics().density));
            }
        } catch (Exception e) {
            Log.w("MainMenu_VBA", "footer styling skipped", e);
        }
    }

    private void tintFooterLabels(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ViewGroup) {
                tintFooterLabels((ViewGroup) child);
            } else if (child instanceof TextView) {
                ((TextView) child).setTextColor(0xFF4A5568);
            } else if (child.getClass() == View.class) {
                child.setBackgroundColor(0xFFEEF1F6); // separators
            }
        }
    }

    // ---------------- Push notification (FCM) registration badge ----------------

    private ImageView txtPushStatus;

    /** Refreshes the open push status popup (if any) when the status changes. */
    private Runnable pushDialogRefresh;

    /** Kept as a field: SharedPreferences holds listeners weakly. */
    private final android.content.SharedPreferences.OnSharedPreferenceChangeListener pushStatusListener =
            (prefs, key) -> {
                updatePushStatusBadge();
                if (pushDialogRefresh != null) pushDialogRefresh.run();
            };

    private String loggedInMobile() {
        return Util.getStringPreferences(this, Util.PREFS_SESSION_MOBILE_NO, "");
    }

    private void setupPushStatusBadge() {
        txtPushStatus = (ImageView) findViewById(R.id.txt_push_status);
        if (txtPushStatus == null) return;
        txtPushStatus.setOnClickListener(v -> showPushStatusDialog());
        // Not registered yet (or failed earlier): try once when the main menu opens.
        com.tciexp.ba.fcm.DeviceTokenRegistrar.Status s =
                com.tciexp.ba.fcm.DeviceTokenRegistrar.getStatus(this, loggedInMobile());
        if (!com.tciexp.ba.fcm.DeviceTokenRegistrar.STATUS_REGISTERED.equals(s.status)
                && !com.tciexp.ba.fcm.DeviceTokenRegistrar.STATUS_PENDING.equals(s.status)
                && !loggedInMobile().isEmpty()) {
            com.tciexp.ba.fcm.DeviceTokenRegistrar.register(this, loggedInMobile());
        }
    }

    private android.animation.ObjectAnimator pushDotPulse;

    /**
     * Firebase push status badge on the bell:
     * green gradient + check = registered, blue gradient + spinning sync = registering,
     * red gradient + alert = not registered.
     */
    private void updatePushStatusBadge() {
        if (txtPushStatus == null) return;
        String status = com.tciexp.ba.fcm.DeviceTokenRegistrar.getStatus(this, loggedInMobile()).status;
        int top, bottom, icon;
        String label;
        boolean pending = false;
        if (com.tciexp.ba.fcm.DeviceTokenRegistrar.STATUS_REGISTERED.equals(status)) {
            top = 0xFF34C76F; bottom = 0xFF1C9A50; icon = R.drawable.ic_push_ok;
            label = "registered";
        } else if (com.tciexp.ba.fcm.DeviceTokenRegistrar.STATUS_PENDING.equals(status)) {
            top = 0xFF3A8EE6; bottom = 0xFF0B63A5; icon = R.drawable.ic_mm_sync;
            label = "registering";
            pending = true;
        } else {
            top = 0xFFF2575F; bottom = 0xFFD12A3A; icon = R.drawable.ic_push_alert;
            label = "not registered";
        }
        float dp = getResources().getDisplayMetrics().density;

        android.graphics.drawable.GradientDrawable circle = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bottom});
        circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        circle.setStroke(Math.round(2 * dp), 0xFFFFFFFF);
        txtPushStatus.setBackground(circle);
        txtPushStatus.setImageResource(icon);
        txtPushStatus.setImageTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
        txtPushStatus.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);
        txtPushStatus.setContentDescription("Push notifications " + label + ". Tap for details.");

        // Spin the sync icon while registering.
        if (pushDotPulse != null) {
            pushDotPulse.cancel();
            pushDotPulse = null;
        }
        txtPushStatus.setRotation(0f);
        txtPushStatus.setAlpha(1f);
        if (pending) {
            pushDotPulse = android.animation.ObjectAnimator.ofFloat(txtPushStatus, "rotation", 0f, -360f);
            pushDotPulse.setDuration(1100);
            pushDotPulse.setInterpolator(new android.view.animation.LinearInterpolator());
            pushDotPulse.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            pushDotPulse.start();
        } else {
            // Small pop when the status changes.
            txtPushStatus.setScaleX(0.6f);
            txtPushStatus.setScaleY(0.6f);
            txtPushStatus.animate().scaleX(1f).scaleY(1f).setDuration(220)
                    .setInterpolator(new android.view.animation.OvershootInterpolator()).start();
        }
    }

    private void showPushStatusDialog() {
        final android.app.Dialog dlg = new android.app.Dialog(this);
        dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dlg.setContentView(R.layout.dialog_push_status);
        if (dlg.getWindow() != null) {
            dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dlg.getWindow().setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.9f),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            dlg.getWindow().setDimAmount(0.55f);
        }
        final float dp = getResources().getDisplayMetrics().density;
        final View ring = dlg.findViewById(R.id.push_dlg_icon_ring);
        final ImageView icon = (ImageView) dlg.findViewById(R.id.push_dlg_icon);
        final TextView title = (TextView) dlg.findViewById(R.id.push_dlg_title);
        final TextView subtitle = (TextView) dlg.findViewById(R.id.push_dlg_subtitle);
        final TextView mobile = (TextView) dlg.findViewById(R.id.push_dlg_mobile);
        final TextView time = (TextView) dlg.findViewById(R.id.push_dlg_time);
        final TextView token = (TextView) dlg.findViewById(R.id.push_dlg_token);
        final TextView message = (TextView) dlg.findViewById(R.id.push_dlg_message);
        final TextView close = (TextView) dlg.findViewById(R.id.push_dlg_close);
        final TextView retry = (TextView) dlg.findViewById(R.id.push_dlg_retry);

        final Runnable bind = () -> {
            com.tciexp.ba.fcm.DeviceTokenRegistrar.Status st =
                    com.tciexp.ba.fcm.DeviceTokenRegistrar.getStatus(this, loggedInMobile());
            int strong, soft, msgBg, msgFg, iconRes;
            String t, sub;
            boolean registered = com.tciexp.ba.fcm.DeviceTokenRegistrar.STATUS_REGISTERED.equals(st.status);
            boolean pending = com.tciexp.ba.fcm.DeviceTokenRegistrar.STATUS_PENDING.equals(st.status);
            if (registered) {
                strong = 0xFF1C9A50; soft = 0xFFE3F5EA; msgBg = 0xFFEAF7EF; msgFg = 0xFF16723C;
                iconRes = R.drawable.ic_push_ok;
                t = "Notifications are on";
                sub = "This device will receive TCI Express alerts and messages.";
            } else if (pending) {
                strong = 0xFF0B63A5; soft = 0xFFE7F0F9; msgBg = 0xFFEEF4FB; msgFg = 0xFF0B4F86;
                iconRes = R.drawable.ic_mm_sync;
                t = "Registering\u2026";
                sub = "Connecting this device to TCI Express notifications.";
            } else {
                strong = 0xFFD12A3A; soft = 0xFFFDEBED; msgBg = 0xFFFFF1F2; msgFg = 0xFFA61E2C;
                iconRes = R.drawable.ic_push_alert;
                t = "Notifications are off";
                sub = "This device can't receive TCI Express alerts yet. Tap Retry to try again.";
            }

            // Icon: solid circle inside a soft halo ring.
            android.graphics.drawable.GradientDrawable halo = new android.graphics.drawable.GradientDrawable();
            halo.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            halo.setColor(soft);
            ring.setBackground(halo);
            android.graphics.drawable.GradientDrawable solid = new android.graphics.drawable.GradientDrawable();
            solid.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            solid.setColor(strong);
            icon.setBackground(solid);
            icon.setImageResource(iconRes);
            icon.setImageTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
            icon.animate().cancel();
            icon.setRotation(0f);
            if (pending) {
                icon.animate().rotationBy(-3600f).setDuration(11000)
                        .setInterpolator(new android.view.animation.LinearInterpolator()).start();
            }

            title.setText(t);
            subtitle.setText(sub);
            mobile.setText(st.mobile.isEmpty() ? loggedInMobile() : st.mobile);
            time.setText(st.time.isEmpty() ? "Never" : st.time);
            token.setText(st.token == null || st.token.isEmpty() ? "-" : st.token);

            // Server message, without the long Oracle help link.
            String msg = st.message == null ? "" : st.message
                    .replaceAll("https?://\\S+", "").replace("\r", " ").replace("\n", " ").trim();
            if (msg.isEmpty()) msg = registered ? "Registered successfully." : "No response from server yet.";
            android.graphics.drawable.GradientDrawable box = new android.graphics.drawable.GradientDrawable();
            box.setColor(msgBg);
            box.setCornerRadius(12 * dp);
            message.setBackground(box);
            message.setTextColor(msgFg);
            message.setText(msg);

            retry.setVisibility(registered ? View.GONE : View.VISIBLE);
            retry.setEnabled(!pending);
            retry.setAlpha(pending ? 0.6f : 1f);
            retry.setText(pending ? "Please wait\u2026" : "Retry");
            close.setText(registered ? "Done" : "Close");
        };
        bind.run();

        close.setOnClickListener(v -> dlg.dismiss());
        retry.setOnClickListener(v -> {
            if (loggedInMobile().isEmpty()) {
                Toast.makeText(this, "Mobile number not found, please log in again", Toast.LENGTH_LONG).show();
                return;
            }
            com.tciexp.ba.fcm.DeviceTokenRegistrar.register(this, loggedInMobile());
        });
        pushDialogRefresh = bind;
        dlg.setOnDismissListener(d -> {
            if (pushDialogRefresh == bind) pushDialogRefresh = null;
            icon.animate().cancel();
        });
        dlg.show();
    }

    private void setBellMsgVisibility() {
        if (Util.getBoolPreferences(this, Util.PREFS_BELL_MSG_COUNTER_INVISIBILE)) {
            mMsgCount.setVisibility(View.GONE);
            mMsgCount.setText("");
        }
    }

    private void checkIfStartDayCompulsory() {
        String isCompulsory = Util.getStringPreferences(this, Util.PREFS_GEOFENCE_MARK_ATTENDANCE_COMPULAORY,
                "N");
        String startTime = Util.getStringPreferences(this, Util.PREFS_USER_START_TIME, DUMMY_TIME);
        String startDate = Util.getStringPreferences(this, Util.PREFS_USER_START_DATE, DUMMY_DATE);
        Log.d(TAG, "checkIfStartDayCompulsory: isCompulsory=[" + isCompulsory + "], startDate=[" + startDate
                + "], startTime=[" + startTime + "], currentDate=[" + Util.mapsCurrentDate() + "]");
        if ("Y".equalsIgnoreCase(isCompulsory != null ? isCompulsory.trim() : "")) {
            Log.d(TAG, "checkIfStartDayCompulsory: compulsory=Y -> calling startDayToProceed()");
            startDayToProceed();
        } else {
            Log.d(TAG, "checkIfStartDayCompulsory: compulsory not Y -> attendance screen skipped");
        }
    }

    private void startDayToProceed() {
        String currentDate = Util.mapsCurrentDate();
        String startTime = Util.getStringPreferences(this,Util.PREFS_USER_START_TIME, DUMMY_TIME);
        String startDate = Util.getStringPreferences(this,Util.PREFS_USER_START_DATE, DUMMY_DATE);
            if (startTime.equals(DUMMY_TIME) && (!startDate.equals(currentDate))) {
//            Intent intent = new Intent(this, UserStartDayEndDayActivity.class);
            Log.d(TAG, "startDayToProceed: attendance not marked -> opening BaMarkAttendanceActivity");
            Intent intent = new Intent(this, BaMarkAttendanceActivity.class);
            startActivityForResult(intent, REQUEST_START_DAY_TO_PROCEED);
        } else {
            Log.d(TAG, "startDayToProceed: attendance already marked / condition false -> not opening");
        }
        Log.d("CHECK", "startTime=" + startTime + ", startDate=" + startDate + ", currentDate=" + currentDate);
    }

    private void syncPickupFormType() {
        boolean alreadySyncedPckup = Util.getBoolPreferences(this, Util.PREFS_PICKUP_TYPE_SAVED_FLAG);

        if (!alreadySyncedPckup) {
            String imeiNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
            String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
            String baBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
            String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE, "");
            new PickupOldNewAsync(this, imeiNo, simNo, baBrn, baCode, new DelegateStringResponse() {
                @Override
                public void apiResponse(String response) {
                    Log.d("MainMenu_VBA", "apiResponse: ====> " + response);
                    Util.saveStringPreferences(MainMenu_VBA.this, Util.PREFS_PICKUP_TYPE, response);
                    Util.saveBoolPreferences(MainMenu_VBA.this, Util.PREFS_PICKUP_TYPE_SAVED_FLAG, true);
                }

                @Override
                public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) {
                }
            }).execute();
        }
    }


    private void outscanOptionShow() {
        String imeiNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(this, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String baBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE, "");
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE, "");
        final String userType = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "");
        String version = Util.APP_VERSION;

        OutscanB2hOptionShowAsync async = new OutscanB2hOptionShowAsync(this,
                new DelegateStringResponse() {
                    @Override
                    public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) {
                        // Not needed
                    }

                    @Override
                    public void apiResponse(String response) {
                        if (response != null) {
                            try {
                                Log.d("response=>",response.toString());
                                JSONObject jObj = new JSONObject(response);
                                String flag = jObj.getString("FLAG");
                                if (flag.equalsIgnoreCase("OK")) {
                                    if (!userType.equalsIgnoreCase("V")) {
                                        String option = jObj.getString("OPTION_NAME");
                                        if (option != null) {
                                            menuList.add(option);
                                        } else {
                                            menuList.add("OUTSCAN BOOKING");
                                        }
                                        arrayAdapter.notifyDataSetChanged();
                                    }
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        } else {
                            String msg = getResources().getString(R.string.alert_msg_server_error);
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                imeiNo, simNo, baBrn, baCode, userType, version);
        async.execute();

    }

    private void alertBellMessages() {
        mBellMessage = (ImageButton) findViewById(R.id.ibtn_bell_msg);
        // Bell Messages
        mBellMessage.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                //String staff = Util.getStringPreferences(MainMenu_VBA.this, Util.PREFS_SESSION_BA_CODE_PICKUP, "");
                //String branch = Util.getStringPreferences(MainMenu_VBA.this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
                //String type = "B";  // Type - BA, Employee

               // new CheckBellMessagesAsync(staff, branch, type, MainMenu_VBA.this, "openActivity").execute();
                new GetMessageAlertData(MainMenu_VBA.this,brnch_name.toString(),ba_cde.toString(),"openActivity","BELL").execute();

            }
        });

        mMsgCount = (TextView) findViewById(R.id.txt_msg_count);
        mMsgCount.setVisibility(View.GONE);

        //String staff = Util.getStringPreferences(MainMenu_VBA.this, Util.PREFS_SESSION_BA_CODE_PICKUP, "");
        //String branch = Util.getStringPreferences(MainMenu_VBA.this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        //String type = "B";  // Type - BA, Employee
        //new CheckBellMessagesAsync(staff, branch, type, MainMenu_VBA.this, "").execute();
        new GetMessageAlertData(MainMenu_VBA.this,brnch_name.toString(),ba_cde.toString(),"","").execute();
    }

//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        if (resultCode == RESULT_OK) {
//            if (requestCode == REQUEST_START_DAY_TO_PROCEED) {
//                String startTime = Util.getStringPreferences(this, Util.PREFS_USER_START_TIME, "");
//                if (startTime.isEmpty()) {
//                    finish();
//                }
//            }
//        }
//        super.onActivityResult(requestCode, resultCode, data);
//    }



    public boolean onCreateOptionsMenu(Menu menu) {

        menu.add(ba_name_det.toString()).setShowAsAction(1);
        // Log.d("Err", tableRow.getProperty(0).toString());

        return true;
    }

    private void findViewsById() {
        mainlist = findViewById(R.id.rs_listViewid_011);
        splitSync = findViewById(R.id.ib_manual_sync);
        splitSync.setVisibility(View.VISIBLE);
        splitSync.setOnClickListener(v -> startDayEndDayUser());
//        splitSync.setOnClickListener(v -> startGeofencingActivity());
    }

/*    private void startGeofencingActivity() {
//        Intent intent = new Intent(this, GeofencingActivity.class);
        Intent intent = new Intent(this, GeofenceActivity.class);
        startActivity(intent);
    }*/

    private void startDayEndDayUser() {
//        Intent intent = new Intent(this, UserStartDayEndDayActivity.class);
        Intent intent = new Intent(this, BaMarkAttendanceActivity.class);
        startActivity(intent);
    }

    private void showSplitSyncOptions() {
//        Intent intent = new Intent(this, InputBodBranchCodeActivity.class);
        Intent intent = new Intent(this, SplitSyncDialogActivity.class);
        startActivity(intent);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                MainMenu_VBA.this.finish();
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

    private boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo ni = cm.getActiveNetworkInfo();
        if (ni == null) {
            // There are no active networks.
            return false;
        } else
            return true;
    }

/*    public class AsyncTaskRunner extends AsyncTask<String, String, ArrayList<String>> {
        //String URL_Main_Menu = "http://210.210.3.65/BA_WebService/service.asmx";
        //  String URL_Main_Menu_Test="http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "AppMainMenu";
        //  private ArrayList<String> resp;
        public ProgressDialog dialog;
        public ArrayList<String> values;

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            //simplifiedList=new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            publishProgress("MAIN MENU"); // Calls onProgressUpdate()
            try {
                // SoapEnvelop.VER11 is SOAP Version 1.1 constant
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                PropertyInfo pi = new PropertyInfo();
                pi.setName("MenuType"); //a is the parameter which is in webservice
                pi.setValue("MAINMENU");//here a is the value which is passed to the parametr
                pi.setType(String.class);
                request.addProperty(pi);

                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                //ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    SoapObject result = (SoapObject) envelop.bodyIn;
                    SoapObject array = (SoapObject) result.getProperty(0);// this is -->anyType //property 0

                    Log.d("Main Menu", array.toString());
                    for (int i = 0; i < array.getPropertyCount(); i++) {
                        simplifiedList.add(array.getProperty(i).toString());
                        Log.d("Simpl", simplifiedList.toString());
                    }

                    //String value1= array .getProperty(0).toString();// this is--> //   property 0 [0]  ;
                    //String value2= array .getProperty(1).toString();
                    //String value3= array .getProperty(2).toString();
                    //String value4= array .getProperty(3).toString();
                    //String value5= array .getProperty(4).toString();

                    //simplifiedList.add(value1);
                    //simplifiedList.add(value2);
                    //simplifiedList.add(value3);
                    //simplifiedList.add(value4);
                    //simplifiedList.add(value5);


                } catch (XmlPullParserException e) {
                    e.printStackTrace();
                    Log.e("ERRR11", e.getMessage());
//   			         AlertDialog.Builder builder1 = new AlertDialog.Builder(context);
//			    	 builder1.setMessage(e.toString());
//		             builder1.setCancelable(true);
//		             builder1.setPositiveButton("OK",
//		                new DialogInterface.OnClickListener() 
//		               {
//		                public void onClick(DialogInterface dialog, int id) 
//		                {
//		                	 dialog.cancel();
//		                	MainMenu_VBA.this.finish();  
//		                   
//		                }
//		            });
//		           
//
//		            AlertDialog alert11 = builder1.create();
//		            alert11.show(); 
                }
            } catch (Exception e) {
                e.printStackTrace();
                Log.e("ERRR", e.getMessage());
//   				AlertDialog.Builder builder1 = new AlertDialog.Builder(context);
//		    	 builder1.setMessage(e.toString());
//	             builder1.setCancelable(true);
//	             builder1.setPositiveButton("OK",
//	                new DialogInterface.OnClickListener() 
//	               {
//	                public void onClick(DialogInterface dialog, int id) 
//	                {
//	                	 dialog.cancel();
//	                	MainMenu_VBA.this.finish();  
//	                   
//	                }
//	            });


//	            AlertDialog alert11 = builder1.create();
//	            alert11.show(); 
//   				   //resp = e.getMessage();
            }
            return simplifiedList;
        }


        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();

            arrayAdapter = new MainMenuAdapter(MainMenu_VBA.this, simplifiedList);

            mainlist.setAdapter(arrayAdapter);

            mainlist.setChoiceMode(ListView.CHOICE_MODE_SINGLE);


        }


        @Override
        protected void onProgressUpdate(String... text) {

        }


    }*/

    @Override
    public void onBackPressed() {
        backButtonHandler();
    }

    private void backButtonHandler() {
        //Log.d("backBtn:: ==> ", "backButtonHandler: " + Util.currentDate());

        AlertDialog.Builder alertDialog = new AlertDialog.Builder(context);
        // Setting Dialog Title
        alertDialog.setTitle("Logout?");
        // Setting Dialog Message
        alertDialog.setMessage("Are you sure you want to leave the Application ?");
        // Setting Icon to Dialog
        alertDialog.setIcon(R.drawable.logout);
        // Setting Negative "NO" Button
        alertDialog.setNegativeButton("Exit",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(MainMenu_VBA.this, BA_Login.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        intent.putExtra("userLogoutChoice", "exit");
                        startActivity(intent);
                    }
                });
        alertDialog.setNeutralButton("No",
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Write your code here to invoke NO event
                        dialog.cancel();
                    }
                });
        // Setting Positive "Yes" Buttonh
        alertDialog.setPositiveButton("Yes",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // NOTE:: Clear session as user chose to Logout
                        Util.saveStringPreferences(context, Util.PREFS_SESSION_DATE, "");
                        //android.os.Process.killProcess(android.os.Process.myPid());
                        //finish();
                        Intent intent = new Intent(MainMenu_VBA.this, BA_Login.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        intent.putExtra("baname", Util.getStringPreferences(context, Util.PREFS_SESSION_USER_DETAILS_MIUI, ""));
                        startActivity(intent);
                    }
                });
        // Showing Alert Message
        alertDialog.show();
    }

    private void showYoutubeDialog() {

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_youtube_player);
        dialog.setCancelable(true);

        WebView webView = dialog.findViewById(R.id.webViewYoutube);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.setWebChromeClient(new WebChromeClient());

        String videoId = "7o3M-nzV4oY";

        String html = "<html><body style='margin:0;padding:0;'>"
                + "<iframe width='100%' height='100%' "
                + "src='https://www.youtube.com/embed/" + videoId + "?autoplay=1' "
                + "frameborder='0' allowfullscreen></iframe>"
                + "</body></html>";

        webView.loadData(html, "text/html", "utf-8");

        dialog.show();
    }





    public static class FodToBodAsync extends AsyncTask<Void, Void, String> {
        private String METHOD = MethodsConstants.METHOD_GET_FOD_BOD;
        private String URL;
        private String NAMESPACE = Util.NameSpace();
        private WeakReference<ReportMenu> activity;
        //        private WeakReference<MainMenu_VBA> activity;
        private String branch, baCode, frmDate, toDate, baName;

        public FodToBodAsync(ReportMenu activity, String baName, String branch, String baCode, String frmDate, String toDate) {
            this.branch = branch;
            this.baName = baName;
            this.baCode = baCode;
            this.frmDate = frmDate;
            this.toDate = toDate;
            this.activity = new WeakReference<>(activity);

            URL = Util.TestURL(activity);
        }

        @Override
        protected void onPreExecute() {
            pd = new ProgressDialog(activity.get());
            pd.setMessage("Loading.Please wait");
            pd.setCancelable(false);
            pd.show();
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(Void... voids) {
            CRMSoapCall soapCall = new CRMSoapCall();
            HashMap<String, String> param = new HashMap<>();
            param.put("branch", branch);
            param.put("bacode", baCode);
            param.put("frmdate", frmDate);
            param.put("todate", toDate);
            return soapCall.SoapCallingSTR(URL, METHOD, NAMESPACE, param);
        }

        @Override
        protected void onPostExecute(String res) {
            ReportMenu activityRef = activity.get();
            if (activityRef == null) {
                return;
            }
            pd.dismiss();
            if (res != null) {
                try {
                    JSONObject jsonObject = new JSONObject(res);
                    String status = jsonObject.getString("FLAG");
                    if (status.equals("NOTOK")) {
                        Toast.makeText(activityRef, "No record exits", Toast.LENGTH_SHORT).show();
                    } else if (status.equals("SUCCESS")) {
                        ArrayList<FodToBodDocketsModel> fodBodList = new ArrayList<>();

                        String finalResp = jsonObject.getString("FINAL");
                        JSONArray jArr = new JSONArray(finalResp);
                        int noOfRecords = jArr.length();

                        for (int i = 0; i < noOfRecords; i++) {
                            JSONObject jObj = jArr.getJSONObject(i);
                            String dwbNo = jObj.getString("dwb_no");
                            String bkgDate = jObj.getString("bkg_dt");
                            String dlyBrn = jObj.getString("dly_brn");
                            String cnorName = jObj.getString("cnor_name");
                            String cneeName = jObj.getString("cnee_name");
                            String totFrt = jObj.getString("tot_freight");
                            String baCommission = jObj.getString("ba_commission");

                            FodToBodDocketsModel model = new FodToBodDocketsModel(dwbNo, bkgDate,
                                    dlyBrn, cnorName, cneeName, totFrt, baCommission);
                            fodBodList.add(model);
                        }
                        if (fodBodList.isEmpty()) {
                            Toast.makeText(activityRef, "Empty list.No item to show", Toast.LENGTH_SHORT).show();
                        } else {
                            Intent intent = new Intent(activityRef, FodToBodListviewActivity.class);
                            intent.putExtra("baName", baName);
                            intent.putExtra("fodBodList", fodBodList);
                            activityRef.startActivity(intent);
                        }
                    } else {
                        Toast.makeText(activityRef, "An error Ocuured", Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    String msg = activityRef.getResources().getString(R.string.alert_someting_wrong);
                    Toast.makeText(activityRef, "", Toast.LENGTH_SHORT).show();
                }
            } else {
                String msg = activityRef.getResources().getString(R.string.alert_msg_server_error);
                Toast.makeText(activityRef, msg, Toast.LENGTH_SHORT).show();
            }
            super.onPostExecute(res);
        }
    }

    /**
     * Bell Alerts messages Async
     */

    /*static class CheckBellMessagesAsync extends AsyncTask<Void, Void, ArrayList<ArrayList<NameValueModel>>> {
        String StringUrl = "";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_BELL_MSGS_ALERT;
        Exception error = null;
        String IS_SUCCESS = "";
        String ERROR_MSG = "";
        String BOX_SCAN_FLAG = "";
        private ProgressDialog pd;
        private String staffCode, branch, type, flagOpenActivity;
        private WeakReference<MainMenu_VBA> ref;

        // Compulsory => bkgBrn, dlyBrn, pincode, cgdWt, BASIS, tbbFlag


        public CheckBellMessagesAsync(String staffCode, String branch, String type,
                                      MainMenu_VBA activity, String flagOpenActivity) {
            this.staffCode = staffCode;
            this.branch = branch;
            this.type = type;
            this.ref = new WeakReference<MainMenu_VBA>(activity);
            this.flagOpenActivity = flagOpenActivity;

            StringUrl = Util.TestURL(activity);
        }


        @Override
        protected void onPreExecute() {
            pd = new ProgressDialog(ref.get());
            pd.setCancelable(false);
            pd.setMessage("Loading..Please wait");
            pd.show();
        }

        @Override
        protected ArrayList<ArrayList<NameValueModel>> doInBackground(Void... params) {
            ArrayList<ArrayList<NameValueModel>> resultList = new ArrayList<>();

            ArrayList<HashMap<String, String>> result = new ArrayList<>();
            try {
                HashMap<String, String> param = new HashMap<>();
                param.put("staff", staffCode);
                param.put("branch", branch);
                param.put("type", type);

                CRMSoapCall request = new CRMSoapCall();
                String responseStr = request.SoapCallingSTR(StringUrl, METHOD, NAMESPACE, param);

                ///////////////////////////////
                JSONObject respObj = new JSONObject(responseStr);
                IS_SUCCESS = respObj.getString("FLAG");
                 String respStr = respObj.getString("FINAL");
                msgCount = respObj.getInt("MESSAGE_COUNT");
                int columnsCount = respObj.getInt("COLUMN_COUNT");
                BOX_SCAN_FLAG = respObj.getString("BOX_SCAN_FLAG");

                // Check if contains JsonArray
                if (!respStr.contains("[")) {
                    ERROR_MSG = respStr;
                    return resultList;
                }

                JSONArray resultArr = new JSONArray(respStr);
               // Log.d(TAG, "doInBackground: ====> " + respStr);
                int len = resultArr.length();
                int count = 0;
                for (int i = 0; i < len; i++) {

//                    int seperator = resultObj.getInt("SEP");

                    ArrayList<NameValueModel> messageContents = new ArrayList<>();

                    // Size limit according to No. of columns
                    for (int j = 0; j < columnsCount; j++) {
                        if (count == len) {
                            break;
                        }

                        JSONObject resultObj = resultArr.getJSONObject(count);

                        String key = resultObj.getString("NAME");
                        String val = resultObj.getString("VALUE");
                        NameValueModel model = new NameValueModel(key, val);
                        messageContents.add(model);

                        count++;
                    }

                    i = count;
                    resultList.add(messageContents);
                }
            } catch (Exception e) {
                e.printStackTrace();
                error = e;
            }
            return resultList;
        }

        @Override
        protected void onPostExecute(ArrayList<ArrayList<NameValueModel>> result) {
            Context context = ref.get();

            if (pd != null) {
                pd.dismiss();
            }
            if (result != null) {
                if (error == null) {
//                    new FreightAlertAdapter(((Activity) context), result);
//                    alertFreightDocketDtls(result);

                    // SHOWING BOX SCAN FLAG
                    // ONLY FOR BA ; NOT FOR VENDOR
                    *//*if (!userType.equals("V")) {
                        if (!BOX_SCAN_FLAG.equals("Y")) {
//                        arrayAdapter = new MainMenuAdapter(MainMenu_VBA.this, menuList);
//                        mainlist.setAdapter(arrayAdapter);

                            arrayAdapter = null;
                            mainlist.setAdapter(null);

                            menuList = null;
                            menuList = new ArrayList<>();
                            menuList.add("DATA SYNC");
                            menuList.add("TRANSACTION");
                            menuList.add("REPORT");
                            menuList.add("LOCATION DATA");
                            menuList.add("DLY PERFORMANCE");
                            menuList.add("BOX SCAN / PRINT");
                            menuList.add("PICKUP REQUEST");
                            menuList.add("CUSTOMER LOCATION");
                            menuList.add("DAMAGE DOCKET ENTRY");

                            arrayAdapter = new MainMenuAdapter(context, menuList);
                            arrayAdapter.notifyDataSetChanged();
                            mainlist.setAdapter(arrayAdapter);
                        } else {
                            arrayAdapter = null;
                            mainlist.setAdapter(null);
                            menuList = null;
                            menuList = new ArrayList<>();
                            menuList.add("DATA SYNC");
                            menuList.add("TRANSACTION");
                            menuList.add("REPORT");
                            menuList.add("LOCATION DATA");
                            menuList.add("DLY PERFORMANCE");
                            menuList.add("BOX SCAN / PRINT");
                            menuList.add("PICKUP REQUEST");
                            menuList.add("CUSTOMER LOCATION");
                            menuList.add("DAMAGE DOCKET ENTRY");

                            arrayAdapter = new MainMenuAdapter(context, menuList);
                            arrayAdapter.notifyDataSetChanged();
                            mainlist.setAdapter(arrayAdapter);
                        }
                    }*//*

                    if (msgCount != 0) {
                        if (Util.getBoolPreferences(context, Util.PREFS_BELL_MSG_COUNTER_INVISIBILE)) {
                            mMsgCount.setVisibility(View.GONE);
                            mMsgCount.setText("");
                        } else {
                            mMsgCount.setVisibility(View.VISIBLE);
                            mMsgCount.setText(new StringBuilder().append(msgCount));
                        }
                    }

                    if (!IS_SUCCESS.equals("SUCCESS")) {
                        mMsgCount.setVisibility(View.GONE);
                        if (!flagOpenActivity.isEmpty()) {
                            Toast.makeText(context, ERROR_MSG, Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        if (!flagOpenActivity.isEmpty()) {
                            Intent bellMsgs = new Intent(context, BellMessagesActivity.class);
//                        bellMsgs.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            bellMsgs.putExtra("result", result);
                            bellMsgs.putExtra("msgCount", msgCount);
                            ((Activity) context).startActivity(bellMsgs);
                        }
                    }
                } else {
                    String msg = context.getResources().getString(R.string.alert_someting_wrong);
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                }

//                    String status = resultArr.getString("SUCCESS");
//                    if (status.equals("TRUE")) {
//
//                    } else {
//
//                    }
            } else {
                String msg = context.getResources().getString(R.string.alert_msg_server_error);
                Util.showAlertMessage(context, "", msg, 0);
            }
        }
    }*/

    public class GetMessageAlertData extends AsyncTask<Void, Void, String> {
        private ProgressDialog progressDialog;
        private String branchCode;
        private String dlyba;
        private WeakReference<Activity> ref;
        private String flagOpenActivity;
        private String flagBELLOpen;

        public GetMessageAlertData(Activity activity ,String dly_brn,String dly_ba,String flagOpenActivity, String flagBELL) {
            this.branchCode = dly_brn;
            this.dlyba = dly_ba;
            this.flagOpenActivity = flagOpenActivity;
            this.ref = new WeakReference<>(activity);
            this.flagBELLOpen = flagBELL;
        }

        @Override
        protected void onPreExecute() {
            progressDialog = new ProgressDialog(ref.get());
            progressDialog.setCancelable(false);
            progressDialog.setMessage("Please wait...");
            progressDialog.show();
        }

        @Override
        protected String doInBackground(Void... params) {

            String response = null;
            try {
                String url = Util.TestURL(ref.get());
                String method = MethodsConstants.METHOD_BELL_BA_Alert_Html;
                String nameSpace = Util.NameSpace();
                HashMap<String, String> inputParams = new HashMap<>();
                inputParams.put("imei_no", Util.getStringPreferences(ref.get(), Util.PREFS_IMEI, ""));
                inputParams.put("sim_no", Util.getStringPreferences(ref.get(), Util.PREFS_SIMID, ""));
                inputParams.put("dly_brn", branchCode);
                inputParams.put("dly_ba", dlyba);
                inputParams.put("bkg_brn", Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));
                inputParams.put("bkg_ba", Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BA_CODE_PICKUP, ""));
                inputParams.put("user_type", Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_USER_TYPE, ""));
                inputParams.put("alert", flagBELLOpen);


                Log.d(TAG, inputParams.toString());
                CRMSoapCall crmSoapCall = new CRMSoapCall();
                response = crmSoapCall.SoapCallingSTR(url, method, nameSpace, inputParams);
            } catch (Exception e) {
             //   e.printStackTrace();
            }
            return response;
        }

        @Override
        protected void onPostExecute(String response) {
            progressDialog.dismiss();
            try {
                if (response != null) {
                    //Log.d(TAG, "onPostExecute: " + response);
                    JSONObject resposeObj = new JSONObject(response);
                    String msg = resposeObj.getString("MESSAGE");
                    if (msg.equals("OK")) {
                        if(flagBELLOpen.equals("BELL")){
                             htmlDataForAlert = resposeObj.getString("HTML");
                        }else {
                            htmlDataForPopupAlert = resposeObj.getString("HTML");
                        }
                        alertMsgCount = resposeObj.getInt("CPCL_PRINT");

                        if (alertMsgCount != 0) {
                           /* if (Util.getBoolPreferences(ref.get(), Util.PREFS_BELL_MSG_COUNTER_INVISIBILE)) {
                                mMsgCount.setVisibility(View.GONE);
                                mMsgCount.setText("");
                            } else {*/
                                mMsgCount.setVisibility(View.VISIBLE);
                                mMsgCount.setText(new StringBuilder().append(alertMsgCount));
                                Util.saveBoolPreferences(ref.get(), Util.PREFS_BELL_MSG_COUNTER_INVISIBILE, false);
                            //}
                        }
                        if(flagOpenActivity.equals("openActivity") && alertMsgCount != 0){
                            Intent bellMsgs = new Intent(ref.get(), BellMessagesActivity.class);
                            bellMsgs.putExtra("result", htmlDataForAlert);
                            bellMsgs.putExtra("msgCount", alertMsgCount);
                            ref.get().startActivity(bellMsgs);
                        }else {
                            if(!flagBELLOpen.equals("BELL")){
                                showDialog(ref.get(),htmlDataForPopupAlert);
                            }
                        }
                    } else {
                        mMsgCount.setVisibility(View.GONE);
                        Toast.makeText(ref.get(), msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ref.get(), "No response", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
               // e.printStackTrace();
            }
        }
    }



    @Override
    protected void onDestroy() {
        if (pd != null)
            pd.dismiss();
        super.onDestroy();

    }

    @Override
    protected void onStart() {
        super.onStart();
        // check login date
        Handler handler=new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if(Util.checkLoginSession(MainMenu_VBA.this)){
                    return;
                }
            }
        },1000);
        //Log.e("Start:","Start flag");

    }


    public void showDialog(Context context, String data) {
        if(data != null){
            dialogPopupAlert = new Dialog(context);
            dialogPopupAlert.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialogPopupAlert.setContentView(R.layout.main_activity_popup_alert);
            dialogPopupAlert.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            final WebView loadHtmlData = dialogPopupAlert.findViewById(R.id.loadHtmlData);
            loadHtmlData.getSettings().setBuiltInZoomControls(true);
            loadHtmlData.loadDataWithBaseURL(null,data, "text/HTML", "UTF-8",null);
            dialogPopupAlert.show();
        }
    }

    public void showDialogForAlert(Context context, String data) {
        if (data != null) {
            dialogPopupAlert = new Dialog(context);
            dialogPopupAlert.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialogPopupAlert.setContentView(R.layout.main_activity_popup_alert);
            dialogPopupAlert.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

            final WebView loadHtmlData = dialogPopupAlert.findViewById(R.id.loadHtmlData);
            loadHtmlData.getSettings().setJavaScriptEnabled(true);
            loadHtmlData.getSettings().setBuiltInZoomControls(true);

            // Modify HTML to make the text clickable
            String modifiedHtml = data.replace("Please click Here",
                    "<a href='custom_scheme://navigate'>Please click Here</a>");

            // Set a WebViewClient to handle custom link clicks
            loadHtmlData.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    String url = request.getUrl().toString();
                    if (url.startsWith("custom_scheme://navigate")) {
                        // Open the desired activity
//                        Intent intent = new Intent(context, YourTargetActivity.class);
//                        context.startActivity(intent);
                        return true; // Indicate that we've handled the link
                    }
                    return super.shouldOverrideUrlLoading(view, request);
                }

                @Override
                @SuppressWarnings("deprecation")
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    // For older Android versions
                    if (url.startsWith("custom_scheme://navigate")) {
//                        Intent intent = new Intent(context, YourTargetActivity.class);
//                        context.startActivity(intent);
                        return true;
                    }
                    return super.shouldOverrideUrlLoading(view, url);
                }
            });

            // Load the modified HTML content into the WebView
            loadHtmlData.loadDataWithBaseURL(null, modifiedHtml, "text/html", "UTF-8", null);

            dialogPopupAlert.show();
        }
    }



    private void deleteAKPFile(){
        try{
            File sdcard1 = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File file = new File(sdcard1, "tci_exp_ba.apk");
            if(file.exists()){
                file.delete();
            }
        }catch (Exception e){
           Log.d("error=>",e.getMessage().toString());
        }
    }

    private void checkBADeposit(){
        new CheckCashChequeDepositInBASync(MainMenu_VBA.this, new StringResponseAsync() {
            @Override
            public void onApiResult(String result) {
               CashChequeDepositFlag = result;
               if(CashChequeDepositFlag.equals("VALID")){
                   checkDepositFlag=true;
               }
               //Log.d("result=>",result);
            }
        }).execute();
    }



}