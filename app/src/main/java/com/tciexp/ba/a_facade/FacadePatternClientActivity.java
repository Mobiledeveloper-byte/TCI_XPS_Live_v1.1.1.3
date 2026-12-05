package com.tciexp.ba.a_facade;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.Nullable;

/**
 * Created by IT_NAVDEEP on 6/14/2018.
 */

public class FacadePatternClientActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        HotelKeeper keeper = new HotelKeeper();

        System.out.println(keeper.getVegMenu().toString());
        System.out.println(keeper.getNonVegMenu().toString());
        System.out.println(keeper.getVegNonVegMenu().toString());
    }
}
