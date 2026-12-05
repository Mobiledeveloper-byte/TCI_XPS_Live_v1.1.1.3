package com.tciexp.ba.user.ba.sticker_scanning.model;

import java.io.Serializable;

/**
 * Created by IT_NAVDEEP on 9/26/2018.
 */

public class StickerLocalReportModel implements Serializable {
    private String stickerNo, stickerFlag;

    public StickerLocalReportModel() {}

    public StickerLocalReportModel(String stickerNo, String stickerFlag) {
        this.stickerNo = stickerNo;
        this.stickerFlag = stickerFlag;
    }

    public String getStickerNo() {
        return stickerNo;
    }

    public void setStickerNo(String stickerNo) {
        this.stickerNo = stickerNo;
    }

    public String getStickerFlag() {
        return stickerFlag;
    }

    public void setStickerFlag(String stickerFlag) {
        this.stickerFlag = stickerFlag;
    }
}
