package com.tciexp.ba;

import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;

import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.user.employee.Staff_Sub_Menu_1;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.Util;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

/**
 * Created by IT_NAVDEEP on 9/7/2017.
 */

public class StaffMainMenuGrid extends Activity {
    private static final String TAG = "StaffMainMenuGrid";
    private Context context;
    private GridView gridView;
    private MenuAdapter adapter;
    //    private String[] mMenuItems = {"Dem Approval", "Docket Tracking", "Freight Calculator", "Branch Locator", "Pan Enquiry"};
    private String ba_name_det, brnch_name, ba_cde, usertype;
    private ArrayList<String> gridList = new ArrayList<>();
    //    private ArrayList<String> apiResultList = new ArrayList<>();
//    private HashMap<String, String> hashTable = new HashMap<>();
    private Hashtable<String, String> hashTable = new Hashtable<String, String>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.generic_grid);

        context = this;
        gridView = (GridView) findViewById(R.id.gridview);

        // Set ActionBar
        ActionBar actionBar = getActionBar();
        customizeActionBar(actionBar);

        // Extras
        Intent intent = getIntent();
        ba_name_det = intent.getExtras().getString("baname");
        brnch_name = intent.getExtras().getString("brnch_cde");
        ba_cde = intent.getExtras().getString("BA_CODE_dt");
        usertype = intent.getExtras().getString("User_Type_dt");

        if (Util.isNetworkAvailable(this)) {
            new AsyncGridMenuList().execute();
        } else {
            gridList.clear();
            gridList.add("DOCKET TRACKING");
            gridList.add("FREIGHT CALCULATOR");
            gridList.add("BRANCH LOCATOR");
            adapter = new MenuAdapter(gridList);
            gridView.setAdapter(adapter);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    public void customizeActionBar(ActionBar actionBar) {
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
        getActionBar().setDisplayHomeAsUpEnabled(false);
    }

    public class MenuAdapter extends BaseAdapter {
        String[] menuItems;
        ArrayList<String> gridList;
        int[] imgRes = {R.drawable.transaction, R.drawable.enqiory,
                R.drawable.ic_consignment, R.drawable.ic_calculator,
                R.drawable.ic_locator};

        public MenuAdapter(String[] menuItems) {
            this.menuItems = menuItems;
        }

        public MenuAdapter(ArrayList<String> gridList) {
            this.gridList = gridList;
        }

        @Override
        public int getCount() {
            return gridList.size();
        }

        @Override
        public Object getItem(int position) {
            return gridList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(final int position, View convertView, ViewGroup parent) {
            final MenuViewHolder holder;
            if (convertView == null) {
                //convertView = LayoutInflater.from(StaffMainMenuGrid.this).inflate()
                convertView = LayoutInflater.from(StaffMainMenuGrid.this).inflate(R.layout.generic_grid_item_row, parent, false);
                holder = new MenuViewHolder();
                holder.title = (TextView) convertView.findViewById(R.id.txt_item_name);
                holder.cardView = (CardView) convertView.findViewById(R.id.generic_grid_card_view);
                holder.image = (ImageView) convertView.findViewById(R.id.img_grid_item_image);
                convertView.setTag(holder);
            } else {
                holder = (MenuViewHolder) convertView.getTag();
            }
            holder.title.setText(gridList.get(position));

            holder.image.setImageResource(imgRes[position]);

            holder.cardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    TextView textView = (TextView) holder.cardView.findViewById(R.id.txt_item_name);
                    String title = textView.getText().toString();
                    if (title.equals("DOCKET TRACKING")) {
                        // Docket Tracking
                        Intent tracking = new Intent(StaffMainMenuGrid.this, TciExpressConsignmentTracking.class);
                        tracking.putExtra("BA_Name_dt", "UserName");
                        startActivity(tracking);
                    } else if (title.equals("FREIGHT CALCULATOR")) {
//                        Intent calculator = new Intent(StaffMainMenuGrid.this, TciExpressFreightCalculator.class);
                        Intent tr = new Intent(StaffMainMenuGrid.this, MsrHelpEnquiryActivity.class);
                        tr.putExtra("BA_Name_dt", "UserName");

                        tr.putExtra("baName", Util.getStringPreferences(context,
                                Util.PREFS_SESSION_BA_NAME, ""));
                        tr.putExtra("branch", Util.getStringPreferences(context,
                                Util.PREFS_SESSION_BRANCH_CODE, ""));
                        tr.putExtra("baCode", Util.getStringPreferences(context,
                                Util.PREFS_SESSION_BA_CODE, ""));
                        startActivity(tr);
                    } else if (title.equals("BRANCH LOCATOR")) {
                        Intent tr = new Intent(StaffMainMenuGrid.this, TciExpressBranchLocator.class);
                        tr.putExtra("BA_Name_dt", "UserName");
                        startActivity(tr);
                    } else {
                        Enumeration<String> enumer = hashTable.keys();
                        while (enumer.hasMoreElements()) {
                            String keyFromTable = (String) enumer.nextElement();
                            if (keyFromTable.equals(title)) {
                                String Get_ID = hashTable.get(keyFromTable);
                                Intent intent = new Intent(StaffMainMenuGrid.this, Staff_Sub_Menu_1.class);
                                intent.putExtra("Get_ID", Get_ID.toString());
                                intent.putExtra("BA_CODE_dt", ba_cde.toString());
                                intent.putExtra("checked", keyFromTable.toString());
                                intent.putExtra("ba_name_det", ba_name_det.toString());
                                startActivity(intent);
                            }
                            System.out.println(keyFromTable + " = " + hashTable.get(keyFromTable));
                        }
                    }
                }
            });
            return convertView;
        }

        private class MenuViewHolder {
            private TextView title;
            private CardView cardView;
            private ImageView image;
        }
    }


    public class AsyncGridMenuList extends AsyncTask<String, String, ArrayList<String>> {
        //String URL_Main_Menu = "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        // String URL_Main_Menu="http://124.7.209.84/BA_WebService/service.asmx";
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "UserMainMenu";
        //  private ArrayList<String> resp;
        public ProgressDialog dialog;
        public ArrayList<String> values;
        String StringUrl = Util.TestURL(StaffMainMenuGrid.this);

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            //dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(StaffMainMenuGrid.this, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            //simplifiedList=new ArrayList<String>();
        }

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            ArrayList<String> responseList = new ArrayList<>();
            publishProgress("Staff MENU"); // Calls onProgressUpdate()
            try {
                // SoapEnvelop.VER11 is SOAP Version 1.1 constant
                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                PropertyInfo pi = new PropertyInfo();
                pi.setName("staff_code"); //a is the parameter which is in webservice
                pi.setValue(ba_cde.toString());
                Log.e("User_Type", ba_cde.toString());//here a is the value which is passed to the parametr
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

                   // Log.d("Staff Menu", array.toString());
                    for (int i = 0; i < array.getPropertyCount(); i++) {
                        String staffmaindata = array.getProperty(i).toString();

                        String staffhold[] = staffmaindata.split("\\|");
                        String menuid = staffhold[0].toString();
                        String menuname = staffhold[1].toString();
                        responseList.add(menuname.toString());

                        hashTable.put(menuname, menuid);

                        Log.e("Menu_Name", menuname);
                        Log.e("Menu_ID", menuid);
                    }
                } catch (XmlPullParserException e) {
                    e.printStackTrace();

                }
            } catch (Exception e) {
                e.printStackTrace();
            }
//            apiResultList.addAll(responseList);
            return responseList;
        }


        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();

            gridList.clear();
            for (int i = 0; i < result.size(); i++) {
                gridList.add(result.get(i));
            }
            gridList.add("DOCKET TRACKING");
            gridList.add("FREIGHT CALCULATOR");
            gridList.add("BRANCH LOCATOR");
            adapter = new MenuAdapter(gridList);
            gridView.setAdapter(adapter);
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
       // Log.d("backBtn:: ==> ", "backButtonHandler: " + Util.currentDate());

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
                        Intent intent = new Intent(StaffMainMenuGrid.this, BA_Login.class);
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
                        Intent intent = new Intent(StaffMainMenuGrid.this, BA_Login.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        intent.putExtra("userLogoutChoice", "exit");
                        startActivity(intent);
                    }
                });
        // Showing Alert Message
        alertDialog.show();
    }
}
