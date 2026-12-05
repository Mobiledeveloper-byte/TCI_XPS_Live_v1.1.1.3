package com.tciexp.ba.model;

public class Pincode {
    private String pin, brn;

    public Pincode(String pin, String brn) {
        this.pin = pin;
        this.brn = brn;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public String getBrn() {
        return brn;
    }

    public void setBrn(String brn) {
        this.brn = brn;
    }
}
