package com.tciexp.ba.user.ba.pickup.pickup_proposed;

import androidx.databinding.BindingAdapter;
import android.widget.EditText;

public class PickupChgsBindingAdapter {

    @BindingAdapter(value = "cursorPos")
    public static void textPos(EditText et, CharSequence chars) {
        et.setSelection(et.getText().length());
    }
}
