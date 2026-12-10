package com.webtoapp.clone;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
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

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class CloneLauncherActivity extends Activity {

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

    static String configOverride;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            startCloneFlow();
        } catch (Throwable error) {
            CloneDiagnostics.record(this, "onCreate", error);
            launchTargetAndFinish();
        }
    }

    private void safe(String stage, Runnable action) {
        try {
            action.run();
        } catch (Throwable error) {
            CloneDiagnostics.record(this, stage, error);
            launchTargetAndFinish();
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
            launchTargetAndFinish();
            return;
        }
        config = loaded;
        scope = "clone_" + Math.abs(config.targetPackage.hashCode());

        if ("LANDSCAPE".equals(config.splashOrientation)) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        }

        if (config.activationEnabled) {
            runActivation();
        } else {
            afterActivation();
        }
    }

    private CloneConfig loadConfig() {
        if (configOverride != null) {
            return CloneConfig.parse(configOverride);
        }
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
            return CloneConfig.parse(builder.toString());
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

    private void runActivation() {
        ActivationGuard.State state = ActivationGuard.Store.load(this);

        if (config.activationRequireEveryTime) {
            ActivationGuard.Store.clear(this);
            showActivationPrompt("");
            return;
        }

        if (state.activatedAt > 0) {
            if (config.remote.enabled) {
                reverifyRemote(state);
            } else {
                afterActivation();
            }
            return;
        }
        showActivationPrompt("");
    }

    private void reverifyRemote(final ActivationGuard.State state) {
        new Thread(() -> {
            final RemoteActivationClient.Result result = RemoteActivationClient.verify(
                    config.remote, state.code, CloneLauncherActivity.this);
            final boolean ok = result.ok || (result.offline && CloneConfig.offlineAllowed(
                    config.remote.offlinePolicy, state.activatedAt > 0));
            handler.post(() -> safe("activation.remote", () -> {
                if (ok) {
                    afterActivation();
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
        final WindowSpec spec = activationSpec(error);
        activeWindow = CloneWindow.show(this, spec, 90, handler,
                new CloneWindow.ActionHandler() {
                    @Override
                    public void onLaunchTarget() {
                        launchTargetAndFinish();
                    }

                    @Override
                    public void onNextWindow(WindowSpec next) {
                        showSplash();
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
            completeActivation(input, window);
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
                        completeActivation(normalized, window);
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

    private void completeActivation(String code, CloneWindow window) {
        ActivationGuard.State state = ActivationGuard.Store.load(this);
        String hash = ActivationGuard.hashOf(code);
        if (!hash.equals(state.codeHash)) {
            state.uses = 0;
        }
        state.codeHash = hash;
        state.code = code;
        state.activatedAt = System.currentTimeMillis();
        state.uses = state.uses + 1;
        ActivationGuard.Store.save(this, state);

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
                    new CloneWindow.ActionHandler() {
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
        afterActivation();
    }

    private void afterActivation() {
        if (config.announcementEnabled) {
            startNetworkWatch();
        }

        final long now = System.currentTimeMillis();
        ShowSchedule.State state = ShowSchedule.Store.load(this, scope);
        boolean launchAllowed = config.announcementEnabled
                && config.schedule.showOnLaunch
                && config.schedule.allowsNow(now, state, config.schedule.bypassIntervalOnLaunch);

        if (!launchAllowed) {
            showSplash();
            return;
        }

        long delay = config.schedule.delaySeconds * 1000L;
        if (delay <= 0) {
            showAnnouncementWindow(config.announcementWindow, false);
        } else {
            setContentView(blankView());
            handler.postDelayed(
                    () -> safe("announcement.delayed", () -> showAnnouncementWindow(config.announcementWindow, false)),
                    delay);
        }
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
            showSplash();
            return;
        }
        activeWindow = CloneWindow.show(this, spec, networkTrigger ? 40 : 50, handler,
                new CloneWindow.ActionHandler() {
                    @Override
                    public void onLaunchTarget() {
                        launchTargetAndFinish();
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
        } else {
            showSplash();
        }
    }

    private void onWindowClosed(boolean networkTrigger) {
        long now = System.currentTimeMillis();
        ShowSchedule.State state = ShowSchedule.Store.load(this, scope);
        if (!networkTrigger) {
            ShowSchedule.Store.recordShown(this, scope, now);
        }
        showSplash();
    }

    private View blankView() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        return root;
    }

    private void showSplash() {
        if (!config.splashEnabled) {
            launchTargetAndFinish();
            return;
        }

        File splashFile = extractSplashMedia(config.splashType);
        if (splashFile == null) {
            launchTargetAndFinish();
            return;
        }

        FrameLayout rootView = new FrameLayout(this);
        rootView.setBackgroundColor(Color.BLACK);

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

        if (config.splashClickToSkip) {
            rootView.setOnClickListener(v -> launchTargetAndFinish());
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
                            launchTargetAndFinish();
                        }
                    });
                }
            });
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
                        launchTargetAndFinish();
                    }), config.splashVideoEndMs - config.splashVideoStartMs);
                }
            }));
            player.setOnCompletionListener(mp -> safe("splash.video.complete", this::launchTargetAndFinish));
            player.prepareAsync();
        } catch (Exception e) {
            launchTargetAndFinish();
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

    private void launchTargetAndFinish() {
        try {
            boolean launched = startDeclaredTarget();
            if (!launched) {
                Intent launchIntent = getPackageManager().getLaunchIntentForPackage(getPackageName());
                if (launchIntent != null && !isSelfComponent(launchIntent)) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(launchIntent);
                } else {
                    CloneDiagnostics.record(this, "launch.noTarget",
                            new IllegalStateException("clone config carries no original launcher activity"));
                }
            }
        } catch (Throwable error) {
            CloneDiagnostics.record(this, "launch", error);
        }
        finishAndRemoveTask();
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
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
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
