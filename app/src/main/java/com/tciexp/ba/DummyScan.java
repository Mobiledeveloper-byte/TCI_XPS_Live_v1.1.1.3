package com.tciexp.ba;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

public class DummyScan extends Activity {

    private EditText scannedBc;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dummy_scan);

        initView();
    }

    private void initView() {
        scannedBc = findViewById(R.id.et_scanned_barcode);
        scannedBc.setOnEditorActionListener(onEditorActionListener);
    }

    TextView.OnEditorActionListener onEditorActionListener = new TextView.OnEditorActionListener() {
        @Override
        public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
            if (event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
                String scannedBarcode = v.getText().toString().trim();
//                String scannedBarcode = event.getCharacters();
                Toast.makeText(DummyScan.this, scannedBarcode, Toast.LENGTH_SHORT).show();
                v.setText("");
            }
            return false;
        }
    };
}
