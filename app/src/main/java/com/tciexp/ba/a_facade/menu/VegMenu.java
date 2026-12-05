package com.tciexp.ba.a_facade.menu;

/**
 * Created by IT_NAVDEEP on 6/13/2018.
 */

public class VegMenu implements Menu {
    private String dalMakhni = "DAL MAKHNI",
            shahiPaneer = "SHAHI PANNER",
            mutterMushroom = "MUSHROOM";


    public String getDalMakhni() {
        return dalMakhni;
    }

    public String getShahiPaneer() {
        return shahiPaneer;
    }

    public String getMutterMushroom() {
        return mutterMushroom;
    }

    @Override
    public String toString() {
        return "VegMenu{" +
                "dalMakhni='" + dalMakhni + '\'' +
                ", shahiPaneer='" + shahiPaneer + '\'' +
                ", mutterMushroom='" + mutterMushroom + '\'' +
                '}';
    }
}
