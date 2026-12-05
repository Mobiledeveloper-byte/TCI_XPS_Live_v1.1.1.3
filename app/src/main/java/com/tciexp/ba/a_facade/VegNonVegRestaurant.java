package com.tciexp.ba.a_facade;

import com.tciexp.ba.a_facade.menu.BothVegNonVegMenu;
import com.tciexp.ba.a_facade.menu.Menu;

/**
 * Created by IT_NAVDEEP on 6/13/2018.
 */

public class VegNonVegRestaurant implements Hotel {

    @Override
    public Menu getMenus() {
        return new BothVegNonVegMenu();
    }
}
