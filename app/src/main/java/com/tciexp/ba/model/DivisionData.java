package com.tciexp.ba.model;

import java.io.Serializable;

public class DivisionData implements Serializable {

    private  String NAME;
    private  String CODE;

    public String getNAME() {
        return NAME;
    }

    public void setNAME(String NAME) {
        this.NAME = NAME;
    }

    public String getCODE() {
        return CODE;
    }

    public void setCODE(String CODE) {
        this.CODE = CODE;
    }
}
