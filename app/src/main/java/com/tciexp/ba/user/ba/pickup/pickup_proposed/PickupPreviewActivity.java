package com.tciexp.ba.user.ba.pickup.pickup_proposed;

import android.app.Activity;
import android.content.Intent;

import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.databinding.PickupPreviewActivityBinding;
import com.tciexp.ba.user.ba.pickup.signature.Signature_pickup;
import com.tciexp.ba.util.Util;

import static com.tciexp.ba.user.ba.pickup.pickup_proposed.PickupProposedActivity.REQ_CAPTURE_SIGN;
import static com.tciexp.ba.user.ba.pickup.signature.Signature_pickup.EXTRAS_IMAGE;

public class PickupPreviewActivity extends Activity {
    private static final String TAG = "PickupPreviewActivity";
    public static final int REQ_PREVIEW_PICKUP = 151;
    private PickupPreviewActivityBinding binding;
    private RelativeLayout rlCustSign;
    private byte[] custSignArr = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.pickup_preview_activity);

        Util.orientationForOreo(this);

        setExtras();
        removeTdsIfNotPaidBasis();
        showIfIsDaccSelected();

        // Cust Signature
        rlCustSign = findViewById(R.id.rl_cust_sign_capture);
        rlCustSign.setOnClickListener(v -> onSignCaptureClick());
    }


    private void onSignCaptureClick() {
        Intent intent = new Intent(this, Signature_pickup.class);
        intent.putExtra("heading", "Supplier Signature");
        startActivityForResult(intent, REQ_CAPTURE_SIGN);
    }

    private void removeTdsIfNotPaidBasis() {
        boolean isPaid = getIntent().getBooleanExtra("isPaid", false);

        // If BASIS !paid; Hide TDS value
        if (!isPaid) {
            binding.llPreviewTds.setVisibility(View.GONE);
            binding.llPreviewReceiveAmt.setVisibility(View.GONE);
        }
    }

    private void showIfIsDaccSelected() {
        boolean isDacc = getIntent().getBooleanExtra("isDacc", false);

        if (!isDacc) {
            binding.llPreviewDacc.setVisibility(View.GONE);
        }
    }

    public void onPreviewOk(View v) {
        Intent returnIntent = new Intent();
        returnIntent.putExtra(EXTRAS_IMAGE, custSignArr);
        setResult(Activity.RESULT_OK, returnIntent);
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_CAPTURE_SIGN && resultCode == RESULT_OK) {
            try {
                byte[] image = data.getByteArrayExtra("image");
                if (image != null) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(image, 0, image.length);
                    Drawable dr = new BitmapDrawable(bitmap);
                    rlCustSign.setBackground(dr);
                    custSignArr = image;
                } else {
//                    Toast.makeText(this, "Image is null", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "An error occured : " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void setExtras() {
        PickupPreviewModel model = (PickupPreviewModel) getIntent().getSerializableExtra("model");
        binding.setModel(model);
    }
}
