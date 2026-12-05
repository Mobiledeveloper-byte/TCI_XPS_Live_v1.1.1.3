package com.tciexp.ba.user.ba.sticker_scanning;

import android.inputmethodservice.InputMethodService;
import android.os.Handler;


/**
 * Created by IT_NAVDEEP on 9/26/2018.
 */

public class CustomInputMethodService extends InputMethodService {

    @Override
    public boolean onEvaluateInputViewShown() {
        super.onEvaluateInputViewShown();

//        super.updateInputViewShown();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                CustomInputMethodService.super.updateInputViewShown();
            }
        }, 500);
        return true;
    }
}
