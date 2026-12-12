package com.webtoapp.clone.modder;

import android.app.Activity;
import android.app.UiModeManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.PixelCopy;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import com.webtoapp.clone.CloneActivityRouter;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public final class ModderActions {

    private ModderActions() {
    }

    public static List<ModderAction> builtIns() {
        List<ModderAction> actions = new ArrayList<>();
        actions.add(new Menu());
        actions.add(new ToggleActivation());
        actions.add(new ToggleAnnouncement());
        actions.add(new Fullscreen());
        actions.add(new Timer());
        actions.add(new Screenshot());
        actions.add(new ScreenRecord());
        actions.add(new CopyText());
        actions.add(new Brightness());
        actions.add(new Volume());
        actions.add(new NightMode());
        actions.add(new OpenActivity());
        actions.add(new OpenUrl());
        actions.add(new OpenApp());
        actions.add(new TapAt());
        actions.add(new Swipe());
        actions.add(new RunMacro());
        actions.add(new RecordMacro());
        actions.add(new InfoPanel());
        actions.add(new CloseApp());
        actions.add(new RestartApp());
        actions.add(new ClearCache());
        actions.add(new HideButton());
        actions.add(new Diagnose());
        actions.add(new AutoClick());
        actions.add(new LockRotation());
        return actions;
    }

    static final class Menu implements ModderAction {
        @Override
        public String id() {
            return "menu";
        }

        @Override
        public void execute(ModderContext context, String value) {
            FloatingButtonController controller = context.controller();
            if (controller == null) return;
            controller.showMenu();
        }
    }

    static final class ToggleActivation implements ModderAction {
        @Override
        public String id() {
            return "toggleActivation";
        }

        @Override
        public void execute(ModderContext context, String value) {
            boolean disabled = FeatureFlags.toggle(context.activity(), FeatureFlags.ACTIVATION);
            context.toast(disabled ? "تم تعطيل شاشة التفعيل" : "تم تفعيل شاشة التفعيل");
        }
    }

    static final class ToggleAnnouncement implements ModderAction {
        @Override
        public String id() {
            return "toggleAnnouncement";
        }

        @Override
        public void execute(ModderContext context, String value) {
            boolean disabled = FeatureFlags.toggle(context.activity(), FeatureFlags.ANNOUNCEMENT);
            context.toast(disabled ? "تم تعطيل الإعلان المنبثق" : "تم تفعيل الإعلان المنبثق");
        }
    }

    static final class Fullscreen implements ModderAction {
        @Override
        public String id() {
            return "toggleFullscreen";
        }

        @Override
        public void execute(ModderContext context, String value) {
            final Activity activity = context.activity();
            View decor = activity.getWindow().getDecorView();
            boolean enable = value == null || value.isEmpty()
                    ? (decor.getSystemUiVisibility() & View.SYSTEM_UI_FLAG_FULLSCREEN) == 0
                    : "on".equalsIgnoreCase(value) || "true".equalsIgnoreCase(value);
            int flags = View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            if (enable) {
                decor.setSystemUiVisibility(flags);
            } else {
                decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
            }
        }
    }

    static final class Timer implements ModderAction {
        @Override
        public String id() {
            return "timer";
        }

        @Override
        public void execute(ModderContext context, String value) {
            int seconds = 60;
            try {
                if (value != null && !value.trim().isEmpty()) {
                    seconds = Integer.parseInt(value.trim());
                }
            } catch (Exception ignored) {
            }
            TimerOverlay.show(context, Math.max(5, Math.min(3600, seconds)));
        }
    }

    static final class Screenshot implements ModderAction {
        @Override
        public String id() {
            return "screenshot";
        }

        @Override
        public void execute(ModderContext context, String value) {
            final Activity activity = context.activity();
            final View decor = activity.getWindow().getDecorView();
            int width = decor.getWidth();
            int height = decor.getHeight();
            if (width <= 0 || height <= 0) return;
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                save(context, drawDecor(decor, width, height));
                return;
            }
            final Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            try {
                PixelCopy.request(
                        activity.getWindow(),
                        bitmap,
                        result -> {
                            if (result == PixelCopy.SUCCESS) {
                                save(context, bitmap);
                            } else {
                                bitmap.recycle();
                                save(context, drawDecor(decor, width, height));
                            }
                        },
                        new Handler(Looper.getMainLooper())
                );
            } catch (Exception error) {
                bitmap.recycle();
                context.log("PixelCopy unavailable: " + error);
                save(context, drawDecor(decor, width, height));
            }
        }

        private static Bitmap drawDecor(View decor, int width, int height) {
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            decor.draw(new Canvas(bitmap));
            return bitmap;
        }

        private static void save(ModderContext context, Bitmap bitmap) {
            try {
                Activity activity = context.activity();
                File dir = new File(activity.getExternalFilesDir(null), "screenshots");
                if (!dir.exists() && !dir.mkdirs()) {
                    context.toast("تعذّر إنشاء مجلد اللقطات");
                    return;
                }
                File file = new File(dir, "shot-" + System.currentTimeMillis() + ".png");
                FileOutputStream out = new FileOutputStream(file);
                try {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                } finally {
                    out.close();
                    bitmap.recycle();
                }
                context.toast("تم حفظ اللقطة: " + file.getName());
            } catch (Exception error) {
                context.log("screenshot save failed: " + error);
                context.toast("تعذّر حفظ اللقطة");
            }
        }
    }

    static final class ScreenRecord implements ModderAction {
        @Override
        public String id() {
            return "screenRecord";
        }

        @Override
        public void execute(ModderContext context, String value) {
            if (ModderRecorder.isRecording()) {
                ModderRecorder.stop();
                return;
            }
            Activity activity = context.activity();
            try {
                Intent intent = new Intent(activity, ModderCaptureActivity.class);
                intent.putExtra(ModderCaptureActivity.EXTRA_SECONDS, seconds(value));
                activity.startActivity(intent);
            } catch (Exception error) {
                context.log("screen capture unavailable: " + error);
                context.toast("تسجيل الشاشة غير مضمّن في هذه النسخة");
            }
        }

        private static int seconds(String value) {
            String text = value == null ? "" : value.trim();
            StringBuilder digits = new StringBuilder();
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (Character.isDigit(c)) digits.append(c);
            }
            if (digits.length() == 0) return 120;
            try {
                return Math.max(5, Math.min(600, Integer.parseInt(digits.toString())));
            } catch (NumberFormatException error) {
                return 120;
            }
        }
    }

    static final class CopyText implements ModderAction {
        @Override
        public String id() {
            return "copyText";
        }

        @Override
        public void execute(ModderContext context, String value) throws Exception {
            String text = value == null ? "" : value;
            ClipboardManager clipboard =
                    (ClipboardManager) context.activity().getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) return;
            clipboard.setPrimaryClip(ClipData.newPlainText("modder", text));
            context.toast("تم نسخ النص");
        }
    }

    static final class Brightness implements ModderAction {
        @Override
        public String id() {
            return "brightness";
        }

        @Override
        public void execute(ModderContext context, String value) {
            Window window = context.activity().getWindow();
            WindowManager.LayoutParams params = window.getAttributes();
            float current = params.screenBrightness;
            if (current < 0f) current = 0.5f;
            float target;
            String trimmed = value == null ? "" : value.trim();
            if (trimmed.startsWith("+") || trimmed.startsWith("-")) {
                float delta = Float.parseFloat(trimmed.replace("%", ""));
                target = current + delta / 100f;
            } else if (!trimmed.isEmpty()) {
                target = Float.parseFloat(trimmed.replace("%", "")) / 100f;
            } else {
                target = current + 0.1f;
            }
            params.screenBrightness = Math.max(0.02f, Math.min(1f, target));
            window.setAttributes(params);
            context.toast("السطوع: " + Math.round(params.screenBrightness * 100) + "%");
        }
    }

    static final class Volume implements ModderAction {
        @Override
        public String id() {
            return "volume";
        }

        @Override
        public void execute(ModderContext context, String value) {
            AudioManager audio =
                    (AudioManager) context.activity().getSystemService(Context.AUDIO_SERVICE);
            if (audio == null) return;
            String trimmed = value == null ? "" : value.trim();
            int direction = trimmed.startsWith("-")
                    ? AudioManager.ADJUST_LOWER
                    : AudioManager.ADJUST_RAISE;
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction,
                    AudioManager.FLAG_SHOW_UI);
        }
    }

    static final class NightMode implements ModderAction {
        @Override
        public String id() {
            return "nightMode";
        }

        @Override
        public void execute(ModderContext context, String value) {
            Activity activity = context.activity();
            UiModeManager manager =
                    (UiModeManager) activity.getSystemService(Context.UI_MODE_SERVICE);
            if (manager == null) {
                context.toast("وضع الليل غير مدعوم");
                return;
            }
            boolean night = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            try {
                manager.setNightMode(night ? UiModeManager.MODE_NIGHT_NO : UiModeManager.MODE_NIGHT_YES);
                context.toast(night ? "الوضع النهاري" : "الوضع الليلي");
            } catch (SecurityException error) {
                context.log("night mode rejected: " + error);
                context.toast("النظام لا يسمح بتغيير وضع الليل");
            }
        }
    }

    static final class OpenActivity implements ModderAction {
        @Override
        public String id() {
            return "openActivity";
        }

        @Override
        public void execute(ModderContext context, String value) throws Exception {
            String className = value == null ? "" : value.trim();
            if (className.isEmpty()) return;
            className = context.qualify(className);
            Intent intent = new Intent();
            intent.setClassName(context.activity(), className);
            context.activity().startActivity(intent);
        }
    }

    static final class OpenUrl implements ModderAction {
        @Override
        public String id() {
            return "openUrl";
        }

        @Override
        public void execute(ModderContext context, String value) throws Exception {
            String url = value == null ? "" : value.trim();
            if (url.isEmpty()) return;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.activity().startActivity(intent);
        }
    }

    static final class OpenApp implements ModderAction {
        @Override
        public String id() {
            return "openApp";
        }

        @Override
        public void execute(ModderContext context, String value) throws Exception {
            String packageName = value == null ? "" : value.trim();
            if (packageName.isEmpty()) return;
            Intent intent = context.activity().getPackageManager().getLaunchIntentForPackage(packageName);
            if (intent == null) {
                context.toast("التطبيق غير مثبّت");
                return;
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.activity().startActivity(intent);
        }
    }

    static final class TapAt implements ModderAction {
        @Override
        public String id() {
            return "tapAt";
        }

        @Override
        public void execute(ModderContext context, String value) throws Exception {
            float[] ratios = ModderMath.parsePairs(value, 2);
            if (ratios == null) return;
            View decor = context.activity().getWindow().getDecorView();
            float x = decor.getWidth() * ratios[0];
            float y = decor.getHeight() * ratios[1];
            ModderMath.dispatchTap(decor, x, y);
        }
    }

    static final class Swipe implements ModderAction {
        @Override
        public String id() {
            return "swipe";
        }

        @Override
        public void execute(ModderContext context, String value) throws Exception {
            float[] ratios = ModderMath.parsePairs(value, 4);
            if (ratios == null) return;
            View decor = context.activity().getWindow().getDecorView();
            float x1 = decor.getWidth() * ratios[0];
            float y1 = decor.getHeight() * ratios[1];
            float x2 = decor.getWidth() * ratios[2];
            float y2 = decor.getHeight() * ratios[3];
            ModderMath.dispatchSwipe(decor, x1, y1, x2, y2, 220);
        }
    }

    static final class RunMacro implements ModderAction {
        @Override
        public String id() {
            return "runMacro";
        }

        @Override
        public void execute(ModderContext context, String value) {
            MacroRecorder.replay(context);
        }
    }

    static final class RecordMacro implements ModderAction {
        @Override
        public String id() {
            return "recordMacro";
        }

        @Override
        public void execute(ModderContext context, String value) {
            int seconds = 10;
            try {
                if (value != null && !value.trim().isEmpty()) {
                    seconds = Integer.parseInt(value.trim());
                }
            } catch (Exception ignored) {
            }
            MacroRecorder.start(context, Math.max(3, Math.min(60, seconds)));
        }
    }

    static final class InfoPanel implements ModderAction {
        @Override
        public String id() {
            return "infoPanel";
        }

        @Override
        public void execute(ModderContext context, String value) {
            InfoPanelView.toggle(context);
        }
    }

    static final class CloseApp implements ModderAction {
        @Override
        public String id() {
            return "closeApp";
        }

        @Override
        public void execute(ModderContext context, String value) {
            context.activity().finishAffinity();
        }
    }

    static final class RestartApp implements ModderAction {
        @Override
        public String id() {
            return "restartApp";
        }

        @Override
        public void execute(ModderContext context, String value) throws Exception {
            final Activity activity = context.activity();
            Intent intent = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
            if (intent == null) return;
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(intent);
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    android.os.Process.killProcess(android.os.Process.myPid());
                }
            }, 400L);
        }
    }

    static final class ClearCache implements ModderAction {
        @Override
        public String id() {
            return "clearCache";
        }

        @Override
        public void execute(ModderContext context, String value) {
            long freed = deleteRecursive(context.activity().getCacheDir());
            context.toast("تم مسح الكاش: " + (freed / 1024L) + " KB");
        }

        private long deleteRecursive(File file) {
            if (file == null || !file.exists()) return 0L;
            long freed = 0L;
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    freed += child.isDirectory() ? deleteRecursive(child) : child.length();
                    if (!child.isDirectory()) child.delete();
                }
            }
            return freed;
        }
    }

    static final class AutoClick implements ModderAction {
        private static final Handler HANDLER = new Handler(Looper.getMainLooper());
        private static Runnable pending;
        private static boolean running;

        @Override
        public String id() {
            return "autoClick";
        }

        @Override
        public void execute(final ModderContext context, String value) {
            if (running) {
                stop();
                context.toast("توقف النقر التلقائي");
                return;
            }
            float[] numbers = ModderMath.parsePairs(value, 4);
            if (numbers == null) {
                context.toast("صيغة النقر التلقائي: س,ص,الفاصل,العدد");
                return;
            }
            final float ratioX = numbers[0];
            final float ratioY = numbers[1];
            final long interval = (long) Math.max(50f, Math.min(60_000f, numbers[2]));
            final int count = (int) Math.max(1f, Math.min(10_000f, numbers[3]));

            final Activity origin = context.activity();
            pending = new Runnable() {
                private int fired;

                @Override
                public void run() {
                    Activity activity = origin != null && !origin.isFinishing()
                            ? origin
                            : CloneActivityRouter.currentActivity();
                    if (activity == null || activity.isFinishing()) {
                        stop();
                        return;
                    }
                    View decor = activity.getWindow().getDecorView();
                    int width = decor.getWidth() > 0
                            ? decor.getWidth()
                            : activity.getResources().getDisplayMetrics().widthPixels;
                    int height = decor.getHeight() > 0
                            ? decor.getHeight()
                            : activity.getResources().getDisplayMetrics().heightPixels;
                    ModderMath.dispatchTap(decor, width * ratioX, height * ratioY);
                    fired++;
                    if (fired >= count) {
                        stop();
                        return;
                    }
                    HANDLER.postDelayed(this, interval);
                }
            };
            running = true;
            context.toast("بدأ النقر التلقائي: " + count + " نقرة كل " + interval + "ms");
            HANDLER.post(pending);
        }

        private static void stop() {
            running = false;
            if (pending != null) HANDLER.removeCallbacks(pending);
            pending = null;
        }
    }

    static final class LockRotation implements ModderAction {
        @Override
        public String id() {
            return "lockRotation";
        }

        @Override
        public void execute(ModderContext context, String value) {
            Activity activity = context.activity();
            boolean locked = activity.getRequestedOrientation()
                    == android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LOCKED;
            activity.setRequestedOrientation(locked
                    ? android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    : android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LOCKED);
            context.toast(locked ? "أُلغي قفل التدوير" : "قُفل التدوير");
        }
    }

    static final class Diagnose implements ModderAction {
        @Override
        public String id() {
            return "diagnose";
        }

        @Override
        public void execute(ModderContext context, String value) {
            ModderDiagnostics.show(context);
        }
    }

    static final class HideButton implements ModderAction {
        @Override
        public String id() {
            return "hideButton";
        }

        @Override
        public void execute(ModderContext context, String value) {
            FloatingButtonController controller = context.controller();
            if (controller != null) controller.hideButton();
        }
    }

}
