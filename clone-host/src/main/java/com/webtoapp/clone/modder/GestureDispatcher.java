package com.webtoapp.clone.modder;

import android.os.Handler;
import android.os.Looper;

public final class GestureDispatcher {

    public interface Sink {
        void onGesture(String gesture);
    }

    public static final long DOUBLE_TAP_WINDOW_MS = 280L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Sink sink;
    private final long doubleTapWindowMs;

    private boolean pendingTap;
    private final Runnable pendingTapRunnable = new Runnable() {
        @Override
        public void run() {
            if (!pendingTap) return;
            pendingTap = false;
            sink.onGesture(ModderGestures.TAP);
        }
    };

    public GestureDispatcher(Sink sink) {
        this(sink, DOUBLE_TAP_WINDOW_MS);
    }

    public GestureDispatcher(Sink sink, long doubleTapWindowMs) {
        this.sink = sink;
        this.doubleTapWindowMs = doubleTapWindowMs;
    }

    public void tap() {
        if (pendingTap) {
            pendingTap = false;
            handler.removeCallbacks(pendingTapRunnable);
            sink.onGesture(ModderGestures.DOUBLE_TAP);
            return;
        }
        pendingTap = true;
        handler.postDelayed(pendingTapRunnable, doubleTapWindowMs);
    }

    public void longPress() {
        cancelPending();
        sink.onGesture(ModderGestures.LONG_PRESS);
    }

    public void swipe(String gesture) {
        if (gesture == null) return;
        cancelPending();
        sink.onGesture(gesture);
    }

    public boolean hasPendingTap() {
        return pendingTap;
    }

    public void cancelPending() {
        pendingTap = false;
        handler.removeCallbacks(pendingTapRunnable);
    }

    public void release() {
        handler.removeCallbacksAndMessages(null);
        pendingTap = false;
    }
}
