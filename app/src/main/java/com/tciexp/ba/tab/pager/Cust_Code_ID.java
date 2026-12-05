package com.tciexp.ba.tab.pager;

public class Cust_Code_ID {
    private int id;
    private String custcode = "";
    private String custName, custTbbFlag, cnorMobile = "", showDwbFlag = "", supplierFlag = "",custAddress = "";

    public String getSupplierFlag() {
        return supplierFlag;
    }

    public void setSupplierFlag(String supplierFlag) {
        this.supplierFlag = supplierFlag;
    }

    public String getShowDwbFlag() {
        return showDwbFlag;
    }

    public void setShowDwbFlag(String showDwbFlag) {
        this.showDwbFlag = showDwbFlag;
    }

    public String getCnorMobile() {
        return cnorMobile;
    }

    public void setCnorMobile(String cnorMobile) {
        this.cnorMobile = cnorMobile;
    }

    public String getCustTbbFlag() {
        return custTbbFlag;
    }

    public void setCustTbbFlag(String custTbbFlag) {
        this.custTbbFlag = custTbbFlag;
    }

    public String getCustAddress() {
        return custAddress;
    }

    public void setCustAddress(String custAddress) {
        this.custAddress = custAddress;
    }


    /*    public String getCustcode() {
        return custcode;
    }

    public void setCustcode(String custcode) {
        this.custcode = custcode;
    }*/

    public String getCustName() {
        return custName;
    }

    public void setCustName(String custName) {
        this.custName = custName;
    }


    /**
     * Default constructor
     */
    public Cust_Code_ID() {
        this.id = 1;
        this.custcode = "cust";

    }

    /**
     * Parameterized constructor
     *
     * @param id
     * @param firstName
     * @param lastName
     */
    public Cust_Code_ID(final int id, final String custcode) {
        this.id = id;
        this.custcode = custcode;

    }

    /**
     * @return the id
     */
    public int getId() {
        return id;
    }

    /**
     * @param id the id to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * @return the firstName
     */
    public String getCustCode() {
        return custcode;
    }

    /**
     * @param firstName the firstName to set
     */
    public void setCustCode(String custcode) {
        this.custcode = custcode;
    }

    /**
     * @return the lastName
     */


    @Override
    public String toString() {
        return "Cust_Code_ID [id=" + id + ", custcode=" + custcode + "]";
    }

}

