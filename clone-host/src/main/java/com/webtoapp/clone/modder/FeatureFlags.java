package com.webtoapp.clone.modder;

import android.content.Context;
import android.content.SharedPreferences;

public final class FeatureFlags {

    public static final String PREFS = "modder_features";
    public static final String ACTIVATION = "activation";
    public static final String ANNOUNCEMENT = "announcement";

    private FeatureFlags() {
    }

    public static boolean isDisabled(Context context, String feature) {
        return prefs(context).getBoolean(feature + "_off", false);
    }

    public static boolean toggle(Context context, String feature) {
        SharedPreferences prefs = prefs(context);
        boolean disabled = !prefs.getBoolean(feature + "_off", false);
        prefs.edit().putBoolean(feature + "_off", disabled).apply();
        return disabled;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
