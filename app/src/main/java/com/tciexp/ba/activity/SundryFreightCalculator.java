package com.tciexp.ba.activity;

import static java.lang.Double.parseDouble;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupProposedActivity;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringResponse;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;


/*
* Created by Dev date (6/10/25)
* */
public class SundryFreightCalculator extends AppCompatActivity {

    EditText edtBranch, edtDlyPin, edtDlyBranch, edtWt, edtPkgs, edtDeclare;
    Spinner spnModes, spnBasis;
    Button btnCalculate;
    TextView txtfuel,txtHead, txtOda;
    ArrayList<String> arrayBooking, arrayAttachment;
    DBHandler_Delivery handler;
    ArrayAdapter<String> basisAdapter;
    LinearLayout l1,l2,l3,l4,l5,l6,l7,l8,l11,lCod;
    RadioGroup radio_grp;
    RadioButton radio_y, radio_n;
    String radioValue;
    EditText edtDkt,edtFreight,edtCod,edtFov,edtHandling,edtFod,edtOda,edtNgt,
            edtSubTotalWO,edtFuelCharge,edtSubTotal,edtGst,edtTotal,edtYield;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sundry_freight_calculator);

        init();
        initTextWatchers();  // attach watchers
        PinFocusListener();

        edtFuelCharge.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateFinalSubTotal(); // whenever fuel percent changes, recalculate
                calculateYield();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        radio_grp.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                switch (i){
                    case R.id.radio_Y:
                        lCod.setVisibility(View.VISIBLE);
                        break;

                    case R.id.radio_N:
                        lCod.setVisibility(View.GONE);
                        break;
                    default:
                        radioValue = "";
                        break;
                }
            }
        });


        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String bkgBranch = edtBranch.getText().toString();
                String Pin = edtDlyPin.getText().toString();
                String DlyBranch = edtDlyBranch.getText().toString();
                String WT = edtWt.getText().toString();
                String PKG = edtPkgs.getText().toString();
                String Declare = edtDeclare.getText().toString();
                String basis = spnBasis.getSelectedItem().toString();
                String Mode = spnModes.getSelectedItem().toString();


                new SundryFreightCalculatorAsync(SundryFreightCalculator.this
                ,bkgBranch,Pin,DlyBranch,WT,PKG,Declare,basis,Mode).execute();


            }
        });

    }

    private void initTextWatchers() {
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateSubTotal();
                calculateYield();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        edtFreight.addTextChangedListener(watcher);
        edtDkt.addTextChangedListener(watcher);
        edtCod.addTextChangedListener(watcher);
        edtFov.addTextChangedListener(watcher);
        edtHandling.addTextChangedListener(watcher);
        edtFod.addTextChangedListener(watcher);
        edtOda.addTextChangedListener(watcher);
        edtNgt.addTextChangedListener(watcher);
        edtWt.addTextChangedListener(watcher);
    }


    private void calculateSubTotal() {
        double frt = parseDouble(edtFreight.getText().toString());
        double dkt = parseDouble(edtDkt.getText().toString());
        double cod = parseDouble(edtCod.getText().toString());
        double fov = parseDouble(edtFov.getText().toString());
        double hand = parseDouble(edtHandling.getText().toString());
        double fod = parseDouble(edtFod.getText().toString());
        double oda = parseDouble(edtOda.getText().toString());
        double ngt = parseDouble(edtNgt.getText().toString());

        double subtotal = frt + dkt + cod + fov + hand + fod + oda + ngt;
        edtSubTotalWO.setText(String.valueOf(subtotal));
        calculateYield();
        calculateFinalSubTotal();

    }
    private void calculateFinalSubTotal() {
        double subtotalWO = parseDouble(edtSubTotalWO.getText().toString()); // value without fuel
        double fuelPercentage = parseDouble(edtFuelCharge.getText().toString()); // percent

        double finalTotal = subtotalWO + fuelPercentage;

        edtSubTotal.setText(String.format(Locale.US, "%.2f", finalTotal));
        calculateFinalAmountWithGST();
    }

    private void calculateYield() {
        double subTotal = parseDouble(edtSubTotal.getText().toString());
        double weight = parseDouble(edtWt.getText().toString());

        if (weight > 0) {
            double yield = subTotal / weight;
            edtYield.setText(String.format(Locale.US, "%.2f", yield));
        } else {
            edtYield.setText("0.00");
        }
    }

    private void calculateFinalAmountWithGST() {
        double subTotal = parseDouble(edtSubTotal.getText().toString());  // includes fuel already
        double gstAmount = (subTotal * 18) / 100;
        double finalTotalWithGST = subTotal + gstAmount;

        edtTotal.setText(String.format(Locale.US, "%.2f", finalTotalWithGST));
        edtGst.setText(String.format(Locale.US, "%.2f", gstAmount));
    }

    private double parseDouble(String value) {
        if (value == null || value.trim().isEmpty()) return 0;
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void init(){
        edtFreight = findViewById(R.id.edt_freight);
        edtDkt = findViewById(R.id.edt_dkt);
        edtCod = findViewById(R.id.edt_cod);
        edtFov = findViewById(R.id.edt_fov);
        edtHandling = findViewById(R.id.edt_handling);
        edtFod = findViewById(R.id.edt_fod);
        edtOda = findViewById(R.id.edt_oda);
        edtNgt = findViewById(R.id.edt_ngt);
        edtSubTotalWO = findViewById(R.id.edt_subtotalWofsc);
        edtFuelCharge = findViewById(R.id.edt_fuel_charge);
        edtSubTotal = findViewById(R.id.edt_subtotal);
        edtGst = findViewById(R.id.edt_gst);
        edtTotal = findViewById(R.id.edt_total);
        edtBranch = findViewById(R.id.bkg_branch);
        edtDlyPin = findViewById(R.id.dlyPin);
        edtDlyBranch = findViewById(R.id.dly_branch);
        edtWt = findViewById(R.id.wt);
        edtPkgs = findViewById(R.id.pkg);
        edtDeclare = findViewById(R.id.declare_value);
        edtYield = findViewById(R.id.edtYield);
        spnModes = findViewById(R.id.modes);
        spnBasis = findViewById(R.id.basis);
        btnCalculate = findViewById(R.id.btn_submit);
        txtfuel = findViewById(R.id.txtFuel);
        txtHead = findViewById(R.id.txtHeading);
        txtOda = findViewById(R.id.txtOda);
        radio_grp = findViewById(R.id.Radio_grp);
        radio_y = findViewById(R.id.radio_Y);
        radio_n = findViewById(R.id.radio_N);
        l1 = findViewById(R.id.l1_cal);
        l2 = findViewById(R.id.l2_cal);
        l4 = findViewById(R.id.l4_cal);
        l5 = findViewById(R.id.l5_cal);
        l6 = findViewById(R.id.l6_cal);
        l7 = findViewById(R.id.l7_cal);
        l8 = findViewById(R.id.l8_cal);
        l11 = findViewById(R.id.l11_cal);
        lCod = findViewById(R.id.lCod);
        edtBranch.setText(Util.getStringPreferences(SundryFreightCalculator.this, Util.PREFS_SESSION_BRANCH_CODE, ""));

    }

    private void applyMinValidation(final EditText editText, final double minValue, final String fieldName) {
        editText.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            private String lastValid = editText.getText().toString();

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    String currentText = editText.getText().toString().trim();

                    // If empty, default to "0"
                    if (currentText.isEmpty()) {
                        currentText = "0";
                        editText.setText("0");
                    }

                    double currentValue = Double.parseDouble(currentText);

                    if (currentValue < minValue) {
                        editText.setText(lastValid); // Revert to last valid value
                        Toast.makeText(SundryFreightCalculator.this,
                                fieldName + " cannot be less than " + minValue,
                                Toast.LENGTH_LONG).show();
                    } else {
                        lastValid = currentText;
                    }
                }
            }
        });
    }

    private void applyOdaDiscountValidation(final EditText editText, final double minValue, final double discountPercent) {
        editText.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String currentText = editText.getText().toString().trim();
                if (currentText.isEmpty()) {
                    currentText = "0";
                    editText.setText("0");
                }

                double enteredValue = Double.parseDouble(currentText);

                if (enteredValue < minValue) {
                    editText.setText(String.valueOf((int) minValue));
                    Toast.makeText(SundryFreightCalculator.this,
                            "ODA charge cannot be discounted more than " + minValue + "40%",
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void PinFocusListener(){
        edtDlyPin.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (!hasFocus) {
                    new PinCodes().execute();
                }
            }
        });
    }


    public class SundryFreightCalculatorAsync extends AsyncTask<Void, Void, String> {

        private ProgressDialog progressDialog;
        private WeakReference<Activity> ref;
        private String method = MethodsConstants.METHOD_SUNDRY_CALCULATOR;
        private DelegateStringResponse delegate;
        private String bkgBranch, Dlypincode, DlyBranch, wt, TOT_PKGS, declare_value, basis,Modes;

        public SundryFreightCalculatorAsync(Activity activity, String BkgBranch, String dlypincode, String dlyBranch,
                                            String Wt, String tot_PKGS, String Declare_value, String Basis,
                                            String modes) {
            this.ref = new WeakReference<>(activity); //
            this.bkgBranch = BkgBranch;
            this.Dlypincode = dlypincode;
            this.DlyBranch = dlyBranch;
            this.wt = Wt;
            this.TOT_PKGS = tot_PKGS;
            this.declare_value = Declare_value;
            this.basis = Basis;
            this.Modes = modes;
        }


        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressDialog = new ProgressDialog(ref.get());
            progressDialog.setCancelable(false);
            progressDialog.setMessage("Please wait");
            progressDialog.show();
        }

        @Override
        protected String doInBackground(Void... voids) {
            String response = null;
            try {
                String url = Util.TestURL(ref.get());
                String nameSpace = Util.NameSpace();
                HashMap<String, String> inputParams = new HashMap<>();

                String imeiNo = Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
                String simNo = Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
                String baBrn = Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
                String baCode = Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BA_CODE_PICKUP, "");



                inputParams.put("txt_BKG", bkgBranch);
                inputParams.put("txt_DLYBRN", DlyBranch);
                inputParams.put("ddlBasis", basis);
                inputParams.put("txt_DLYPin", Dlypincode);
                inputParams.put("txt_WT", wt);
                inputParams.put("txt_Package", TOT_PKGS);
                inputParams.put("ddldiv", Modes);
                inputParams.put("txtDeclared", declare_value);

                Log.d("SundryCalculator", "doInBackground: =======> " + inputParams.toString());

                CRMSoapCall crmSoapCall = new CRMSoapCall();
                response = crmSoapCall.SoapCallingSTR(url, method, nameSpace, inputParams);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return response;
        }

        @Override
        protected void onPostExecute(String response) {
            if (progressDialog != null && progressDialog.isShowing()) {
                progressDialog.dismiss();
            }

            if (response != null) {
                try {
                    JSONObject jsonObject = new JSONObject(response);
                    String message = jsonObject.optString("Message", "");

                    if (message.equalsIgnoreCase("Success")) {
                        l1.setVisibility(View.VISIBLE);
                        l2.setVisibility(View.VISIBLE);
                        l4.setVisibility(View.VISIBLE);
                        l5.setVisibility(View.VISIBLE);
                        l6.setVisibility(View.VISIBLE);
                        l7.setVisibility(View.VISIBLE);
                        l8.setVisibility(View.VISIBLE);
                        l11.setVisibility(View.VISIBLE);
                        txtHead.setVisibility(View.VISIBLE);

                        edtFreight.setText(jsonObject.optString("Freight", "0"));
                        edtDkt.setText(jsonObject.optString("DocketCharge", "0"));

                        edtCod.setText(jsonObject.optString("CODCharge", "0"));
                        edtFov.setText(jsonObject.optString("FOVCharge", "0"));
                        edtHandling.setText(jsonObject.optString("HandlingCharge", "0"));
                        edtFod.setText(jsonObject.optString("FODCharge", "0"));
                        edtOda.setText(jsonObject.optString("ODACharge", "0"));
                        edtNgt.setText(jsonObject.optString("NGTCharge", "0"));
                        txtfuel.setText("Fuel charge " + jsonObject.optString("FuelCharge", "0") +" %");

                        double Fuel = Double.parseDouble(jsonObject.optString("FuelCharge", "0"));
                        double subTotalFsc = Double.parseDouble(edtSubTotalWO.getText().toString());
                        double fuelCharge = (subTotalFsc * Fuel) / 100;
                        edtFuelCharge.setText(String.format(Locale.US, "%.2f", fuelCharge));

                        String odaChargeStr = jsonObject.optString("ODACharge", "0");
                        String odaDiscountStr = jsonObject.optString("ODA_DISCOUNT", "0");

                        double odaCharge = Double.parseDouble(odaChargeStr);
                        double odaDiscountPercent = Double.parseDouble(odaDiscountStr);
                        // Calculate minimum ODA allowed after discount
                        double minOdaAllowed = odaCharge - ((odaDiscountPercent / 100) * odaCharge);

                        String docketMin = jsonObject.optString("DocketCharge_Min", "0");
                        String fovCharge = jsonObject.optString("FOVCharge", "0");
                        String fodMin = jsonObject.optString("FODCharge_Min", "0");

                        applyOdaDiscountValidation(edtOda, minOdaAllowed, odaDiscountPercent);
                        applyMinValidation(edtDkt, Double.parseDouble(docketMin), "Docket charge");
                        applyMinValidation(edtFov, Double.parseDouble(fovCharge), "FOV charge");
                        applyMinValidation(edtFod, Double.parseDouble(fodMin), "FOD charge");


                    } else {
                        Toast.makeText(ref.get(), "Failed: " + message, Toast.LENGTH_SHORT).show();
                        l5.setVisibility(View.GONE);
                        l4.setVisibility(View.GONE);
                        l6.setVisibility(View.GONE);
                        l7.setVisibility(View.GONE);
                        l1.setVisibility(View.GONE);
                        l2.setVisibility(View.GONE);
                        l8.setVisibility(View.GONE);
                        l11.setVisibility(View.GONE);
                        txtHead.setVisibility(View.GONE);
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(ref.get(), "Invalid response format", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(ref.get(), "No response from server", Toast.LENGTH_SHORT).show();
            }
        }

    }


    private class PinCodes extends AsyncTask<Void, Void, Void> {

        String StringUrl = Util.TestURL(SundryFreightCalculator.this);
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_PINCODE_ENQUIRY_BKG;
        String Responce = "";

        @Override
        protected Void doInBackground(Void... params) {
            try {
                SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelope.dotNet = true;
                envelope.setOutputSoapObject(request);

                // Get values
                String pincode = edtDlyPin.getText().toString().trim();
                String loginBranch = edtBranch != null ? edtBranch.toString() : "";
                String divCode = ""; // Add logic if needed

                // Add parameters
                PropertyInfo pi = new PropertyInfo();

                pi.setName("pincode");
                pi.setValue(pincode);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("login_branch");
                pi.setValue(loginBranch);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("DIV_Code");
                pi.setValue(divCode);
                pi.setType(String.class);
                request.addProperty(pi);

                // Call the service
                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                httpTransport.debug = true;
                httpTransport.call(NAMESPACE + METHOD, envelope);

                // Get response
                if (envelope.bodyIn != null) {
                    SoapObject result = (SoapObject) envelope.bodyIn;
                    if (result.getPropertyCount() > 0 && result.getProperty(0) != null) {
                        Responce = result.getProperty(0).toString();
                        Log.d("SOAP_Response", "Response: " + Responce);
                    } else {
                        Responce = "";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                Responce = "";
            }

            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            super.onPostExecute(result);

            if (Responce == null || Responce.trim().isEmpty()) {
                Toast.makeText(SundryFreightCalculator.this, "Empty response from server", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                JSONObject jsonObject = new JSONObject(Responce);
                String message = jsonObject.optString("MESSAGE");

                if ("OK".equalsIgnoreCase(message)) {
                    String branch = jsonObject.optString("BRANCH", "");
                    edtDlyBranch.setText(branch);

                    String ODA_Cat = jsonObject.getString("ODA_CATAGORY");
                    if (ODA_Cat.equalsIgnoreCase("A") || ODA_Cat.equalsIgnoreCase("B") ){
                        txtOda.setTextColor(getResources().getColor(R.color.red));
                        txtOda.setText("ODA" + " Category-" + ODA_Cat);
                    }
                } else {
                    Toast.makeText(SundryFreightCalculator.this, "Invalid pincode or no data", Toast.LENGTH_SHORT).show();
                }

            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(SundryFreightCalculator.this, "JSON Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }



}