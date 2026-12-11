package com.webtoapp.clone.modder;

public final class GestureTracker {

    private final float dragSlopPx;
    private final float swipeThresholdPx;

    private float downX;
    private float downY;
    private long downTime;
    private boolean moved;
    private boolean longPressFired;

    public GestureTracker(float dragSlopPx, float swipeThresholdPx) {
        this.dragSlopPx = dragSlopPx;
        this.swipeThresholdPx = swipeThresholdPx;
    }

    public void down(float x, float y, long time) {
        downX = x;
        downY = y;
        downTime = time;
        moved = false;
        longPressFired = false;
    }

    public void move(float x, float y) {
        if (moved) return;
        if (distance(x, y) > dragSlopPx) moved = true;
    }

    public boolean isMoved() {
        return moved;
    }

    public boolean shouldLongPress(long time, long timeoutMs) {
        return !moved && !longPressFired && time - downTime >= timeoutMs;
    }

    public void markLongPress() {
        longPressFired = true;
    }

    public boolean longPressFired() {
        return longPressFired;
    }

    public String release(float x, float y) {
        if (longPressFired) return null;
        float dx = x - downX;
        float dy = y - downY;
        if (!moved) return ModderGestures.TAP;
        return ModderGestures.swipeFor(dx, dy, swipeThresholdPx);
    }

    public float distance(float x, float y) {
        return (float) Math.hypot(x - downX, y - downY);
    }

    public float downX() {
        return downX;
    }

    public float downY() {
        return downY;
    }
}
