package com.webtoapp.clone.modder;

import android.app.Activity;
import android.widget.Toast;

import com.webtoapp.clone.CloneDiagnostics;
import com.webtoapp.clone.CloneInjectedButton;

public final class ModderBadge {

    private static boolean shown;

    private ModderBadge() {
    }

    static void showOnce(final Activity activity, final CloneInjectedButton view) {
        if (shown) return;
        shown = true;
        try {
            Toast.makeText(activity, "الزر العائم يعمل — اسحبه لتغيير موضعه", Toast.LENGTH_LONG).show();
        } catch (Throwable error) {
            CloneDiagnostics.log("badge toast failed: " + error);
        }
        view.postDelayed(new Runnable() {
            @Override
            public void run() {
                view.pulse();
            }
        }, 120L);
        view.postDelayed(new Runnable() {
            @Override
            public void run() {
                view.pulse();
            }
        }, 1400L);
        view.postDelayed(new Runnable() {
            @Override
            public void run() {
                view.pulse();
            }
        }, 2700L);
        CloneDiagnostics.log("badge: first attach confirmed on " + activity.getClass().getName());
    }

    static void resetForTest() {
        shown = false;
    }
}
