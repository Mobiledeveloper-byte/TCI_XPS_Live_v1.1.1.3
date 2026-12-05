package com.tciexp.ba;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import android.view.View;
import android.widget.Button;

import com.tciexp.ba.util.Util;

public class CallPhoneNoActivity extends Activity implements View.OnClickListener {
    private Button btnCall;
    private static final int REQUEST_CALL_CODE = 101;
    public static final String EXTRAS_MOBILE_NO = "mobile";
    private String mMobileNo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.call_phone_no);

        initViews();
        getExtras();
    }

    private void getExtras() {
        Intent intent = getIntent();
        mMobileNo = intent.getStringExtra(EXTRAS_MOBILE_NO);
    }

    private void initViews() {
        btnCall = (Button) findViewById(R.id.btn_call_phone);
        btnCall.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v == btnCall) {
            askUserForCallingPermission();
        }
    }

    private void askUserForCallingPermission() {
        ActivityCompat.requestPermissions(this, new String[] {Manifest.permission.CALL_PHONE}, REQUEST_CALL_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALL_CODE) {
            startCalling();
        }
    }

    private void startCalling() {
        int responseCode = ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE);
        if (responseCode == PackageManager.PERMISSION_GRANTED) {
//            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:9643276226#372306"));
//            Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode("9643276226,372306")));
//            Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode("9643276226,348829")));
            Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode("9643276226,348829")));
            startActivity(intent);
        } else {
            Util.showAlertMessage(this, "Note:", "You should provide necessary permission for Calling Phone Number", 0);
        }
    }
}
