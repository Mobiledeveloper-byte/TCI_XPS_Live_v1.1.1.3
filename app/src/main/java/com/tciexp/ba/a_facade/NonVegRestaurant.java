package com.tciexp.ba.a_facade;

import com.tciexp.ba.a_facade.menu.Menu;
import com.tciexp.ba.a_facade.menu.NonVegMenu;

/**
 * Created by IT_NAVDEEP on 6/13/2018.
 */

public class NonVegRestaurant implements Hotel {

    @Override
    public Menu getMenus() {
        return new NonVegMenu();
    }
}
