package com.tciexp.ba.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.app.ActionBar;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.tciexp.ba.R;

public class CustomerReference extends AppCompatActivity {

    private ImageView track_consign, branch, freightCalculator,change_password,show_password_new,show_password_old,right_password_conf,cutomer_ref;
    private LinearLayout ll_change_password_view;
    private RelativeLayout footer_menu_ui;
    private Context context;
    private EditText name,email,monthly_bus, contact_per,contact_no,provider;
    private Button submit_cust_ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(R.style.IncompatibleTheme);

        setContentView(R.layout.activity_customer_reference);
        init();
        Intent intent = getIntent();
    }

    private void init(){
        track_consign = (ImageView) findViewById(R.id.main_consignment_tracking);
        branch = (ImageView) findViewById(R.id.main_branch_locator);
        freightCalculator = (ImageView) findViewById(R.id.main_freight_calculator);
        change_password = (ImageView) findViewById(R.id.change_password);
        cutomer_ref = (ImageView) findViewById(R.id.customer_ref);
        ll_change_password_view = (LinearLayout) findViewById(R.id.ll_change_password_view);
        footer_menu_ui = (RelativeLayout) findViewById(R.id.footer_menu_ui);
        name = findViewById(R.id.et_name);
        contact_per =findViewById(R.id.contact_person);
        contact_no = findViewById(R.id.et_contact_no);
        email = findViewById(R.id.et_email);
        monthly_bus = findViewById(R.id.expected_buss);
        provider = findViewById(R.id.et_provider);
        submit_cust_ref = findViewById(R.id.btn_submit_grievance);

        show_password_old = (ImageView) findViewById(R.id.show_password_old);
        show_password_new = (ImageView) findViewById(R.id.show_password_new);
        right_password_conf = (ImageView) findViewById(R.id.right_password_conf);


        context = this;

        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
        getActionBar().setDisplayHomeAsUpEnabled(true);

        Intent intent = getIntent();

    }
}