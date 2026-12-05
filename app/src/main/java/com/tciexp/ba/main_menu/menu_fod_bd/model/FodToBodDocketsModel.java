package com.tciexp.ba.main_menu.menu_fod_bd.model;

import java.io.Serializable;

/**
 * Created by IT_NAVDEEP on 1/11/2018.
 */

public class FodToBodDocketsModel implements Serializable{
    private String dwbNo="", bkgDate = "", dlyBrn = "", cnorName = "",
            cneeName = "", totFrt = "", baComission = "";

    public FodToBodDocketsModel(String dwbNo, String bkgDate, String dlyBrn, String cnorName, String cneeName, String totFrt, String baComission) {
        this.dwbNo = dwbNo;
        this.bkgDate = bkgDate;
        this.dlyBrn = dlyBrn;
        this.cnorName = cnorName;
        this.cneeName = cneeName;
        this.totFrt = totFrt;
        this.baComission = baComission;
    }

    public String getDwbNo() {
        return dwbNo;
    }

    public void setDwbNo(String dwbNo) {
        this.dwbNo = dwbNo;
    }

    public String getBkgDate() {
        return bkgDate;
    }

    public void setBkgDate(String bkgDate) {
        this.bkgDate = bkgDate;
    }

    public String getDlyBrn() {
        return dlyBrn;
    }

    public void setDlyBrn(String dlyBrn) {
        this.dlyBrn = dlyBrn;
    }

    public String getCnorName() {
        return cnorName;
    }

    public void setCnorName(String cnorName) {
        this.cnorName = cnorName;
    }

    public String getCneeName() {
        return cneeName;
    }

    public void setCneeName(String cneeName) {
        this.cneeName = cneeName;
    }

    public String getTotFrt() {
        return totFrt;
    }

    public void setTotFrt(String totFrt) {
        this.totFrt = totFrt;
    }

    public String getBaComission() {
        return baComission;
    }

    public void setBaComission(String baComission) {
        this.baComission = baComission;
    }
}
