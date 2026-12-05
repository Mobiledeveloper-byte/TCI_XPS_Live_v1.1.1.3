package com.tciexp.ba.user.ba.delivery;

import android.graphics.Bitmap;

import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * Builds the HDFC UPI (GST invoice) payment link for a COD amount and renders it as a QR code.
 */
public final class UpiQrHelper {

    // ---- Merchant constants (from the HDFC UPI template) ----
    // GSTIN and pin code are fixed values confirmed by the business.
    private static final String PAYEE_VPA = "tciexp@hdfcbank";
    private static final String PAYEE_NAME = "TCI EXPRESS LIMITED";
    private static final String MERCHANT_CODE = "4011";
    private static final String MERCHANT_ID = "HDFC000018641963";
    private static final String GST_BREAKUP = "CGST:9|SGST:9|IGST:0";
    private static final String QR_MEDIUM = "06";
    private static final String PIN_CODE = "122001";
    private static final String GSTIN = "24AAAFO4523G1ZO";

    /** How long the generated QR stays valid. */
    private static final int QR_VALIDITY_DAYS = 1;

    private UpiQrHelper() {
    }

    /**
     * Parses a COD amount coming from the local DB / EditText (may contain "]" or spaces).
     *
     * @return the amount with 2 decimals, or null if it is missing or not greater than zero.
     */
    public static String normalizeAmount(String raw) {
        if (raw == null) return null;
        String cleaned = raw.replaceAll("[^0-9.]", "");
        if (cleaned.isEmpty()) return null;
        try {
            BigDecimal amount = new BigDecimal(cleaned).setScale(2, BigDecimal.ROUND_HALF_UP);
            return amount.signum() > 0 ? amount.toPlainString() : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * @param amount     amount already normalised by {@link #normalizeAmount(String)}
     * @param tranId     transaction id from the UPI-QR-INFO API, used as "tr" (payment reference)
     * @param docketNo   DWB number, used as invoice number and in the note
     * @param customer   name shown as InvoiceName
     * @param createdAt  QR creation time (also sent as refDate to the payment status API)
     */
    public static String buildUpiUrl(String amount, String tranId, String docketNo, String customer, Date createdAt) {
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US);
        iso.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
        Calendar now = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
        now.setTime(createdAt);
        String invoiceDate = iso.format(now.getTime());
        now.add(Calendar.DAY_OF_MONTH, QR_VALIDITY_DAYS);
        String expiry = iso.format(now.getTime());

        String dwb = docketNo == null ? "" : docketNo.trim();
        String tr = tranId == null ? "" : tranId.trim();

        Map<String, String> p = new LinkedHashMap<>();
        p.put("ver", "01");
        p.put("mode", "15");
        p.put("orgId", "");
        p.put("tid", "");
        p.put("tr", tr);
        p.put("tn", "COD " + dwb);
        p.put("pa", PAYEE_VPA);
        p.put("pn", PAYEE_NAME);
        p.put("mc", MERCHANT_CODE);
        p.put("am", amount);
        p.put("cu", "INR");
        p.put("mid", MERCHANT_ID);
        p.put("msid", "");
        p.put("mtid", "");
        p.put("gstBrkUp", GST_BREAKUP);
        p.put("qrMedium", QR_MEDIUM);
        p.put("invoiceNo", dwb);
        p.put("InvoiceDate", invoiceDate);
        p.put("InvoiceName", customer == null || customer.trim().isEmpty() ? "Customer" : customer.trim());
        p.put("QRexpire", expiry);
        p.put("pinCode", PIN_CODE);
        p.put("tier", "");
        p.put("gstIn", GSTIN);

        StringBuilder sb = new StringBuilder("upi://pay?");
        boolean first = true;
        for (Map.Entry<String, String> e : p.entrySet()) {
            if (!first) sb.append('&');
            first = false;
            sb.append(e.getKey()).append('=').append(encode(e.getValue()));
        }
        return sb.toString();
    }

    /** refDate format expected by the payment status API, e.g. 21.12.2021 15:18:37 */
    public static String formatRefDate(Date date) {
        SimpleDateFormat f = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
        return f.format(date);
    }

    /** Renders the given text as a square QR bitmap. Returns null on failure. */
    public static Bitmap createQrBitmap(String content, int sizePx) {
        try {
            return new BarcodeEncoder().encodeBitmap(content, BarcodeFormat.QR_CODE, sizePx, sizePx);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String encode(String value) {
        try {
            // URLEncoder produces form encoding; UPI apps expect %20 for spaces, not '+'.
            // Keep '@' and ':' readable (VPA, GST breakup, dates); everything else is escaped.
            return URLEncoder.encode(value, "UTF-8")
                    .replace("+", "%20")
                    .replace("%40", "@")
                    .replace("%3A", ":");
        } catch (UnsupportedEncodingException e) {
            return value;
        }
    }
}
