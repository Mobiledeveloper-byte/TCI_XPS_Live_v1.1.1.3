package com.tciexp.ba.user.ba.geo;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.tciexp.ba.util.Util;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class GeofenceEndDayWorker extends Worker {
    private Context context;

    public GeofenceEndDayWorker(
            @NonNull Context context,
            @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        context = getApplicationContext();
    }

    @NonNull
    @Override
    public Result doWork() {
        // User end day
//        String userEndTime = Util.getStringPreferences(context, Util.PREFS_USER_END_TIME, "");

//        return syncEndTimeToServer();
        return null;
    }

    private Result syncEndTimeToServer() {
        Calendar currentDate = Calendar.getInstance();
        Calendar dueDate = Calendar.getInstance();

        // Set Execution around 05:00:00 AM
        dueDate.set(Calendar.HOUR_OF_DAY, 5);
        dueDate.set(Calendar.MINUTE, 0);
        dueDate.set(Calendar.SECOND, 0);

        if (dueDate.before(currentDate)) {
            dueDate.add(Calendar.HOUR_OF_DAY, 24);
        }

        long timeDiff = dueDate.getTimeInMillis() - currentDate.getTimeInMillis();
        OneTimeWorkRequest dailyWorkRequest = new OneTimeWorkRequest.Builder(GeofenceEndDayWorker.class)
                .setInitialDelay(timeDiff, TimeUnit.MILLISECONDS)
                .addTag(GeofenceConstants.TAG_OUTPUT)
                .build();
        WorkManager.getInstance(getApplicationContext())
                .enqueue(dailyWorkRequest);
        return Result.success();
    }

    private void resetStartAndEndTime() {
        Util.saveStringPreferences(context, Util.PREFS_USER_END_TIME, "");
        Util.saveStringPreferences(context, Util.PREFS_USER_START_TIME, "");
    }
}
