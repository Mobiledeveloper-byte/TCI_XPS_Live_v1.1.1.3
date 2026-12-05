package com.tciexp.ba.user.ba.sticker_scanning.async;

import com.tciexp.ba.user.ba.sticker_scanning.model.StickerLocalReportModel;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 9/26/2018.
 */

public interface DelegateLocalDbResponse {

    public void onDbResponse(ArrayList<StickerLocalReportModel> localReportList);
}
