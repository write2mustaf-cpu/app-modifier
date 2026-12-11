package com.webtoapp.clone;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import java.io.InputStream;
import java.lang.ref.WeakReference;

public final class CloneActivityRouter {

    private static final String CONFIG_ASSET = "clone_config.json";
    private static final String PREFS = "clone_injection";
    private static final String KEY_BUTTON_X = "button_x_";
    private static final String KEY_BUTTON_Y = "button_y_";
    private static final String KEY_HIDDEN = "hidden_";

    private static volatile boolean installed;
    private static CloneConfig config;
    private static WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static CloneInjectedButton attachedButton;
    private static String attachedClass = "";

    private CloneActivityRouter() {
    }

    public static void install(Context context) {
        if (installed) return;
        Context appContext = context.getApplicationContext();
        if (!(appContext instanceof Application)) return;

        CloneConfig loaded = readConfig(appContext);
        if (loaded == null) return;
        if (!loaded.hasInjectionTargets()) return;

        config = loaded;
        ((Application) appContext).registerActivityLifecycleCallbacks(new Callbacks());
        installed = true;
        CloneDiagnostics.log("Injection router installed for "
                + (loaded.injectAllActivities ? "all activities" : loaded.targetActivities.size() + " activities"));
    }

    public static boolean isInstalled() {
        return installed;
    }

    static void installWith(Application application, CloneConfig loaded) {
        config = loaded;
        application.registerActivityLifecycleCallbacks(new Callbacks());
        installed = true;
    }

    static void resetForTest() {
        detach();
        installed = false;
        config = null;
        currentActivity = new WeakReference<>(null);
    }

    static CloneConfig config() {
        return config;
    }

    static Activity currentActivity() {
        return currentActivity.get();
    }

    static boolean shouldHook(Activity activity) {
        if (config == null || activity == null) return false;
        if (isOwnComponent(activity)) return false;
        return config.injectsInto(activity.getClass().getName());
    }

    private static boolean isOwnComponent(Activity activity) {
        String name = activity.getClass().getName();
        return name.startsWith("com.webtoapp.clone.");
    }

    private static CloneConfig readConfig(Context context) {
        InputStream stream = null;
        try {
            stream = context.getAssets().open(CONFIG_ASSET);
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = stream.read(buffer)) > 0) out.write(buffer, 0, read);
            return CloneConfig.parse(new String(out.toByteArray(), "UTF-8"));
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

    private static void attach(Activity activity) {
        if (!shouldHook(activity)) return;
        if (config == null || !config.floatingEnabled || !config.announcementEnabled) return;

        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) return;

        String className = activity.getClass().getName();
        if (attachedButton != null && className.equals(attachedClass)) {
            attachedButton.bringToFront();
            return;
        }
        detach();

        if (hiddenFor(activity, className)) return;

        try {
            CloneInjectedButton button = new CloneInjectedButton(activity, config);
            button.restorePosition(prefs(activity), className);
            button.setListener(new CloneInjectedButton.Listener() {
                @Override
                public void onOpen() {
                    CloneInjectedButton owner = attachedButton;
                    Activity host = currentActivity.get();
                    if (host == null) return;
                    try {
                        host.startActivity(new android.content.Intent(host, ClonePanelActivity.class));
                    } catch (Exception error) {
                        CloneDiagnostics.log("Panel launch failed: " + error);
                    }
                    if (owner != null) owner.flashPressed();
                }

                @Override
                public void onHidden(String activityClass) {
                    prefs(activity).edit().putBoolean(KEY_HIDDEN + activityClass, true).apply();
                    detach();
                }
            });
            root.addView(button);
            attachedButton = button;
            attachedClass = className;
        } catch (Exception error) {
            CloneDiagnostics.log("Injection attach failed for " + className + ": " + error);
        }
    }

    private static boolean hiddenFor(Activity activity, String className) {
        return prefs(activity).getBoolean(KEY_HIDDEN + className, false);
    }

    static void resetHidden(Activity activity, String className) {
        prefs(activity).edit().remove(KEY_HIDDEN + className).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static void detach() {
        CloneInjectedButton button = attachedButton;
        attachedButton = null;
        attachedClass = "";
        if (button != null) {
            try {
                button.persistPosition();
                ViewGroup parent = (ViewGroup) button.getParent();
                if (parent != null) parent.removeView(button);
            } catch (Exception ignored) {
            }
        }
    }

    static String keyButtonX() {
        return KEY_BUTTON_X;
    }

    static String keyButtonY() {
        return KEY_BUTTON_Y;
    }

    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            currentActivity = new WeakReference<>(activity);
            attach(activity);
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityResumed(Activity activity) {
            currentActivity = new WeakReference<>(activity);
            if (attachedButton != null && !activity.getClass().getName().equals(attachedClass)) {
                detach();
            }
            attach(activity);
        }

        @Override
        public void onActivityPaused(Activity activity) {
            CloneInjectedButton button = attachedButton;
            if (button != null) button.persistPosition();
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (attachedButton != null && activity.getClass().getName().equals(attachedClass)) {
                detach();
            }
            if (currentActivity.get() == activity) {
                currentActivity = new WeakReference<>(null);
            }
        }
    }
}
