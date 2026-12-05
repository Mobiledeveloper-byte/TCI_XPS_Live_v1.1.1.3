package com.tciexp.ba.user.ba.pickup.model;

import com.tciexp.ba.util.Util;

import java.io.Serializable;

/**
 * Created by IT_NAVDEEP on 6/30/2018.
 */

public class PrintDocketDetailsListModel implements Serializable {
    private String custCode = "", cnor = "", invoice = "", pickupBrn = "", docketNo = "", pincode = "",
            cneeMob = "", dlyBrn = "", basis = "", totPacket = "", actWt = "", cgdWt = "", frt = "", totFrt = "", codyn = "",
            codAmnt = "", permit = "", attachment = "", audUser = "", baCode = "", divCode = "", goodsCode = "",
            softSticker = "", imeiNo = "", mobileBa = "", tbbFlag = "", custName = "", bkgDate = "",
            dateOnly = "", timeOnly = "";

    public PrintDocketDetailsListModel(String custCode, String cnor, String pickupBrn,
                                       String docketNo, String dlyBrn, String basis,
                                       String totPacket, String frt, String totFrt,
                                       String baCode, String tbbFlag, String custName,
                                       String bkgDate,String div_code,String act_Wt,String chrg_wt) {
        this.custCode = custCode;
        this.cnor = cnor;
        this.pickupBrn = pickupBrn;
        this.docketNo = docketNo;
        this.dlyBrn = dlyBrn;
        this.basis = basis;
        this.totPacket = totPacket;
        this.frt = frt;
        this.totFrt = totFrt;
        this.baCode = baCode;
        this.tbbFlag = tbbFlag;
        this.custName = custName;
        this.bkgDate = bkgDate;
        this.divCode = div_code;
        this.actWt = act_Wt;
        this.cgdWt = chrg_wt;

        setDateOnly(bkgDate);
        setTimeOnly(bkgDate);
    }

    public String getDateOnly() {
        return dateOnly;
    }

    public void setDateOnly(String dateOnly) {
        this.dateOnly = Util.getSQLformattedDateOnly(dateOnly);
    }

    public String getTimeOnly() {
        return timeOnly;
    }

    public void setTimeOnly(String timeOnly) {
        this.timeOnly = Util.getSQLformattedTimeOnly(timeOnly);
    }

    public String getBkgDate() {
        return bkgDate;
    }

    public void setBkgDate(String bkgDate) {
        this.bkgDate = bkgDate;
    }

    public String getCustName() {
        return custName;
    }

    public void setCustName(String custName) {
        this.custName = custName;
    }

    public String getCustCode() {
        return custCode;
    }

    public void setCustCode(String custCode) {
        this.custCode = custCode;
    }

    public String getCnor() {
        return cnor;
    }

    public void setCnor(String cnor) {
        this.cnor = cnor;
    }

    public String getInvoice() {
        return invoice;
    }

    public void setInvoice(String invoice) {
        this.invoice = invoice;
    }

    public String getPickupBrn() {
        return pickupBrn;
    }

    public void setPickupBrn(String pickupBrn) {
        this.pickupBrn = pickupBrn;
    }

    public String getDocketNo() {
        return docketNo;
    }

    public void setDocketNo(String docketNo) {
        this.docketNo = docketNo;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getCneeMob() {
        return cneeMob;
    }

    public void setCneeMob(String cneeMob) {
        this.cneeMob = cneeMob;
    }

    public String getDlyBrn() {
        return dlyBrn;
    }

    public void setDlyBrn(String dlyBrn) {
        this.dlyBrn = dlyBrn;
    }

    public String getBasis() {
        return basis;
    }

    public void setBasis(String basis) {
        this.basis = basis;
    }

    public String getTotPacket() {
        return totPacket;
    }

    public void setTotPacket(String totPacket) {
        this.totPacket = totPacket;
    }

    public String getActWt() {
        return actWt;
    }

    public void setActWt(String actWt) {
        this.actWt = actWt;
    }

    public String getCgdWt() {
        return cgdWt;
    }

    public void setCgdWt(String cgdWt) {
        this.cgdWt = cgdWt;
    }

    public String getFrt() {
        return frt;
    }

    public void setFrt(String frt) {
        this.frt = frt;
    }

    public String getTotFrt() {
        return totFrt;
    }

    public void setTotFrt(String totFrt) {
        this.totFrt = totFrt;
    }

    public String getCodyn() {
        return codyn;
    }

    public void setCodyn(String codyn) {
        this.codyn = codyn;
    }

    public String getCodAmnt() {
        return codAmnt;
    }

    public void setCodAmnt(String codAmnt) {
        this.codAmnt = codAmnt;
    }

    public String getPermit() {
        return permit;
    }

    public void setPermit(String permit) {
        this.permit = permit;
    }

    public String getAttachment() {
        return attachment;
    }

    public void setAttachment(String attachment) {
        this.attachment = attachment;
    }

    public String getAudUser() {
        return audUser;
    }

    public void setAudUser(String audUser) {
        this.audUser = audUser;
    }

    public String getBaCode() {
        return baCode;
    }

    public void setBaCode(String baCode) {
        this.baCode = baCode;
    }

    public String getDivCode() {
        return divCode;
    }

    public void setDivCode(String divCode) {
        this.divCode = divCode;
    }

    public String getGoodsCode() {
        return goodsCode;
    }

    public void setGoodsCode(String goodsCode) {
        this.goodsCode = goodsCode;
    }

    public String getSoftSticker() {
        return softSticker;
    }

    public void setSoftSticker(String softSticker) {
        this.softSticker = softSticker;
    }

    public String getImeiNo() {
        return imeiNo;
    }

    public void setImeiNo(String imeiNo) {
        this.imeiNo = imeiNo;
    }

    public String getMobileBa() {
        return mobileBa;
    }

    public void setMobileBa(String mobileBa) {
        this.mobileBa = mobileBa;
    }

    public String getTbbFlag() {
        return tbbFlag;
    }

    public void setTbbFlag(String tbbFlag) {
        this.tbbFlag = tbbFlag;
    }
}
