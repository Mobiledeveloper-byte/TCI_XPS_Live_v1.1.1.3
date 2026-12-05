package com.tciexp.ba.user.employee.damrage.model;

import java.io.Serializable;

/**
 * Created by IT_NAVDEEP on 8/22/2017.
 */

public class DamrageListModel implements Serializable {
    private String customerName = "";
    private String region = "";
    private String controlling = "";
    private String branch = "";
    private String actualDamrage = "";
    private String settledDamrage = "";
    private String consigner = "";
    private String consignee = "";
    private String docketNo = "";
    private String bookingBrn = "";
    private String deliveryBrn = "";
    private String basis = "";
    private String settledDmr = "";
    private String settledRemarks = "";

    private String cfoDmr = "";
    private String cfoRemarks = "";
    private String appLevl = "";

    public String getAppLevl() {
        return appLevl;
    }

    public void setAppLevl(String appLevl) {
        this.appLevl = appLevl;
    }

    private String brnDmrAmt = "", brnDmrRemarks = "", cmDmrAmt = "", cmDmrRemarks = "",
            rmDmrAmt = "", rmDmrRemarks = "";

    public String getBrnDmrAmt() {
        return brnDmrAmt;
    }

    public void setBrnDmrAmt(String brnDmrAmt) {
        this.brnDmrAmt = brnDmrAmt;
    }

    public String getBrnDmrRemarks() {
        return brnDmrRemarks;
    }

    public void setBrnDmrRemarks(String brnDmrRemarks) {
        this.brnDmrRemarks = brnDmrRemarks;
    }

    public String getCmDmrAmt() {
        return cmDmrAmt;
    }

    public void setCmDmrAmt(String cmDmrAmt) {
        this.cmDmrAmt = cmDmrAmt;
    }

    public String getCmDmrRemarks() {
        return cmDmrRemarks;
    }

    public void setCmDmrRemarks(String cmDmrRemarks) {
        this.cmDmrRemarks = cmDmrRemarks;
    }

    public String getRmDmrAmt() {
        return rmDmrAmt;
    }

    public void setRmDmrAmt(String rmDmrAmt) {
        this.rmDmrAmt = rmDmrAmt;
    }

    public String getRmDmrRemarks() {
        return rmDmrRemarks;
    }

    public void setRmDmrRemarks(String rmDmrRemarks) {
        this.rmDmrRemarks = rmDmrRemarks;
    }

    public String getDocketDate() {
        return docketDate;
    }

    public void setDocketDate(String docketDate) {
        this.docketDate = docketDate;
    }

    private String docketDate = "";

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getControlling() {
        return controlling;
    }

    public void setControlling(String controlling) {
        this.controlling = controlling;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public String getActualDamrage() {
        return actualDamrage;
    }

    public void setActualDamrage(String actualDamrage) {
        this.actualDamrage = actualDamrage;
    }

//    public String getSettledDamrage() {
//        return settledDamrage;
//    }
//
//    public void setSettledDamrage(String settledDamrage) {
//        this.settledDamrage = settledDamrage;
//    }

    public String getConsigner() {
        return consigner;
    }

    public void setConsigner(String consigner) {
        this.consigner = consigner;
    }

    public String getConsignee() {
        return consignee;
    }

    public void setConsignee(String consignee) {
        this.consignee = consignee;
    }

    public String getDocketNo() {
        return docketNo;
    }

    public void setDocketNo(String docketNo) {
        this.docketNo = docketNo;
    }

    public String getBookingBrn() {
        return bookingBrn;
    }

    public void setBookingBrn(String bookingBrn) {
        this.bookingBrn = bookingBrn;
    }

    public String getDeliveryBrn() {
        return deliveryBrn;
    }

    public void setDeliveryBrn(String deliveryBrn) {
        this.deliveryBrn = deliveryBrn;
    }

    public String getBasis() {
        return basis;
    }

    public void setBasis(String basis) {
        this.basis = basis;
    }

    public String getSettledDmr() {
        return settledDmr;
    }

    /////////////////////////////

    public void setSettledDmr(String settledDmr) {
        this.settledDmr = settledDmr;
    }

    public String getSettledRemarks() {
        return settledRemarks;
    }

    public void setSettledRemarks(String settledRemarks) {
        this.settledRemarks = settledRemarks;
    }

    public String getCfoDmr() {
        return cfoDmr;
    }

    public void setCfoDmr(String cfoDmr) {
        this.cfoDmr = cfoDmr;
    }

    public String getCfoRemarks() {
        return cfoRemarks;
    }

    public void setCfoRemarks(String cfoRemarks) {
        this.cfoRemarks = cfoRemarks;
    }
}
