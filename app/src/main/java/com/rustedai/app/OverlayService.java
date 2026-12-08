package com.rustedai.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;

public final class OverlayService extends Service {
    private static final String CHANNEL = "rustedai_controller";
    private static final int NOTIFICATION_ID = 41;
    private WindowManager windowManager;
    private Button control;
    private boolean enabled;

    @Override public void onCreate() {
        super.onCreate();
        createChannel();
        startForeground(NOTIFICATION_ID, makeNotification("控制器已启动，等待操作"));
        showOverlay();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (control == null && Settings.canDrawOverlays(this)) showOverlay();
        return START_STICKY;
    }

    private void showOverlay() {
        if (!Settings.canDrawOverlays(this) || control != null) return;
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        control = new Button(this);
        control.setAllCaps(false);
        control.setText("RustedAI：启动");
        control.setOnClickListener(v -> {
            enabled = !enabled;
            control.setText(enabled ? "RustedAI：停止" : "RustedAI：启动");
            updateNotification(enabled
                    ? "控制器已开启；战场观察模块尚未接入"
                    : "控制器已停止");
        });

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                Build.VERSION.SDK_INT >= 26
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.END;
        p.x = 24;
        p.y = 180;
        windowManager.addView(control, p);
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(
                    CHANNEL, "RustedAI 悬浮控制", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(c);
        }
    }

    private Notification makeNotification(String message) {
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23
                        ? PendingIntent.FLAG_IMMUTABLE : 0));
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL)
                : new Notification.Builder(this);
        return b.setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle("RustedAI")
                .setContentText(message)
                .setContentIntent(pi)
                .setOngoing(true)
                .build();
    }

    private void updateNotification(String message) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.notify(NOTIFICATION_ID, makeNotification(message));
    }

    @Override public void onDestroy() {
        if (windowManager != null && control != null) {
            windowManager.removeView(control);
            control = null;
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
