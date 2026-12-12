package com.webtoapp.clone;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

import com.webtoapp.clone.modder.GestureDispatcher;
import com.webtoapp.clone.modder.GestureTracker;
import com.webtoapp.clone.modder.ModderConfig;
import com.webtoapp.clone.modder.ModderGestures;

import java.io.InputStream;

public class CloneInjectedButton extends FrameLayout {

    public interface Listener {
        void onGesture(String gesture);

        void onHidden(String activityClass);
    }

    private static final long IDLE_FADE_DELAY_MS = 4000L;
    private static final float IDLE_ALPHA = 0.45f;
    private static final float DORMANT_ALPHA = 0.18f;
    private static final float DORMANT_SCALE = 0.78f;
    private static final float PRESS_SCALE = 0.92f;
    private static final int DRAG_SLOP_DP = 6;
    private static final int SWIPE_THRESHOLD_DP = 40;
    private static final int DROP_ZONE_DP = 72;
    private static final int ICON_MAX_PX = 128;
    private static final long LONG_PRESS_MS = 500L;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dropZonePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dropCrossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shapePath = new Path();
    private final RectF shapeRect = new RectF();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private ModderConfig config;
    private Listener listener;
    private GestureTracker tracker;
    private GestureDispatcher dispatcher;
    private Bitmap icon;
    private String activityClass = "";
    private int sizePx;
    private int borderPx;
    private int dropZonePx;

    private float startX;
    private float startY;
    private boolean dragging;
    private boolean overDropZone;
    private boolean dormant;
    private boolean wakeTap;
    private boolean positionApplied;

    private final Runnable idleRunnable = new Runnable() {
        @Override
        public void run() {
            if (dragging) return;
            if (config.autoHideSeconds > 0) {
                dormant = true;
                animate().alpha(DORMANT_ALPHA)
                        .scaleX(DORMANT_SCALE)
                        .scaleY(DORMANT_SCALE)
                        .setDuration(240)
                        .start();
            } else if (config.idleFade) {
                animate().alpha(IDLE_ALPHA).setDuration(220).start();
            }
        }
    };

    private final Runnable longPressRunnable = new Runnable() {
        @Override
        public void run() {
            if (tracker == null || tracker.isMoved()) return;
            tracker.markLongPress();
            if (config.pressAnimation) {
                animate().scaleX(1f).scaleY(1f).setDuration(90).start();
            }
            dispatcher.longPress();
        }
    };

    public void pulse() {
        if (dormant) return;
        animate().cancel();
        animate().scaleX(1.22f).scaleY(1.22f).setDuration(170)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        animate().scaleX(1f).scaleY(1f).setDuration(170).start();
                    }
                })
                .start();
    }

    public CloneInjectedButton(Context context, ModderConfig config) {
        super(context);
        this.config = config == null ? new ModderConfig() : config;
        this.activityClass = context.getClass().getName();
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;
        int sizeDp = Math.max(36, Math.min(96, config.sizeDp));
        sizePx = Math.round(sizeDp * density);
        borderPx = Math.round(Math.max(0, config.borderWidthDp) * density);
        dropZonePx = Math.round(DROP_ZONE_DP * density);

        tracker = new GestureTracker(DRAG_SLOP_DP * density, SWIPE_THRESHOLD_DP * density);
        dispatcher = new GestureDispatcher(new GestureDispatcher.Sink() {
            @Override
            public void onGesture(String gesture) {
                if (listener != null) listener.onGesture(gesture);
            }
        });

        setWillNotDraw(false);
        setClickable(true);
        setFocusable(false);
        setElevation(Math.max(0, config.elevationDp) * density);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerRadius());
            }
        });
        setAlpha(clampOpacity(config.opacity));

        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
        textPaint.setTextSize(sizePx * 0.34f);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(borderPx);
        borderPaint.setColor(parseColor(config.borderColor, 0x40FFFFFF));

        dropZonePaint.setColor(0xCC111827);
        dropCrossPaint.setColor(0xFFFFFFFF);
        dropCrossPaint.setStyle(Paint.Style.STROKE);
        dropCrossPaint.setStrokeWidth(2f * density);
        dropCrossPaint.setStrokeCap(Paint.Cap.ROUND);

        icon = loadIcon(config.iconAsset);

        setLayoutParams(new FrameLayout.LayoutParams(sizePx, sizePx));
        scheduleIdleFade();
    }

    private float cornerRadius() {
        if ("SQUARE".equalsIgnoreCase(config.shape)) return sizePx * 0.24f;
        if ("CAPSULE".equalsIgnoreCase(config.shape)) return sizePx * 0.32f;
        return sizePx / 2f;
    }

    private float clampOpacity(int percent) {
        return Math.max(0.2f, Math.min(1f, percent / 100f));
    }

    private Bitmap loadIcon(String asset) {
        if (asset == null || asset.isEmpty()) return null;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        decodeAsset(asset, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        BitmapFactory.Options options = new BitmapFactory.Options();
        int sample = 1;
        int largest = Math.max(bounds.outWidth, bounds.outHeight);
        while (largest / 2 >= ICON_MAX_PX) {
            largest /= 2;
            sample *= 2;
        }
        options.inSampleSize = sample;
        return decodeAsset(asset, options);
    }

    private Bitmap decodeAsset(String asset, BitmapFactory.Options options) {
        InputStream stream = null;
        try {
            stream = getContext().getAssets().open(asset);
            return BitmapFactory.decodeStream(stream, null, options);
        } catch (Exception error) {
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

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public boolean isDormant() {
        return dormant;
    }

    public void flashPressed() {
        animate().scaleX(1f).scaleY(1f).setDuration(120).start();
    }

    private void scheduleIdleFade() {
        handler.removeCallbacks(idleRunnable);
        if (config.autoHideSeconds > 0) {
            handler.postDelayed(idleRunnable, config.autoHideSeconds * 1000L);
        } else if (config.idleFade) {
            handler.postDelayed(idleRunnable, IDLE_FADE_DELAY_MS);
        }
    }

    private void wake() {
        if (dormant) {
            dormant = false;
            animate().alpha(clampOpacity(config.opacity))
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(160)
                    .start();
        } else if (getAlpha() < clampOpacity(config.opacity) - 0.01f) {
            animate().alpha(clampOpacity(config.opacity)).setDuration(150).start();
        }
        scheduleIdleFade();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        post(new Runnable() {
            @Override
            public void run() {
                applyConfiguredPosition();
            }
        });
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacksAndMessages(null);
        if (dispatcher != null) dispatcher.release();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (changed || !positionApplied) {
            applyConfiguredPosition();
        }
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        invalidateOutline();
        buildShader();
    }

    private void buildShader() {
        int start = parseColor(config.colorStart, 0xFF5B3FD1);
        int end = parseColor(config.colorEnd, 0xFF8B5CF6);
        if (start == end) {
            fillPaint.setShader(null);
            fillPaint.setColor(start);
            return;
        }
        fillPaint.setShader(new LinearGradient(
                0, 0, getWidth(), getHeight(), start, end, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float radius = cornerRadius();
        shapeRect.set(0, 0, getWidth(), getHeight());
        shapePath.reset();
        shapePath.addRoundRect(shapeRect, radius, radius, Path.Direction.CW);

        canvas.drawPath(shapePath, fillPaint);
        if (borderPx > 0) {
            canvas.drawPath(shapePath, borderPaint);
        }

        String label = config.text == null ? "" : config.text.trim();
        if (icon != null) {
            int inset = Math.round(getWidth() * 0.22f);
            canvas.drawBitmap(icon, null, new RectF(inset, inset, getWidth() - inset, getHeight() - inset), iconPaint);
        } else if (!label.isEmpty()) {
            Paint.FontMetrics metrics = textPaint.getFontMetrics();
            float baseline = getHeight() / 2f - (metrics.ascent + metrics.descent) / 2f;
            canvas.drawText(label, getWidth() / 2f, baseline, textPaint);
        } else {
            drawGlyph(canvas);
        }

        if (overDropZone) {
            drawDropZone(canvas);
        }
    }

    private void drawGlyph(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float span = getWidth() * 0.18f;
        dropCrossPaint.setColor(Color.WHITE);
        dropCrossPaint.setStrokeWidth(Math.max(2f, getWidth() * 0.045f));
        canvas.drawLine(cx - span, cy, cx + span, cy, dropCrossPaint);
        canvas.drawLine(cx, cy - span, cx, cy + span, dropCrossPaint);
    }

    private void drawDropZone(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        canvas.drawCircle(cx, cy, getWidth() * 0.42f, dropZonePaint);
        float arm = getWidth() * 0.16f;
        canvas.drawLine(cx - arm, cy - arm, cx + arm, cy + arm, dropCrossPaint);
        canvas.drawLine(cx + arm, cy - arm, cx - arm, cy + arm, dropCrossPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                wakeTap = dormant;
                wake();
                tracker.down(event.getRawX(), event.getRawY(), event.getEventTime());
                startX = getX();
                startY = getY();
                dragging = false;
                overDropZone = false;
                handler.postDelayed(longPressRunnable, LONG_PRESS_MS);
                if (config.pressAnimation) {
                    animate().scaleX(PRESS_SCALE).scaleY(PRESS_SCALE).setDuration(90).start();
                }
                return true;
            case MotionEvent.ACTION_MOVE: {
                tracker.move(event.getRawX(), event.getRawY());
                if (!config.isDraggable()) return true;
                if (!dragging && tracker.isMoved()) {
                    dragging = true;
                    handler.removeCallbacks(longPressRunnable);
                }
                if (dragging) {
                    moveTo(
                            startX + (event.getRawX() - tracker.downX()),
                            startY + (event.getRawY() - tracker.downY())
                    );
                    overDropZone = isOverDropZone(event.getRawX(), event.getRawY());
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                handler.removeCallbacks(longPressRunnable);
                if (config.pressAnimation) {
                    animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
                boolean wasDormant = wakeTap;
                wakeTap = false;
                if (dragging) {
                    if (isOverDropZone(event.getRawX(), event.getRawY())) {
                        overDropZone = false;
                        invalidate();
                        hide();
                        return true;
                    }
                    overDropZone = false;
                    invalidate();
                    if (config.snapToEdge) snapToEdge();
                    persistPosition();
                } else {
                    String gesture = tracker.release(event.getRawX(), event.getRawY());
                    if (gesture != null && !wasDormant) {
                        if (ModderGestures.TAP.equals(gesture)) {
                            dispatcher.tap();
                        } else {
                            dispatcher.swipe(gesture);
                        }
                    }
                }
                scheduleIdleFade();
                return true;
            }
            default:
                return super.onTouchEvent(event);
        }
    }

    private boolean isOverDropZone(float rawX, float rawY) {
        View parent = (View) getParent();
        if (parent == null) return false;
        int[] location = new int[2];
        parent.getLocationOnScreen(location);
        float cx = location[0] + parent.getWidth() / 2f;
        float cy = location[1] + parent.getHeight() - dropZonePx * 0.9f;
        return Math.hypot(rawX - cx, rawY - cy) < dropZonePx;
    }

    private void hide() {
        handler.removeCallbacksAndMessages(null);
        animate().alpha(0f).scaleX(0.6f).scaleY(0.6f).setDuration(160)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        if (listener != null) listener.onHidden(activityClass);
                    }
                })
                .start();
    }

    private void moveTo(float x, float y) {
        View parent = (View) getParent();
        if (parent == null) return;
        float maxX = Math.max(0, parent.getWidth() - getWidth());
        float maxY = Math.max(0, parent.getHeight() - getHeight());
        setX(Math.max(0, Math.min(maxX, x)));
        setY(Math.max(0, Math.min(maxY, y)));
    }

    private void snapToEdge() {
        View parent = (View) getParent();
        if (parent == null) return;
        animate().x(snapTargetX()).setDuration(180).setInterpolator(new DecelerateInterpolator()).start();
    }

    public float snapTargetX() {
        View parent = (View) getParent();
        if (parent == null) return getX();
        float maxX = Math.max(0, parent.getWidth() - getWidth());
        boolean leftHalf = getX() + getWidth() / 2f < parent.getWidth() / 2f;
        return leftHalf == !isRtl() ? 0f : maxX;
    }

    private boolean isRtl() {
        return getLayoutDirection() == LAYOUT_DIRECTION_RTL;
    }

    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        handler.post(new Runnable() {
            @Override
            public void run() {
                applyConfiguredPosition();
            }
        });
    }

    void applyConfiguredPosition() {
        View parent = (View) getParent();
        if (parent == null || parent.getWidth() == 0) return;
        float maxX = Math.max(0, parent.getWidth() - getWidth());
        float maxY = Math.max(0, parent.getHeight() - getHeight());
        float ratioX = config.fixedX;
        float ratioY = config.fixedY;
        if (config.rememberPosition) {
            SharedPreferences prefs = prefs();
            ratioX = prefs.getFloat(CloneActivityRouter.keyButtonX() + activityClass, ratioX);
            ratioY = prefs.getFloat(CloneActivityRouter.keyButtonY() + activityClass, ratioY);
        }
        setX(Math.max(0, Math.min(maxX, maxX * ratioX)));
        setY(Math.max(0, Math.min(maxY, maxY * ratioY)));
        positionApplied = true;
    }

    public void restorePosition(SharedPreferences prefs, String key) {
        activityClass = key;
        applyConfiguredPosition();
    }

    public void persistPosition() {
        if (!config.rememberPosition) return;
        View parent = (View) getParent();
        if (parent == null) return;
        float maxX = Math.max(1, parent.getWidth() - getWidth());
        float maxY = Math.max(1, parent.getHeight() - getHeight());
        prefs().edit()
                .putFloat(CloneActivityRouter.keyButtonX() + activityClass, Math.max(0f, Math.min(1f, getX() / maxX)))
                .putFloat(CloneActivityRouter.keyButtonY() + activityClass, Math.max(0f, Math.min(1f, getY() / maxY)))
                .apply();
    }

    private SharedPreferences prefs() {
        return getContext().getSharedPreferences("clone_injection", Context.MODE_PRIVATE);
    }

    static int parseColor(String value, int fallback) {
        if (value == null) return fallback;
        String trimmed = value.trim();
        if (!trimmed.startsWith("#")) return fallback;
        try {
            if (trimmed.length() == 7) return Color.parseColor(trimmed);
            if (trimmed.length() == 9) return (int) Long.parseLong(trimmed.substring(1), 16);
        } catch (Exception ignored) {
        }
        return fallback;
    }
}
