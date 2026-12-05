package com.tciexp.ba.openstreetmapba.network;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;

import com.tciexp.ba.openstreetmapba.MapsUtils;
import com.tciexp.ba.openstreetmapba.soap.SoapWebmethod;

import org.json.JSONObject;


/**
 * Created by IT_NAVDEEP on 1/4/2018.
 */

public class BaLocationsAsync extends AsyncTask<Void, Void, JSONObject> {
    private AsyncResponseJsonObject delegate;
    private String baBrn, baCode, date, mapOption, imei_no;
    private ProgressDialog pd;
    private Context context;

    public BaLocationsAsync(Context context, String baBrn, String baCode, String date, String mapOption,
                            String imei_no, ProgressDialog pd, AsyncResponseJsonObject delegate) {
        this.baBrn = baBrn;
        this.baCode = baCode;
        this.date = date;
        this.mapOption = mapOption;
        this.imei_no = imei_no;
        this.pd = pd;
        this.delegate = delegate;
        this.context = context;
    }

    @Override
    protected void onPreExecute() {
        MapsUtils.showProgressDialog(pd);
        super.onPreExecute();
    }

    @Override
    protected JSONObject doInBackground(Void... voids) {
        return SoapWebmethod.baLocations(context, baBrn, baCode, date, mapOption, imei_no);
    }

    @Override
    protected void onPostExecute(JSONObject res) {
        MapsUtils.dismissProgressDialog(pd);
        delegate.onProcessFinished(res);
    }
}
