package in.tciexpress.openstreetmapba.network;

import android.os.AsyncTask;

import org.json.JSONObject;

import in.tciexpress.openstreetmapba.soap.SoapWebmethod;

/**
 * Created by IT_NAVDEEP on 1/8/2018.
 */

public class AllBaOfBranchAsync extends AsyncTask<Void, Void, JSONObject> {
    private AsyncResponseJsonObject delegate;
    private String baBrn, baCode, date, mapOption;

    public AllBaOfBranchAsync(String baBrn) {
        this.baBrn = baBrn;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
    }

    @Override
    protected JSONObject doInBackground(Void... voids) {
        return SoapWebmethod.baBranchs(".......staff...");
    }

    @Override
    protected void onPostExecute(JSONObject res) {
        delegate.onProcessFinished(res);
    }
}