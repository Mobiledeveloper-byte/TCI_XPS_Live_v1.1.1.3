package in.tciexpress.openstreetmapba.soap;

import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;

public class SoapPostCallBack {
    private JSONObject responseObj;

    public JSONObject soapPostCallback(SoapObject request, String soapAction) {
        final String MAIN_REQUEST_URL = "http://124.7.209.84/BA_WebService_Testing_Trial/service.asmx";

        SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
        envelope.dotNet = true;
        envelope.setOutputSoapObject(request);
        HttpTransportSE transport = new HttpTransportSE(MAIN_REQUEST_URL,6000);
        try {
            transport.call(soapAction, envelope);
            SoapPrimitive resultString = (SoapPrimitive) envelope.getResponse();
            try {
                if (resultString == null) {
                    JSONObject errObj = new JSONObject();
                    errObj.put("error", true);
                    responseObj = errObj;
                } else {
                    responseObj = new JSONObject(resultString.toString());
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } catch (IOException | XmlPullParserException e) {
            e.printStackTrace();
        }
        return responseObj;
    }
}
