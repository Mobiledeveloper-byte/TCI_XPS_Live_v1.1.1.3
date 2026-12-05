package com.tciexp.ba.activity;

import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.main_menu.msr_help.activity.MsrHelpEnquiryActivity;
import com.tciexp.ba.user.commons.TciExpressBranchLocator;
import com.tciexp.ba.user.commons.TciExpressConsignmentTracking;
import com.tciexp.ba.util.Util;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


import static android.text.TextUtils.isEmpty;

public class BaChangePasswordActivity extends Activity {

    private ImageView track_consign, branch, freightCalculator,change_password,show_password_new,show_password_old,right_password_conf,cutomer_ref;
    private EditText et_old_pass,et_new_pass,et_conf_pass;
    private LinearLayout ll_change_password_view;
    private RelativeLayout footer_menu_ui;
    private Button btn_pass_submit;
    private Context context;
    private String ba_name_det,branch_code,ba_code,flag;
    private Boolean oldShowHide = true,newShowHide = true,passSubmitFlag=true;
    private static ProgressDialog pd = null;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        init();

        setAction();



    }

    private void init(){
        track_consign = (ImageView) findViewById(R.id.main_consignment_tracking);
        branch = (ImageView) findViewById(R.id.main_branch_locator);
        freightCalculator = (ImageView) findViewById(R.id.main_freight_calculator);
        change_password = (ImageView) findViewById(R.id.change_password);
        cutomer_ref = (ImageView) findViewById(R.id.customer_ref);
        ll_change_password_view = (LinearLayout) findViewById(R.id.ll_change_password_view);
        footer_menu_ui = (RelativeLayout) findViewById(R.id.footer_menu_ui);

        show_password_old = (ImageView) findViewById(R.id.show_password_old);
        show_password_new = (ImageView) findViewById(R.id.show_password_new);
        right_password_conf = (ImageView) findViewById(R.id.right_password_conf);

        et_old_pass = (EditText) findViewById(R.id.et_old_pass);
        et_new_pass = (EditText) findViewById(R.id.et_new_pass);
        et_conf_pass = (EditText) findViewById(R.id.et_conf_pass);
        btn_pass_submit = (Button) findViewById(R.id.btn_pass_submit);


        context = this;

        ActionBar actionBar = getActionBar();
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
        getActionBar().setDisplayHomeAsUpEnabled(true);

        Intent intent = getIntent();
        ba_name_det = intent.getExtras().getString("baname");
        branch_code = intent.getExtras().getString("branch_code");
        ba_code = intent.getExtras().getString("ba_code");
        flag = intent.getExtras().getString("flag");

    }


    private void setAction(){
        ll_change_password_view.setVisibility(View.VISIBLE);
        if(flag.equals("beforeLogin")){
            footer_menu_ui.setVisibility(View.GONE);
        }else {
            footer_menu_ui.setVisibility(View.VISIBLE);
        }
        track_consign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent tr = new Intent(BaChangePasswordActivity.this, TciExpressConsignmentTracking.class);
                tr.putExtra("BA_Name_dt", ba_name_det.toString());
                startActivity(tr);
            }
        });
        branch.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                Intent tr = new Intent(BaChangePasswordActivity.this, TciExpressBranchLocator.class);
                tr.putExtra("BA_Name_dt", ba_name_det.toString());
                startActivity(tr);
            }
        });
        freightCalculator.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Intent tr = new Intent(MainMenu_VBA.this, TciExpressFreightCalculator.class);
                Intent tr = new Intent(BaChangePasswordActivity.this, MsrHelpEnquiryActivity.class);
                tr.putExtra("BA_Name_dt", ba_name_det.toString());
                tr.putExtra("baName", Util.getStringPreferences(context,
                        Util.PREFS_SESSION_BA_NAME, ""));
                tr.putExtra("branch", Util.getStringPreferences(context,
                        Util.PREFS_SESSION_BRANCH_CODE, ""));
                tr.putExtra("baCode", Util.getStringPreferences(context,
                        Util.PREFS_SESSION_BA_CODE, ""));
                startActivity(tr);
            }
        });

        show_password_old.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (oldShowHide) {
                    show_password_old.setImageResource(R.drawable.ic_open_eye);
                    et_old_pass.setTransformationMethod(null);
                    oldShowHide = false;
                } else {
                    show_password_old.setImageResource(R.drawable.ic_close_eye);
                    et_old_pass.setTransformationMethod(new PasswordTransformationMethod());
                    oldShowHide = true;
                }
            }
        });
        show_password_new.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (newShowHide) {
                    show_password_new.setImageResource(R.drawable.ic_open_eye);
                    et_new_pass.setTransformationMethod(null);
                    newShowHide = false;
                } else {
                    show_password_new.setImageResource(R.drawable.ic_close_eye);
                    et_new_pass.setTransformationMethod(new PasswordTransformationMethod());
                    newShowHide = true;
                }
            }
        });

        et_new_pass.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if(et_conf_pass.getText().toString().trim().equals("")){
                    right_password_conf.setVisibility(View.GONE);
                    passSubmitFlag = false;
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if(et_new_pass.getText().toString().trim().equals(et_conf_pass.getText().toString().trim()) ){
                    right_password_conf.setVisibility(View.VISIBLE);
                    right_password_conf.setImageResource(R.drawable.check0);
                    passSubmitFlag = true;
                }else if(!et_conf_pass.getText().toString().trim().equals("")){
                    right_password_conf.setVisibility(View.VISIBLE);
                    right_password_conf.setImageResource(R.drawable.alert);
                    passSubmitFlag = false;
                }
            }
        });

        et_conf_pass.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if(et_conf_pass.getText().toString().trim().equals("")){
                    right_password_conf.setVisibility(View.GONE);
                    passSubmitFlag = false;
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if(et_new_pass.getText().toString().trim().equals(et_conf_pass.getText().toString().trim())){
                    right_password_conf.setVisibility(View.VISIBLE);
                    right_password_conf.setImageResource(R.drawable.check0);
                    passSubmitFlag = true;
                }else {
                    right_password_conf.setVisibility(View.VISIBLE);
                    right_password_conf.setImageResource(R.drawable.alert);
                    passSubmitFlag = false;
                }
            }
        });


        btn_pass_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isEmpty(et_old_pass.getText().toString().trim()) || isEmpty(et_new_pass.getText().toString().trim()) || isEmpty(et_new_pass.getText().toString().trim())){
                    customToastView("All fields are mandatory!");
                    //Toast.makeText(BaChangePasswordActivity.this,"All fields are mandatory",Toast.LENGTH_LONG).show();
                }else if(et_old_pass.getText().toString().trim().equals(et_new_pass.getText().toString().trim())){
                    customToastView("Old and New Password are not equal!");
                    //Toast.makeText(BaChangePasswordActivity.this,"Old and New Password are not equal",Toast.LENGTH_LONG).show();
                }else if(passSubmitFlag){
                    if(PasswordClicked()){
                        confirmationAlert();
                    }
                }else {
                    customToastView("Do not match Confirm password!");
                   // Toast.makeText(BaChangePasswordActivity.this,"Do not match Confirm password ",Toast.LENGTH_LONG).show();
                }
            }
        });
    }
    public boolean PasswordClicked(){
        String pass_new = et_new_pass.getText().toString();
        if(TextUtils.isEmpty(pass_new) || pass_new.length() < 6 || pass_new.length() > 8){
            et_new_pass.requestFocus();
            customToastView("Password should be between 6 to 8 characters long!");
            return false;
        }else if(isValidPassword(pass_new)){
            return true;
        }else {
            et_new_pass.requestFocus();
            customToastView("Password should be use character and number!");
            return false;
        }
    }
    public boolean isValidPassword(final String password) {
        Pattern pattern;
        Matcher matcher;
        //final String PASSWORD_PATTERN = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{4,}$";
        final String PASSWORD_PATTERN = "^(?=.*[0-9])(?=.*[A-Za-z]).{6,8}$";

        pattern = Pattern.compile(PASSWORD_PATTERN);
        matcher = pattern.matcher(password);
        return matcher.matches();
    }

    private void customToastView(String msg){
        Toast toast = Toast.makeText(BaChangePasswordActivity.this, msg, Toast.LENGTH_LONG);
        View toastView = toast.getView();
        TextView toastMessage = (TextView) toastView.findViewById(android.R.id.message);
        toastMessage.setTextSize(18);
        toastMessage.setTextColor(Color.WHITE);
        toastMessage.setGravity(Gravity.CENTER);
        toastMessage.setCompoundDrawablePadding(16);
        toastView.setBackgroundColor(Color.BLACK);
        toast.show();
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(ba_name_det.toString()).setShowAsAction(1);
        return true;
    }

    private void confirmationAlert(){
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
        alertDialogBuilder
                .setMessage("Are you sure you want to change yous password")
                .setCancelable(false)
                .setPositiveButton("Yes",new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                      new submitChangePassword(context).execute();
                    }
                });
        alertDialogBuilder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });

        AlertDialog alertDialog = alertDialogBuilder.create();
        // show it
        alertDialog.show();
    }

    public class submitChangePassword extends AsyncTask<Void, Void, String> {
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_Change_Password_BA;
        public Context context;
        private String status;


        public submitChangePassword(Context context){
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            pd = new ProgressDialog(context);
            pd.setMessage("Loading.Please wait");
            pd.setCancelable(false);
            pd.show();
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(Void... voids) {
            SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            SoapObject soapObject = new SoapObject(NAMESPACE,METHOD);
            soapObject.addProperty("branch",branch_code);
            soapObject.addProperty("imei_no",  Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
            soapObject.addProperty("ba_code",ba_code);
            soapObject.addProperty("old_pass",et_old_pass.getText().toString().trim());
            soapObject.addProperty("new_pass",et_new_pass.getText().toString().trim());
            envelope.dotNet = true;
            envelope.setAddAdornments(false);
            envelope.setOutputSoapObject(soapObject);
            HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
            try {
                httpTransport.call(NAMESPACE+METHOD,envelope);

                if (envelope.bodyIn instanceof SoapObject) {
                    SoapObject result = (SoapObject) envelope.bodyIn;
                    status = result.getProperty(0).toString();
                }
            } catch (IOException e) {
                e.printStackTrace();
            } catch (XmlPullParserException e) {
                e.printStackTrace();
            }
            return status;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);

            pd.dismiss();
            if (status != null) {
                String resultmsz = status.toString();
                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                if (resultmsz.toString().equalsIgnoreCase("SUCCESS")) {
                    alertDialogBuilder.setTitle("Change Password Successfully!");
                    alertDialogBuilder
                            .setMessage("Click OK to Close!")
                            .setCancelable(false)
                            .setNegativeButton("OK",new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            finish();
                                        }
                                    });

                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();
                } else {
                    alertDialogBuilder.setTitle(status);
                    alertDialogBuilder
                            .setMessage("Click Cancel to Close!")
                            .setCancelable(false)
                            .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            dialog.cancel();
                                        }
                                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();
                }
            } else {
                Toast.makeText(context, "Password not upload..Please try again", Toast.LENGTH_SHORT).show();
            }
        }
    }


}
