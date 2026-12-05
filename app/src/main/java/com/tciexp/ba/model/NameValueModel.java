package com.tciexp.ba.model;

import java.io.Serializable;

/**
 * Created by IT_NAVDEEP on 3/29/2018.
 */

public class NameValueModel implements Serializable {
    private String name, value;

    public NameValueModel(String name, String value) {
        this.name = name;
        this.value = value;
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
}
