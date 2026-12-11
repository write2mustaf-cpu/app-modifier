package com.webtoapp.clone;

import android.animation.ValueAnimator;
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
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

import java.io.InputStream;

public class CloneInjectedButton extends FrameLayout {

    public interface Listener {
        void onOpen();

        void onHidden(String activityClass);
    }

    private static final long IDLE_FADE_DELAY_MS = 4000L;
    private static final float IDLE_ALPHA = 0.45f;
    private static final float PRESS_SCALE = 0.92f;
    private static final int DRAG_SLOP_DP = 6;
    private static final int DROP_ZONE_DP = 72;
    private static final int ICON_MAX_PX = 128;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dropZonePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dropCrossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shapePath = new Path();
    private final RectF shapeRect = new RectF();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private CloneConfig config;
    private Listener listener;
    private Bitmap icon;
    private String activityClass = "";
    private int sizePx;
    private int borderPx;
    private int dropZonePx;

    private float downRawX;
    private float downRawY;
    private float startX;
    private float startY;
    private boolean dragging;
    private boolean overDropZone;
    private boolean idle;

    private final Runnable idleRunnable = new Runnable() {
        @Override
        public void run() {
            if (!dragging) {
                idle = true;
                animate().alpha(IDLE_ALPHA).setDuration(220).start();
            }
        }
    };

    public CloneInjectedButton(Context context, CloneConfig config) {
        super(context);
        this.config = config;
        this.activityClass = context.getClass().getName();
        init();
    }

    public CloneInjectedButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        if (config == null) config = new CloneConfig();
        float density = getResources().getDisplayMetrics().density;
        int sizeDp = Math.max(36, Math.min(96, config.floatingSizeDp));
        sizePx = Math.round(sizeDp * density);
        borderPx = Math.round(Math.max(0, config.buttonBorderWidthDp) * density);
        dropZonePx = Math.round(DROP_ZONE_DP * density);

        setWillNotDraw(false);
        setClickable(true);
        setFocusable(false);
        setElevation(Math.round(Math.max(0, config.buttonElevationDp) * density));
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerRadius());
            }
        });

        setAlpha(clampOpacity(config.floatingOpacity));

        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
        textPaint.setTextSize(sizePx * 0.34f);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(borderPx);
        borderPaint.setColor(parseColor(config.buttonBorderColor, 0x40FFFFFF));

        dropZonePaint.setColor(0xCC111827);
        dropCrossPaint.setColor(0xFFFFFFFF);
        dropCrossPaint.setStyle(Paint.Style.STROKE);
        dropCrossPaint.setStrokeWidth(2f * density);
        dropCrossPaint.setStrokeCap(Paint.Cap.ROUND);

        icon = loadIcon(config.buttonIconAsset);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(sizePx, sizePx);
        setLayoutParams(params);
        scheduleIdleFade();
    }

    private float cornerRadius() {
        if (config == null) return sizePx / 2f;
        if ("SQUARE".equalsIgnoreCase(config.buttonShape)) return sizePx * 0.24f;
        if ("CAPSULE".equalsIgnoreCase(config.buttonShape)) return sizePx * 0.32f;
        return sizePx / 2f;
    }

    private float clampOpacity(int opacity) {
        int clamped = Math.max(20, Math.min(100, opacity));
        return clamped / 100f;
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

    public void flashPressed() {
        animate().scaleX(1f).scaleY(1f).setDuration(120).start();
    }

    private void scheduleIdleFade() {
        handler.removeCallbacks(idleRunnable);
        if (config != null && config.buttonIdleFade) {
            handler.postDelayed(idleRunnable, IDLE_FADE_DELAY_MS);
        }
    }

    private void wake() {
        if (idle) {
            idle = false;
            animate().alpha(clampOpacity(config.floatingOpacity)).setDuration(150).start();
        }
        scheduleIdleFade();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        post(new Runnable() {
            @Override
            public void run() {
                clampIntoParent();
            }
        });
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        invalidateOutline();
        buildShader();
    }

    private void buildShader() {
        int start = parseColor(config.buttonColorStart, 0xFF5B3FD1);
        int end = parseColor(config.buttonColorEnd, 0xFF8B5CF6);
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

        String label = config.buttonText == null ? "" : config.buttonText.trim();
        if (icon != null) {
            int inset = Math.round(getWidth() * 0.22f);
            canvas.drawBitmap(
                    icon,
                    null,
                    new RectF(inset, inset, getWidth() - inset, getHeight() - inset),
                    iconPaint
            );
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
                wake();
                downRawX = event.getRawX();
                downRawY = event.getRawY();
                startX = getX();
                startY = getY();
                dragging = false;
                if (config.buttonPressAnimation) {
                    animate().scaleX(PRESS_SCALE).scaleY(PRESS_SCALE).setDuration(90).start();
                }
                return true;
            case MotionEvent.ACTION_MOVE: {
                float dx = event.getRawX() - downRawX;
                float dy = event.getRawY() - downRawY;
                if (!dragging && Math.hypot(dx, dy) > DRAG_SLOP_DP * density()) {
                    dragging = true;
                }
                if (dragging) {
                    moveTo(startX + dx, startY + dy);
                    overDropZone = isOverDropZone(event.getRawX(), event.getRawY());
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                if (config.buttonPressAnimation) {
                    animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
                if (dragging) {
                    if (isOverDropZone(event.getRawX(), event.getRawY())) {
                        hide();
                        return true;
                    }
                    overDropZone = false;
                    invalidate();
                    snapToEdge();
                    persistPosition();
                } else {
                    open();
                }
                scheduleIdleFade();
                return true;
            }
            default:
                return super.onTouchEvent(event);
        }
    }

    private float density() {
        return getResources().getDisplayMetrics().density;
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

    private void open() {
        if (listener != null) listener.onOpen();
    }

    private void hide() {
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
        float maxX = Math.max(0, parent.getWidth() - getWidth());
        boolean rtl = isRtl();
        float targetX;
        if (getX() + getWidth() / 2f < parent.getWidth() / 2f) {
            targetX = rtl ? maxX : 0f;
        } else {
            targetX = rtl ? 0f : maxX;
        }
        animate().x(targetX).setDuration(180).setInterpolator(new DecelerateInterpolator()).start();
    }

    private boolean isRtl() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            return getLayoutDirection() == LAYOUT_DIRECTION_RTL;
        }
        return false;
    }

    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        handler.post(new Runnable() {
            @Override
            public void run() {
                clampIntoParent();
            }
        });
    }

    private void clampIntoParent() {
        View parent = (View) getParent();
        if (parent == null) return;
        moveTo(getX(), getY());
    }

    void restorePosition(SharedPreferences prefs, String key) {
        activityClass = key;
        float ratioX = prefs.getFloat(CloneActivityRouter.keyButtonX() + key, -1f);
        float ratioY = prefs.getFloat(CloneActivityRouter.keyButtonY() + key, -1f);
        if (ratioX < 0f || ratioY < 0f) {
            ratioX = isRtl() ? 0.02f : 0.92f;
            ratioY = 0.55f;
        }
        final float x = ratioX;
        final float y = ratioY;
        post(new Runnable() {
            @Override
            public void run() {
                View parent = (View) getParent();
                if (parent == null) return;
                float maxX = Math.max(0, parent.getWidth() - getWidth());
                float maxY = Math.max(0, parent.getHeight() - getHeight());
                setX(Math.max(0, Math.min(maxX, maxX * x)));
                setY(Math.max(0, Math.min(maxY, maxY * y)));
            }
        });
    }

    void persistPosition() {
        View parent = (View) getParent();
        if (parent == null) return;
        float maxX = Math.max(1, parent.getWidth() - getWidth());
        float maxY = Math.max(1, parent.getHeight() - getHeight());
        float ratioX = Math.max(0f, Math.min(1f, getX() / maxX));
        float ratioY = Math.max(0f, Math.min(1f, getY() / maxY));
        getContext().getSharedPreferences("clone_injection", Context.MODE_PRIVATE)
                .edit()
                .putFloat(CloneActivityRouter.keyButtonX() + activityClass, ratioX)
                .putFloat(CloneActivityRouter.keyButtonY() + activityClass, ratioY)
                .apply();
    }

    static int parseColor(String value, int fallback) {
        if (value == null) return fallback;
        String trimmed = value.trim();
        if (!trimmed.startsWith("#")) return fallback;
        try {
            if (trimmed.length() == 7) {
                return Color.parseColor(trimmed);
            }
            if (trimmed.length() == 9) {
                long parsed = Long.parseLong(trimmed.substring(1), 16);
                return (int) parsed;
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }
}
