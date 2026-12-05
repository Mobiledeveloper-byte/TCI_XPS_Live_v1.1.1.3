package com.tciexp.ba.user.commons;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import com.tciexp.ba.R;
import com.tciexp.ba.util.Util;


public class TciExpressConsignmentTrackingDetails extends Activity {
    private Toolbar mToolbar;
    String strCnsNo, strCnsDate, strOrigin, strDestination, strStatus, strOriginEmail,strAppointment, strDestinationEmail, strTollFree, strTrackUrl, strExpected, strDlyStatus, strPodStatus, strPodLink;
    TextView txtCnsNo, txtCnsDate, txtOrigin, txtDestination, txtStatus, txtOriginEmail, txtDestinationEmail, txtTollFree, txtExpected,txtAppointment;
    Button btnTrack, btnRequestPickUp;
    LinearLayout llExpected;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tci_express_consigment_tracking_details);

        Util.setActionBar(TciExpressConsignmentTrackingDetails.this);

//        setSupportActionBar(mToolbar);
//        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
//        mToolbar.setBackgroundColor(getResources().getColor(R.color.colorPrimary));
//        mToolbar.setTitle("Consignment Status");
        //  getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        llExpected = (LinearLayout) findViewById(R.id.ll_expected);
        try {
            strCnsNo = getIntent().getStringExtra(TciExpressConsignmentTracking.CNS_NO);
            strCnsDate = getIntent().getStringExtra(TciExpressConsignmentTracking.CNS_DATE);
            strOrigin = getIntent().getStringExtra(TciExpressConsignmentTracking.ORIGIN);
            strDestination = getIntent().getStringExtra(TciExpressConsignmentTracking.DESTINATION);
            strStatus = getIntent().getStringExtra(TciExpressConsignmentTracking.STATUS);
            strOriginEmail = getIntent().getStringExtra(TciExpressConsignmentTracking.ORIGIN_EMAIL_ID);
            strDestinationEmail = getIntent().getStringExtra(TciExpressConsignmentTracking.DESTINATION_EMAIL_ID);
            strTollFree = getIntent().getStringExtra(TciExpressConsignmentTracking.TOLL_FREE_NUMBER);
            strTrackUrl = getIntent().getStringExtra(TciExpressConsignmentTracking.TRACK_URL).toLowerCase();
            strExpected = getIntent().getStringExtra(TciExpressConsignmentTracking.EXPECT_DLY_DT);
            strDlyStatus = getIntent().getStringExtra(TciExpressConsignmentTracking.DLY_FLAG);
            strPodStatus = getIntent().getStringExtra(TciExpressConsignmentTracking.POD_FLAG);
            strPodLink = getIntent().getStringExtra(TciExpressConsignmentTracking.POD_LINK).toLowerCase();
        } catch (Exception e) {
            e.printStackTrace();
        }
        txtCnsNo = (TextView) findViewById(R.id.txt_consignment_cnsno);
        txtCnsDate = (TextView) findViewById(R.id.txt_consignment_cnsdate);
        txtOrigin = (TextView) findViewById(R.id.txt_consignment_origin);
        txtDestination = (TextView) findViewById(R.id.txt_consignment_destination);
        txtStatus = (TextView) findViewById(R.id.txt_consignment_status);
        txtOriginEmail = (TextView) findViewById(R.id.txt_consignment_origin_email);
        txtDestinationEmail = (TextView) findViewById(R.id.txt_consignment_destination_email);
        txtTollFree = (TextView) findViewById(R.id.txt_consignment_toll);
        txtAppointment = (TextView) findViewById(R.id.dly_appointment);
        txtExpected = (TextView) findViewById(R.id.txt_consignment_expected);
        btnTrack = (Button) findViewById(R.id.btn_consignment_track_detail);
//        btnRequestPickUp = (Button) findViewById(R.id.btn_pickup_consignment_request);
//        btnRequestPickUp.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent returnIntent = new Intent();
//                setResult(Activity.RESULT_OK, returnIntent);
//                finish();
//            }
//        });
        btnTrack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (strPodStatus.equalsIgnoreCase("Y") && strDlyStatus.equalsIgnoreCase("Y")) {
                    Intent intent = new Intent(TciExpressConsignmentTrackingDetails.this, WebviewPage.class);
                    intent.putExtra("heading", "POD IMAGE");
                    intent.putExtra("link", strPodLink);

                    Log.d("POD LINK:", "onClick: ===============>" +  strPodLink);
                    //      Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(strPodLink));
                    startActivity(intent);
                } else {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(strTrackUrl));
                    startActivity(browserIntent);
                }

            }
        });
        if (strDlyStatus.equalsIgnoreCase("Y")) {
            llExpected.setVisibility(View.GONE);
//            btnRequestPickUp.setVisibility(View.VISIBLE);
            if (strPodStatus.equalsIgnoreCase("Y")) {
                btnTrack.setText("POD Image");
            } else {
                btnTrack.setVisibility(View.GONE);
            }
        }
        txtCnsNo.setText(strCnsNo);
        txtCnsDate.setText(strCnsDate);
        txtOrigin.setText(strOrigin);
        txtDestination.setText(strDestination);
        txtStatus.setText(strStatus);
        txtOriginEmail.setText(strOriginEmail);
        txtDestinationEmail.setText(strDestinationEmail);
        txtTollFree.setText(strTollFree);
        txtExpected.setText(strExpected);
        blink();
    }

    private void blink() {
        final Handler handler = new Handler();
        new Thread(new Runnable() {
            @Override
            public void run() {
                int timeToBlink = 500;    //in milissegunds
                try {
                    Thread.sleep(timeToBlink);
                } catch (Exception e) {
                }
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        //   TextView txt = (TextView) findViewById(R.id.text_heading_laststatus);
                        if (txtStatus.getVisibility() == View.VISIBLE) {
                            txtStatus.setVisibility(View.INVISIBLE);
                        } else {
                            txtStatus.setVisibility(View.VISIBLE);
                        }
                        blink();
                    }
                });
            }
        }).start();
    }

 /*   @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }*/


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == android.R.id.home) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
