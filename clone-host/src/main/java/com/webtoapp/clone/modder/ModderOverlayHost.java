package com.webtoapp.clone.modder;

import android.app.Activity;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.PixelFormat;
import android.util.DisplayMetrics;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.webtoapp.clone.CloneActivityRouter;
import com.webtoapp.clone.CloneDiagnostics;
import com.webtoapp.clone.CloneInjectedButton;
import com.webtoapp.clone.CloneOverlayService;

public final class ModderOverlayHost {

    private static final String PREFS = "modder_overlay";
    private static final String KEY_X = "window_x";
    private static final String KEY_Y = "window_y";
    private static final int DRAG_SLOP_DP = 6;
    private static final int SWIPE_THRESHOLD_DP = 40;
    private static final long LONG_PRESS_MS = 500L;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private static WindowManager windowManager;
    private static FrameLayout wrapper;
    private static CloneInjectedButton visual;
    private static WindowManager.LayoutParams params;
    private static ModderConfig config;
    private static Activity hostActivity;
    private static ComponentCallbacks rotationWatch;

    private ModderOverlayHost() {
    }

    public static boolean isShowing() {
        return wrapper != null;
    }

    public static boolean show(final Activity activity, final ModderConfig modderConfig) {
        if (isShowing()) return true;
        if (activity == null || modderConfig == null) return false;
        if (!CloneOverlayService.canDraw(activity)) {
            CloneDiagnostics.log("overlay: SYSTEM_ALERT_WINDOW not granted");
            ModderDiagnostics.record("overlay skipped, permission missing");
            return false;
        }
        try {
            hostActivity = activity;
            config = modderConfig;
            windowManager = (WindowManager) activity.getSystemService(Context.WINDOW_SERVICE);
            if (windowManager == null) return false;

            float density = activity.getResources().getDisplayMetrics().density;
            int sizePx = Math.round(Math.max(36, Math.min(96, modderConfig.sizeDp)) * density);

            wrapper = new FrameLayout(activity);
            visual = new CloneInjectedButton(activity, modderConfig);
            visual.setClickable(false);
            visual.setEnabled(false);
            wrapper.addView(visual, new FrameLayout.LayoutParams(sizePx, sizePx));
            wrapper.setOnTouchListener(new DragTouch(activity, sizePx, density));

            params = new WindowManager.LayoutParams(
                    sizePx,
                    sizePx,
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                            : WindowManager.LayoutParams.TYPE_PHONE,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT
            );
            params.gravity = Gravity.TOP | Gravity.START;
            SharedPreferences prefs = activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE);
            params.x = prefs.getInt(KEY_X, Math.max(0, activity.getResources().getDisplayMetrics().widthPixels - sizePx * 2));
            params.y = prefs.getInt(KEY_Y, Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.35f));
            params.windowAnimations = 0;

            windowManager.addView(wrapper, params);
            installRotationWatch(activity);
            reclamp();
            CloneDiagnostics.log("overlay: window added at (" + params.x + "," + params.y + ") size=" + sizePx);
            ModderDiagnostics.record("overlay window added at (" + params.x + "," + params.y + ")");
            ModderBadge.showOnce(activity, visual);
            return true;
        } catch (Throwable error) {
            CloneDiagnostics.log("overlay: addView failed: " + error);
            ModderDiagnostics.markFailure("overlay addView: " + error);
            wrapper = null;
            visual = null;
            return false;
        }
    }

    private static void installRotationWatch(Activity activity) {
        if (rotationWatch != null) return;
        rotationWatch = new ComponentCallbacks() {
            @Override
            public void onConfigurationChanged(Configuration newConfig) {
                reclamp();
            }

            @Override
            public void onLowMemory() {
            }
        };
        try {
            activity.getApplication().registerComponentCallbacks(rotationWatch);
        } catch (Throwable error) {
            CloneDiagnostics.log("overlay: rotation watch failed: " + error);
            rotationWatch = null;
        }
    }

    private static void removeRotationWatch() {
        if (rotationWatch == null || hostActivity == null) {
            rotationWatch = null;
            return;
        }
        try {
            hostActivity.getApplication().unregisterComponentCallbacks(rotationWatch);
        } catch (Throwable ignored) {
        }
        rotationWatch = null;
    }

    static void moveTo(int x, int y) {
        if (wrapper == null || params == null || windowManager == null) return;
        try {
            int[] bounds = screenBounds();
            params.x = Math.max(0, Math.min(Math.max(0, bounds[0] - params.width), x));
            params.y = Math.max(0, Math.min(Math.max(0, bounds[1] - params.height), y));
            windowManager.updateViewLayout(wrapper, params);
        } catch (Throwable error) {
            CloneDiagnostics.log("overlay: move failed: " + error);
        }
    }

    static void reclamp() {
        if (wrapper == null || params == null) return;
        int beforeX = params.x;
        int beforeY = params.y;
        moveTo(beforeX, beforeY);
        if (params != null && (params.x != beforeX || params.y != beforeY)) {
            CloneDiagnostics.log("overlay: reclamped to (" + params.x + "," + params.y + ")");
        }
    }

    private static int[] screenBounds() {
        ModderContext context = context();
        Activity activity = context == null ? null : context.activity();
        if (activity == null) {
            return new int[]{params.width * 2, params.height * 2};
        }
        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        return new int[]{metrics.widthPixels, metrics.heightPixels};
    }

    public static void hide() {
        if (wrapper == null) return;
        try {
            if (windowManager != null) windowManager.removeView(wrapper);
            CloneDiagnostics.log("overlay: window removed");
        } catch (Throwable error) {
            CloneDiagnostics.log("overlay: removeView failed: " + error);
        }
        wrapper = null;
        visual = null;
        removeRotationWatch();
    }

    private static ModderContext context() {
        Activity activity = CloneActivityRouter.currentActivity();
        if (activity == null) activity = hostActivity;
        if (activity == null) return null;
        return new ModderContext(activity, config, CloneActivityRouter.controller());
    }

    private static void dispatch(String gesture) {
        ModderContext context = context();
        if (context == null) {
            CloneDiagnostics.log("overlay: gesture " + gesture + " dropped, no activity");
            return;
        }
        final java.util.List<ModderConfig.ActionSpec> actions = config.actionsFor(gesture);
        if (!actions.isEmpty()) {
            ModderLock.guard(context, new Runnable() {
                @Override
                public void run() {
                    ActionRegistry.execute(context, actions);
                }
            });
            return;
        }
        if (ModderGestures.TAP.equals(gesture)) {
            ModderLock.guard(context, new Runnable() {
                @Override
                public void run() {
                    ModderMenuView.show(context, FloatingButtonController.menuItemsFor(config), null);
                }
            });
        }
    }

    private static void persist(Context context) {
        if (params == null) return;
        try {
            context.getSharedPreferences(PREFS, Activity.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_X, params.x)
                    .putInt(KEY_Y, params.y)
                    .apply();
        } catch (Throwable error) {
            CloneDiagnostics.log("overlay: persist failed: " + error);
        }
    }

    private static final class DragTouch implements View.OnTouchListener {
        private final GestureTracker tracker;
        private final GestureDispatcher dispatcher;
        private final Activity activity;
        private final int sizePx;

        private float downRawX;
        private float downRawY;
        private int startX;
        private int startY;
        private boolean dragging;

        private final Runnable longPress = new Runnable() {
            @Override
            public void run() {
                if (dragging || tracker.isMoved()) return;
                tracker.markLongPress();
                dispatch(ModderGestures.LONG_PRESS);
            }
        };

        DragTouch(final Activity activity, int sizePx, float density) {
            this.activity = activity;
            this.sizePx = sizePx;
            this.tracker = new GestureTracker(DRAG_SLOP_DP * density, SWIPE_THRESHOLD_DP * density);
            this.dispatcher = new GestureDispatcher(new GestureDispatcher.Sink() {
                @Override
                public void onGesture(String gesture) {
                    dispatch(gesture);
                }
            });
        }

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    tracker.down(event.getX(), event.getY(), event.getEventTime());
                    downRawX = event.getRawX();
                    downRawY = event.getRawY();
                    startX = params.x;
                    startY = params.y;
                    dragging = false;
                    HANDLER.removeCallbacks(longPress);
                    HANDLER.postDelayed(longPress, LONG_PRESS_MS);
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    tracker.move(event.getX(), event.getY());
                    if (!tracker.isMoved() || params == null) return true;
                    dragging = true;
                    HANDLER.removeCallbacks(longPress);
                    int x = startX + Math.round(event.getRawX() - downRawX);
                    int y = startY + Math.round(event.getRawY() - downRawY);
                    moveTo(x, y);
                    return true;
                }
                case MotionEvent.ACTION_UP:
                    HANDLER.removeCallbacks(longPress);
                    persist(activity);
                    if (dragging) {
                        ModderDiagnostics.record("overlay dragged to (" + params.x + "," + params.y + ")");
                        return true;
                    }
                    String gesture = tracker.release(event.getX(), event.getY());
                    if (gesture == null) return true;
                    if (ModderGestures.TAP.equals(gesture)) {
                        dispatcher.tap();
                    } else {
                        dispatch(gesture);
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    HANDLER.removeCallbacks(longPress);
                    return true;
                default:
                    return false;
            }
        }
    }
}
