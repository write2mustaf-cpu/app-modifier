package com.webtoapp.clone.modder;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

public final class ModderMath {

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private ModderMath() {
    }

    public static float[] parsePairs(String value, int expected) {
        if (value == null) return null;
        String[] parts = value.trim().split("[,;x ]+");
        if (parts.length < expected) return null;
        float[] numbers = new float[expected];
        try {
            for (int i = 0; i < expected; i++) {
                numbers[i] = Float.parseFloat(parts[i].trim());
            }
        } catch (Exception error) {
            return null;
        }
        return numbers;
    }

    public static void dispatchTap(View target, float x, float y) {
        long down = SystemClock.uptimeMillis();
        MotionEvent press = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent release = MotionEvent.obtain(down, down + 60L, MotionEvent.ACTION_UP, x, y, 0);
        try {
            target.dispatchTouchEvent(press);
            target.dispatchTouchEvent(release);
        } finally {
            press.recycle();
            release.recycle();
        }
    }

    public static void dispatchSwipe(
            final View target,
            final float x1,
            final float y1,
            final float x2,
            final float y2,
            final long durationMs
    ) {
        final long down = SystemClock.uptimeMillis();
        final int steps = 12;
        MotionEvent press = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x1, y1, 0);
        target.dispatchTouchEvent(press);
        press.recycle();
        for (int step = 1; step <= steps; step++) {
            final float progress = step / (float) steps;
            final float x = x1 + (x2 - x1) * progress;
            final float y = y1 + (y2 - y1) * progress;
            HANDLER.postDelayed(new Runnable() {
                @Override
                public void run() {
                    MotionEvent move = MotionEvent.obtain(
                            down,
                            down + (long) (durationMs * progress),
                            MotionEvent.ACTION_MOVE,
                            x,
                            y,
                            0
                    );
                    try {
                        target.dispatchTouchEvent(move);
                    } finally {
                        move.recycle();
                    }
                    if (progress >= 1f) {
                        MotionEvent up = MotionEvent.obtain(
                                down,
                                down + durationMs,
                                MotionEvent.ACTION_UP,
                                x2,
                                y2,
                                0
                        );
                        try {
                            target.dispatchTouchEvent(up);
                        } finally {
                            up.recycle();
                        }
                    }
                }
            }, (long) (durationMs * progress));
        }
    }
}
