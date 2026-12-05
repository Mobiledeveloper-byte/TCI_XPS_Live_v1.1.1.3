package com.tciexp.ba.model;

import java.io.Serializable;

public class VendorVehicleLastLocationModel implements Serializable {
   private  String branch_code;
   private  String         regis_no;
   private  String latitude;
   private  String         longitude;
   private  String last_location_date;

    public String getBranch_code() {
        return branch_code;
    }

    public void setBranch_code(String branch_code) {
        this.branch_code = branch_code;
    }

    public String getRegis_no() {
        return regis_no;
    }

    public void setRegis_no(String regis_no) {
        this.regis_no = regis_no;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLast_location_date() {
        return last_location_date;
    }

    public void setLast_location_date(String last_location_date) {
        this.last_location_date = last_location_date;
    }
}
