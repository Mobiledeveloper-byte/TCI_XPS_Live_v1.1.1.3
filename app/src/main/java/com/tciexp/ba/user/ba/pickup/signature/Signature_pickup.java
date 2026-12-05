package com.tciexp.ba.user.ba.pickup.signature;

import android.app.Activity;
import android.content.Intent;
import android.gesture.GestureOverlayView;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.tciexp.ba.R;

import java.io.ByteArrayOutputStream;


public class Signature_pickup extends AppCompatActivity {
    public static final String EXTRAS_IMAGE = "image";
    private Button button_save;
    private GestureOverlayView gesture;
    String imagepath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signature_pickup);

        try {
            String strHeading = getIntent().getStringExtra("heading");
            getActionBar().setTitle(strHeading);
        } catch (Exception e) {
            e.printStackTrace();
        }
        gesture = (GestureOverlayView) findViewById(R.id.gestures);
        button_save = (Button) findViewById(R.id.save_button);

        button_save.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View arg0) {
                try {
                    gesture.setDrawingCacheEnabled(true);
                    Bitmap gestureImg = Bitmap.createBitmap(gesture.getDrawingCache());
                  /*  Bitmap gestureImg = gesture.getGesture().toBitmap(100, 100,
                            8, Color.BLACK);*/

                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    gestureImg.compress(Bitmap.CompressFormat.PNG, 100, bos);
                    byte[] bArray = bos.toByteArray();



/*                    FileOutputStream outStream = null;
                    try {
                        File sdCard = Environment.getExternalStorageDirectory();
                        File dir = new File(sdCard.getAbsolutePath() + "/TCI-SCS");
                        dir.mkdirs();

                        String fileName = String.format("%d.jpg", System.currentTimeMillis());
                        File outFile = new File(dir, fileName);
                        outStream = new FileOutputStream(outFile);
                        imagepath = outFile.getAbsolutePath();
                        //finalData = rotateImage(90,bitmap);
                        outStream.write(bArray);
                        outStream.flush();
                        outStream.close();


                    }catch (Exception e)
                    {
                        e.printStackTrace();
                    }*/


                    Intent returnIntent = new Intent();
                    returnIntent.putExtra(EXTRAS_IMAGE, bArray);
//                    returnIntent.putExtra("path",imagepath);
                    setResult(Activity.RESULT_OK, returnIntent);
                    finish();

                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(Signature_pickup.this, "No draw on the string",
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }

}