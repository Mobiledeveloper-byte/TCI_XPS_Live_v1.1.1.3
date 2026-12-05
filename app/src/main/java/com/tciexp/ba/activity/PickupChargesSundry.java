package com.tciexp.ba.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.EditText;

import com.tciexp.ba.R;

public class PickupChargesSundry extends AppCompatActivity {

    EditText edt_frt,edt_dwb,edt_fov,edt_handling,edt_fod,edt_cod,edt_oda,edt_ngt,
            edt_sdc,edt_misc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pickup_charges_sundry);
    }
}