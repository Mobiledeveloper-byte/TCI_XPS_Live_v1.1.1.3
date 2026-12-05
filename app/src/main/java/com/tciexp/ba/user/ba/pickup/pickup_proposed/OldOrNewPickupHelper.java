package com.tciexp.ba.user.ba.pickup.pickup_proposed;

import android.app.Activity;
import android.content.Context;

import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.user.ba.pickup.PickupOldNewAsync;
import com.tciexp.ba.user.ba.sticker_scanning.async.DelegateStringResponse;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;

public class OldOrNewPickupHelper {

    public static void syncOldOrNewPickup(Context context) {
        // OLD = old pickup form, NEW = new pickup form
        String imeiNo = Util.getStringPreferences(context, Util.PREFS_SESSION_OUTSCAN_IMEI_NO, "");
        String simNo = Util.getStringPreferences(context, Util.PREFS_SESSION_OUTSCAN_SIM_NO, "");
        String baBrn = Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        String baCode = Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, "");
        new PickupOldNewAsync((Activity) context, imeiNo, simNo, baBrn, baCode, new DelegateStringResponse() {
            @Override
            public void apiResponse(String response) {
                Util.saveStringPreferences(context, Util.PREFS_PICKUP_TYPE, response);
            }

            @Override
            public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list) { }
        }).execute();
    }
}
