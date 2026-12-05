package com.tciexp.ba.user.ba.day_activity;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;

import com.tciexp.ba.R;
import com.tciexp.ba.databinding.StartDayActivityBinding;
import com.tciexp.ba.user.ba.geo.GeofenceModel;
import com.tciexp.ba.user.ba.geo.GeofencingHelper;
import com.tciexp.ba.util.Util;

public class UserStartDayEndDayActivity extends Activity {

    private StartDayActivityBinding binding;
    public static final String DUMMY_TIME = "00:00";
    private GeofencingHelper geofencingHelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.start_day_activity);

        // The flow of method call matters, it should not be changed
//        initTime();
//        setStartButtonVisibility();
//        setEndButtonVisibility();
//
//        onStartClicked();
//        onEndClicked();
//        onStartOtherClicked();
//        onGoogleMapsClicked();
//
//        // Init Geofence helper
//        geofencingHelper = new GeofencingHelper(this);
    }

    private void initTime() {
        String lastDate = Util.getStringPreferences(this, Util.PREFS_USER_ENTRY_DATE, "");

        String startTime = Util.getStringPreferences(this,
                Util.PREFS_USER_START_TIME, DUMMY_TIME);
        String endTime = Util.getStringPreferences(this,
                Util.PREFS_USER_END_TIME, DUMMY_TIME);

        String currDateOnly = Util.getSQLformattedDateOnly(Util.sqliteCurrentDate());

        binding.tvStartTime.setText(!currDateOnly.equals(lastDate) || !lastDate.isEmpty() ? startTime : DUMMY_TIME);
        binding.tvEndTime.setText(!currDateOnly.equals(lastDate) || !lastDate.isEmpty() ? endTime : DUMMY_TIME);
    }

    private void onStartClicked() {
        binding.btStart.setOnClickListener(v -> {
            // Set geofence
            geofenceXcrp();

            setStartTime();
            v.setVisibility(View.GONE);
        });
    }

    private void geofenceXcrp() {
        Toast.makeText(this, "Day started", Toast.LENGTH_SHORT).show();
        geofencingHelper.addGeofence(new GeofenceModel("XCRP", 28.4444, 77.0406));
    }

    private void onStartOtherClicked() {
        binding.btStartDummy.setOnClickListener(v -> {
            // Set geofence
            geofenceOthers();

//            setStartTime();
//            v.setVisibility(View.GONE);
        });
    }

    private void onGoogleMapsClicked() {
        binding.ibGoogleMaps.setOnClickListener(v -> showGoogleMapsLocations());
    }

    private void geofenceOthers() {
        Toast.makeText(this, "Cannot start day, you are not at XCRP", Toast.LENGTH_SHORT).show();
        geofencingHelper.addGeofence(new GeofenceModel("Other", 28.7041, 77.1025));
    }

    private void onEndClicked() {
        binding.btEnd.setOnClickListener(v -> {
            String startTime = binding.tvStartTime.getText().toString();
            if (startTime.equals(DUMMY_TIME)) {
                Toast.makeText(this, "Please Start day first", Toast.LENGTH_SHORT).show();
                return;
            }
            String currTime = Util.currentTime();
            if (startTime.equals(currTime)) {
                Toast.makeText(this, "Start time and End time cannot be same", Toast.LENGTH_SHORT).show();
                return;
            }
            setEndTime();
            v.setVisibility(View.GONE);
        });
    }

//    private void setStartDate() {
//        binding.tvStartDay.setText(Util.mapsCurrentDate());
//    }
//
//    private void setEndDate() {
//        binding.tvEnd.setText(Util.mapsCurrentDate());
//    }

    private void setStartTime() {
        String startTime = Util.currentTime();
        binding.tvStartTime.setText(startTime);

        Util.saveStringPreferences(this, Util.PREFS_USER_START_TIME, startTime);
        String currDateOnly = Util.getSQLformattedDateOnly(Util.sqliteCurrentDate());
        Util.saveStringPreferences(this, Util.PREFS_USER_ENTRY_DATE, currDateOnly);
    }

    private void setEndTime() {
        String endTime = Util.currentTime();
        binding.tvEndTime.setText(endTime);

        Util.saveStringPreferences(this, Util.PREFS_USER_END_TIME, endTime);
        String currDateOnly = Util.getSQLformattedDateOnly(Util.sqliteCurrentDate());
        Util.saveStringPreferences(this, Util.PREFS_USER_END_DATE, currDateOnly);
    }

    private void setStartButtonVisibility() {
        String lastDate = Util.getStringPreferences(this, Util.PREFS_USER_ENTRY_DATE, "");

        // Empty, different - visible
        // else(same) - invisible

        String currDateOnly = Util.getSQLformattedDateOnly(Util.sqliteCurrentDate());
        if (lastDate.isEmpty() || !lastDate.equals(currDateOnly)) {
            binding.btStart.setVisibility(View.VISIBLE);
        } else {
            binding.btStart.setVisibility(View.GONE);
        }
    }

    private void setEndButtonVisibility() {
        String lastDate = Util.getStringPreferences(this, Util.PREFS_USER_END_DATE, "");
        String startTime = Util.getStringPreferences(this, Util.PREFS_USER_START_TIME, "");

        // Empty, different - visible
        // else(same) - invisible
        String currDateOnly = Util.getSQLformattedDateOnly(Util.sqliteCurrentDate());
        if (!startTime.isEmpty() && (lastDate.isEmpty() || !lastDate.equals(currDateOnly))) {
            binding.btEnd.setVisibility(View.VISIBLE);
        } else {
            binding.btEnd.setVisibility(View.GONE);
        }
    }

    private void showGoogleMapsLocations() {
        String lat = "28.7041";
        String lng = "77.1025";
        String mTitle = "TCI EXPRESS BRANCH";

        String geoUri = "http://maps.google.com/maps?q=loc:" + lat + "," + lng + " (" + mTitle + ")";
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri));
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        String startTime = Util.getStringPreferences(this,
                Util.PREFS_USER_START_TIME, DUMMY_TIME);

        if (startTime.equals(DUMMY_TIME)) {
            String msg = "Please start day to proceed for BOOKING/DELIVERY";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
//            Util.showAlertMessage(this, "Alert", msg, 0);
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (geofencingHelper != null)
            geofencingHelper.removeGeofence();
    }
}
