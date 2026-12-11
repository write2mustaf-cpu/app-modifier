package com.webtoapp.clone;

public final class ClonePanelSpec {

    private ClonePanelSpec() {
    }

    public static WindowSpec primary(CloneConfig config) {
        if (config == null || !config.announcementEnabled) return null;
        WindowSpec window = config.announcementWindow;
        if (window == null) return null;
        if (window.buttons == null || window.buttons.isEmpty()) return null;
        return window;
    }

    public static WindowSpec next(CloneConfig config) {
        if (config == null) return null;
        WindowSpec window = config.secondWindow;
        if (window == null) return null;
        if (window.buttons == null || window.buttons.isEmpty()) return null;
        return window;
    }

    public static String iconAsset(CloneConfig config) {
        WindowSpec window = primary(config);
        if (window == null || window.iconAsset == null) return "";
        return window.iconAsset;
    }
}
