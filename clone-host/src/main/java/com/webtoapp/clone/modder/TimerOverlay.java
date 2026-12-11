package com.webtoapp.clone.modder;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.Locale;

public final class TimerOverlay {

    private static TextView active;
    private static Handler handler;

    private TimerOverlay() {
    }

    public static void show(final ModderContext context, final int seconds) {
        dismiss();
        final Activity activity = context.activity();
        final ViewGroup root = context.root();
        if (root == null) return;

        final TextView label = new TextView(activity);
        label.setTextColor(Color.WHITE);
        label.setTextSize(16f);
        label.setGravity(Gravity.CENTER);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xCC111827);
        background.setCornerRadius(28f * activity.getResources().getDisplayMetrics().density);
        label.setBackground(background);
        int padding = Math.round(16f * activity.getResources().getDisplayMetrics().density);
        label.setPadding(padding, padding / 2, padding, padding / 2);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.topMargin = Math.round(64f * activity.getResources().getDisplayMetrics().density);
        root.addView(label, params);

        active = label;
        handler = new Handler(Looper.getMainLooper());
        final int[] remaining = {seconds};
        final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (remaining[0] < 0) {
                    dismiss();
                    return;
                }
                label.setText(String.format(Locale.US, "%02d:%02d", remaining[0] / 60, remaining[0] % 60));
                remaining[0]--;
                if (handler != null) handler.postDelayed(this, 1000L);
            }
        };
        label.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        handler.post(tick);
    }

    public static void dismiss() {
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
            handler = null;
        }
        TextView view = active;
        active = null;
        if (view != null) {
            ViewGroup parent = (ViewGroup) view.getParent();
            if (parent != null) parent.removeView(view);
        }
    }

    public static boolean isShowing() {
        return active != null;
    }
}
