package com.webtoapp.clone.modder;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.webtoapp.clone.CloneActivityRouter;
import com.webtoapp.clone.CloneDiagnostics;
import com.webtoapp.clone.CloneInjectedButton;

import java.io.File;
import java.io.FileOutputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

public final class ModderDiagnostics {

    private static final String REPORT_FILE = "modder_diagnostics.txt";

    private static final List<String> EVENTS = new ArrayList<>();
    private static String attachPoint = "not attached yet";
    private static String attachGeometry = "";
    private static String lastFailure = "none";

    private ModderDiagnostics() {
    }

    static void markAttached(Activity activity, ViewGroup root, CloneInjectedButton view) {
        attachPoint = root.getClass().getName();
        view.post(new Runnable() {
            @Override
            public void run() {
                attachGeometry = view.getWidth() + "x" + view.getHeight()
                        + " at (" + Math.round(view.getX()) + "," + Math.round(view.getY()) + ")"
                        + " shown=" + view.isShown()
                        + " alpha=" + view.getAlpha();
            }
        });
        record("attached to " + activity.getClass().getName() + " via " + attachPoint);
    }

    static void markFailure(String reason) {
        lastFailure = reason;
        record("failure: " + reason);
    }

    static void record(String event) {
        EVENTS.add(event);
        while (EVENTS.size() > 40) EVENTS.remove(0);
    }

    public static String report(Context context) {
        StringBuilder out = new StringBuilder();
        out.append("تقرير تشخيص الحقن\n");
        out.append("الحزمة: ").append(context.getPackageName()).append('\n');
        out.append("الجهاز: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append(" / API ").append(Build.VERSION.SDK_INT).append('\n');
        out.append('\n');

        point(out, 1, "تعديل AndroidManifest.xml", manifestCheck(context));
        point(out, 2, "حقن المتحكم في النشاط", hookCheck(context));
        point(out, 3, "سجلات smali", "لا ينطبق: لا يوجد ترقيع smali. الحقن يعتمد على ActivityLifecycleCallbacks، فلا توجد أرقام سجلات قابلة للخطأ.");
        point(out, 4, "الكلاس المحقون داخل DEX", dexCheck(context));
        point(out, 5, "إضافة العرض بعد التخطيط", "نقطة الإضافة: " + attachPoint + "\nقياسات الزر: " + attachGeometry);
        point(out, 6, "ترتيب الطبقات (z-order)", zOrderCheck());
        point(out, 7, "قراءة assets/modder_config.json", configCheck(context));
        point(out, 8, "حساب الحجم والإحداثيات", geometryCheck(context));
        point(out, 9, "النشاط المستهدف", activityCheck(context));
        point(out, 10, "إعادة التوقيع", signingCheck(context));
        point(out, 11, "حماية التطبيق المستهدف", integrityCheck(context));
        point(out, 12, "حالة الزر الآن", buttonStateCheck(context));

        out.append('\n').append("أحداث الحقن:\n");
        synchronized (EVENTS) {
            for (String event : EVENTS) out.append("  - ").append(event).append('\n');
        }
        out.append('\n').append("سجل التشخيص:\n").append(CloneDiagnostics.recent());
        return out.toString();
    }

    private static void point(StringBuilder out, int index, String title, String body) {
        out.append('[').append(index).append("] ").append(title).append('\n')
                .append("    ").append(body.replace("\n", "\n    ")).append('\n');
    }

    private static String buttonStateCheck(Context context) {
        ModderConfig config = CloneActivityRouter.modder();
        if (config == null) return "لا يوجد إعداد للزر في هذه العملية";
        Activity activity = CloneActivityRouter.currentActivity();
        boolean inWindow = ModderSchedule.isActive(config);
        return "مفعّل=" + config.enabled
                + " | النطاق=" + (config.allActivities ? "كل الأنشطة" : String.valueOf(config.activities.size()))
                + " | الجدول: " + ModderSchedule.describe(config, java.util.Calendar.getInstance())
                + " | نافذة عائمة=" + (ModderOverlayHost.isShowing() ? "تعمل" : "لا")
                + " | قفل=" + (config.lockPassword == null || config.lockPassword.trim().isEmpty()
                        ? "بدون" : (ModderLock.isLocked(config) ? "مقفل" : "مفتوح لهذه الجلسة"))
                + " | متحكم=" + (CloneActivityRouter.controller() != null ? "متصل" : "غير متصل")
                + (inWindow ? "" : "\nالسبب المرجّح لغياب الزر: خارج نافذة الجدول الزمني")
                + (activity == null ? "\nلا يوجد نشاط حالي مسجّل" : "");
    }

    private static String manifestCheck(Context context) {
        try {
            ComponentName provider = new ComponentName(context.getPackageName(),
                    "com.webtoapp.clone.CloneProcessProvider");
            ProviderInfo info = context.getPackageManager().getProviderInfo(provider, 0);
            if (info == null) return "فشل: المزوّد غير معلن في البيان";
            return "نجاح: CloneProcessProvider معلن، المزوّد شُغّل تلقائياً عند إقلاع العملية"
                    + "، الراوتر " + (CloneActivityRouter.isInstalled() ? "مثبّت" : "غير مثبّت");
        } catch (Throwable error) {
            return "فشل: " + error;
        }
    }

    private static String hookCheck(Context context) {
        Activity activity = CloneActivityRouter.currentActivity();
        if (activity == null) return "فشل: لا يوجد نشاط حالي مسجّل";
        ModderConfig config = CloneActivityRouter.modder();
        boolean hooked = config != null && config.injectsInto(activity.getClass().getName());
        return (hooked ? "نجاح" : "فشل")
                + ": النشاط الحالي " + activity.getClass().getName()
                + "، النطاق=" + (config == null ? "?" : (config.allActivities ? "كل الأنشطة" : String.valueOf(config.activities.size())))
                + "، متصل=" + (CloneActivityRouter.controller() != null);
    }

    private static String dexCheck(Context context) {
        StringBuilder out = new StringBuilder();
        String[] classes = {
                "com.webtoapp.clone.modder.FloatingButtonController",
                "com.webtoapp.clone.modder.ModderConfig",
                "com.webtoapp.clone.modder.ActionRegistry"
        };
        for (String name : classes) {
            try {
                Class.forName(name);
                out.append(name).append(" موجود\n");
            } catch (Throwable error) {
                out.append(name).append(" مفقود: ").append(error).append('\n');
            }
        }
        try {
            ApplicationInfo info = context.getApplicationInfo();
            File source = new File(info.sourceDir);
            out.append("base.apk=").append(source.length() / 1024L).append("KB")
                    .append("، splitDex=").append(info.splitPublicSourceDirs == null ? 0 : info.splitPublicSourceDirs.length)
                    .append("\nكلاساتنا في DEX مستقل، فلا يوجد خطر تجاوز 65K داخل ملف واحد");
        } catch (Throwable error) {
            out.append("تعذّر فحص APK: ").append(error);
        }
        return out.toString();
    }

    private static String zOrderCheck() {
        FloatingButtonController controller = CloneActivityRouter.controller();
        if (controller == null || controller.button() == null) return "لا يوجد زر لعرض ترتيبه";
        CloneInjectedButton view = controller.button();
        ViewGroup parent = (ViewGroup) view.getParent();
        if (parent == null) return "الزر غير مرتبط بأي حاوية";
        int index = parent.indexOfChild(view);
        return "index=" + index + "/" + parent.getChildCount()
                + "، elevation=" + view.getElevation()
                + "، translationZ=" + view.getTranslationZ()
                + "، isShown=" + view.isShown();
    }

    private static String configCheck(Context context) {
        try {
            String json = ModderConfig.readAsset(context.getAssets(), ModderConfig.ASSET);
            ModderConfig parsed = ModderConfig.parse(json);
            if (parsed == null) return "فشل: الملف موجود لكن التحليل أعاد null (سيُستخدم الافتراضي)";
            return "نجاح: " + json.length() + " حرفاً، enabled=" + parsed.enabled
                    + "، allActivities=" + parsed.allActivities
                    + "، أنشطة=" + parsed.activities.size()
                    + "، حجم=" + parsed.sizeDp + "dp، شفافية=" + parsed.opacity + "%"
                    + "\nالقيَم الافتراضية مطبّقة عند غياب أي حقل";
        } catch (Throwable error) {
            return "فشل: تعذّرت قراءة الملف: " + error + " (يُستخدم الافتراضي)";
        }
    }

    private static String geometryCheck(Context context) {
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        ModderConfig config = CloneActivityRouter.modder();
        if (config == null) return "لا يوجد إعداد لعرض القياسات";
        int sizePx = Math.round(Math.max(36, Math.min(96, config.sizeDp)) * metrics.density);
        float x = config.fixedX * metrics.widthPixels;
        float y = config.fixedY * metrics.heightPixels;
        boolean inside = x >= 0 && y >= 0 && x <= metrics.widthPixels && y <= metrics.heightPixels;
        return "الشاشة=" + metrics.widthPixels + "x" + metrics.heightPixels
                + "، الكثافة=" + metrics.density
                + "، حجم الزر=" + sizePx + "px"
                + "، الموضع الثابت=(" + Math.round(x) + "," + Math.round(y) + ")"
                + "، داخل الشاشة=" + inside
                + "، الشفافية=" + Math.max(0.2f, Math.min(1f, config.opacity / 100f));
    }

    private static String activityCheck(Context context) {
        Activity activity = CloneActivityRouter.currentActivity();
        String launcher = "";
        try {
            ComponentName resolved = context.getPackageManager()
                    .getLaunchIntentForPackage(context.getPackageName()).getComponent();
            launcher = resolved == null ? "" : resolved.getClassName();
        } catch (Throwable ignored) {
        }
        String current = activity == null ? "?" : activity.getClass().getName();
        return "الحالي=" + current + "\nالـLauncher=" + launcher
                + (current.equals(launcher) ? "\nالحالي هو الـLauncher نفسه" : "\nالحالي نشاط داخلي، والحقن يتبعه");
    }

    private static String signingCheck(Context context) {
        try {
            PackageInfo info;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info = context.getPackageManager().getPackageInfo(
                        context.getPackageName(), PackageManager.GET_SIGNING_CERTIFICATES);
                if (info.signingInfo == null || info.signingInfo.getApkContentsSigners().length == 0) {
                    return "فشل: لا توجد شهادات توقيع";
                }
                byte[] cert = info.signingInfo.getApkContentsSigners()[0].toByteArray();
                return "نجاح: بصمة الشهادة " + sha256(cert).substring(0, 32) + "…"
                        + "\nإن كانت البصمة مختلفة عن الأصل، فالتطبيق أُعيد توقيعه بالنسخة المعدّلة";
            }
            return "نجاح: توقيع v1 (API " + Build.VERSION.SDK_INT + ")";
        } catch (Throwable error) {
            return "فشل: " + error;
        }
    }

    private static String integrityCheck(Context context) {
        StringBuilder out = new StringBuilder();
        out.append("فشل الإرفاق الأخير: ").append(lastFailure);
        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            out.append("\nإصدار الحزمة: ").append(info.versionName);
        } catch (Throwable ignored) {
        }
        out.append("\nفحوصات السلامة (SafetyNet/Play Integrity/توقيع) لا تُكتشف مسبقاً؛"
                + " إن اختفى الزر في تطبيق واحد فقط فارجع إلى سجل التشخيص أعلاه");
        return out.toString();
    }

    private static String sha256(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            StringBuilder builder = new StringBuilder();
            for (byte b : hash) builder.append(String.format("%02x", b));
            return builder.toString();
        } catch (Throwable error) {
            return "";
        }
    }

    static void show(final ModderContext context) {
        final Activity activity = context.activity();
        final String text = report(activity);
        writeFile(activity, text);

        ScrollView scroll = new ScrollView(activity);
        TextView body = new TextView(activity);
        body.setText(text);
        body.setTextSize(12f);
        body.setTextIsSelectable(true);
        body.setPadding(24, 24, 24, 24);
        scroll.addView(body);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("تشخيص الحقن")
                .setView(container)
                .setNegativeButton("إغلاق", null)
                .create();

        Button copy = new Button(activity);
        copy.setText("نسخ التقرير");
        copy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copyToClipboard(activity, text);
                Toast.makeText(activity, "تم نسخ التقرير", Toast.LENGTH_SHORT).show();
            }
        });
        container.addView(copy);

        dialog.show();
    }

    private static void copyToClipboard(Context context, String text) {
        try {
            ClipboardManager manager =
                    (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            manager.setPrimaryClip(ClipData.newPlainText("modder-diagnostics", text));
        } catch (Throwable error) {
            CloneDiagnostics.log("diagnostics copy failed: " + error);
        }
    }

    private static void writeFile(Context context, String text) {
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(new File(context.getFilesDir(), REPORT_FILE));
            out.write(text.getBytes("UTF-8"));
        } catch (Throwable error) {
            CloneDiagnostics.log("diagnostics write failed: " + error);
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
