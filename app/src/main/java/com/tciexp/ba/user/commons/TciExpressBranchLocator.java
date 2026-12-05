package com.tciexp.ba.user.commons;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DialogFragment;
import android.app.FragmentManager;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 7/13/2017.
 */

public class TciExpressBranchLocator extends Activity implements View.OnClickListener, View.OnFocusChangeListener {
    private static final String TAG = "TciExpressBranchLocator";
    public static String EXTRAS_BRANCH_DETAILS = "branch_details";
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    ArrayList<String> arrayList;
    ListView dialog_ListView;
    Button btnSearch;
    Spinner spinnerActivity;
    static String BranchResult = "";
    static ArrayList<HashMap<String, String>> arrayListBranch;
    public static String BRANCH_NAME = "BRANCH_NAME", ADDRESS = "ADDRESS", CITY = "CITY", STATE_NAME = "STATE_NAME", PINCODE = "PINCODE", CONTACT_NO = "CONTACT_NO", EMAIL_ID = "EMAIL_ID", ACTIVITY = "ACTIVITY", MESSAGE_RET = "MESSAGE_RET", BRANCH_CITY = "BRANCH_CITY", MESSAGE_DISPLAY = "MESSAGE_DISPLAY",LAT = "LAT",LONG="LONG";

    static final int CUSTOM_DIALOG_ID = 0;
    EditText editPinCode;
    AutoCompleteTextView editCity;
    ArrayList<String> arrayCity;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tci_express_branch_locator);

        Util.setActionBar(TciExpressBranchLocator.this);

        spinnerActivity = (Spinner) findViewById(R.id.spinner_branch_activity);
        btnSearch = (Button) findViewById(R.id.btn_branch_search);
        editCity = (AutoCompleteTextView) findViewById(R.id.edit_city);
        editPinCode = (EditText) findViewById(R.id.edit_pin);

        editCity.setOnFocusChangeListener(this);
        editPinCode.setOnFocusChangeListener(this);

        btnSearch.setOnClickListener(this);
        arrayList = new ArrayList<>();
        arrayListBranch = new ArrayList<>();
//        final InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
//        imm.hideSoftInputFromWindow(getWindowToken(), 0);

        if (Util.isNetworkAvailable(this)) {
            new GetActivity().execute();
        } else {
            String msg = getResources().getString(R.string.check_internet_connection);
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        switch (v.getId()) {
            case R.id.edit_city:
                if (hasFocus) {
                    if (!editPinCode.getText().toString().isEmpty()) {
                        editPinCode.setText("");
                    }
                }
                break;

            case R.id.edit_pin:
                if (hasFocus) {
                    if (!editCity.getText().toString().isEmpty()) {
                        editCity.setText("");
                    }
                }
                break;
        }
    }

    @Override
    public void onClick(View v) {
        if (v == btnSearch) {
            if (Util.isNetworkAvailable(this)) {
                new SearchBranch().execute();
            } else {
                String msg = getResources().getString(R.string.check_internet_connection);
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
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

    class SearchBranch extends AsyncTask<Void, Void, Void> {
        ProgressDialog progressDialog;
        String METHOD = "SearchBranch", NAMESPACE = Util.NameSpace(), strResponse;

        @Override
        protected void onPreExecute() {
            progressDialog = new ProgressDialog(TciExpressBranchLocator.this);
            progressDialog.setMessage("Please Wait..");
            progressDialog.setCancelable(false);
            progressDialog.show();
            arrayListBranch = new ArrayList<>();
            super.onPreExecute();
        }

        @Override
        protected Void doInBackground(Void... params) {
            try {
                HashMap<String, String> map = new HashMap<String, String>();
                map.put("city", editCity.getText().toString());
                map.put("pincode", editPinCode.getText().toString());

                CRMSoapCall call = new CRMSoapCall();
                strResponse = call.SoapCallingSTR(Util.LiveUrl(),"Branch_Locator", Util.NameSpace(), map);
                JSONArray array = new JSONArray(strResponse);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject jsonObject = array.getJSONObject(i);
                    HashMap<String, String> hashMap = new HashMap<>();
                    hashMap.put(BRANCH_NAME, jsonObject.getString(BRANCH_NAME));
                    hashMap.put(ADDRESS, jsonObject.getString(ADDRESS));
                    hashMap.put(CITY, jsonObject.getString(CITY));
                    hashMap.put(STATE_NAME, jsonObject.getString(STATE_NAME));
                    hashMap.put(PINCODE, jsonObject.getString(PINCODE));
                    hashMap.put(CONTACT_NO, jsonObject.getString(CONTACT_NO));
                    hashMap.put(EMAIL_ID, jsonObject.getString(EMAIL_ID));
                    hashMap.put(ACTIVITY, jsonObject.getString(ACTIVITY));
                    hashMap.put(MESSAGE_RET, jsonObject.getString(MESSAGE_RET));
                    hashMap.put(BRANCH_CITY, jsonObject.getString(BRANCH_NAME) + "(" + jsonObject.getString(CITY) + ")");
                    hashMap.put(MESSAGE_DISPLAY, jsonObject.getString(MESSAGE_DISPLAY));
                    hashMap.put(LAT, jsonObject.getString(LAT));
                    hashMap.put(LONG, jsonObject.getString(LONG));
                    arrayListBranch.add(hashMap);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }


            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            progressDialog.dismiss();

            if (arrayListBranch.size() > 1) {
                FragmentManager manager = getFragmentManager();
                MyDialogFragment dialog = new MyDialogFragment();
                dialog.show(manager, "dialog");
            } else if (arrayListBranch.size() == 1) {
                String message = arrayListBranch.get(0).get(MESSAGE_RET);
                if (message.equalsIgnoreCase("ok")) {
                    JSONObject jsonObject = null;
                    try {
                        jsonObject = new JSONObject();
                        jsonObject.put(BRANCH_NAME, arrayListBranch.get(0).get(BRANCH_NAME));
                        jsonObject.put(ADDRESS, arrayListBranch.get(0).get(ADDRESS));
                        jsonObject.put(CITY, arrayListBranch.get(0).get(CITY));
                        jsonObject.put(STATE_NAME, arrayListBranch.get(0).get(STATE_NAME));
                        jsonObject.put(PINCODE, arrayListBranch.get(0).get(PINCODE));
                        jsonObject.put(CONTACT_NO, arrayListBranch.get(0).get(CONTACT_NO));
                        jsonObject.put(EMAIL_ID, arrayListBranch.get(0).get(EMAIL_ID));
                        jsonObject.put(ACTIVITY, arrayListBranch.get(0).get(ACTIVITY));
                        jsonObject.put(MESSAGE_RET, arrayListBranch.get(0).get(MESSAGE_RET));
                        jsonObject.put(LAT, arrayListBranch.get(0).get(LAT));
                        jsonObject.put(LONG, arrayListBranch.get(0).get(LONG));

                    } catch (Exception e) {

                    }
                    String value = jsonObject.toString().replace("anyType{}", "");
                    Log.d(TAG, "onPostExecute: ===> " + value);

//                    FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
//                    FragmentTransaction fragmentTransaction = fragmentManager
//                            .beginTransaction();
//                    fragmentTransaction.replace(R.id.container_body, BranchDetails.newInstance(value, 0));
//                    fragmentTransaction.commit();

                    Intent branchDetails = new Intent(TciExpressBranchLocator.this, TciExpressBranchDetails.class);
                    branchDetails.putExtra(EXTRAS_BRANCH_DETAILS, value);
                    startActivity(branchDetails);
                } else {
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(TciExpressBranchLocator.this);
                    alertDialogBuilder.setMessage(arrayListBranch.get(0).get(MESSAGE_DISPLAY)).setCancelable(false).setNegativeButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                        }
                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();
                }
            } else if (arrayListBranch.size() == 0) {
                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(TciExpressBranchLocator.this);
                alertDialogBuilder.setMessage("Some error occur,Try Again..").setCancelable(false).setNegativeButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                    }
                });
                AlertDialog alertDialog = alertDialogBuilder.create();
                // show it
                alertDialog.show();
            }
            super.onPostExecute(aVoid);
        }
    }


    class GetActivity extends AsyncTask<Void, Void, Void> {
        ProgressDialog progressDialog;
        String METHOD = "All_City", NAMESPACE = Util.NameSpace();

        @Override
        protected void onPreExecute() {
            progressDialog = new ProgressDialog(TciExpressBranchLocator.this);
            progressDialog.setMessage("Please Wait..");
            progressDialog.setCancelable(false);
            progressDialog.show();
            arrayCity = new ArrayList<>();
            super.onPreExecute();
        }

        @Override
        protected Void doInBackground(Void... params) {

            try {


                HashMap<String, String> map = new HashMap<String, String>();

                CRMSoapCall call = new CRMSoapCall();
                try {
                    String response = call.SoapCallingSTR(Util.LiveUrl(),
                            "All_City", Util.NameSpace(), map);
                    // JSONObject jsonObject = new JSONObject(response);
                    JSONArray array = new JSONArray(response);
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject jsonObj = array.getJSONObject(i);

                        arrayCity.add(jsonObj.getString("CITY"));

                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }


            } catch (Exception e) {
                e.getMessage();
                e.printStackTrace();
            }

            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            if (isFinishing())
                return;
            progressDialog.dismiss();
            ArrayAdapter adapter = new ArrayAdapter(TciExpressBranchLocator.this, android.R.layout.simple_list_item_1, arrayCity);

            editCity.setAdapter(adapter);


        }
    }

    public static class MyDialogFragment extends DialogFragment implements
            AdapterView.OnItemClickListener {

        //  String[] listitems = { "item01", "item02", "item03", "item04" };

        ListView mylist;

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                                 Bundle savedInstanceState) {

            View view = inflater.inflate(R.layout.dialoglayout, null, false);
            mylist = (ListView) view.findViewById(R.id.dialoglist);

            getDialog().setTitle("Select One Branch Name:-");
            return view;
        }

        @Override
        public void onActivityCreated(Bundle savedInstanceState) {

            super.onActivityCreated(savedInstanceState);

            SimpleAdapter listadapter = new SimpleAdapter(getActivity(), arrayListBranch, android.R.layout.simple_list_item_1,
                    new String[]{BRANCH_CITY}, new int[]
                    {android.R.id.text1});
            mylist.setAdapter(listadapter);
            mylist.setOnItemClickListener(this);

        }

        @Override
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            dismiss();
            JSONObject jsonObject = null;
            try {
                jsonObject = new JSONObject();
                jsonObject.put(BRANCH_NAME, arrayListBranch.get(position).get(BRANCH_NAME));
                jsonObject.put(ADDRESS, arrayListBranch.get(position).get(ADDRESS));
                jsonObject.put(CITY, arrayListBranch.get(position).get(CITY));
                jsonObject.put(STATE_NAME, arrayListBranch.get(position).get(STATE_NAME));
                jsonObject.put(PINCODE, arrayListBranch.get(position).get(PINCODE));
                jsonObject.put(CONTACT_NO, arrayListBranch.get(position).get(CONTACT_NO));
                jsonObject.put(EMAIL_ID, arrayListBranch.get(position).get(EMAIL_ID));
                jsonObject.put(ACTIVITY, arrayListBranch.get(position).get(ACTIVITY));
                jsonObject.put(MESSAGE_RET, arrayListBranch.get(position).get(MESSAGE_RET));
                jsonObject.put(LAT, arrayListBranch.get(position).get(LAT));
                jsonObject.put(LONG, arrayListBranch.get(position).get(LONG));
            } catch (Exception e) {
                e.printStackTrace();
            }
            String value = jsonObject.toString().replace("anyType{}", "");

            Log.d(TAG, "onItemClick: ====> " + value);

//            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
//            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
//            fragmentTransaction.replace(R.id.container_body, BranchDetails.newInstance(value, position));
//            fragmentTransaction.commit();

            Intent branchDetails = new Intent(getActivity(), TciExpressBranchDetails.class);;
            branchDetails.putExtra(EXTRAS_BRANCH_DETAILS, value);
            startActivity(branchDetails);
        }
    }
}
