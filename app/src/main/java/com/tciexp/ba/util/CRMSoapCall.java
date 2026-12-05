package com.tciexp.ba.util;

import android.util.Log;

import org.ksoap2.HeaderProperty;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSession;

import static com.tciexp.ba.user.ba.pickup.PickUp_Summary_Report.trustManagers;


/**
 * Created by tci1 on 3/30/2015.
 */
public class CRMSoapCall {
    ArrayList<String> array;

    public ArrayList<String> SoapCalling(String URL, String Method, String NameSpace, HashMap<String, String> map) {
        array = new ArrayList<>();
        SoapObject request = new SoapObject(NameSpace, Method);
        for (String key : map.keySet()) {
            request.addProperty(key, map.get(key));
        }

        //request.addProperty("Password", Password);

        SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(
                SoapEnvelope.VER11);
        envelope.dotNet = true;

        envelope.setOutputSoapObject(request);
        HttpTransportSE transportSE = new HttpTransportSE(URL);

        try {
            transportSE.call(NameSpace + Method, envelope);
            Object response = (Object) envelope.getResponse();
           // Log.d("Responce from class", response.toString());
            SoapObject result = (SoapObject) envelope.bodyIn;
            SoapObject array = (SoapObject) result.getProperty(0);// this is -->anyType //property 0

            //Log.d("Main Menu", array.toString());
            for (int i = 0; i < array.getPropertyCount(); i++) {
                this.array.add(array.getProperty(i).toString());
                // Log.d("Simpl", simplifiedList.toString());
            }
            return this.array;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        //return "";
    }

    public String SoapCallingSTR(String URL, String Method, String NameSpace, HashMap<String, String> map) {
        SoapObject request = new SoapObject(NameSpace, Method);
        if (map != null) {
            for (String key : map.keySet()) {
                request.addProperty(key, map.get(key));
            }
        }

        //request.addProperty("Password", Password);

        SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
        envelope.dotNet = true;
        envelope.implicitTypes = true;
        envelope.setAddAdornments(false);
        envelope.setOutputSoapObject(request);
        // certificat SSL
        allowAllSSL();
        //HttpTransportSE transportSE = new HttpTransportSE(URL,60000);
        HttpTransportSE transportSE = new HttpTransportSE(URL,100000);
        try {
            List<HeaderProperty> llstHeadersProperty = new ArrayList<>();
            llstHeadersProperty.add(new HeaderProperty("Authorization", "Basic " + org.kobjects.base64.Base64.encode("user:password".getBytes())));
            transportSE.debug = true;

            transportSE.call(NameSpace+Method, envelope,llstHeadersProperty);
            SoapPrimitive response = (SoapPrimitive) envelope.getResponse();
            //SoapObject response = (SoapObject) envelope.getResponse();
            Log.v("RESPONSE ========> ", response.toString());
            Log.wtf("RESPONSE ====w=>", response.toString());
            //System.out.print("RESULT:: ==> "+ response);
            return response.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage();
        }
        //return "";
    }

    public static class _FakeX509TrustManager implements       javax.net.ssl.X509TrustManager {
        private static final X509Certificate[] _AcceptedIssuers = new X509Certificate[] {};

        public void checkClientTrusted(X509Certificate[] arg0, String arg1)
                throws CertificateException {
        }

        public void checkServerTrusted(X509Certificate[] arg0, String arg1)
                throws CertificateException {
        }

        public boolean isClientTrusted(X509Certificate[] chain) {
            return (true);
        }

        public boolean isServerTrusted(X509Certificate[] chain) {
            return (true);
        }

        public X509Certificate[] getAcceptedIssuers() {
            return (_AcceptedIssuers);
        }
    }

    public static void allowAllSSL() {

        javax.net.ssl.HttpsURLConnection
                .setDefaultHostnameVerifier(new HostnameVerifier() {
                    public boolean verify(String hostname, SSLSession session) {
                        return true;
                    }
                });

        javax.net.ssl.SSLContext context = null;

        if (trustManagers == null) {
            trustManagers = new javax.net.ssl.TrustManager[] { new _FakeX509TrustManager() };
        }

        try {
            context = javax.net.ssl.SSLContext.getInstance("TLS");
            context.init(null, trustManagers, new SecureRandom());
        } catch (NoSuchAlgorithmException e) {
            Log.e("allowAllSSL", e.toString());
        } catch (KeyManagementException e) {
            Log.e("allowAllSSL", e.toString());
        }
        javax.net.ssl.HttpsURLConnection.setDefaultSSLSocketFactory(context
                .getSocketFactory());
    }



    public String SoapCallingTimeout20Sec(String URL, String Method, String NameSpace, HashMap<String, String> map) {
        SoapObject request = new SoapObject(NameSpace, Method);
        if (map != null) {
            for (String key : map.keySet()) {
                request.addProperty(key, map.get(key));
            }
        }

        //request.addProperty("Password", Password);

        SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(
                SoapEnvelope.VER11);
        envelope.dotNet = true;

        envelope.setOutputSoapObject(request);
        HttpTransportSE transportSE = new HttpTransportSE(URL, 20000);

        try {
            transportSE.call(NameSpace + Method, envelope);
            SoapPrimitive response = (SoapPrimitive) envelope.getResponse();
            //Log.v("RESPONSE ========> ", response.toString());
            //Log.wtf("RESPONSE ====w=>", response.toString());
            //System.out.print("RESULT:: ==> "+ response);
            return response.toString();
        } catch (Exception e) {
            try {
                transportSE.call(NameSpace + Method, envelope);
                SoapPrimitive response = (SoapPrimitive) envelope.getResponse();
                /*Log.v("RESPONSE ========> ", response.toString());
                Log.wtf("RESPONSE ====w=>", response.toString());
                System.out.print("RESULT:: ==> "+ response);*/
                return response.toString();
            } catch (Exception e1) {
                e1.printStackTrace();
                return e.getMessage();
            }

        }
        //return "";
    }
}
