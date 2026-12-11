package com.webtoapp.clone.modder;

import android.app.Activity;
import android.content.SharedPreferences;
import android.view.ViewGroup;
import android.widget.Toast;

import com.webtoapp.clone.CloneDiagnostics;

public final class ModderContext {

    public static final String PREFS = "modder_runtime";

    private final Activity activity;
    private final ModderConfig config;
    private final FloatingButtonController controller;

    public ModderContext(Activity activity, ModderConfig config, FloatingButtonController controller) {
        this.activity = activity;
        this.config = config;
        this.controller = controller;
    }

    public Activity activity() {
        return activity;
    }

    public ModderConfig config() {
        return config;
    }

    public FloatingButtonController controller() {
        return controller;
    }

    public ViewGroup root() {
        return activity.findViewById(android.R.id.content);
    }

    public SharedPreferences prefs() {
        return activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE);
    }

    public void toast(String message) {
        try {
            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
        } catch (Exception error) {
            CloneDiagnostics.log("Modder toast failed: " + error);
        }
    }

    public String qualify(String className) {
        String name = className == null ? "" : className.trim();
        if (name.isEmpty()) return name;
        if (name.startsWith(".")) return activity.getPackageName() + name;
        String original = config == null ? "" : config.targetPackage;
        if (!original.isEmpty() && name.startsWith(original)) {
            return activity.getPackageName() + name.substring(original.length());
        }
        return name;
    }

    public void log(String message) {
        CloneDiagnostics.log("Modder: " + message);
    }
}
