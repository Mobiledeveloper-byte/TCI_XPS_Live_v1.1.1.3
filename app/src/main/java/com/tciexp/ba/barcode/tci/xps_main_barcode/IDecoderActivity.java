package com.tciexp.ba.barcode.tci.xps_main_barcode;

import android.graphics.Bitmap;
import android.os.Handler;

import com.google.zxing.Result;
import com.tciexp.ba.barcode.tci.barcode_code.camera.CameraManager;

public interface IDecoderActivity {

    public ViewfinderView getViewfinder();

    public Handler getHandler();

    public CameraManager getCameraManager();

    public void handleDecode(Result rawResult, Bitmap barcode);
}
