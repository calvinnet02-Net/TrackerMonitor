package com.calvin.trackermonitor;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.OneTimeWorkRequest;

import java.util.concurrent.TimeUnit;

public final class UpdateScheduler {
    private UpdateScheduler() { }

    public static void schedule(Context context) {
        Constraints constraints = new Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build();

        OneTimeWorkRequest immediate = new OneTimeWorkRequest.Builder(UpdateCheckWorker.class)
            .setConstraints(constraints).build();
        WorkManager.getInstance(context).enqueue(immediate);

        PeriodicWorkRequest daily = new PeriodicWorkRequest.Builder(
            UpdateCheckWorker.class, 24, TimeUnit.HOURS)
            .setConstraints(constraints).build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "tracker_monitor_daily_update_check",
            ExistingPeriodicWorkPolicy.KEEP,
            daily);
    }
}
