package com.tciexp.ba.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.provider.MediaStore;
import android.text.Html;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.user.ba.delivery.Delivery_Data_View_DWS;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.Marshal;
import org.ksoap2.serialization.MarshalBase64;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlSerializer;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Delivery_Token extends AppCompatActivity {

    private EditText dwb_no, token_no, dwb1, dwb2;
    private Button btn_chk_dwb, sub_token, btn1, btn2, btn3;
    private ImageView img_1, img_2, img_3;
    private static final int REQUEST_IMAGE_CAPTURE_1 = 1;
    private static final int REQUEST_IMAGE_CAPTURE_2 = 2;
    private static final int REQUEST_IMAGE_CAPTURE_3 = 3;
    private Bitmap bitmap1, bitmap2, bitmap3;
    TextView txt_tokken;
    RadioGroup bkgInvgrp;
    LinearLayout linearradio;
    private String InvFlag = "";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(R.style.IncompatibleTheme);
        setContentView(R.layout.activity_delivery_token);
        dwb_no = findViewById(R.id.Dwb_appoint_1);
        dwb1 = findViewById(R.id.Dwb_appoint_2);
        dwb2 = findViewById(R.id.Dwb_appoint_3);
        token_no = findViewById(R.id.token_no_1);
        btn_chk_dwb = findViewById(R.id.chk_dwb);
        sub_token = findViewById(R.id.token_submit);
        img_1 = findViewById(R.id.img_1);
        img_2 = findViewById(R.id.img_2);
        img_3 = findViewById(R.id.img_3);
        txt_tokken = findViewById(R.id.txt_tokken);
        linearradio = findViewById(R.id.linearradio);

        bkgInvgrp = findViewById(R.id.BkgInv);

        img_1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                dispatchTakePictureIntent(REQUEST_IMAGE_CAPTURE_1);
            }
        });

        img_2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dispatchTakePictureIntent(REQUEST_IMAGE_CAPTURE_2);
            }
        });

        img_3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dispatchTakePictureIntent(REQUEST_IMAGE_CAPTURE_3);
            }
        });


        bkgInvgrp.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.bkg) {
                    InvFlag = "INV";
//                    img_1.setVisibility(View.VISIBLE);
                    txt_tokken.setVisibility(View.GONE);
                    dwb1.setVisibility(View.GONE);
                    dwb2.setVisibility(View.GONE);
                } else if (checkedId == R.id.dly) {
                    InvFlag = "";
                    img_1.setVisibility(View.GONE);
                    txt_tokken.setVisibility(View.VISIBLE);
                }
            }
        });


        btn_chk_dwb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ArrayList<String> dwbNumbers = new ArrayList<>();
                for (int i = 1; i <= 3; i++) {
                    // Generate the resource ID for the EditText dynamically
                    int resID = getResources().getIdentifier("Dwb_appoint_" + i, "id", getPackageName());
                    EditText dwbEditText = findViewById(resID);
                    if (dwbEditText == null) {
                        Log.e("NullEditText", "EditText with ID Dwb_appoint_" + i + " not found.");
                        continue; // Skip to the next iteration if the EditText is null
                    }
                    String dwbNumber = dwbEditText.getText().toString();
                    if (!dwbNumber.isEmpty()) {
                        dwbNumbers.add(dwbNumber);
                    }
                }
                if (!dwbNumbers.isEmpty()) {
                    new CheckDwbNo(Delivery_Token.this, dwbNumbers, InvFlag).execute();
                } else {
                    Toast.makeText(Delivery_Token.this, "Please Enter DWB numbers...", Toast.LENGTH_SHORT).show();
                }
            }
        });

        sub_token.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                List<DwbTokenPair> dwbTokenPairs = new ArrayList<>();

                for (int i = 1; i <= 3; i++) {
                    int dwbResID = getResources().getIdentifier("Dwb_appoint_" + i, "id", getPackageName());
                    EditText dwbEditText = findViewById(dwbResID);

                    int tokenResID = getResources().getIdentifier("token_no_" + i, "id", getPackageName());
                    EditText tokenEditText = findViewById(tokenResID);

                    if (dwbEditText != null && tokenEditText != null) {
                        String dwbNumber = dwbEditText.getText().toString();
                        String tokenNumber = tokenEditText.getText().toString();

                        Bitmap image = null;
                        switch (i) {
                            case 1: image = bitmap1; break;
                            case 2: image = bitmap2; break;
                            case 3: image = bitmap3; break;
                        }

                        if (bkgInvgrp.getCheckedRadioButtonId() == R.id.bkg) {
                            // For booking, only DWB + Image, ignore token
                            dwbTokenPairs.add(new DwbTokenPair(dwbNumber, "", image));
                        } else {
                            if (!dwbNumber.isEmpty() && !tokenNumber.isEmpty()) {
                                dwbTokenPairs.add(new DwbTokenPair(dwbNumber, tokenNumber, image));
                            }
                        }
                    }
                }

                //  Condition: If booking radio button is selected
                if (bkgInvgrp.getCheckedRadioButtonId() == R.id.bkg) {
                    callBookingMethod(dwbTokenPairs);
                } else {
                    if (!dwbTokenPairs.isEmpty()) {
                        new SaveTokenNo(Delivery_Token.this, dwbTokenPairs, InvFlag.toString()).execute();
                    } else {
                        Toast.makeText(Delivery_Token.this, "No valid DWB and Token numbers to save", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private void callBookingMethod(List<DwbTokenPair> dwbTokenPairs) {
        // Your booking-specific logic here
        Toast.makeText(this, "Booking method called", Toast.LENGTH_SHORT).show();
        new SaveTokenNo(this, dwbTokenPairs, InvFlag.toString()).execute();
    }


    private File convertBitmapToFile(Bitmap bitmap, String filename) throws IOException {
        File file = new File(getCacheDir(), filename);
        file.createNewFile();

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 0 /*ignored for PNG*/, bos);
        byte[] bitmapData = bos.toByteArray();

        FileOutputStream fos = new FileOutputStream(file);
        fos.write(bitmapData);
        fos.flush();
        fos.close();

        return file;
    }

    private void dispatchTakePictureIntent(int requestCode) {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, requestCode);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            Bundle extras = data.getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");
            switch (requestCode) {
                case REQUEST_IMAGE_CAPTURE_1:
                    img_1.setImageBitmap(imageBitmap);
                    bitmap1 = imageBitmap;
                    break;
                case REQUEST_IMAGE_CAPTURE_2:
                    img_2.setImageBitmap(imageBitmap);
                    bitmap2 = imageBitmap;
                    break;
                case REQUEST_IMAGE_CAPTURE_3:
                    img_3.setImageBitmap(imageBitmap);
                    bitmap3 = imageBitmap;
                    break;
            }
        }
    }

    public class DwbTokenPair {
        private String dwbNo;
        private String tokenNo;
        private Bitmap image;

        public DwbTokenPair(String dwbNo, String tokenNo, Bitmap image) {
            this.dwbNo = dwbNo;
            this.tokenNo = tokenNo;
            this.image = image;
        }

        public String getDwbNo() {
            return dwbNo;
        }

        public String getTokenNo() {
            return tokenNo;
        }

        public Bitmap getImage() {
            return image;
        }

        public File getImageFile(Context context) {
            if (image == null) {
                // No image available, just return null
                return null;
            }

            File file = new File(context.getCacheDir(),
                    "image_" + (tokenNo != null ? tokenNo : System.currentTimeMillis()) + ".png");

            try (FileOutputStream fos = new FileOutputStream(file)) {
                boolean success = image.compress(Bitmap.CompressFormat.PNG, 100, fos);
                fos.flush();

                if (!success) {
                    // If compress failed, delete file
                    file.delete();
                    return null;
                }
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }

            return file;
        }
    }


    /*public byte[] ImageByte(File imageFile) throws IOException {
        FileInputStream fis = new FileInputStream(imageFile);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = fis.read(buffer)) != -1) {
            bos.write(buffer, 0, bytesRead);
        }
        fis.close();
        return bos.toByteArray();
    }*/


    public class CheckDwbNo extends AsyncTask<Void, Void, String> {
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_DWB_APPOINTMENT;
        public Context context;
        private ProgressDialog pDialog;
        private String status;
        private String branch, baCode, dwbNO;
        private ArrayList<String> dwbNumbers;
        private String Inv;

        public CheckDwbNo(Context context, ArrayList<String> dwbNumbers, String INV) {
            this.context = context;
            this.dwbNumbers = dwbNumbers;
            this.Inv = INV;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pDialog = new ProgressDialog(context);
            pDialog.setMessage("Please wait...");
            pDialog.setCancelable(false);
            pDialog.show();

        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                SoapObject soapObject = new SoapObject(NAMESPACE, METHOD);
                SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                // Add properties to the soapObject
                soapObject.addProperty("DLY_branch", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
                soapObject.addProperty("ba_code", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));
                soapObject.addProperty("DWBNO", TextUtils.join(",", dwbNumbers));
                soapObject.addProperty("INV", Inv);

                Log.d("CREATED PARA", soapObject.toString());
                envelope.dotNet = true;
                envelope.setAddAdornments(false);
                envelope.setOutputSoapObject(soapObject);
//            Log.d("MySoap", envelope.bodyOut.toString());
                HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
                httpTransport.call(NAMESPACE + METHOD, envelope);

                if (envelope.bodyIn instanceof SoapObject) {
                    SoapObject result = (SoapObject) envelope.bodyIn;
                    Log.d("MyResult", result.toString());
                    status = result.getProperty(0).toString();
                } else {
                    status = "No valid response received.";
                }
            } catch (IOException e) {
                e.printStackTrace();
                status = "IOException: " + e.getMessage();
                Log.d("myexception1", status.toString());
            } catch (XmlPullParserException e) {
                e.printStackTrace();
                status = "XmlPullParserException: " + e.getMessage();
                Log.d("myexception2", status.toString());

            } catch (Exception e) {
                e.printStackTrace();
                status = "Exception: " + e.getMessage();
                Log.d("myexception3", status.toString());

            }
            return status;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);

            if (pDialog != null && pDialog.isShowing()) {
                pDialog.dismiss();
            }

            if (s != null && !s.isEmpty()) {
                // Extract only the DWB result part safely
                if (s.contains("DWB_DLY_CHECKResult=")) {
                    s = s.substring(s.indexOf("DWB_DLY_CHECKResult=") + "DWB_DLY_CHECKResult=".length());
                    s = s.replace(";", "").replace("}", "").trim();
                }

                // Now s = "414000004596"
                Log.d("ParsedResponse", "Cleaned response: " + s);

                // Proceed with your logic
                String[] responses = s.split(",");
                Map<String, String> dwbStatusMap = new HashMap<>();

                for (String response : responses) {
                    String[] parts = response.split("-");
                    if (parts.length == 2) {
                        dwbStatusMap.put(parts[0], parts[1]);
                    }
                }

                // Now handle your EditText logic
                Set<String> shownToastForDWBs = new HashSet<>();

                for (int i = 1; i <= 3; i++) {
                    int dwbResID = getResources().getIdentifier("Dwb_appoint_" + i, "id", getPackageName());
                    EditText dwbEditText = findViewById(dwbResID);

                    if (dwbEditText != null) {
                        String dwbNumber = dwbEditText.getText().toString();
                        int tokenResID = getResources().getIdentifier("token_no_" + i, "id", getPackageName());
                        EditText tokenEditText = findViewById(tokenResID);
                        int imgButtonResID = getResources().getIdentifier("img_" + i, "id", getPackageName());
                        ImageView imgViewButton = findViewById(imgButtonResID);

                        if (tokenEditText != null) {
                            // ✅ Handle single value match case
                            if (s.equals(dwbNumber) || dwbStatusMap.containsKey(dwbNumber)) {
//                                tokenEditText.setHint("Enter token no");
//                                tokenEditText.setVisibility(View.VISIBLE);
                                imgViewButton.setVisibility(View.VISIBLE);
                            } else {
                                tokenEditText.setText("");
                                tokenEditText.setVisibility(View.GONE);

                                /*if (!shownToastForDWBs.contains(dwbNumber)) {
                                    String deliveredText = dwbNumber + " - This DWB No Has Been Delivered or Invalid";
                                    String formattedText = "<big><font color='red'><b>" + deliveredText + "</b></font></big>";
                                    showLongToast(context, formattedText, 10000);
                                    shownToastForDWBs.add(dwbNumber);
                                }*/
                            }
                        }
                    }
                }
            }

        }

    }

    public void showLongToast(Context context, String message, int duration) {
        final Toast toast = Toast.makeText(context, Html.fromHtml(message), Toast.LENGTH_LONG);

        // Calculate the number of times to show the Toast
        final int toastDurationInMillis = 3500; // Toast.LENGTH_LONG duration in milliseconds
        final int repeatCount = duration / toastDurationInMillis;

        new CountDownTimer(duration, toastDurationInMillis) {
            public void onTick(long millisUntilFinished) {
                toast.show();
            }

            public void onFinish() {
                toast.cancel();
            }
        }.start();
    }


    public class SaveTokenNo extends AsyncTask<Void, Void, String> {

        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_SAVE_TOKEN_NUM;
        public Context context;
        private String status;
        private String response = null;
        private ProgressDialog pDialog;
        private List<DwbTokenPair> dwbTokenPairs;
        private String INV;
        private Delivery_Data_View_DWS accessMethod;

        public SaveTokenNo(Context context, List<DwbTokenPair> dwbTokenPairs, String inv) {
            this.context = context;
            this.dwbTokenPairs = dwbTokenPairs;
            this.INV = inv;
            this.accessMethod = new Delivery_Data_View_DWS();
        }


        @Override
        protected String doInBackground(Void... voids) {
            SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            SoapObject request = new SoapObject(NAMESPACE, METHOD);

            new MarshalByte().register(envelope);

            for (DwbTokenPair pair : dwbTokenPairs) {
                File imgFile = pair.getImageFile(context);

                if (imgFile != null) {
                    byte[] byteArray = accessMethod.ImageByte(imgFile);

                    if (byteArray != null && byteArray.length > 0) {
                        String base64Encoded = Base64.encodeToString(byteArray, Base64.NO_WRAP);

                        request.addProperty("DWB", pair.getDwbNo());
                        request.addProperty("Token", pair.getTokenNo());
                        request.addProperty("Token_Image", base64Encoded);
                    } else {
                        Log.w("SaveTokenNo", "Skipping " + pair.getDwbNo() + " → empty byteArray");
                    }
                } else {
                    Log.w("SaveTokenNo", "Skipping " + pair.getDwbNo() + " → no image file");
                }
            }

            // Extra properties
            request.addProperty("DLY_branch", Util.getStringPreferences(context, Util.PREFS_SESSION_BRANCH_CODE, ""));
            request.addProperty("ba_code", Util.getStringPreferences(context, Util.PREFS_SESSION_BA_CODE, ""));
            request.addProperty("INV", INV);

            envelope.dotNet = true;
            envelope.setOutputSoapObject(request);

            Log.d("SOAP Request", request.toString());

            HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(context));
            try {
                httpTransport.debug = true;
                httpTransport.call(NAMESPACE + METHOD, envelope);

                Log.d("SOAP Request Dump", httpTransport.requestDump);
                Log.d("SOAP Response Dump", httpTransport.responseDump);

                if (envelope.bodyIn instanceof SoapObject) {
                    SoapObject resultSoap = (SoapObject) envelope.bodyIn;
                    response = resultSoap.getProperty(0).toString();
                    Log.d("SOAP Response", response);
                } else {
                    response = "No valid response received.";
                    Log.d("SOAP Error", response);
                }
            } catch (XmlPullParserException | IOException e) {
                e.printStackTrace();
                response = e.getMessage();
                Log.e("SOAP Error", response);
            }

            return response;
        }



        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if (pDialog != null && pDialog.isShowing()) {
                pDialog.dismiss();
            }
            try {
                // Check if the response contains "SUCCESS|"
                if (s != null && s.contains("SUCCESS|")) {
                    // Show a success dialog
                    showSuccessDialog();
                } else {
                    // Show an error dialog
                    showErrorDialog();
                }
            } catch (Exception e) {
                e.printStackTrace();
                // Handle any other exceptions
                showErrorDialog();
            }
        }

        private void resetValues() {
            // Reset the list of token pairs

            for (int i = 1; i <= 3; i++) {

                int tokenResID = getResources().getIdentifier("token_no_" + i, "id", getPackageName());
                EditText tokenEditText = findViewById(tokenResID);

                int imgButtonResID = getResources().getIdentifier("img_" + i, "id", getPackageName());
                ImageView imgViewButton = findViewById(imgButtonResID);

                tokenEditText.setText("");
                tokenEditText.setVisibility(View.GONE);
                imgViewButton.setImageDrawable(null);
                imgViewButton.setVisibility(View.GONE);

            }
        }

        private void showErrorDialog() {
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
            alertDialogBuilder.setTitle("Error");
            alertDialogBuilder
                    .setMessage("Failed to submit token numbers.")
                    .setCancelable(false)
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.dismiss();
                        }
                    });

            AlertDialog alertDialog = alertDialogBuilder.create();
            alertDialog.show();
        }

        private void showSuccessDialog() {
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
            alertDialogBuilder.setTitle("Success");
            alertDialogBuilder.setMessage("Token No submitted successfully!").setCancelable(false).setPositiveButton("OK", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int id) {
                    dialog.dismiss();
                    resetValues();
                }
            });

            AlertDialog alertDialog = alertDialogBuilder.create();
            alertDialog.show();
        }

    }


    public class MarshalByte implements Marshal {

        @Override
        public Object readInstance(XmlPullParser parser, String namespace, String name, PropertyInfo expected) throws IOException, XmlPullParserException {
            String value = parser.nextText();
            return Base64.decode(value, Base64.DEFAULT);
        }

        @Override
        public void register(SoapSerializationEnvelope envelope) {
            envelope.addMapping(envelope.xsd, "base64Binary", byte[].class, this);
        }

        @Override
        public void writeInstance(XmlSerializer writer, Object obj) throws IOException {
            byte[] bytes = (byte[]) obj;
            writer.text(Base64.encodeToString(bytes, Base64.NO_WRAP));
        }
    }


}