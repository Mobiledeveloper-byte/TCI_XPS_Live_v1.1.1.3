package com.tciexp.ba.user.employee;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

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
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.Toast;

public class Staff_Sub_Menu_1 extends Activity {
    private final String TAG = "Staff_Sub_Menu_1";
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

    public String simId, tnumber, Imei;

    public ArrayList<String> simplifiedList = new ArrayList<String>();
    TextView checkvalue;
    String staffmaindata;
    SoapObject responseBodyRaw, responseBody, table, tableRow;
    String Get_Sub_ID;
    Context context;
    String checked;
    String ba_name_det, brnch_name, ba_cde, usertype;
    Hashtable<String, String> hashTable = new Hashtable<String, String>();
    String Get_ID_Val1, Staff_Code_val1, Checked_value1;
    //String StringUrl="http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";//live url
    String StringUrl = "";

    @SuppressLint("NewApi")
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.staff_sub_menu_1);

        StringUrl = Util.TestURL(this);//test url

        // Set action bar configurations
        setActionBarConfig();

        context = this;
        Intent intent = getIntent();
        Get_ID_Val1 = intent.getExtras().getString("Get_ID");
        Staff_Code_val1 = intent.getExtras().getString("BA_CODE_dt");
        Checked_value1 = intent.getExtras().getString("checked");
        ba_name_det = intent.getExtras().getString("ba_name_det");
        checkvalue = (TextView) findViewById(R.id.checked_value1_101);
        findViewsById();

        checkvalue.setText(Checked_value1.toString());

        if (isNetworkAvailable(context)) {
            AsyncTaskRunner_SubMenu runner = new AsyncTaskRunner_SubMenu();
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
                        Get_Sub_ID = hashTable.get(keyFromTable);

                        Intent intent = new Intent(Staff_Sub_Menu_1.this, Child_Menu.class);
                        intent.putExtra("Get_ID", Get_Sub_ID.toString());
                        intent.putExtra("MainID", Get_ID_Val1.toString());
                        intent.putExtra("BA_CODE_dt", Staff_Code_val1.toString());
                        intent.putExtra("checked", checked.toString());
                        intent.putExtra("ba_name_det", ba_name_det.toString());
                        startActivity(intent);

                    }
                    System.out.println(keyFromTable + " = " + hashTable.get(keyFromTable));
                }
            }

        });
    }

    protected void setActionBarConfig() {
        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
        getActionBar().setDisplayHomeAsUpEnabled(false);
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

    public boolean onCreateOptionsMenu(Menu menu) {

        menu.add(ba_name_det.toString()).setShowAsAction(1);
        // Log.d("Err", tableRow.getProperty(0).toString());

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                Staff_Sub_Menu_1.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void findViewsById() {
        // TODO Auto-generated method stub
        mainlist = (ListView) findViewById(R.id.staff_sub_menu_101);
    }

    //////////////////web service start
    public class AsyncTaskRunner_SubMenu extends AsyncTask<String, String, ArrayList<String>> {
        //String URL_Main_Menu = "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        // String URL_Main_Menu="http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "UserSubMenu";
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
            publishProgress("Staff Sub MENU"); // Calls onProgressUpdate()
            try {
                // SoapEnvelop.VER11 is SOAP Version 1.1 constant
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                PropertyInfo pi = new PropertyInfo();
                pi.setName("staff_code"); //a is the parameter which is in webservice
                pi.setValue(Staff_Code_val1.toString());
                Log.e(TAG, "staff_code" + Staff_Code_val1.toString());//here a is the value which is passed to the parametr
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("main_menu_id"); //a is the parameter which is in webservice
                pi.setValue(Get_ID_Val1.toString());
                Log.e(TAG, "main_menu_id" + Get_ID_Val1.toString());//here a is the value which is passed to the parametr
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

                    //Log.d("Sub Menu", array.toString());
                    for (int i = 0; i < array.getPropertyCount(); i++) {
                        staffmaindata = array.getProperty(i).toString();

                        String staffhold[] = staffmaindata.split("\\|");
                        menuid = staffhold[0].toString();
                        menuname = staffhold[1].toString();
                        simplifiedList.add(menuname.toString());
                        hashTable.put(menuname, menuid);


                    }
                } catch (XmlPullParserException e) {
                    e.printStackTrace();
//                    Log.e("ERRR11", e.getMessage());

                }
            } catch (Exception e) {
                e.printStackTrace();
//                Log.e("ERRR", e.getMessage());
            }
            return simplifiedList;
        }


        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();

            if (result != null) {
                arrayAdapter = new ArrayAdapter<String>(Staff_Sub_Menu_1.this, R.layout.list_text_layout, simplifiedList);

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
    ///////////////////web service end
}