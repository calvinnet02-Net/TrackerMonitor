package com.calvin.trackermonitor;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Looper;
import android.content.pm.ServiceInfo;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TrackingService extends Service implements LocationListener {
    public static final String ACTION_START = "com.calvin.trackermonitor.START";
    public static final String ACTION_STOP = "com.calvin.trackermonitor.STOP";
    private static final String CHANNEL_ID = "tracker_location";
    private static final int NOTIFICATION_ID = 4101;
    private LocationManager locationManager;
    private DatabaseHelper db;
    private long tripId = -1;

    @Override public void onCreate() {
        super.onCreate();
        db = new DatabaseHelper(this);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        createChannel();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_START : intent.getAction();
        if (ACTION_STOP.equals(action)) {
            stopTracking();
            stopSelf();
            return START_NOT_STICKY;
        }
        if (tripId == -1) {
            tripId = db.startTrip(now());
            Notification n = buildNotification("Pelacakan GPS sedang berjalan");
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(NOTIFICATION_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
            } else {
                startForeground(NOTIFICATION_ID, n);
            }
            try {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000L, 5f, this, Looper.getMainLooper());
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 10000L, 10f, this, Looper.getMainLooper());
            } catch (SecurityException e) {
                stopTracking();
                stopSelf();
            } catch (IllegalArgumentException ignored) { }
        }
        return START_STICKY;
    }

    @Override public void onLocationChanged(Location location) {
        if (tripId > 0) {
            db.addPoint(tripId, location.getLatitude(), location.getLongitude(),
                location.hasAccuracy() ? location.getAccuracy() : -1,
                location.hasSpeed() ? location.getSpeed() : -1, now());
        }
    }

    private void stopTracking() {
        try { locationManager.removeUpdates(this); } catch (Exception ignored) { }
        if (tripId > 0) db.finishTrip(tripId, now());
        tripId = -1;
        stopForeground(true);
    }

    private String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Pelacakan lokasi", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    private Notification buildNotification(String message) {
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, CHANNEL_ID) : new Notification.Builder(this);
        return b.setContentTitle("Tracker Monitor").setContentText(message)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true).build();
    }

    @Override public void onProviderEnabled(String provider) { }
    @Override public void onProviderDisabled(String provider) { }
    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public void onDestroy() { stopTracking(); super.onDestroy(); }
}
