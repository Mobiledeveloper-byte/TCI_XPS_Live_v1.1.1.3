package com.tciexp.ba.room.pickup.entry;

public class DivisionJava {
    private String divCode, dwbCode, custCode;

    public DivisionJava(String divCode, String dwbCode, String custCode) {
        this.divCode = divCode;
        this.dwbCode = dwbCode;
        this.custCode = custCode;
    }

    public String getDivCode() {
        return divCode;
    }

    public void setDivCode(String divCode) {
        this.divCode = divCode;
    }

    public String getDwbCode() {
        return dwbCode;
    }

    public void setDwbCode(String dwbCode) {
        this.dwbCode = dwbCode;
    }

    public String getCustCode() {
        return custCode;
    }

    public void setCustCode(String custCode) {
        this.custCode = custCode;
    }
}
