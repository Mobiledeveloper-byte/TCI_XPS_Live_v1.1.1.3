package com.tciexp.ba.user.ba.pickup.signature;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.tciexp.ba.R;

public class SignatureCaptureActivity extends AppCompatActivity {
    private static final int REQ_CAPTURE_SIGN = 10;
    private RelativeLayout rlSupSignature;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signature_capture_activity);

        rlSupSignature = findViewById(R.id.rl_user_sign_img);
    }

    public void captureSign(View v) {
        Intent intent = new Intent(this, Signature_pickup.class);
        intent.putExtra("heading", "Supplier Signature");
        startActivityForResult(intent, REQ_CAPTURE_SIGN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_CAPTURE_SIGN && resultCode == RESULT_OK) {
            try {
                byte[] image = data.getByteArrayExtra("image");
                if (image != null) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(image, 0, image.length);
                    Drawable dr = new BitmapDrawable(bitmap);
                    rlSupSignature.setBackground(dr);
                } else {
                    Toast.makeText(this, "Image is null", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "An error occured : " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }

    }
}
