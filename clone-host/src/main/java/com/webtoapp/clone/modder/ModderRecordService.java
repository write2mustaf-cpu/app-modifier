package com.webtoapp.clone.modder;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.widget.Toast;

import com.webtoapp.clone.CloneDiagnostics;

public class ModderRecordService extends Service {

    public static final String EXTRA_RESULT_CODE = "modder_result_code";
    public static final String EXTRA_RESULT_DATA = "modder_result_data";
    public static final String EXTRA_SECONDS = "modder_capture_seconds";

    private static final String CHANNEL = "modder_recording";
    private static final int NOTIFICATION_ID = 0x4D44;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            stopSelf();
            return START_NOT_STICKY;
        }
        startInForeground();
        int resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0);
        Intent data = intent.getParcelableExtra(EXTRA_RESULT_DATA);
        int seconds = intent.getIntExtra(EXTRA_SECONDS, 120);
        ModderRecorder.setOnStopped(this::stopSelf);
        boolean started = ModderRecorder.start(this, resultCode, data);
        if (!started) {
            notify("تعذّر بدء تسجيل الشاشة");
            stopSelf();
            return START_NOT_STICKY;
        }
        ModderRecorder.scheduleAutoStop(seconds);
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (ModderRecorder.isRecording()) {
            ModderRecorder.stop();
        }
        ModderRecorder.setOnStopped(null);
        super.onDestroy();
    }

    private void startInForeground() {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ensureChannel();
            builder = new Notification.Builder(this, CHANNEL);
        } else {
            builder = new Notification.Builder(this);
        }
        Notification notification = builder
                .setContentTitle("تسجيل الشاشة")
                .setContentText("يجري تسجيل الشاشة من زر معدل التطبيق")
                .setSmallIcon(android.R.drawable.presence_video_online)
                .setOngoing(true)
                .build();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
                );
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }
        } catch (Exception error) {
            CloneDiagnostics.log("Modder record service foreground failed: " + error);
        }
    }

    private void ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        try {
            NotificationManager manager =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (manager == null) return;
            if (manager.getNotificationChannel(CHANNEL) != null) return;
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL,
                    "تسجيل الشاشة",
                    NotificationManager.IMPORTANCE_LOW
            );
            manager.createNotificationChannel(channel);
        } catch (Exception error) {
            CloneDiagnostics.log("Modder record channel failed: " + error);
        }
    }

    private void notify(String message) {
        try {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        } catch (Exception error) {
            CloneDiagnostics.log("Modder record toast failed: " + error);
        }
    }
}
