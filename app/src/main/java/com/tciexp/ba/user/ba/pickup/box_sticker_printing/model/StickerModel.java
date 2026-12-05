package com.tciexp.ba.user.ba.pickup.box_sticker_printing.model;

public class StickerModel {
    private String id = "", customerName = "", stickerNo = "", scanFlag = "", audDate = "";

    public StickerModel() {}

    public StickerModel(String id, String customerName, String stickerNo, String scanFlag, String audDate) {
        this.id = id;
        this.customerName = customerName;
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

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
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

