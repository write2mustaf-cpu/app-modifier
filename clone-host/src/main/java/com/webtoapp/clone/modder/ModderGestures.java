package com.webtoapp.clone.modder;

public final class ModderGestures {

    public static final String TAP = "tap";
    public static final String DOUBLE_TAP = "doubleTap";
    public static final String LONG_PRESS = "longPress";
    public static final String SWIPE_UP = "swipeUp";
    public static final String SWIPE_DOWN = "swipeDown";
    public static final String SWIPE_LEFT = "swipeLeft";
    public static final String SWIPE_RIGHT = "swipeRight";

    public static final String[] ALL = {
            TAP, DOUBLE_TAP, LONG_PRESS, SWIPE_UP, SWIPE_DOWN, SWIPE_LEFT, SWIPE_RIGHT
    };

    public static final String SWIPE = "swipe";

    private ModderGestures() {
    }

    public static String swipeFor(float dx, float dy, float threshold) {
        float absX = Math.abs(dx);
        float absY = Math.abs(dy);
        if (absX < threshold && absY < threshold) return null;
        if (absX >= absY) return dx > 0 ? SWIPE_RIGHT : SWIPE_LEFT;
        return dy > 0 ? SWIPE_DOWN : SWIPE_UP;
    }
}
