package com.tciexp.ba.options;

import android.app.ActionBar;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;


import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.options.model.BaPerformanceNameValModel;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 1/19/2018.
 */

public class InputForBaPerformanceActivity extends Activity implements View.OnClickListener {
    private static ProgressDialog pd = null;
    private EditText mBrn, mDate;
    private DatePickerDialog mDPDialog;
    private Spinner mType;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.input_ba_performance);
        getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        Util.orientationForOreo(this);
        setCustomActionBar();

        mType = (Spinner) findViewById(R.id.spn_option_type);
        mBrn = (EditText) findViewById(R.id.etxt_perform_brn_code);
        mBrn.setImeOptions(EditorInfo.IME_ACTION_DONE);

        mDate = (EditText) findViewById(R.id.etxt_perform_dte);
//        Button brnOk = (Button) findViewById(R.id.btn_perform_brn_ok);
        Button submit = (Button) findViewById(R.id.btn_perform_ok);
        mBrn.setOnClickListener(this);
        mDate.setOnClickListener(this);
//        brnOk.setOnClickListener(this);
        submit.setOnClickListener(this);

        // Show Current Date
        mDate.setText(Util.yesterdayDate());

        // Set Current Date picker dialog listener
        Calendar cal = Calendar.getInstance();
        mDPDialog = new DatePickerDialog(this, dateSetListener, cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH - 1));


        // Option Type
        ArrayList<String> type = new ArrayList<>();
        type.add("Vehicle wise");
        type.add("BA wise");
        mType.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, type));

        //  DISABLE inserting branch code
        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE, "");
        mBrn.setEnabled(false);
        mBrn.setText(baCode);
    }

    DatePickerDialog.OnDateSetListener dateSetListener = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            Calendar cal = Calendar.getInstance();
            cal.set(year, month, dayOfMonth);
            mDate.setText(Util.getFormattedDate(cal.getTime()));
        }
    };

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.etxt_perform_brn_code:
                break;
            case R.id.etxt_perform_dte:
                mDPDialog.show();
                break;
            case R.id.btn_perform_ok:
                checkUserInput();
                break;
        }
    }

    private void checkUserInput() {
        String branch = mBrn.getText().toString();
        String type = mType.getSelectedItem().toString();
        if (type.isEmpty()) {
            Toast.makeText(this, "Please select Type", Toast.LENGTH_SHORT).show();
            return;
        }
        if (type.equals("Vehicle wise")) {
            type = "VH";
        } else if (type.equals("BA wise")){
            type = "BA";
        } else if (type.equals("BRN wise")) {
            type = "BRN";
        }
        if (branch.isEmpty() || branch.length() != 4) {
            Toast.makeText(this, "Please enter a valid Branch", Toast.LENGTH_SHORT).show();
            return;
        }
        if (Util.isNetworkAvailable(this)) {
            new BaPerformanceAsync(branch, mDate.getText().toString(), type, this).execute();
        } else {
            String msg = getResources().getString(R.string.check_internet_connection);
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        }
    }

    // Start -- Set title bar
    private void setCustomActionBar() {
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowTitleEnabled(false);
            actionBar.setIcon(R.drawable.tci_express_logo_main);
            actionBar.setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.white)));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        String userName = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_NAME, "");
        menu.add(userName).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return super.onCreateOptionsMenu(menu);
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

    // END -- TITLEBAR set


    /**
     * Async class for getting BA Performance
     */
    public static class BaPerformanceAsync extends AsyncTask<Void, Void, String> {
        private String brn;
        private String date, optionType;
        private WeakReference<Activity> reference;
        private String URL = "";
        private String METHOD = MethodsConstants.METHOD_GET_BA_DELIVERY_PERFORMANCE;

        public BaPerformanceAsync(String brn, String date, String type, Activity activity) {
            this.brn = brn;
            this.date = date;
            this.optionType = type;
            this.reference = new WeakReference<Activity>(activity);

            URL = Util.TestURL(activity);
        }

        @Override
        protected void onPreExecute() {
            pd = Util.showProgressDialog(reference.get());
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(Void... voids) {
            String resp = null;
            try {
                String baCode = Util.getStringPreferences(reference.get(), Util.PREFS_SESSION_BA_CODE, "");
                CRMSoapCall soapCall = new CRMSoapCall();
                HashMap<String, String> param = new HashMap<>(1);
                param.put("bacode", baCode);
                param.put("dcdate", date);
                param.put("branch", brn);
                param.put("type", optionType);
                resp = soapCall.SoapCallingSTR(URL, METHOD, Util.NameSpace(), param);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return resp;
        }

        @Override
        protected void onPostExecute(String resp) {
            if (reference.get().isFinishing())
                return;
            Util.dismissProgressDialog(pd);

            Context context = reference.get();
            if (resp != null) {
                parseResponseAndGetDataReady(resp);
            } else {
                String msg = context.getResources().getString(R.string.alert_msg_server_error);
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            }
        }

        /**
         * {"FINAL":"[{\"NAME\":\"BA Name\",\"VALUE\":\"AJEET SINGH \\u003e BA00732\",\"SEP\":0},
         * {\"NAME\":\"Lorry No.\",\"VALUE\":\"HR265855\",\"SEP\":0},
         * {\"NAME\":\"Driver Name\",\"VALUE\":\"AJEET SINGH\",\"SEP\":0},
         */

        private void parseResponseAndGetDataReady(String resp) {
            try {
                JSONObject jObj = new JSONObject(resp);
                if (jObj.getString("FLAG").equals("SUCCESS")) {
//                    JSONArray jArray = jObj.getJSONArray("FINAL");
                    String responseFinal = jObj.getString("FINAL");
                    JSONArray jArray = new JSONArray(responseFinal);

//                    ArrayList<BaPerformanceSeparatorModel> baDetailsList = new ArrayList<>();

//                    HashMap<Integer, ArrayList<BaPerformanceNameValModel>> map = new HashMap<>();
                    ArrayList<BaPerformanceNameValModel> performanceList = null;
                    ArrayList<ArrayList<BaPerformanceNameValModel>> list = new ArrayList<>();
                    boolean createNewArrayList = true;
//                    int sepCount = -1;
                    for (int i = 0; i < jArray.length(); i++) {
                        if (createNewArrayList) {
                            performanceList = new ArrayList<>();
                        }

                        JSONObject jObj1 = jArray.getJSONObject(i);
                        // Handle last oBJ
                        if ((i + 1 == jArray.length())) {
                            BaPerformanceNameValModel model = new BaPerformanceNameValModel();
                            model.setName(jObj1.getString("NAME"));
                            model.setValue(jObj1.getString("VALUE"));
                            performanceList.add(model);
                            list.add(performanceList);
                            break;
                        }
                        JSONObject jObj2 = jArray.getJSONObject(i + 1);
                        int sepFirst = jObj1.getInt("SEP");
                        int sepSecond = jObj2.getInt("SEP");

                        BaPerformanceNameValModel model;

                        model = new BaPerformanceNameValModel();
                        model.setName(jObj1.getString("NAME"));
                        model.setValue(jObj1.getString("VALUE"));
                        performanceList.add(model);

                        if (sepFirst == sepSecond) {
                            createNewArrayList = false;
                        } else {
                            list.add(performanceList);
                            createNewArrayList = true;
                        }
                    }

                   // Log.d("LIST", "parseResponseAndGetDataReady: " + list.toString());
                    if (list.isEmpty()) {
                        Toast.makeText(reference.get(), "No details to show", Toast.LENGTH_SHORT).show();
                    } else {
                        Intent baDetailsActivity = new Intent(reference.get(), DlyPerformanceActivity.class);
                        baDetailsActivity.putExtra("baPerformanceList", list);
                        baDetailsActivity.putExtra("branchCode", brn);
                        baDetailsActivity.putExtra("optionType", optionType);
                        reference.get().startActivity(baDetailsActivity);

                        // Finish Dialog activity
//                        reference.get().finish();
                    }
                } else {
                    String msg = jObj.getString("FINAL");
                    Toast.makeText(reference.get(), msg, Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                Activity activity = reference.get();
                e.printStackTrace();
                String msg = activity.getResources().getString(R.string.alert_someting_wrong);
                Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        Util.dismissProgressDialog(pd);
        super.onDestroy();
    }
}
