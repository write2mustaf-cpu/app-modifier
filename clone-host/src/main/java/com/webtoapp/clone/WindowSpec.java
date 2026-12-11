package com.webtoapp.clone;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class WindowSpec {

    public static final String ACTION_CLOSE = "CLOSE";
    public static final String ACTION_OPEN_URL = "OPEN_URL";
    public static final String ACTION_COPY = "COPY";
    public static final String ACTION_SHARE = "SHARE";
    public static final String ACTION_LAUNCH = "LAUNCH";
    public static final String ACTION_NEXT = "NEXT";
    public static final String ACTION_SUBMIT = "SUBMIT";
    public static final String ACTION_OPEN_PACKAGE = "OPEN_PACKAGE";
    public static final String ACTION_SHOW_HTML = "SHOW_HTML";
    public static final String ACTION_AI_CHAT = "AI_CHAT";

    public static class Button {
        public String id = "";
        public String text = "";
        public String style = "PRIMARY";
        public String action = ACTION_CLOSE;
        public String value = "";
        public String htmlAsset = "";
        public String aiEndpoint = "";
        public String aiKey = "";
        public String aiModel = "";
        public String aiPrompt = "";
    }

    public String theme = "LIGHT";
    public int background = 0;
    public int textColor = 0;
    public int accent = 0;
    public int cornerRadiusDp = 20;
    public int widthPercent = 88;
    public int heightPercent = 0;
    public boolean draggable = false;
    public String animation = "SCALE";
    public int autoCloseSeconds = 0;
    public boolean countdownVisible = false;
    public boolean closable = true;
    public boolean showIcon = true;
    public String iconAsset = "";
    public int iconSizeDp = 56;
    public String iconPosition = "TOP";
    public String title = "";
    public String content = "";
    public boolean contentIsHtml = false;
    public String countdownText = "";
    public String inputHint = "";
    public boolean inputSecret = false;
    public List<Button> buttons = new ArrayList<>();

    public boolean isDark() {
        return "DARK".equalsIgnoreCase(theme);
    }

    public boolean hasColorBackground() {
        return background != 0;
    }

    public boolean hasColorText() {
        return textColor != 0;
    }

    public boolean hasAccent() {
        return accent != 0;
    }

    public boolean hasInput() {
        return inputHint != null && !inputHint.isEmpty();
    }

    public static WindowSpec parse(JSONObject json) {
        return parse(json, null);
    }

    public static WindowSpec parse(JSONObject json, javax.crypto.SecretKey secretsKey) {
        if (json == null) return null;
        WindowSpec spec = new WindowSpec();
        spec.theme = json.optString("theme", "LIGHT");
        spec.background = parseColor(json.optString("background", ""));
        spec.textColor = parseColor(json.optString("textColor", ""));
        spec.accent = parseColor(json.optString("accent", ""));
        spec.cornerRadiusDp = json.optInt("cornerRadius", 20);
        spec.widthPercent = clamp(json.optInt("widthPercent", 88), 40, 100);
        spec.heightPercent = clamp(json.optInt("heightPercent", 0), 0, 100);
        spec.draggable = json.optBoolean("draggable", false);
        spec.animation = json.optString("animation", "SCALE");
        spec.autoCloseSeconds = Math.max(0, json.optInt("autoCloseSeconds", 0));
        spec.countdownVisible = json.optBoolean("countdownVisible", false);
        spec.closable = json.optBoolean("closable", true);
        spec.showIcon = json.optBoolean("showIcon", true);
        spec.iconAsset = json.optString("iconAsset", "");
        spec.iconSizeDp = clamp(json.optInt("iconSize", 56), 24, 160);
        spec.iconPosition = json.optString("iconPosition", "TOP");
        spec.title = json.optString("title", "");
        spec.content = json.optString("content", "");
        spec.contentIsHtml = json.optBoolean("contentIsHtml", false);
        spec.countdownText = json.optString("countdownText", "");
        spec.inputHint = json.optString("inputHint", "");
        spec.inputSecret = json.optBoolean("inputSecret", false);

        JSONArray array = json.optJSONArray("buttons");
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) continue;
                Button button = new Button();
                button.id = item.optString("id", "btn" + i);
                button.text = item.optString("text", "");
                button.style = item.optString("style", "PRIMARY");
                button.action = item.optString("action", ACTION_CLOSE);
                button.value = item.optString("value", "");
                button.htmlAsset = item.optString("htmlAsset", "");
                button.aiEndpoint = item.optString("aiEndpoint", "");
                button.aiKey = item.optString("aiKey", "");
                if (button.aiKey.isEmpty() && secretsKey != null) {
                    String encrypted = item.optString("aiKeyEnc", "");
                    if (!encrypted.isEmpty()) {
                        String decrypted = CloneSecrets.decryptString(secretsKey, encrypted);
                        if (decrypted != null) button.aiKey = decrypted;
                    }
                }
                button.aiModel = item.optString("aiModel", "");
                button.aiPrompt = item.optString("aiPrompt", "");
                if (!button.text.isEmpty()) spec.buttons.add(button);
            }
        }
        if (spec.buttons.isEmpty()) {
            Button close = new Button();
            close.id = "default_close";
            close.text = "OK";
            close.action = ACTION_CLOSE;
            spec.buttons.add(close);
        }
        return spec;
    }

    public static WindowSpec parse(String json) {
        if (json == null || json.trim().isEmpty()) return null;
        try {
            return parse(new JSONObject(json));
        } catch (Exception e) {
            return null;
        }
    }

    public JSONObject toJson() {
        try {
            JSONObject json = new JSONObject();
            json.put("theme", theme);
            json.put("background", background == 0 ? "" : String.format("#%08X", background));
            json.put("textColor", textColor == 0 ? "" : String.format("#%08X", textColor));
            json.put("accent", accent == 0 ? "" : String.format("#%08X", accent));
            json.put("cornerRadius", cornerRadiusDp);
            json.put("widthPercent", widthPercent);
            json.put("heightPercent", heightPercent);
            json.put("draggable", draggable);
            json.put("animation", animation);
            json.put("autoCloseSeconds", autoCloseSeconds);
            json.put("countdownVisible", countdownVisible);
            json.put("closable", closable);
            json.put("showIcon", showIcon);
            json.put("iconAsset", iconAsset);
            json.put("iconSize", iconSizeDp);
            json.put("iconPosition", iconPosition);
            json.put("title", title);
            json.put("content", content);
            json.put("contentIsHtml", contentIsHtml);
            json.put("countdownText", countdownText);
            json.put("inputHint", inputHint);
            json.put("inputSecret", inputSecret);
            JSONArray array = new JSONArray();
            for (Button button : buttons) {
                JSONObject item = new JSONObject();
                item.put("id", button.id);
                item.put("text", button.text);
                item.put("style", button.style);
                item.put("action", button.action);
                item.put("value", button.value);
                item.put("htmlAsset", button.htmlAsset);
                item.put("aiEndpoint", button.aiEndpoint);
                item.put("aiKey", button.aiKey);
                item.put("aiModel", button.aiModel);
                item.put("aiPrompt", button.aiPrompt);
                array.put(item);
            }
            json.put("buttons", array);
            return json;
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    public static int parseColor(String raw) {
        if (raw == null) return 0;
        String value = raw.trim();
        if (value.isEmpty()) return 0;
        if (value.startsWith("#")) {
            String hex = value.substring(1);
            try {
                if (hex.length() == 6) {
                    return (int) (0xFF000000L | Long.parseLong(hex, 16));
                }
                if (hex.length() == 8) {
                    return (int) Long.parseLong(hex, 16);
                }
                if (hex.length() == 3) {
                    int r = Integer.parseInt(hex.substring(0, 1), 16) * 17;
                    int g = Integer.parseInt(hex.substring(1, 2), 16) * 17;
                    int b = Integer.parseInt(hex.substring(2, 3), 16) * 17;
                    return 0xFF000000 | (r << 16) | (g << 8) | b;
                }
            } catch (Exception e) {
                return 0;
            }
        }
        return 0;
    }

    private static int clamp(int value, int min, int max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }
}
