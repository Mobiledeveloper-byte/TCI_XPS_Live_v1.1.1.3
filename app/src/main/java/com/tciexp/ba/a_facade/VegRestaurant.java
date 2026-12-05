package com.tciexp.ba.a_facade;

import com.tciexp.ba.a_facade.menu.Menu;
import com.tciexp.ba.a_facade.menu.VegMenu;

/**
 * Created by IT_NAVDEEP on 6/13/2018.
 */

public class VegRestaurant implements Hotel {

    @Override
    public Menu getMenus() {
        return new VegMenu();
    }
}
