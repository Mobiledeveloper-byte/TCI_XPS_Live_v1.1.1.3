package com.tciexp.ba.tcixps.delevery;

import java.util.ArrayList;

import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import com.tciexp.ba.commons.ProgressDisplay;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import com.tciexp.ba.R;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

@SuppressLint("NewApi")
public class PinCodeEnqury extends Activity implements OnClickListener {
    TextView pincode, branch, city, location, state, codeType, odaCatagory, contact, email, octroi, entrytax, documentinbound, permit, transit;
    LinearLayout linear, oda_ll;
    ScrollView scrool;
    String StringUrl = "", branchCode;
    final String NAMESPACE = "http://tempuri.org/";
    final String METHOD = "PinCode_Enquiry";
    EditText edit_search;
    Button submit;
    SharedPreferences customSharedPreference;
    private ProgressDialog pDialog;
    private ProgressDisplay progressDisplay = new ProgressDisplay();
    private ImageView track_consign, branchLocate, freightCalculator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // TODO Auto-generated method stub
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pincode_enqury);

        StringUrl = Util.TestURL(this);

        track_consign = (ImageView) findViewById(R.id.main_consignment_tracking);
        branchLocate = (ImageView) findViewById(R.id.main_branch_locator);
        freightCalculator = (ImageView) findViewById(R.id.main_freight_calculator);

        track_consign.setOnClickListener(this);
        branchLocate.setOnClickListener(this);
        freightCalculator.setOnClickListener(this);

        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color
                .parseColor("#FFFFFF")));
        getActionBar().setDisplayHomeAsUpEnabled(true);
        pincode = (TextView) findViewById(R.id.pincode_pin_code);
        branch = (TextView) findViewById(R.id.pincode_branch);
        city = (TextView) findViewById(R.id.pincode_city);
        location = (TextView) findViewById(R.id.pincode_location);
        state = (TextView) findViewById(R.id.pincode_state);
        codeType = (TextView) findViewById(R.id.pincode_codetype);
        odaCatagory = (TextView) findViewById(R.id.pincode_oda);
        contact = (TextView) findViewById(R.id.pincode_contact);
        customSharedPreference = getSharedPreferences(BA_Login.MY_PREFS_NAME, MODE_PRIVATE);
        branchCode = customSharedPreference.getString("pinCodeBranch", "");


        contact.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                String phnum = contact.getText().toString();
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + phnum));
                startActivity(callIntent);
            }
        });
        email = (TextView) findViewById(R.id.pincode_email);
        email.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts(
                        email.getText().toString(), "", null));
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "");
                startActivity(Intent.createChooser(emailIntent, "Send email..."));
            }
        });

        octroi = (TextView) findViewById(R.id.pincode_oct);
        entrytax = (TextView) findViewById(R.id.pincode_entry_tax);
        documentinbound = (TextView) findViewById(R.id.pincode_entry_document);
        permit = (TextView) findViewById(R.id.pincode_entry_permits);
        transit = (TextView) findViewById(R.id.pincode_transit);


        linear = (LinearLayout) findViewById(R.id.pin_linear);
        oda_ll = (LinearLayout) findViewById(R.id.ll_oda);
        scrool = (ScrollView) findViewById(R.id.pin_scroll);
        edit_search = (EditText) findViewById(R.id.pincode_search);
        submit = (Button) findViewById(R.id.btnSubmit_pincode);
        submit.setOnClickListener(this);
        //new getData().execute();
    }


    class getData extends AsyncTask<Void, Void, Void> {
        CRMSoapCall call;
        String resp[];
        ArrayList<String> responce;
        //		ProgressDialog pDialog;
        String Responce;

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
//			pDialog=new ProgressDialog(PinCodeEnqury.this);
//			pDialog.setMessage("Please wait..");
//			pDialog.setCancelable(false);
//			pDialog.show();

//			MapsUtils.showProgressDialog(PinCodeEnqury.this, pDialog);
//			super.onPreExecute();

            pDialog = progressDisplay.showProgressDialog(PinCodeEnqury.this, pDialog);
        }

        @Override
        protected Void doInBackground(Void... params) {
            // TODO Auto-generated method stub
            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request); // prepare request
                envelop.bodyOut = request;

                PropertyInfo pi = new PropertyInfo();
                pi.setName("pincode");
                pi.setValue(edit_search.getText().toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("login_branch");
                pi.setValue(branchCode);
                pi.setType(String.class);
                request.addProperty(pi);


                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);


                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                httpTransport.debug = true;


                httpTransport.call(NAMESPACE + METHOD, envelop);


                SoapObject result = (SoapObject) envelop.bodyIn;


                Responce = result.getProperty(0).toString();
                //Log.d("MainTable", ": " + Responce);
                //  message_appr=result.getProperty(0).toString();


            } catch (Exception e) {
                e.getMessage();

                e.printStackTrace();

            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            // TODO Auto-generated method stub
            if (PinCodeEnqury.this.isFinishing()) {
                return;
            }
//			MapsUtils.dismissProgressDialog(pDialog);
            progressDisplay.dismissProgressDialog(pDialog);
            try {
                JSONObject jsonObject = new JSONObject(Responce);
                String message = jsonObject.getString("MESSAGE");
                if (message.equalsIgnoreCase("OK")) {
                    scrool.setVisibility(View.VISIBLE);
                    linear.setVisibility(View.GONE);
                    pincode.setText(jsonObject.getString("PINCODE"));
                    branch.setText(jsonObject.getString("BRANCH"));
                    city.setText(jsonObject.getString("CITY"));
                    location.setText(jsonObject.getString("LOCATION"));
                    state.setText(jsonObject.getString("STATE"));
                    codeType.setText(jsonObject.getString("PINCODE_TYPE"));
                    contact.setText(Html.fromHtml("<u>" + jsonObject.getString("CONTACT_NO") + "</u>"));
                    email.setText(Html.fromHtml("<u>" + jsonObject.getString("EMAIL_ID") + "</u>"));
                    octroi.setText(jsonObject.getString("MBG_SUR"));
                    entrytax.setText(jsonObject.getString("MBG_AIR"));
                    documentinbound.setText(jsonObject.getString("DOCUMENT_INBOUND"));
                    permit.setText(jsonObject.getString("MBG_RAIL"));
                    transit.setText(jsonObject.getString("TRANSIT_DAYS"));
                    //odaCatagory.setText(jsonObject.getString("ODA_CATAGORY"));
                    if (jsonObject.getString("PINCODE_TYPE").equalsIgnoreCase("ODA")) {
                        codeType.setText(jsonObject.getString("PINCODE_TYPE") + "-" + jsonObject.getString("ODA_CATAGORY"));
                        codeType.setTextColor(Color.RED);

                        //oda_ll.setVisibility(View.GONE);
                    } else if (jsonObject.getString("PINCODE_TYPE").equalsIgnoreCase("SERVICEABLE")) {
                        codeType.setTextColor(getResources().getColor(R.color.green));
                    } else {
                        codeType.setTextColor(Color.BLACK);
                    }
                } else {
                    AlertDialog.Builder alert = new AlertDialog.Builder(PinCodeEnqury.this);
                    alert.setMessage(message);
                    alert.setPositiveButton("Ok", new DialogInterface.OnClickListener() {

                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            // TODO Auto-generated method stub
                            dialog.dismiss();
                        }
                    });
                    alert.show();

                    //Toast.makeText(PinCodeEnqury.this, message, Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                // TODO: handle exception
            }

            super.onPostExecute(result);
        }

    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        if (v == submit) {
            new getData().execute();
        } else if (v == track_consign) {
            Intent tr = new Intent(PinCodeEnqury.this, TciExpressConsignmentTracking.class);
            startActivity(tr);
        } else if (v == branchLocate) {
            Intent tr = new Intent(PinCodeEnqury.this, TciExpressBranchLocator.class);
            startActivity(tr);
        } else if (v == freightCalculator) {
//            Intent tr = new Intent(PinCodeEnqury.this, TciExpressFreightCalculator.class);
            Intent tr = new Intent(this, MsrHelpEnquiryActivity.class);
            tr.putExtra("baName", Util.getStringPreferences(this,
                    Util.PREFS_SESSION_BA_NAME, ""));
            tr.putExtra("branch", Util.getStringPreferences(this,
                    Util.PREFS_SESSION_BRANCH_CODE, ""));
            tr.putExtra("baCode", Util.getStringPreferences(this,
                    Util.PREFS_SESSION_BA_CODE, ""));
            startActivity(tr);
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if ((keyCode == KeyEvent.KEYCODE_BACK)) {
            if (linear.getVisibility() == View.VISIBLE) {
                finish();
            } else {
                scrool.setVisibility(View.GONE);
                linear.setVisibility(View.VISIBLE);
                pincode.setText("");
                branch.setText("");
                city.setText("");
                location.setText("");
                state.setText("");
                codeType.setText("");
                odaCatagory.setText("");
                contact.setText("");
                email.setText("");
                octroi.setText("");
                entrytax.setText("");
                documentinbound.setText("");
                permit.setText("");
                transit.setText("");
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onMenuItemSelected(int featureId, MenuItem item) {
        int itemId = item.getItemId();
        switch (itemId) {
            case android.R.id.home:
                //finish();

                // Toast.makeText(this, "home pressed", Toast.LENGTH_LONG).show();
                if (linear.getVisibility() == View.VISIBLE) {
                    finish();
                } else {
                    scrool.setVisibility(View.GONE);
                    linear.setVisibility(View.VISIBLE);
                    pincode.setText("");
                    branch.setText("");
                    city.setText("");
                    location.setText("");
                    state.setText("");
                    codeType.setText("");
                    odaCatagory.setText("");
                    contact.setText("");
                    email.setText("");
                    octroi.setText("");
                    entrytax.setText("");
                    documentinbound.setText("");
                    permit.setText("");
                    transit.setText("");
                }
                break;

        }
        return super.onMenuItemSelected(featureId, item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (progressDisplay != null)
            progressDisplay.dismissProgressDialog(pDialog);
    }
}
