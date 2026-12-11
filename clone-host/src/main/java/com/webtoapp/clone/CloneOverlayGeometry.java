package com.webtoapp.clone;

public final class CloneOverlayGeometry {

    private CloneOverlayGeometry() {
    }

    public static int clamp(int value, int max) {
        if (value < 0) return 0;
        if (value > max) return max;
        return value;
    }

    public static int maxOffset(int screenSize, int viewSize) {
        if (screenSize <= 0) return 0;
        int max = screenSize - viewSize;
        return Math.max(0, max);
    }

    public static int clampX(int x, int screenWidth, int viewSize) {
        if (screenWidth <= 0) return Math.max(0, x);
        return clamp(x, maxOffset(screenWidth, viewSize));
    }

    public static int clampY(int y, int screenHeight, int viewSize) {
        if (screenHeight <= 0) return Math.max(0, y);
        return clamp(y, maxOffset(screenHeight, viewSize));
    }
}
