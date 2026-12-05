package com.tciexp.ba.options.model;

import java.util.HashMap;

/**
 * Created by IT_NAVDEEP on 1/23/2018.
 */

public class BaPerformanceSeparatorModel {
    private String name = "", value = "";
    private int sep;
    private HashMap<String, String> keyVal;

    public HashMap<String, String> getKeyVal() {
        return keyVal;
    }

    public void setKeyVal(HashMap<String, String> keyVal) {
        this.keyVal = keyVal;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public int getSep() {
        return sep;
    }

    public void setSep(int sep) {
        this.sep = sep;
    }
}
