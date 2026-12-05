package com.tciexp.ba.user.commons;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.util.CRMAlertBox;
import com.tciexp.ba.util.CRMSharedValues;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 7/14/2017.
 */

public class TciExpressFreightCalculator extends Activity implements View.OnClickListener {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private ProgressDialog mPdialog;

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    AutoCompleteTextView btnFromLtl, btnToLtl;
    Button btnCalculate, btnIntCalculate;
    ArrayList<String> arraylistCity, arrayListCountry, arrayListDoc;
    LinearLayout llSearch, llValue, llIntSearch, llIntValue;
    ListView list, listInt;
    Spinner spinnerCountry, spinnerDoc;
    TciExpressFreightCalculatorAdapterXPS adapter;
    EditText editInvoice, editWeight, editLength, editBreath, editHeight;
    String flag, strFromCode, strToCode;
    public static ArrayList<HashMap<String, String>> arraylist;
    public static String NAME = "NAME";
    public static String VALUE = "VALUE";
    TextView txtFrom, txtTo;
    RadioGroup radioGroup;
    CRMSharedValues shared;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tci_express_freight_calculator);

        Util.setActionBar(TciExpressFreightCalculator.this);
        shared = new CRMSharedValues(this);

        btnCalculate = (Button) findViewById(R.id.btn_freight_calculate);
        btnCalculate.setOnClickListener(this);
        btnIntCalculate = (Button) findViewById(R.id.btn_int_freight_calculate);
        btnIntCalculate.setOnClickListener(this);
        btnFromLtl = (AutoCompleteTextView) findViewById(R.id.btn_from_ltl);
        list = (ListView) findViewById(R.id.listview_freight);
        listInt = (ListView) findViewById(R.id.listview_int_freight);
        btnToLtl = (AutoCompleteTextView) findViewById(R.id.btn_to_ltl);
        llSearch = (LinearLayout) findViewById(R.id.ll_freight_search);
        llIntSearch = (LinearLayout) findViewById(R.id.ll_freight_international_search);
        llValue = (LinearLayout) findViewById(R.id.ll_freight_value);
        llIntValue = (LinearLayout) findViewById(R.id.ll_int_freight_value);
        txtFrom = (TextView) findViewById(R.id.first);
        radioGroup = (RadioGroup) findViewById(R.id.radioGroup);
        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton radioSexButton = (RadioButton) findViewById(checkedId);
                String value = radioSexButton.getText().toString();
                if (value.equalsIgnoreCase("domestic")) {
                    llIntSearch.setVisibility(View.GONE);
                    llSearch.setVisibility(View.VISIBLE);

                } else {
                    llIntSearch.setVisibility(View.VISIBLE);
                    llSearch.setVisibility(View.GONE);
                }
                //       Toast.makeText(getActivity(),radioSexButton.getText(),Toast.LENGTH_SHORT).show();

            }
        });
        txtTo = (TextView) findViewById(R.id.second);
        editInvoice = (EditText) findViewById(R.id.edit_invoice_value);
        editWeight = (EditText) findViewById(R.id.edit_weight);
        editLength = (EditText) findViewById(R.id.edit_length);
        editBreath = (EditText) findViewById(R.id.edit_breath);
        editHeight = (EditText) findViewById(R.id.edit_height);

        spinnerCountry = (Spinner) findViewById(R.id.spinner_country);
        spinnerDoc = (Spinner) findViewById(R.id.spinner_doc);
        arraylistCity = new ArrayList<>();
        arrayListCountry = new ArrayList<>();
        arrayListDoc = new ArrayList<>();
        Calendar c = Calendar.getInstance();
        String currentDate = c.get(Calendar.DATE) + "";

        if (Util.isNetworkAvailable(this)) {
            if (shared.GetSharedValues("saved_date").equalsIgnoreCase(currentDate)) {
                new GetLocationShared().execute();
            } else {
                new GetLocation().execute();
            }
        } else {
            String msg = getResources().getString(R.string.check_internet_connection);
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onClick(View v) {
        if (v == btnIntCalculate) {
            if (Util.isNetworkAvailable(this)) {
                new SearchLocationInternational().execute();
            } else {
                String msg = getResources().getString(R.string.check_internet_connection);
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
        }
        if (v == btnCalculate) {
            String FromCode = btnFromLtl.getText().toString();
            String TOCode = btnToLtl.getText().toString();
            if (FromCode.length() != 0 && TOCode.length() != 0) {
                strFromCode = FromCode;
                strToCode = TOCode;
                if (Util.isNetworkAvailable(this)) {
                    new SearchLocation().execute();
                } else {
                    String msg = getResources().getString(R.string.check_internet_connection);
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                }
            } else {
                CRMAlertBox alert = new CRMAlertBox(TciExpressFreightCalculator.this);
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
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
        }
        return super.onOptionsItemSelected(item);
    }

    class GetLocationShared extends AsyncTask<Void, Void, Void> {
        ProgressDialog pDialog;

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            pDialog = new ProgressDialog(TciExpressFreightCalculator.this);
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
                String response = shared.GetSharedValues("country");
                JSONArray array = new JSONArray(response);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject jsonObj = array.getJSONObject(i);
                    arrayListCountry.add(jsonObj.getString("COUNTRY"));
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            try {
                String response = shared.GetSharedValues("document");
                JSONArray array = new JSONArray(response);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject jsonObj = array.getJSONObject(i);
                    arrayListDoc.add(jsonObj.getString("DOCUMENT"));
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            try {
                String response = shared.GetSharedValues("city");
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

            if (arrayListDoc.size() == 0 || arrayListCountry.size() == 0 || arraylistCity.size() == 0) {
                CRMAlertBox alertBox = new CRMAlertBox(TciExpressFreightCalculator.this);
                alertBox.setMessage("Error in fetching location");
                alertBox.setButton(DialogInterface.BUTTON_POSITIVE, "Try Again", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        new GetLocation().execute();
                    }
                });
                alertBox.show();
            } else {
                ArrayAdapter<String> adapter = new ArrayAdapter<String>(TciExpressFreightCalculator.this, android.R.layout.simple_dropdown_item_1line, arraylistCity);
                btnFromLtl.setAdapter(adapter);
                btnToLtl.setAdapter(adapter);

                ArrayAdapter<String> countryAdapter = new ArrayAdapter<String>(TciExpressFreightCalculator.this, android.R.layout.simple_spinner_item, arrayListCountry);
                spinnerCountry.setAdapter(countryAdapter);

                ArrayAdapter<String> docAdapter = new ArrayAdapter<String>(TciExpressFreightCalculator.this, android.R.layout.simple_spinner_item, arrayListDoc);
                spinnerDoc.setAdapter(docAdapter);
            }
            super.onPostExecute(result);
        }
    }

    class GetLocation extends AsyncTask<Void, Void, Void> {
        ProgressDialog pDialog;

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            pDialog = new ProgressDialog(TciExpressFreightCalculator.this);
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

            Calendar c = Calendar.getInstance();
            Log.d("DayOfWeek", c.get(Calendar.DATE) + "");
            shared.AddSharedValues("saved_date", c.get(Calendar.DATE) + "");

            try {
                String response = call.SoapCallingSTR(Util.LiveUrl(),
                        "All_Country", Util.NameSpace(), map);

                shared.AddSharedValues("country", response);

                JSONArray array = new JSONArray(response);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject jsonObj = array.getJSONObject(i);

                    arrayListCountry.add(jsonObj.getString("COUNTRY"));

                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            try {
                String response = call.SoapCallingSTR(Util.LiveUrl(),
                        "All_Document", Util.NameSpace(), map);
                // JSONObject jsonObject = new JSONObject(response);
                shared.AddSharedValues("document", response);
                JSONArray array = new JSONArray(response);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject jsonObj = array.getJSONObject(i);
                    arrayListDoc.add(jsonObj.getString("DOCUMENT"));
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            try {
                String response = call.SoapCallingSTR(Util.LiveUrl(),
                        "GetAllCity", Util.NameSpace(), map);
                // JSONObject jsonObject = new JSONObject(response);
                shared.AddSharedValues("city", response);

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
            if (TciExpressFreightCalculator.this.isFinishing()) {
                return;
            }
            pDialog.dismiss();

            if (arrayListDoc.size() == 0 || arrayListCountry.size() == 0 || arraylistCity.size() == 0) {
                CRMAlertBox alertBox = new CRMAlertBox(TciExpressFreightCalculator.this);
                alertBox.setMessage("Error in fetching location");
                alertBox.setButton(DialogInterface.BUTTON_POSITIVE, "Try Again", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        new GetLocation().execute();
                    }
                });
                alertBox.show();
            } else {
                ArrayAdapter<String> adapter = new ArrayAdapter<String>(TciExpressFreightCalculator.this, android.R.layout.simple_dropdown_item_1line, arraylistCity);
                btnFromLtl.setAdapter(adapter);
                btnToLtl.setAdapter(adapter);

                ArrayAdapter<String> countryAdapter = new ArrayAdapter<String>(TciExpressFreightCalculator.this, android.R.layout.simple_spinner_item, arrayListCountry);
                spinnerCountry.setAdapter(countryAdapter);

                ArrayAdapter<String> docAdapter = new ArrayAdapter<String>(TciExpressFreightCalculator.this, android.R.layout.simple_spinner_item, arrayListDoc);
                spinnerDoc.setAdapter(docAdapter);
            }
            super.onPostExecute(result);
        }
    }

    class SearchLocation extends AsyncTask<Void, Void, Void> {
        ProgressDialog pDialog;
        String response, message;

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            pDialog = new ProgressDialog(TciExpressFreightCalculator.this);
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
            Log.d("MAp", map.toString());
            CRMSoapCall call = new CRMSoapCall();
            try {
                response = call.SoapCallingSTR(Util.LiveUrl(),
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
//            adapter = new TciExpressFreightCalculatorAdapterXPS(getActivity(),
//                    arraylist, arraylist.size(), 0);

            adapter = new TciExpressFreightCalculatorAdapterXPS(TciExpressFreightCalculator.this,
                    arraylist, arraylist.size());
            list.setAdapter(adapter);

            if (arraylist.size() == 1) {
                CRMAlertBox alert = new CRMAlertBox(TciExpressFreightCalculator.this);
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
                radioGroup.setVisibility(View.GONE);
                llSearch.setVisibility(View.GONE);
                llValue.setVisibility(View.VISIBLE);
            }
            super.onPostExecute(result);
        }
    }

    class SearchLocationInternational extends AsyncTask<Void, Void, Void> {
        ProgressDialog pDialog;
        String response, message;

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            pDialog = new ProgressDialog(TciExpressFreightCalculator.this);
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
                int country = spinnerCountry.getSelectedItemPosition();
                int doc = spinnerDoc.getSelectedItemPosition();

                map.put("country", arrayListCountry.get(country));
                map.put("doctype", arrayListDoc.get(doc));
                map.put("invoicevalue", editInvoice.getText().toString());
                map.put("wgt", editWeight.getText().toString());
                map.put("L", editLength.getText().toString());
                map.put("W", editBreath.getText().toString());
                map.put("H", editWeight.getText().toString());
            } catch (Exception e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }
            Log.d("MAp", map.toString());
            CRMSoapCall call = new CRMSoapCall();
            try {
                response = call.SoapCallingSTR(Util.LiveUrl(),
                        "International_frt_calculator", Util.NameSpace(), map);
                JSONObject jsonObj = new JSONObject(response);

                // JSONObject jsonObj = array.getJSONObject(response);
                message = jsonObj.getString("MESSAGE_DISPLAY");
                if (message.equalsIgnoreCase("OK")) {
                    HashMap<String, String> hashmap = new HashMap<>();
                    hashmap.put(NAME, "Weight IN (KG)");
                    hashmap.put(VALUE, jsonObj.getString("WGT"));
                    arraylist.add(hashmap);

                    hashmap = new HashMap<>();
                    hashmap.put(NAME, "Volumetric Weight");
                    hashmap.put(VALUE, jsonObj.getString("VOL_WGT"));
                    arraylist.add(hashmap);

                    hashmap = new HashMap<>();
                    hashmap.put(NAME, "Your Chargeable Wt");
                    hashmap.put(VALUE, jsonObj.getString("CHG_WGT"));
                    arraylist.add(hashmap);

                    hashmap = new HashMap<>();
                    hashmap.put(NAME, "Rate");
                    hashmap.put(VALUE, jsonObj.getString("RATE"));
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
//            adapter = new TciExpressFreightCalculatorAdapterXPS(getActivity(), arraylist, arraylist.size(), 1);
            adapter = new TciExpressFreightCalculatorAdapterXPS(TciExpressFreightCalculator.this, arraylist, arraylist.size());
            listInt.setAdapter(adapter);

            if (!message.equalsIgnoreCase("Ok")) {
                CRMAlertBox alert = new CRMAlertBox(TciExpressFreightCalculator.this);
                alert.setMessage(message);
                alert.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // TODO Auto-generated method stub
                        dialog.dismiss();
                    }
                });
                alert.show();
            } else {

                radioGroup.setVisibility(View.GONE);
                llIntSearch.setVisibility(View.GONE);
                llIntValue.setVisibility(View.VISIBLE);

            }
            super.onPostExecute(result);
        }
    }

    @Override
    protected void onDestroy() {
        Util.dismissProgressDialog(mPdialog);
        super.onDestroy();
    }
}
