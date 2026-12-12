package com.webtoapp.clone.modder;

public final class ModderSections {

    public static final String TOOLS = "أدوات";
    public static final String CONTROL = "تحكم";
    public static final String INFO = "معلومات";

    private ModderSections() {
    }

    public static String of(String actionId) {
        if (actionId == null) return TOOLS;
        switch (actionId) {
            case "screenshot":
            case "screenRecord":
            case "timer":
            case "runMacro":
            case "recordMacro":
            case "autoClick":
            case "tapAt":
            case "swipe":
                return TOOLS;
            case "brightness":
            case "volume":
            case "nightMode":
            case "lockRotation":
            case "toggleFullscreen":
            case "openActivity":
            case "openApp":
            case "openUrl":
            case "restartApp":
            case "closeApp":
            case "clearCache":
            case "toggleActivation":
            case "toggleAnnouncement":
                return CONTROL;
            case "infoPanel":
            case "copyText":
            case "diagnose":
                return INFO;
            default:
                return TOOLS;
        }
    }
}
