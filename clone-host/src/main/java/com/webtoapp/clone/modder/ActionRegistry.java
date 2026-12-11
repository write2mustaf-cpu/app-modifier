package com.webtoapp.clone.modder;

import android.os.Handler;
import android.os.Looper;

import com.webtoapp.clone.CloneDiagnostics;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ActionRegistry {

    private static final Map<String, ModderAction> ACTIONS = new LinkedHashMap<>();
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    static {
        for (ModderAction action : ModderActions.builtIns()) {
            ACTIONS.put(action.id(), action);
        }
    }

    private ActionRegistry() {
    }

    public static ModderAction find(String id) {
        return ACTIONS.get(id);
    }

    public static boolean supports(String id) {
        return ACTIONS.containsKey(id);
    }

    public static void execute(ModderContext context, List<ModderConfig.ActionSpec> actions) {
        if (actions == null || actions.isEmpty()) return;
        long accumulated = 0L;
        for (final ModderConfig.ActionSpec spec : actions) {
            if (spec == null || !spec.isConfigured()) continue;
            accumulated += spec.delayMs;
            final long delay = accumulated;
            Runnable runnable = new Runnable() {
                @Override
                public void run() {
                    executeOne(context, spec);
                }
            };
            if (delay <= 0L) {
                runnable.run();
            } else {
                HANDLER.postDelayed(runnable, delay);
            }
        }
    }

    public static void executeOne(ModderContext context, ModderConfig.ActionSpec spec) {
        if (spec == null || !spec.isConfigured()) return;
        ModderAction action = ACTIONS.get(spec.type);
        if (action == null) {
            CloneDiagnostics.log("Modder: unknown action " + spec.type);
            return;
        }
        try {
            action.execute(context, spec.value);
        } catch (Throwable error) {
            CloneDiagnostics.log("Modder action " + spec.type + " failed: " + error);
        }
    }
}
