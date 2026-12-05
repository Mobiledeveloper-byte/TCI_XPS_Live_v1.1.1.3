package com.tciexp.ba.soap_sync_data;

import android.content.Context;
import android.os.AsyncTask;
import android.text.PrecomputedText;
import android.util.Log;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.StringArrayResponseAsync;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.util.HashMap;

public class GetRemainingStickerCountAsync extends AsyncTask<Void, String[], String[]> {
    final String NAMESPACE = "http://tempuri.org/";
    final String METHOD = MethodsConstants.METHOD_GetRemainingStickerCount;
    private Context context;
    private StringArrayResponseAsync responseAsync;
    String[] values=null;
    public GetRemainingStickerCountAsync(Context context, StringArrayResponseAsync responseAsync){
        this.context = context;
        this.responseAsync = responseAsync;
    }


    @Override
    protected String[] doInBackground(Void... voids) {

        try{
            SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            SoapObject request = new SoapObject(NAMESPACE, METHOD);
            PropertyInfo pi = new PropertyInfo();
            pi.setName("ba_code");
            pi.setValue(Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE_PICKUP, ""));
            pi.setType(String.class);
            request.addProperty(pi);

            pi = new PropertyInfo();
            pi.setName("branch_code");
            pi.setValue(Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));
            pi.setType(String.class);
            request.addProperty(pi);

            envelop.dotNet = true;
            envelop.setOutputSoapObject(request);
            HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
            try {
                httpTransport.call(NAMESPACE + METHOD, envelop);

                SoapObject result = (SoapObject) envelop.bodyIn;
                SoapObject array = (SoapObject) result.getProperty(0);

                for (int i = 0; i < array.getPropertyCount(); i++) {
                    values = array.getProperty(i).toString().split("\\|");

                }
            } catch (XmlPullParserException e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return values;
        //return new String[0];
    }

    @Override
    protected void onPostExecute(String[] strings) {
        super.onPostExecute(strings);
        responseAsync.onApiResult(strings);
    }
}
