package com.tciexp.ba.user.ba.day_activity;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;

import com.tciexp.ba.R;
import com.tciexp.ba.databinding.StartDayActivityBinding;

public class UserEndPreviousDayActivity extends Activity {

    private StartDayActivityBinding binding;
    private String entryDate;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.start_day_activity);

//        initViews();
    }

//    private void initViews() {
//        binding.btStart.setVisibility(View.GONE);
//
//        String entryTime = Util.getStringPreferences(
//                this,
//                Util.PREFS_USER_START_TIME,
//                "");
//        binding.tvStartTime.setText(entryTime);
//
//        entryDate = Util.getStringPreferences(
//                this,
//                Util.PREFS_USER_ENTRY_DATE,
//                "");
//        String endDayMsg = "You have to end day of " + entryDate + " to proceed";
//        binding.tvEndDayMsg.setText(endDayMsg);
//
//        // End day
//        binding.btEnd.setOnClickListener(v -> onEndDay(entryDate));
//    }
//
//    private void onEndDay(String endDate) {
//        final String DUMMY_END_TIME = "11:59 PM";
//        Util.saveStringPreferences(this, Util.PREFS_USER_END_DATE, endDate);
//        Util.saveStringPreferences(this, Util.PREFS_USER_END_TIME, DUMMY_END_TIME);
//        binding.tvEndDay.setText(DUMMY_END_TIME);
//        binding.btEnd.setVisibility(View.GONE);
//    }
//
//    @Override
//    public void onBackPressed() {
//        String dummyTime = UserStartDayEndDayActivity.DUMMY_TIME;
//
//        String endTime = Util.getStringPreferences(this,
//                Util.PREFS_USER_END_TIME, dummyTime);
//
//        if (endTime.equals(dummyTime)) {
//            String msg = "Please end day of " + entryDate + " to proceed";
//            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
////            Util.showAlertMessage(this, "Alert", msg, 0);
//            return;
//        }
//        super.onBackPressed();
//    }
}
