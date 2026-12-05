package com.tciexp.ba.user.ba.pickup.pickup_proposed;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.databinding.PickupChargesActivityBinding;
import com.tciexp.ba.soap_sync_data.ApplyFuelSurchargeDiscountSync;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;

public class PickupChargesActivity extends AppCompatActivity {
    private static final String TAG = "PickupChargesActivity";
    public static final int REQ_PICKUP_CHARGES = 201;
    public static final String EXTRAS_PICKUP_CHARGES = "pickupCharges";
    private PickupChargesModel model;
    private PickupChargesActivityBinding binding;
    private String pincode,cust_code,charge_wt,tbb_flag,basis,division_code,
            MBG_Flag, TOT_PKGS,Sundry_Flag;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.pickup_charges_activity);
        model = new PickupChargesModel();

        binding.setModel(model);
        binding.btnPickupChargeOk.setOnClickListener(v -> onChargesOkClick());

        setExtras();

        binding.tvApplyDiscount.setOnClickListener(view -> getFuelSurchargeDiscount());

    }

    private void setExtras() {
        Intent intent = getIntent();
        pincode = intent.getStringExtra("pincode");
        cust_code = intent.getStringExtra("cust_code");
        charge_wt = intent.getStringExtra("charge_wt");
        tbb_flag = intent.getStringExtra("tbbFlag");
        basis = intent.getStringExtra("Basis");
        division_code = intent.getStringExtra("Div");
        TOT_PKGS = intent.getStringExtra("totpkt");
        Sundry_Flag = intent.getStringExtra("sundryFlag");
        MBG_Flag = intent.getStringExtra("MBG");
        String frt = intent.getStringExtra(PickupChargesConstants.CHG_FREIGHT);
        String fuelChg = intent.getStringExtra(PickupChargesConstants.CHG_FUEL_CHG);
        String dktChg = intent.getStringExtra(PickupChargesConstants.CHG_DKT_CHG);
        String fovChg = intent.getStringExtra(PickupChargesConstants.CHG_FOV_CHG);
        String handlingChg = intent.getStringExtra(PickupChargesConstants.CHG_HANDLING_CHG);
        String fodChg = intent.getStringExtra(PickupChargesConstants.CHG_FOD_CHG);
        String codChg = intent.getStringExtra(PickupChargesConstants.CHG_COD_CHG);
        String odaChg = intent.getStringExtra(PickupChargesConstants.CHG_ODA_CHG);
        String miscChg = intent.getStringExtra(PickupChargesConstants.CHG_MISC_CHG);
        String taxPct = intent.getStringExtra(PickupChargesConstants.CHG_TAX_PCT);
        String odaDiscount = intent.getStringExtra(PickupChargesConstants.CHG_ODA_DISCOUNT);
        String sdcChg = intent.getStringExtra(PickupChargesConstants.CHG_SDC);
        String ngtChg = intent.getStringExtra(PickupChargesConstants.CHG_NGT);
        String daccChg = intent.getStringExtra(PickupChargesConstants.CHG_DACC);
        boolean isPaidBasis = intent.getBooleanExtra(PickupChargesConstants.CHG_BASIS, false);
        boolean isDaccSelected = intent.getBooleanExtra(PickupChargesConstants.IS_SELECTED_DACC, false);

        if(!Sundry_Flag.toString().equals(null) || !Sundry_Flag.toString().equals("0") ){
            binding.etPcFreight.setText("0");
            binding.etPcFuelSurcharges.setEnabled(false);
            binding.etPcFreight.setEnabled(true);
            binding.ratePerKg.setVisibility(View.VISIBLE);
            binding.linearRate.setVisibility(View.VISIBLE);
        }

        if (MBG_Flag.equals("Y")){
            binding.etPcSdc.setEnabled(false);
            binding.etPcOda.setEnabled(false);
            binding.etPcNgt.setEnabled(false);
            binding.etPcCodServiacable.setEnabled(false);
            binding.etPcFodServicable.setEnabled(false);
        }

        // If Basis is not PAID, then don't show TDS and Received Amt
        if (!isPaidBasis)
            binding.llGrandTotalReceiveAmt.setVisibility(View.GONE);

        // If DACC not selected in Pickup, don't show in charges also
        if (!isDaccSelected)
            binding.llChgDaccChges.setVisibility(View.GONE);

        model.setFreight(frt);
        model.setChargeWt(charge_wt);
        model.setFuelSurcharge(fuelChg);
        model.setDktBasic(dktChg);
        model.setFov(fovChg);
        model.setHandling(handlingChg);
        model.setFodServiceable(fodChg);
        model.setCodServiceable(codChg);
        model.setOdaDiscount(odaDiscount);
        model.setOda(odaChg);
        model.setMisc(miscChg);
        model.setGstPercentage(taxPct);
        model.setSdc(sdcChg);
        model.setNgt(ngtChg);
        model.setDacc(daccChg);

        // Keep Old values for comparing
        model.setOldFuelChg(frt);
        model.setOldFuelChg(fuelChg);
        model.setOldDktBasic(dktChg);
        model.setOldFov(fovChg);
        model.setOldHandling(handlingChg);
        model.setOldFodServicable(fodChg);
        model.setOldCodServicable(codChg);
        model.setOldOdaDiscount(odaDiscount);
        model.setOldOda(odaChg);
        model.setOldMisc(miscChg);
        model.setOldSdc(sdcChg);
        model.setOldNgt(ngtChg);
        model.setOldDacc(daccChg);
    }

    private void onChargesOkClick() {
        double fuelSurcharge = model.getFuelSurcharge().isEmpty() || !model.getFuelSurcharge().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getFuelSurcharge());
        double dktBasic = model.getDktBasic().isEmpty() || !model.getDktBasic().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getDktBasic());
        double fov = model.getFov().isEmpty() || !model.getFov().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getFov());
        double handling = model.getHandling().isEmpty() || !model.getHandling().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getHandling());
        double fod = model.getFodServiceable().isEmpty() || !model.getFodServiceable().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getFodServiceable());
        double cod = model.getCodServiceable().isEmpty() || !model.getCodServiceable().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getCodServiceable());
        double oda = model.getOda().isEmpty() || !model.getOda().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getOda());
        double misc = model.getMisc().isEmpty() || !model.getMisc().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getMisc());
        double tds = model.getTdsAmount().isEmpty() || !model.getTdsAmount().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getTdsAmount());
        double ngt = model.getNgt().isEmpty() || !model.getNgt().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getNgt());
        double sdc = model.getSdc().isEmpty() || !model.getSdc().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getSdc());
        double dacc = model.getDacc().isEmpty() || !model.getDacc().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getDacc());

        // OLD values, BEFORE user edited webservice's values
        double fuelSurchargeOld = model.getOldFuelChg().isEmpty() || !model.getOldFuelChg().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getOldFuelChg());
        double dktBasicOld = model.getOldDktBasic().isEmpty() || !model.getOldDktBasic().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getOldDktBasic());
        double fovOld = model.getOldFov().isEmpty() || !model.getOldFov().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getOldFov());
        double handlingOld = model.getOldHandling().isEmpty() || !model.getOldHandling().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getOldHandling());
        double fodOld = model.getOldFodServicable().isEmpty() || !model.getOldFodServicable().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getOldFodServicable());
        double codOld = model.getOldCodServicable().isEmpty() || !model.getOldCodServicable().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getOldCodServicable());
        double odaOld = model.getOldOda().isEmpty() || !model.getOldOda().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getOldOda());
        double miscOld = model.getOldMisc().isEmpty() || !model.getOldMisc().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getOldMisc());
        double maxTds = model.getMaxTds().isEmpty() || !model.getMaxTds().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getMaxTds());
        double ngtOld = model.getOldNgt().isEmpty() || !model.getOldNgt().matches("^\\d*\\.?\\d+$") ? 0 : Double.valueOf(model.getOldNgt());

        double sdcOld = model.getOldSdc().isEmpty() || model.getOldSdc().equals(".") ? 0 : Double.valueOf(model.getOldSdc());
        double daccOld = model.getOldDacc().isEmpty() || model.getOldDacc().equals(".") ? 0 : Double.valueOf(model.getOldDacc());

        double[] newValues = {fuelSurcharge, dktBasic, fov, handling, fod, cod, oda, misc, ngt, sdc,
                dacc};
        double[] oldValues = {fuelSurchargeOld, dktBasicOld, fovOld, handlingOld, fodOld, codOld,
                odaOld, miscOld, ngtOld, sdcOld, daccOld};

        /*String[] fieldName = {"FUEL SURCHARGE", "DKT CHG", "FOV CHG", "HANDLING CHG", "FOD CHG",
                "COD CHG", "ODA CHG", "MISC CHG", "NGT CHG", "SDC CHG", "DACC CHG"};*/

        /*String[] fieldName = {"ODA CHG"};

        for (int i = 0; i < newValues.length; i++) {
            //Log.d(TAG, "onChargesOkClick: ========> " + "new: " + newValues[i] + ", old: " + oldValues[i]);
            if (newValues[i] < oldValues[i]) {
                Toast.makeText(this, fieldName[i] + " cannot be less than " + oldValues[i], Toast.LENGTH_SHORT).show();
                return;
            }
        }*/

        if (tds > maxTds) {
            Toast.makeText(this, "TDS cannot be greater than " + (int) maxTds, Toast.LENGTH_SHORT).show();
            return;
        }

        //freight,dwbChg,fov,handling,fodChg,codChg,oda,ngtChg,sdcChg,misc,fuelSurface
        String freight = binding.etPcFreight.getText().toString();
        String dwbChg = binding.etPcDktBasic.getText().toString();
        String fovchg = binding.etPcFov.getText().toString();
        String handlingchg = binding.etPcHandling.getText().toString();
        String fodChg = binding.etPcFodServicable.getText().toString();
        String codChg = binding.etPcCodServiacable.getText().toString();
        String odachg = binding.etPcOda.getText().toString();
        String ngtChg = binding.etPcNgt.getText().toString();
        String sdcChg = binding.etPcSdc.getText().toString();
        String miscChg = binding.etPcMisc.getText().toString();
        String fuelSurface = binding.etPcFuelSurcharge.getText().toString();
        String subtotal = binding.txtPickupChargeSubtotal.getText().toString();
        Log.d(TAG, "checkCharge: " + freight + "oda " + odachg);

        if (tbb_flag.equals("Y")){
            String[] fieldNames = {"FUEL SURCHARGE", "DKT CHG", "FOV CHG", "HANDLING CHG", "FOD CHG",
                    "COD CHG", "ODA CHG", "MISC CHG", "NGT CHG", "SDC CHG", "DACC CHG"};

            for (int i = 0; i < newValues.length; i++) {
                //Log.d(TAG, "onChargesOkClick: ========> " + "new: " + newValues[i] + ", old: " + oldValues[i]);
                if (newValues[i] < oldValues[i]) {
                    Toast.makeText(this, fieldNames[i] + " cannot be less than " + oldValues[i], Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            Intent resultIntent = new Intent();
            resultIntent.putExtra(EXTRAS_PICKUP_CHARGES, model);
            setResult(RESULT_OK, resultIntent);
            finish();

        }else if (!Sundry_Flag.toString().equals(null) || !Sundry_Flag.toString().equals("0")){

            String[] fieldNames = {"ODA CHG"};
            double[] oldValue = {odaOld};
            double[] newValue = {oda};

            for (int i = 0; i < newValue.length; i++) {
                Log.d(TAG, "onChargesOkClick: ========> " + "new: " + newValue[i] + ", old: " + oldValue[i]);
                if (newValue[i] < oldValue[i]) {
                    Toast.makeText(this, fieldNames[i] + " cannot be less than " + oldValue[i], Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            new CheckAllCharges(PickupChargesActivity.this,freight,dwbChg,fovchg,handlingchg,fodChg,codChg,odachg,
                    ngtChg,sdcChg,miscChg,fuelSurface,tbb_flag,cust_code,basis,division_code,charge_wt,TOT_PKGS,Sundry_Flag,subtotal,MBG_Flag).execute();

        }else{
            String[] fieldNames = {"ODA CHG","FUEL SURCHARGE","HANDLING CHG"};
            double[] oldValue = {odaOld,fuelSurchargeOld,handlingOld};
            double[] newValue = {oda,fuelSurcharge,handling};

            for (int i = 0; i < newValue.length; i++) {
                Log.d(TAG, "onChargesOkClick: ========> " + "new: " + newValue[i] + ", old: " + oldValue[i]);
                if (newValue[i] < oldValue[i]) {
                    Toast.makeText(this, fieldNames[i] + " cannot be less than " + oldValue[i], Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            new CheckAllCharges(PickupChargesActivity.this,freight,dwbChg,fovchg,handlingchg,fodChg,codChg,odachg,
                    ngtChg,sdcChg,miscChg,fuelSurface,tbb_flag,cust_code,basis,division_code,charge_wt,TOT_PKGS,Sundry_Flag,subtotal,MBG_Flag).execute();
        }

//        Intent resultIntent = new Intent();
//        resultIntent.putExtra(EXTRAS_PICKUP_CHARGES, model);
//        setResult(RESULT_OK, resultIntent);
//        finish();
    }

    public class CheckAllCharges extends AsyncTask<Void, Void, String>{
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_CHECK_DOCKET_CHARGES;
        public Context context;
        private String status;
        private ProgressDialog pDialog;

        private String freight,dwbChg,fov,handling,fodChg,codChg,oda,ngtChg,sdcChg,misc,fuelSurface,
                tbb_flag,cust_code,basis,division_code,chgwt,TOT_PKGS,Sundry_Sup_Rate,SUB_TOT,MBG_Flag;

        public CheckAllCharges(Context context, String freight, String dwbChg, String fov, String handling, String fodChg, String codChg, String oda,
                               String ngtChg, String sdcChg, String misc, String fuelSurface,
                               String tbb_flag, String cust_code, String basis,
                               String division_code, String chgwt, String TOT_PKGS, String Sundry_Sup_Rate,String SUB_TOT, String MBG_Flag) {
            this.context = context;
            this.freight = freight;
            this.dwbChg = dwbChg;
            this.fov = fov;
            this.handling = handling;
            this.fodChg = fodChg;
            this.codChg = codChg;
            this.oda = oda;
            this.ngtChg = ngtChg;
            this.sdcChg = sdcChg;
            this.misc = misc;
            this.fuelSurface = fuelSurface;
            this.tbb_flag = tbb_flag;
            this.cust_code = cust_code;
            this.basis = basis;
            this.division_code = division_code;
            this.chgwt = chgwt;
            this.TOT_PKGS = TOT_PKGS;
            this.Sundry_Sup_Rate = Sundry_Sup_Rate;
            this.SUB_TOT = SUB_TOT;
            this.MBG_Flag = MBG_Flag;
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
                soapObject.addProperty("imei_no",  Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
                soapObject.addProperty("bkg_branch", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
                soapObject.addProperty("sim_no", Util.getStringPreferences(context, Util.PREFS_SIMID, ""));
                soapObject.addProperty("frt",freight);
                soapObject.addProperty("DKT_CHG",dwbChg);
                soapObject.addProperty("fov",fov);
                soapObject.addProperty("handling",handling);
                soapObject.addProperty("fod",fodChg );
                soapObject.addProperty("cod",codChg);
                soapObject.addProperty("oda",oda);
                soapObject.addProperty("NGT",ngtChg);
                soapObject.addProperty("sdc",sdcChg);
                soapObject.addProperty("misc",misc);
                soapObject.addProperty("fuel",fuelSurface);
                soapObject.addProperty("tbb_flag",tbb_flag);
                soapObject.addProperty("cust_code",cust_code);
                soapObject.addProperty("basis",basis);
                soapObject.addProperty("division_code",division_code);
                soapObject.addProperty("chgwt",chgwt);
                soapObject.addProperty("TOT_PKGS",TOT_PKGS);
                soapObject.addProperty("Sundry_SPL_Rate",Sundry_Sup_Rate);
                soapObject.addProperty("SubTotal",SUB_TOT);
                soapObject.addProperty("MBG",MBG_Flag);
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
        protected void onPostExecute(String response) {
            super.onPostExecute(response);
            pDialog.dismiss();
            try {
                // Parse the JSON response
                JSONObject responseJson = new JSONObject(response);
                String flag = responseJson.optString("FLAG");
                String finalMessage = responseJson.optString("FINAL");

                if ("SUCCESS".equalsIgnoreCase(flag)) {
                    // If the FLAG is SUCCESS, proceed with the intent
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra(EXTRAS_PICKUP_CHARGES, model); // Pass your model or required data
                    setResult(RESULT_OK, resultIntent);
                    finish();
                } else if ("NOTOK".equalsIgnoreCase(flag)) {
                    // If the response is not successful, show the error message in a dialog
                    new AlertDialog.Builder(context)
                            .setTitle("Error")
                            .setMessage(finalMessage)
                            .setPositiveButton("OK", null)
                            .show();
                } else {
                    // Handle unexpected values
                    new AlertDialog.Builder(context)
                            .setTitle("Unexpected Response")
                            .setMessage("An unexpected response was received.")
                            .setPositiveButton("OK", null)
                            .show();
                }
            } catch (JSONException e) {
                e.printStackTrace();
                // Handle JSON parsing errors  8-9 11:30
                new AlertDialog.Builder(context)
                        .setTitle("Error")
                        .setMessage("Failed to parse server response.")
                        .setPositiveButton("OK", null)
                        .show();
            }
        }


      }

    private void getFuelSurchargeDiscount(){

        new ApplyFuelSurchargeDiscountSync(PickupChargesActivity.this, cust_code,charge_wt,pincode,model.getFreight(), new StringResponseAsync() {
            @Override
            public void onApiResult(String value) {
                //Log.d("value=>",value);  REJECTED    APPROVED -MSR DFSC-45%-MSR DFSC AMT-450  -DISCOUNT-15%-  CHARGABLE DFSC AMT-382.5-DISCOUNT DFSC AMT-67.5

                try{
                    if(!value.equals("0")){
                        String result[] = value.split("-");
                        new AlertDialog.Builder(PickupChargesActivity.this)
                                .setTitle(result[0])
                                .setMessage(result[1]+"-"+result[2]+", "+result[3]+"-"+result[4]+"\n\n"+result[5]+"-"+result[6]+", "+result[9]+"-"+result[10]+"\n\n"+result[7]+"-"+result[8])
                                .setCancelable(true)
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialogInterface, int i) {
                                        dialogInterface.dismiss();
                                        if(result[0].equalsIgnoreCase("APPROVED")){
                                            model.setFuelSurcharge(result[8]);
                                            model.setOldFuelChg(result[8]);
                                        }
                                    }
                                }).show();

                        if(result[0].equalsIgnoreCase("PENDING")){
                            binding.tvApplyDiscount.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F0E68C")));
                        }else if(result[0].equalsIgnoreCase("REJECTED")){
                            binding.tvApplyDiscount.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));
                        }else {
                            binding.tvApplyDiscount.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#008000")));
                        }
                    }else {
                        Util.customToastView(PickupChargesActivity.this,"Discount Not Applicable!");
                    }
                }catch (Exception e){
                    Toast.makeText(PickupChargesActivity.this, "Please try again server not responding!", Toast.LENGTH_SHORT).show();
                }
            }
        }).execute();
    }

}
