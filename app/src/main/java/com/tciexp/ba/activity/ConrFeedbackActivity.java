package com.tciexp.ba.activity;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.tciexp.ba.R;
import com.tciexp.ba.db.Contact;
import com.tciexp.ba.user.ba.Data_Sync_Submenu;
import com.tciexp.ba.user.ba.pickup.helper.AllCustomerSearchActivity;
import com.tciexp.ba.util.Util;

public class ConrFeedbackActivity extends AppCompatActivity {
    private Context context;
    public static final int REQUEST_CUST_CODE_HELP = 13;
    Button custCodeHelp,btn_submit_feedback;
    EditText pick_up_custCode,etxt_cnor_mobile,etxt_cnor_email;
    private Toolbar toolbar;
    private TextView mOptionTitle;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conr_feedback);

        context = this;

        custCodeHelp = (Button) findViewById(R.id.btn_cust_code_help);
        btn_submit_feedback = (Button) findViewById(R.id.btn_submit_feedback);
        pick_up_custCode = (EditText) findViewById(R.id.pick_up_custCode);
        etxt_cnor_mobile = (EditText) findViewById(R.id.etxt_cnor_mobile);
        etxt_cnor_email = (EditText) findViewById(R.id.etxt_cnor_email);
        mOptionTitle = findViewById(R.id.txt_menu_title);
        //custCodeHelp.setText("?");
        toolbar = findViewById(R.id.toolbar);
        toolbar.setLogo(R.drawable.tci_express_logo_main);
        toolbar.setTitle("");
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        Intent intent = getIntent();
        String optionName = intent.getStringExtra("optionName");
        mOptionTitle.setText(optionName);


        setAction();
    }
    private void setAction() {
        custCodeHelp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertAllCustomersHelp("NormalBkg");
            }
        });

        btn_submit_feedback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });
    }

    public void alertAllCustomersHelp(String flag) {
        Intent intent = new Intent(context, AllCustomerSearchActivity.class);
        intent.putExtra("customersType", flag);
        intent.putExtra("custForLocation", "");
        startActivityForResult(intent, REQUEST_CUST_CODE_HELP);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == REQUEST_CUST_CODE_HELP){
            String customerCode = data.getStringExtra("custCode");
            String cnorMob = data.getStringExtra(Data_Sync_Submenu.MOBILE);
            pick_up_custCode.setText(customerCode);
            etxt_cnor_mobile.setText(cnorMob);
        }

    }

    public boolean onCreateOptionsMenu(Menu menu) {
        String userName = Util.getStringPreferences(this,
                Util.PREFS_SESSION_BA_NAME, "");
        menu.add(userName).setShowAsAction(1);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}