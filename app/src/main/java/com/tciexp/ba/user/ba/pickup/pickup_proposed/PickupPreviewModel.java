package com.tciexp.ba.user.ba.pickup.pickup_proposed;

import java.io.Serializable;

public class PickupPreviewModel implements Serializable {
    private String customer = "", cneeName = "",cneeAddress="", cneeGstinNo="", cnorMobile = "", cneeMobile = "", pincode = "",
            dlyStation = "", basis = "", totPkt = "", actWt = "", chgWt = "", division = "",
            attachment = "", invoiceVal = "", invoiceNo = "", invoiceDt = "", cod = "",
            frt = "", totFrt = "", tds = "", receivedAmt = "", frtPayMode = "", codDdCheque = "",
            country = "", gateway = "", packing = "";

    private String fuelSurcharge = "", dktBasic = "", fov = "", handling = "", fodServiceable = "",freight ="",
            codServiceable = "", oda = "", misc = "", subTotalFSC ="", subTotal = "",subPer = "", gst = "", ngt = "", sdc = "",
            dacc = "";

    private boolean isInternational = false;





    // --------------------- GETTERS ------------------------------//
    public String getCustomer() {
        return customer;
    }

    public String getCneeName() {
        return cneeName;
    }
    public String getCneeGstinNo() {
        return cneeGstinNo;
    }
    public String getCneeAddress() {
        return cneeAddress;
    }
    public String getCnorMobile() {
        return cnorMobile;
    }

    public String getCneeMobile() {
        return cneeMobile;
    }

    public String getPincode() {
        return pincode;
    }

    public String getDlyStation() {
        return dlyStation;
    }

    public String getBasis() {
        return basis;
    }

    public String getTotPkt() {
        return totPkt;
    }

    public String getActWt() {
        return actWt;
    }

    public String getChgWt() {
        return chgWt;
    }

    public String getDivision() {
        return division;
    }

    public String getAttachment() {
        return attachment;
    }

    public String getInvoiceVal() {
        return invoiceVal;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public String getInvoiceDt() {
        return invoiceDt;
    }

    public String getCod() {
        return cod;
    }

    public String getFrt() {
        return frt;
    }

    public String getFreight() {
        return freight;
    }

    public String getTotFrt() {
        return totFrt;
    }

    public String getFuelSurcharge() {
        return fuelSurcharge;
    }

    public String getDktBasic() {
        return dktBasic;
    }

    public String getFov() {
        return fov;
    }

    public String getHandling() {
        return handling;
    }

    public String getFodServiceable() {
        return fodServiceable;
    }

    public String getCodServiceable() {
        return codServiceable;
    }

    public String getOda() {
        return oda;
    }

    public String getMisc() {
        return misc;
    }

    public String getTds() {
        return tds;
    }

    public String getReceivedAmt() {
        return receivedAmt;
    }

    public String getSubTotalFSC() {
        return subTotalFSC;
    }
    public String getSubPer() {
        return subPer;
    }



    public String getSubTotal() {
        return subTotal;
    }

    public String getGst() {
        return gst;
    }

    public String getFrtPayMode() {
        return frtPayMode;
    }

    public String getCodDdCheque() {
        return codDdCheque;
    }

    public String getNgt() {
        return ngt;
    }

    public String getSdc() {
        return sdc;
    }

    public String getDacc() {
        return dacc;
    }

    public boolean isInternational() {
        return isInternational;
    }

    public String getCountry() {
        return country;
    }

    public String getGateway() {
        return gateway;
    }

    public String getPacking() {
        return packing;
    }

    // --------------------- SETTERS ------------------------------//


    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public void setCneeName(String cneeName) {
        this.cneeName = cneeName;
    }

    public void setCneeGstinNo(String cneeGstinNo) {
        this.cneeGstinNo = cneeGstinNo;
    }
    public void setCneeAddress(String cneeAddress) {
        this.cneeAddress = cneeAddress;
    }

    public void setCnorMobile(String cnorMobile) {
        this.cnorMobile = cnorMobile;
    }

    public void setCneeMobile(String cneeMobile) {
        this.cneeMobile = cneeMobile;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public void setDlyStation(String dlyStation) {
        this.dlyStation = dlyStation;
    }

    public void setBasis(String basis) {
        this.basis = basis;
    }

    public void setTotPkt(String totPkt) {
        this.totPkt = totPkt;
    }

    public void setActWt(String actWt) {
        this.actWt = actWt;
    }

    public void setChgWt(String chgWt) {
        this.chgWt = chgWt;
    }

    public void setDivision(String division) {
        this.division = division;
    }

    public void setAttachment(String attachment) {
        this.attachment = attachment;
    }

    public void setInvoiceVal(String invoiceVal) {
        this.invoiceVal = invoiceVal;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public void setInvoiceDt(String invoiceDt) {
        this.invoiceDt = invoiceDt;
    }

    public void setCod(String cod) {
        this.cod = cod;
    }

    public void setFrt(String frt) {
        this.frt = frt;
    }

    public void setFreight(String freight) {
        this.freight = freight;
    }

    public void setTotFrt(String totFrt) {
        this.totFrt = totFrt;
    }

    public void setFuelSurcharge(String fuelSurcharge) {
        this.fuelSurcharge = fuelSurcharge;
    }

    public void setDktBasic(String dktBasic) {
        this.dktBasic = dktBasic;
    }

    public void setFov(String fov) {
        this.fov = fov;
    }

    public void setHandling(String handling) {
        this.handling = handling;
    }

    public void setFodServiceable(String fodServiceable) {
        this.fodServiceable = fodServiceable;
    }

    public void setCodServiceable(String codServiceable) {
        this.codServiceable = codServiceable;
    }

    public void setOda(String oda) {
        this.oda = oda;
    }

    public void setMisc(String misc) {
        this.misc = misc;
    }

    public void setTds(String tds) {
        this.tds = tds;
    }

    public void setReceivedAmt(String receivedAmt) {
        this.receivedAmt = receivedAmt;
    }

    public void setSubTotalFSC(String subTotalFSC) {
        this.subTotalFSC = subTotalFSC;
    }
    public void setSubPer(String subPer) {
        this.subPer = subPer;
    }

    public void setSubTotal(String subTotal) {
        this.subTotal = subTotal;
    }

    public void setGst(String gst) {
        this.gst = gst;
    }

    public void setFrtPayMode(String frtPayMode) {
        this.frtPayMode = frtPayMode;
    }

    public void setCodDdCheque(String codDdCheque) {
        this.codDdCheque = codDdCheque;
    }

    public void setNgt(String ngt) {
        this.ngt = ngt;
    }

    public void setSdc(String sdc) {
        this.sdc = sdc;
    }

    public void setInternational(boolean international) {
        isInternational = international;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setGateway(String gateway) {
        this.gateway = gateway;
    }

    public void setPacking(String packing) {
        this.packing = packing;
    }

    public void setDacc(String dacc) {
        this.dacc = dacc;
    }


}
