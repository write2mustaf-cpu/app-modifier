package com.webtoapp.clone;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class CloneLauncherActivity extends Activity {

    private abstract class BaseHandler implements CloneWindow.ActionHandler {
        @Override
        public void onOpenPackage(String packageName) {
            ClonePayloadActions.openPackage(CloneLauncherActivity.this, packageName);
        }

        @Override
        public void onShowHtml(String assetName, String title) {
            ClonePayloadActions.showHtml(CloneLauncherActivity.this, assetName, title);
        }

        @Override
        public void onAiChat(WindowSpec.Button button) {
            ClonePayloadActions.showAiChat(CloneLauncherActivity.this, button);
        }
    }

    private static final String CONFIG_ASSET = "clone_config.json";
    private static final String SPLASH_IMAGE_ASSET = "splash_media.png";
    private static final String SPLASH_VIDEO_ASSET = "splash_media.mp4";
    private static final String TARGET_ASSET = "clone_target.txt";

    private final Handler handler = new Handler(Looper.getMainLooper());

    private CloneConfig config;
    private MediaPlayer mediaPlayer;
    private NetworkGate networkGate;
    private CloneWindow activeWindow;
    private String scope = "default";
    private boolean networkWindowShown = false;
    private boolean activationAdvanced = false;
    private boolean targetLaunched = false;

    private enum Stage { SPLASH, ACTIVATION, ANNOUNCEMENT, DONE }

    private Stage stage = Stage.SPLASH;

    static String configOverride;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            startCloneFlow();
        } catch (Throwable error) {
            CloneDiagnostics.record(this, "onCreate", error);
            openTarget();
        }
    }

    private void safe(String stage, Runnable action) {
        try {
            action.run();
        } catch (Throwable error) {
            CloneDiagnostics.record(this, stage, error);
            openTarget();
        }
    }

    private void startCloneFlow() {
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        CloneConfig loaded = loadConfig();
        if (loaded == null) {
            CloneDiagnostics.record(this, "config.parse",
                    new IllegalStateException("clone_config.json is missing or unreadable"));
            loaded = fallbackConfig();
        }
        if (loaded == null) {
            openTarget();
            return;
        }
        config = loaded;
        scope = "clone_" + Math.abs(config.targetPackage.hashCode());

        if ("LANDSCAPE".equals(config.splashOrientation)) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        }

        advance();
    }

    private void advance() {
        if (targetLaunched) return;
        while (true) {
            switch (stage) {
                case SPLASH:
                    stage = Stage.ACTIVATION;
                    if (config.splashEnabled && showSplash()) return;
                    continue;
                case ACTIVATION:
                    stage = Stage.ANNOUNCEMENT;
                    if (config.activationEnabled
                            && !com.webtoapp.clone.modder.FeatureFlags.isDisabled(
                                    this, com.webtoapp.clone.modder.FeatureFlags.ACTIVATION)
                            && runActivation()) return;
                    continue;
                case ANNOUNCEMENT:
                    stage = Stage.DONE;
                    if (!com.webtoapp.clone.modder.FeatureFlags.isDisabled(
                            this, com.webtoapp.clone.modder.FeatureFlags.ANNOUNCEMENT)
                            && showAnnouncement()) return;
                    continue;
                case DONE:
                default:
                    openTarget();
                    return;
            }
        }
    }

    private String readConfigJson() {
        if (configOverride != null) return configOverride;
        InputStream stream = null;
        try {
            stream = getAssets().open(CONFIG_ASSET);
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            char[] buffer = new char[4096];
            int read = reader.read(buffer);
            while (read > 0) {
                builder.append(buffer, 0, read);
                read = reader.read(buffer);
            }
            reader.close();
            return builder.toString();
        } catch (Exception e) {
            return null;
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private CloneConfig loadConfig() {
        String json = readConfigJson();
        if (json == null) return null;

        CloneConfig probe = CloneConfig.parse(json);
        if (probe == null) return null;

        String storedCode = storedActivationCode();
        if (storedCode.isEmpty()) return probe;

        javax.crypto.SecretKey key = CloneSecrets.unwrapDataKey(
                storedCode, probe.secretSalt, probe.secretIterations, probe.secretWrappedKeys);
        if (key == null) return probe;

        CloneSecrets.setActiveKey(key);
        CloneConfig unlocked = CloneConfig.parse(json, key);
        return unlocked != null ? unlocked : probe;
    }

    private String storedActivationCode() {
        try {
            ActivationGuard.State state = ActivationGuard.Store.load(this);
            return state.code == null ? "" : state.code.trim();
        } catch (Exception e) {
            return "";
        }
    }

    private void unlockSecrets(String code) {
        if (code == null || code.trim().isEmpty()) return;
        javax.crypto.SecretKey key = CloneSecrets.unwrapDataKey(
                code.trim(), config.secretSalt, config.secretIterations, config.secretWrappedKeys);
        if (key == null) return;
        CloneSecrets.setActiveKey(key);
        String json = readConfigJson();
        if (json == null) return;
        CloneConfig unlocked = CloneConfig.parse(json, key);
        if (unlocked != null) config = unlocked;
    }

    private CloneConfig fallbackConfig() {
        InputStream stream = null;
        try {
            stream = getAssets().open(TARGET_ASSET);
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8));
            String target = reader.readLine();
            reader.close();
            if (target != null && !target.trim().isEmpty()) {
                return CloneConfig.forTarget(getPackageName(), target.trim());
            }
        } catch (Throwable error) {
            CloneDiagnostics.record(this, "config.fallback", error);
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private boolean runActivation() {
        long now = System.currentTimeMillis();
        ActivationGuard.State state = ActivationGuard.Store.load(this);
        long firstLaunchAt = state.firstLaunchAt > 0
                ? state.firstLaunchAt
                : ActivationGuard.Store.touchFirstLaunch(this, now);

        String decision = ActivationPolicy.decide(
                config.activationEnabled,
                config.activationRequireEveryTime,
                config.activationTrialDays,
                config.activationValidDays,
                now,
                firstLaunchAt,
                state.activatedAt,
                state.validUntil);

        if (ActivationPolicy.SKIP.equals(decision)
                || ActivationPolicy.TRIAL.equals(decision)
                || ActivationPolicy.ALLOW.equals(decision)) {
            if (ActivationPolicy.ALLOW.equals(decision)) {
                showRemainingNotice(state, now);
                if (config.remote.enabled) {
                    reverifyRemote(state);
                    return true;
                }
            }
            return false;
        }

        if (ActivationPolicy.EXPIRED.equals(decision)) {
            ActivationGuard.Store.clear(this);
            showActivationPrompt(config.messageFor(ActivationGuard.EXPIRED));
            return true;
        }

        if (config.activationRequireEveryTime) {
            ActivationGuard.Store.clear(this);
        }
        showActivationPrompt("");
        return true;
    }

    private void reverifyRemote(final ActivationGuard.State state) {
        new Thread(() -> {
            final RemoteActivationClient.Result result = RemoteActivationClient.verify(
                    config.remote, state.code, CloneLauncherActivity.this);
            final boolean ok = result.ok || (result.offline && CloneConfig.offlineAllowed(
                    config.remote.offlinePolicy, state.activatedAt > 0));
            handler.post(() -> safe("activation.remote", () -> {
                if (ok) {
                    advance();
                } else {
                    ActivationGuard.Store.clear(CloneLauncherActivity.this);
                    showActivationPrompt(config.messageFor(ActivationGuard.EXPIRED));
                }
            }));
        }).start();
    }

    private WindowSpec activationSpec(String error) {
        if (config.activationWindow != null) {
            WindowSpec spec = config.activationWindow;
            if (error != null && !error.isEmpty()) {
                spec.content = spec.content == null ? error : spec.content + "\n\n" + error;
            }
            if (spec.buttons.isEmpty()) {
                WindowSpec.Button submit = new WindowSpec.Button();
                submit.text = config.activationButtonText();
                submit.action = WindowSpec.ACTION_SUBMIT;
                spec.buttons.add(submit);
            }
            return spec;
        }

        WindowSpec spec = new WindowSpec();
        spec.title = config.activationWindowTitle();
        StringBuilder content = new StringBuilder();
        if (!config.activationDialogSubtitle.trim().isEmpty()) {
            content.append(config.activationDialogSubtitle);
        }
        if (error != null && !error.isEmpty()) {
            if (content.length() > 0) content.append("\n\n");
            content.append(error);
        }
        spec.content = content.toString();
        spec.inputHint = config.activationInputHint();
        spec.inputSecret = true;
        spec.closable = false;
        spec.animation = "SCALE";

        WindowSpec.Button submit = new WindowSpec.Button();
        submit.text = config.activationButtonText();
        submit.style = "PRIMARY";
        submit.action = WindowSpec.ACTION_SUBMIT;
        spec.buttons.add(submit);

        if (!config.activationCancelText.trim().isEmpty()) {
            WindowSpec.Button cancel = new WindowSpec.Button();
            cancel.text = config.activationCancelText;
            cancel.style = "OUTLINE";
            cancel.action = WindowSpec.ACTION_CLOSE;
            spec.buttons.add(cancel);
            spec.closable = true;
        }
        return spec;
    }

    private void showActivationPrompt(final String error) {
        CloneWindow.dismissActive();
        final WindowSpec spec = activationSpec(error);
        activeWindow = CloneWindow.show(this, spec, 90, handler,
                new BaseHandler() {
                    @Override
                    public void onLaunchTarget() {
                        openTarget();
                    }

                    @Override
                    public void onNextWindow(WindowSpec next) {
                        advance();
                    }

                    @Override
                    public boolean onSubmit(CloneWindow window, WindowSpec current, String input) {
                        if (input == null || input.isEmpty()) {
                            window.showInputError(config.activationInputHint());
                            return true;
                        }
                        verifyActivation(input, window);
                        return true;
                    }

                });
    }

    private void verifyActivation(final String input, final CloneWindow window) {
        ActivationGuard.State state = ActivationGuard.Store.load(this);

        ActivationGuard.Match match = ActivationGuard.match(
                input, config.codeEntries, System.currentTimeMillis(), state);

        boolean localOk = match.ok();
        if (!localOk && config.codeEntries.isEmpty()) {
            for (String plain : config.activationCodes) {
                if (ActivationGuard.matchesCode(ActivationGuard.normalizedCode(input), plain)) {
                    localOk = true;
                    break;
                }
            }
        }

        if (localOk) {
            completeActivation(input, match.code != null ? match.code.timeLimitMs : 0L,
                    match.code != null && match.code.showRemainingDays, window);
            return;
        }

        if (config.remote.enabled) {
            final String normalized = ActivationGuard.normalizedCode(input);
            window.showInputError("");
            new Thread(() -> {
                final RemoteActivationClient.Result result = RemoteActivationClient.verify(
                        config.remote, normalized, CloneLauncherActivity.this);
                final boolean ok = result.ok || (result.offline && CloneConfig.offlineAllowed(
                        config.remote.offlinePolicy,
                        ActivationGuard.Store.load(CloneLauncherActivity.this).activatedAt > 0));
                handler.post(() -> safe("activation.verify", () -> {
                    if (ok) {
                        completeActivation(normalized, 0L, false, window);
                    } else {
                        window.dismiss();
                        showActivationPrompt(config.messageFor(ActivationGuard.NOT_FOUND));
                    }
                }));
            }).start();
            return;
        }

        window.dismiss();
        showActivationPrompt(config.messageFor(match.reason));
    }

    private void showRemainingNotice(ActivationGuard.State state, long now) {
        if (!state.showRemainingDays || state.validUntil <= 0 || state.validUntil <= now) return;
        String format = config.activationRemainingFormat;
        if (format == null || format.trim().isEmpty()) return;
        long remaining = state.validUntil - now;
        long days = remaining / ActivationPolicy.DAY_MILLIS;
        long hours = (remaining % ActivationPolicy.DAY_MILLIS) / 3600000L;
        if (days == 0 && hours == 0) hours = 1;
        String text;
        try {
            text = String.format(format, days, hours);
        } catch (Throwable error) {
            text = format;
        }
        try {
            Toast.makeText(this, text, Toast.LENGTH_LONG).show();
        } catch (Throwable error) {
            CloneDiagnostics.record(this, "activation.remaining", error);
        }
    }

    private void completeActivation(String code, long timeLimitMs, boolean showRemainingDays, CloneWindow window) {
        ActivationGuard.State state = ActivationGuard.Store.load(this);
        long now = System.currentTimeMillis();
        String hash = ActivationGuard.hashOf(code);
        if (!hash.equals(state.codeHash)) {
            state.uses = 0;
        }
        state.codeHash = hash;
        state.code = code;
        state.activatedAt = now;
        state.uses = state.uses + 1;
        state.validUntil = ActivationPolicy.grantEnd(now, config.activationValidDays, timeLimitMs);
        state.showRemainingDays = showRemainingDays;
        ActivationGuard.Store.save(this, state);
        unlockSecrets(code);
        showRemainingNotice(state, now);

        if (window != null) window.dismiss();

        if (!config.activationSuccessMessage.trim().isEmpty()) {
            WindowSpec success = new WindowSpec();
            success.title = config.activationWindowTitle();
            success.content = config.activationSuccessMessage;
            success.contentIsHtml = config.activationDialogContentIsHtml;
            success.autoCloseSeconds = 2;
            success.countdownVisible = false;
            WindowSpec.Button ok = new WindowSpec.Button();
            ok.text = config.activationButtonText();
            ok.action = WindowSpec.ACTION_LAUNCH;
            success.buttons.clear();
            success.buttons.add(ok);
            activeWindow = CloneWindow.show(this, success, 95, handler,
                    new BaseHandler() {
                        @Override
                        public void onLaunchTarget() {
                            advanceAfterActivation();
                        }

                        @Override
                        public void onNextWindow(WindowSpec next) {
                            advanceAfterActivation();
                        }

                        @Override
                        public boolean onSubmit(CloneWindow window2, WindowSpec spec, String value) {
                            return false;
                        }
                    });
            handler.postDelayed(() -> safe("activation.success", this::advanceAfterActivation), 2000);
            return;
        }

        advanceAfterActivation();
    }

    private void advanceAfterActivation() {
        if (activationAdvanced) return;
        activationAdvanced = true;
        advance();
    }

    private boolean showAnnouncement() {
        if (!config.announcementEnabled || config.announcementWindow == null) return false;
        CloneWindow.dismissActive();

        startNetworkWatch();

        final long now = System.currentTimeMillis();
        ShowSchedule.State state = ShowSchedule.Store.load(this, scope);
        state.launches = ShowSchedule.Store.recordLaunch(this, scope);
        boolean launchAllowed = config.schedule.showOnLaunch
                && config.schedule.allowsNow(now, state, config.schedule.bypassIntervalOnLaunch);
        if (!launchAllowed) return false;

        long delay = config.schedule.delaySeconds * 1000L;
        if (delay <= 0) {
            showAnnouncementWindow(config.announcementWindow, false);
        } else {
            setContentView(blankView());
            handler.postDelayed(
                    () -> safe("announcement.delayed", () -> showAnnouncementWindow(config.announcementWindow, false)),
                    delay);
        }
        return true;
    }

    private void startNetworkWatch() {
        if (!config.schedule.showOnNoNetwork || networkGate != null) return;
        networkGate = new NetworkGate(this, handler, config.schedule.networkDelaySeconds,
                new NetworkGate.Listener() {
                    @Override
                    public void onOffline() {
                        safe("network.offline", CloneLauncherActivity.this::handleOfflineEvent);
                    }

                    @Override
                    public void onRestored() {
                        networkWindowShown = false;
                    }
                });
        networkGate.start();
    }

    private void handleOfflineEvent() {
        if (!config.announcementEnabled || networkWindowShown) return;
        if (CloneWindow.isShowing()) return;
        long now = System.currentTimeMillis();
        ShowSchedule.State state = ShowSchedule.Store.load(this, scope);
        long lastNetwork = ShowSchedule.Store.lastNetworkShownAt(this, scope);
        if (!config.schedule.networkAllows(now, state, lastNetwork)) return;
        networkWindowShown = true;
        ShowSchedule.Store.recordNetworkShown(this, scope, now);
        showAnnouncementWindow(config.announcementWindow, true);
    }

    private void showAnnouncementWindow(WindowSpec spec, final boolean networkTrigger) {
        if (spec == null) {
            if (networkTrigger) return;
            advance();
            return;
        }
        activeWindow = CloneWindow.show(this, spec, networkTrigger ? 40 : 50, handler,
                new BaseHandler() {
                    @Override
                    public void onLaunchTarget() {
                        openTarget();
                    }

                    @Override
                    public void onNextWindow(WindowSpec next) {
                        if (config.secondWindow != null) {
                            showAnnouncementWindow(config.secondWindow, networkTrigger);
                        } else {
                            onWindowClosed(networkTrigger);
                        }
                    }

                    @Override
                    public boolean onSubmit(CloneWindow window, WindowSpec current, String input) {
                        return false;
                    }
                });
        if (activeWindow != null) {
            activeWindow.setOnDismissListener(() -> onWindowClosed(networkTrigger));
        } else if (!networkTrigger) {
            advance();
        }
    }

    private void onWindowClosed(boolean networkTrigger) {
        long now = System.currentTimeMillis();
        ShowSchedule.State state = ShowSchedule.Store.load(this, scope);
        if (networkTrigger) return;
        ShowSchedule.Store.recordShown(this, scope, now);
        advance();
    }

    private View blankView() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        return root;
    }

    private void applySplashBackground(FrameLayout root) {
        int start = parseColor(config.splashBackgroundColor, Color.BLACK);
        int end = parseColor(config.splashGradientEndColor, 0);
        if (end == 0) {
            root.setBackgroundColor(start);
            return;
        }
        root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{start, end}));
    }

    private static int parseColor(String value, int fallback) {
        if (value == null) return fallback;
        String trimmed = value.trim();
        if (trimmed.isEmpty()) return fallback;
        try {
            return Color.parseColor(trimmed);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private boolean showSplash() {
        if (!config.splashEnabled) return false;

        File splashFile = extractSplashMedia(config.splashType);
        if (splashFile == null) return false;

        FrameLayout rootView = new FrameLayout(this);
        applySplashBackground(rootView);

        if ("IMAGE".equals(config.splashType)) {
            ImageView imageView = new ImageView(this);
            imageView.setScaleType(config.splashFillScreen
                    ? ImageView.ScaleType.CENTER_CROP
                    : ImageView.ScaleType.FIT_CENTER);
            imageView.setImageURI(Uri.fromFile(splashFile));
            rootView.addView(imageView, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
        } else {
            SurfaceView surfaceView = new SurfaceView(this);
            rootView.addView(surfaceView, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
            surfaceView.getHolder().addCallback(new SurfaceHolder.Callback() {
                @Override
                public void surfaceCreated(SurfaceHolder holder) {
                    playSplashVideo(splashFile, holder);
                }

                @Override
                public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
                }

                @Override
                public void surfaceDestroyed(SurfaceHolder holder) {
                    releasePlayer();
                }
            });
        }

        addSplashLogo(rootView);

        final TextView countdownText = new TextView(this);
        countdownText.setTextColor(Color.WHITE);
        countdownText.setTextSize(12f);
        countdownText.setPadding(dp(12), dp(6), dp(12), dp(6));
        countdownText.setBackgroundColor(0x99000000);
        countdownText.setVisibility(View.GONE);
        FrameLayout.LayoutParams countdownParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        countdownParams.setMargins(0, dp(16), dp(16), 0);
        rootView.addView(countdownText, countdownParams);

        if (!config.splashCaptionText.trim().isEmpty()) {
            TextView caption = new TextView(this);
            caption.setText(config.splashCaptionText);
            caption.setTextColor(Color.WHITE);
            caption.setTextSize(16f);
            caption.setGravity(Gravity.CENTER);
            caption.setPadding(dp(24), dp(12), dp(24), dp(12));
            caption.setBackgroundColor(0x66000000);
            FrameLayout.LayoutParams captionParams = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM);
            rootView.addView(caption, captionParams);
        }

        if (config.splashClickToSkip) {
            rootView.setOnClickListener(v -> advance());
            if (!config.splashSkipText.trim().isEmpty()) {
                TextView skip = new TextView(this);
                skip.setText(config.splashSkipText);
                skip.setTextColor(Color.WHITE);
                skip.setTextSize(12f);
                skip.setPadding(dp(12), dp(6), dp(12), dp(6));
                skip.setBackgroundColor(0x99000000);
                FrameLayout.LayoutParams skipParams = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.START);
                skipParams.setMargins(dp(16), dp(16), 0, 0);
                rootView.addView(skip, skipParams);
            }
        }

        setContentView(rootView);

        if ("IMAGE".equals(config.splashType)) {
            countdownText.setVisibility(config.splashShowCountdown ? View.VISIBLE : View.GONE);
            countdownText.setText(config.splashDuration + "s");
            handler.post(new Runnable() {
                int remaining = config.splashDuration;

                @Override
                public void run() {
                    safe("splash.countdown", () -> {
                        remaining--;
                        if (remaining > 0) {
                            countdownText.setText(remaining + "s");
                            handler.postDelayed(this, 1000);
                        } else {
                            advance();
                        }
                    });
                }
            });
        }
        return true;
    }

    private void addSplashLogo(FrameLayout root) {
        if (config.splashLogoAsset == null || config.splashLogoAsset.trim().isEmpty()) return;
        File logoFile = extractAsset(config.splashLogoAsset);
        if (logoFile == null) return;
        Bitmap bitmap = decodeBounded(logoFile);
        if (bitmap == null) return;

        ImageView logo = new ImageView(this);
        logo.setImageBitmap(bitmap);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        int percent = Math.min(90, Math.max(10, config.splashLogoSizePercent));
        int width = Math.max(dp(48), getResources().getDisplayMetrics().widthPixels * percent / 100);
        String position = config.splashLogoPosition == null ? "CENTER" : config.splashLogoPosition;
        int gravity;
        int topMargin = 0;
        int bottomMargin = 0;
        if ("TOP".equalsIgnoreCase(position)) {
            gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            topMargin = dp(64);
        } else if ("BOTTOM".equalsIgnoreCase(position)) {
            gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            bottomMargin = dp(96);
        } else {
            gravity = Gravity.CENTER;
        }
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                width, FrameLayout.LayoutParams.WRAP_CONTENT, gravity);
        params.setMargins(0, topMargin, 0, bottomMargin);
        root.addView(logo, params);
    }

    private File extractAsset(String assetName) {
        InputStream input = null;
        FileOutputStream output = null;
        try {
            File cacheFile = new File(getCacheDir(), assetName);
            input = getAssets().open(assetName);
            output = new FileOutputStream(cacheFile);
            byte[] buffer = new byte[8192];
            int read = input.read(buffer);
            while (read > 0) {
                output.write(buffer, 0, read);
                read = input.read(buffer);
            }
            return cacheFile;
        } catch (Exception e) {
            CloneDiagnostics.record(this, "splash.logo", e);
            return null;
        } finally {
            try {
                if (output != null) output.close();
            } catch (Exception ignored) {
            }
            try {
                if (input != null) input.close();
            } catch (Exception ignored) {
            }
        }
    }

    private static Bitmap decodeBounded(File file) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            if (bounds.outWidth > 8192 || bounds.outHeight > 8192) return null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            int largest = Math.max(bounds.outWidth, bounds.outHeight);
            int sample = 1;
            while (largest / sample > 2048) sample *= 2;
            options.inSampleSize = sample;
            return BitmapFactory.decodeFile(file.getAbsolutePath(), options);
        } catch (Throwable error) {
            return null;
        }
    }

    private void playSplashVideo(File splashFile, SurfaceHolder holder) {
        try {
            MediaPlayer player = new MediaPlayer();
            mediaPlayer = player;
            player.setDataSource(splashFile.getAbsolutePath());
            player.setSurface(holder.getSurface());
            float volume = config.splashEnableAudio ? 1f : 0f;
            player.setVolume(volume, volume);
            player.setLooping(false);
            player.setOnPreparedListener(mp -> safe("splash.video.prepared", () -> {
                mp.seekTo((int) config.splashVideoStartMs);
                mp.start();
                if (config.splashVideoEndMs > config.splashVideoStartMs) {
                    handler.postDelayed(() -> safe("splash.video.cut", () -> {
                        if (mp.isPlaying()) mp.pause();
                        advance();
                    }), config.splashVideoEndMs - config.splashVideoStartMs);
                }
            }));
            player.setOnCompletionListener(mp -> safe("splash.video.complete", this::advance));
            player.prepareAsync();
        } catch (Exception e) {
            CloneDiagnostics.record(this, "splash.video", e);
            advance();
        }
    }

    private File extractSplashMedia(String splashType) {
        String assetName = "VIDEO".equals(splashType) ? SPLASH_VIDEO_ASSET : SPLASH_IMAGE_ASSET;
        InputStream input = null;
        FileOutputStream output = null;
        try {
            File cacheFile = new File(getCacheDir(), assetName);
            input = getAssets().open(assetName);
            output = new FileOutputStream(cacheFile);
            byte[] buffer = new byte[8192];
            int read = input.read(buffer);
            while (read > 0) {
                output.write(buffer, 0, read);
                read = input.read(buffer);
            }
            return cacheFile;
        } catch (Exception e) {
            return null;
        } finally {
            try {
                if (output != null) output.close();
            } catch (Exception ignored) {
            }
            try {
                if (input != null) input.close();
            } catch (Exception ignored) {
            }
        }
    }

    private void startFloatingBubble() {
        if (config == null || !config.floatingEnabled) return;
        if (CloneOverlayService.canDraw(this)) {
            CloneOverlayService.startIfAllowed(this);
            return;
        }
        try {
            android.widget.Toast.makeText(this, config.floatingPrompt, android.widget.Toast.LENGTH_LONG).show();
        } catch (Exception ignored) {
        }
        CloneOverlayService.requestPermission(this);
    }

    private void openTarget() {
        if (targetLaunched) return;
        targetLaunched = true;
        releasePlayer();
        try {
            startFloatingBubble();
        } catch (Throwable error) {
            CloneDiagnostics.record(this, "overlay", error);
        }
        try {
            if (!startDeclaredTarget() && !startResolvedLauncher()) {
                CloneDiagnostics.record(this, "launch.noTarget",
                        new IllegalStateException("no launchable activity for package " + getPackageName()));
            }
        } catch (Throwable error) {
            CloneDiagnostics.record(this, "launch", error);
        }
        finish();
    }

    private boolean startResolvedLauncher() {
        try {
            Intent probe = new Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setPackage(getPackageName());
            java.util.List<android.content.pm.ResolveInfo> candidates =
                    getPackageManager().queryIntentActivities(probe, 0);
            for (android.content.pm.ResolveInfo info : candidates) {
                if (info.activityInfo == null) continue;
                if (getClass().getName().equals(info.activityInfo.name)) continue;
                Intent intent = new Intent().setClassName(info.activityInfo.packageName, info.activityInfo.name);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                return true;
            }
        } catch (Throwable error) {
            CloneDiagnostics.record(this, "launch.resolved", error);
        }
        return false;
    }

    @Override
    public void onBackPressed() {
        if (!targetLaunched && stage != Stage.DONE) return;
        super.onBackPressed();
    }

    private boolean startDeclaredTarget() {
        if (config == null) return false;
        String target = config.originalLauncherActivity == null
                ? "" : config.originalLauncherActivity.trim();
        if (target.isEmpty()) return false;
        try {
            Intent intent = new Intent();
            intent.setClassName(getPackageName(), target);
            if (isSelfComponent(intent)) return false;
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        } catch (Throwable error) {
            CloneDiagnostics.record(this, "launch.declared", error);
            return false;
        }
    }

    private boolean isSelfComponent(Intent intent) {
        android.content.ComponentName component = intent.getComponent();
        if (component == null) return false;
        return getClass().getName().equals(component.getClassName());
    }

    private void releasePlayer() {
        if (mediaPlayer != null) {
            try {
                mediaPlayer.release();
            } catch (Exception ignored) {
            }
            mediaPlayer = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releasePlayer();
        if (networkGate != null) {
            networkGate.stop();
            networkGate = null;
        }
        if (activeWindow != null) {
            activeWindow.dismiss();
            activeWindow = null;
        }
        handler.removeCallbacksAndMessages(null);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
