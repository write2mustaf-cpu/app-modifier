package com.webtoapp.clone;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CloneConfig {

    public static final String DIALOG_TITLE_FALLBACK = "Activation Required";
    public static final String DIALOG_SUBTITLE_FALLBACK = "Enter activation code to continue";
    public static final String DIALOG_INPUT_FALLBACK = "Activation Code";
    public static final String DIALOG_BUTTON_FALLBACK = "Activate";

    public String targetPackage = "";
    public String originalLauncherActivity = "";

    public boolean splashEnabled = false;
    public String splashType = "IMAGE";
    public int splashDuration = 3;
    public boolean splashClickToSkip = true;
    public String splashOrientation = "PORTRAIT";
    public boolean splashFillScreen = true;
    public boolean splashEnableAudio = false;
    public boolean splashShowCountdown = true;
    public long splashVideoStartMs = 0L;
    public long splashVideoEndMs = 5000L;
    public String splashBackgroundColor = "";
    public String splashGradientEndColor = "";
    public String splashCaptionText = "";
    public String splashSkipText = "";
    public String splashLogoAsset = "";
    public int splashLogoSizePercent = 35;
    public String splashLogoPosition = "CENTER";

    public boolean activationEnabled = false;
    public List<String> activationCodes = new ArrayList<>();
    public List<ActivationGuard.Code> codeEntries = new ArrayList<>();
    public boolean activationRequireEveryTime = false;
    public int activationTrialDays = 0;
    public int activationValidDays = 0;
    public String activationRemainingFormat = "";
    public String activationDialogTitle = "";
    public String activationDialogSubtitle = "";
    public String activationDialogInputLabel = "";
    public String activationDialogButtonText = "";
    public String activationSuccessMessage = "";
    public String activationFailureMessage = "";
    public String activationExpiredMessage = "";
    public String activationNotStartedMessage = "";
    public String activationUsedUpMessage = "";
    public String activationCancelText = "";
    public boolean activationDialogContentIsHtml = false;
    public WindowSpec activationWindow;
    public ActivationGuard.Remote remote = new ActivationGuard.Remote();

    public boolean announcementEnabled = false;
    public String announcementTitle = "";
    public String announcementContent = "";
    public boolean announcementContentIsHtml = false;
    public String announcementLinkUrl = "";
    public String announcementLinkText = "";
    public WindowSpec announcementWindow;
    public WindowSpec secondWindow;
    public ShowSchedule schedule = new ShowSchedule();

    public static CloneConfig forTarget(String targetPackage, String launcherActivity) {
        CloneConfig config = new CloneConfig();
        config.targetPackage = targetPackage == null ? "" : targetPackage;
        config.originalLauncherActivity = launcherActivity == null ? "" : launcherActivity;
        return config;
    }

    public String floatingPrompt = "Allow \"display over other apps\" to keep the floating button";
    public boolean overlayEnabled = false;
    public int floatingSizeDp = 52;
    public int floatingOpacity = 90;

    public String injectionMode = "";
    public boolean injectAllActivities = false;
    public java.util.List<String> targetActivities = new ArrayList<>();

    public String buttonShape = "CIRCLE";
    public String buttonText = "";
    public String buttonIconAsset = "";
    public String buttonColorStart = "#5B3FD1";
    public String buttonColorEnd = "#8B5CF6";
    public String buttonBorderColor = "#40FFFFFF";
    public int buttonBorderWidthDp = 1;
    public int buttonElevationDp = 6;
    public boolean buttonPressAnimation = true;
    public boolean buttonIdleFade = true;

    public boolean injectsInto(String className) {
        if (className == null || className.isEmpty()) return false;
        if (injectAllActivities) return true;
        if (targetActivities == null) return false;
        for (String target : targetActivities) {
            if (className.equals(target)) return true;
        }
        return false;
    }

    public boolean hasInjectionTargets() {
        return injectAllActivities || (targetActivities != null && !targetActivities.isEmpty());
    }
    public javax.crypto.SecretKey secretsKey = null;
    public String secretSalt = "";
    public int secretIterations = 0;
    public java.util.List<String> secretWrappedKeys = new ArrayList<>();

    public static CloneConfig parse(String json) {
        return parse(json, null);
    }

    public static CloneConfig parse(String json, javax.crypto.SecretKey secretsKey) {
        if (json == null || json.trim().isEmpty()) return null;
        JSONObject obj;
        try {
            obj = new JSONObject(json);
        } catch (Exception e) {
            return null;
        }

        CloneConfig config = new CloneConfig();
        config.targetPackage = obj.optString("targetPackage", "");
        config.originalLauncherActivity = obj.optString("originalLauncherActivity", "");
        JSONObject injection = obj.optJSONObject("injection");
        if (injection != null) {
            config.injectionMode = injection.optString("mode", "");
            config.injectAllActivities = injection.optBoolean("allActivities", false);
            org.json.JSONArray targets = injection.optJSONArray("activities");
            if (targets != null) {
                for (int i = 0; i < targets.length(); i++) {
                    String target = targets.optString(i, "");
                    if (target != null && !target.trim().isEmpty()) {
                        config.targetActivities.add(target.trim());
                    }
                }
            }
        }

        JSONObject button = obj.optJSONObject("button");
        if (button != null) {
            config.buttonShape = button.optString("shape", "CIRCLE");
            config.buttonText = button.optString("text", "");
            config.buttonIconAsset = button.optString("iconAsset", "");
            config.buttonColorStart = button.optString("colorStart", "#5B3FD1");
            config.buttonColorEnd = button.optString("colorEnd", "#8B5CF6");
            config.buttonBorderColor = button.optString("borderColor", "#40FFFFFF");
            config.buttonBorderWidthDp = button.optInt("borderWidthDp", 1);
            config.buttonElevationDp = button.optInt("elevationDp", 6);
            config.buttonPressAnimation = button.optBoolean("pressAnimation", true);
            config.buttonIdleFade = button.optBoolean("idleFade", true);
        }

        JSONObject floating = obj.optJSONObject("floating");
        if (floating != null) {
            config.overlayEnabled = floating.optBoolean("overlayEnabled", floating.optBoolean("enabled", false));
            config.floatingSizeDp = floating.optInt("sizeDp", 52);
            config.floatingOpacity = floating.optInt("opacity", 90);
            String prompt = floating.optString("prompt", "");
            if (!prompt.isEmpty()) config.floatingPrompt = prompt;
        }

        JSONObject secret = obj.optJSONObject("secret");
        if (secret != null) {
            config.secretSalt = secret.optString("salt", "");
            config.secretIterations = secret.optInt("iterations", 0);
            JSONArray wrapped = secret.optJSONArray("wrappedKeys");
            if (wrapped != null) {
                for (int i = 0; i < wrapped.length(); i++) {
                    String value = wrapped.optString(i, "");
                    if (!value.isEmpty()) config.secretWrappedKeys.add(value);
                }
            }
        }
        config.secretsKey = secretsKey;
        parseSplash(config, obj);
        parseActivation(config, obj);
        parseAnnouncement(config, obj);
        config.schedule = ShowSchedule.parse(obj.optJSONObject("schedule"));
        return config;
    }

    private static void parseSplash(CloneConfig config, JSONObject obj) {
        JSONObject splash = obj.optJSONObject("splash");
        if (splash != null) {
            config.splashEnabled = splash.optBoolean("enabled", false);
            config.splashType = splash.optString("type", "IMAGE");
            config.splashDuration = splash.optInt("duration", 3);
            config.splashClickToSkip = splash.optBoolean("clickToSkip", true);
            config.splashOrientation = splash.optString("orientation", "PORTRAIT");
            config.splashFillScreen = splash.optBoolean("fillScreen", true);
            config.splashEnableAudio = splash.optBoolean("enableAudio", false);
            config.splashShowCountdown = splash.optBoolean("showCountdown", true);
            config.splashVideoStartMs = splash.optLong("videoStartMs", 0L);
            config.splashVideoEndMs = splash.optLong("videoEndMs", 5000L);
            config.splashBackgroundColor = splash.optString("backgroundColor", "");
            config.splashGradientEndColor = splash.optString("gradientEndColor", "");
            config.splashCaptionText = splash.optString("captionText", "");
            config.splashSkipText = splash.optString("skipText", "");
            config.splashLogoAsset = splash.optString("logoAsset", "");
            config.splashLogoSizePercent = splash.optInt("logoSizePercent", 35);
            config.splashLogoPosition = splash.optString("logoPosition", "CENTER");
            return;
        }
        config.splashEnabled = obj.optBoolean("splashEnabled", false);
        config.splashType = obj.optString("splashType", "IMAGE");
        config.splashDuration = obj.optInt("splashDuration", 3);
        config.splashClickToSkip = obj.optBoolean("splashClickToSkip", true);
        config.splashOrientation = obj.optString("splashOrientation", "PORTRAIT");
        config.splashFillScreen = obj.optBoolean("splashFillScreen", true);
        config.splashEnableAudio = obj.optBoolean("splashEnableAudio", false);
        config.splashShowCountdown = obj.optBoolean("splashShowCountdown", true);
        config.splashVideoStartMs = obj.optLong("splashVideoStartMs", 0L);
        config.splashVideoEndMs = obj.optLong("splashVideoEndMs", 5000L);
        config.splashBackgroundColor = obj.optString("splashBackgroundColor", "");
        config.splashGradientEndColor = obj.optString("splashGradientEndColor", "");
        config.splashCaptionText = obj.optString("splashCaptionText", "");
        config.splashSkipText = obj.optString("splashSkipText", "");
    }

    private static void parseActivation(CloneConfig config, JSONObject obj) {
        JSONObject activation = obj.optJSONObject("activation");

        if (activation == null) {
            config.activationEnabled = obj.optBoolean("activationEnabled", false);
            readStringList(obj.optJSONArray("activationCodes"), config.activationCodes);
            config.activationRequireEveryTime = obj.optBoolean("activationRequireEveryTime", false);
            config.activationTrialDays = Math.max(0, obj.optInt("activationTrialDays", 0));
            config.activationValidDays = Math.max(0, obj.optInt("activationValidDays", 0));
            config.remote.enabled = obj.optBoolean("remoteActivationEnabled", false);
            config.remote.verifyUrl = obj.optString("remoteVerifyUrl", "");
            config.remote.offlinePolicy = obj.optString("remoteOfflinePolicy", "ALLOW_CACHED");
            JSONObject dialog = obj.optJSONObject("activationDialog");
            if (dialog != null) {
                config.activationDialogTitle = dialog.optString("title", "");
                config.activationDialogSubtitle = dialog.optString("subtitle", "");
                config.activationDialogInputLabel = dialog.optString("inputLabel", "");
                config.activationDialogButtonText = dialog.optString("buttonText", "");
            }
        } else {
            config.activationEnabled = activation.optBoolean("enabled", false);
            config.activationRequireEveryTime = activation.optBoolean("requireEveryTime", false);
            config.activationTrialDays = Math.max(0, activation.optInt("trialDays", 0));
            config.activationValidDays = Math.max(0, activation.optInt("validDays", 0));
            config.activationRemainingFormat = activation.optString("remainingFormat", "");
            config.codeEntries = ActivationGuard.parseCodes(activation.optJSONArray("codes"));
            for (ActivationGuard.Code code : config.codeEntries) {
                config.activationCodes.add(code.value);
            }
            if (config.activationCodes.isEmpty()) {
                readStringList(activation.optJSONArray("plainCodes"), config.activationCodes);
            }

            JSONObject dialog = activation.optJSONObject("dialog");
            if (dialog != null) {
                config.activationDialogTitle = dialog.optString("title", "");
                config.activationDialogSubtitle = dialog.optString("subtitle", "");
                config.activationDialogInputLabel = dialog.optString("inputLabel", "");
                config.activationDialogButtonText = dialog.optString("buttonText", "");
                config.activationSuccessMessage = dialog.optString("successMessage", "");
                config.activationFailureMessage = dialog.optString("failureMessage", "");
                config.activationExpiredMessage = dialog.optString("expiredMessage", "");
                config.activationNotStartedMessage = dialog.optString("notStartedMessage", "");
                config.activationUsedUpMessage = dialog.optString("usedUpMessage", "");
                config.activationCancelText = dialog.optString("cancelText", "");
                config.activationDialogContentIsHtml = dialog.optBoolean("contentIsHtml", false);
            }

            JSONObject remote = activation.optJSONObject("remote");
            if (remote != null) {
                config.remote.enabled = remote.optBoolean("enabled", false);
                config.remote.verifyUrl = remote.optString("verifyUrl", "");
                config.remote.offlinePolicy = remote.optString("offlinePolicy", "ALLOW_CACHED");
                config.remote.timeoutMs = Math.max(3000, remote.optInt("timeoutMs", 10000));
                config.remote.publicKeyBase64 = remote.optString("publicKeyBase64", "");
                config.remote.deliverUrl = remote.optBoolean("deliverUrl", false);
                config.remote.encryptUrl = remote.optBoolean("encryptUrl", false);
                config.remote.aesKeyBase64 = remote.optString("aesKeyBase64", "");
                config.remote.deviceBound = remote.optBoolean("deviceBound", false);
                config.remote.trustMode = remote.optString("trustMode", ActivationGuard.REMOTE_TRUST_SYSTEM);
                config.remote.pinnedCertificate = remote.optString("pinnedCertificate", "");
                config.remote.pinnedCertHost = remote.optString("pinnedCertHost", "");
            }

            config.activationWindow = WindowSpec.parse(
                    activation.optJSONObject("window"), config.secretsKey);
        }

        if (config.activationWindow == null) {
            config.activationWindow = WindowSpec.parse(
                    obj.optJSONObject("activationWindow"), config.secretsKey);
        }
    }

    private static void parseAnnouncement(CloneConfig config, JSONObject obj) {
        JSONObject announcement = obj.optJSONObject("announcement");
        if (announcement == null) {
            config.announcementEnabled = obj.optBoolean("announcementEnabled", false);
            config.announcementTitle = obj.optString("announcementTitle", "");
            config.announcementContent = obj.optString("announcementContent", "");
            config.announcementContentIsHtml = obj.optBoolean("announcementContentIsHtml", false);
            config.announcementLinkUrl = obj.optString("announcementLinkUrl", "");
            config.announcementLinkText = obj.optString("announcementLinkText", "");
            return;
        }

        config.announcementEnabled = announcement.optBoolean("enabled", false);
        config.announcementWindow = WindowSpec.parse(
                announcement.optJSONObject("window"), config.secretsKey);
        config.secondWindow = WindowSpec.parse(
                announcement.optJSONObject("secondWindow"), config.secretsKey);
        if (config.announcementWindow != null) {
            config.announcementTitle = config.announcementWindow.title;
            config.announcementContent = config.announcementWindow.content;
            config.announcementContentIsHtml = config.announcementWindow.contentIsHtml;
            for (WindowSpec.Button button : config.announcementWindow.buttons) {
                if (WindowSpec.ACTION_OPEN_URL.equals(button.action)) {
                    config.announcementLinkUrl = button.value;
                    config.announcementLinkText = button.text;
                    break;
                }
            }
        }
    }

    private static void readStringList(JSONArray array, List<String> target) {
        if (array == null) return;
        for (int i = 0; i < array.length(); i++) {
            String value = array.optString(i, "");
            if (!value.isEmpty()) target.add(value);
        }
    }

    public String activationWindowTitle() {
        return fallback(activationDialogTitle, DIALOG_TITLE_FALLBACK);
    }

    public String activationInputHint() {
        return fallback(activationDialogInputLabel, DIALOG_INPUT_FALLBACK);
    }

    public String activationButtonText() {
        return fallback(activationDialogButtonText, DIALOG_BUTTON_FALLBACK);
    }

    public String messageFor(String reason) {
        switch (reason) {
            case ActivationGuard.EXPIRED:
                return fallback(activationExpiredMessage, "This activation code has expired");
            case ActivationGuard.NOT_STARTED:
                return fallback(activationNotStartedMessage, "This activation code is not active yet");
            case ActivationGuard.USED_UP:
                return fallback(activationUsedUpMessage, "This activation code reached its usage limit");
            default:
                return fallback(activationFailureMessage, "Invalid activation code");
        }
    }

    public static String normalizedCode(String raw) {
        return ActivationGuard.normalizedCode(raw);
    }

    public static boolean codeMatches(String input, String configured) {
        return ActivationGuard.matchesCode(normalizedCode(input), configured);
    }

    public static String sha256(String input) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((input + "WebToApp_Salt_2024").getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                builder.append(String.format(Locale.ROOT, "%02x", value));
            }
            return builder.toString();
        } catch (Exception e) {
            return "";
        }
    }

    public static boolean constantTimeEquals(String first, String second) {
        return ActivationGuard.constantTimeEquals(first, second);
    }

    public static boolean offlineAllowed(String policy, boolean cached) {
        if ("ALLOW".equals(policy)) return true;
        if ("ALLOW_CACHED".equals(policy)) return cached;
        return false;
    }

    private static String fallback(String value, String fallbackValue) {
        return value == null || value.trim().isEmpty() ? fallbackValue : value;
    }
}
