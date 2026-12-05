package com.tciexp.ba.soap_sync_data;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.util.Log;

import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;

public class FindDistanceUsingGoogleApiAsync extends AsyncTask<Void,Void,String> {
    private StringResponseAsync delegate;
    private WeakReference<Activity> ref;
    private ProgressDialog pd;
    private Double origin_lat;
    private Double origin_long;
    private Double destination_lat;
    private Double destination_long;
    private String parsedDistance;
    private String response;
    private String urlType;

    public FindDistanceUsingGoogleApiAsync(Activity activity, Double origin_lat, Double origin_long, Double destination_lat, Double destination_long, StringResponseAsync delegate){
        this.origin_lat = origin_lat;
        this.origin_long = origin_long;
        this.destination_lat = destination_lat;
        this.destination_long = destination_long;
        this.delegate = delegate;
        this.urlType = urlType;
        this.ref = new WeakReference<Activity>(activity);
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        //pd = Util.showProgressDialog(ref.get());
    }

    @Override
    protected String doInBackground(Void... voids) {
        Thread thread=new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    //URL url = new URL("https://maps.googleapis.com/maps/api/directions/json?origin=" + origin_lat + "," + origin_long + "&destination=" + destination_lat + "," + destination_long + "&sensor=false&units=metric&mode=driving&key=AIzaSyBi-ycfT6jdDvW_OVn1hDNs19UkDtZ1KOs");
                    URL url = new URL("https://maps.googleapis.com/maps/api/distancematrix/json?units=metric&origins="+ origin_lat + "," + origin_long +"&destinations="+ destination_lat + "," + destination_long + "&key=AIzaSyBi-ycfT6jdDvW_OVn1hDNs19UkDtZ1KOs");
                    //Log.d("url=>","https://maps.googleapis.com/maps/api/distancematrix/json?units=metric&origins="+ origin_lat + "," + origin_long +"&destinations="+ destination_lat + "," + destination_long + "&key=AIzaSyBi-ycfT6jdDvW_OVn1hDNs19UkDtZ1KOs");
                    final HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    InputStream in = new BufferedInputStream(conn.getInputStream());
                    response = org.apache.commons.io.IOUtils.toString(in, "UTF-8");
                    JSONObject jsonObject = new JSONObject(response);
                    JSONArray array = jsonObject.getJSONArray("rows");
                    JSONObject routes = array.getJSONObject(0);
                    JSONArray elements = routes.getJSONArray("elements");
                    for(int i=0;i<elements.length();i++){
                        JSONObject steps = elements.getJSONObject(i);
                        JSONObject distance = steps.getJSONObject("distance");
                        parsedDistance=distance.getString("text");
                    }
                    /*JSONArray array = jsonObject.getJSONArray("routes");
                    JSONObject routes = array.getJSONObject(0);
                    JSONArray legs = routes.getJSONArray("legs");
                    JSONObject steps = legs.getJSONObject(0);
                    JSONObject distance = steps.getJSONObject("distance");
                    parsedDistance=distance.getString("text");*/

                } catch (ProtocolException e) {
                    e.printStackTrace();
                } catch (MalformedURLException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
        thread.start();
        try {
            thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        return parsedDistance;
    }

    @Override
    protected void onPostExecute(String s) {
        super.onPostExecute(s);
       /// if (ref.get().isFinishing()) return;
       // pd.dismiss();
        delegate.onApiResult(s);
    }
}
