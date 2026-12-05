package com.tciexp.ba.main_menu.msr_help.activity;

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
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.model.PickupDivisionCodesModel;
import com.tciexp.ba.user.ba.pickup.AlertFreightHelpActivity;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;

import static com.tciexp.ba.user.ba.pickup.helper.AlertFreightHelper.REQUEST_FREIGHT_HELP_RESULT;

/**
 * Created by IT_NAVDEEP on 1/29/2018.
 */

public class MsrHelpEnquiryActivity extends AppCompatActivity implements View.OnClickListener, View.OnFocusChangeListener {
    private EditText mBkgBrn, mDlyBrn, mPincode, mCgdWeight, mpkgs,mInv;
    private Spinner mBasis;
    private String mBaName;
    private Spinner spinner_division;
    RadioGroup MBG_radio;
    RadioButton mbg,nonMbg;
    String MBG_flag = "";

    ArrayList<String> divCodeName = new ArrayList<>();
    ArrayList<String> divCodeValue = new ArrayList<>();


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.menu_msr_help_enquiry);

        setCustomActionBar();
//        setActionBarConfig();

        Button submit = findViewById(R.id.btn_msr_help_enquiry);
        submit.setOnClickListener(this);

        mBkgBrn = findViewById(R.id.etxt_msr_bkg_brn);
        mDlyBrn = findViewById(R.id.etxt_msr_dly_brn);
        mPincode = findViewById(R.id.etxt_msr_pincode);
        mCgdWeight = findViewById(R.id.etxt_msr_cgd_weight);
        mpkgs = findViewById(R.id.etxt_msr_pkg);
        mInv = findViewById(R.id.etxt_msr_inv);
        spinner_division = findViewById(R.id.spinner_division);
        MBG_radio = findViewById(R.id.radio_mbg_non);
        mbg = findViewById(R.id.radio_MBG);
        nonMbg = findViewById(R.id.Radio_non);
        mDlyBrn.setOnFocusChangeListener(this);
        mPincode.setOnFocusChangeListener(this);

        mBasis = findViewById(R.id.spn_msr_basis_type);
        mbg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new GetEnquiryDivisions(MsrHelpEnquiryActivity.this).execute();
            }
        });

        nonMbg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new GetEnquiryDivisions(MsrHelpEnquiryActivity.this).execute();
            }
        });



        // Get BASIS from DB
        DBHandler_Delivery db = new DBHandler_Delivery(this);
        ArrayList<String> basisLst = db.getPickUpBooking();
        mBasis.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, basisLst));

        // Set Extras
        Intent extras = getIntent();
        extras.getStringExtra("branch");
        extras.getStringExtra("baCode");
        mBaName = extras.getStringExtra("baName");

        mBkgBrn.setText(Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));


        //HashMap<String, String> divCodeList = PickupOperations.retrievePickupDivDetails(MsrHelpEnquiryActivity.this);




        /*ArrayAdapter<String> divCodeAdapter = new ArrayAdapter<String>(this, R.layout.spinner_item, divCodeName);
        spinner_division.setAdapter(divCodeAdapter);*/
       /* ArrayList<String> divCodeList1 = new ArrayList<>();
        divCodeList.add("Select Division");
        divCodeList.add("SUR");
        divCodeList.add("AIR");
        divCodeList.add("GTA");
        divCodeList.add("INTL");*/



    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        switch (v.getId()) {
            case R.id.etxt_msr_dly_brn:
                if (hasFocus) {
                    if (!mPincode.getText().toString().isEmpty()) {
                        mPincode.setText("");
                    }
                }
                break;

            case R.id.etxt_msr_pincode:
                if (hasFocus) {
                    if (!mDlyBrn.getText().toString().isEmpty()) {
                        mDlyBrn.setText("");
                    }
                }
                break;
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_msr_help_enquiry:
                onSubmit();
                break;
        }
    }

    private void setCustomActionBar() {
        ActionBar actionBar = getSupportActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main_resize);

        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color
                .parseColor("#FFFFFF")));
        actionBar.show();
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add("" + mBaName).setShowAsAction(1);

        // Inflating RESET button
//        MenuInflater menuInflater = getMenuInflater();
//        menuInflater.inflate(R.menu.pickup_options, menu);
        return true;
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

    private void onSubmit() {
        EditText[] etxts = {mBkgBrn, mCgdWeight};
        String[] txts = {"BKG Branch", "Charged Weight"};
//        for (EditText etxt : etxts) {
        for (int i = 0; i < etxts.length; i++) {
            String val = etxts[i].getText().toString();
            if (val.isEmpty()) {
//                String hint = etxts[i].getHint().toString();
                Toast.makeText(this, "Please enter " + txts[i], Toast.LENGTH_SHORT).show();
                return;
            }
        }

        String bkgBrn = mBkgBrn.getText().toString();
        String dlyBrn = mDlyBrn.getText().toString();
        String pincode = mPincode.getText().toString();
        String cgdWt = mCgdWeight.getText().toString();

        //        mDlyBrn, mPincode,
        if (dlyBrn.isEmpty() && pincode.isEmpty()) {
            Toast.makeText(this, "Please enter DLY BRN Or PIN code", Toast.LENGTH_SHORT).show();
            return;
        }

        String division = (String) spinner_division.getSelectedItem();

        String divCode = "";

        if (!division.equals("Select Division")) {
            divCode = divCodeValue.get(divCodeName.indexOf(spinner_division.getSelectedItem().toString()));
        }  else {
            Toast.makeText(this, "Please select Division", Toast.LENGTH_SHORT).show();
            return;
        }


//        String basisType = mBasis.getSelectedItem().toString();
//        if (basisType.equals("-- Basis --")) {
//            Toast.makeText(this, "Please select BASIS", Toast.LENGTH_SHORT).show();
//            return;
//        }

        int basisPos = mBasis.getSelectedItemPosition();

//        new MsrFreightHelpAsync("", bkgBrn, dlyBrn, "", pincode, "", "",
//                cgdWt, "", "3", "N", this).execute();
        MBG_radio.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                switch (i){
                    case R.id.Radio_non:
                        MBG_flag = "";
                        break;

                    case R.id.radio_MBG:
                        MBG_flag = "Y";
                        break;
                    default:
                        MBG_flag = "";
                        break;
                }
            }
        });

        if (MBG_radio.getCheckedRadioButtonId() == R.id.radio_MBG){
            MBG_flag = "Y";
        }else{
            MBG_flag = "N";
        }

        String mbgflag = MBG_flag;

        String baCode = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE,"");
        String baPickupBrn = Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP,"");
        String baCodePickup = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_CODE_PICKUP,"");
        String invoice = mInv.getText().toString();
        String packag = mpkgs.getText().toString();
        new MsrFreightHelpAsync(divCode,baCodePickup,bkgBrn, dlyBrn, pincode, cgdWt, baCode, baPickupBrn,
                mbgflag, invoice, packag,this).execute();
    }

    static class MsrFreightHelpAsync extends AsyncTask<Void, Void, ArrayList<HashMap<String, String>>> {
        String StringUrl;
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_FREIGHT_HELP_BA_DIV;
        Exception error = null;
        String IS_SUCCESS = "", ERROR_MSG = "";
        ArrayList<HashMap<String, String>> style = new ArrayList<>();
        private ProgressDialog pd;
        private String baCodePickup,divCode, docketNo, bkgBrn, dlyBrn, declaredVAL, pin, risk, pckts,
                chrgWeight, cod, basisId, tbbFlag, baCode,pkg,inv,
                baBrn,mbgFlag;
        private WeakReference<MsrHelpEnquiryActivity> ref;

        // Compulsory => bkgBrn, dlyBrn, pincode, cgdWt, BASIS, tbbFlag

        private MsrFreightHelpAsync(String docketNo, String bkgBrn, String dlyBrn, String declaredVAL, String pin, String risk, String pckts,
                                    String chrgWeight, String cod, String basisId, String tbbFlag,
                                    String pkg,String inv, MsrHelpEnquiryActivity activity) {
            this.docketNo = docketNo;
            this.bkgBrn = bkgBrn;
            this.dlyBrn = dlyBrn;
            this.declaredVAL = declaredVAL;
            this.pin = pin;
            this.risk = risk;
            this.pckts = pckts;
            this.chrgWeight = chrgWeight;
            this.cod = cod;
            this.basisId = basisId;
            this.tbbFlag = tbbFlag;
            this.pkg = pkg;
            this.inv = inv;
            this.ref = new WeakReference<MsrHelpEnquiryActivity>(activity);
        }

        public MsrFreightHelpAsync(String divCod,String baCodePickup, String bkgBrn, String dlyBrn, String pin, String chrgWeight,
                                   String baCode, String baBrn,String mbgFlag,
                                   String inv,String pkg, MsrHelpEnquiryActivity activity) {
            this.divCode = divCod;
            this.baCodePickup = baCodePickup;
            this.bkgBrn = bkgBrn;
            this.dlyBrn = dlyBrn;
            this.pin = pin;
            this.chrgWeight = chrgWeight;
            this.baCode = baCode;
            this.baBrn = baBrn;
            this.mbgFlag = mbgFlag;
            this.inv = inv;
            this.pkg = pkg;
            this.ref = new WeakReference<MsrHelpEnquiryActivity>(activity);

            StringUrl = Util.TestURL(activity);
        }

        public MsrFreightHelpAsync(MsrHelpEnquiryActivity activity) {
            this.ref = new WeakReference<MsrHelpEnquiryActivity>(activity);
        }


        @Override
        protected void onPreExecute() {
            pd = new ProgressDialog(ref.get());
            pd.setCancelable(false);
            pd.setMessage("Loading..Please wait");
            pd.show();
        }

        @Override
        protected ArrayList<HashMap<String, String>> doInBackground(Void... params) {
            ArrayList<HashMap<String, String>> result = new ArrayList<>();
            try {
                HashMap<String, String> param = new HashMap<>();
                param.put("BkgBrn", bkgBrn);
                param.put("DlyBrn", dlyBrn);
                param.put("Pincode", pin);
                param.put("Chgwt", chrgWeight);
                param.put("bacode", baCodePickup);
                param.put("ba_brn", baBrn);
                param.put("div_code", divCode);
                param.put("MBG_Flag", mbgFlag);
                param.put("TOT_PKGS", pkg);
                param.put("INV_Value", inv);

                CRMSoapCall request = new CRMSoapCall();
                String responseStr = request.SoapCallingSTR(StringUrl, METHOD, NAMESPACE, param);

                ///////////////////////////////
                JSONObject respObj = new JSONObject(responseStr);
                IS_SUCCESS = respObj.getString("FLAG");
                String respStr = respObj.getString("FINAL");

                // Check if contains JsonArray
                if (!respStr.contains("[")) {
                    ERROR_MSG = respStr;
                    return result;
                }
                //////////////////////////////

                JSONArray resultArr = new JSONArray(respStr);
                int len = resultArr.length();
                for (int i = 0; i < len; i++) {
                    JSONObject resultObj = resultArr.getJSONObject(i);
                    String key = resultObj.getString("NAME");
                    String val = resultObj.getString("VALUE");

                    String style_name = resultObj.getString("STYLE_NAME");
                    String style_value = resultObj.getString("STYLE_VALUE");

                    HashMap<String, String> response = new HashMap<>();
                    response.put(key, val);
                    result.add(response);

                    HashMap<String, String> styleMap = new HashMap<>();
                    styleMap.put("STYLE_NAME", style_name);
                    styleMap.put("STYLE_VALUE", style_value);
                    style.add(styleMap);
                }
            } catch (Exception e) {
                e.printStackTrace();
                error = e;
            }
            return result;
        }

        @Override
        protected void onPostExecute(ArrayList<HashMap<String, String>> result) {
            Context context = ref.get();

            if (pd != null) {
                pd.dismiss();
            }
            if (result != null) {
                if (error == null) {

                    if (IS_SUCCESS.equals("NOTALLOW")) {
                        Toast.makeText(context, ERROR_MSG, Toast.LENGTH_SHORT).show();
                    } else {
                        Intent alertFreightHelp = new Intent(context, AlertFreightHelpActivity.class);
                        alertFreightHelp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        alertFreightHelp.putExtra("result", result);
                        alertFreightHelp.putExtra("style", style);
                        ((Activity) context).startActivityForResult(alertFreightHelp, REQUEST_FREIGHT_HELP_RESULT);
                    }
                } else {
                    String msg = context.getResources().getString(R.string.alert_someting_wrong);
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                }

            } else {
                String msg = context.getResources().getString(R.string.alert_msg_server_error);
                Util.showAlertMessage(context, "", msg, 0);
            }
        }


    }


    public class GetEnquiryDivisions extends AsyncTask<Void, Void, String> {
        private ProgressDialog pDialog;
        private Context context;

        public GetEnquiryDivisions(Context context){
            this.context = context;
        }
        @Override
        protected void onPreExecute() {
            pDialog = new ProgressDialog(context);
            pDialog.setMessage("Loading..Please wait!");
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(Void... params) {
            String response = null;
            try {
                final String METHOD = MethodsConstants.METHOD_GET_ENQUIRY_DIVISION;
                CRMSoapCall soapCall = new CRMSoapCall();
                response = soapCall.SoapCallingSTR(Util.TestURL(context), METHOD, Util.NameSpace(), null);
            } catch (Exception e) {
                e.printStackTrace();
            }

            return response;
        }

        @Override
        protected void onPostExecute(String response) {
             pDialog.dismiss();
            ArrayList<PickupDivisionCodesModel> divCodeList = new ArrayList<>();
            if (response != null) {
                if(MBG_radio.getCheckedRadioButtonId() == R.id.radio_MBG){
                    parseJsonResponses(response);
                }else{
                    parseJsonResponse(response);
                }

            } else {
                //UtilImage.showAlertMessage(DataSync.this, "Div code not found", "Division code not found..Retry", 0);
            }
        }
    }

    public void parseJsonResponse(String response) {
        try {

            JSONArray jArr = new JSONArray(response);
            divCodeName.clear();
            divCodeValue.clear();
            divCodeName.add("Select Division");
            divCodeValue.add("0");
            for (int i = 0; i < jArr.length(); i++) {
                JSONObject jObj = jArr.getJSONObject(i);

                divCodeName.add(jObj.getString("NAME"));
                divCodeValue.add(jObj.getString("CODE"));

            }

            ArrayAdapter<String> division_adapter= new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, divCodeName);
            division_adapter.setDropDownViewResource(R.layout.spinner_item);
            spinner_division.setAdapter(division_adapter);

        } catch (JSONException e) {
            Log.d("DATA", "parseJsonResponse: =========> " + e.getMessage());

        }
    }


    public void parseJsonResponses(String response) {
        try {
            JSONArray jArr = new JSONArray(response);
            divCodeName.clear();
            divCodeValue.clear();
            divCodeName.add("Select Division");
            divCodeValue.add("0");

            for (int i = 0; i < jArr.length(); i++) {
                JSONObject jObj = jArr.getJSONObject(i);

                String name = jObj.getString("NAME");
                if (!name.equals("GTA")) { // Check if the name is not "GTA"
                    divCodeName.add(name);
                    divCodeValue.add(jObj.getString("CODE"));
                }
            }

            ArrayAdapter<String> division_adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, divCodeName);
            division_adapter.setDropDownViewResource(R.layout.spinner_item);
            spinner_division.setAdapter(division_adapter);

        } catch (JSONException e) {
            Log.d("DATA", "parseJsonResponse: =========> " + e.getMessage());
        }
    }



}

