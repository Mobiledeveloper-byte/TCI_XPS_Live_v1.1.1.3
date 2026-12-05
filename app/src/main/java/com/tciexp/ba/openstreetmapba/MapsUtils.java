package com.tciexp.ba.openstreetmapba;

import android.app.ProgressDialog;

/**
 * Created by IT_NAVDEEP on 12/29/2017.
 */

public class MapsUtils {

    public static void showProgressDialog(ProgressDialog pd) {
        if (pd != null) {
            pd.setMessage("Loading.Please wait..");
            pd.setCancelable(false);
            pd.show();
        }
    }

    public static void dismissProgressDialog(ProgressDialog pd) {
        if (pd != null && pd.isShowing()) {
            pd.dismiss();
        }
    }
}
