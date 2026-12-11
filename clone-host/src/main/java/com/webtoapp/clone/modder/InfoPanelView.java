package com.webtoapp.clone.modder;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

public final class InfoPanelView extends LinearLayout {

    private static InfoPanelView active;

    private final TextView fpsView;
    private final TextView memoryView;
    private final TextView activityView;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private long frames;
    private long windowStart;
    private boolean attachedToChoreographer;

    private final Choreographer.FrameCallback frameCallback = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            frames++;
            if (attachedToChoreographer) {
                Choreographer.getInstance().postFrameCallback(this);
            }
        }
    };

    private final Runnable refresh = new Runnable() {
        @Override
        public void run() {
            long now = System.currentTimeMillis();
            long elapsed = Math.max(1L, now - windowStart);
            float fps = frames * 1000f / elapsed;
            fpsView.setText(String.format(Locale.US, "FPS %.0f", fps));
            frames = 0;
            windowStart = now;

            Debug.MemoryInfo info = new Debug.MemoryInfo();
            Debug.getMemoryInfo(info);
            memoryView.setText(String.format(Locale.US, "RAM %d MB", info.getTotalPss() / 1024));
            handler.postDelayed(this, 1000L);
        }
    };

    private InfoPanelView(Activity activity) {
        super(activity);
        setOrientation(VERTICAL);
        int padding = Math.round(10f * activity.getResources().getDisplayMetrics().density);
        setPadding(padding, padding / 2, padding, padding / 2);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xCC0B1020);
        background.setCornerRadius(12f * activity.getResources().getDisplayMetrics().density);
        setBackground(background);

        fpsView = line(activity, "FPS --");
        memoryView = line(activity, "RAM --");
        activityView = line(activity, activity.getClass().getSimpleName());
        addView(fpsView);
        addView(memoryView);
        addView(activityView);

        windowStart = System.currentTimeMillis();
        setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                toggle(getContext() instanceof Activity ? (Activity) getContext() : null);
            }
        });
    }

    private TextView line(Activity activity, String text) {
        TextView view = new TextView(activity);
        view.setText(text);
        view.setTextColor(Color.parseColor("#E5E7EB"));
        view.setTextSize(11f);
        return view;
    }

    public static void toggle(ModderContext context) {
        toggle(context.activity());
    }

    public static void toggle(Activity activity) {
        if (activity == null) return;
        if (active != null) {
            active.detach();
            return;
        }
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) return;
        InfoPanelView panel = new InfoPanelView(activity);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        int margin = Math.round(8f * activity.getResources().getDisplayMetrics().density);
        params.topMargin = margin;
        params.leftMargin = margin;
        root.addView(panel, params);
        panel.start();
        active = panel;
    }

    private void start() {
        attachedToChoreographer = true;
        Choreographer.getInstance().postFrameCallback(frameCallback);
        handler.postDelayed(refresh, 1000L);
    }

    private void detach() {
        attachedToChoreographer = false;
        Choreographer.getInstance().removeFrameCallback(frameCallback);
        handler.removeCallbacksAndMessages(null);
        ViewGroup parent = (ViewGroup) getParent();
        if (parent != null) parent.removeView(this);
        if (active == this) active = null;
    }

    public static void dismiss() {
        InfoPanelView panel = active;
        active = null;
        if (panel != null) panel.detach();
    }

    public static boolean isShowing() {
        return active != null;
    }
}
