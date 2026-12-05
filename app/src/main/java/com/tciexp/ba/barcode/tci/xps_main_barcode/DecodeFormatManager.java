
package com.tciexp.ba.barcode.tci.xps_main_barcode;

import java.util.Collection;
import java.util.EnumSet;

import com.google.zxing.BarcodeFormat;

final class DecodeFormatManager 
{

    private DecodeFormatManager() 
    {
    	
    };

    static final Collection<BarcodeFormat> PRODUCT_FORMATS;
    static final Collection<BarcodeFormat> ONE_D_FORMATS;
    static final Collection<BarcodeFormat> QR_CODE_FORMATS = EnumSet.of(BarcodeFormat.QR_CODE);
    static final Collection<BarcodeFormat> DATA_MATRIX_FORMATS = EnumSet.of(BarcodeFormat.DATA_MATRIX);
    static {
        PRODUCT_FORMATS = EnumSet.of(BarcodeFormat.CODE_128);
        ONE_D_FORMATS = EnumSet.of(BarcodeFormat.CODE_128);
        PRODUCT_FORMATS.addAll(PRODUCT_FORMATS);
    }
}
