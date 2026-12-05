package com.tciexp.ba.a_facade;

import com.tciexp.ba.a_facade.menu.BothVegNonVegMenu;
import com.tciexp.ba.a_facade.menu.NonVegMenu;
import com.tciexp.ba.a_facade.menu.VegMenu;

/**
 * Created by IT_NAVDEEP on 6/13/2018.
 */

public class HotelKeeper {

    public VegMenu getVegMenu() {
        VegRestaurant veg = new VegRestaurant();
        return (VegMenu) veg.getMenus();
    }

    public NonVegMenu getNonVegMenu() {
        NonVegRestaurant nonVeg = new NonVegRestaurant();
        return (NonVegMenu) nonVeg.getMenus();
    }

    public BothVegNonVegMenu getVegNonVegMenu() {
        VegNonVegRestaurant both = new VegNonVegRestaurant();
        return (BothVegNonVegMenu) both.getMenus();
    }
}
