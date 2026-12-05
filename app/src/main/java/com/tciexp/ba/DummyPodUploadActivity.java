package com.tciexp.ba;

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
import android.provider.MediaStore;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.tcixps.delevery.simplecropimage.CropImage;
import com.tciexp.ba.util.Util;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.MarshalBase64;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 1/7/2019.
 */

public class DummyPodUploadActivity extends AppCompatActivity implements View.OnClickListener {
    private static final String TAG = "DummyPodUploadActivity";
    private ImageView pod;
    private Button upload;
    private Bitmap bitmap;
    private String StringUrl = "";

    public static final int REQUEST_CODE_TAKE_PICTURE = 0x2;
    public static final int REQUEST_CODE_CROP_IMAGE = 0x3;
    public static final int REQUEST_CODE_GALLERY = 0x1;
    public static String TEMP_PHOTO_FILE_NAME;

    static String holddwbno = "testPhoto";
    private File mFileTemp;
    Uri mImageCaptureUri = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dummy_pod_upload);

        StringUrl = Util.TestURL(this);

        initViews();
    }

    private void initViews() {
        pod = (ImageView) findViewById(R.id.image_xps_101);
        upload = (Button) findViewById(R.id.btn_rs_pndbutton101);

        pod.setOnClickListener(this);
        upload.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.image_xps_101:
                takePicture();
                break;

            case R.id.btn_rs_pndbutton101:
//                addpendingImage();\
                if (Util.isNetworkAvailable(this)) {
                    new AsyncTaskUploadRunner(this).execute();
                } else {
                    Util.showAlertMessage(this, "","Please check internet connection", 0);
                }
                break;
        }
    }


    public void takePicture() {
        createImagePath();
        ///	 final Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        ///intent.putExtra(MediaStore.EXTRA_OUTPUT, setImageUri());
        ///startActivityForResult(intent, REQUEST_CAMERA);
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            String state = Environment.getExternalStorageState();
            if (Environment.MEDIA_MOUNTED.equals(state)) {
                Log.e("mFileTemp", mFileTemp.toString());
                if (Build.VERSION_CODES.M < Build.VERSION.SDK_INT) {
                    // If your targetSdkVersion is 24 or higher,
                    // we have to use FileProvider class to give access to the particular file
                    // or folder to make them accessible for other apps
                    mImageCaptureUri = handleFileProviderUri(mFileTemp);
                } else {
                    mImageCaptureUri = Uri.fromFile(mFileTemp);
                }
                //Log.d("mImageCaptureUri", mImageCaptureUri.toString());
            } else {
               // Log.d("Error", mImageCaptureUri.toString());
            }
            intent.putExtra(MediaStore.EXTRA_OUTPUT, mImageCaptureUri);

            //intent.putExtra("return-data", true);
            startActivityForResult(intent, REQUEST_CODE_TAKE_PICTURE);
        } catch (ActivityNotFoundException e) {

            Log.d(TAG, "cannot take picture", e);
        }
    }

    public void createImagePath() {
        String state = Environment.getExternalStorageState();
        TEMP_PHOTO_FILE_NAME = holddwbno + ".jpg";
//        SharedPreferences.Editor editor = customSharedPreference.edit();
//        editor.putString(TEMP_PHOTO_FILE_NAME + "_DC", clickeddc.toString());
//        editor.commit();

        if (Environment.MEDIA_MOUNTED.equals(state)) {
            // File path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);

            File folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/TCIXPS");
            folder.mkdirs();

            // Save the path as a string value
            String extStorageDirectory = folder.toString();

            // Create New file and name it Image2.PNG

            mFileTemp = new File(extStorageDirectory, TEMP_PHOTO_FILE_NAME);
            //mFileTemp = new File(extStorageDirectory, TEMP_PHOTO_FILE_NAME);

            // mFileTemp = new
            // File(Environment.getExternalStorageDirectory().getAbsolutePath()+"/Android/data/"+getApplicationContext().getPackageName()+"/files/Receipt",
            // TEMP_PHOTO_FILE_NAME);
        } else {
            mFileTemp = new File(getFilesDir(), TEMP_PHOTO_FILE_NAME);
            Log.e("Capture", "capture");
        }

        Util.saveStringPreferences(this, "uri", mFileTemp.getPath());
    }

    public Uri handleFileProviderUri(File file) {
        return FileProvider.getUriForFile(this,
                getApplicationContext().getPackageName() + ".tcixps.delevery.provider", file);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.e("onActivityResult", "onActivityResult");
        if (resultCode != RESULT_OK) {
            return;
        } else {
            Log.d("er", "eRRORR MAMS");
        }


        switch (requestCode) {

            case REQUEST_CODE_GALLERY:

                try {

                    InputStream inputStream = getContentResolver().openInputStream(
                            data.getData());
                    FileOutputStream fileOutputStream = new FileOutputStream(
                            mFileTemp);
                    copyStream(inputStream, fileOutputStream);
                    fileOutputStream.close();
                    inputStream.close();
                    startCropImage();

                } catch (Exception e) {

                    Log.e(TAG, "Error while creating temp file", e);
                }

                break;
            case REQUEST_CODE_TAKE_PICTURE:

                startCropImage();
                Log.e("cAMERA", "hELLO cAMERA");
                break;
            case REQUEST_CODE_CROP_IMAGE:
                //Log.e("REQUEST_CODE_CROP_IMAGE", "URI : " + Util.getStringPreferences(this, "uri", ""));
                String path = data.getStringExtra(CropImage.IMAGE_PATH);
                if (path == null) {
                    return;
                }
                //Log.e("CropImage.CROP_IMAGE", "URI : " + Util.getStringPreferences(this, "uri", ""));
                bitmap = BitmapFactory.decodeFile(Util.getStringPreferences(this, "uri", ""));
                pod.setImageBitmap(bitmap);

                String dcPos = Util.getStringPreferences(this, "clickeddc_pos", "");
                if (dcPos.isEmpty()) {
                    finish();
                } else {
//                    dcno.setSelection(Integer.parseInt(dcPos));
                    Log.e("EEE", "hELLO cAMERA");
                }
                break;
        }
    }

    private void addpendingImage() {
        File f = null;
        String state = Environment.getExternalStorageState();

        //savealldata=savealldata.replaceAll("|","~");
        TEMP_PHOTO_FILE_NAME = holddwbno + ".jpg";
//        SharedPreferences.Editor editor = customSharedPreference.edit();
//        editor.putString(TEMP_PHOTO_FILE_NAME, savealldata);
//        editor.putString(TEMP_PHOTO_FILE_NAME + "_DC", clickeddc.toString());
//        editor.commit();

        if (Environment.MEDIA_MOUNTED.equals(state)) {
            // File path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);


            //mFileTemp = new File(extStorageDirectory, TEMP_PHOTO_FILE_NAME);
            try {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                Bitmap largeIcon = BitmapFactory.decodeResource(getResources(), R.drawable.ic_launcher);

                largeIcon.compress(Bitmap.CompressFormat.JPEG, 40, bytes);

                //you can create a new file name "test.jpg" in sdcard folder.
                f = new File(Environment.getExternalStorageDirectory()
                        + "/TCIXPS" + File.separator + TEMP_PHOTO_FILE_NAME);
                f.createNewFile();
                //write the bytes in file
                FileOutputStream fo = new FileOutputStream(f);
                fo.write(bytes.toByteArray());

                // remember close de FileOutput
                fo.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            // mFileTemp = new
            // File(Environment.getExternalStorageDirectory().getAbsolutePath()+"/Android/data/"+getApplicationContext().getPackageName()+"/files/Receipt",
            // TEMP_PHOTO_FILE_NAME);
        } else {
            mFileTemp = new File(getFilesDir(), TEMP_PHOTO_FILE_NAME);
            Log.e("Capture", "capture");
        }

        Util.saveStringPreferences(this, "uri", f.getPath());
    }


    public static void copyStream(InputStream input, OutputStream output)
            throws IOException {

        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = input.read(buffer)) != -1) {
            output.write(buffer, 0, bytesRead);
        }
    }

    private void startCropImage() {

        //Log.e("startCropImage", "URI : " + Util.getStringPreferences(this, "uri", ""));
        Intent intent = new Intent(this, CropImage
                .class);
        intent.putExtra(CropImage.IMAGE_PATH, Util.getStringPreferences(this, "uri", ""));
        intent.putExtra(CropImage.SCALE, true);

        // intent.putExtra("BANAME", ba_rs_name);

        intent.putExtra(CropImage.ASPECT_X, -3);
        intent.putExtra(CropImage.ASPECT_Y, -2);
        //intent.putExtra("return-data", true);
        startActivityForResult(intent, REQUEST_CODE_CROP_IMAGE);
    }

    public class AsyncTaskUploadRunner extends
            AsyncTask<String, String, ArrayList<String>> {

        final String NAMESPACE = "http://tempuri.org/";
        //private final String SOAP_ACTION = "http://www.tempuri.org/BA_TransactionData";
        final String METHOD = MethodsConstants.METHOD_POD_UPLOAD_CHECK;
        public ArrayList<String> values;
        public Context context;
        boolean status = false;
        ProgressDialog dialog;
        String msg;

        public AsyncTaskUploadRunner(Context context) {
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(context);
            dialog.setMessage("File is uploading.. Please wait..");
            dialog.setCancelable(false);
            dialog.show();
        }

        protected ArrayList<String> doInBackground(String... arg0) {
            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                        SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                new MarshalBase64().register(envelop);

                String url = Util.getStringPreferences(context, "url", "");
               // Log.d(TAG, "doInBackground: " + url);

                File file = new File(Util.getStringPreferences(context, "url", ""));

                request.addProperty("image", ImageByte(file));
                request.addProperty("file_name", "A346");

                //Log.e(TAG, request.toString());
                envelop.dotNet = true;
                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(StringUrl);
                httpTransport.call(NAMESPACE + METHOD, envelop);

                if (envelop.bodyIn instanceof SoapObject) {

                    SoapObject result = (SoapObject) envelop.bodyIn;

                    msg = result.getProperty(0).toString();
                    //msg = result.getProperty(0).toString();
                    //Log.d("MSZ", msg.toString());
                    if (msg.equalsIgnoreCase("FILE_UPLOAD_SUCCESS")
                            && file != null) {
                        file.delete();
//			int myNum = 0;
//			  myNum = Integer.parseInt(idno.toString());
//                        handler.delete_byID(holddwbno);
                    }

                    //Log.d("MSZ", msg.toString());
                }

            } catch (IOException e) {

                e.printStackTrace();
            } catch (XmlPullParserException e) {

                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }

            return values;
        }

        protected void onPostExecute(ArrayList<String> result) {
            // TODO Auto-generated method stub
            super.onPostExecute(result);
            if (dialog.isShowing())
                dialog.dismiss();
            if (msg != null) {
                String resultmsz = msg.toString();
                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
                if (resultmsz.toString().equalsIgnoreCase("FILE_UPLOAD_SUCCESS")) {
                    alertDialogBuilder.setTitle("Upload Successfully !");
                    alertDialogBuilder
                            .setMessage("Click OK to Close!")
                            .setCancelable(false)
                            .setNegativeButton("OK",
                                    new DialogInterface.OnClickListener() {

                                        public void onClick(DialogInterface dialog,
                                                            int id) {

                                            DummyPodUploadActivity.this.finish();

                                        }
                                    });

                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();
                    // mediaFile.delete();
                    // mediaFile=null;

                } else {
                    alertDialogBuilder.setTitle("Please Check All Field!All Field Mandatory");
                    alertDialogBuilder
                            .setMessage(resultmsz.toString())
                            .setCancelable(false)
                            .setNegativeButton("Cancel",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int id) {
                                            // if this button is clicked, just close
                                            // the dialog box and do nothing
                                            dialog.cancel();
                                        }
                                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();
                }
            } else {
                Toast.makeText(context, "File not uploaded..Please try again", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public byte[] ImageByte(File file) {

        try {

            FileInputStream inputStreamJpg = new FileInputStream(file);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            // bitmap = decodeFile(bos, 800, 600);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, bos);
            byte[] byteImage = new byte[inputStreamJpg.available()];

            inputStreamJpg.read(byteImage, 0, byteImage.length);

            inputStreamJpg.close();

            return byteImage;
        } catch (Exception ex) {
            return null;
        }
    }
}
