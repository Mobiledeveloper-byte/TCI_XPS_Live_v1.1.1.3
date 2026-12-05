package com.tciexp.ba.user.ba.pickup.model;

import com.tciexp.ba.util.Util;

import java.io.Serializable;

public class BkgSlipDwbListModel implements Serializable {
    private String stickerNo = "", docketNo = "", printFlag = "", audDate = "",
            dateOnly = "", timeOnly = "", fromBrn = "", toBrn = "", totFrt = "",
            totPackets = "", custName = "", codDdCheque = "", payCashCheque = "";

    public BkgSlipDwbListModel(String stickerNo, String docketNo, String printFlag,
                               String audDate, String fromBrn,
                               String toBrn, String totFrt, String stickerCountNo,
                               String custName, String codDdCheque, String payCashCheque) {
        this.stickerNo = stickerNo;
        this.docketNo = docketNo;
        this.printFlag = printFlag;
        this.audDate = audDate;
        this.fromBrn = fromBrn;
        this.toBrn = toBrn;
        this.totFrt = totFrt;
        this.totPackets = stickerCountNo;
        this.custName = custName;
        this.codDdCheque = codDdCheque;
        this.payCashCheque = payCashCheque;

        setDateOnly(audDate);
        setTimeOnly(audDate);
    }

    public String getStickerNo() {
        return stickerNo;
    }

    public void setStickerNo(String stickerNo) {
        this.stickerNo = stickerNo;
    }

    public String getDocketNo() {
        return docketNo;
    }

    public void setDocketNo(String docketNo) {
        this.docketNo = docketNo;
    }

    public String getPrintFlag() {
        return printFlag;
    }

    public void setPrintFlag(String printFlag) {
        this.printFlag = printFlag;
    }

    public String getAudDate() {
        return audDate;
    }

    public void setAudDate(String audDate) {
        this.audDate = audDate;
    }

    public String getDateOnly() {
        return dateOnly;
    }

    public void setDateOnly(String dateOnly) {
        this.dateOnly = Util.getSQLformattedDateOnly(dateOnly);
    }

    public String getTimeOnly() {
//        return timeOnly;
        return "(" + timeOnly + ")";
    }

    public void setTimeOnly(String audDate) {
        this.timeOnly = Util.getSQLformattedTimeOnly(audDate);
    }

    public String getFromBrn() {
        return fromBrn;
    }

    public void setFromBrn(String fromBrn) {
        this.fromBrn = fromBrn;
    }

    public String getToBrn() {
        return toBrn;
    }

    public void setToBrn(String toBrn) {
        this.toBrn = toBrn;
    }

    public String getTotFrt() {
        return totFrt;
    }

    public void setTotFrt(String totFrt) {
        this.totFrt = totFrt;
    }

    public String getTotPackets() {
        return totPackets;
    }

    public void setTotPackets(String totPackets) {
        this.totPackets = totPackets;
    }

    public String getCustName() {
        return custName;
    }

    public void setCustName(String custName) {
        this.custName = custName;
    }

    public String getCodDdCheque() {
        return codDdCheque;
    }

    public void setCodDdCheque(String codDdCheque) {
        this.codDdCheque = codDdCheque;
    }

    public String getPayCashCheque() {
        return payCashCheque;
    }

    public void setPayCashCheque(String payCashCheque) {
        this.payCashCheque = payCashCheque;
    }
}
