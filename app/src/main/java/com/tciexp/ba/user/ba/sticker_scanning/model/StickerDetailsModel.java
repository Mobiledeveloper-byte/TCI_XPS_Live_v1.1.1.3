package com.tciexp.ba.user.ba.sticker_scanning.model;

/**
 * Created by IT_NAVDEEP on 9/22/2018.
 */

public class StickerDetailsModel {
    private String id = "", vehicleNo = "", stickerNo = "", scanFlag = "", audDate = "";

    public StickerDetailsModel() {}

    public StickerDetailsModel(String id, String vehicleNo, String stickerNo, String scanFlag, String audDate) {
        this.id = id;
        this.vehicleNo = vehicleNo;
        this.stickerNo = stickerNo;
        this.scanFlag = scanFlag;
        this.audDate = audDate;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getVehicleNo() {
        return vehicleNo;
    }

    public void setVehicleNo(String vehicleNo) {
        this.vehicleNo = vehicleNo;
    }

    public String getStickerNo() {
        return stickerNo;
    }

    public void setStickerNo(String stickerNo) {
        this.stickerNo = stickerNo;
    }

    public String getScanFlag() {
        return scanFlag;
    }

    public void setScanFlag(String scanFlag) {
        this.scanFlag = scanFlag;
    }

    public String getAudDate() {
        return audDate;
    }

    public void setAudDate(String audDate) {
        this.audDate = audDate;
    }
}
