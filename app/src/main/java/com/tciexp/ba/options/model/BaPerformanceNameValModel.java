package com.tciexp.ba.options.model;

import java.io.Serializable;

/**
 * Created by IT_NAVDEEP on 1/23/2018.
 */

public class BaPerformanceNameValModel implements Serializable {
    private String name = "", value = "";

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
}
