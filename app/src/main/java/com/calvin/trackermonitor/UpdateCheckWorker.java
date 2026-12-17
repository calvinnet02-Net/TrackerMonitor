package com.calvin.trackermonitor;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class UpdateCheckWorker extends Worker {
    private static final String CHANNEL_ID = "app_updates";
    private static final String RELEASES_API =
        "https://api.github.com/repos/calvinnet02-Net/TrackerMonitor/releases/latest";

    public UpdateCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull @Override public Result doWork() {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(RELEASES_API);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");

            int response = connection.getResponseCode();
            if (response == 404) return Result.success(); // No published release yet.
            if (response < 200 || response >= 300) return Result.retry();

            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
            }

            JSONObject release = new JSONObject(body.toString());
            if (release.optBoolean("draft", false) || release.optBoolean("prerelease", false))
                return Result.success();

            String tag = release.optString("tag_name", "").replaceFirst("^[vV]", "");
            String current = BuildConfig.VERSION_NAME;
            if (!tag.isEmpty() && isNewer(tag, current)) {
                String releaseUrl = release.optString("html_url",
                    "https://github.com/calvinnet02-Net/TrackerMonitor/releases");
                String releaseName = release.optString("name", "Tracker Monitor versi " + tag);
                showUpdateNotification(releaseName, releaseUrl);
            }
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private boolean isNewer(String remote, String local) {
        try {
            String[] a = remote.split("[.-]");
            String[] b = local.replaceFirst("^[vV]", "").split("[.-]");
            for (int i = 0; i < Math.max(a.length, b.length); i++) {
                int av = i < a.length ? Integer.parseInt(a[i].replaceAll("[^0-9].*$", "")) : 0;
                int bv = i < b.length ? Integer.parseInt(b[i].replaceAll("[^0-9].*$", "")) : 0;
                if (av > bv) return true;
                if (av < bv) return false;
            }
        } catch (Exception ignored) { }
        return false;
    }

    private void showUpdateNotification(String title, String releaseUrl) {
        Context context = getApplicationContext();
        NotificationManager manager =
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(new NotificationChannel(
                CHANNEL_ID, "Pembaruan aplikasi", NotificationManager.IMPORTANCE_DEFAULT));
        }

        Intent open = new Intent(Intent.ACTION_VIEW, Uri.parse(releaseUrl));
        PendingIntent pending = PendingIntent.getActivity(context, 501, open,
            PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));

        NotificationCompat.Builder notification = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("Pembaruan Tracker Monitor tersedia")
            .setContentText(title + " — ketuk untuk melihat dan memasang update.")
            .setStyle(new NotificationCompat.BigTextStyle().bigText(
                "Versi baru " + title + " tersedia. Buka halaman rilis untuk mengunduh dan memasang pembaruan. Data aplikasi tetap tersimpan jika APK ditandatangani dengan kunci yang sama."))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        manager.notify(501, notification.build());
    }
}
