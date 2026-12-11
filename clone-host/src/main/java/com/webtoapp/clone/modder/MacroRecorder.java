package com.webtoapp.clone.modder;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class MacroRecorder {

    public static final String PREFS = "modder_macro";
    public static final String KEY_STEPS = "steps";

    private static View capture;
    private static Handler handler;

    private MacroRecorder() {
    }

    public static final class Step {
        public final String kind;
        public final float x1;
        public final float y1;
        public final float x2;
        public final float y2;

        Step(String kind, float x1, float y1, float x2, float y2) {
            this.kind = kind;
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
        }

        static Step tap(float x, float y) {
            return new Step("tap", x, y, x, y);
        }

        static Step swipe(float x1, float y1, float x2, float y2) {
            return new Step("swipe", x1, y1, x2, y2);
        }
    }

    public static void start(final ModderContext context, final int seconds) {
        stop();
        final Activity activity = context.activity();
        final ViewGroup root = context.root();
        if (root == null) return;

        final List<Step> steps = new ArrayList<>();
        final View overlay = new View(activity) {
            private float downX;
            private float downY;
            private long downTime;

            @Override
            public boolean onTouchEvent(MotionEvent event) {
                float x = event.getX() / Math.max(1, getWidth());
                float y = event.getY() / Math.max(1, getHeight());
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = x;
                        downY = y;
                        downTime = event.getEventTime();
                        return true;
                    case MotionEvent.ACTION_UP:
                        float dx = x - downX;
                        float dy = y - downY;
                        if (Math.hypot(dx, dy) > 0.04f) {
                            steps.add(Step.swipe(downX, downY, x, y));
                        } else if (event.getEventTime() - downTime < 700L) {
                            steps.add(Step.tap(x, y));
                        }
                        return true;
                    default:
                        return true;
                }
            }
        };
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        root.addView(overlay, params);
        capture = overlay;
        context.toast("جارٍ تسجيل الماكرو… المس الشاشة");

        handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                detach();
                save(context.activity(), steps);
                context.toast("تم حفظ " + steps.size() + " خطوة");
            }
        }, seconds * 1000L);
    }

    public static void stop() {
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
            handler = null;
        }
        detach();
    }

    private static void detach() {
        View view = capture;
        capture = null;
        if (view != null) {
            ViewGroup parent = (ViewGroup) view.getParent();
            if (parent != null) parent.removeView(view);
        }
    }

    static void save(Activity activity, List<Step> steps) {
        JSONArray array = new JSONArray();
        try {
            for (Step step : steps) {
                JSONObject entry = new JSONObject();
                entry.put("kind", step.kind);
                entry.put("x1", (double) step.x1);
                entry.put("y1", (double) step.y1);
                entry.put("x2", (double) step.x2);
                entry.put("y2", (double) step.y2);
                array.put(entry);
            }
        } catch (Exception error) {
            return;
        }
        activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE)
                .edit()
                .putString(KEY_STEPS, array.toString())
                .apply();
    }

    public static List<Step> load(Activity activity) {
        List<Step> steps = new ArrayList<>();
        String raw = activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE)
                .getString(KEY_STEPS, "");
        if (raw == null || raw.isEmpty()) return steps;
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject entry = array.optJSONObject(i);
                if (entry == null) continue;
                steps.add(new Step(
                        entry.optString("kind", "tap"),
                        (float) entry.optDouble("x1", 0.5),
                        (float) entry.optDouble("y1", 0.5),
                        (float) entry.optDouble("x2", 0.5),
                        (float) entry.optDouble("y2", 0.5)
                ));
            }
        } catch (Exception error) {
            return steps;
        }
        return steps;
    }

    public static void replay(ModderContext context) {
        final Activity activity = context.activity();
        final View decor = activity.getWindow().getDecorView();
        List<Step> steps = load(activity);
        if (steps.isEmpty()) {
            context.toast("لا يوجد ماكرو مسجّل");
            return;
        }
        Handler handler = new Handler(Looper.getMainLooper());
        long delay = 0L;
        for (final Step step : steps) {
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    float width = Math.max(1, decor.getWidth());
                    float height = Math.max(1, decor.getHeight());
                    if ("swipe".equals(step.kind)) {
                        ModderMath.dispatchSwipe(
                                decor,
                                step.x1 * width,
                                step.y1 * height,
                                step.x2 * width,
                                step.y2 * height,
                                220
                        );
                    } else {
                        ModderMath.dispatchTap(decor, step.x1 * width, step.y1 * height);
                    }
                }
            }, delay);
            delay += 450L;
        }
    }
}
