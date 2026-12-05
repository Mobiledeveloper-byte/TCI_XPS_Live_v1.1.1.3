package com.toptoche.searchablespinner;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SpinnerAdapter;

import androidx.appcompat.widget.AppCompatSpinner;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Drop-in replacement for the old com.toptoche searchablespinner library
 * (no longer downloadable since JCenter shut down).
 * Same package + class name, so existing XML layouts and Java/Kotlin code keep working.
 */
public class SearchableSpinner extends AppCompatSpinner {

    public interface OnSearchTextChanged {
        void onSearchTextChanged(String text);
    }

    private static final String APP_NS = "http://schemas.android.com/apk/res-auto";

    // No field initializers here on purpose: the parent constructor may call setAdapter()
    private SpinnerAdapter realAdapter;
    private String hintText;
    private boolean hintShowing;
    private boolean userSelected;

    private String title = "Select Item";
    private String positiveText = "Close";
    private DialogInterface.OnClickListener positiveListener;
    private OnSearchTextChanged searchListener;
    private AlertDialog dialog;

    public SearchableSpinner(Context context) {
        super(context);
    }

    public SearchableSpinner(Context context, AttributeSet attrs) {
        super(context, attrs);
        readHint(attrs);
    }

    public SearchableSpinner(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        readHint(attrs);
    }

    private void readHint(AttributeSet attrs) {
        if (attrs == null) return;
        int resId = attrs.getAttributeResourceValue(APP_NS, "hintText", 0);
        if (resId != 0) {
            hintText = getContext().getString(resId);
        } else {
            hintText = attrs.getAttributeValue(APP_NS, "hintText");
        }
        // Adapter may already have been set (e.g. android:entries) before the hint was known
        if (hintText != null && realAdapter != null && !userSelected) {
            showHintAdapter();
        }
    }

    // ---------- Public API (same names as the old library) ----------

    public void setTitle(String title) {
        this.title = title;
    }

    public void setPositiveButton(String text) {
        this.positiveText = text;
    }

    public void setPositiveButton(String text, DialogInterface.OnClickListener listener) {
        this.positiveText = text;
        this.positiveListener = listener;
    }

    public void setOnSearchTextChangedListener(OnSearchTextChanged listener) {
        this.searchListener = listener;
    }

    public void hideSearchableDialog() {
        if (dialog != null && dialog.isShowing()) dialog.dismiss();
    }

    // ---------- Spinner overrides ----------

    @Override
    public void setAdapter(SpinnerAdapter adapter) {
        realAdapter = adapter;
        if (hintText != null && !userSelected) {
            showHintAdapter();
        } else {
            hintShowing = false;
            super.setAdapter(adapter);
        }
    }

    @Override
    public SpinnerAdapter getAdapter() {
        return realAdapter != null ? realAdapter : super.getAdapter();
    }

    @Override
    public void setSelection(int position) {
        leaveHintMode();
        super.setSelection(position);
    }

    @Override
    public void setSelection(int position, boolean animate) {
        leaveHintMode();
        super.setSelection(position, animate);
    }

    @Override
    public Object getSelectedItem() {
        return hintShowing ? null : super.getSelectedItem();
    }

    @Override
    public int getSelectedItemPosition() {
        return hintShowing ? -1 : super.getSelectedItemPosition();
    }

    @Override
    public boolean performClick() {
        if (isEnabled()) showSearchDialog();
        return true;
    }

    // ---------- Internals ----------

    private void showHintAdapter() {
        hintShowing = true;
        ArrayAdapter<String> hint = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, new String[]{hintText});
        super.setAdapter(hint);
    }

    private void leaveHintMode() {
        if (hintShowing && realAdapter != null) {
            hintShowing = false;
            userSelected = true;
            super.setAdapter(realAdapter);
        }
    }

    private void showSearchDialog() {
        if (realAdapter == null || (dialog != null && dialog.isShowing())) return;
        Context ctx = getContext();

        final List<String> allLabels = new ArrayList<>();
        for (int i = 0; i < realAdapter.getCount(); i++) {
            Object item = realAdapter.getItem(i);
            allLabels.add(item == null ? "" : item.toString());
        }

        final List<Integer> visiblePositions = new ArrayList<>();
        final List<String> visibleLabels = new ArrayList<>();
        for (int i = 0; i < allLabels.size(); i++) {
            visiblePositions.add(i);
            visibleLabels.add(allLabels.get(i));
        }

        final ArrayAdapter<String> listAdapter = new ArrayAdapter<>(ctx,
                android.R.layout.simple_list_item_1, visibleLabels);

        int pad = (int) (16 * ctx.getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad / 2, pad, 0);

        EditText search = new EditText(ctx);
        search.setHint("Search");
        search.setSingleLine(true);
        root.addView(search, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        ListView list = new ListView(ctx);
        list.setAdapter(listAdapter);
        root.addView(list, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override
            public void afterTextChanged(Editable s) {
                String q = s.toString().trim().toLowerCase(Locale.getDefault());
                visiblePositions.clear();
                visibleLabels.clear();
                for (int i = 0; i < allLabels.size(); i++) {
                    String label = allLabels.get(i);
                    if (q.isEmpty() || label.toLowerCase(Locale.getDefault()).contains(q)) {
                        visiblePositions.add(i);
                        visibleLabels.add(label);
                    }
                }
                listAdapter.notifyDataSetChanged();
                if (searchListener != null) searchListener.onSearchTextChanged(s.toString());
            }
        });

        list.setOnItemClickListener((parent, view, position, id) -> {
            int realPosition = visiblePositions.get(position);
            setSelection(realPosition);
            hideSearchableDialog();
        });

        dialog = new AlertDialog.Builder(ctx)
                .setTitle(title)
                .setView(root)
                .setPositiveButton(positiveText, positiveListener)
                .create();
        dialog.show();
    }
}
