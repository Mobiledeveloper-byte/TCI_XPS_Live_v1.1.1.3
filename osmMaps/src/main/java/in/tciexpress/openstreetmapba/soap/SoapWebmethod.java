package in.tciexpress.openstreetmapba.soap;

import org.json.JSONObject;
import org.ksoap2.serialization.SoapObject;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 1/4/2018.
 */

public class SoapWebmethod {
    private static final String NAMESPACE = "http://tempuri.org/";

    // mapOptionType::  BR = BA Route, LL = Last Loc, DL = Delivery Loc
    public static JSONObject baLocations(String baBrn, String baCode, String date, String mapOptionType) {
        SoapObject request = new SoapObject(NAMESPACE, "..........methodname..............");
        request.addProperty(".............", baBrn);
        request.addProperty("", baCode);
        request.addProperty("", date);
        request.addProperty("", mapOptionType);

        SoapPostCallBack soapPost = new SoapPostCallBack();
//        soapPost.soapPostCallback(soapObject, "http://tempuri.org/REGISTER_LOGIN_TOKEN");

        return soapPost.soapPostCallback(request, "http://tempuri.org/..........methodname.............");
    }


    public static JSONObject baBranchs(String staffCode) {
        SoapObject request = new SoapObject(NAMESPACE, ".............METHOD");
        request.addProperty("..........", staffCode);

        SoapPostCallBack post = new SoapPostCallBack();
        return post.soapPostCallback(request, "http://tempuri.org/..........methodname.............");
    }
}
