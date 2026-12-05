package com.tciexp.ba.tcixps.delevery;

import java.util.ArrayList;

import org.ksoap2.serialization.SoapObject;

import com.tciexp.ba.R;
import com.tciexp.ba.user.ba.delivery.Delevery_Summary_Report;
import com.tciexp.ba.user.login.BA_Login;
import com.tciexp.ba.util.Util;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.TextView;

public class Data_Sync extends Activity {
    SoapObject responseBodyRaw, responseBody, table, tableRow;
    String ba_name_r = BA_Login.ba_name;
    Context context;
    TextView dwnld, upld;
    public ArrayList<String> simplifiedList = new ArrayList<String>();
    String dwnld_dws_data;
    String br_code, ba_dcode, imei;
    String branch_name_d, ba_code_d, ba_name_dt;
    String simId, tnumber, Imei;

    @SuppressLint("NewApi")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.data_sync_layout);

        context = this;

        ActionBar actionBar = getActionBar();

        actionBar.setIcon(R.drawable.tci_express_logo_main);

        actionBar.show();

        actionBar.setDisplayShowTitleEnabled(false);

        getActionBar().setDisplayHomeAsUpEnabled(true);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));

        dwnld = (TextView) findViewById(R.id.download_sync_dl_101);

        TelephonyManager tManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            Imei = Util.imeiQ(this);
            simId = Util.imeiQ(this);
        } else {
            simId = tManager.getSimSerialNumber();
            tnumber = tManager.getLine1Number();
            Imei = tManager.getDeviceId();
        }

        Intent intent = getIntent();

        branch_name_d = intent.getExtras().getString("brnch_cde");

        ba_code_d = intent.getExtras().getString("BA_CODE_dt");

        ba_name_dt = intent.getExtras().getString("BA_Name_dt");

//		AsyncTaskCM_BA_data cm_ba = new AsyncTaskCM_BA_data(context);
//	    cm_ba.execute();

        dwnld.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent in = new Intent(Data_Sync.this, Delevery_Summary_Report.class);

                in.putExtra("BRANCH_CODE", branch_name_d.toString());
                in.putExtra("BA_CODE", ba_code_d.toString());
                in.putExtra("BA_NAME", ba_name_dt.toString());
                startActivity(in);


            }
        });
    }

    public boolean onCreateOptionsMenu(Menu menu) {

        menu.add(ba_name_dt.toString()).setShowAsAction(1);
        // Log.d("Err", tableRow.getProperty(0).toString());

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                Data_Sync.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

}