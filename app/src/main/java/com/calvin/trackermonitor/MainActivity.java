package com.calvin.trackermonitor;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQUEST_PERMISSIONS = 100;
    private DatabaseHelper db;
    private TextView statusText, pointsText, historyText;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = new DatabaseHelper(this);
        buildScreen();
        UpdateScheduler.schedule(getApplicationContext());
        refresh();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 40, 36, 36);
        root.setBackgroundColor(0xFFF4F6FA);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("TRACKER MONITOR");
        title.setTextSize(26); title.setTextColor(0xFF14213D); title.setGravity(Gravity.CENTER);
        title.setPadding(0, 12, 0, 8);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Pemantauan perjalanan dan kendaraan");
        subtitle.setTextSize(14); subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextColor(0xFF64748B); subtitle.setPadding(0, 0, 0, 28);
        root.addView(subtitle);

        statusText = makeText("Status: Tidak melacak", 18, 0xFF14213D);
        root.addView(statusText);
        pointsText = makeText("Titik GPS tersimpan: 0", 15, 0xFF475569);
        pointsText.setPadding(0, 12, 0, 24); root.addView(pointsText);

        Button start = makeButton("MULAI GPS MANUAL");
        start.setOnClickListener(v -> checkAndStart());
        root.addView(start);

        Button stop = makeButton("HENTIKAN PELACAKAN");
        stop.setOnClickListener(v -> {
            Intent i = new Intent(this, TrackingService.class); i.setAction(TrackingService.ACTION_STOP);
            startService(i); refresh();
            Toast.makeText(this, "Perintah berhenti dikirim", Toast.LENGTH_SHORT).show();
        });
        root.addView(stop);

        Button history = makeButton("PERBARUI RIWAYAT");
        history.setOnClickListener(v -> refresh());
        root.addView(history);

        TextView note = makeText("Catatan: aktifkan GPS perangkat dan izinkan akses lokasi. Pelacakan hanya berjalan setelah Anda menekan tombol mulai.", 13, 0xFF64748B);
        note.setPadding(0, 22, 0, 18); root.addView(note);

        historyText = makeText("Riwayat perjalanan akan muncul di sini.", 13, 0xFF334155);
        root.addView(historyText);
        setContentView(scroll);
    }

    private TextView makeText(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); return t;
    }

    private Button makeButton(String label) {
        Button b = new Button(this); b.setText(label);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 8, 0, 8); b.setLayoutParams(p); return b;
    }

    private void checkAndStart() {
        boolean fine = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarse = checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (!fine && !coarse) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, REQUEST_PERMISSIONS);
            return;
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_PERMISSIONS);
            return;
        }
        startTrackingService();
    }

    private void startTrackingService() {
        Intent i = new Intent(this, TrackingService.class); i.setAction(TrackingService.ACTION_START);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        statusText.setText("Status: Perintah pelacakan dimulai");
        Toast.makeText(this, "Pelacakan GPS dimulai", Toast.LENGTH_SHORT).show();
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS) {
            boolean locationGranted = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
            if (locationGranted) checkAndStart();
            else Toast.makeText(this, "Izin lokasi diperlukan untuk merekam perjalanan", Toast.LENGTH_LONG).show();
        }
    }

    private void refresh() {
        pointsText.setText("Titik GPS tersimpan: " + db.getPointCount());
        StringBuilder out = new StringBuilder("RIWAYAT PERJALANAN\n\n");
        try (Cursor c = db.getRecentTrips()) {
            if (c.getCount() == 0) out.append("Belum ada perjalanan.");
            while (c.moveToNext()) {
                out.append("Perjalanan #").append(c.getLong(0)).append("\n")
                   .append("Mulai: ").append(c.getString(1)).append("\n")
                   .append("Selesai: ").append(c.isNull(2) ? "Belum selesai" : c.getString(2)).append("\n")
                   .append("Status: ").append(c.getString(3)).append(" | Titik: ").append(c.getInt(4)).append("\n\n");
            }
        }
        historyText.setText(out.toString());
    }

    @Override protected void onResume() { super.onResume(); if (db != null) refresh(); }
}
