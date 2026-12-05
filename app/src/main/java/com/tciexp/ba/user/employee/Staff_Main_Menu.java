package com.tciexp.ba.user.employee;

import java.util.ArrayList;
import java.util.Dictionary;
import java.util.Enumeration;
import java.util.Hashtable;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.Util;

import com.tciexp.ba.R;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.Toast;

public class Staff_Main_Menu extends Activity {
    ImageView track_consign, branch, freightCalculator;
    TextView datasync, transaction, reports;
    @SuppressWarnings("unused")
    private ArrayAdapter<String> listAdapter;
    SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
    SoapObject request;
    ListView mainlist;
    ArrayAdapter<String> arrayAdapter;
    String name;
    // Hashtable hashTable = new Hashtable();
    String hold;
    Object valueid;
    String ba_deatl;
    @SuppressWarnings("rawtypes")
    Dictionary dict = null;
    String menuid;
    String menuname;
    String[] detail = new String[]{"Data Sync", "Transaction", "Report"};

    ArrayList<String> detailList = new ArrayList<String>();

    public String simId, tnumber, Imei;

    public ArrayList<String> simplifiedList = new ArrayList<String>();

    String staffmaindata;
    SoapObject responseBodyRaw, responseBody, table, tableRow;
    String Get_ID;
    Context context;
    String checked;
    String ba_name_det, brnch_name, ba_cde, usertype;
    Hashtable<String, String> hashTable = new Hashtable<String, String>();

    //String StringUrl="http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";//live url
    String StringUrl = "";

    @SuppressLint("NewApi")
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.staff_main_menu);

        StringUrl = Util.TestURL(this);//test url

        context = this;

        ActionBar actionBar = getActionBar();

        actionBar.setIcon(R.drawable.tci_express_logo_main);

        actionBar.show();

        actionBar.setDisplayShowTitleEnabled(false);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));

        getActionBar().setDisplayHomeAsUpEnabled(true);

        Intent intent = getIntent();

        ba_name_det = intent.getExtras().getString("baname");

        brnch_name = intent.getExtras().getString("brnch_cde");

        ba_cde = intent.getExtras().getString("BA_CODE_dt");

        usertype = intent.getExtras().getString("User_Type_dt");

        track_consign = (ImageView) findViewById(R.id.main_staff_consignment_tracking);

        branch = (ImageView) findViewById(R.id.main_staff_branch_locator);

        freightCalculator = (ImageView) findViewById(R.id.main_staff_freight_calculator);

        //findViewsById();

        TelephonyManager tManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            Imei = Util.imeiQ(this);
            simId = Util.imeiQ(this);
        } else {
            simId = tManager.getSimSerialNumber();
            tnumber = tManager.getLine1Number();
            Imei = tManager.getDeviceId();
        }


        findViewsById();


        if (isNetworkAvailable(context)) {
            AsyncTaskRunner runner = new AsyncTaskRunner();
            runner.execute();
        } else {
            AlertDialog alertDialog = new AlertDialog.Builder(context).create();
            alertDialog.setTitle("Network !");
            alertDialog.setMessage("Internet Connection Not Availabe !"
                    + "Please Check Internet Connection");
            alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    android.os.Process.killProcess(android.os.Process.myPid());
                }
            });
            // Set the Icon for the Dialog
            alertDialog.setIcon(R.drawable.ntw);
            alertDialog.show();
        }
        mainlist.setOnItemClickListener(new OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                checked = (String) parent.getItemAtPosition(position);

                Enumeration<String> enumer = hashTable.keys();
                while (enumer.hasMoreElements()) {
                    String keyFromTable = (String) enumer.nextElement();
                    if (keyFromTable.equals(checked)) {
                        Get_ID = hashTable.get(keyFromTable);
//	    			    		if(checked.equalsIgnoreCase(Get_ID))
//	    			    		{
                        Intent intent = new Intent(Staff_Main_Menu.this, Staff_Sub_Menu_1.class);
                        intent.putExtra("Get_ID", Get_ID.toString());
                        intent.putExtra("BA_CODE_dt", ba_cde.toString());
                        intent.putExtra("checked", checked.toString());
                        intent.putExtra("ba_name_det", ba_name_det.toString());

                        startActivity(intent);
                        Log.e("customer", "Hello 1");
                        //}04-17 12:30:24.110: E/Message to Transaction(2577): XGGN##BA00119##CHIRAG###TRANSACTION

                        //Log.e("ID", hashTable.get(keyFromTable));
                    }
                    System.out.println(keyFromTable + " = " + hashTable.get(keyFromTable));
                }
            }
        });


        track_consign.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {

                Intent tr = new Intent(Staff_Main_Menu.this, TciExpressConsignmentTracking.class);
                tr.putExtra("BA_Name_dt", ba_name_det.toString());
                startActivity(tr);
            }
        });
        branch.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {

                Intent tr = new Intent(Staff_Main_Menu.this, TciExpressBranchLocator.class);
                tr.putExtra("BA_Name_dt", ba_name_det.toString());
                startActivity(tr);
            }
        });
        freightCalculator.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
//                Intent tr = new Intent(Staff_Main_Menu.this, TciExpressFreightCalculator.class);
                Intent tr = new Intent(Staff_Main_Menu.this, MsrHelpEnquiryActivity.class);
                tr.putExtra("BA_Name_dt", ba_name_det.toString());
                tr.putExtra("baName", Util.getStringPreferences(context,
                        Util.PREFS_SESSION_BA_NAME, ""));
                tr.putExtra("branch", Util.getStringPreferences(context,
                        Util.PREFS_SESSION_BRANCH_CODE, ""));
                tr.putExtra("baCode", Util.getStringPreferences(context,
                        Util.PREFS_SESSION_BA_CODE, ""));
                startActivity(tr);
            }
        });
    }

    public boolean onCreateOptionsMenu(Menu menu) {

        menu.add(ba_name_det.toString()).setShowAsAction(1);
        // Log.d("Err", tableRow.getProperty(0).toString());

        return true;
    }

    private void findViewsById() {
        // TODO Auto-generated method stub
        mainlist = (ListView) findViewById(R.id.staffmain_101);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                Staff_Main_Menu.this.finish();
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


    public class AsyncTaskRunner extends AsyncTask<String, String, ArrayList<String>> {
        //String URL_Main_Menu = "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        // String URL_Main_Menu="http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "UserMainMenu";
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
            publishProgress("Staff MENU"); // Calls onProgressUpdate()
            try {
                // SoapEnvelop.VER11 is SOAP Version 1.1 constant
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                PropertyInfo pi = new PropertyInfo();
                pi.setName("staff_code"); //a is the parameter which is in webservice
                pi.setValue(ba_cde.toString());
                //Log.e("User_Type", ba_cde.toString());//here a is the value which is passed to the parametr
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

                    //Log.d("Staff Menu", array.toString());
                    for (int i = 0; i < array.getPropertyCount(); i++) {
                        staffmaindata = array.getProperty(i).toString();

                        String staffhold[] = staffmaindata.split("\\|");
                        menuid = staffhold[0].toString();
                        menuname = staffhold[1].toString();
                        simplifiedList.add(menuname.toString());

                        hashTable.put(menuname, menuid);
//  			   		   dict=new Hashtable();
//  			   	       dict.put(menuname,menuid);

                        //Log.e("Log_Hash", dict.put(menuname,menuid).toString());
                        // Log.e("Log_enloop", dict.get(menuname).toString()+"|"+dict.get(menuid));
                    }
                    // Log.e("Log_Hash", dict.get(menuname).toString()+"|"+dict.get(menuid));
                } catch (XmlPullParserException e) {
                    e.printStackTrace();

                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return simplifiedList;
        }


        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();

            if (result != null) {
                arrayAdapter = new ArrayAdapter<String>(Staff_Main_Menu.this, R.layout.list_text_layout, simplifiedList);

                mainlist.setAdapter(arrayAdapter);

                mainlist.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
            } else {
                String msg = getResources().getString(R.string.alert_msg_server_error);
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
            }
        }

        /**
         *
         */
        @Override
        protected void onProgressUpdate(String... text) {

        }


    }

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
        // Setting Positive "Yes" Buttonh
        alertDialog.setNegativeButton("Yes",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // NOTE:: Clear session as user chose to Logout
                        Util.saveStringPreferences(context, Util.PREFS_SESSION_DATE, "");
                        //android.os.Process.killProcess(android.os.Process.myPid());
                        //finish();
                        Intent intent = new Intent(Staff_Main_Menu.this, BA_Login.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        intent.putExtra("baname", Util.getStringPreferences(context, Util.PREFS_SESSION_USER_DETAILS_MIUI, ""));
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
        // Setting Negative "NO" Button
        alertDialog.setPositiveButton("Exit",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(Staff_Main_Menu.this, BA_Login.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        intent.putExtra("userLogoutChoice", "exit");
                        startActivity(intent);
                    }
                });
        // Showing Alert Message
        alertDialog.show();
    }
}