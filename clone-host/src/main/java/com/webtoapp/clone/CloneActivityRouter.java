package com.webtoapp.clone;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;

import com.webtoapp.clone.modder.FloatingButtonController;
import com.webtoapp.clone.modder.ModderConfig;

import java.lang.ref.WeakReference;

public final class CloneActivityRouter {

    private static final String KEY_BUTTON_X = "button_x_";
    private static final String KEY_BUTTON_Y = "button_y_";

    private static volatile boolean installed;
    private static CloneConfig config;
    private static ModderConfig modder;
    private static WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static FloatingButtonController controller;

    private CloneActivityRouter() {
    }

    public static void install(Context context) {
        if (installed) return;
        Context appContext = context.getApplicationContext();
        if (!(appContext instanceof Application)) return;

        CloneConfig loaded = readConfig(appContext);
        ModderConfig loadedModder = ModderConfig.load(appContext);
        if (loaded == null && loadedModder == null) return;
        if (loaded != null && !loaded.hasInjectionTargets()) return;

        ((Application) appContext).registerActivityLifecycleCallbacks(new Callbacks());
        config = loaded;
        modder = loadedModder != null ? loadedModder : ModderConfig.fromCloneConfig(loaded);
        if (modder == null || !modder.enabled) return;
        if (!modder.allActivities && modder.activities.isEmpty()) return;
        installed = true;
        CloneDiagnostics.log("Modder router installed for "
                + (modder.allActivities ? "all activities" : modder.activities.size() + " activities"));
    }

    public static boolean isInstalled() {
        return installed;
    }

    static void installWith(Application application, CloneConfig loaded) {
        installWith(application, loaded, ModderConfig.fromCloneConfig(loaded));
    }

    static void installWith(Application application, CloneConfig loaded, ModderConfig loadedModder) {
        config = loaded;
        modder = loadedModder;
        application.registerActivityLifecycleCallbacks(new Callbacks());
        installed = true;
    }

    static void resetForTest() {
        detach();
        installed = false;
        config = null;
        modder = null;
        currentActivity = new WeakReference<>(null);
    }

    static CloneConfig config() {
        return config;
    }

    static ModderConfig modder() {
        return modder;
    }

    static Activity currentActivity() {
        return currentActivity.get();
    }

    static FloatingButtonController controller() {
        return controller;
    }

    static boolean shouldHook(Activity activity) {
        if (modder == null || activity == null) return false;
        if (isOwnComponent(activity)) return false;
        if (config != null && !config.floatingEnabled) return false;
        if (!modder.enabled) return false;
        return modder.injectsInto(activity.getClass().getName());
    }

    private static boolean isOwnComponent(Activity activity) {
        return activity.getClass().getName().startsWith("com.webtoapp.clone.");
    }

    private static CloneConfig readConfig(Context context) {
        try {
            return CloneConfig.parse(ModderConfig.readAsset(context.getAssets(), "clone_config.json"));
        } catch (Exception error) {
            return null;
        }
    }

    private static void attach(Activity activity) {
        if (!shouldHook(activity)) return;
        FloatingButtonController existing = controller;
        if (existing != null && existing.isAttached()
                && existing.config() == modder
                && currentActivity.get() == activity) {
            existing.attach();
            return;
        }
        detach();
        try {
            FloatingButtonController created = new FloatingButtonController(activity, modder);
            controller = created;
            created.attach();
        } catch (Exception error) {
            CloneDiagnostics.log("Modder attach failed for " + activity.getClass().getName() + ": " + error);
        }
    }

    private static void detach() {
        FloatingButtonController existing = controller;
        controller = null;
        if (existing != null) {
            try {
                existing.detach();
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
            FloatingButtonController existing = controller;
            if (existing != null) {
                existing.onResume();
            }
            attach(activity);
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (currentActivity.get() == activity) {
                detach();
                currentActivity = new WeakReference<>(null);
            }
        }
    }
}
