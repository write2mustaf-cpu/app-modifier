package com.webtoapp.clone;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Handler;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;

public class CloneWindow {

    public interface ActionHandler {
        void onLaunchTarget();

        void onNextWindow(WindowSpec next);

        boolean onSubmit(CloneWindow window, WindowSpec spec, String input);

        default void onOpenPackage(String packageName) {
        }

        default void onShowHtml(String assetName, String title) {
        }

        default void onAiChat(WindowSpec.Button button) {
        }
    }

    private static CloneWindow active;
    private static int activePriority;

    private final Dialog dialog;
    private final CloneWindowView view;
    private final Handler handler;
    private int secondsLeft;
    private Runnable ticker;
    private Runnable onDismissed;
    private boolean dismissedNotified;

    private CloneWindow(Dialog dialog, CloneWindowView view, Handler handler) {
        this.dialog = dialog;
        this.view = view;
        this.handler = handler;
    }

    public static boolean isShowing() {
        return active != null;
    }

    public static void dismissActive() {
        CloneWindow current = active;
        active = null;
        activePriority = 0;
        if (current != null) current.dismiss();
    }

    public static CloneWindow show(Activity activity, WindowSpec spec, int priority,
                                   Handler handler, ActionHandler actionHandler) {
        if (activity == null || activity.isFinishing() || spec == null) return null;
        if (active != null) {
            if (activePriority > priority) return null;
            active.dismiss();
        }

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        final CloneWindow[] holder = new CloneWindow[1];
        CloneWindowView view = new CloneWindowView(activity, spec,
                (windowSpec, button) -> handleAction(windowSpec, button, holder[0], actionHandler));
        View content = view.build();
        dialog.setContentView(content);
        dialog.setCancelable(spec.closable);
        dialog.setCanceledOnTouchOutside(spec.closable && !spec.draggable);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams params = window.getAttributes();
            params.dimAmount = 0.55f;
            params.gravity = spec.draggable
                    ? Gravity.TOP | Gravity.START
                    : Gravity.CENTER;
            if (spec.draggable) {
                params.x = CloneWindowView.dp(activity, 16);
                params.y = CloneWindowView.dp(activity, 80);
            }
            window.setAttributes(params);
        }

        CloneWindow window2 = new CloneWindow(dialog, view, handler);
        holder[0] = window2;
        active = window2;
        activePriority = priority;

        if (window != null) CloneWindowView.applySize(activity, window, spec);

        dialog.setOnDismissListener(d -> {
            window2.stopTicker();
            if (active == window2) {
                active = null;
                activePriority = 0;
            }
            if (!window2.dismissedNotified && window2.onDismissed != null) {
                window2.dismissedNotified = true;
                window2.onDismissed.run();
            }
        });

        if (spec.draggable) enableDrag(activity, dialog, content);
        animate(content, spec.animation);
        dialog.show();
        if (window != null) CloneWindowView.applySize(activity, window, spec);
        window2.startCountdown(spec, content);

        return window2;
    }

    private static void handleAction(WindowSpec spec, WindowSpec.Button button,
                                     CloneWindow window, ActionHandler handler) {
        String action = button.action == null ? WindowSpec.ACTION_CLOSE : button.action;
        Context context = window == null ? null : window.dialog.getContext();
        switch (action) {
            case WindowSpec.ACTION_OPEN_URL:
                openUrl(context, button.value);
                window.dismiss();
                break;
            case WindowSpec.ACTION_COPY:
                copy(context, button.value);
                window.dismiss();
                break;
            case WindowSpec.ACTION_SHARE:
                share(context, button.value);
                window.dismiss();
                break;
            case WindowSpec.ACTION_LAUNCH:
                window.dismiss();
                if (handler != null) handler.onLaunchTarget();
                break;
            case WindowSpec.ACTION_SUBMIT:
                boolean handled = handler != null
                        && handler.onSubmit(window, spec, window.inputText());
                if (!handled) window.dismiss();
                break;
            case WindowSpec.ACTION_NEXT:
                window.dismiss();
                if (handler != null) handler.onNextWindow(null);
                break;
            case WindowSpec.ACTION_OPEN_PACKAGE:
                window.dismiss();
                if (handler != null) handler.onOpenPackage(button.value);
                break;
            case WindowSpec.ACTION_SHOW_HTML:
                window.dismiss();
                if (handler != null) handler.onShowHtml(button.htmlAsset, spec.title);
                break;
            case WindowSpec.ACTION_AI_CHAT:
                window.dismiss();
                if (handler != null) handler.onAiChat(button);
                break;
            case WindowSpec.ACTION_CLOSE:
            default:
                window.dismiss();
                break;
        }
    }

    public static void openUrl(Context context, String url) {
        if (context == null || url == null) return;
        String value = url.trim();
        if (!value.startsWith("http://") && !value.startsWith("https://")) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(value));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception ignored) {
        }
    }

    public static void copy(Context context, String value) {
        if (context == null || value == null) return;
        try {
            ClipboardManager manager =
                    (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (manager != null) manager.setPrimaryClip(ClipData.newPlainText("text", value));
        } catch (Exception ignored) {
        }
    }

    public static void share(Context context, String value) {
        if (context == null || value == null) return;
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, value);
            Intent chooser = Intent.createChooser(intent, null);
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(chooser);
        } catch (Exception ignored) {
        }
    }

    private void startCountdown(WindowSpec spec, View content) {
        if (spec.autoCloseSeconds <= 0) return;
        secondsLeft = spec.autoCloseSeconds;
        view.updateCountdown(secondsLeft);
        ticker = new Runnable() {
            @Override
            public void run() {
                secondsLeft--;
                if (secondsLeft <= 0) {
                    dismiss();
                    return;
                }
                view.updateCountdown(secondsLeft);
                handler.postDelayed(this, 1000);
            }
        };
        handler.postDelayed(ticker, 1000);
    }

    private void stopTicker() {
        if (ticker != null) handler.removeCallbacks(ticker);
        ticker = null;
    }

    public void setOnDismissListener(Runnable listener) {
        this.onDismissed = listener;
    }

    public String inputText() {
        return view.inputText();
    }

    public void showInputError(String message) {
        view.showInputError(message);
    }

    public void dismiss() {
        stopTicker();
        try {
            if (dialog.isShowing()) dialog.dismiss();
        } catch (Exception ignored) {
        }
    }

    private static void animate(View content, String animation) {
        if (content == null) return;
        if ("NONE".equalsIgnoreCase(animation)) return;
        content.setAlpha(0f);
        content.setScaleX(0.92f);
        content.setScaleY(0.92f);
        content.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    private static void enableDrag(Activity activity, Dialog dialog, View content) {
        Window window = dialog.getWindow();
        if (window == null) return;
        final float[] delta = new float[2];
        content.setOnTouchListener((v, event) -> {
            WindowManager.LayoutParams params = window.getAttributes();
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    delta[0] = event.getRawX() - params.x;
                    delta[1] = event.getRawY() - params.y;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    params.x = (int) (event.getRawX() - delta[0]);
                    params.y = (int) (event.getRawY() - delta[1]);
                    window.setAttributes(params);
                    return true;
                default:
                    return false;
            }
        });
    }
}
