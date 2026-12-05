package com.tciexp.ba.user.ba.pickup.pickup_proposed.async;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.util.Log;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.tcixps.delevery.UserRegistration_Page;
import com.tciexp.ba.util.StringArrayResponseAsync;
import com.tciexp.ba.util.Util;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.SoapFault;
import org.ksoap2.serialization.MarshalBase64;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.Arrays;

public class AsyncTaskPickupStickerDKT_Submit extends AsyncTask<String, String, String> {
    private static final String TAG = "AsyncPickupDKT_Submit";
    private ProgressDialog progressDialog;
    final String METHOD = MethodsConstants.METHOD_Docket_Entry_Submit_CFT_With_Vehicle;
    private WeakReference<Activity> ref;
    private String[] response = null;
    public String url,nameSpace,pickupType,pickupVehicleNo,pickupVehicleNoType,dwbRefNo;
    private StringArrayResponseAsync delegate;
    private byte[] custSignArray;
    private byte[] cnor_id_photo,cnor_photo,cnor_veh_photo,open_pkg_photo,gfn_photo = null;
    private String branch_code,cust_code,pincode,dlybrn,basis,tot_pk,actwt,chgwt,totfrt,codyn,codamt,permit,attachment,aud_user,bacode,division_code,goods_code,
    from_ser,totalsticker,cnee_mobile,inv,inv_value,cnor_mob,imei_no,latitude,longitude,String,address,loc_date,mobile_ba,frt,tbb_flag,soft_sticker,cnee_name,
            inv_date,cust_type,dwb_no,DIV_CODE,FUEL_CHG,DKT_CHG,FOV_CHG,HAND_CHG,FOD_CHG,COD_CHG,ODA_CHG,MISC_CHG,TDS_CHG,SDC_CHG,NGT_CHG, Freight, SubTotalFSC, SubTot, Gst, GrandTotal, frtPayMode,codDdCheque,
    gateway,supplierName,image,DACC_FLAG,DACC_CHG,packtype,cnee_gstin,cnee_address,brn_exp,cnor_otp,gdn_dly,cnor_id,chq_date,chq_bank,chq_no,mode,Upi_ref,e_way,e_wayDate,
            goods_desc,others_desc,cnor_id_no,cnor_vehicle_no,gfn_no,page_path,dim;
    private boolean isPaidOrFod;
    private String pageNameRendom = "PickupInt_"+new UserRegistration_Page().getAlphaNumeric(4);


    public AsyncTaskPickupStickerDKT_Submit(Activity activity, String branch_code, String cust_code, String pincode, String dlybrn, String basis, String tot_pk, String actwt, String chgwt, String totfrt, String codyn, String codamt,
                                            String permit, String attachment, String aud_user, String bacode, String division_code, String goods_code, String from_ser, String totalsticker,
                                            String cnee_mobile, String inv, String inv_value, String cnor_mob, String imei_no, double latitude, double longitude, String address,
                                            String loc_date, String mobile_ba, String frt, String tbb_flag, String soft_sticker, String cnee_name, String inv_date, String cust_type,
                                            String dwb_no, String DIV_CODE, String FUEL_CHG, String DKT_CHG, String FOV_CHG, String HAND_CHG, String FOD_CHG, String COD_CHG, String ODA_CHG,
                                            String MISC_CHG, String TDS_CHG, String SDC_CHG, String NGT_CHG, String FREIGHT,String SUB_FSC,String SUB_TOT,String GST, String grandTot, String frtPayMode, String codDdCheque, String gateway, String supplierName, byte[] image,
                                            String DACC_FLAG, String DACC_CHG, String packtype, String cnee_gstin, String cnee_address, String brn_exp, String cnor_otp, String gdn_dly, String cnor_id,String chq_date,String chq_bank,String chq_no,String Mode,String UPI_ref,String edt_eway, String DateEway,
                                            String goods_desc, String others_desc,
                                            String cnor_id_no, byte[] cnor_id_photo, byte[] cnor_photo, String cnor_vehicle_no, byte[] cnor_veh_photo, byte[] open_pkg_photo, String gfn_no, byte[] gfn_photo,
                                            String page_path, String dim,String pickupVehicleNo,String pickupVehicleNoType, String dwbRefNo, StringArrayResponseAsync delegate){

        ref = new WeakReference<Activity>(activity);
        this.branch_code = branch_code;
        this.cust_code = cust_code;
        this.pincode = pincode;
        this.dlybrn = dlybrn;
        this.basis = basis;
        this.tot_pk = tot_pk;
        this.actwt = actwt;
        this.chgwt = chgwt;
        this.totfrt = totfrt;
        this.codyn = codyn;
        this.codamt = codamt;
        this.permit = permit;
        this.attachment = attachment;
        this.aud_user = aud_user;
        this.bacode = bacode;
        this.division_code = division_code;
        this.goods_code = goods_code;
        this.from_ser = from_ser;
        this.totalsticker = totalsticker;
        this.cnee_mobile = cnee_mobile;
        this.inv = inv;
        this.inv_value = inv_value;
        this.cnor_mob = cnor_mob;
        this.imei_no = imei_no;
        this.latitude = String.valueOf(latitude);
        this.longitude = String.valueOf(longitude);
        this.address = address;
        this.loc_date = loc_date;
        this.mobile_ba = mobile_ba;
        this.frt = frt;
        this.tbb_flag = tbb_flag;
        this.soft_sticker = soft_sticker;
        this.cnee_name = cnee_name;
        this.inv_date = inv_date;
        this.cust_type = cust_type;
        this.dwb_no = dwb_no;
        this.DIV_CODE = DIV_CODE;
        this.FUEL_CHG = FUEL_CHG;
        this.DKT_CHG = DKT_CHG;
        this.FOV_CHG = FOV_CHG;
        this.HAND_CHG = HAND_CHG;
        this.FOD_CHG = FOD_CHG;
        this.COD_CHG = COD_CHG;
        this.ODA_CHG = ODA_CHG;
        this.MISC_CHG = MISC_CHG;
        this.TDS_CHG = TDS_CHG;
        this.SDC_CHG = SDC_CHG;
        this.NGT_CHG = NGT_CHG;
        this.Freight = FREIGHT;
        this.SubTotalFSC = SUB_FSC;
        this.SubTot = SUB_TOT;
        this.Gst = GST;
        this.GrandTotal = grandTot;
        this.frtPayMode = frtPayMode;
        this.codDdCheque = codDdCheque;
        this.gateway = gateway;
        this.supplierName = supplierName;
        this.custSignArray = image;
        this.DACC_FLAG = DACC_FLAG;
        this.DACC_CHG = DACC_CHG;
        this.packtype = packtype;
        this.cnee_gstin = cnee_gstin;
        this.cnee_address = cnee_address;
        this.brn_exp = brn_exp;
        this.cnor_otp = cnor_otp;
        this.gdn_dly = gdn_dly;
        this.cnor_id = cnor_id;
        this.chq_date = chq_date;
        this.chq_bank = chq_bank;
        this.chq_no = chq_no;
        this.mode = Mode;
        this.Upi_ref = UPI_ref;
        this.e_way = edt_eway;
        this.e_wayDate = DateEway;
        this.goods_desc = goods_desc;
        this.others_desc = others_desc;
        this.cnor_id_no = cnor_id_no;
        this.cnor_id_photo = cnor_id_photo;
        this.cnor_photo = cnor_photo;
        this.cnor_vehicle_no = cnor_vehicle_no;
        this.cnor_veh_photo = cnor_veh_photo;
        this.open_pkg_photo = open_pkg_photo;
        this.gfn_no = gfn_no;
        this.gfn_photo = gfn_photo;
        this.page_path = pageNameRendom;
        this.dim = dim;
        this.pickupVehicleNo = pickupVehicleNo;
        this.pickupVehicleNoType = pickupVehicleNoType;
        this.dwbRefNo = dwbRefNo;
        this.delegate = delegate;
        // FOR old and new pickup
        pickupType = Util.getStringPreferences(ref.get(), Util.PREFS_PICKUP_TYPE, "");

    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        url = Util.TestURL(ref.get());
        nameSpace = Util.NameSpace();
        progressDialog = new ProgressDialog(ref.get());
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Please wait....");
        progressDialog.show();
    }
    @Override
    protected String doInBackground(String... Strings) {
        SoapSerializationEnvelope envelop = null;
        envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
        SoapObject request = new SoapObject(nameSpace, METHOD);
        new MarshalBase64().register(envelop);
        PropertyInfo pi;

        pi = new PropertyInfo();
        pi.setName("inv");
        pi.setValue(inv);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("image");
        pi.setValue("");
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("page_path");
        pi.setValue(page_path);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("DIV_CODE");
        pi.setValue(DIV_CODE);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("FUEL_CHG");
        pi.setValue(FUEL_CHG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("DKT_CHG");
        pi.setValue(DKT_CHG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("FOV_CHG");
        pi.setValue(FOV_CHG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("HAND_CHG");
        pi.setValue(HAND_CHG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("FOD_CHG");
        pi.setValue(FOD_CHG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("COD_CHG");
        pi.setValue(COD_CHG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("ODA_CHG");
        pi.setValue(ODA_CHG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("MISC_CHG");
        pi.setValue(MISC_CHG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("TDS_CHG");
        pi.setValue(TDS_CHG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("SDC_CHG");
        pi.setValue(SDC_CHG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("NGT_CHG");
        pi.setValue(NGT_CHG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("Freight_CHG");
        pi.setValue(Freight);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("SubTotal_WO_Fuel");
        pi.setValue(SubTotalFSC);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("SubTotal_With_Fuel");
        pi.setValue(SubTot);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("GST_CHG");
        pi.setValue(Gst);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("Grand_Total_User");
        pi.setValue(GrandTotal);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("supplierName");
        pi.setValue(supplierName);
        pi.setType(String.class);
        request.addProperty(pi);

        if (pickupType.equals("NEW")) {
            pi = new PropertyInfo();
            pi.setName("dwb_no");
            pi.setValue(dwb_no);
            pi.setType(String.class);
            request.addProperty(pi);

            pi = new PropertyInfo();
            pi.setName("cust_type");
            pi.setValue(cust_type);
            pi.setType(String.class);
            request.addProperty(pi);
        }

        pi = new PropertyInfo();
        pi.setName("packtype");
        pi.setValue(packtype);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cnor_mob");
        pi.setValue(cnor_mob);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("inv_value");
        pi.setValue(inv_value);
        pi.setType(String.class);
        request.addProperty(pi);


        pi = new PropertyInfo();
        pi.setName("branch_code");
        pi.setValue(branch_code);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cust_code");
        pi.setValue(cust_code);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("pincode");
        pi.setValue(pincode);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cnee_mobile");
        pi.setValue(cnee_mobile);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("dlybrn");
        pi.setValue(dlybrn);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("basis");
        pi.setValue(basis);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("tot_pk");
        pi.setValue(tot_pk);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("actwt");
        pi.setValue(actwt);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("chgwt");
        pi.setValue(chgwt);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("frt");
        pi.setValue(frt);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("totfrt");
        pi.setValue(totfrt);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("codyn");
        pi.setValue(codyn);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("frtPayMode");
        pi.setValue(frtPayMode);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("codDdCheque");
        pi.setValue(codDdCheque);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("codamt");
        pi.setValue(codamt);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("permit");
        pi.setValue(permit);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("attachment");
        pi.setValue(attachment);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("from_ser");
        pi.setValue(from_ser);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("aud_user");
        pi.setValue(aud_user);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("bacode");
        pi.setValue(bacode);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("division_code");
        pi.setValue(division_code);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("goods_code");
        pi.setValue(goods_code);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("soft_sticker");
        pi.setValue(soft_sticker);
        pi.setType(String.class);
        request.addProperty(pi);

        try {
            pi = new PropertyInfo();
            pi.setName("totalsticker");
            pi.setValue(totalsticker);
            pi.setType(String.class);
        } catch (Exception e) {
            pi = new PropertyInfo();
            pi.setName("totalsticker");
            pi.setValue("");
            pi.setType(String.class);
        }
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("latitude");
        pi.setValue(latitude);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("longitude");
        pi.setValue(longitude);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("location");
        pi.setValue(address);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("imei_no");
        pi.setValue(imei_no);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("loc_date");
        pi.setValue(loc_date);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("mobile_ba");
        pi.setValue(mobile_ba);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("tbb_flag");
        pi.setValue(tbb_flag);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cnee_name");
        pi.setValue(cnee_name);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("inv_date");
        pi.setValue(inv_date);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("gateway");
        pi.setValue(gateway);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("DACC_FLAG");
        pi.setValue(DACC_FLAG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("DACC_CHG");
        pi.setValue(DACC_CHG);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cnee_gstin");
        pi.setValue(cnee_gstin);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cnee_address");
        pi.setValue(cnee_address);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("brn_exp");
        pi.setValue(brn_exp);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cnor_otp");
        pi.setValue(cnor_otp);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("gdn_dly");
        pi.setValue(gdn_dly);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cnor_id");
        pi.setValue(cnor_id);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cqdt");
        pi.setValue(chq_date);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("UPIRefNO");
        pi.setValue(chq_bank);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cqnm");
        pi.setValue(chq_no);
        pi.setType(String.class);
        request.addProperty(pi);


        pi = new PropertyInfo();
        pi.setName("UPIRefNO");
        pi.setValue(Upi_ref);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("EWB_No");
        pi.setValue(e_way);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("EWB_DT");
        pi.setValue(e_wayDate);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("goods_desc");
        pi.setValue(goods_desc);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("others_desc");
        pi.setValue(others_desc);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cnor_id_no");
        pi.setValue(cnor_id_no);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cnor_id_photo");
        pi.setValue(cnor_id_photo);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cnor_photo");
        pi.setValue(cnor_photo);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("cnor_vehicle_no");
        pi.setValue(cnor_vehicle_no);
        pi.setType(String.class);
        request.addProperty(pi);
//MODESOF_OS_TPT1
        pi = new PropertyInfo();
        pi.setName("cnor_veh_photo");
        pi.setValue(cnor_veh_photo);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("modes_of_tpt1");
        pi.setValue(mode);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("open_pkg_photo");
        pi.setValue(open_pkg_photo);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("gfn_no");
        pi.setValue(gfn_no);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("gfn_photo");
        pi.setValue(gfn_photo);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("dim");
        pi.setValue(dim);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("Vehicle_Type");
        pi.setValue(pickupVehicleNoType);
        pi.setType(String.class);
        request.addProperty(pi);

        pi = new PropertyInfo();
        pi.setName("Vehicle_No");
        pi.setValue(pickupVehicleNo);
        pi.setType(String.class);
        request.addProperty(pi);

        // Pickup Reference No selected by the user; empty when none was selected
        pi = new PropertyInfo();
        pi.setName("DWB_REF_no");
        pi.setValue(dwbRefNo == null ? "" : dwbRefNo);
        pi.setType(String.class);
        request.addProperty(pi);

        Log.d("pickup request===> ", request.toString());
        envelop.dotNet = true;
        envelop.setOutputSoapObject(request);

        HttpTransportSE httpTransport = new HttpTransportSE(url);

        try {
            httpTransport.call(nameSpace + METHOD, envelop);
            Object responseObj = envelop.bodyIn;

            if (responseObj instanceof SoapFault) {
                SoapFault fault = (SoapFault) responseObj;
                Log.e("SOAP Fault", fault.faultstring);
                response = new String[]{"ERROR", fault.faultstring};
            } else if (responseObj instanceof SoapObject) {
                SoapObject resultSoap = (SoapObject) responseObj;
                String rawResponse = resultSoap.getProperty(0).toString();
                Log.d("SOAP Raw Response ===>", rawResponse);

                String[] parts = rawResponse.split("\\|");
                response = (parts.length == 1) ? new String[]{parts[0], ""} : parts;
            }

        } catch (XmlPullParserException | IOException e) {
            e.printStackTrace();
            response = new String[]{"ERROR", e.getMessage()};
        }

        return Arrays.toString(response);
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
//        if (ref.get().isFinishing())
//            return;

        if (progressDialog != null)
            progressDialog.dismiss();

        try {
            if (response.toString() != null) {
                delegate.onApiResult(response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Util.showAlertMessage(ref.get(),"",e.getMessage(),0);
        }
    }
}
