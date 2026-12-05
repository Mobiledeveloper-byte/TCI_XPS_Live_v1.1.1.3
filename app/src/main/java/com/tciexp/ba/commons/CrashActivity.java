package com.tciexp.ba.commons;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Process;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Shows the crash captured by {@link CrashHandler}: the error, where it happened, and the full stack trace.
 * Built in code (no layout file) so it still works when resources are part of the problem.
 */
public class CrashActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String[] saved = CrashHandler.readReport(this);
        if (saved == null) {
            finish();
            return;
        }
        // Shown once: remove it so it does not appear again on the next start.
        CrashHandler.deleteReport(this);
        final String title = valueOr(saved[0], "Unknown error");
        final String where = valueOr(saved[1], "-");
        final String report = valueOr(saved[2], "-");
        final String fullText = "ERROR: " + title + "\nWHERE: " + where + "\n\n" + report;

        int pad = dp(16);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(pad, pad, pad, pad);

        root.addView(text("The app crashed", 22, Color.parseColor("#C62828"), true));
        root.addView(label("Error"));
        root.addView(text(title, 16, Color.BLACK, true));
        root.addView(label("Where in the app"));
        root.addView(text(where, 14, Color.parseColor("#1565C0"), false));
        root.addView(label("Full details"));

        TextView details = text(report, 11, Color.parseColor("#333333"), false);
        details.setTypeface(Typeface.MONOSPACE);
        details.setTextIsSelectable(true);
        HorizontalScrollView hScroll = new HorizontalScrollView(this);
        hScroll.addView(details);
        ScrollView vScroll = new ScrollView(this);
        vScroll.setBackgroundColor(Color.parseColor("#F5F5F5"));
        vScroll.addView(hScroll);
        root.addView(vScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.addView(button("Copy", v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("Crash report", fullText));
            Toast.makeText(this, "Crash details copied", Toast.LENGTH_SHORT).show();
        }));
        buttons.addView(button("Share", v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_SUBJECT, "TCI XPS crash: " + title);
            share.putExtra(Intent.EXTRA_TEXT, fullText);
            startActivity(Intent.createChooser(share, "Share crash details"));
        }));
        buttons.addView(button("Restart app", v -> {
            Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(launch);
            }
            finish();
            // End the separate :crash process; the app starts fresh in its normal process.
            Process.killProcess(Process.myPid());
        }));
        root.addView(buttons);

        setContentView(root);
    }

    private static String valueOr(String s, String fallback) {
        return s == null || s.isEmpty() ? fallback : s;
    }

    private TextView label(String s) {
        TextView tv = text(s.toUpperCase(), 12, Color.parseColor("#757575"), true);
        tv.setPadding(0, dp(14), 0, dp(4));
        return tv;
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private Button button(String s, android.view.View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setOnClickListener(l);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return b;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
