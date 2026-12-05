package com.tciexp.ba.a_facade.menu;

/**
 * Created by IT_NAVDEEP on 6/13/2018.
 */

public class NonVegMenu implements Menu {
    private String chilliChicken = "CHILLI CHICKEN",
            tandooriChiken = "TANDOORI CHICKEN",
            mutton = "MUTTON MASALA";

    public String getChilliChicken() {
        return chilliChicken;
    }

    public String getTandooriChiken() {
        return tandooriChiken;
    }

    public String getMutton() {
        return mutton;
    }

    @Override
    public String toString() {
        return "NonVegMenu{" +
                "chilliChicken='" + chilliChicken + '\'' +
                ", tandooriChiken='" + tandooriChiken + '\'' +
                ", mutton='" + mutton + '\'' +
                '}';
    }
}
