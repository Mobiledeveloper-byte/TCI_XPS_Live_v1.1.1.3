package com.tciexp.ba.user.ba.sticker_scanning.model;

import java.io.Serializable;

/**
 * Created by IT_NAVDEEP on 9/25/2018.
 */

public class StickerSubmitModel implements Serializable{
    private String dwbNo, totPackets, totWgt, scanPkt, scanWt, notScan,
            notScanWt, message, status;

    public StickerSubmitModel(String dwbNo, String totPackets, String totWgt, String scanPkt,
                              String scanWt, String notScan, String notScanWt, String message, String status) {
        this.dwbNo = dwbNo;
        this.totPackets = totPackets;
        this.totWgt = totWgt;
        this.scanPkt = scanPkt;
        this.scanWt = scanWt;
        this.notScan = notScan;
        this.notScanWt = notScanWt;
        this.message = message;
        this.status = status;
    }

    public String getDwbNo() {
        return dwbNo;
    }

    public void setDwbNo(String dwbNo) {
        this.dwbNo = dwbNo;
    }

    public String getTotPackets() {
        return totPackets;
    }

    public void setTotPackets(String totPackets) {
        this.totPackets = totPackets;
    }

    public String getTotWgt() {
        return totWgt;
    }

    public void setTotWgt(String totWgt) {
        this.totWgt = totWgt;
    }

    public String getScanPkt() {
        return scanPkt;
    }

    public void setScanPkt(String scanPkt) {
        this.scanPkt = scanPkt;
    }

    public String getScanWt() {
        return scanWt;
    }

    public void setScanWt(String scanWt) {
        this.scanWt = scanWt;
    }

    public String getNotScan() {
        return notScan;
    }

    public void setNotScan(String notScan) {
        this.notScan = notScan;
    }

    public String getNotScanWt() {
        return notScanWt;
    }

    public void setNotScanWt(String notScanWt) {
        this.notScanWt = notScanWt;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
