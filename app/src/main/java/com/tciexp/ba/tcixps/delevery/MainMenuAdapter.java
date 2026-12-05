package com.tciexp.ba.tcixps.delevery;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.tciexp.ba.R;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Main Menu grid adapter: each tile shows an icon in a soft colored circle and the title in Title Case.
 * Items stay the original Strings (e.g. "DATA SYNC"), so click handling via getItemAtPosition() is unchanged.
 */
public class MainMenuAdapter extends ArrayAdapter<String> {

    /** TCI Express brand {circle background, icon color} pairs: brand blue and express red. */
    private static final int[] BRAND_BLUE = {0xFFE7F0F9, 0xFF0B63A5};
    private static final int[] BRAND_RED = {0xFFFDEBED, 0xFFDE3344};

    /** Words kept in capitals when converting titles to Title Case. */
    private static final Set<String> ACRONYMS = new HashSet<>(Arrays.asList(
            "BA", "UPI", "QR", "DLY", "DWB", "MSR", "COD", "POD", "BOD", "FOD", "CN", "OTP", "GST",
            "ID", "KYC", "SOP", "NEFT", "RTGS", "EWB", "TCI", "VBA", "DRS", "PRS"));

    public MainMenuAdapter(Context context, List<String> items) {
        super(context, R.layout.main_menu_row, R.id.menu_title, items);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View tile = super.getView(position, convertView, parent);
        String item = getItem(position);
        if (item == null) item = "";
        String key = item.trim().toUpperCase(Locale.US);

        TextView title = tile.findViewById(R.id.menu_title);
        title.setText(titleCase(item));

        // Checkerboard of brand blue / red across the 2-column grid.
        int row = position / 2, col = position % 2;
        int[] colors = ((row + col) % 2 == 0) ? BRAND_BLUE : BRAND_RED;
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(colors[0]);

        ImageView icon = tile.findViewById(R.id.menu_icon);
        icon.setBackground(circle);
        icon.setImageResource(iconFor(key));
        icon.setImageTintList(ColorStateList.valueOf(colors[1]));
        return tile;
    }

    /** Picks an icon from keywords in the (upper-case) menu title. */
    static int iconFor(String k) {
        if (k.contains("SYNC")) return R.drawable.ic_mm_sync;
        if (k.contains("TRANSACTION")) return R.drawable.ic_mm_swap;
        if (k.contains("PERFORMANCE")) return R.drawable.ic_mm_trending;
        if (k.contains("TARGET") || k.contains("BUSINESS")) return R.drawable.ic_mm_target;
        if (k.contains("REPORT")) return R.drawable.ic_mm_report;
        if (k.contains("QR")) return R.drawable.ic_mm_qr;
        if (k.contains("SCAN") || k.contains("PRINT")) return R.drawable.ic_mm_print;
        if (k.contains("PICKUP") || k.contains("PICK UP") || k.contains("BOOKING")) return R.drawable.ic_mm_truck;
        if (k.contains("VEHICLE")) return R.drawable.ic_mm_car;
        if (k.contains("LOCATION") || k.contains("MAP")) return R.drawable.ic_mm_place;
        if (k.contains("DAMAGE")) return R.drawable.ic_mm_warning;
        if (k.contains("GUIDELINE")) return R.drawable.ic_mm_doc;
        if (k.contains("CIRCULAR") || k.contains("NOTICE")) return R.drawable.ic_mm_announce;
        if (k.contains("CASH") || k.contains("CHEQUE") || k.contains("DEPOSIT")) return R.drawable.ic_mm_wallet;
        if (k.contains("UPI") || k.contains("PAYMENT")) return R.drawable.ic_mm_card;
        if (k.contains("APPOINTMENT")) return R.drawable.ic_mm_event;
        if (k.contains("OUTSCAN")) return R.drawable.ic_mm_exit;
        if (k.contains("ENQUIRY") || k.contains("TRACK")) return R.drawable.ic_mm_search;
        return R.drawable.ic_mm_apps;
    }

    /** "BA BUSINESS Vs TARGET" -> "BA Business vs Target", "UPI PAYMENT ENQUIRY" -> "UPI Payment Enquiry". */
    static String titleCase(String s) {
        String[] words = s.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (w.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            String up = w.toUpperCase(Locale.US);
            String bare = up.replaceAll("[^A-Z0-9]", "");
            if (ACRONYMS.contains(bare)) {
                sb.append(up);
            } else if (bare.equals("VS") || bare.equals("TO") || bare.equals("OF") || bare.equals("AND")) {
                sb.append(w.toLowerCase(Locale.US));
            } else {
                // Capitalise each part of words like "CASH/CHEQUE".
                StringBuilder part = new StringBuilder();
                boolean start = true;
                for (char c : w.toCharArray()) {
                    part.append(start ? Character.toUpperCase(c) : Character.toLowerCase(c));
                    start = !Character.isLetterOrDigit(c);
                }
                sb.append(part);
            }
        }
        return sb.toString();
    }
}
