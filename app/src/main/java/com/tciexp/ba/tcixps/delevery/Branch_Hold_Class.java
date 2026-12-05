package com.tciexp.ba.tcixps.delevery;

import java.nio.channels.AsynchronousCloseException;
import java.util.ArrayList;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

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
import android.widget.ListView;
import android.widget.AdapterView.OnItemClickListener;

public class Branch_Hold_Class extends Activity {
    public ProgressDialog dialog;
    String Hold_Divison_N;
    String Hold_City_Detail;
    String Hold_Activity_Br;
    String Hold_Addrerss_Detail;
    String Hold_PinCode_detail;
    String rs1, rs2, rs3, rs4, rs5;
    String Division_Name;
    String Branch_Name;
    String Address;
    String City_Name;
    String State_Code;
    String Pin_Code;
    String Telephone_No;
    String Mobile_No;
    String Email_Id;
    String TollFree_No;
    String STD_Code;
    String Lattitue;
    String Longitude;
    String Activity_Desc;
    SoapObject branchdataArray = null;
    Context context;
    ListView lv;
    String branch_name_d;
    // String ba_name_r=BA_Login.ba_name;
    ArrayList<String> search_branch = new ArrayList<String>();

    @SuppressLint("NewApi")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.branch_track_hold);

        context = this;

        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        getActionBar().setDisplayHomeAsUpEnabled(true);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));

//        Intent intent = getIntent();
//	    
//	    branch_name_d = intent.getExtras().getString("brnch_cde");

        Bundle b = getIntent().getExtras();
        if (b != null) {
            rs1 = b.getString("Divison_NDT");
            rs2 = b.getString("City_DetailDT");
            rs3 = b.getString("Activity_BrDT");
            rs4 = b.getString("Addrerss_DetailDT");
            rs5 = b.getString("PinCode_detailDT");
            branch_name_d = b.getString("BA_Name_dt");

        }

        lv = (ListView) findViewById(R.id.listview_for_holddata101);

        if (isNetworkAvailable(context)) {
            AsyncTaskSearch_Branch branch_search_rnnr = new AsyncTaskSearch_Branch(context);

            branch_search_rnnr.execute();
        } else {
            AlertDialog.Builder builder1 = new AlertDialog.Builder(context);

            builder1.setMessage("No Network !"
                    + "  " + "Please Check Internet Connection !");
            builder1.setCancelable(true);

            builder1.setPositiveButton("OK",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                            Branch_Hold_Class.this.finish();

                        }
                    });


            AlertDialog alert11 = builder1.create();
            alert11.show();
        }

//			if(search_branch!=null)
//			{
        lv.setOnItemClickListener(new OnItemClickListener() {


            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {


                Intent intent = new Intent(context, TCI_Branch_Detail.class);

                intent.putExtra("BA_Name_dt", branch_name_d.toString());

                Bundle b = new Bundle();

                SoapObject selectedBranchData = (SoapObject) branchdataArray.getProperty(position);

                //Log.e("Rahul", String.valueOf(selectedBranchData));

                if (selectedBranchData.getProperty(0).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("DivisonName_TCI", "Not Available");
                    Log.d("GGG", "Hello");

                } else {
                    b.putString("DivisonName_TCI", selectedBranchData.getProperty(0).toString());
                }

                if (selectedBranchData.getProperty(1).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("BranchName_TCI", "Not Available");

                } else {
                    b.putString("BranchName_TCI", selectedBranchData.getProperty(1).toString());
                }

                if (selectedBranchData.getProperty(2).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("ActivityDesk_TCI", "Not Available");

                } else {
                    b.putString("ActivityDesk_TCI", selectedBranchData.getProperty(2).toString());
                }


                if (selectedBranchData.getProperty(3).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("Lattitue_TCI", "Not Available");
                } else {
                    b.putString("Lattitue_TCI", selectedBranchData.getProperty(3).toString());
                }
                if (selectedBranchData.getProperty(4).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("Longitude_TCI", "Not Available");
                } else {
                    b.putString("Longitude_TCI", selectedBranchData.getProperty(4).toString());
                }
                if (selectedBranchData.getProperty(5).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("AddressName_TCI", "Not Available");
                } else {
                    b.putString("AddressName_TCI", selectedBranchData.getProperty(5).toString());
                }

                if (selectedBranchData.getProperty(6).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("CityName_TCI", "Not Available");
                } else {
                    b.putString("CityName_TCI", selectedBranchData.getProperty(6).toString());
                }
                if (selectedBranchData.getProperty(7).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("StateCode_TCI", "Not Available");
                } else {
                    b.putString("StateCode_TCI", selectedBranchData.getProperty(7).toString());
                }
                if (selectedBranchData.getProperty(8).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("PinCodeName_TCI", "Not Available");
                } else {
                    b.putString("PinCodeName_TCI", selectedBranchData.getProperty(8).toString());
                }
                if (selectedBranchData.getProperty(9).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("STDCode_TCI", "Not Available");
                } else {
                    b.putString("STDCode_TCI", selectedBranchData.getProperty(9).toString());
                }
                if (selectedBranchData.getProperty(10).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("TelephoneNo_TCI", "Not Available");
                } else {
                    b.putString("TelephoneNo_TCI", selectedBranchData.getProperty(10).toString());
                }
                if (selectedBranchData.getProperty(11).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("MobileNo_TCI", "Not Available");
                } else {
                    b.putString("MobileNo_TCI", selectedBranchData.getProperty(11).toString());
                }
                if (selectedBranchData.getProperty(12).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("EmailId_TCI", "Not Available");
                } else {
                    b.putString("EmailId_TCI", selectedBranchData.getProperty(12).toString());
                }
                if (selectedBranchData.getProperty(13).toString().equalsIgnoreCase("anyType{}")) {
                    b.putString("TollfreeNo_TCI", "Not Available");
                } else {
                    b.putString("TollfreeNo_TCI", selectedBranchData.getProperty(13).toString());
                }

                intent.putExtras(b);
                startActivity(intent);

            }
        });

    }

    public boolean onCreateOptionsMenu(Menu menu) {

        menu.add(branch_name_d.toString()).setShowAsAction(1);
        // Log.d("Err", tableRow.getProperty(0).toString());

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                Branch_Hold_Class.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public boolean isNetworkAvailable(Context ctx) {
        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting() && cm.getActiveNetworkInfo().
                isAvailable() && cm.getActiveNetworkInfo().isConnected()) {
            return true;
        } else {
            return false;
        }
    }

    public class AsyncTaskSearch_Branch extends AsyncTask<String, String, ArrayList<String>> {

        String URL = "http://www.tcil.com/WebServices/TCIL_BranchSearch/BranchSearch.asmx";
        final String NAMESPACE_SearchBranch = "http://tempuri.org/";
        final String METHOD_SearchBranch = "SearchBranch";

        public Context context;
        public ArrayList<String> values;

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
            //search_branch=new ArrayList<String>();
        }

        @SuppressWarnings("unused")
        @Override
        protected ArrayList<String> doInBackground(String... params) {
            Log.d("rahul branch", "in Do in background");
            publishProgress("Branch"); // Calls onProgressUpdate()

            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE_SearchBranch, METHOD_SearchBranch);

                Log.d("Rahul Singh--------------------->", "Rahul Singh");


//			         rs1 = b.getString("Divison_NDT");
//					 rs2 = b.getString("City_DetailDT");
//					 rs3 = b.getString("Activity_BrDT");
//					 rs4 = b.getString("Addrerss_DetailDT");
//					 rs5 = b.getString("PinCode_detailDT");


                PropertyInfo pi = new PropertyInfo();
                pi.setName("DivisionName");
                pi.setValue(rs1);
                //Log.e("D1--------------------->", rs1);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("Address");
                pi.setValue(rs4);
                //Log.e("A1--------------------->", rs4);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("City");
                pi.setValue(rs2);
                //Log.e("C1--------------------->", rs2);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("PinCode");
                pi.setValue(rs5);
                //Log.e("P1--------------------->", rs5);
                pi.setType(String.class);
                request.addProperty(pi);


                pi = new PropertyInfo();
                pi.setName("Activity");
                pi.setValue(rs3);
                //Log.e("Act1--------------------->", rs3);
                pi.setType(String.class);
                request.addProperty(pi);

                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(URL);
                //ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE_SearchBranch + METHOD_SearchBranch, envelop);

                    SoapObject result = (SoapObject) envelop.getResponse();

                    //Log.d("Result IS:--",String.valueOf(result.getProperty(0)));

                    branchdataArray = (SoapObject) result.getProperty(0);

                    // Log.d("Array", String.valueOf(branchdataArray));

                    //Log.d("WS", String.valueOf(branchdataArray.getPropertyCount()));


                    //Log.d("Total Value------", String.valueOf(branchdataArray.getPropertyCount()));


                    for (int i = 0; i < branchdataArray.getPropertyCount(); i++) {
                        SoapObject arrayValue = (SoapObject) branchdataArray.getProperty(i);


                        //Log.d("Branch_Search Data--ALL", String.valueOf(branchdataArray.getProperty(i)));

                        Division_Name = arrayValue.getProperty(0).toString();


                        if (Division_Name.equalsIgnoreCase("anyType{}")) {
                            Division_Name = "Not Available";
                        }

                        Branch_Name = arrayValue.getProperty(1).toString();


                        if (Branch_Name.equalsIgnoreCase("anyType{}")) {
                            Branch_Name = "Not Available";
                        }

                        Activity_Desc = arrayValue.getProperty(2).toString();


                        if (Activity_Desc.equalsIgnoreCase("anyType{}")) {
                            Activity_Desc = "Not Available";
                        }

                        Lattitue = arrayValue.getProperty(3).toString();


                        if (Lattitue.equalsIgnoreCase("anyType{}")) {
                            Lattitue = "Not Available";
                        }

                        Longitude = arrayValue.getProperty(4).toString();


                        if (Longitude.equalsIgnoreCase("anyType{}")) {
                            Longitude = "Not Available";
                        }

                        Address = arrayValue.getProperty(5).toString();


                        if (Address.equalsIgnoreCase("anyType{}")) {
                            Address = "Not Available";
                        }
                        City_Name = arrayValue.getProperty(6).toString();


                        if (City_Name.equalsIgnoreCase("anyType{}")) {
                            City_Name = "Not Available";
                        }
                        State_Code = arrayValue.getProperty(7).toString();


                        if (State_Code.equalsIgnoreCase("anyType{}")) {
                            State_Code = "Not Available";
                        }
                        Pin_Code = arrayValue.getProperty(8).toString();


                        if (Pin_Code.equalsIgnoreCase("anyType{}")) {
                            Pin_Code = "Not Available";
                        }
                        STD_Code = arrayValue.getProperty(9).toString();


                        if (STD_Code.equalsIgnoreCase("anyType{}")) {
                            STD_Code = "Not Available";
                        }
                        Telephone_No = arrayValue.getProperty(10).toString();


                        if (Telephone_No.equalsIgnoreCase("anyType{}")) {
                            Telephone_No = "Not Available";
                        }
                        Mobile_No = arrayValue.getProperty(11).toString();


                        if (Mobile_No.equalsIgnoreCase("anyType{}")) {
                            Mobile_No = "Not Available";
                        }
                        Email_Id = arrayValue.getProperty(12).toString();


                        if (Email_Id.equalsIgnoreCase("anyType{}")) {
                            Email_Id = "Not Available";
                        }
                        TollFree_No = arrayValue.getProperty(13).toString();


                        if (TollFree_No.equalsIgnoreCase("anyType{}")) {
                            TollFree_No = "Not Available";
                        }


                        if (arrayValue != null) {
                            search_branch.add(City_Name);
                            search_branch.add(Branch_Name);
                            search_branch.add(Activity_Desc);

                        } else {
                            search_branch.add("No Data");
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
            dialog.cancel();
            try {
                Branch_Cargo_Status adapter = new Branch_Cargo_Status(context, search_branch);
                lv.setAdapter(adapter);
            } catch (Exception ex) {

                ex.printStackTrace();
                ex.getMessage();

            }


        }
    }
}