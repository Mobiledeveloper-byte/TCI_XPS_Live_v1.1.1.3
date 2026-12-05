package com.tciexp.ba.model;

/**
 * Created by IT_NAVDEEP on 4/26/2017.
 */

public class PickupDivisionCodesModel {
    private String divName;
    private int divValue;

    public PickupDivisionCodesModel(String divName, int divValue) {
        this.divName = divName;
        this.divValue = divValue;
    }

    public String getDivName() {
        return divName;
    }

    public void setDivName(String divName) {
        this.divName = divName;
    }

    public int getDivValue() {
        return divValue;
    }

    public void setDivValue(int divValue) {
        this.divValue = divValue;
    }
}
