package com.tciexp.ba.gps;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.db.GpsSyncOperations;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 6/16/2017.
 */

public class BaLocationAsyncTask extends AsyncTask<Void, Void, String> {
    private static final String TAG = "BaLocationAsyncTask";
    private Context mContext;
    private String mLatitude;
    private String mLongitude;
    private String mAddress;
    private String mImei;
    private String mBaCode;
    private String mId;
    private String mDate;

    public BaLocationAsyncTask(Context context) {
        this.mContext = context;
    }

    public BaLocationAsyncTask(Context context, String id, double lat, double lon, String address, String dbDate) {
        Log.d(TAG, "BaLocationAsyncTask: ");
        
        this.mContext = context;
        this.mId = id;
        this.mLatitude = String.valueOf(lat);
        this.mLongitude = String.valueOf(lon);
        this.mAddress = address;
        this.mDate = dbDate;
        mImei = Util.getStringPreferences(mContext, Util.PREFS_IMEI, "");
        //mImei = "359843051338929";
        mBaCode = Util.getStringPreferences(mContext, Util.PREFS_BA_CODE, "");
    }

    @Override
    protected void onPreExecute() {
        Log.d(TAG, "onPreExecute: ====> Starts!!");
    }

    @Override
    protected String doInBackground(Void... params) {
        String METHOD = MethodsConstants.METHOD_BA_LOCATION;
        String URL = Util.TestURL(mContext);
        String NAMESPACE = Util.NameSpace();
        HashMap<String, String> parameters = new HashMap<>();
        parameters.put("imei_no", mImei);
        parameters.put("latitude", mLatitude);
        parameters.put("longitude", mLongitude);
        parameters.put("location", mAddress);
        parameters.put("loc_date", mDate);
//        parameters.put("loc_date", DateFormat.getDateInstance().format(new Date()));

        CRMSoapCall soapCall = new CRMSoapCall();
        return soapCall.SoapCallingSTR(URL, METHOD, NAMESPACE, parameters);
    }

    @Override
    protected void onPostExecute(String result) {
        if (result != null) {
            try {
                JSONObject resultObj = new JSONObject(result);
                String isSuccess = resultObj.getString("SUCCESS");
                if (isSuccess.equals("TRUE")) {
                    GpsSyncOperations.updateUserLocationSyncedRecord(mContext, mId);
                } else {
                    Log.d(TAG, "onPostExecute: ====> Location not sync with webservice!");
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.d(TAG, "onPostExecute: ======> Successfully Uploaded!"+result);
            //Toast.makeText(mContext, "Location Synced.. "+ result, Toast.LENGTH_SHORT).show();
        }
    }
}