package com.webtoapp.clone.modder;

import android.app.Activity;
import android.view.ViewGroup;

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

    private CloneInjectedButton button;
    private boolean hiddenByUser;

    public FloatingButtonController(Activity activity, ModderConfig config) {
        this.activity = activity;
        this.config = config;
        this.context = new ModderContext(activity, config, this);
    }

    public ModderConfig config() {
        return config;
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
            button.bringToFront();
            return;
        }
        if (hiddenByUser) return;
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) return;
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
            button = view;
        } catch (Exception error) {
            CloneDiagnostics.log("Modder attach failed: " + error);
        }
    }

    void handleGesture(String gesture) {
        List<ModderConfig.ActionSpec> actions = config.actionsFor(gesture);
        if (!actions.isEmpty()) {
            ActionRegistry.execute(context, actions);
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
        ModderMenuView.show(context, menuItems(), new ModderMenuView.DismissListener() {
            @Override
            public void onDismissed() {
            }
        });
    }

    public List<ModderConfig.MenuItem> menuItems() {
        if (!config.menu.isEmpty()) return config.menu;
        List<ModderConfig.MenuItem> derived = new ArrayList<>();
        for (String gesture : ModderGestures.ALL) {
            for (ModderConfig.ActionSpec spec : config.actionsFor(gesture)) {
                if ("menu".equals(spec.type) || "none".equals(spec.type)) continue;
                derived.add(new ModderConfig.MenuItem(ModderLabels.of(spec.type), spec));
            }
        }
        return derived;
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

    public void detach() {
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
