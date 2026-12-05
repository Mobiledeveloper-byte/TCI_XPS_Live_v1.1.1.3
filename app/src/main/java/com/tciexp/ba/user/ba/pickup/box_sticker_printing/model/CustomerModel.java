package com.tciexp.ba.user.ba.pickup.box_sticker_printing.model;

import java.io.Serializable;

public class CustomerModel implements Serializable {

    private String custName="", custCode="";

    public CustomerModel() {}

    public CustomerModel(String custName, String custCode) {
        this.custName = custName;
        this.custCode = custCode;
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
}
