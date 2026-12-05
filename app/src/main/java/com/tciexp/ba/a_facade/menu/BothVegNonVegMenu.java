package com.tciexp.ba.a_facade.menu;

/**
 * Created by IT_NAVDEEP on 6/13/2018.
 */

public class BothVegNonVegMenu implements Menu {
    private String chilliChiken = "CHILLI CHICKEN",
            shahiPaneer = "SHAHI PANNER",
            fishFry = "FISH FRY",
            mushroom = "MUSHROOM";

    public String getChilliChiken() {
        return chilliChiken;
    }

    public String getShahiPaneer() {
        return shahiPaneer;
    }

    public String getFishFry() {
        return fishFry;
    }

    public String getMushroom() {
        return mushroom;
    }

    @Override
    public String toString() {
        return "BothVegNonVegMenu{" +
                "chilliChiken='" + chilliChiken + '\'' +
                ", shahiPaneer='" + shahiPaneer + '\'' +
                ", fishFry='" + fishFry + '\'' +
                ", mushroom='" + mushroom + '\'' +
                '}';
    }
}
