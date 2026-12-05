package com.tciexp.ba.user.employee;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;

import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.user.employee.credit.activity.CreditPolicyActivity;
import com.tciexp.ba.user.employee.damrage.DamrageApprovalList;
import com.tciexp.ba.user.employee.newbranch.ChangeDocketBranch;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import com.tciexp.ba.R;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

public class Child_Menu extends Activity {
    SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
    SoapObject request;
    ListView mainlist;
    ArrayAdapter<String> arrayAdapter;
    String name;
    String hold;
    Object valueid;
    String ba_deatl;
    String menuid;
    String menuname;
    String openpagelink;
    public String simId, tnumber, Imei;
    public ArrayList<String> simplifiedList = new ArrayList<String>();
    TextView checkvalue;
    String staffmaindata;
    SoapObject responseBodyRaw, responseBody, table, tableRow;
    String Get_ID_value;
    Context context;
    String checked;
    String ba_name_det1, brnch_name, ba_cde, usertype;
    Hashtable<String, String> hashTable = new Hashtable<String, String>();
    String mainid, subid, Get_ID_Val1r, Staff_Code_val1r, Checked_value1r;
    //String StringUrl="http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";//live url
    String StringUrl = "";//test url
    // String StringUrl="http://210.210.3.65/Android_Mobile_Application_Testing_Live/Service.asmx";

    @SuppressLint("NewApi")
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.staff_sub_menu_2);

        StringUrl = Util.TestURL(this);//test url

        context = this;

        ActionBar actionBar = getActionBar();

        actionBar.setIcon(R.drawable.tci_express_logo_main);

        actionBar.show();

        actionBar.setDisplayShowTitleEnabled(false);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));

        getActionBar().setDisplayHomeAsUpEnabled(true);


//		 intent.putExtra("Get_ID", Get_Sub_ID.toString());
// 		  intent.putExtra("BA_CODE_dt", Staff_Code_val1.toString());
// 		  intent.putExtra("checked", checked.toString());
// 		  intent.putExtra("ba_name_det", ba_name_det.toString());

        checkvalue = (TextView) findViewById(R.id.checked_value2_102);
        Intent intent = getIntent();

        mainid = intent.getExtras().getString("MainID");

        subid = intent.getExtras().getString("Get_ID");

        ba_name_det1 = intent.getExtras().getString("ba_name_det");

        Checked_value1r = intent.getExtras().getString("checked");

        Staff_Code_val1r = intent.getExtras().getString("BA_CODE_dt");

//		
//		
//		Log.e("ParentID", Get_ID_Val1r);
//        Log.e("StaffName", Staff_Code_val1r);
//        Log.e("Value11", Checked_value1r);
//        Log.e("Name11", ba_name_det1);

        checkvalue.setText(Checked_value1r);


        findViewsById();


        if (isNetworkAvailable(context)) {
            AsyncTaskRunner_SubMenu2 runner = new AsyncTaskRunner_SubMenu2();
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
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                checked = (String) parent.getItemAtPosition(position);

                Enumeration<String> enumer = hashTable.keys();
                while (enumer.hasMoreElements()) {
                    String keyFromTable = (String) enumer.nextElement();
                    if (keyFromTable.equals(checked)) {
                        Get_ID_value = hashTable.get(keyFromTable);
                        if (Get_ID_value != null) {
                            AsyncTaskRunner_Web runner = new AsyncTaskRunner_Web();
                            runner.execute();
                        } else {
                            AlertDialog alertDialog = new AlertDialog.Builder(context).create();
                            alertDialog.setTitle("No Data Found!");
                            alertDialog.setMessage("Please Contact IT Help Desk !");
                            alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {
                                    android.os.Process.killProcess(android.os.Process.myPid());
                                }
                            });
                            // Set the Icon for the Dialog
                            alertDialog.setIcon(R.drawable.ntw);
                            alertDialog.show();
                        }
//               Intent intent=new Intent(Child_Menu.this,WebActivity.class);
//               intent.putExtra("Get_ID", Get_ID_value.toString());
//               intent.putExtra("BA_CODE_dt", Staff_Code_val1r.toString());
//               startActivity(intent);
//			    		AsyncTaskRunner_Web runner = new AsyncTaskRunner_Web();
//					    runner.execute();
                        //Log.e("rahul", Get_ID_value.toString());
                        //}
                        //Log.e("SubId2", hashTable.get(keyFromTable));

                    }
//			    	else
//			    	{
//			    		AsyncTaskRunner_Web runner = new AsyncTaskRunner_Web();
//					    runner.execute();
//			    	}

                    System.out.println(keyFromTable + " = " + hashTable.get(keyFromTable));
                }

            }

        });

    }

    private void findViewsById() {
        // TODO Auto-generated method stub
        mainlist = (ListView) findViewById(R.id.staff_sub_menu_102);
    }

    public boolean onCreateOptionsMenu(Menu menu) {

        menu.add(ba_name_det1.toString()).setShowAsAction(1);
        // Log.d("Err", tableRow.getProperty(0).toString());

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                Child_Menu.this.finish();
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

    /////web service call
    public class AsyncTaskRunner_SubMenu2 extends AsyncTask<String, String, ArrayList<String>> {
        //String URL_Main_Menu = "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        //String URL_Main_Menu="http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "UserSubMenu_Detail";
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
                pi.setValue(Staff_Code_val1r);
                //Log.e("User_Type", Staff_Code_val1r.toString());//here a is the value which is passed to the parametr
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("main_menu_id"); //a is the parameter which is in webservice
                pi.setValue(mainid);
                //Log.e("Get_ID_Val1", Get_ID_Val1r.toString());//here a is the value which is passed to the parametr
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("sub_menu_id"); //a is the parameter which is in webservice
                pi.setValue(subid);
                //Log.e("Get_ID", Get_ID_value.toString());//here a is the value which is passed to the parametr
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

                    //Log.d("2gag", array.toString());
                    String nulldata = array.toString();
                    //Log.d("Child Menu", nulldata.toString());
                    for (int i = 0; i < array.getPropertyCount(); i++) {
                        staffmaindata = array.getProperty(i).toString();

                        String staffhold[] = staffmaindata.split("\\|");
                        menuid = staffhold[0].toString();
                        menuname = staffhold[1].toString();

                        hashTable.put(menuid, menuname);

                        simplifiedList.add(menuid.toString());

                        //Log.e("Menu_Name", menuname);
                        //Log.e("Menu_ID", menuid);

                    }

                } catch (XmlPullParserException e) {
                    e.printStackTrace();
                    Log.e("ERRR11", e.getMessage());

                }
            } catch (Exception e) {
                e.printStackTrace();
                Log.e("ERRR", e.getMessage());

            }
            return simplifiedList;
        }


        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();

            if (result != null) {
                arrayAdapter = new ArrayAdapter<String>(Child_Menu.this, R.layout.list_text_layout, simplifiedList);

                mainlist.setAdapter(arrayAdapter);

                mainlist.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
            } else {
                String msg = getResources().getString(R.string.alert_msg_server_error);
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
            }
        }

        @Override
        protected void onProgressUpdate(String... text) {

        }


    }
    //// web service end


    public class AsyncTaskRunner_Web extends AsyncTask<String, String, ArrayList<String>> {
        //String URL_Main_Menu = "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        //String URL_Main_Menu_Test="http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "OpenLink";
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
            publishProgress("Staffweb"); // Calls onProgressUpdate()
            try {
                // SoapEnvelop.VER11 is SOAP Version 1.1 constant
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                PropertyInfo pi = new PropertyInfo();
                pi.setName("uid"); //a is the parameter which is in webservice
                pi.setValue(Staff_Code_val1r.toString());
                //Log.e("User_Staff", Staff_Code_val1r.toString());//here a is the value which is passed to the parametr
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("url"); //a is the parameter which is in webservice
                pi.setValue(Get_ID_value.toString());
                //Log.e("URL Data", Get_ID_value.toString());//here a is the value which is passed to the parametr
                pi.setType(String.class);
                request.addProperty(pi);
                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                //ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);

                    SoapObject result = (SoapObject) envelop.bodyIn;
                    // --------- Result Link -----------
                    // http://210.210.3.81/XCRP/MyLogin_Lite.aspx?uid=08472J&url=DWB_MR_DEMMURAGE_CM.ASPX;

                    //SoapObject array = (SoapObject)result.getProperty(0);// this is -->anyType //property 0

                    openpagelink = result.getProperty(0).toString();

                    //Log.d("Web Data", openpagelink.toString());

                    //Log.e("HH", openpagelink);

                } catch (XmlPullParserException e) {
                    e.printStackTrace();
                    Log.e("ERRR11", e.getMessage());
                }
            } catch (Exception e) {
                e.printStackTrace();
                Log.e("ERRR", e.getMessage());

            }
            return values;
        }


        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();

            try {
              /*   Intent i = new Intent("android.intent.action.MAIN");
                 i.setComponent(ComponentName.unflattenFromString("com.android.chrome/com.android.chrome.Main"));
 			    i.addCategory("android.intent.category.LAUNCHER");
 			    i.setData(Uri.parse(openpagelink));
 			    startActivity(i);*/

                String url = openpagelink.substring(openpagelink.indexOf("url") + 4, openpagelink.length());

                // CREDIT POLICY
                if (url.equals("OTHER_SERVER.ASPX?LINK=CREDITPOLICYXPS")) {
                    new CheckCreditPolicyLogin().execute();
//                    Intent creditPolicy = new Intent(Child_Menu.this, CreditPolicyActivity.class);
//                    startActivity(creditPolicy);
                }
                // CHANGE NEW DELIVERY BRANCH
                else if (url.equals("DELIVERYSTATIONUPDATE_HUB.ASPX")) {
                    if (Util.isNetworkAvailable(Child_Menu.this)) {
                        new CheckDeliveryLogin().execute();
                    } else {
                        String title = getResources().getString(R.string.title_internet_connection);
                        String msg = getResources().getString(R.string.check_internet_connection);
                        Util.showAlertMessage(Child_Menu.this, title, msg, R.drawable.wirelessntwrk);
                    }
                } else if (url.equals("DWB_MR_DEMMURAGE_CM.ASPX")) {
                    Intent dmrApproval = new Intent(Child_Menu.this, DamrageApprovalList.class);
                    dmrApproval.putExtra("userType", "CM");
                    startActivity(dmrApproval);
                } else if (url.equals("DWB_MR_DEMMURAGE_RM.ASPX")) {
                    Intent dmrApproval = new Intent(Child_Menu.this, DamrageApprovalList.class);
                    dmrApproval.putExtra("userType", "RM");
                    startActivity(dmrApproval);
                } else if (url.equals("DWB_MR_DEMMURAGE_XCRP.ASPX")) {
                    Intent dmrApproval = new Intent(Child_Menu.this, DamrageApprovalList.class);
                    dmrApproval.putExtra("userType", "CFO");
                    startActivity(dmrApproval);
                } else {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(openpagelink));
                    startActivity(browserIntent);
                }
            } catch (ActivityNotFoundException e) {
                // Chrome is probably not installed
            }
        }

        @Override
        protected void onProgressUpdate(String... text) {

        }
    }


    public class CheckCreditPolicyLogin extends AsyncTask<Void, Void, String> {
        private ProgressDialog pd;
        private final String METHOD = MethodsConstants.METHOD_CHECK_DELIVERY_LOGIN;
        private final String URL = Util.TestURL(Child_Menu.this);
        private final String NAMESPACE = Util.NameSpace();

        @Override
        protected void onPreExecute() {
            pd = new ProgressDialog(Child_Menu.this);
            String msg = getResources().getString(R.string.api_loading);
            pd.setMessage(msg);
            pd.setCancelable(false);
            pd.show();
        }

        @Override
        protected String doInBackground(Void... params) {
            CRMSoapCall soapCall = new CRMSoapCall();
            HashMap<String, String> pairs = new HashMap<>();
//            pairs.put("staff", UtilImage.getStringPreferences(ChangeDocketBranch.this, UtilImage.PREFS_EMP_CODE, ""));
            pairs.put("staff", Util.getStringPreferences(Child_Menu.this, Util.PREFS_EMP_CODE, ""));
            return soapCall.SoapCallingSTR(URL, METHOD, NAMESPACE, pairs);
        }

        @Override
        protected void onPostExecute(String response) {
            pd.dismiss();
            try {
                JSONObject resultObj = new JSONObject(response);
                String msg = resultObj.getString("MESSAGE");
                if (msg.equals("OK")) {
                    // Here user indicates -->  RM = Regional mANGER, CM = cONTROLLING mANAGER,
                    // N = Not authorized employee, CFO = cHIEF fINANCE Officer
                    String user = resultObj.getString("IND");
                    Util.saveStringPreferences(Child_Menu.this, Util.PREFS_NEW_BRANCH_USER, user);
                    if (user.equals("CM")) {
                        // For only CM check branches, beacause of less in number
//                        isUserCM = true;
//                        new CheckDeliveryBranch().execute();
                        Intent creditPolicy = new Intent(Child_Menu.this, CreditPolicyActivity.class);
                        creditPolicy.putExtra("userType", user);
                        startActivity(creditPolicy);
                    } else if (user.equals("RM")) {
                        // Do nothing
                        Intent creditPolicy = new Intent(Child_Menu.this, CreditPolicyActivity.class);
                        creditPolicy.putExtra("userType", user);
                        startActivity(creditPolicy);
                    } else if (user.equals("CFO")) {
                        Intent creditPolicy = new Intent(Child_Menu.this, CreditPolicyActivity.class);
                        creditPolicy.putExtra("userType", user);
                        startActivity(creditPolicy);
                    } else {
                        AlertDialog alert = new AlertDialog.Builder(Child_Menu.this).create();
                        alert.setMessage("You are not authorized to access");
                        alert.setCancelable(false);
                        alert.setCanceledOnTouchOutside(false);
                        alert.setButton(DialogInterface.BUTTON_NEUTRAL, "OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
//                                dialog.dismiss();
                                Child_Menu.this.finish();
                            }
                        });
                        alert.show();
                    }
                } else {
                    Toast.makeText(Child_Menu.this, "Something went wrong..Please try again later", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }


    public class CheckDeliveryLogin extends AsyncTask<Void, Void, String> {
        private ProgressDialog pd;
        private final String METHOD = MethodsConstants.METHOD_CHECK_DELIVERY_LOGIN;
        private final String URL = Util.TestURL(Child_Menu.this);
        private final String NAMESPACE = Util.NameSpace();

        @Override
        protected void onPreExecute() {
            pd = new ProgressDialog(Child_Menu.this);
            String msg = getResources().getString(R.string.api_loading);
            pd.setMessage(msg);
            pd.setCancelable(false);
            pd.show();
        }

        @Override
        protected String doInBackground(Void... params) {
            CRMSoapCall soapCall = new CRMSoapCall();
            HashMap<String, String> pairs = new HashMap<>();
//            pairs.put("staff", UtilImage.getStringPreferences(ChangeDocketBranch.this, UtilImage.PREFS_EMP_CODE, ""));
            pairs.put("staff", Util.getStringPreferences(Child_Menu.this, Util.PREFS_EMP_CODE, ""));
            return soapCall.SoapCallingSTR(URL, METHOD, NAMESPACE, pairs);
        }

        @Override
        protected void onPostExecute(String response) {
            pd.dismiss();
            try {
                JSONObject resultObj = new JSONObject(response);
                String msg = resultObj.getString("MESSAGE");
                if (msg.equals("OK")) {
                    // Here user indicates -->  RIT = Regional IT, CM = cONTROLLING mANAGER, N = Not authorized employee
                    String user = resultObj.getString("IND");
                    Util.saveStringPreferences(Child_Menu.this, Util.PREFS_NEW_BRANCH_USER, user);
                    if (user.equals("CM")) {
                        // For only CM check branches, beacause of less in number
//                        isUserCM = true;
//                        new CheckDeliveryBranch().execute();
                        Intent changeDeliveryBranch = new Intent(Child_Menu.this, ChangeDocketBranch.class);
                        changeDeliveryBranch.putExtra("isUserCM", true);
                        startActivity(changeDeliveryBranch);
                    } else if (user.equals("N")) {
                        AlertDialog alert = new AlertDialog.Builder(Child_Menu.this).create();
                        alert.setMessage("You are not authorized to access");
                        alert.setCancelable(false);
                        alert.setCanceledOnTouchOutside(false);
                        alert.setButton(DialogInterface.BUTTON_NEUTRAL, "OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
//                                dialog.dismiss();
                                Child_Menu.this.finish();
                            }
                        });
                        alert.show();
                    } else if (user.equals("RIT")) {
                        // Do nothing
                        Intent changeDeliveryBranch = new Intent(Child_Menu.this, ChangeDocketBranch.class);
                        changeDeliveryBranch.putExtra("isUserCM", false);
                        startActivity(changeDeliveryBranch);
                    }
                } else {
                    Toast.makeText(Child_Menu.this, "Something went wrong..Please try again later", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }
}
