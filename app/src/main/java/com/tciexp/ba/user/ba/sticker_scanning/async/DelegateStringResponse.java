package com.tciexp.ba.user.ba.sticker_scanning.async;

import com.tciexp.ba.model.NameValueModel;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 9/24/2018.
 */

public interface DelegateStringResponse {
    public void apiResponse(String response);

    public void apiDynamicResponse(ArrayList<ArrayList<NameValueModel>> list);
}
