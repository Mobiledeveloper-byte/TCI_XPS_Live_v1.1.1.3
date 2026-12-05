package com.tciexp.ba.commons;

import android.app.ProgressDialog;
import android.content.Context;

/**
 * Created by IT_NAVDEEP on 8/2/2017.
 */

public class ProgressDisplay {
    public ProgressDialog showProgressDialog(Context context, ProgressDialog pDialog) {
        if (pDialog == null) {
            pDialog = new ProgressDialog(context);
            pDialog.setMessage("Loading. Please wait...");
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
        }
        if (!pDialog.isShowing()) {
            pDialog.setMessage("Loading. Please wait...");
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }
        return pDialog;
    }

    public void dismissProgressDialog(ProgressDialog pDialog) {
        if (pDialog != null && pDialog.isShowing()) {
            pDialog.dismiss();
        }
    }
}
