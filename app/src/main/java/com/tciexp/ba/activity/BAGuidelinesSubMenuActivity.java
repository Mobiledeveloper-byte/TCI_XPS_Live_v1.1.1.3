package com.tciexp.ba.activity;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;

import com.tciexp.ba.R;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.util.Util;

public class BAGuidelinesSubMenuActivity extends Activity implements View.OnClickListener{
    ListView ba_guidelines_list;
    String[] ListDetail = new String[]{ "IMPORTANT PROCESS","DELIVERY PROCESS", "BOOKING PROCESS"};
    ArrayAdapter<String> arrayAdapter;
    String branch_code, ba_code, ba_name_dt;
    private ImageView track_consign, branch, freightCalculator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_b_a_guidelines_sub_menu);

        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
        getActionBar().setDisplayHomeAsUpEnabled(true);

        Intent intent = getIntent();
        branch_code = intent.getExtras().getString("branch_code");
        ba_code = intent.getExtras().getString("BA_CODE_dt");
        ba_name_dt = intent.getExtras().getString("BA_Name_dt");

        ba_guidelines_list = findViewById(R.id.ba_guidelines_list);
        track_consign = (ImageView) findViewById(R.id.main_consignment_tracking);
        branch = (ImageView) findViewById(R.id.main_branch_locator);
        freightCalculator = (ImageView) findViewById(R.id.main_freight_calculator);
        track_consign.setOnClickListener(this);
        branch.setOnClickListener(this);
        freightCalculator.setOnClickListener(this);


        arrayAdapter = new ArrayAdapter<String>(BAGuidelinesSubMenuActivity.this, R.layout.list_text_layout, ListDetail);
        ba_guidelines_list.setAdapter(arrayAdapter);

        ba_guidelines_list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
                if(position ==0){
                    Intent intent = new Intent(BAGuidelinesSubMenuActivity.this, BaGuidelinesShowActivity.class);
                    intent.putExtra("branch_code", branch_code);
                    intent.putExtra("BA_CODE_dt", ba_code);
                    intent.putExtra("ba_name_dt", ba_name_dt);
                    intent.putExtra("flagType", "IMT");
                    startActivity(intent);
                }
                if(position ==1){
                    Intent intent = new Intent(BAGuidelinesSubMenuActivity.this, BaGuidelinesShowActivity.class);
                    intent.putExtra("branch_code", branch_code);
                    intent.putExtra("BA_CODE_dt", ba_code);
                    intent.putExtra("ba_name_dt", ba_name_dt);
                    intent.putExtra("flagType", "DLY");
                    startActivity(intent);
                }
                if(position==2){
                    Intent in = new Intent(BAGuidelinesSubMenuActivity.this, BaGuidelinesShowActivity.class);
                    in.putExtra("branch_code", branch_code);
                    in.putExtra("BA_CODE_dt", ba_code);
                    in.putExtra("ba_name_dt", ba_name_dt);
                    in.putExtra("flagType", "BKG");
                    startActivity(in);
                }
            }
        });

    }



    @Override
    public boolean onMenuItemSelected(int featureId, MenuItem item) {
        int itemId = item.getItemId();
        switch (itemId) {
            case android.R.id.home:
                finish();
                break;
        }
        return super.onMenuItemSelected(featureId, item);
    }
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(ba_name_dt.toString()).setShowAsAction(1);
        return true;
    }

    @Override
    public void onClick(View v) {
        if (v == track_consign) {
            Intent tr = new Intent(BAGuidelinesSubMenuActivity.this, TciExpressConsignmentTracking.class);
            startActivity(tr);
        } else if (v == branch) {
            Intent tr = new Intent(BAGuidelinesSubMenuActivity.this, TciExpressBranchLocator.class);
            startActivity(tr);
        } else if (v == freightCalculator) {
//            Intent tr = new Intent(Transaction_Submenu.this, TciExpressFreightCalculator.class);
            Intent tr = new Intent(this, MsrHelpEnquiryActivity.class);
            tr.putExtra("baName", Util.getStringPreferences(BAGuidelinesSubMenuActivity.this,
                    Util.PREFS_SESSION_BA_NAME, ""));
            tr.putExtra("branch", Util.getStringPreferences(BAGuidelinesSubMenuActivity.this,
                    Util.PREFS_SESSION_BRANCH_CODE, ""));
            tr.putExtra("baCode", Util.getStringPreferences(BAGuidelinesSubMenuActivity.this,
                    Util.PREFS_SESSION_BA_CODE, ""));
            startActivity(tr);
        }
    }
}