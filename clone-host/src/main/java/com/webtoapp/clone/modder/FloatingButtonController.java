package com.webtoapp.clone.modder;

import android.app.Activity;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Toast;

import com.webtoapp.clone.CloneDiagnostics;
import com.webtoapp.clone.CloneInjectedButton;

import java.util.ArrayList;
import java.util.List;

public final class FloatingButtonController {

    public static final String PREFS = "clone_injection";
    public static final String KEY_HIDDEN = "hidden_";

    private final Activity activity;
    private final ModderConfig config;
    private final ModderContext context;

    private static final int MAX_ATTACH_ATTEMPTS = 4;
    private static final long ATTACH_RETRY_MS = 120L;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private CloneInjectedButton button;
    private boolean hiddenByUser;
    private int attachAttempts;
    private boolean decorFallback;
    private ViewTreeObserver.OnGlobalLayoutListener keyboardListener;
    private boolean keyboardShown;

    public FloatingButtonController(Activity activity, ModderConfig config) {
        this.activity = activity;
        this.config = config;
        this.context = new ModderContext(activity, config, this);
    }

    public ModderConfig config() {
        return config;
    }

    public Activity activity() {
        return activity;
    }

    public ModderContext context() {
        return context;
    }

    public CloneInjectedButton button() {
        return button;
    }

    public boolean isHiddenByUser() {
        return hiddenByUser;
    }

    public boolean isAttached() {
        return button != null && button.getParent() != null;
    }

    public void attach() {
        if (button != null) {
            if (button.getParent() != null) {
                button.bringToFront();
                return;
            }
            button = null;
        }
        if (hiddenByUser) {
            CloneDiagnostics.log("inject: button hidden by user on " + activity.getClass().getName());
            return;
        }
        ViewGroup root = resolveRoot();
        if (root == null) {
            retryAttach();
            return;
        }
        try {
            final CloneInjectedButton view = new CloneInjectedButton(activity, config);
            view.setListener(new CloneInjectedButton.Listener() {
                @Override
                public void onGesture(String gesture) {
                    handleGesture(gesture);
                }

                @Override
                public void onHidden(String activityClass) {
                    hideButton();
                }
            });
            view.restorePosition(
                    activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE),
                    activity.getClass().getName()
            );
            root.addView(view);
            view.bringToFront();
            view.setTranslationZ(config.elevationDp + 12f);
            button = view;
            attachAttempts = 0;
            CloneDiagnostics.log("inject: button attached to " + activity.getClass().getName()
                    + " via " + (decorFallback ? "decor" : "content"));
            ModderDiagnostics.markAttached(activity, root, view);
            ModderBadge.showOnce(activity, view);
            ModderOverlayHost.hide();
            installKeyboardWatch(root);
        } catch (Throwable error) {
            CloneDiagnostics.log("inject: attach failed on " + activity.getClass().getName() + ": " + error);
            ModderDiagnostics.markFailure("attach: " + error);
            retryAttach();
        }
    }

    private void installKeyboardWatch(final View root) {
        if (!config.hideOnKeyboard) return;
        try {
            final ViewTreeObserver observer = root.getViewTreeObserver();
            keyboardListener = new ViewTreeObserver.OnGlobalLayoutListener() {
                private final Rect frame = new Rect();

                @Override
                public void onGlobalLayout() {
                    if (button == null) return;
                    root.getWindowVisibleDisplayFrame(frame);
                    int hidden = root.getRootView().getHeight() - frame.bottom;
                    boolean typing = hidden > root.getRootView().getHeight() * 0.15f;
                    if (typing == keyboardShown) return;
                    keyboardShown = typing;
                    CloneDiagnostics.log("inject: keyboard " + (typing ? "shown" : "hidden"));
                    button.setAlpha(typing ? 0.12f : 1f);
                    button.setClickable(!typing);
                }
            };
            observer.addOnGlobalLayoutListener(keyboardListener);
        } catch (Throwable error) {
            CloneDiagnostics.log("inject: keyboard watch failed: " + error);
        }
    }

    private void removeKeyboardWatch(View root) {
        if (keyboardListener == null) return;
        try {
            ViewTreeObserver observer = root.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnGlobalLayoutListener(keyboardListener);
        } catch (Throwable ignored) {
        }
        keyboardListener = null;
        keyboardShown = false;
    }

    private ViewGroup resolveRoot() {
        decorFallback = false;
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content != null) return content;
        try {
            android.view.Window window = activity.getWindow();
            if (window == null) return null;
            android.view.View decor = window.getDecorView();
            if (decor instanceof ViewGroup) {
                decorFallback = true;
                CloneDiagnostics.log("inject: content view missing, falling back to the decor view");
                return (ViewGroup) decor;
            }
        } catch (Throwable error) {
            CloneDiagnostics.log("inject: decor fallback failed: " + error);
        }
        return null;
    }

    private void retryAttach() {
        if (attachAttempts >= MAX_ATTACH_ATTEMPTS) {
            CloneDiagnostics.log("inject: giving up after " + attachAttempts + " attempts on "
                    + activity.getClass().getName());
            ModderDiagnostics.markFailure("no attach point after " + attachAttempts + " attempts");
            escalateToOverlay();
            return;
        }
        attachAttempts++;
        CloneDiagnostics.log("inject: retry " + attachAttempts + " scheduled for "
                + activity.getClass().getName());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                attach();
            }
        }, ATTACH_RETRY_MS * attachAttempts);
    }

    void handleGesture(String gesture) {
        final List<ModderConfig.ActionSpec> actions = config.actionsFor(gesture);
        if (!actions.isEmpty()) {
            ModderLock.guard(context, new Runnable() {
                @Override
                public void run() {
                    ActionRegistry.execute(context, actions);
                }
            });
            return;
        }
        if (!config.gestureToggle) return;
        if (ModderGestures.SWIPE_DOWN.equals(gesture)) {
            hideButton();
        } else if (ModderGestures.SWIPE_UP.equals(gesture) && button != null) {
            button.flashPressed();
        }
    }

    public void showMenu() {
        if (button != null) button.flashPressed();
        ModderLock.guard(context, new Runnable() {
            @Override
            public void run() {
                ModderMenuView.show(context, menuItems(), new ModderMenuView.DismissListener() {
                    @Override
                    public void onDismissed() {
                    }
                });
            }
        });
    }

    public List<ModderConfig.MenuItem> menuItems() {
        return menuItemsFor(config);
    }

    public static List<ModderConfig.MenuItem> menuItemsFor(ModderConfig source) {
        List<ModderConfig.MenuItem> items = new ArrayList<>();
        if (source == null) return items;
        if (!source.menu.isEmpty()) {
            items.addAll(source.menu);
        } else {
            for (String gesture : ModderGestures.ALL) {
                for (ModderConfig.ActionSpec spec : source.actionsFor(gesture)) {
                    if ("menu".equals(spec.type) || "none".equals(spec.type)) continue;
                    items.add(new ModderConfig.MenuItem(ModderLabels.of(spec.type), spec));
                }
            }
        }
        items.add(new ModderConfig.MenuItem(
                ModderLabels.of("diagnose"),
                new ModderConfig.ActionSpec("diagnose", "", 0)
        ));
        return items;
    }

    public void hideButton() {
        hiddenByUser = true;
        activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_HIDDEN + activity.getClass().getName(), true)
                .apply();
        removeButton();
    }

    public void onResume() {
        if (config.reappearOnResume) {
            hiddenByUser = false;
            activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE)
                    .edit()
                    .remove(KEY_HIDDEN + activity.getClass().getName())
                    .apply();
        } else {
            hiddenByUser = activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE)
                    .getBoolean(KEY_HIDDEN + activity.getClass().getName(), false);
        }
        attach();
    }

    private void escalateToOverlay() {
        try {
            boolean allowed = com.webtoapp.clone.CloneOverlayService.canDraw(activity);
            CloneDiagnostics.log("inject: overlay escalation, canDrawOverlays=" + allowed);
            ModderDiagnostics.record("escalated to overlay, allowed=" + allowed);
            if (ModderOverlayHost.show(activity, config)) {
                Toast.makeText(activity, "الزر يعمل كنافذة عائمة فوق التطبيق", Toast.LENGTH_LONG).show();
                return;
            }
            if (!allowed) {
                com.webtoapp.clone.CloneOverlayService.requestPermission(activity);
                Toast.makeText(activity,
                        "تعذّر إرفاق الزر بالنافذة. امنح إذن العرض فوق التطبيقات ليظهر كنافذة عائمة",
                        Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(activity, "تعذّر إظهار الزر في هذه الشاشة", Toast.LENGTH_LONG).show();
            }
        } catch (Throwable error) {
            CloneDiagnostics.log("inject: overlay escalation failed: " + error);
        }
    }

    public void detach() {
        handler.removeCallbacksAndMessages(null);
        ViewGroup attachedRoot = button == null ? null : (ViewGroup) button.getParent();
        if (attachedRoot != null) removeKeyboardWatch(attachedRoot);
        ModderMenuView.dismissAll();
        InfoPanelView.dismiss();
        TimerOverlay.dismiss();
        removeButton();
    }

    private void removeButton() {
        CloneInjectedButton view = button;
        button = null;
        if (view == null) return;
        try {
            view.persistPosition();
            ViewGroup parent = (ViewGroup) view.getParent();
            if (parent != null) parent.removeView(view);
        } catch (Exception error) {
            CloneDiagnostics.log("Modder detach failed: " + error);
        }
    }
}
