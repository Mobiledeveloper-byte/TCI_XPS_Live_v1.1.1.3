package com.tciexp.ba.a_singleton;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.Nullable;

/**
 * Created by IT_NAVDEEP on 6/14/2018.
 */

public class SingletonPatternActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SingletonManager mgr = SingletonManager.getInstance2();
        System.out.println("manager:: " + mgr);
    }
}
