package com.tciexp.ba.user.ba.pickup;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupProposedActivity;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class OnlineMbgPickup extends AppCompatActivity {

    Spinner spinnerBooking;
    EditText Cnee_name,Cnor_name,Cnee_mob,Cnor_mob,basis,division, pincode,tot_pkt,actualWeight,chargeWeight,
            inv_no,inv_date,inv_value,EWB_NO,TotalFreight,cust_code,cnee_pincode,freight,fuelSurface,subTotal,
            cnorAdd,cneeAdd,gst,total,bal_amt,payId,paystatus,payDt,gstIn,panNo,goodsDes,cnorEmail,cneeEmail;
    String div = "";
    Button btn_calculate,btnSubmit;
    String MBG_flag = "";
    private double totalAmount = 0.0;
    private double totalFreight = 0.0;
    GridLayout grid_frt;
    LinearLayout layCalBtn;

    @SuppressLint({"MissingInflatedId", "WrongViewCast"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_online_mbg_pickup);

        spinnerBooking = findViewById(R.id.spinner_Booking);
        Cnee_name = findViewById(R.id.cnee_name);
        Cnor_name = findViewById(R.id.cnor_name);
        Cnee_mob = findViewById(R.id.cnne_mob);
        Cnor_mob = findViewById(R.id.cnor_mob);
        cneeAdd = findViewById(R.id.cnee_add);
        cnorAdd = findViewById(R.id.cnor_add);
        cnorEmail = findViewById(R.id.cnee_email);
        cneeEmail = findViewById(R.id.cnee_email);
        cust_code = findViewById(R.id.cust_code);
        basis = findViewById(R.id.basis);
        division = findViewById(R.id.division);
        pincode = findViewById(R.id.pincode);
        cnee_pincode = findViewById(R.id.cnee_pin);
        tot_pkt = findViewById(R.id.totpkt);
        actualWeight = findViewById(R.id.actualWt);
        chargeWeight = findViewById(R.id.chargeWt);
        inv_no = findViewById(R.id.inv_no);
        inv_date = findViewById(R.id.inv_date);
        inv_value = findViewById(R.id.inv_value);
        EWB_NO = findViewById(R.id.EWB_NO);
        TotalFreight = findViewById(R.id.tot_frieght);
        freight = findViewById(R.id.freight);
        fuelSurface = findViewById(R.id.fuelSurface);
        subTotal = findViewById(R.id.SubTotal);
        gst = findViewById(R.id.gst);
        total = findViewById(R.id.total);
        bal_amt = findViewById(R.id.balance_amount);
        panNo = findViewById(R.id.panNo);
        grid_frt = findViewById(R.id.grid_frt);
        layCalBtn = findViewById(R.id.calBtn);
        payId = findViewById(R.id.paymentId);
        paystatus = findViewById(R.id.payStatus);
        payDt = findViewById(R.id.paymentDtd);
        gstIn = findViewById(R.id.gstIn);
        goodsDes = findViewById(R.id.goods);
        btn_calculate = findViewById(R.id.btn_Cal_freight);
        btnSubmit = findViewById(R.id.submitOnline);

//         Execute the AsyncTask to fetch data and set it to the spinner
        new BookingID(this, spinnerBooking).execute();

        btn_calculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String baCode = Util.getStringPreferences(OnlineMbgPickup.this, Util.PREFS_SESSION_BA_CODE,"");
                String baPickupBrn = Util.getStringPreferences(OnlineMbgPickup.this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP,"");
                MBG_flag = "Y";
                String pin = cnee_pincode.getText().toString();
                String actualWt = actualWeight.getText().toString();
                String charge = chargeWeight.getText().toString();


                String divCode = division.getText().toString();
                if (divCode.equals("SURFACE")){
                    div = "21";
                }else if (divCode.equals("AIR")){
                    div = "22";
                }else if (divCode.equals("RAIL")){
                    div = "23";
                }
                if (charge != null && !charge.isEmpty()) {
                    try {
                        double chargeValue = Double.parseDouble(charge);
                        double actualWtValue = Double.parseDouble(actualWt);

                        if (chargeValue >= actualWtValue) {
                            new MbgRateCalculate(div, "", baPickupBrn, "", pin, charge, baCode, "", MBG_flag, OnlineMbgPickup.this).execute();
                            grid_frt.setVisibility(View.VISIBLE);

                        } else {
                            // Handle the case where charge value is less than actual weight
                            Util.showAlertMessage(OnlineMbgPickup.this, "", "Charge Weight can not less than actual weight", 0);
                        }
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                        Toast.makeText(OnlineMbgPickup.this, "Invalid weight values", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Util.showAlertMessage(OnlineMbgPickup.this, "", "Charge weight cannot be empty", 0);
                }
            }
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String spinBooking = spinnerBooking.getSelectedItem().toString();
                String CustCode = cust_code.getText().toString();
                String cnorname = Cnor_name.getText().toString();
                String cneename = Cnee_name.getText().toString();
                String cnorAddress = cnorAdd.getText().toString();
                String cneeAddress = cneeAdd.getText().toString();
                String cnormail = cnorEmail.getText().toString();
                String cneeMail = cneeEmail.getText().toString();
                String cnorPhone = Cnor_mob.getText().toString();
                String cneePhone = Cnee_mob.getText().toString();
                String div = division.getText().toString();
                String Basis = basis.getText().toString();
                String cnorpinCode = pincode.getText().toString();
                String cneePin = cnee_pincode.getText().toString();
                String totPKT = tot_pkt.getText().toString();
                String actWt = actualWeight.getText().toString();
                String charWt = chargeWeight.getText().toString();
                // freight comes by api
                String totFrgtPaid = TotalFreight.getText().toString();
                // calculate freight
                String calculatedTotal = total.getText().toString();
                String balancedAmount = bal_amt.getText().toString();
                String invNO = inv_no.getText().toString();
                String invDate = inv_date.getText().toString();
                String invValue = inv_value.getText().toString();
                String ewb_No = EWB_NO.getText().toString();
                String goods_Des = goodsDes.getText().toString();
                String pay_ID = payId.getText().toString();
                String pay_status = paystatus.getText().toString();
                String pay_dt = payDt.getText().toString();
                String pan_num = panNo.getText().toString();
                String gst_IN = gstIn.getText().toString();

                int changeWt = Integer.parseInt(charWt);
                int actlWt = Integer.parseInt(actWt);

                if (changeWt > actlWt){
                    if(balancedAmount.toString().isEmpty()){
                        Util.showAlertMessage(OnlineMbgPickup.this, "", "Please Calculate Total Freight", 0);
                    }else{
                        new SubmitOnlineMbg(OnlineMbgPickup.this, spinBooking, CustCode, cnorname, cneename, cnorAddress, cneeAddress, cnormail,cneeMail,cnorPhone,
                                cneePhone,div,Basis,cnorpinCode,cneePin,totPKT,actWt,charWt,totFrgtPaid,calculatedTotal,balancedAmount,invNO,invDate,invValue,
                                ewb_No,goods_Des,pay_ID,pay_status,pay_dt,pan_num,gst_IN).execute();
                    }
                }else{
                    new SubmitOnlineMbg(OnlineMbgPickup.this, spinBooking, CustCode, cnorname, cneename, cnorAddress, cneeAddress, cnormail,cneeMail,cnorPhone,
                            cneePhone,div,Basis,cnorpinCode,cneePin,totPKT,actWt,charWt,totFrgtPaid,calculatedTotal,balancedAmount,invNO,invDate,invValue,
                            ewb_No,goods_Des,pay_ID,pay_status,pay_dt,pan_num,gst_IN).execute();
                }
            }
        });

        chargeWeight.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Reset the grid layout visibility
                layCalBtn.setVisibility(View.VISIBLE);
                grid_frt.setVisibility(View.GONE);
                bal_amt.setText("");
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Optionally, you can reset the chargeWeight value if needed
                // chargeWeight.setText(""); // Uncomment this line to reset the value
            }
        });

        spinnerBooking.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedValue = (String) parent.getItemAtPosition(position);
                if (!selectedValue.equals("Please select Booking Id")) {
                    new DetailInfoTask(OnlineMbgPickup.this).execute(selectedValue);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }



    public class BookingID extends AsyncTask<Void, Void, ArrayList<String>> {

        private final String NAMESPACE = "http://tempuri.org/";
        private final String METHOD = MethodsConstants.METHOD_BOOKING_ID;
        private final Context context;
        private final Spinner spinID;

        public BookingID(Context context, Spinner spinID) {
            this.context = context;
            this.spinID = spinID;
        }

        @Override
        protected ArrayList<String> doInBackground(Void... voids) {
            ArrayList<String> values = new ArrayList<>();

            try {
                values.add("Please select Booking Id");
                SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);

                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                request.addProperty("branch_code", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
                envelope.dotNet = true;

                envelope.setOutputSoapObject(request);
                envelope.bodyOut = request;
                envelope.dotNet = true;
                envelope.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
                httpTransport.debug = true;

                httpTransport.call(NAMESPACE + METHOD, envelope);
                SoapObject result = (SoapObject) envelope.bodyIn;

                // Check if the result is a SoapObject
                if (result instanceof SoapObject) {
                    SoapObject resultSoapObject = (SoapObject) result;

                    // Get the first property
                    Object property = resultSoapObject.getProperty(0);

                    // Check if the property is a SoapObject
                    if (property instanceof SoapObject) {
                        SoapObject anyTypeElement = (SoapObject) property;

                        // Loop through the properties of anyTypeElement
                        for (int i = 0; i < anyTypeElement.getPropertyCount(); i++) {
                            // Get the i-th property
                            Object innerProperty = anyTypeElement.getProperty(i);

                            // Extract the value and add it to the list
                            String value = innerProperty.toString();
                            values.add(value);
                        }
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            return values;
        }

        @Override
        protected void onPostExecute(ArrayList<String> result) {
            super.onPostExecute(result);
            try {
                // Parse and format the result values
                ArrayList<String> formattedValues = new ArrayList<>();
                for (String value : result) {
                    String[] parts = value.split(">");
                    if (parts.length > 0) {
                        formattedValues.add(parts[0]); // Use parts[0] for MBG10009
                    }
                }

                // Set the spinner data
                ArrayAdapter<String> adapter = new ArrayAdapter<>(context,
                        android.R.layout.simple_spinner_item, formattedValues);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinID.setAdapter(adapter);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public class DetailInfoTask extends AsyncTask<String, Void, String> {
        private final String NAMESPACE = "http://tempuri.org/";
        private final String METHOD = MethodsConstants.METHOD_BOOKING_DETAIL; // replace with actual method name
        private final Context context;
        private ProgressDialog progressDialog;

        public DetailInfoTask(Context context) {
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressDialog = new ProgressDialog(context);
            progressDialog.setMessage("Loading details, please wait...");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        @Override
        protected String doInBackground(String... params) {
            String resultValue = "";

            try {
                SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);

                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                request.addProperty("v_ORDER_NO", params[0]); // assuming the SOAP method takes a booking_id parameter
                envelope.dotNet = true;

                envelope.setOutputSoapObject(request);
                envelope.bodyOut = request;
                envelope.dotNet = true;
                envelope.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
                httpTransport.debug = true;

                httpTransport.call(NAMESPACE + METHOD, envelope);
                SoapObject result = (SoapObject) envelope.bodyIn;

                // Check if the result is a SoapObject
                if (result instanceof SoapObject) {
                    resultValue = result.getProperty(0).toString(); // extract the result value
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            return resultValue;
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            progressDialog.dismiss();

            if (result != null && !result.isEmpty()) {
                Log.d("DetailInfoTask", "Result: " + result); // Log the entire result

                String[] parts = result.split("\\|");
                for (String part : parts) {
                    String[] keyValue = part.split("=");
                    if (keyValue.length == 2) {
                        String key = keyValue[0].trim();
                        String value = keyValue[1].trim().replaceAll("[;}]", "");
                        Log.d("DetailInfoTask", key + ": " + value); // Log each key-value pair

                        switch (key) {
                            case "CNEE_NAME":
                                Cnee_name.setText(value);
                                Cnee_name.setEnabled(false);
                                break;
                            case "CUST_CODE":
                                cust_code.setText(value);
                                cust_code.setEnabled(false);
                                break;
                            case "SHIPPER_NAME":
                                Cnor_name.setText(value);
                                Cnor_name.setEnabled(false);
                                break;
                            case "SHIPPER_PH_NO":
                                Cnor_mob.setText(value);
                                Cnor_mob.setEnabled(false);
                                break;
                            case "SHIPPER_PINCODE":
                                pincode.setText(value);
                                pincode.setEnabled(false);
                                break;
                            case "CNEE_PINCODE":
                                cnee_pincode.setText(value);
                                cnee_pincode.setEnabled(false);
                                break;
                            case "SHIPPER_ADDRESS":
                                cnorAdd.setText(value);
                                cnorAdd.setEnabled(false);
                                break;
                            case "SHIPPR_EMAIL":
                                cnorEmail.setText(value);
                                cnorEmail.setEnabled(false);
                                break;
                            case "CNEE_EMAIL":
                                cneeEmail.setText(value);
                                cneeEmail.setEnabled(false);
                                break;
                            case "CNEE_ADDRESS":
                                cneeAdd.setText(value);
                                cneeAdd.setEnabled(false);
                                break;
                            case "CNEE_PH_NO":
                                Cnee_mob.setText(value);
                                Cnee_mob.setEnabled(false);
                                break;
                            case "BOOKING_BASIS":
                                basis.setText(value);
                                basis.setEnabled(false);
                                break;
                            case "DIVISION_CODE":
                                division.setText(value);
                                division.setEnabled(false);
                                break;
                            case "INVOICE_NO":
                                inv_no.setText(value);
                                inv_no.setEnabled(false);
                                break;
                            case "INVOICE_DT":
                                inv_date.setText(value);
                                inv_date.setEnabled(false);
                                break;
                            case "INVOICE_VALUE":
                                inv_value.setText(value);
                                inv_value.setEnabled(false);
                                break;
                            case "ACTUAL_WEIGHT":
                                actualWeight.setText(value);
                                chargeWeight.setText(value);
                                break;
                            case "TOT_PKGS":
                                tot_pkt.setText(value);
                                //tot_pkt.setEnabled(false);
                                break;
                            case "EWB_NO":
                                EWB_NO.setText(value);
                                EWB_NO.setEnabled(false);
                                break;
                            case "GOODS_DESC":
                                goodsDes.setText(value);
                                goodsDes.setEnabled(false);
                                break;
                            case "GSTIN":
                                gstIn.setText(value);
                                gstIn.setEnabled(false);
                                break;
                            case "PAYMENT_ID":
                                payId.setText(value);
                                payId.setEnabled(false);
                                break;
                            case "PAYMENT_STATUS":
                                paystatus.setText(value);
                                paystatus.setEnabled(false);
                                break;
                            case "PAYMENT_DATE":
                                payDt.setText(value);
                                payDt.setEnabled(false);
                                break;
                            case "PAN_NO":
                                panNo.setText(value);
                                panNo.setEnabled(false);
                                break;
                            case "TOT_FREIGHT":
                                TotalFreight.setText(value);
                                TotalFreight.setEnabled(false);
                                totalFreight = Double.parseDouble(value);
                                break;
                            default:
                                Log.d("DetailInfoTask", "Unexpected key: " + key); // Log unexpected keys
                                break;
                        }
                    } else {
                        Log.e("DetailInfoTask", "Invalid key-value pair: " + part); // Log invalid key-value pairs
                    }
                }
            } else {
                Toast.makeText(context, "Failed to retrieve details", Toast.LENGTH_LONG).show();
            }
        }
    }

    public class MbgRateCalculate extends AsyncTask<Void, Void, ArrayList<HashMap<String, String>>> {

        String StringUrl;
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_FREIGHT_HELP_BA_DIV;
        Exception error = null;
        String IS_SUCCESS = "", ERROR_MSG = "";
        ArrayList<HashMap<String, String>> style = new ArrayList<>();
        private ProgressDialog pd;
        private String baCodePickup, divCode, docketNo, bkgBrn, dlyBrn, declaredVAL, pin, risk, pckts, chrgWeight, cod, basisId, tbbFlag, baCode,
                baBrn, mbgFlag;
        private Context context;
        private WeakReference<OnlineMbgPickup> ref;

        public MbgRateCalculate(String divCod,String baCodePickup, String bkgBrn, String dlyBrn, String pin, String chrgWeight, String baCode, String baBrn,String mbgFlag, OnlineMbgPickup activity) {
            this.divCode = divCod;
            this.baCodePickup = baCodePickup;
            this.bkgBrn = bkgBrn;
            this.dlyBrn = dlyBrn;
            this.pin = pin;
            this.chrgWeight = chrgWeight;
            this.baCode = baCode;
            this.baBrn = baBrn;
            this.mbgFlag = mbgFlag;
            this.ref = new WeakReference<OnlineMbgPickup>(activity);

            StringUrl = Util.TestURL(activity);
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

                CRMSoapCall request = new CRMSoapCall();
                String responseStr = request.SoapCallingSTR(StringUrl, METHOD, NAMESPACE, param);

                if (responseStr == null) {
                    Log.e("Response", "SOAP call returned null");
                    ERROR_MSG = "SOAP call returned null";
                    return result;
                }


                Log.d("Response", responseStr); // Print response for debugging

                responseStr = responseStr.trim();

                JSONObject respObj = new JSONObject(responseStr);
                IS_SUCCESS = respObj.getString("FLAG");
                String respStr = respObj.getString("FINAL");

                // Check if contains JsonArray
                if (!respStr.contains("[")) {
                    ERROR_MSG = respStr;
                    return result;
                }
                JSONArray resultArr = new JSONArray(respStr);
                int len = resultArr.length();
                for (int i = 0; i < len; i++) {
                    JSONObject resultObj = resultArr.getJSONObject(i);
                    String key = resultObj.optString("NAME");
                    String val = resultObj.optString("VALUE");

                    String style_name = resultObj.optString("STYLE_NAME");
                    String style_value = resultObj.optString("STYLE_VALUE");

                    if (key != null && val != null) {
                        HashMap<String, String> response = new HashMap<>();
                        response.put("NAME", key);
                        response.put("VALUE", val);
                        result.add(response);

                        HashMap<String, String> styleMap = new HashMap<>();
                        styleMap.put("STYLE_NAME", style_name);
                        styleMap.put("STYLE_VALUE", style_value);
                        style.add(styleMap);
                    } else {
                        Log.w("MbgRateCalculate", "Skipping entry with null key or value: " + resultObj);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                error = e;
            }
            return result;
        }

        @Override
        protected void onPostExecute(ArrayList<HashMap<String, String>> result) {
            super.onPostExecute(result);
            OnlineMbgPickup activity = ref.get();

            if (activity == null) {
                return;
            }

            try {
                if (IS_SUCCESS != null && IS_SUCCESS.equals("SUCCESS")) {
                    // Loop through the result list and set values to EditText fields
                    for (HashMap<String, String> map : result) {
                        String name = map.get("NAME");
                        String value = map.get("VALUE");

                        // Log for debugging
                        Log.d("MbgRateCalculate", "Setting value: " + name + " = " + value);

                        if (name != null && value != null) {
                            // Example: Set values to EditText based on NAME
                            if (name.equals("Freight :")) {
                                activity.freight.setText(value);
                                activity.freight.setEnabled(false);
                            } else if (name.equals("Fuel Surcharge :")) {
                                activity.fuelSurface.setText(value);
                                activity.fuelSurface.setEnabled(false);

                            }else if (name.equals("Sub Total :")){
                                activity.subTotal.setText(value);
                                activity.subTotal.setEnabled(false);

                            }else if (name.equals("GST 18 % :")){
                                activity.gst.setText(value);
                                activity.gst.setEnabled(false);

                            }else if (name.equals("TOTAL :")){
                                activity.total.setText(value);
                                activity.total.setEnabled(false);
                                activity.totalAmount = Double.parseDouble(value.replaceAll("[^\\d.]", ""));
                            }
                            // Add more conditions for other fields as needed
                        } else {
                            Log.w("MbgRateCalculate", "Name or value is null for entry: " + map);
                        }
                    }
                    activity.updateBalanceAmount();
                } else {
                    // Handle unsuccessful response if needed
                    Toast.makeText(activity, "Error: " + ERROR_MSG, Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(activity, "Error occurred: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }

    }

    public class SubmitOnlineMbg extends AsyncTask<Void, Void, String>{

        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_SUBMIT_MBG_DWB;
        public Context context;
        private String status;
        private ProgressDialog pDialog;

        private String bookingID,custCode,cnor,cnee,cnorAdd,cneeAdd,cnorMail,cneeMail,cnorMob,cneeMob,div,basis,cnorPin,
                cneePin,totPkt,actualWt,chargeWt,totFreightPaid,totCalFreight,BalAmount,invNum,invDate,invVal,eWayNo,goodsDes,
        paymentId,paymentStatus,paymentDate,panNo,gstIN;

        public SubmitOnlineMbg(Context context, String bookingID, String custCode, String cnor,
                               String cnee, String cnorAdd, String cneeAdd, String cnorMail, String cneeMail, String cnorMob, String cneeMob,
                               String div, String basis, String cnorPin, String cneePin, String totPkt, String actualWt,
                               String chargeWt, String totFreightPaid, String totCalFreight, String balAmount, String invNum,
                               String invDate, String invVal, String eWayNo, String goodsDes, String paymentId,
                               String paymentStatus, String paymentDate, String panNo, String gstIN) {

            this.context = context;
            this.bookingID = bookingID;
            this.custCode = custCode;
            this.cnor = cnor;
            this.cnee = cnee;
            this.cnorAdd = cnorAdd;
            this.cneeAdd = cneeAdd;
            this.cnorMail = cnorMail;
            this.cneeMail = cneeMail;
            this.cnorMob = cnorMob;
            this.cneeMob = cneeMob;
            this.div = div;
            this.basis = basis;
            this.cnorPin = cnorPin;
            this.cneePin = cneePin;
            this.totPkt = totPkt;
            this.actualWt = actualWt;
            this.chargeWt = chargeWt;
            this.totFreightPaid = totFreightPaid;
            this.totCalFreight = totCalFreight;
            this.BalAmount = balAmount;
            this.invNum = invNum;
            this.invDate = invDate;
            this.invVal = invVal;
            this.eWayNo = eWayNo;
            this.goodsDes = goodsDes;
            this.paymentId = paymentId;
            this.paymentStatus = paymentStatus;
            this.paymentDate = paymentDate;
            this.panNo = panNo;
            this.gstIN = gstIN;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pDialog = new ProgressDialog(context);
            pDialog.setMessage("Please wait...");
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(Void... voids) {

            try {
                SoapObject soapObject = new SoapObject(NAMESPACE, METHOD);
                SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                // Add properties to the soapObject
                soapObject.addProperty("branch_code", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
                soapObject.addProperty("bacode", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));
                soapObject.addProperty("Booking_Id",bookingID);
                soapObject.addProperty("cust_code",custCode);
                soapObject.addProperty("Cnor_Name",cnor);
                soapObject.addProperty("Cnee_Name",cnee);
                soapObject.addProperty("Cnor_Add",cnorAdd);
                soapObject.addProperty("Cnee_Add",cneeAdd );
                soapObject.addProperty("Cnor_Email",cnorMail);
                soapObject.addProperty("Cnee_Email",cneeMail);
                soapObject.addProperty("Cnor_Mobile",cnorMob);
                soapObject.addProperty("Cnee_Mobile",cneeMob);
                soapObject.addProperty("Division",div);
                soapObject.addProperty("Basis",basis);
                soapObject.addProperty("Cnor_Pincode",cnorPin);
                soapObject.addProperty("Cnee_Pincode",cneePin);
                soapObject.addProperty("tot_pk",totPkt);
                soapObject.addProperty("Actual_weight",actualWt);
                soapObject.addProperty("Charge_Weight",chargeWt);
                soapObject.addProperty("Total_Freight_Paid",totFreightPaid);
                soapObject.addProperty("Calculate_Freight",totCalFreight);
                soapObject.addProperty("Blance_Amount_To_Collect",BalAmount);
                soapObject.addProperty("Invoice_No",invNum);
                soapObject.addProperty("Invoice_Date",invDate);
                soapObject.addProperty("Invoice_Value",invVal);
                soapObject.addProperty("EWB_No",eWayNo);
                soapObject.addProperty("Payment_Id",paymentId);
                soapObject.addProperty("Payment_Status",paymentStatus);
                soapObject.addProperty("Payment_Date",paymentDate);
                soapObject.addProperty("Pan_no",panNo);
                soapObject.addProperty("Gstin",gstIN);
                soapObject.addProperty("totalsticker","");
                soapObject.addProperty("soft_sticker","Y");
                soapObject.addProperty("from_ser","");
                soapObject.addProperty("aud_user","");
                // ... (add your soapObject.addProperty calls)
                Log.d("CRETED DEV PARA",soapObject.toString());
                envelope.dotNet = true;
                envelope.setAddAdornments(false);
                envelope.setOutputSoapObject(soapObject);
//            Log.d("mysoap", envelope.bodyOut.toString());
                HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
                httpTransport.call(NAMESPACE + METHOD, envelope);

                if (envelope.bodyIn instanceof SoapObject) {
                    SoapObject result = (SoapObject) envelope.bodyIn;
                    Log.d("myresult", result.toString());
                    status = result.getProperty(0).toString();
                } else {
                    status = "No valid response received.";
                }
            } catch (IOException e) {
                e.printStackTrace();
                status = "IOException: " + e.getMessage();
                Log.d("myexception1",status.toString());
            } catch (XmlPullParserException e) {
                e.printStackTrace();
                status = "XmlPullParserException: " + e.getMessage();
                Log.d("myexception2",status.toString());

            } catch (Exception e) {
                e.printStackTrace();
                status = "Exception: " + e.getMessage();
                Log.d("myexception3",status.toString());

            }

            return status;
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            if (pDialog.isShowing()) {
                pDialog.dismiss();
            }

            // Remove "SUCCESS" part if it exists in the result
            String displayResult = result;
            String finalMessage;
            if (displayResult.startsWith("SUCCESS|OK|")) {
                String docketNumber = displayResult.substring(11);  // Remove "SUCCESS|OK|"
                finalMessage = "Docket No. " + docketNumber + " submitted Successfully.";
            } else {
                finalMessage = displayResult + " ERROR.";  // Use the original result message
            }


            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Submitted");
            builder.setMessage(finalMessage);
            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                    if (context instanceof Activity) {
                        ((Activity) context).finish();
                    }
                }
            });
            AlertDialog dialog = builder.create();
            dialog.show();
        }

    }

    public void updateBalanceAmount() {
        if (totalAmount != 0.0 && totalFreight != 0.0) {
            double balanceAmount = totalAmount - totalFreight;
            bal_amt.setText(String.valueOf(balanceAmount));
            bal_amt.setEnabled(false);
        }
    }


}