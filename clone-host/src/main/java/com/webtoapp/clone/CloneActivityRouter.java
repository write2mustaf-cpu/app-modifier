package com.webtoapp.clone;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;

import com.webtoapp.clone.modder.FloatingButtonController;
import com.webtoapp.clone.modder.ModderOverlayHost;
import com.webtoapp.clone.modder.ModderSchedule;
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
        if (!(appContext instanceof Application)) {
            CloneDiagnostics.log("inject: skipped, context is not an Application");
            return;
        }

        CloneConfig loaded = readConfig(appContext);
        ModderConfig loadedModder = ModderConfig.load(appContext);
        if (loaded == null && loadedModder == null) {
            CloneDiagnostics.log("inject: no clone_config.json and no modder_config.json");
            return;
        }
        if (loadedModder == null) {
            loadedModder = ModderConfig.fromCloneConfig(loaded);
            CloneDiagnostics.log("inject: modder_config.json missing, derived from clone_config");
        }
        if (loadedModder == null || !loadedModder.enabled) {
            CloneDiagnostics.log("inject: button disabled in config");
            return;
        }
        if (!loadedModder.allActivities && loadedModder.activities.isEmpty()) {
            CloneDiagnostics.log("inject: no target activities and allActivities is off");
            return;
        }

        ((Application) appContext).registerActivityLifecycleCallbacks(new Callbacks());
        config = loaded;
        modder = loadedModder;
        installed = true;
        CloneDiagnostics.log("inject: router installed, scope="
                + (modder.allActivities ? "all activities" : modder.activities.size() + " activities")
                + ", targets=" + modder.activities);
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

    public static ModderConfig modder() {
        return modder;
    }

    public static Activity currentActivity() {
        return currentActivity.get();
    }

    public static FloatingButtonController controller() {
        return controller;
    }

    static boolean shouldHook(Activity activity) {
        if (modder == null || activity == null) return false;
        if (isOwnComponent(activity)) return false;
        if (!modder.enabled) return false;
        if (!ModderSchedule.isActive(modder)) {
            CloneDiagnostics.log("inject: outside the button schedule, skipping "
                    + activity.getClass().getName());
            return false;
        }
        boolean hooked = modder.injectsInto(activity.getClass().getName());
        if (!hooked) {
            CloneDiagnostics.log("inject: " + activity.getClass().getName() + " is outside the injection scope");
        }
        return hooked;
    }

    private static boolean isOwnComponent(Activity activity) {
        String name = activity.getClass().getName();
        return name.equals("com.webtoapp.clone.CloneLauncherActivity")
                || name.equals("com.webtoapp.clone.ClonePanelActivity")
                || name.equals("com.webtoapp.clone.modder.ModderCaptureActivity");
    }

    private static CloneConfig readConfig(Context context) {
        try {
            return CloneConfig.parse(ModderConfig.readAsset(context.getAssets(), "clone_config.json"));
        } catch (Exception error) {
            return null;
        }
    }

    private static void attach(Activity activity) {
        if (modder != null && !ModderSchedule.isActive(modder)) {
            ModderOverlayHost.hide();
            return;
        }
        if (!shouldHook(activity)) return;
        FloatingButtonController existing = controller;
        if (existing != null && existing.config() == modder
                && existing.activity() == activity) {
            existing.attach();
            return;
        }
        detach();
        try {
            FloatingButtonController created = new FloatingButtonController(activity, modder);
            controller = created;
            created.attach();
        } catch (Throwable error) {
            CloneDiagnostics.log("inject: attach threw for " + activity.getClass().getName() + ": " + error);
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
