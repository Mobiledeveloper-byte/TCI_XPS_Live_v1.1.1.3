package com.tciexp.ba.user.ba.pickup.model;

import com.tciexp.ba.util.Util;

import java.io.Serializable;

/**
 * Created by IT_NAVDEEP on 6/26/2018.
 */

public class PrintSoftStickersListModel implements Serializable {
    private String stickerNo = "", docketNo = "", printFlag = "", printDate = "", audDate = "", dateOnly = "", timeOnly = "",
                fromBrn = "", toBrn = "", custNme = "", cnor = "";
    private int stickerCountNo;

    public PrintSoftStickersListModel(String stickerNo, String docketNo, String printFlag, String printDate,
                                      String audDate, String fromBrn, String toBrn, String custName,
                                      String cnor, int stickerCountNo) {
        this.stickerNo = stickerNo;
        this.docketNo = docketNo;
        this.printFlag = printFlag;
        this.printDate = printDate;
        this.audDate = audDate;
        this.fromBrn = fromBrn;
        this.toBrn = toBrn;
        this.custNme = custName;
        this.cnor = cnor;
        this.stickerCountNo = stickerCountNo;

        setDateOnly(audDate);
        setTimeOnly(audDate);
    }

    public int getStickerCountNo() {
        return stickerCountNo;
    }

    public void setStickerCountNo(int stickerCountNo) {
        this.stickerCountNo = stickerCountNo;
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

    public String getCustNme() {
        return custNme;
    }

    public void setCustNme(String custNme) {
        this.custNme = custNme;
    }

    public String getCnor() {
        return cnor;
    }

    public void setCnor(String cnor) {
        this.cnor = cnor;
    }

    public String getStickerNo() {
        return stickerNo;
    }

    public String getDateOnly() {
        return dateOnly;
    }

    public void setDateOnly(String audDated) {
        this.dateOnly = Util.getSQLformattedDateOnly(audDated);
    }

    public String getTimeOnly() {
        return "(" + timeOnly +")";
    }

    public void setTimeOnly(String audDated) {
        this.timeOnly = Util.getSQLformattedTimeOnly(audDated);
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

    public String getPrintDate() {
        return printDate;
    }

    public void setPrintDate(String printDate) {
        this.printDate = printDate;
    }

    public String getAudDate() {
        return audDate;
    }

    public void setAudDate(String audDate) {
        this.audDate = audDate;
    }
}
