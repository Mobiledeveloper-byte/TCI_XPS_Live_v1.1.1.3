package in.tciexpress.openstreetmapba.network;

import android.content.Context;
import android.os.AsyncTask;

import org.json.JSONObject;

import in.tciexpress.openstreetmapba.soap.SoapWebmethod;

/**
 * Created by IT_NAVDEEP on 1/4/2018.
 */

public class BaLocationsAsync extends AsyncTask<Void, Void, JSONObject> {
    private AsyncResponseJsonObject delegate;
    private String baBrn, baCode, date, mapOption;

    public BaLocationsAsync(String baBrn, String baCode, String date, String mapOption) {
        this.baBrn = baBrn;
        this.baCode = baCode;
        this.date = date;
        this.mapOption = mapOption;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
    }

    @Override
    protected JSONObject doInBackground(Void... voids) {
        return SoapWebmethod.baLocations(baBrn, baCode, date, mapOption);
    }

    @Override
    protected void onPostExecute(JSONObject res) {
        delegate.onProcessFinished(res);
    }
}
