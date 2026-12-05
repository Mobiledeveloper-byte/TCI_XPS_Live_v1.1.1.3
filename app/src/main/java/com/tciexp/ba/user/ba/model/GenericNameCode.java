package com.tciexp.ba.user.ba.model;

public class GenericNameCode {
    private String name, code;

    public GenericNameCode() {}

    public GenericNameCode(String name, String code) {
        this.name = name;
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Override
    public String toString() {
        return "GenericNameCode{" +
                "name='" + name + '\'' +
                ", code='" + code + '\'' +
                '}';
    }
}
