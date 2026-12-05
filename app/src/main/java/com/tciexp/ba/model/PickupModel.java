package com.tciexp.ba.model;

/**
 * Created by IT_NAVDEEP on 4/26/2017.
 */

public class PickupModel {
    private String cnorMobile;
    private String invoiceValue;
    private int divCode;

    public PickupModel() {

    }

    public PickupModel(String cnorMobile, String invoiceValue, int divCode) {
        this.cnorMobile = cnorMobile;
        this.invoiceValue = invoiceValue;
        this.divCode = divCode;
    }

    public String getCnorMobile() {
        return cnorMobile;
    }

    public void setCnorMobile(String cnorMobile) {
        this.cnorMobile = cnorMobile;
    }

    public String getInvoiceValue() {
        return invoiceValue;
    }

    public void setInvoiceValue(String invoiceValue) {
        this.invoiceValue = invoiceValue;
    }

    public int getDivCode() {
        return divCode;
    }

    public void setDivCode(int divCode) {
        this.divCode = divCode;
    }
}
