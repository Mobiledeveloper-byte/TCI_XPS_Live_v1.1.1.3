package com.tciexp.ba.tcixps.delevery;

import java.nio.channels.AsynchronousCloseException;
import java.util.ArrayList;
import java.util.Random;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.util.Util;

import com.tciexp.ba.R;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.ActionBar.LayoutParams;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.telephony.TelephonyManager;
import android.text.InputFilter;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.PasswordTransformationMethod;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnFocusChangeListener;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.RadioGroup.OnCheckedChangeListener;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

public class UserRegistration_Page extends Activity {
    private static final String TAG = "UserRegistration_Page";

    EditText imeino, simno, ba_pancard, baname, bamobile, bacode, branchcode, pass, conpass,
            ba_name, etYourName;
    String tmp1, tmp2, tmp3, tmp4, tmp5, tmp6, tmp7, tmp8, tmp9, tmp10;
    Button btn, cancelbutton, btStaffOk;
    SoapObject responseBodyRaw, responseBody, table, tableRow;
    String d1, d2, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15, d16, d17, d18;
    public static String d3;
    String br;
    String panr;
    String message_appr;
    String pan;
    SoapObject result, array;
    String verify_pan;
    String numeral;
    public ArrayList<String> simplifiedList = new ArrayList<String>();
    Context context;
    SoapObject resultSoap = null;
    SoapObject resistrationdetail = null;
    public String simId, tnumber, Imei;
    private String ALPHA_NUM = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    String Verify;
    int min = 103;
    int max = 80;
    int randomInt = 0;
    static String phNo;
    ProgressDialog progress;
    static Boolean wasMyOwnNumber;
    static Boolean workDone;
    final static int SMS_ROUNDTRIP_TIMOUT = 30000;
    WebView weburl;
    String ba_cust_name, ba_cust_code, vndrBranch = "";
    LinearLayout panlayout, branchlayout, mobilelayout, passlayout, confpasslayout, submitlayout,
            showpass, llYourName;
    String msz1, msz2, msz3, msz4, mszsendto;
    RadioGroup registrationgrp;
    TextView tv1, showImeiSimNo;
    String a, b;
    private final int REQUEST_PENDING_LOCATION = 0;
    //String StringUrl="http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";//live url
    String StringUrl = "";

    // String StringUrl="http://210.210.3.65/Android_Mobile_Application_Testing_Live/Service.asmx";
    @SuppressLint("NewApi")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.registeration_ba_vendor_brn);

        StringUrl = Util.TestURL(this);//test url

        Button gps = (Button) findViewById(R.id.gps);
        gps.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        context = this;

        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
        getActionBar().setDisplayHomeAsUpEnabled(true);

        TelephonyManager tManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            Imei = Util.imeiQ(this);
            simId = Util.imeiQ(this);
        } else {

//            dev
            simId = tManager.getSimSerialNumber();
            tnumber = tManager.getLine1Number();
            Imei = tManager.getDeviceId();



//             else {
//                simId = tManager.getSimSerialNumber();
//                tnumber = tManager.getLine1Number();
//                Imei = tManager.getDeviceId();

        }
        showImeiSimNo = (TextView) findViewById(R.id.showImeiSimNo);

        String safeImei = (Imei == null) ? "NA" : Imei.toUpperCase();
        String safeSim  = (simId == null) ? "NA" : simId.toUpperCase();

        showImeiSimNo.setText(safeImei + "/" + safeSim);
        // HARDCODED TELEPHONY
//        simId = Util.HARDCODE_SIM;
//        tnumber = Util.HARDCODE_TNUM;
//        Imei = Util.HARDCODE_IMEI;

        // Save imei to persistant storage
        Util.saveStringPreferences(context, Util.PREFS_IMEI, Imei);

        wasMyOwnNumber = false;
        workDone = false;

        btn = (Button) findViewById(R.id.conf_1);
        cancelbutton = (Button) findViewById(R.id.conf_2);
        btStaffOk = (Button) findViewById(R.id.bt_staff_ok);
        imeino = (EditText) findViewById(R.id.editText1_ba_imei);
        simno = (EditText) findViewById(R.id.editText1_ba_sim);
        ba_pancard = (EditText) findViewById(R.id.panno101);
        weburl = (WebView) findViewById(R.id.web_rahul_1);
        weburl.getSettings().setJavaScriptEnabled(true);
        bamobile = (EditText) findViewById(R.id.editText1_ba_mobile);
        final CheckBox cb = (CheckBox) findViewById(R.id.checkbox_password);
        //LinearLayout panlayout,branchlayout,mobilelayout,passlayout,confpasslayout,submitlayout;
        tv1 = (TextView) findViewById(R.id.tba_3);
        panlayout = (LinearLayout) findViewById(R.id.ll_regis_103);
        branchlayout = (LinearLayout) findViewById(R.id.ll_regis_104);
        mobilelayout = (LinearLayout) findViewById(R.id.ll_regis_105);
        passlayout = (LinearLayout) findViewById(R.id.ll_regis_106);
        confpasslayout = (LinearLayout) findViewById(R.id.ll_regis_107);
        submitlayout = (LinearLayout) findViewById(R.id.ll_regis_108);
        showpass = (LinearLayout) findViewById(R.id.ll_regis_checkshowpass);
        llYourName = findViewById(R.id.ll_your_name);
        registrationgrp = (RadioGroup) findViewById(R.id.radioSex_regis_101);
        //bacode=(EditText)findViewById(R.id.editText1_ba_code);

        branchcode = (EditText) findViewById(R.id.editText1_ba_branchcode);
        etYourName = findViewById(R.id.et_your_name);
        branchcode.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (numeral.equalsIgnoreCase("V") || numeral.equalsIgnoreCase("BRN")) {
                    if (Util.isNetworkAvailable(context)) {
                        String panCode = ba_pancard.getText().toString();
                        if (panCode.isEmpty())
                            return;
                        String pan = panCode.replaceAll("\\s+", "");
                        new AsyncTaskVendor(context, pan).execute();
                    } else {
                        String title = getResources().getString(R.string.title_internet_connection);
                        String msg = getResources().getString(R.string.check_internet_connection);
                        Util.showAlertMessage(context, title, msg, R.drawable.wirelessntwrk);
                    }
                }
            }
        });

        // ba_name=(EditText)findViewById(R.id.ba_name_101);

        pass = (EditText) findViewById(R.id.editText1_ba_pass);

        conpass = (EditText) findViewById(R.id.editText1_ba_confirmpass);

        imeino.setEnabled(false);
        simno.setEnabled(false);
        imeino.setText(Imei);
        simno.setText(simId);
//        simno.setText("11111111111111111111");       // HARDCODED

        //weburl.loadUrl("http://103.247.98.91/API/SendMsg.aspx?uname=20140341&pass=tcixps&send=TCIXPS&dest=9560076199&msg=Thank You for Registering with TCI XPS. Your OTP is: =XYZ , for any further assistance, please call IT Dept. at=9873376309");

        cb.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (cb.isChecked()) {
                    pass.setTransformationMethod(null);
                    conpass.setTransformationMethod(null);

                } else {
                    pass.setTransformationMethod(new PasswordTransformationMethod());
                    conpass.setTransformationMethod(new PasswordTransformationMethod());


                }
            }
        });

        getActionBar().setIcon(R.drawable.tci_express_logo_main);
        panlayout.setVisibility(View.GONE);
        branchlayout.setVisibility(View.GONE);
        mobilelayout.setVisibility(View.GONE);
        passlayout.setVisibility(View.GONE);
        confpasslayout.setVisibility(View.GONE);
        submitlayout.setVisibility(View.GONE);
        showpass.setVisibility(View.GONE);
        btStaffOk.setVisibility(View.GONE);

        numeral = "B";
        panlayout.setVisibility(View.VISIBLE);
        branchlayout.setVisibility(View.VISIBLE);
        mobilelayout.setVisibility(View.VISIBLE);
        passlayout.setVisibility(View.GONE);
        showpass.setVisibility(View.GONE);
        confpasslayout.setVisibility(View.GONE);
        submitlayout.setVisibility(View.GONE);
        ba_pancard.setTextColor(Color.BLUE);
        branchcode.setTextColor(Color.BLUE);
        //l3.setVisibility(View.VISIBLE);
        tv1.setText("PAN");
//        final String hint = "Enter PAN No.";
//        SpannableString span = new SpannableString(hint);
//        span.setSpan(new RelativeSizeSpan(0.8f), 0, hint.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
//        ba_pancard.setHint(span);
        ba_pancard.setText("");
        branchcode.setText("");


        //LinearLayout panlayout,branchlayout,mobilelayout,passlayout,confpasslayout,submitlayout;
        registrationgrp.setOnCheckedChangeListener(new OnCheckedChangeListener() {

            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.radioMale:
                        numeral = "B";
                        onRadioBtnSelected();

                        tv1.setText("PAN");
                        String hintText = "Enter PAN";
                        SpannableString span = new SpannableString(hintText);
                        span.setSpan(new RelativeSizeSpan(0.8f), 0, hintText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        ba_pancard.setHint(span);
                        ba_pancard.setText("");
                        ba_pancard.setFilters(new InputFilter[]{new InputFilter.LengthFilter(20)});
                        branchcode.setText("");
                        llYourName.setVisibility(View.VISIBLE);

                        // Enable Branch Code
//                        branchcode.setEnabled(true);
                        branchcode.setInputType(InputType.TYPE_CLASS_TEXT);
                        branchcode.setFocusableInTouchMode(true);
//                        branchcode.requestFocus();
                        ba_pancard.requestFocus();

//                        ba_pancard.setError(null);
//                        btStaffOk.setVisibility(View.GONE);
                        break;

                    case R.id.radioFemale:
                        numeral = "V";

                        onRadioBtnSelected();

                        tv1.setText("Lorry No");
                        ba_pancard.setText("");
                        branchcode.setText("");
                        bamobile.setText("");
                        pass.setText("");
                        conpass.setText("");
                        String hint = "Enter lorry no";
                        SpannableString spanStr = new SpannableString(hint);
                        spanStr.setSpan(new RelativeSizeSpan(0.8f), 0, hint.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        ba_pancard.setHint(spanStr);
                        ba_pancard.setFilters(new InputFilter[]{new InputFilter.LengthFilter(20)});
                        branchcode.setFocusable(false);

                        // Enable Branch Code
//                        branchcode.setEnabled(true);
                        branchcode.setInputType(InputType.TYPE_NULL);
                        branchcode.setFocusableInTouchMode(false);
                        branchcode.clearFocus();

                        ba_pancard.requestFocus();
                        llYourName.setVisibility(View.GONE);

//                        ba_pancard.setError(null);
//                        btStaffOk.setVisibility(View.GONE);
                        break;

                    case R.id.register_brn:
                        numeral = "BRN";
                        tv1.setText("Staff Code");
                        onRadioBtnSelected();
                        ba_pancard.setHint("Enter Staff Code");

                        ba_pancard.requestFocus();
                        ba_pancard.setFilters(new InputFilter[]{new InputFilter.LengthFilter(10)});
                        // Re-Init fields
                        ba_pancard.setText("");
                        branchcode.setText("");
//                        branchcode.setEnabled(false);
                        bamobile.setText("");
                        branchcode.setFocusableInTouchMode(false);
                        llYourName.setVisibility(View.GONE);
//                        btStaffOk.setVisibility(View.VISIBLE);
                        break;
                }
            }
        });

        bamobile.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    if (!numeral.equalsIgnoreCase("V")) {
                        String panNo = ba_pancard.getText().toString().replaceAll("\\s+", "");
                        new AsyncTaskBA(context, panNo).execute();
                    }
                } else {
                    // ba_pancard.setText("Invalid Input");
                    //ba_pancard.setError("Invalid Input");
                    //ba_pancard.requestFocus();
                    //ba_pancard.setCursorVisible(true);
                    // Toast.makeText(getApplicationContext(), "lost focus", Toast.LENGTH_LONG).show();
                    //Log.e("Lage", "Raho");
                }
            }
        });

        ba_pancard.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (numeral.equalsIgnoreCase("V")) {
                    // Hit webservice
//                    Toast.makeText(context, "webservice call", Toast.LENGTH_SHORT).show();

//                    new AsyncTaskVendor(context).execute();
                }
            }
        });

        btn.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // new AsyncTaskRunner(context).execute();

                try {
                    tmp1 = Util.imeiQ(UserRegistration_Page.this);// usercode
                    tmp2 = "";// pass
                    tmp3 = ba_pancard.getText().toString();
                    tmp5 = bamobile.getText().toString();
                    tmp7 = branchcode.getText().toString();
                    tmp8 = pass.getText().toString();
                    tmp9 = conpass.getText().toString();

                    //Log.d(TAG, "onClick: bamob:: " + bamobile.getText().toString());


                    //sendSmsByManager();

//                    Toast.makeText(getApplicationContext(), phNo, Toast.LENGTH_LONG).show();

                    if (ba_pancard.getText().toString().equals("") || ba_pancard.getText().toString().length() < 0) {

                        ba_pancard.setError("Please Enter Correct Pan No. ");
                        ba_pancard.requestFocus();
                        ba_pancard.setCursorVisible(true);
                    } else if (branchcode.getText().toString().equals("") || branchcode.getText().toString().length() < 4) {
                        branchcode.setError("Please Enter Correct Branch No. ");
                        branchcode.requestFocus();
                        branchcode.setCursorVisible(true);
                    } else if ((bamobile.getText().toString().equals("") || (bamobile.getText().length() == 0))) {
                        bamobile.setError("please enter valid Mobile No");
                        bamobile.requestFocus();
                        bamobile.setCursorVisible(true);
                        bamobile.setText("");
                    } else if (!Util.validMobileNo(bamobile.getText().toString())) {
                        bamobile.setError("please enter valid mobile no");
                        bamobile.requestFocus();
                        bamobile.setCursorVisible(true);
                        bamobile.setText("");
                    } else if (1000000000f > Float.parseFloat(bamobile.getText().toString()) && bamobile.getText().toString().length() < 10) {
                        bamobile.setText("");
                        bamobile.setError("Please Enter Correct Mobile No.");
                        bamobile.requestFocus();
                        bamobile.setCursorVisible(true);
                    } else if (pass.getText().equals("") || (pass.getText().toString().length() < 2)) {
                        pass.setError("Please Enter At Least 2 digit.");
                        pass.requestFocus();
                        pass.setCursorVisible(true);
                    } else if (!conpass.getText().toString().equalsIgnoreCase(pass.getText().toString())) {
                        conpass.setError("Please Enter Correct Password.");
                        conpass.requestFocus();
                        conpass.setCursorVisible(true);
                        tmp8 = conpass.getText().toString();
                    } else if (llYourName.getVisibility() == View.VISIBLE &&
                            etYourName.getText().toString().isEmpty()) {
                        etYourName.setError("Please Enter Your Name");
                        etYourName.requestFocus();
                        etYourName.setCursorVisible(true);
                    } else {
                        //sendmysms();
                        new AsyncTaskRunner(context).execute();
                    }
                    weburl.setVisibility(View.INVISIBLE);
                    weburl.setEnabled(false);

                } catch (Exception e) {
                    e.printStackTrace();
                    e.getMessage();
                    String msg = (e.getMessage() == null) ? "Login failed!" : e.getMessage();
                    Log.i("ERROR2", msg);
                }

//                ba_pancard.setText(" ");
//                branchcode.setText(" ");
//                bamobile.setText(" ");
//                pass.setText(" ");
//                conpass.setText(" ");
            }


        });
        UserRegistration_Page grs = new UserRegistration_Page();

        //Log.e("VERIFY", grs.getAlphaNumeric(5).toString());

        Verify = grs.getAlphaNumeric(5).toString();

        Random r = new Random();

        for (int i = 5; i < min; i++) {

            randomInt = r.nextInt(min);

        }

        //Log.e("RAHUL", String.valueOf(randomInt).toString());

        cancelbutton.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
//				ba_pancard.getText().toString();
//					tmp5 = bamobile.getText().toString();
//					tmp7 = branchcode.getText().toString();
//					tmp8 = pass.getText().toString();
//					tmp9 = conpass.getText().toString();
                ba_pancard.setText("");
                branchcode.setText("");
                bamobile.setText("");
                pass.setText("");
                conpass.setText("");


            }
        });

        Util.saveBoolPreferences(this, Util.PREFS_IS_ALARM_SET, false);
        ba_pancard.requestFocus();
    }

    private void onRadioBtnSelected() {
        ba_pancard.setEnabled(true);
        branchcode.setEnabled(true);

        panlayout.setVisibility(View.VISIBLE);
        branchlayout.setVisibility(View.VISIBLE);
        mobilelayout.setVisibility(View.VISIBLE);
        passlayout.setVisibility(View.GONE);
        confpasslayout.setVisibility(View.GONE);
        showpass.setVisibility(View.GONE);
        submitlayout.setVisibility(View.GONE);

        ba_pancard.setTextColor(Color.BLUE);
        branchcode.setTextColor(Color.BLUE);
    }

    public void sendSmsByManager() {
        try {
            // Get the default instance of the SmsManager
            SmsManager smsManager = SmsManager.getDefault();

            smsManager.sendTextMessage(bamobile.getText().toString(), null, Verify.toString(), null, null);

            Toast.makeText(getApplicationContext(), "Your sms has successfully sent!",
                    Toast.LENGTH_LONG).show();
        } catch (Exception ex) {
            Toast.makeText(getApplicationContext(), "Your sms has failed...",
                    Toast.LENGTH_LONG).show();
            ex.printStackTrace();
        }
    }

    public void sendmysms() {
        String phoneNo = bamobile.getText().toString();
        String msg = Verify.toString();
        try {

            String SENT = "sent";
            String DELIVERED = "delivered";

            Intent sentIntent = new Intent(SENT);
            /*Create Pending Intents*/
            PendingIntent sentPI = PendingIntent.getBroadcast(
                    getApplicationContext(), 0, sentIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT);

            Intent deliveryIntent = new Intent(DELIVERED);

            PendingIntent deliverPI = PendingIntent.getBroadcast(
                    getApplicationContext(), 0, deliveryIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT);
            /* Register for SMS send action */
            registerReceiver(new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {
                    String result = "";

                    switch (getResultCode()) {

                        case Activity.RESULT_OK:
                            result = "Transmission successful";
                            break;
                        case SmsManager.RESULT_ERROR_GENERIC_FAILURE:
                            result = "Transmission failed";
                            break;
                        case SmsManager.RESULT_ERROR_RADIO_OFF:
                            result = "Radio off";
                            break;
                        case SmsManager.RESULT_ERROR_NULL_PDU:
                            result = "No PDU defined";
                            break;
                        case SmsManager.RESULT_ERROR_NO_SERVICE:
                            result = "No service";
                            break;
                    }

                    Toast.makeText(getApplicationContext(), result,
                            Toast.LENGTH_LONG).show();
                }

            }, new IntentFilter(SENT));
            /* Register for Delivery event */
            registerReceiver(new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {
                    Toast.makeText(getApplicationContext(), "Delivered",
                            Toast.LENGTH_LONG).show();
                }

            }, new IntentFilter(DELIVERED));

            /*Send SMS*/
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phoneNo, null, msg, sentPI,
                    deliverPI);
        } catch (Exception ex) {
            Toast.makeText(getApplicationContext(),
                    ex.getMessage().toString(), Toast.LENGTH_LONG)
                    .show();
            ex.printStackTrace();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                UserRegistration_Page.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        // TODO Auto-generated method stub
        //	MenuInflater inflater = getSupportMenuInflater();
        menu.add(R.string.hello_world).setShowAsAction(1);

        return true;
    }

    public String getAlphaNumeric(int len) {
        StringBuffer sb = new StringBuffer(len);
        for (int i = 0; i < len; i++) {
            int ndx = (int) (Math.random() * ALPHA_NUM.length());
            sb.append(ALPHA_NUM.charAt(ndx));
        }
        return sb.toString();
    }


    @SuppressWarnings("unused")
    private class CheckOwnMobileNumber extends AsyncTask<String, Void, String> {
        @Override
        protected void onPostExecute(String result) {
            // TODO Auto-generated method stub
            if (progress.isShowing()) {
                progress.dismiss();
                if (wasMyOwnNumber) {
                    Toast.makeText(getApplicationContext(), "Number matched.", Toast.LENGTH_LONG).show();

                    wasMyOwnNumber = false;
                    workDone = false;
                } else {
                    Toast.makeText(getApplicationContext(), "Wrong number.", Toast.LENGTH_LONG).show();
                    wasMyOwnNumber = false;
                    workDone = false;
                    return;
                }
            }
            super.onPostExecute(result);
        }

        @Override
        protected String doInBackground(String... params) {
            // TODO Auto-generated method stub
            String msg = phNo;
            try {
                SmsManager sms = SmsManager.getDefault();
                sms.sendTextMessage(phNo, null, msg, null, null);
                timeout();
            } catch (Exception ex) {
                Log.v("Exception :", "" + ex);
            }
            return null;
        }

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            progress = ProgressDialog.show(UserRegistration_Page.this, "", "Checking Mobile Number...");
            progress.setIndeterminate(true);
            progress.getWindow().setLayout(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            super.onPreExecute();
        }
    }

    private boolean timeout() {
        int waited = 0;
        while (waited < SMS_ROUNDTRIP_TIMOUT) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            waited += 100;
            if (phoneNumberConfirmationReceived()) {
                waited = SMS_ROUNDTRIP_TIMOUT;
                workDone = true;
            }
        }
               /*Log.v("MapsMainActivity:timeout2: Waited: " , ""+waited);
               Log.v("MapsMainActivity:timeout2:Comparision: ", ""+ phoneNumberConfirmationReceived());
	           Log.v("MapsMainActivity:timeout2: WorkDone value after wait complete : ", ""+workDone);*/
        return workDone;
    }

    private boolean phoneNumberConfirmationReceived() {
        if (wasMyOwnNumber) {
            workDone = true;
        }
        return workDone;
    }


    public class AsyncTaskRunner extends AsyncTask<String, String, ArrayList<String>> {

        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_BA_REGISTERATION_USERNAME;
        public Context context;
        public ProgressDialog dialog;

        public ArrayList<String> values;
        public String result = "";

        public AsyncTaskRunner(Context context) {
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();

        }


        protected ArrayList<String> doInBackground(String... params) {
            try {
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                PropertyInfo pi = new PropertyInfo();

                pi.setName("imei_no");
                pi.setValue(imeino.getText().toString());
//                pi.setValue(MapsUtils.HARDCODE_IMEI);
                Log.d(TAG, "doInBackground: imei:: " + imeino);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("sim_no");
                pi.setValue(simno.getText().toString());
                Log.d(TAG, "doInBackground: simno:: " + simno);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("pan_no");
                pi.setValue(ba_pancard.getText().toString());
                Log.d(TAG, "doInBackground: pan_no:: " + ba_pancard.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                //IMEI_NO,SIM_NO,PAN_NO, BRANCH_CODE,BA_CODE,NAME,MOBILE_NO,PASSWORD,OTP,AUD_DATE

                pi = new PropertyInfo();
                pi.setName("ba_branch_code");
                pi.setValue(branchcode.getText().toString());
                Log.d(TAG, "doInBackground: branchcode:: " + branchcode.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("ba_code");
                pi.setValue(ba_cust_code.toString());
                Log.d(TAG, "doInBackground: ba_cust_code:: " + ba_cust_code.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("ba_name");
                pi.setValue(ba_cust_name.toString());
                Log.d(TAG, "doInBackground: ba_cust_name:: " + ba_cust_name.toString());
                pi.setType(String.class);                      //ba_cust_name,ba_cust_code;
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("ba_mobile_no");
                pi.setValue(bamobile.getText().toString());
                Log.d(TAG, "doInBackground: bamobile:: " + bamobile.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);


                pi = new PropertyInfo();
                pi.setName("ba_password");
                pi.setValue(pass.getText().toString());
                Log.d(TAG, "doInBackground: pass:: " + pass.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("ba_otp");
                pi.setValue(Verify);
                Log.d(TAG, "doInBackground: Verify:: " + Verify);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("user_type");
                pi.setValue(numeral.toString());
                //Log.d(TAG, "doInBackground: numeral:: " + numeral);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("version");
                pi.setValue(Util.APP_VERSION);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("user_name");
                pi.setValue(etYourName.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request);

                Log.d(TAG, "doInBackground: imei:: " + pi.toString());

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                // ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    resultSoap = (SoapObject) envelop.bodyIn;
                    Log.d("D:EmpLoyeCode", "" + resultSoap.toString());
                    result = resultSoap.getProperty(0).toString();

                    // Sms
                    String brklink[] = result.toString().split("\\|");
                    if (brklink.length >= 2) {
                        a = brklink[0];
                        b = brklink[1];
                        weburl.loadUrl(b);
                    }
                } catch (XmlPullParserException e) {
                    e.printStackTrace();
                }
            } catch (Exception e) {
                e.printStackTrace();
                // resp = e.getMessage();
            }
            return values;
        }

        protected void onPostExecute(ArrayList<String> result1) {
            super.onPostExecute(result1);
            if (dialog.isShowing())
                dialog.dismiss();
            String brklink[] = result.toString().split("\\|");
            if (brklink.length < 2) {
                String serverMaintainance = getResources().getString(R.string.toast_server_maintainance_timing);
                Toast.makeText(context, serverMaintainance, Toast.LENGTH_LONG).show();
            } else {
                a = brklink[0];
                b = brklink[1];
                Log.e("A", a + "/" + b);
                Log.e("OTP URL", b);
                if (a.equalsIgnoreCase("SUCCESS")) {
                    weburl.getSettings().setJavaScriptEnabled(true);
                    weburl.loadUrl(b);

                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                    alertDialogBuilder.setTitle("Registration Confirmation !");
                    alertDialogBuilder.setMessage("Your Registration is Success! Please verify OTP From Your Message Box." +
                            "Please Re-Open Application").setCancelable(false).setNegativeButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
							Intent i=new Intent(UserRegistration_Page.this,Verify_OTP.class);
							if(numeral.equalsIgnoreCase("BRN")){
                                i.putExtra("userType", "C");
                                Util.saveStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, "C");
                            }else {
                                i.putExtra("userType", numeral);
                                Util.saveStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, numeral);
                            }
							startActivity(i);
							finish();
                        }
                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();
//						ed1.requestFocus();
//			            ed1.setCursorVisible(true);
                    //PASSWORD_EXPIRED
                } else if (a.equalsIgnoreCase("INVALID_PASSWORD")) {
                    pass.setError("Invalid Password");
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                    alertDialogBuilder.setTitle("Invalid Password !");
                    alertDialogBuilder.setMessage("Please Enter My Express Password").setCancelable(false).setNegativeButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                        }
                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();
                } else if (a.equalsIgnoreCase("PASSWORD_EXPIRED")) {
                    pass.setError("Password Expired");
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                    alertDialogBuilder.setTitle("Your Password is expired !");
                    alertDialogBuilder.setMessage("Please change your MYXPS password").setCancelable(false).setNegativeButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            // openlink();
                            android.os.Process.killProcess(android.os.Process.myPid());

                        }
                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();
                } else {
                    //pass.setError("Invalid Password");
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                    //alertDialogBuilder.setTitle("Invalid Password!");
                    alertDialogBuilder.setMessage(a).setCancelable(false).setNegativeButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
//							
                            dialog.cancel();

                        }
                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();
                }
            }
        }
    }

    @SuppressWarnings("unused")
    private void openlink() {
        try {
            Intent i = new Intent("android.intent.action.MAIN");
            i.setComponent(ComponentName.unflattenFromString("com.android.chrome/com.android.chrome.Main"));
            i.addCategory("android.intent.category.LAUNCHER");
            i.setData(Uri.parse("http://www.tcixps.com/myxps.asp"));
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            // Chrome is probably not installed
        }
    }

    /**
     * O/P: Verify_BA_Pan_No_VndrResponse{Verify_BA_Pan_No_VndrResult=VALID|BA00115|SHYAM LAL; }
     */
    public class AsyncTaskBA extends AsyncTask<String, String, ArrayList<String>> {


        //String URL_verifypanno = "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        // String URL_verifypanno="http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_VERIFY_BA_PAN_NO_VNDR;
        SoapObject table = null;
        public ArrayList<String> values;
        public Context context;
        private String panNo;
        public ProgressDialog dialog;

        public AsyncTaskBA(Context context, String panNo) {
            this.context = context;
            this.panNo = panNo;
        }

        //
        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wiat a moment...");
            dialog.setCancelable(false);
            dialog.show();
            //simplifiedList=new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            // Log.d("rahul branch","in Do in background");
            publishProgress("Registration Page"); // Calls onProgressUpdate()

            try {


                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;

                PropertyInfo pi = new PropertyInfo();
                pi.setName("pan_no");
                pi.setValue(panNo);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("branch_code");
                pi.setValue(branchcode.getText().toString());
                Log.d("BR", branchcode.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("user_type");
                pi.setValue(numeral.toString());
                Log.d("USER_Type", numeral.toString());
                pi.setType(String.class);
                request.addProperty(pi);
                //user_type
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                httpTransport.debug = true;

                //ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);
                    SoapObject result = (SoapObject) envelop.bodyIn;
                    message_appr = result.getProperty(0).toString();
                    Log.d("meszz", message_appr.toString());

                } catch (AsynchronousCloseException e) {
                    e.getMessage();
                }
            } catch (Exception e) {
                e.getMessage();
                e.printStackTrace();
            }
            return values;
        }

        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();
            try {
                confpasslayout.setVisibility(View.GONE);
                String a[] = message_appr.split("\\|");

                String ak = a[0];
                ba_cust_code = a[1];
                ba_cust_name = a[2];

                //ba_cust_name,ba_cust_code;

                // Log.d("AK", ak.toString()+"/"+a[1].toString()+"/"+a[2].toString());

                String Valid_Pan = message_appr.toString();

                if (numeral.equalsIgnoreCase("V")) {
                    confpasslayout.setVisibility(View.VISIBLE);
                } else if (numeral.equalsIgnoreCase("B")) {
                    confpasslayout.setVisibility(View.VISIBLE);
                } else if (numeral.equalsIgnoreCase("BRN")) {
                    confpasslayout.setVisibility(View.VISIBLE);
                }
                if (ak.equalsIgnoreCase("VALID")) {
                    //LinearLayout panlayout,branchlayout,mobilelayout,passlayout,confpasslayout,submitlayout;
                    ba_pancard.setTextColor(Color.GREEN);
                    branchcode.setTextColor(Color.GREEN);
                    ba_pancard.setEnabled(false);
                    branchcode.setEnabled(false);
                    passlayout.setVisibility(View.VISIBLE);
                    //confpasslayout.setVisibility(View.VISIBLE);
                    showpass.setVisibility(View.VISIBLE);
                    submitlayout.setVisibility(View.VISIBLE);

                } else if (ak.equalsIgnoreCase("INVALID")) {
                    Toast.makeText(context, ba_cust_code, Toast.LENGTH_LONG).show();
//                    ba_pancard.setError(ba_cust_code);
                    ba_pancard.requestFocus();
                    ba_pancard.setCursorVisible(true);
                    ba_pancard.setTextColor(Color.RED);
                }

                /*else if (ak.equalsIgnoreCase("INVALID_PAN_NO")) {
                    ba_pancard.setError("Invalid PAN");
                    ba_pancard.requestFocus();
                    ba_pancard.setCursorVisible(true);
                    ba_pancard.setTextColor(Color.RED);
                } else if (ak.toString().equalsIgnoreCase("INVALID_STAFF_CODE")) {
                    //ba_pancard.setText(Valid_Pan.toString());
                    ba_pancard.setError("Invalid Staff code");
                    ba_pancard.requestFocus();
                    ba_pancard.setCursorVisible(true);
                    ba_pancard.setTextColor(Color.RED);
                    //branchcode.setTextColor(Color.RED);
                } else if (ak.toString().equalsIgnoreCase("INVALID_BRANCH") || Valid_Pan.toString().equalsIgnoreCase("INVALID_BRANCH_CODE|PLEASE_INPUT|VALID_BRANCH")) {
                    //branchcode.setText(Valid_Pan.toString());
                    //ba_pancard.setTextColor(Color.RED);
                    branchcode.setTextColor(Color.RED);
                    branchcode.setError("Invalid Branch");
                    branchcode.requestFocus();
                    branchcode.setCursorVisible(true);
                }*/

            } catch (Exception ex) {

                ex.printStackTrace();
                ex.getMessage();

            }
        }
    }


    /**
     * o/p : {Verify_BA_Pan_No_VndrResult=VALID|DL1GC2494|MODREN PACKERS & MOVERS (RAJ KUMAR)|XGGB; }
     * <p>
     * error:{Verify_BA_Pan_No_VndrResult=INVALID_LORRY_NO|PLEASE_INPUT|INVALID_LORRY_NO; }
     */
    public class AsyncTaskVendor extends AsyncTask<String, String, ArrayList<String>> {


        //String URL_verifypanno = "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        // String URL_verifypanno="http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_VERIFY_BA_PAN_NO_VNDR;
        SoapObject table = null;
        public ArrayList<String> values;
        public Context context;
        private String panNo;

        public ProgressDialog dialog;

        public AsyncTaskVendor(Context context, String panNo) {
            this.context = context;
            this.panNo = panNo;
        }

        //
        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wiat a moment...");
            dialog.setCancelable(false);
            dialog.show();
            //simplifiedList=new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            // Log.d("rahul branch","in Do in background");
            publishProgress("Registration Page"); // Calls onProgressUpdate()

            try {


                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;

                PropertyInfo pi = new PropertyInfo();
                pi.setName("pan_no");
                pi.setValue(panNo);
                Log.d("PAN", panNo);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("branch_code");
                pi.setValue("");
                pi.setType(String.class);
                request.addProperty(pi);


                pi = new PropertyInfo();
                pi.setName("user_type");
                pi.setValue(numeral.toString());
                Log.d("USER_Type", numeral.toString());
                pi.setType(String.class);
                request.addProperty(pi);
                //user_type
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                httpTransport.debug = true;

                //ArrayList<String> response=null;
                try {


                    httpTransport.call(NAMESPACE + METHOD, envelop);


                    SoapObject result = (SoapObject) envelop.bodyIn;


                    message_appr = result.getProperty(0).toString();
                    Log.d("meszz", message_appr.toString());

                } catch (AsynchronousCloseException e) {

                    e.getMessage();

                }
            } catch (Exception e) {
                e.getMessage();
                e.printStackTrace();

            }
            return values;
        }

        @Override
        protected void onPostExecute(ArrayList<String> strings) {
            super.onPostExecute(strings);

            if (dialog.isShowing())
                dialog.dismiss();
            try {
                confpasslayout.setVisibility(View.GONE);
                String a[] = message_appr.split("\\|");

                String ak = a[0];     // Vlid/ Invalid
                ba_cust_code = a[1]; // This is Lorry No.
                ba_cust_name = a[2];
                vndrBranch = a[3];

                if (ak.equalsIgnoreCase("VALID")) {
                    if (vndrBranch != null && !vndrBranch.isEmpty()) {
                        branchcode.setText(vndrBranch);
                    } else {
                        Toast.makeText(context, "Invalid branch found in response", Toast.LENGTH_SHORT).show();
                    }
                }

                /**
                 *  o/p:   Verify_BA_Pan_No_VndrResponse{Verify_BA_Pan_No_VndrResult=VALID|DL1GC2494|MODREN PACKERS & MOVERS (RAJ KUMAR)|XGGB; }
                 */

                String Valid_Pan = message_appr.toString();

                if (numeral.equalsIgnoreCase("V")) {
                    confpasslayout.setVisibility(View.VISIBLE);
                } else if (numeral.equalsIgnoreCase("B")) {
                    confpasslayout.setVisibility(View.VISIBLE);
                }
                if (ak.equalsIgnoreCase("VALID")) {
                    //LinearLayout panlayout,branchlayout,mobilelayout,passlayout,confpasslayout,submitlayout;
                    ba_pancard.setTextColor(Color.GREEN);
                    branchcode.setTextColor(Color.GREEN);
                    ba_pancard.setEnabled(false);
                    branchcode.setEnabled(false);

                    passlayout.setVisibility(View.VISIBLE);
                    //confpasslayout.setVisibility(View.VISIBLE);
                    showpass.setVisibility(View.VISIBLE);
                    submitlayout.setVisibility(View.VISIBLE);

                } else if (ak.equalsIgnoreCase("INVALID")) {
                    Toast.makeText(context, ba_cust_code, Toast.LENGTH_LONG).show();
//                    ba_pancard.setError(ba_cust_code);
                    branchcode.setText("");
                    ba_pancard.requestFocus();
                    ba_pancard.setCursorVisible(true);
                    ba_pancard.setTextColor(Color.RED);
                }


/*                else if (ak.equalsIgnoreCase("INVALID_LORRY_NO")) {
                    ba_pancard.setError("Invalid Lorry No");
                    ba_pancard.requestFocus();
                    ba_pancard.setCursorVisible(true);
                    ba_pancard.setTextColor(Color.RED);
                } else if (ak.toString().equalsIgnoreCase("INVALID_STAFF_CODE")) {
                    //ba_pancard.setText(Valid_Pan.toString());
                    ba_pancard.setError("Invalid Staff Code");
                    ba_pancard.requestFocus();
                    ba_pancard.setCursorVisible(true);
                    ba_pancard.setTextColor(Color.RED);
                    //branchcode.setTextColor(Color.RED);
                } else if (ak.toString().equalsIgnoreCase("INVALID_BRANCH") || Valid_Pan.toString().equalsIgnoreCase("INVALID_BRANCH_CODE|PLEASE_INPUT|VALID_BRANCH")) {
                    //branchcode.setText(Valid_Pan.toString());
                    //ba_pancard.setTextColor(Color.RED);
                    branchcode.setTextColor(Color.RED);
                    branchcode.setError("Invalid Branch");
                    branchcode.requestFocus();
                    branchcode.setCursorVisible(true);
                }*/

            } catch (Exception ex) {
                ex.printStackTrace();
                ex.getMessage();
            }
        }
    }

    protected void sendSMS() {
        Log.i("Send SMS", "");

        Intent smsIntent = new Intent(Intent.ACTION_VIEW);
        smsIntent.setData(Uri.parse("smsto:"));
        smsIntent.setType("vnd.android-dir/mms-sms");

        smsIntent.putExtra("address", new String(bamobile.getText().toString()));
        smsIntent.putExtra("sms_body", "Test SMS to Angilla");
        try {
            startActivity(smsIntent);
            finish();
            Log.i("Finished sending SMS...", "");
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(UserRegistration_Page.this,
                    "SMS faild, please try again later.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        android.os.Process.killProcess(android.os.Process.myPid());
        super.onBackPressed();
    }
}
