package com.webtoapp.clone;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

public class CloneOverlayService extends Service {

    public static final String EXTRA_ENABLED = "floating_enabled";

    private static final int DEFAULT_SIZE_DP = 52;
    private static final int DEFAULT_OPACITY = 90;
    private static final String PREFS = "clone_overlay";
    private static final String PREF_X = "bubble_x";
    private static final String PREF_Y = "bubble_y";

    private WindowManager windowManager;
    private View bubble;
    private WindowManager.LayoutParams params;

    public static boolean canDraw(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true;
        return Settings.canDrawOverlays(context);
    }

    public static void startIfAllowed(Context context) {
        if (!canDraw(context)) return;
        try {
            context.startService(new Intent(context, CloneOverlayService.class));
        } catch (Exception e) {
            CloneDiagnostics.record(context, "overlay.start", e);
        }
    }

    public static void requestPermission(Context context) {
        try {
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:" + context.getPackageName()));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            CloneDiagnostics.record(context, "overlay.permission", e);
        }
    }

    public static void stop(Context context) {
        try {
            context.stopService(new Intent(context, CloneOverlayService.class));
        } catch (Exception ignored) {
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        if (!canDraw(this)) {
            stopSelf();
            return;
        }
        try {
            showBubble();
        } catch (Exception e) {
            CloneDiagnostics.record(this, "overlay.show", e);
            stopSelf();
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (windowManager != null && bubble != null) {
            try {
                windowManager.removeView(bubble);
            } catch (Exception ignored) {
            }
        }
        bubble = null;
        super.onDestroy();
    }

    private void showBubble() {
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        if (windowManager == null) {
            stopSelf();
            return;
        }

        CloneConfig config = CloneConfig.parse(readConfigJson());
        if (ClonePanelSpec.primary(config) == null) {
            stopSelf();
            return;
        }
        int sizeDp = config != null ? config.floatingSizeDp : DEFAULT_SIZE_DP;
        int opacity = config != null ? config.floatingOpacity : DEFAULT_OPACITY;
        int sizePx = dp(sizeDp);

        TextView view = new TextView(this);
        android.graphics.drawable.Drawable icon = loadIcon(config);
        if (icon != null) {
            view.setBackground(icon);
        } else {
            view.setText("≡");
        }
        view.setTextColor(Color.WHITE);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeDp * 0.45f);
        view.setGravity(Gravity.CENTER);
        if (icon == null) {
            GradientDrawable background = new GradientDrawable();
            background.setShape(GradientDrawable.OVAL);
            background.setColor(Color.parseColor("#5B3FD1"));
            background.setStroke(dp(1), Color.parseColor("#40FFFFFF"));
            view.setBackground(background);
        }
        view.setAlpha(Math.max(0.2f, Math.min(1f, opacity / 100f)));
        view.setElevation(dp(6));

        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        params = new WindowManager.LayoutParams(
                sizePx,
                sizePx,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        params.x = prefs.getInt(PREF_X, dp(12));
        params.y = prefs.getInt(PREF_Y, dp(160));
        keepOnScreen();

        view.setOnTouchListener(new DragTapListener());
        bubble = view;
        windowManager.addView(view, params);
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (windowManager == null || bubble == null || params == null) return;
        keepOnScreen();
        try {
            windowManager.updateViewLayout(bubble, params);
        } catch (Exception ignored) {
        }
    }

    private void keepOnScreen() {
        if (params == null || windowManager == null) return;
        android.util.DisplayMetrics metrics = new android.util.DisplayMetrics();
        try {
            windowManager.getDefaultDisplay().getMetrics(metrics);
        } catch (Exception e) {
            return;
        }
        params.x = CloneOverlayGeometry.clampX(params.x, metrics.widthPixels, params.width);
        params.y = CloneOverlayGeometry.clampY(params.y, metrics.heightPixels, params.height);
    }

    private void rememberPosition() {
        if (params == null) return;
        try {
            getSharedPreferences(PREFS, MODE_PRIVATE)
                    .edit()
                    .putInt(PREF_X, params.x)
                    .putInt(PREF_Y, params.y)
                    .apply();
        } catch (Exception ignored) {
        }
    }

    private android.graphics.drawable.Drawable loadIcon(CloneConfig config) {
        String asset = ClonePanelSpec.iconAsset(config);
        if (asset.isEmpty()) return null;
        java.io.InputStream stream = null;
        try {
            stream = getAssets().open(asset);
            return android.graphics.drawable.Drawable.createFromStream(stream, asset);
        } catch (Exception e) {
            return null;
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private String readConfigJson() {
        java.io.InputStream stream = null;
        try {
            stream = getAssets().open("clone_config.json");
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = stream.read(buffer)) > 0) out.write(buffer, 0, read);
            return new String(out.toByteArray(), "UTF-8");
        } catch (Exception e) {
            return null;
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private final class DragTapListener implements View.OnTouchListener {
        private int startX;
        private int startY;
        private float touchX;
        private float touchY;
        private boolean dragged;

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    startX = params.x;
                    startY = params.y;
                    touchX = event.getRawX();
                    touchY = event.getRawY();
                    dragged = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    int dx = Math.round(event.getRawX() - touchX);
                    int dy = Math.round(event.getRawY() - touchY);
                    if (Math.abs(dx) > dp(4) || Math.abs(dy) > dp(4)) dragged = true;
                    params.x = startX + dx;
                    params.y = startY + dy;
                    keepOnScreen();
                    try {
                        windowManager.updateViewLayout(bubble, params);
                    } catch (Exception ignored) {
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (dragged) {
                        rememberPosition();
                    } else {
                        openPanel();
                    }
                    return true;
                default:
                    return false;
            }
        }
    }

    private void openPanel() {
        try {
            Intent intent = new Intent(this, ClonePanelActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        } catch (Exception e) {
            CloneDiagnostics.record(this, "overlay.panel", e);
        }
    }
}
