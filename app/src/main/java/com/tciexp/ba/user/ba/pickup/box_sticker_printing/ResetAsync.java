package com.tciexp.ba.user.ba.pickup.box_sticker_printing;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.AsyncTask;

import com.tciexp.ba.commons.App;
import com.tciexp.ba.util.Util;

import java.lang.ref.WeakReference;

public class ResetAsync extends AsyncTask<Void, Void, Void> {

    private ProgressDialog pd;
    private WeakReference<Activity> ref;
    private App appCtx;

    public ResetAsync(App appCtx, Activity activity) {
        this.ref = new WeakReference<>(activity);
        this.appCtx = appCtx;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();

        pd = Util.showProgressDialog(appCtx);
        ref.get().finish();
    }

    @Override
    protected Void doInBackground(Void... voids) {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    protected void onPostExecute(Void aVoid) {
        super.onPostExecute(aVoid);

        Util.dismissProgressDialog(pd);

        Intent intent = new Intent(ref.get(), StickerPrintFromBoxActivity.class);
        appCtx.startActivity(intent);
    }
}
