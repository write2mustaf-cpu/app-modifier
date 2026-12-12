package com.webtoapp.clone.modder;

import android.content.Context;
import android.content.res.AssetManager;

import com.webtoapp.clone.CloneConfig;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ModderConfig {

    public static final String ASSET = "modder_config.json";

    public static final class ActionSpec {
        public final String type;
        public final String value;
        public final int delayMs;

        ActionSpec(String type, String value, int delayMs) {
            this.type = type == null ? "none" : type;
            this.value = value == null ? "" : value;
            this.delayMs = Math.max(0, Math.min(5000, delayMs));
        }

        public boolean isConfigured() {
            return !"none".equals(type) && !type.isEmpty();
        }
    }

    public static final class MenuItem {
        public final String label;
        public final ActionSpec action;

        MenuItem(String label, ActionSpec action) {
            this.label = label == null ? "" : label;
            this.action = action;
        }
    }

    public String lockPassword = "";
    public boolean scheduleEnabled = false;
    public int scheduleStartHour = 8;
    public int scheduleEndHour = 22;
    public int scheduleDaysMask = 0;
    public String mode = "DRAGGABLE";
    public float fixedX = 0.92f;
    public float fixedY = 0.55f;
    public int sizeDp = 52;
    public int opacity = 90;
    public int autoHideSeconds = 0;
    public boolean snapToEdge = true;
    public boolean rememberPosition = true;
    public boolean gestureToggle = true;
    public boolean reappearOnResume = true;
    public boolean hideOnKeyboard = false;
    public boolean allActivities = false;
    public boolean enabled = false;
    public String targetPackage = "";

    public String shape = "CIRCLE";
    public String text = "";
    public String iconAsset = "";
    public String colorStart = "#5B3FD1";
    public String colorEnd = "#8B5CF6";
    public String borderColor = "#40FFFFFF";
    public int borderWidthDp = 1;
    public int elevationDp = 6;
    public boolean pressAnimation = true;
    public boolean idleFade = true;

    public final List<String> activities = new ArrayList<>();
    public final Map<String, List<ActionSpec>> events = new LinkedHashMap<>();
    public final List<MenuItem> menu = new ArrayList<>();

    public boolean isDraggable() {
        return "DRAGGABLE".equalsIgnoreCase(mode);
    }

    public List<ActionSpec> actionsFor(String gesture) {
        List<ActionSpec> found = events.get(gesture);
        return found == null ? new ArrayList<ActionSpec>() : found;
    }

    public boolean hasActions() {
        for (List<ActionSpec> list : events.values()) {
            if (list != null && !list.isEmpty()) return true;
        }
        return false;
    }

    public boolean injectsInto(String className) {
        if (className == null) return false;
        if (allActivities) return true;
        for (String target : activities) {
            if (className.equals(target) || className.startsWith(target + "$")) return true;
        }
        return false;
    }

    public static ModderConfig load(Context context) {
        try {
            return parse(readAsset(context.getAssets(), ASSET));
        } catch (Exception error) {
            return null;
        }
    }

    public static String readAsset(AssetManager assets, String name) throws Exception {
        InputStream stream = null;
        try {
            stream = assets.open(name);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = stream.read(buffer)) > 0) out.write(buffer, 0, read);
            return new String(out.toByteArray(), "UTF-8");
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public static ModderConfig parse(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        ModderConfig config = new ModderConfig();
        config.enabled = root.optBoolean("enabled", false);
        config.allActivities = root.optBoolean("allActivities", false);
        config.targetPackage = root.optString("targetPackage", "");

        JSONArray targets = root.optJSONArray("activities");
        if (targets != null) {
            for (int i = 0; i < targets.length(); i++) {
                String target = targets.optString(i, "").trim();
                if (!target.isEmpty()) config.activities.add(target);
            }
        }

        JSONObject behavior = root.optJSONObject("behavior");
        if (behavior != null) {
            config.mode = behavior.optString("mode", "DRAGGABLE");
            config.fixedX = (float) clamp(behavior.optDouble("fixedX", 0.92), 0.0, 1.0);
            config.fixedY = (float) clamp(behavior.optDouble("fixedY", 0.55), 0.0, 1.0);
            config.sizeDp = (int) clamp(behavior.optInt("sizeDp", 52), 36, 96);
            config.opacity = (int) clamp(behavior.optInt("opacity", 90), 20, 100);
            config.autoHideSeconds = (int) clamp(behavior.optInt("autoHideSeconds", 0), 0, 120);
            config.snapToEdge = behavior.optBoolean("snapToEdge", true);
            config.rememberPosition = behavior.optBoolean("rememberPosition", true);
            config.gestureToggle = behavior.optBoolean("gestureToggle", true);
            config.reappearOnResume = behavior.optBoolean("reappearOnResume", true);
            config.hideOnKeyboard = behavior.optBoolean("hideOnKeyboard", false);
        }

        config.lockPassword = root.optString("lockPassword", "");
        JSONObject schedule = root.optJSONObject("schedule");
        if (schedule != null) {
            config.scheduleEnabled = schedule.optBoolean("enabled", false);
            config.scheduleStartHour = (int) clamp(schedule.optInt("startHour", 8), 0, 23);
            config.scheduleEndHour = (int) clamp(schedule.optInt("endHour", 22), 0, 23);
            config.scheduleDaysMask = schedule.optInt("daysMask", 0);
        }
        JSONObject button = root.optJSONObject("button");
        if (button != null) {
            config.shape = button.optString("shape", "CIRCLE");
            config.text = button.optString("text", "");
            config.iconAsset = button.optString("iconAsset", "");
            config.colorStart = button.optString("colorStart", "#5B3FD1");
            config.colorEnd = button.optString("colorEnd", "#8B5CF6");
            config.borderColor = button.optString("borderColor", "#40FFFFFF");
            config.borderWidthDp = (int) clamp(button.optInt("borderWidthDp", 1), 0, 8);
            config.elevationDp = (int) clamp(button.optInt("elevationDp", 6), 0, 24);
            config.pressAnimation = button.optBoolean("pressAnimation", true);
            config.idleFade = button.optBoolean("idleFade", true);
        }

        JSONObject events = root.optJSONObject("events");
        if (events != null) {
            for (String gesture : ModderGestures.ALL) {
                JSONArray list = events.optJSONArray(gesture);
                if (list == null) continue;
                List<ActionSpec> actions = new ArrayList<>();
                for (int i = 0; i < list.length(); i++) {
                    ActionSpec spec = specOf(list.optJSONObject(i));
                    if (spec != null && spec.isConfigured() && ActionRegistry.supports(spec.type)) {
                        actions.add(spec);
                    }
                }
                if (!actions.isEmpty()) config.events.put(gesture, actions);
            }
        }

        JSONArray menu = root.optJSONArray("menu");
        if (menu != null) {
            for (int i = 0; i < menu.length(); i++) {
                JSONObject item = menu.optJSONObject(i);
                if (item == null) continue;
                ActionSpec spec = specOf(item.optJSONObject("action"));
                String label = item.optString("label", "").trim();
                if (spec != null && spec.isConfigured()
                        && ActionRegistry.supports(spec.type) && !label.isEmpty()) {
                    config.menu.add(new MenuItem(label, spec));
                }
            }
        }

        return config;
    }

    private static ActionSpec specOf(JSONObject object) {
        if (object == null) return null;
        return new ActionSpec(
                object.optString("type", "none"),
                object.optString("value", ""),
                object.optInt("delayMs", 0)
        );
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static ModderConfig fromCloneConfig(CloneConfig legacy) {
        ModderConfig config = new ModderConfig();
        if (legacy == null) return config;
        config.enabled = legacy.overlayEnabled;
        config.allActivities = legacy.injectAllActivities;
        if (legacy.targetActivities != null) config.activities.addAll(legacy.targetActivities);
        config.sizeDp = legacy.floatingSizeDp;
        config.opacity = legacy.floatingOpacity;
        config.shape = legacy.buttonShape;
        config.text = legacy.buttonText;
        config.iconAsset = legacy.buttonIconAsset;
        config.colorStart = legacy.buttonColorStart;
        config.colorEnd = legacy.buttonColorEnd;
        config.borderColor = legacy.buttonBorderColor;
        config.borderWidthDp = legacy.buttonBorderWidthDp;
        config.elevationDp = legacy.buttonElevationDp;
        config.pressAnimation = legacy.buttonPressAnimation;
        config.idleFade = legacy.buttonIdleFade;
        List<ActionSpec> tap = new ArrayList<>();
        tap.add(new ActionSpec("menu", "", 0));
        config.events.put(ModderGestures.TAP, tap);
        return config;
    }
}
