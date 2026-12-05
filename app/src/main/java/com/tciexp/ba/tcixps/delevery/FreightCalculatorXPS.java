package com.tciexp.ba.tcixps.delevery;

import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;
import org.json.JSONObject;

import com.tciexp.ba.user.commons.TciExpressFreightCalculatorAdapterXPS;
import com.tciexp.ba.util.CRMAlertBox;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;


import com.tciexp.ba.R;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

public class FreightCalculatorXPS extends Activity implements OnClickListener {
    AutoCompleteTextView btnFromLtl, btnToLtl;
    Button btnCalculate;
    ArrayList<String> arraylistCity;
    LinearLayout llSearch, llValue;
    ListView list;
    TciExpressFreightCalculatorAdapterXPS adapter;
    Context context;
    String flag, strFromCode, strToCode;
    public static ArrayList<HashMap<String, String>> arraylist;
    public static String NAME = "NAME";
    public static String VALUE = "VALUE";
    TextView txtFrom, txtTo;

    @SuppressLint("NewApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // TODO Auto-generated method stub
        super.onCreate(savedInstanceState);
        setContentView(R.layout.freight_main_xps);
        context = this;
        btnCalculate = (Button) findViewById(R.id.btn_freight_calculate);
        btnCalculate.setOnClickListener(this);
        btnFromLtl = (AutoCompleteTextView) findViewById(R.id.btn_from_ltl);
        list = (ListView) findViewById(R.id.listview_freight);
        btnToLtl = (AutoCompleteTextView) findViewById(R.id.btn_to_ltl);
        llSearch = (LinearLayout) findViewById(R.id.ll_freight_search);
        llValue = (LinearLayout) findViewById(R.id.ll_freight_value);
        txtFrom = (TextView) findViewById(R.id.first);
        txtTo = (TextView) findViewById(R.id.second);
        arraylistCity = new ArrayList<>();
        android.app.ActionBar actionBar = getActionBar();

        actionBar.setIcon(R.drawable.tci_express_logo_main);

        actionBar.show();

        actionBar.setDisplayShowTitleEnabled(false);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
        new GetLocation().execute();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // TODO Auto-generated method stub
        int menu = item.getItemId();
        switch (menu) {
            case android.R.id.home:
                finish();
                break;

            default:
                break;
        }

        return super.onOptionsItemSelected(item);
    }

    class GetLocation extends AsyncTask<Void, Void, Void> {
        ProgressDialog pDialog;

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            pDialog = new ProgressDialog(context);
            pDialog.setMessage("Fetching all locations..");
            pDialog.setCancelable(false);
            pDialog.show();

            super.onPreExecute();
        }

        @Override
        protected Void doInBackground(Void... params) {
            // TODO Auto-generated method stub
            HashMap<String, String> map = new HashMap<String, String>();

            CRMSoapCall call = new CRMSoapCall();
            try {
                String response = call.SoapCallingSTR(Util.TestURL(FreightCalculatorXPS.this),
                        "GetAllCity", Util.NameSpace(), map);
                // JSONObject jsonObject = new JSONObject(response);
                JSONArray array = new JSONArray(response);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject jsonObj = array.getJSONObject(i);

                    arraylistCity.add(jsonObj.getString("NAME"));

                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            // TODO Auto-generated method stub
            pDialog.dismiss();
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                    FreightCalculatorXPS.this,
                    android.R.layout.simple_dropdown_item_1line, arraylistCity);
            btnFromLtl.setAdapter(adapter);
            btnToLtl.setAdapter(adapter);
            super.onPostExecute(result);
        }
    }

    class SearchLocation extends AsyncTask<Void, Void, Void> {
        ProgressDialog pDialog;
        String response;

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            pDialog = new ProgressDialog(context);
            pDialog.setMessage("Please Wait..");
            pDialog.setCancelable(false);
            pDialog.show();
            arraylist = new ArrayList<>();
            super.onPreExecute();
        }

        @Override
        protected Void doInBackground(Void... params) {
            // TODO Auto-generated method stub
            HashMap<String, String> map = new HashMap<String, String>();
            try {
                map.put("from_city", strFromCode);
                map.put("to_city", strToCode);
            } catch (Exception e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }

            CRMSoapCall call = new CRMSoapCall();
            try {
                response = call.SoapCallingSTR(Util.TestURL(FreightCalculatorXPS.this),
                        "FreightCalculator", Util.NameSpace(), map);
                //JSONObject jsonObject = new JSONObject(response);
                JSONArray array = new JSONArray(response);
                for (int i = 0; i < array.length(); i++) {

                    JSONObject jsonObj = array.getJSONObject(i);


                    HashMap<String, String> hashmap = new HashMap<>();
                    hashmap.put(NAME, jsonObj.getString(NAME));
                    hashmap.put(VALUE, jsonObj.getString(VALUE));


                    arraylist.add(hashmap);


                }

            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            // TODO Auto-generated method stub
            pDialog.dismiss();
            txtFrom.setText(strFromCode);
            txtTo.setText(strToCode);
            adapter = new TciExpressFreightCalculatorAdapterXPS(FreightCalculatorXPS.this,
                    arraylist, arraylist.size());
            list.setAdapter(adapter);
            hideKeypad(FreightCalculatorXPS.this);

            if (arraylist.size() == 1) {
                CRMAlertBox alert = new CRMAlertBox(context);
                alert.setMessage(arraylist.get(0).get(VALUE));
                alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // TODO Auto-generated method stub
                        dialog.dismiss();
                    }
                });
                alert.show();
            } else {

                llSearch.setVisibility(View.GONE);
                llValue.setVisibility(View.VISIBLE);

            }
            super.onPostExecute(result);
        }
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        String FromCode = btnFromLtl.getText().toString();
        String TOCode = btnToLtl.getText().toString();
        if (FromCode.length() != 0 && TOCode.length() != 0) {
            strFromCode = FromCode;
            strToCode = TOCode;
            new SearchLocation().execute();
        } else {
            CRMAlertBox alert = new CRMAlertBox(context);
            alert.setMessage("Select From and To branch first.");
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

    public static void hideKeypad(Activity activity) {
        if (activity != null) {
            try {
                InputMethodManager inputMethodManager = (InputMethodManager) activity
                        .getSystemService(Context.INPUT_METHOD_SERVICE);
                inputMethodManager.hideSoftInputFromWindow(activity
                        .getCurrentFocus().getWindowToken(), 0);
            } catch (Exception e) {
            }
        }
    }
}
