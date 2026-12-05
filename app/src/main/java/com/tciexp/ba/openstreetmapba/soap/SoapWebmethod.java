package com.tciexp.ba.openstreetmapba.soap;

import android.content.Context;

import org.json.JSONObject;
import org.ksoap2.serialization.SoapObject;

/**
 * Created by IT_NAVDEEP on 1/4/2018.
 */

public class SoapWebmethod {
    private static final String NAMESPACE = "http://tempuri.org/";

    // mapOptionType::  BR = BA Route, LL = Last Loc, DL = Delivery Loc
    public static JSONObject baLocations(Context context, String baBrn, String baCode, String date,
                                         String mapOptionType, String imei_no) {
        SoapObject request = new SoapObject(NAMESPACE, "latLong_ShowMap");
        request.addProperty("brn", baBrn);
        request.addProperty("bacode", baCode);
        request.addProperty("imei_no", imei_no);
        request.addProperty("locdate", date);
        request.addProperty("optionType", mapOptionType);

        SoapPostCallBack soapPost = new SoapPostCallBack();
//        soapPost.soapPostCallback(soapObject, "http://tempuri.org/REGISTER_LOGIN_TOKEN");

        return soapPost.soapPostCallback(context, request, "http://tempuri.org/latLong_ShowMap");
    }


    /**
     * note:: FOR employee app
     */
    public static JSONObject baBranchs(Context context, String staffCode) {
        SoapObject request = new SoapObject(NAMESPACE, ".............METHOD");
        request.addProperty("..........", staffCode);

        SoapPostCallBack post = new SoapPostCallBack();
        return post.soapPostCallback(context, request, "http://tempuri.org/..........methodname.............");
    }
}
