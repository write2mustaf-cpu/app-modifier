package com.webtoapp.clone.modder;

public final class ModderLabels {

    private ModderLabels() {
    }

    public static String of(String actionId) {
        if (actionId == null) return "";
        switch (actionId) {
            case "menu": return "القائمة";
            case "toggleActivation": return "تفعيل/تعطيل شاشة التفعيل";
            case "toggleAnnouncement": return "تفعيل/تعطيل الإعلان";
            case "toggleFullscreen": return "ملء الشاشة";
            case "timer": return "مؤقت";
            case "screenshot": return "لقطة شاشة";
            case "screenRecord": return "تسجيل الشاشة";
            case "copyText": return "نسخ نص";
            case "brightness": return "السطوع";
            case "volume": return "الصوت";
            case "nightMode": return "الوضع الليلي";
            case "openActivity": return "فتح شاشة";
            case "openUrl": return "فتح رابط";
            case "openApp": return "فتح تطبيق";
            case "tapAt": return "نقرة في إحداثيات";
            case "swipe": return "إيماءة سحب";
            case "runMacro": return "تشغيل ماكرو";
            case "recordMacro": return "تسجيل ماكرو";
            case "infoPanel": return "لوحة المعلومات";
            case "closeApp": return "إغلاق التطبيق";
            case "restartApp": return "إعادة تشغيل";
            case "clearCache": return "مسح الكاش";
            case "hideButton": return "إخفاء الزر";
            case "diagnose": return "تشخيص الحقن";
            case "autoClick": return "نقر تلقائي";
            case "lockRotation": return "قفل التدوير";
            default: return actionId;
        }
    }
}
