package com.tciexp.ba.user.ba.pickup;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Created by IT_NAVDEEP on 12/2/2017.
 */

public class AlertFreightHelpActivity extends Activity {
    private ListView mFrtDtls;
    private Button mOK;
    private String frtValue = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.alert_pickup_freight);

        // Action BAR
//        setActionBarConfig();

        Util.orientationForOreo(this);

        Intent intent = getIntent();
        final ArrayList<HashMap<String, String>> result = (ArrayList<HashMap<String, String>>) intent.getSerializableExtra("result");
        final ArrayList<HashMap<String, String>> style = (ArrayList<HashMap<String, String>>) intent.getSerializableExtra("style");

        /////////// SAMPLE DUMMY DATA ////////////
//        final ArrayList<HashMap<String, String>> result = new ArrayList<>();
//        HashMap<String, String> map = new HashMap<>();
//        map.put("ABC", "XYZ");
//
//        HashMap<String, String> sample = new HashMap<>();
//        sample.put("* GST Extra Applicable", "*");
//        result.add(map);
//        result.add(sample);
        ////////////////////////////

        for (int i = 0; i < result.size(); i++) {
            HashMap<String, String> keyVal = result.get(i);

            if (!keyVal.isEmpty()) {
                Iterator itr = keyVal.entrySet().iterator();
                while (itr.hasNext()) {
                    Map.Entry entry = (Map.Entry) itr.next();
                    String key = (String) entry.getKey();
                    String val = (String) entry.getValue();

                    if (key.equals("Freight :")) {
                        frtValue = val;
                    }
                }
            }
        }

        mFrtDtls = (ListView) findViewById(R.id.list_docket_dtls);
        FreightHelpAlertAdapter adapter = new FreightHelpAlertAdapter(result, style);
        mFrtDtls.setAdapter(adapter);

        mOK = (Button) findViewById(R.id.btn_frt_ok);
        mOK.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = getIntent();
                intent.putExtra("freight", frtValue);
                setResult(RESULT_OK, intent);
                finish();
            }
        });
    }

    private void setActionBarConfig() {
        ActionBar actionBar = getActionBar();

        actionBar.setIcon(R.drawable.tci_express_logo_home);

        actionBar.show();

        actionBar.setDisplayShowTitleEnabled(false);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color
                .parseColor("#FFFFFF")));

        getActionBar().setDisplayHomeAsUpEnabled(true);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    private class FreightHelpAlertAdapter extends BaseAdapter {
        private ArrayList<HashMap<String, String>> data;
        int size;
        private Context context;
        private ArrayList<HashMap<String, String>> style;

        //  public ImageLoader imageLoader;

        FreightHelpAlertAdapter(ArrayList<HashMap<String, String>> result) {
            context = AlertFreightHelpActivity.this;
            data = result;
            size = data.size();
        }

        FreightHelpAlertAdapter(ArrayList<HashMap<String, String>> result, ArrayList<HashMap<String, String>> style) {
            context = AlertFreightHelpActivity.this;
            this.data = result;
            this.style = style;
            size = data.size();
        }

        @Override
        public int getCount() {
            return data.size();
        }

        @Override
        public Object getItem(int position) {
            return null;
        }

        @Override
        public long getItemId(int position) {
            return 0;
        }

        @Override
        public int getItemViewType(int position) {
            return 0;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View vi = convertView;
            if (convertView == null)
                vi = LayoutInflater.from(context).inflate(R.layout.freightitem_xps, parent, false);
//                vi = inflater.inflate(R.layout.alert_pickup_customers_row, null);
            //LinearLayout ll=(LinearLayout)vi.findViewById(R.id.llchange);
            TextView third = (TextView) vi.findViewById(R.id.third);
            TextView fourth = (TextView) vi.findViewById(R.id.fourth);
            LinearLayout detailsRow = (LinearLayout) vi.findViewById(R.id.layout_freight_help_row);
            TextView helpFooter = (TextView) vi.findViewById(R.id.txt_help_footer);
            TextView helpTitle = (TextView) vi.findViewById(R.id.txt_help_title);

            HashMap<String, String> keyVal = data.get(position);

            if (!keyVal.isEmpty()) {
                Iterator itr = keyVal.entrySet().iterator();
                while (itr.hasNext()) {
                    Map.Entry entry = (Map.Entry) itr.next();
                    String key = (String) entry.getKey();
                    String val = (String) entry.getValue();

                    if (val.contains("FOOTER")) {
                        detailsRow.setVisibility(View.GONE);
                        helpFooter.setVisibility(View.VISIBLE);
                        helpTitle.setVisibility(View.GONE);
                        helpFooter.setText(key);

//                        third.setBackgroundColor(Color.WHITE);
//                        fourth.setBackgroundColor(Color.WHITE);
                    } else if (val.contains("TITLE")) {
                        detailsRow.setVisibility(View.GONE);
                        helpFooter.setVisibility(View.GONE);
                        helpTitle.setVisibility(View.VISIBLE);
                        helpTitle.setText(key);
                    } else{
                        detailsRow.setVisibility(View.VISIBLE);
                        helpFooter.setVisibility(View.GONE);
                        helpTitle.setVisibility(View.GONE);
                        third.setText(key);
                        fourth.setText(val);
                        // hide visibility otherwise, a blank layout/row taking space
//                        vi.setVisibility(View.GONE);

                        ////////////////
/*                        vi.setBackground(null);
                        vi = LayoutInflater.from(context).inflate(R.layout.alert_freight_footer, parent, false);
                        TextView footerKey = (TextView) vi.findViewById(R.id.txt_freight_footer);
                        footerKey.setText(key);*/
                        /////////////////
//                        vi.setBackground(null);
//                        TextView footer = new TextView(AlertFreightHelpActivity.this);
//                        footer.setText(key);
//                        LinearLayout.LayoutParams params = new
//                                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
//                                50);
//                        vi.setLayoutParams(params);
                    }

//                    HashMap<String, String> styeMap = style.get(position);
//                    if (!styeMap.isEmpty()) {
//                        Iterator itrStyle = styeMap.entrySet().iterator();
//                        while (itrStyle.hasNext()) {
//                            String nameStyle = styeMap.get("STYLE_NAME");
//                            String valueStyle = styeMap.get("STYLE_VALUE");
//                            if (!nameStyle.isEmpty()) {
//                                setStyle(third, nameStyle);
//                            }
//                            if (!valueStyle.isEmpty()) {
//                                setStyle(third, valueStyle);
//                            }
//                        }
//                    }
                }
            }
            return vi;
        }

        private void setStyle(TextView txt, String styleFlag) {
            String txtString = txt.getText().toString();
            if (!txtString.isEmpty()) {
                if (styleFlag.equals("B")) {
                    txt.setTypeface(null, Typeface.BOLD);
                } else if (styleFlag.equals("I")) {
                    txt.setTypeface(null, Typeface.ITALIC);
                } else if (styleFlag.equals("U")) {
                    SpannableString spannableString = new SpannableString(txtString);
                    spannableString.setSpan(new UnderlineSpan(), 0, txtString.length(), 0);
                    txt.setText(spannableString);
                }
            }
        }
    }

}
