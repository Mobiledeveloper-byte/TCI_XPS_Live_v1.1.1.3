package com.tciexp.ba.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.tcixps.delevery.simplecropimage.CropImage;
import com.tciexp.ba.user.ba.delivery.Delivery_Data_View_DWS;
import com.tciexp.ba.util.Util;

import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.MarshalBase64;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import static android.text.TextUtils.isEmpty;

public class DamageDocketEntryActivity extends AppCompatActivity {
    private TextInputEditText et_dwb_no,et_bkg_branch,et_bkg_date,et_dly_stn,et_charge_wt,et_total_packet,et_invoice_value,et_damage_packet,et_damage_invoice_value;
    private Toolbar myToolbar;
    private TextView tv_image_file_attach;
    private Button submit_damage_docket;
    private File mFileTemp;
    private static final int CAMERA_REQUEST = 1888;
    private ImageView imagePreView;
    public static final int REQUEST_CODE_CROP_IMAGE = 0x3;
    Uri damageImageUri;
    private Context context;
    private String Message = "", BKG_BRN = "", BRG_DATE = "", DLY_BRN = "", CHG_WGT = "", TOT_PKGS = "", INV_VALUE = "",BKG_BA="",DMG_PKT="",DMG_VALUE="";
    private String branch_code,ba_code;
    private  String imgPath = "";
    private static ProgressDialog pd = null;
    Delivery_Data_View_DWS accessMethod = new Delivery_Data_View_DWS();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_damage_docket_entry);
        inits();
        setAction();

    }
    private void inits(){
        context = DamageDocketEntryActivity.this;
        myToolbar = (Toolbar) findViewById(R.id.my_toolbar);
        myToolbar.setTitle(R.string.DamageDocketEntry);
        setSupportActionBar(myToolbar);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);


        et_dwb_no = (TextInputEditText)findViewById(R.id.et_dwb_no);
        et_bkg_branch = (TextInputEditText)findViewById(R.id.et_bkg_branch);
        et_bkg_date = (TextInputEditText)findViewById(R.id.et_bkg_date);
        et_dly_stn = (TextInputEditText)findViewById(R.id.et_dly_stn);
        et_charge_wt = (TextInputEditText)findViewById(R.id.et_charge_wt);
        et_total_packet = (TextInputEditText)findViewById(R.id.et_total_packet);
        et_invoice_value = (TextInputEditText)findViewById(R.id.et_invoice_value);
        et_damage_packet = (TextInputEditText)findViewById(R.id.et_damage_packet);
        et_damage_invoice_value = (TextInputEditText)findViewById(R.id.et_damage_invoice_value);
        tv_image_file_attach = (TextView)findViewById(R.id.tv_image_file_attach);
        imagePreView = (ImageView)findViewById(R.id.imagePreView);
        submit_damage_docket = (Button)findViewById(R.id.submit_damage_docket);
    }

    private void setAction(){

        Intent intent = getIntent();
        branch_code = intent.getExtras().getString("brnch_cde");
        ba_code = intent.getExtras().getString("BA_CODE_dt");


        tv_image_file_attach.setOnClickListener(view ->attachFile());

        myToolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        et_dwb_no.setOnKeyListener(new View.OnKeyListener()
        {
            public boolean onKey(View v, int keyCode, KeyEvent event)
            {
                if (event.getAction() == KeyEvent.ACTION_DOWN)
                {
                    switch (keyCode)
                    {
                        case KeyEvent.KEYCODE_ENTER:
                            new GetDwbWiseData(DamageDocketEntryActivity.this).execute();
                            return true;
                        default:
                            break;
                    }
                }
                return false;
            }
        });

        /*et_dwb_no.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if(et_dwb_no.length()>=9) {
                    new GetDwbWiseData(DamageDocketEntryActivity.this).execute();
                }else {
                    setEditTextDataFromAPI("False");
                    Util.customToastView(context,"Docket no enter properly!");
                }
            }
        });*/

        et_bkg_branch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(et_dwb_no.length()>=9) {
                    new GetDwbWiseData(DamageDocketEntryActivity.this).execute();
                }else {
                    setEditTextDataFromAPI("False");
                    Util.customToastView(context,"Docket no is not allowed!");
                }
            }
        });
        submit_damage_docket.setOnClickListener(view -> submitDamageDocketData());

    }

    private void setEditTextDataFromAPI(String flag){
        if(flag.equals("success")){
            et_bkg_branch.setText(BKG_BRN);
            et_bkg_branch.setFocusable(true);
            et_bkg_date.setText(BRG_DATE);
            et_bkg_date.setFocusable(true);
            et_dly_stn.setText(DLY_BRN);
            et_charge_wt.setText(CHG_WGT);
            et_total_packet.setText(TOT_PKGS);
            et_invoice_value.setText(INV_VALUE);
        }else {
            et_bkg_branch.setText("");
            et_bkg_date.setText("");
            et_dly_stn.setText("");
            et_charge_wt.setText("");
            et_total_packet.setText("");
            et_invoice_value.setText("");
            et_damage_packet.setText("");
            imgPath=null;
            imgPath="";
            imagePreView.setImageBitmap(null);
            //imagePreView.setVisibility(View.GONE);
        }
    }

    private void attachFile(){
        createImagePath();
        Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            String state = Environment.getExternalStorageState();
            if (Environment.MEDIA_MOUNTED.equals(state)) {
                if (Build.VERSION_CODES.M < Build.VERSION.SDK_INT) {

                    damageImageUri = accessMethod.handleFileProviderUri(context,mFileTemp);
                } else {
                    damageImageUri = Uri.fromFile(mFileTemp);
                }
            }
            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, damageImageUri);
            startActivityForResult(cameraIntent, CAMERA_REQUEST);
        } catch (ActivityNotFoundException e) {
            Log.d("Tag", "cannot take picture", e);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data)
    {
        if (requestCode == CAMERA_REQUEST && resultCode == Activity.RESULT_OK)
        {
          startCropImage();
        }else if(requestCode == REQUEST_CODE_CROP_IMAGE && resultCode == Activity.RESULT_OK){
           imgPath = data.getStringExtra(CropImage.IMAGE_PATH);
            File file1 = new File(imgPath);
            Bitmap bitmap = BitmapFactory.decodeFile(file1.getPath());
            imagePreView.setVisibility(View.VISIBLE);
            imagePreView.setImageBitmap(bitmap);

        }
    }

    private void startCropImage() {
        Intent intent = new Intent(this, CropImage.class);
        intent.putExtra(CropImage.IMAGE_PATH, Util.getStringPreferences(context, "uri", ""));
        intent.putExtra(CropImage.SCALE, true);
        intent.putExtra(CropImage.ASPECT_X, -3);
        intent.putExtra(CropImage.ASPECT_Y, -2);
        startActivityForResult(intent, REQUEST_CODE_CROP_IMAGE);
    }

    public void createImagePath() {
        String state = Environment.getExternalStorageState();
        String TEMP_PHOTO_FILE_NAME = et_dwb_no.getText().toString()+"_damageImage.jpg";
        if (Environment.MEDIA_MOUNTED.equals(state)) {
            File folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/TCIXPS");
            if (!folder.exists()) {
                folder.mkdirs();
            }
            // Save the path as a string value
            String extStorageDirectory = folder.toString();
            mFileTemp = new File(extStorageDirectory, TEMP_PHOTO_FILE_NAME);
        } else {
            mFileTemp = new File(getFilesDir(), TEMP_PHOTO_FILE_NAME);
            Log.e("Capture", "capture");
        }
        Util.saveStringPreferences(this, "uri", mFileTemp.getPath());
    }

    private void submitDamageDocketData(){
        if(validation()){
            submit_damage_docket.setEnabled(false);
            new submitDamageDocketData(DamageDocketEntryActivity.this).execute();
        }
    }

    private boolean validation(){
        if(isEmpty(et_dwb_no.getText().toString().trim()) ||
           isEmpty(et_bkg_branch.getText().toString().trim()) ||
            isEmpty(et_bkg_date.getText().toString().trim()) ||
            isEmpty(et_charge_wt.getText().toString().trim()) ||
            isEmpty(et_damage_packet.getText().toString().trim()) ||
            isEmpty(et_dly_stn.getText().toString().trim()) ||
            isEmpty(et_invoice_value.getText().toString().trim()) ||
            isEmpty(et_total_packet.getText().toString().trim()) ){
            Util.customToastView(this,"All fields are mandatory!");
            return false;
        }else if(imgPath.equals("") || imgPath==null){
            Util.customToastView(this,"Image attach mandatory!");
            return false;
        }else {
            return true;
        }
    }

    public void deleteRecursive(File fileOrDirectory) {
        if (fileOrDirectory.isDirectory()) {
            for (File child : fileOrDirectory.listFiles()) {
                deleteRecursive(child);
            }
        }
        fileOrDirectory.delete();
    }

    //get docket wise data
    public class GetDwbWiseData extends AsyncTask<String, String, ArrayList<String>>{
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_DAMAGE_DOCKET_INFO;
        public String responce;
        public Context context;
        public ArrayList<String> values;
        public ProgressDialog dialog;
       // 493406922, 493407294
        //Damage_Info{imei_no=9f823c3915712f98; sim_no=9f823c3915712f98;
        //dwb_no=493406922; dlybrn=XBPL; dlyba=BA01074; bkgbrn=XGGB; bkg_ba=A47A; user_type=B; }


        public GetDwbWiseData(Context context){
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
            String StringUrl = Util.TestURL(context);
        }

        @Override
        protected ArrayList<String> doInBackground(String... strings) {

            SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            SoapObject request = new SoapObject(NAMESPACE, METHOD);
            request.addProperty("imei_no", Util.getStringPreferences(context, Util.PREFS_IMEI, ""));
            request.addProperty("sim_no", Util.getStringPreferences(context, Util.PREFS_SIMID, ""));
            request.addProperty("dwb_no",et_dwb_no.getText().toString().trim());
            request.addProperty("dlybrn",branch_code);
            request.addProperty("dlyba",ba_code);
            request.addProperty("bkgbrn",Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));
            request.addProperty("bkg_ba",Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE_PICKUP, ""));
            request.addProperty("user_type",Util.getStringPreferences(context, Util.PREFS_SESSION_USER_TYPE, ""));

            envelope.dotNet = true;
            envelope.setAddAdornments(false);
            envelope.setOutputSoapObject(request);
            HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
            try {
                httpTransport.call(NAMESPACE + METHOD, envelope);

                SoapPrimitive response = (SoapPrimitive) envelope.getResponse();
                Log.d("DamageDocket", response.toString());
                responce = response.toString();
            } catch (IOException e) {
                e.printStackTrace();
            } catch (XmlPullParserException e) {
                e.printStackTrace();
            }
            return values;
        }

        @Override
        protected void onPostExecute(ArrayList<String> strings) {
            super.onPostExecute(strings);
            dialog.dismiss();

            if(responce != null){
                try{
                    JSONObject jsonObj = new JSONObject(responce);
                    Message = jsonObj.getString("MESSAGE");
                    BKG_BRN = jsonObj.getString("BKG_BRN");
                    BRG_DATE = jsonObj.getString("BRG_DATE");
                    DLY_BRN = jsonObj.getString("DLY_BRN");
                    CHG_WGT = jsonObj.getString("CHG_WGT");
                    TOT_PKGS = jsonObj.getString("TOT_PKGS");
                    INV_VALUE = jsonObj.getString("INV_VALUE");
                    BKG_BA = jsonObj.getString("BKG_BA");
                    DMG_PKT = jsonObj.getString("DMG_PKT");
                    DMG_VALUE = jsonObj.getString("DMG_VALUE");


                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                    if (Message.toString().equalsIgnoreCase("OK")) {
                        setEditTextDataFromAPI("success");
                    } else {
                        alertDialogBuilder.setTitle("Please try again..");
                        alertDialogBuilder
                                .setMessage(et_dwb_no.getText().toString().trim()+" "+ Message)
                                .setCancelable(false)
                                .setNegativeButton("Ok", new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int id) {
                                        setEditTextDataFromAPI("False");
                                        dialog.cancel();
                                    }
                                });
                        AlertDialog alertDialog = alertDialogBuilder.create();
                        // show it
                        alertDialog.show();
                    }

                }catch (Exception e){

                }
            }else {
                Toast.makeText(context, "Damage Docket not find, Please try again....", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // submit damage docket data
    public class submitDamageDocketData extends AsyncTask<Void, Void, String> {
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_DAMAGE_DOCKET_INFO_SUBMIT;
        public Context context;
        private String status;
        String resultstickersubmit[];


        public submitDamageDocketData(Context context){
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            pd = new ProgressDialog(context);
            pd.setMessage("Loading..Please wait..");
            pd.setCancelable(false);
            pd.show();
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(Void... voids) {
            File file = new File(Util.getStringPreferences(context, "uri", ""));
            SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            SoapObject soapObject = new SoapObject(NAMESPACE,METHOD);
            new MarshalBase64().register(envelope);
            soapObject.addProperty("dlybrn",branch_code);
            soapObject.addProperty("dlyba",ba_code);
            soapObject.addProperty("dwb_no",et_dwb_no.getText().toString().trim());
            soapObject.addProperty("bkg_date",et_bkg_date.getText().toString().trim());
            soapObject.addProperty("bkg_brn",et_bkg_branch.getText().toString().trim());
            soapObject.addProperty("tot_pkt",et_total_packet.getText().toString().trim());
            soapObject.addProperty("inv_value",et_invoice_value.getText().toString().trim());
            soapObject.addProperty("damage_pkt",et_damage_packet.getText().toString().trim());
            soapObject.addProperty("damage_value","0");
            soapObject.addProperty("image",accessMethod.ImageByte(file));

            envelope.dotNet = true;
            envelope.setAddAdornments(false);
            envelope.setOutputSoapObject(soapObject);
            HttpTransportSE  httpTransport = new HttpTransportSE(Util.TestURL(context));
            httpTransport.debug = true;
            try {
                httpTransport.call(NAMESPACE+METHOD,envelope);
                SoapObject resultSoap = (SoapObject) envelope.bodyIn;
                resultstickersubmit = resultSoap.getProperty(0).toString().split("\\|");

            } catch (IOException e) {
                submit_damage_docket.setEnabled(true);
                e.printStackTrace();
            } catch (XmlPullParserException e) {
                submit_damage_docket.setEnabled(true);
                e.printStackTrace();
            }
            return status;
        }
        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            pd.dismiss();
            try{
                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                if (resultstickersubmit[0].equalsIgnoreCase("SUCCESS")) {
                    alertDialogBuilder.setTitle("Damage Data upload Successfully!");
                    alertDialogBuilder
                            .setMessage("Click OK to Close!")
                            .setCancelable(false)
                            .setNegativeButton("OK",new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    deleteRecursive(mFileTemp);
                                    finish();
                                }
                            });

                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();
                } else {
                    alertDialogBuilder.setTitle(resultstickersubmit[0].toString());
                    alertDialogBuilder
                            .setMessage("Click Cancel to Close!")
                            .setCancelable(false)
                            .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    submit_damage_docket.setEnabled(true);
                                    dialog.cancel();
                                }
                            });
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();
                }
            }catch (Exception e){
                Log.d("Exp", e.toString());
            }
        }
    }
    @Override
    protected void onStart() {
        super.onStart();
        // check login date
        Handler handler=new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if(Util.checkLoginSession(DamageDocketEntryActivity.this)){
                    return;
                }
            }
        },1000);

    }



}
