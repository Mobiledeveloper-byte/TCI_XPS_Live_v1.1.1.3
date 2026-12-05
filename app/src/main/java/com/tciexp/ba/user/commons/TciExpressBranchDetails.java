package com.tciexp.ba.user.commons;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.util.Util;

import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.Locale;

/**
 * Created by IT_NAVDEEP on 7/13/2017.
 */

public class TciExpressBranchDetails extends Activity implements View.OnClickListener{
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    // TODO: Rename and change types of parameters
    private String branchDetails;
    String address,latitude,longitude;
    private int mParam2;
    ImageView iv_map_view;
    TextView txtName, txtAddress, txtCity, txtState, txtPinCode, txtTelephone, txtEmail, txtActivity;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tci_express_branch_details);

        Util.setActionBar(TciExpressBranchDetails.this);

        // Get extras from TciExpressBranchLocator
        Intent intent = getIntent();
        branchDetails = intent.getStringExtra(TciExpressBranchLocator.EXTRAS_BRANCH_DETAILS);

        txtName = (TextView) findViewById(R.id.txt_branch_name);
        txtAddress = (TextView) findViewById(R.id.txt_branch_address);
        txtCity = (TextView) findViewById(R.id.txt_branch_city);
        txtState = (TextView) findViewById(R.id.txt_branch_state_code);
        txtPinCode = (TextView) findViewById(R.id.txt_branch_pincode);
        txtTelephone = (TextView) findViewById(R.id.txt_branch_telephone);
        txtEmail = (TextView) findViewById(R.id.txt_branch_email);
        txtActivity = (TextView) findViewById(R.id.txt_branch_activity);
        iv_map_view = (ImageView) findViewById(R.id.iv_map_view);
        iv_map_view.setOnClickListener(this);

//        final InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
//        imm.hideSoftInputFromWindow(getWindowToken(), 0);
        try {
            JSONObject jsonObject1 = new JSONObject(branchDetails);

            txtName.setText(jsonObject1.getString(TciExpressBranchLocator.BRANCH_NAME));

            address = jsonObject1.getString(TciExpressBranchLocator.ADDRESS);

            txtAddress.setText(Html.fromHtml(jsonObject1.getString(TciExpressBranchLocator.ADDRESS) + " "));
            //  txtAddress.setOnClickListener(this);

            txtCity.setText(jsonObject1.getString(TciExpressBranchLocator.CITY));
            txtState.setText(jsonObject1.getString(TciExpressBranchLocator.STATE_NAME));
            txtPinCode.setText(jsonObject1.getString(TciExpressBranchLocator.PINCODE));
            txtTelephone.setText(Html.fromHtml("<u>" + jsonObject1.getString(TciExpressBranchLocator.CONTACT_NO) + "</u>"));
            txtTelephone.setOnClickListener(this);

            txtEmail.setText(Html.fromHtml("<u>" + jsonObject1.getString(TciExpressBranchLocator.EMAIL_ID) + "</u>"));
            txtEmail.setOnClickListener(this);
            txtActivity.setText(jsonObject1.getString(TciExpressBranchLocator.ACTIVITY));
            latitude =jsonObject1.getString(TciExpressBranchLocator.LAT);
            longitude =jsonObject1.getString(TciExpressBranchLocator.LONG);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onClick(View v) {
        if (v == txtTelephone) {
            // String phone = "+34666777888";
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", txtTelephone.getText().toString(), null));
            startActivity(intent);
        }
        if (v == txtEmail) {

            Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts(
                    "mailto", txtEmail.getText().toString(), null));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "");
            startActivity(Intent.createChooser(emailIntent, "Send email..."));
        }if (v == iv_map_view) {
            if(!latitude.equals("0") && !longitude.equals("0")){
                String geoUri = "http://maps.google.com/maps?daddr=" + latitude + "," + longitude;
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(String.valueOf(geoUri)));
                startActivity(intent);
            }else {
                Toast.makeText(this,"Lat Long not available in this Branch!",Toast.LENGTH_LONG).show();
            }
        }
        if (v == txtAddress) {
            String uri = String.format(Locale.ENGLISH, "geo:0,0?q=%s", URLEncoder.encode(address));
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            startActivity(intent);
        }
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
}
