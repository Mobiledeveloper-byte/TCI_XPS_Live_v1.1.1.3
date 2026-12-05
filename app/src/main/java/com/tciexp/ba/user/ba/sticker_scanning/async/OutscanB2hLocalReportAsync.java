package com.tciexp.ba.user.ba.sticker_scanning.async;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.user.ba.sticker_scanning.model.StickerLocalReportModel;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 9/26/2018.
 */

public class OutscanB2hLocalReportAsync extends AsyncTask<Void, Void, ArrayList<StickerLocalReportModel>> {
    private String TAG = "B2hLocalReportAsync", stickerType;
    private ProgressDialog pd;
    private WeakReference<Activity> ref;
    private DelegateLocalDbResponse delegate;

    public OutscanB2hLocalReportAsync(Activity activity, String stickerType, DelegateLocalDbResponse delegate) {
        this.ref = new WeakReference<>(activity);
        this.stickerType = stickerType;
        this.delegate = delegate;
    }

    @Override
    protected void onPreExecute() {
        pd = new ProgressDialog(ref.get());
        pd.setMessage("Loading..Please wait");
        pd.setCanceledOnTouchOutside(false);
        pd.setCancelable(false);
        pd.show();
    }

    @Override
    protected ArrayList<StickerLocalReportModel> doInBackground(Void... voids) {
        DBHandler_Delivery db = new DBHandler_Delivery(ref.get());
        // Check if stickerType is Customer stickers or Our stickers
        if (stickerType.equals("cust")) {
            return db.getLocalDbCustomerOutscanStickers();
        }
        return db.getLocalDbOutscanStickers();
    }

    @Override
    protected void onPostExecute(ArrayList<StickerLocalReportModel> reportList) {
        if (reportList != null) {
            try {
                if (ref.get().isFinishing()) {
                    return;
                }
                if (pd != null)
                    pd.dismiss();

                //Log.d(TAG, "onPostExecute:======> " + reportList.toString());
                delegate.onDbResponse(reportList);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            String msg = "No data exist";
            Toast.makeText(ref.get(), msg, Toast.LENGTH_SHORT).show();
        }
    }
}
