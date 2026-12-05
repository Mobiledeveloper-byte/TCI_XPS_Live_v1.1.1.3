package com.tciexp.ba.model;

public class FreightData {
    private final String dwbNo;
    private final String cneeName;
    private final String sticker;
    private final String scanned;
    private final String pending;

    public FreightData(String dwbNo, String cneeName, String sticker, String scanned, String pending) {
        this.dwbNo = dwbNo;
        this.cneeName = cneeName;
        this.sticker = sticker;
        this.scanned = scanned;
        this.pending = pending;
    }

    public String getDwbNo() {
        return dwbNo;
    }

    public String getCneeName() {
        return cneeName;
    }

    public String getSticker() {
        return sticker;
    }

    public String getScanned() {
        return scanned;
    }

    public String getPending() {
        return pending;
    }
}
