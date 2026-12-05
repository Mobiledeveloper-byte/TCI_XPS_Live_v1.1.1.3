package com.tciexp.ba.user.commons;

import java.nio.channels.AsynchronousCloseException;
import java.util.ArrayList;
import java.util.List;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import com.tciexp.ba.R;
import com.tciexp.ba.tcixps.delevery.Branch_Cargo_Status;
import com.tciexp.ba.tcixps.delevery.Branch_Hold_Class;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnFocusChangeListener;
import android.view.View.OnTouchListener;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;

public class Branch_Locatore extends Activity {
    Context context;
    ArrayAdapter<String> arrayAdapter;
    public ArrayList<String> simplifiedList = new ArrayList<String>();
    ;
    public ArrayList<String> citybranch = new ArrayList<String>();
    public ArrayList<String> branchactivity = new ArrayList<String>();
    public ArrayList<String> search_branch = new ArrayList<String>();
    public ArrayList<String> hold_data_branch = new ArrayList<String>();
    public ArrayList<String> holdsearchbranch = new ArrayList<String>();
    //String ba_name_r=BA_Login.ba_name;
    String[] states = {"Select Division", "All", "TCI Freight", "TCI XPS", "TCI SCS", "TCI Global", "TCI Seaways", "TCI Foundation"};


    String TCI_FREIGHT;
    String TCI_XPS;
    String TCI_SCS;
    String TCI_SEAWAYS;
    String TCI_Corporate_Office;
    String TCI_Global;
    String divsn;
    String city_rs;
    String activity_rs;
    String Add_select;
    String Pin_select;
    String totalcount;
    String k, k2, k3, k4, k5, k6, k7, k8, k9, k10, k11, k12;
    public static String result_data;
    public static String rahulrs;
    Spinner city;
    Spinner activity;
    private Button btnSubmit, btnCancel;
    private EditText address, pincode;

    List<String> list_div = new ArrayList<String>();
    List<String> list_city = new ArrayList<String>();
    List<String> list_activity = new ArrayList<String>();
    int id = 0;
    String Divison_N;
    String City_Detail;
    String Activity_Br;
    String Addrerss_Detail;
    String PinCode_detail;

    public static String Division_Name;
    public static String Branch_Name;
    public static String Address;
    public static String City_Name;
    public static String State_Code;
    public static String Pin_Code;
    public static String Telephone_No;
    public static String Mobile_No;
    public static String Email_Id;
    public static String TollFree_No;
    public static String STD_Code;
    public static String Lattitue;
    public static String Longitude;
    public static String Activity_Desc;
    // ListViewAdapter adapter;
    EditText editsearch;
    ListView newlist;
    ListView detail_listdata;
    LinearLayout ll1, ll2, ll3, ll4, ll5, ll6;
    LinearLayout rahullayout, rahullayout12, linearimage;
    ScrollView scrl;
    String ba_name_dt;
    AutoCompleteTextView divisionautobox, cityautobox, activityautobox;

    @SuppressLint("NewApi")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.branch_locatore);

        context = this;

        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);


        getActionBar().setDisplayHomeAsUpEnabled(true);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));

        Intent intent = getIntent();
        ba_name_dt = intent.getExtras().getString("BA_Name_dt");

        rahullayout = (LinearLayout) findViewById(R.id.rahullayout);
        // rahullayout12=(LinearLayout)findViewById(R.id.rahullayout101);
        ll1 = (LinearLayout) findViewById(R.id.branch_search101);
        ll2 = (LinearLayout) findViewById(R.id.branch_search102);
        ll3 = (LinearLayout) findViewById(R.id.branch_search103);
        ll4 = (LinearLayout) findViewById(R.id.search_rs3);
        ll5 = (LinearLayout) findViewById(R.id.branch_search105);
        ll6 = (LinearLayout) findViewById(R.id.branch_search_button);

        scrl = (ScrollView) findViewById(R.id.ScrollView01);
        //branch_search105
        // states = getResources().getStringArray(R.array.br_arrays);


        btnSubmit = (Button) findViewById(R.id.btnSubmit_search);

        address = (EditText) findViewById(R.id.search_address1);

        pincode = (EditText) findViewById(R.id.searchpin_editText2);

        divisionautobox = (AutoCompleteTextView) findViewById(R.id.autoCompleteTextView1);

        //divisionautobox=findViewById<AutoCompleteTextView>(Resource.Id.ACT);

        cityautobox = (AutoCompleteTextView) findViewById(R.id.autoCompleteTextView2);

        activityautobox = (AutoCompleteTextView) findViewById(R.id.autoCompleteTextView3);


        divisionautobox.setOnFocusChangeListener(new OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus)
                    hideSoftKeyboard();

            }

            private void hideSoftKeyboard() {
                if (getCurrentFocus() != null && getCurrentFocus() instanceof AutoCompleteTextView) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(getWindow().getCurrentFocus().getWindowToken(), 0);
                }

            }
        });

        divisionautobox.setOnTouchListener(new OnTouchListener() {


            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                divisionautobox.showDropDown();

                return true;
            }
        });

        AsyncTaskBranch runner = new AsyncTaskBranch(context);
        runner.execute();

        AsyncTaskBranchCity runnerbranch = new AsyncTaskBranchCity(context);
        runnerbranch.execute();


        AsyncTaskBranchActivity branchact = new AsyncTaskBranchActivity(context);
        branchact.execute();
        Divison_N = divisionautobox.getText().toString();
        Addrerss_Detail = address.getText().toString();
        City_Detail = cityautobox.getText().toString();
        PinCode_detail = pincode.getText().toString();
        Activity_Br = activityautobox.getText().toString();
        btnSubmit.setOnClickListener(new OnClickListener() {


            @Override
            public void onClick(View v) {

                Intent intent = new Intent(context, Branch_Hold_Class.class);

                //intent.putExtra("BA_Name_dt", ba_name_dt.toString());

                Bundle b = new Bundle();
                b.putString("Divison_NDT", divisionautobox.getText().toString());
                b.putString("City_DetailDT", cityautobox.getText().toString());
                b.putString("Activity_BrDT", activityautobox.getText().toString());
                b.putString("Addrerss_DetailDT", address.getText().toString());
                b.putString("PinCode_detailDT", pincode.getText().toString());
                b.putString("BA_Name_dt", ba_name_dt.toString());
                intent.putExtras(b);
                startActivity(intent);


            }

        });


    }


    public boolean onCreateOptionsMenu(Menu menu) {

        menu.add(ba_name_dt.toString()).setShowAsAction(1);
        // Log.d("Err", tableRow.getProperty(0).toString());

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                Branch_Locatore.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }
    //////////////////////////////////////async task

    public class AsyncTaskBranch extends AsyncTask<String, String, ArrayList<String>> {

        String URL = "http://www.tcil.com/WebServices/TCIL_BranchSearch/BranchSearch.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "DivisionName";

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
            dialog = new ProgressDialog(context);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            simplifiedList = new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            Log.d("rahul branch", "in Do in background");
            publishProgress("Lorry Image"); // Calls onProgressUpdate()

            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);


                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(URL);
                //ArrayList<String> response=null;
                try {

                    httpTransport.call(NAMESPACE + METHOD, envelop);

                    SoapObject result = (SoapObject) envelop.getResponse();

                    //Log.d("Result IS Branch:--",String.valueOf(result.getProperty(0)));

                    SoapObject array = (SoapObject) result.getProperty(0);

                    //Log.d("WS", String.valueOf(array.getPropertyCount()));

                    //simplifiedList.add("All");

                    for (int i = 0; i < array.getPropertyCount(); i++) {
                        SoapObject arrayValue = (SoapObject) array.getProperty(i);

                        simplifiedList.add(arrayValue.getProperty(0).toString());

                        //Log.d("ALL1", String.valueOf(arrayValue.getProperty(0)));

                    }
                    if (simplifiedList.equals("anyType{}")) {
                        simplifiedList.add("Not Available");
                    }
                } catch (AsynchronousCloseException e) {

                    e.getMessage();

                }
            } catch (Exception e) {
                e.getMessage();

                e.printStackTrace();

            }
            return simplifiedList;

        }

        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();
            try {

                @SuppressWarnings({"unchecked", "rawtypes"})
                ArrayAdapter adapter = new ArrayAdapter
                        (context, android.R.layout.simple_dropdown_item_1line, simplifiedList);

                adapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);


                divisionautobox.setThreshold(1);
                divisionautobox.setAdapter(adapter);
                divisionautobox.setMinWidth(14);


            } catch (Exception ex) {

                ex.printStackTrace();
                ex.getMessage();

            }


        }
    }

    public class AsyncTaskBranchCity extends AsyncTask<String, String, ArrayList<String>> {

        String URL = "http://www.tcil.com/WebServices/TCIL_BranchSearch/BranchSearch.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "BranchCity";

        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;

        public AsyncTaskBranchCity(Context context) {
            this.context = context;
        }

        //
        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            citybranch = new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            Log.d("rahul branch", "in Do in background");
            publishProgress("Lorry Image"); // Calls onProgressUpdate()

            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);


                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(URL);
                //ArrayList<String> response=null;
                try {

                    httpTransport.call(NAMESPACE + METHOD, envelop);

                    SoapObject result = (SoapObject) envelop.getResponse();

                    //Log.d("Result City Branch IS:--",String.valueOf(result.getProperty(0)));

                    SoapObject array = (SoapObject) result.getProperty(0);

                    //Log.d("WS", String.valueOf(array.getPropertyCount()));

                    citybranch.add("All");

                    for (int i = 0; i < array.getPropertyCount(); i++) {
                        SoapObject arrayValue = (SoapObject) array.getProperty(i);

                        citybranch.add(arrayValue.getProperty(0).toString());


                        //Log.d("ALL1", String.valueOf(arrayValue.getProperty(0)));

                    }
                    if (citybranch.equals("anyType{}")) {
                        citybranch.add("Not Available");
                    }
                } catch (AsynchronousCloseException e) {

                    e.getMessage();

                }
            } catch (Exception e) {
                e.getMessage();

                e.printStackTrace();

            }
            return citybranch;

        }

        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();
            try {

                @SuppressWarnings({"unchecked", "rawtypes"})
                ArrayAdapter adapter = new ArrayAdapter
                        (context, android.R.layout.simple_dropdown_item_1line, citybranch);
                adapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
                cityautobox.setThreshold(0 - 6);
                //activityautobox.setThreshold(4);
                cityautobox.setAdapter(adapter);
//				
//	 		       arrayAdapter= new ArrayAdapter<String>(context,android.R.layout.simple_spinner_item,citybranch);
// 		        
// 		           arrayAdapter.setDropDownViewResource(android.R.layout.simple_list_item_single_choice);
// 		       
// 		          city.setAdapter(arrayAdapter);

            } catch (Exception ex) {

                ex.printStackTrace();
                ex.getMessage();

            }
        }
    }

    public class AsyncTaskBranchActivity extends AsyncTask<String, String, ArrayList<String>> {
        String URL = "http://www.tcil.com/WebServices/TCIL_BranchSearch/BranchSearch.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "BranchActivity";

        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;

        public AsyncTaskBranchActivity(Context context) {
            this.context = context;
        }

        //
        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            branchactivity = new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            Log.d("rahul branch", "in Do in background");
            publishProgress("Lorry Image"); // Calls onProgressUpdate()

            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);


                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(URL);

                try {

                    httpTransport.call(NAMESPACE + METHOD, envelop);

                    SoapObject result = (SoapObject) envelop.getResponse();

                    //Log.d("Branch Activity  IS:--",String.valueOf(result.getProperty(0)));

                    SoapObject array = (SoapObject) result.getProperty(0);

                    //Log.d("WS", String.valueOf(array.getPropertyCount()));

                    branchactivity.add("All");

                    for (int i = 0; i < array.getPropertyCount(); i++) {
                        SoapObject arrayValue = (SoapObject) array.getProperty(i);


                        branchactivity.add(arrayValue.getProperty(0).toString());


                        //Log.d("ALL1", String.valueOf(arrayValue.getProperty(0)));

                    }
                    if (branchactivity.equals("anyType{}")) {
                        branchactivity.add("Not Available");
                    }
                } catch (AsynchronousCloseException e) {

                    e.getMessage();

                }
            } catch (Exception e) {
                e.getMessage();

                e.printStackTrace();

            }
            return branchactivity;

        }

        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();
            try {

//	 		       arrayAdapter= new ArrayAdapter<String>(context,android.R.layout.simple_spinner_item,branchactivity);
// 		        
// 		           arrayAdapter.setDropDownViewResource(android.R.layout.simple_list_item_single_choice);
// 		           //adapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item);
// 		           activity.setAdapter(arrayAdapter);

                @SuppressWarnings({"unchecked", "rawtypes"})
                ArrayAdapter adapter = new ArrayAdapter
                        (context, android.R.layout.simple_dropdown_item_1line, branchactivity);
                adapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
                activityautobox.setThreshold(1);
                activityautobox.setMinWidth(14);
                activityautobox.setAdapter(adapter);


            } catch (Exception ex) {

                ex.printStackTrace();
                ex.getMessage();

            }


        }
    }

    //////////////////
    public class AsyncTaskSearch_Branch extends AsyncTask<String, String, ArrayList<String>> {

        String URL = "http://www.tcil.com/WebServices/TCIL_BranchSearch/BranchSearch.asmx";
        final String NAMESPACE_SearchBranch = "http://tempuri.org/";
        final String METHOD_SearchBranch = "SearchBranch";

        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;

        public AsyncTaskSearch_Branch(Context context) {
            this.context = context;
        }

        //
        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            search_branch = new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            Log.d("rahul branch", "in Do in background");
            publishProgress("Branch"); // Calls onProgressUpdate()

            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE_SearchBranch, METHOD_SearchBranch);

                Log.d("Rahul Singh--------------------->", "Rahul Singh");


//		         Divison_Name=divisionautobox.getText().toString();
//		         City_Detail=cityautobox.getText().toString();
//		         Activity_Br=activityautobox.getText().toString();
//		         Addrerss_Detail=address.getText().toString();
//		         PinCode_detail=pincode.getText().toString();
                PropertyInfo pi = new PropertyInfo();
                pi.setName("DivisionName");
                pi.setValue(divisionautobox.getText().toString());
                //Log.e("Divison_Name--------------------->", divisionautobox.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("Address");
                pi.setValue(address.getText().toString());
                //Log.e("Addrerss_Detail--------------------->", address.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("City");
                pi.setValue(cityautobox.getText().toString());
                //Log.e("City_Detail--------------------->", cityautobox.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("PinCode");
                pi.setValue(pincode.getText().toString());
                // Log.e("PinCode_detail--------------------->", pincode.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);


                pi = new PropertyInfo();
                pi.setName("Activity");
                pi.setValue(activityautobox.getText().toString());
                //Log.e("Activity_Br--------------------->", activityautobox.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(URL);
                //ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE_SearchBranch + METHOD_SearchBranch, envelop);

                    SoapObject result = (SoapObject) envelop.getResponse();

                    // Log.d("Result IS Hole:--",String.valueOf(result.getProperty(0)));

                    SoapObject array = (SoapObject) result.getProperty(0);

                    //Log.d("WS", String.valueOf(array.getPropertyCount()));

//                     totalcount=String.valueOf(array.getPropertyCount());
//                     
//                     Toast.makeText(getApplicationContext(),"Total Value is:"+totalcount, Toast.LENGTH_LONG).show();


                    // Log.d("Total Value------", String.valueOf(array.getPropertyCount()));


                    for (int i = 0; i < array.getPropertyCount(); i++) {
                        SoapObject arrayValue = (SoapObject) array.getProperty(i);


                        result_data = arrayValue.toString();

                        // Log.d("Result Thakur Sahab", result_data);

                        //Log.d("Branch_Search Data--ALL", String.valueOf(array.getProperty(i)));

                        Division_Name = arrayValue.getProperty(0).toString();

                        // Log.d("Division_Name", Division_Name);

                        if (Division_Name.equalsIgnoreCase("anyType{}")) {
                            Division_Name = "Not Available";
                        }

                        Branch_Name = arrayValue.getProperty(1).toString();

                        //Log.d("Branch_Name", Branch_Name);
                        if (Branch_Name.equalsIgnoreCase("anyType{}")) {
                            Branch_Name = "Not Available";
                        }

                        Activity_Desc = arrayValue.getProperty(2).toString();

                        //Log.d("Activity_Desc", Activity_Desc);
                        if (Activity_Desc.equalsIgnoreCase("anyType{}")) {
                            Activity_Desc = "Not Available";
                        }

                        Lattitue = arrayValue.getProperty(3).toString();

                        // Log.d("Lattitue", Lattitue);
                        if (Lattitue.equalsIgnoreCase("anyType{}")) {
                            Lattitue = "Not Available";
                        }

                        Longitude = arrayValue.getProperty(4).toString();

                        //Log.d("Longitude", Longitude);
                        if (Longitude.equalsIgnoreCase("anyType{}")) {
                            Longitude = "Not Available";
                        }

                        Address = arrayValue.getProperty(5).toString();

                        //Log.d("Address", Address);
                        if (Address.equalsIgnoreCase("anyType{}")) {
                            Address = "Not Available";
                        }
                        City_Name = arrayValue.getProperty(6).toString();

                        //Log.d("City_Name", City_Name);
                        if (City_Name.equalsIgnoreCase("anyType{}")) {
                            City_Name = "Not Available";
                        }
                        State_Code = arrayValue.getProperty(7).toString();

                        // Log.d("State_Code", State_Code);
                        if (State_Code.equalsIgnoreCase("anyType{}")) {
                            State_Code = "Not Available";
                        }
                        Pin_Code = arrayValue.getProperty(8).toString();

                        // Log.d("Pin_Code", Pin_Code);
                        if (Pin_Code.equalsIgnoreCase("anyType{}")) {
                            Pin_Code = "Not Available";
                        }
                        STD_Code = arrayValue.getProperty(9).toString();

                        // Log.d("STD_Code", STD_Code);
                        if (STD_Code.equalsIgnoreCase("anyType{}")) {
                            STD_Code = "Not Available";
                        }
                        Telephone_No = arrayValue.getProperty(10).toString();

                        //Log.d("Telephone_No", Telephone_No);
                        if (Telephone_No.equalsIgnoreCase("anyType{}")) {
                            Telephone_No = "Not Available";
                        }
                        Mobile_No = arrayValue.getProperty(11).toString();

                        //Log.d("Mobile_No", Mobile_No);
                        if (Mobile_No.equalsIgnoreCase("anyType{}")) {
                            Mobile_No = "Not Available";
                        }
                        Email_Id = arrayValue.getProperty(12).toString();

                        //Log.d("Email_Id", Email_Id);
                        if (Email_Id.equalsIgnoreCase("anyType{}")) {
                            Email_Id = "Not Available";
                        }
                        TollFree_No = arrayValue.getProperty(13).toString();

                        //Log.d("TollFree_No", TollFree_No);
                        if (TollFree_No.equalsIgnoreCase("anyType{}")) {
                            TollFree_No = "Not Available";
                        }
                        if (newlist != null) {
                            search_branch.add(City_Name);
                            search_branch.add(Branch_Name);
                            search_branch.add(Activity_Desc);

                        }

                    }


                } catch (AsynchronousCloseException e) {

                    e.getMessage();

                }
            } catch (Exception e) {
                e.getMessage();

                e.printStackTrace();

            }
            return search_branch;

        }

        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();
            try {
                Divison_N = divisionautobox.getText().toString();
                City_Detail = cityautobox.getText().toString();
                Activity_Br = activityautobox.getText().toString();
                Addrerss_Detail = address.getText().toString();
                PinCode_detail = pincode.getText().toString();


                Branch_Cargo_Status adapter = new Branch_Cargo_Status(context, search_branch);
                newlist.setAdapter(adapter);
            } catch (Exception ex) {

                ex.printStackTrace();
                ex.getMessage();

            }


        }
    }
}