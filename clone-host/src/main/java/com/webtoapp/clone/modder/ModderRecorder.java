package com.webtoapp.clone.modder;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.MediaRecorder;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.widget.Toast;
import android.view.WindowManager;

import com.webtoapp.clone.CloneDiagnostics;

import java.io.File;

public final class ModderRecorder {

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private static MediaRecorder recorder;
    private static MediaProjection projection;
    private static VirtualDisplay display;
    private static File output;
    private static Runnable onStopped;
    private static Context appContext;

    private ModderRecorder() {
    }

    public static boolean isRecording() {
        return recorder != null;
    }

    public static File outputFile() {
        return output;
    }

    public static void setOnStopped(Runnable callback) {
        onStopped = callback;
    }

    public static boolean start(Context context, int resultCode, android.content.Intent data) {
        if (isRecording()) return true;
        if (data == null) return false;
        MediaProjectionManager manager =
                (MediaProjectionManager) context.getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        if (manager == null) return false;

        appContext = context.getApplicationContext();
        File dir = new File(context.getExternalFilesDir(null), "recordings");
        if (!dir.exists() && !dir.mkdirs()) {
            CloneDiagnostics.log("Modder recorder: cannot create " + dir);
            return false;
        }
        File file = new File(dir, "rec-" + System.currentTimeMillis() + ".mp4");

        MediaRecorder created = createRecorder(context);
        MediaProjection granted = null;
        VirtualDisplay virtual = null;
        try {
            DisplayMetrics metrics = metrics(context);
            int width = even(metrics.widthPixels);
            int height = even(metrics.heightPixels);

            created.setVideoSource(MediaRecorder.VideoSource.SURFACE);
            created.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            created.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
            created.setVideoSize(width, height);
            created.setVideoFrameRate(30);
            created.setVideoEncodingBitRate(bitrate(width, height));
            created.setOutputFile(file.getAbsolutePath());
            created.prepare();

            granted = manager.getMediaProjection(resultCode, data);
            if (granted == null) throw new IllegalStateException("no projection");

            granted.registerCallback(new MediaProjection.Callback() {
                @Override
                public void onStop() {
                    stop();
                }
            }, HANDLER);

            virtual = granted.createVirtualDisplay(
                    "modder-recorder",
                    width,
                    height,
                    metrics.densityDpi,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    created.getSurface(),
                    null,
                    HANDLER
            );

            created.start();
            recorder = created;
            projection = granted;
            display = virtual;
            output = file;
            CloneDiagnostics.log("Modder recorder started: " + file.getAbsolutePath());
            return true;
        } catch (Exception error) {
            CloneDiagnostics.log("Modder recorder start failed: " + error);
            releaseQuietly(created, granted, virtual);
            file.delete();
            return false;
        }
    }

    public static void stop() {
        MediaRecorder active = recorder;
        MediaProjection granted = projection;
        VirtualDisplay virtual = display;
        recorder = null;
        projection = null;
        display = null;
        if (active != null) {
            try {
                active.stop();
            } catch (Exception error) {
                CloneDiagnostics.log("Modder recorder stop failed: " + error);
            }
        }
        releaseQuietly(active, granted, virtual);
        announceSaved();
        Runnable callback = onStopped;
        if (callback != null) {
            try {
                callback.run();
            } catch (Exception error) {
                CloneDiagnostics.log("Modder recorder stop callback failed: " + error);
            }
        }
    }

    private static void announceSaved() {
        final File file = output;
        if (file == null || !file.exists() || file.length() == 0) return;
        HANDLER.post(() -> {
            try {
                Toast.makeText(appContext, "حُفظ التسجيل: " + file.getName(), Toast.LENGTH_LONG).show();
            } catch (Exception error) {
                CloneDiagnostics.log("Modder recorder toast failed: " + error);
            }
        });
    }

    public static void scheduleAutoStop(int seconds) {
        int delay = Math.max(5, Math.min(600, seconds));
        HANDLER.postDelayed(() -> {
            if (isRecording()) stop();
        }, delay * 1000L);
    }

    private static MediaRecorder createRecorder(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return new MediaRecorder(context);
        }
        return new MediaRecorder();
    }

    private static void releaseQuietly(MediaRecorder active, MediaProjection granted, VirtualDisplay virtual) {
        if (active != null) {
            try {
                active.reset();
            } catch (Exception ignored) {
            }
            try {
                active.release();
            } catch (Exception ignored) {
            }
        }
        if (virtual != null) {
            try {
                virtual.release();
            } catch (Exception ignored) {
            }
        }
        if (granted != null) {
            try {
                granted.stop();
            } catch (Exception ignored) {
            }
        }
    }

    private static DisplayMetrics metrics(Context context) {
        WindowManager manager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics metrics = new DisplayMetrics();
        if (manager != null && manager.getDefaultDisplay() != null) {
            manager.getDefaultDisplay().getRealMetrics(metrics);
        } else {
            metrics = context.getResources().getDisplayMetrics();
        }
        if (metrics.widthPixels <= 0 || metrics.heightPixels <= 0) {
            metrics = context.getResources().getDisplayMetrics();
        }
        return metrics;
    }

    private static int even(int value) {
        return value % 2 == 0 ? value : value - 1;
    }

    private static int bitrate(int width, int height) {
        long pixels = (long) width * height;
        long rate = pixels / 4;
        return (int) Math.max(2_000_000L, Math.min(12_000_000L, rate));
    }
}
