package com.tciexp.ba.main_menu.bod_customer.model;

import java.io.Serializable;

/**
 * Created by IT_NAVDEEP on 1/30/2018.
 */

public class BodCustomerModel implements Serializable{
    private String custName, custCode, custMobile,custGstin;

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

    public String getCustMobile() {
        return custMobile;
    }

    public void setCustMobile(String custMobile) {
        this.custMobile = custMobile;
    }

    public String getCustGstin() {
        return custGstin;
    }

    public void setCustGstin(String custGstin) {
        this.custGstin = custGstin;
    }
}
