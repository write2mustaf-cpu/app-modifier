package com.webtoapp.clone.modder;

import java.util.Calendar;

public final class ModderSchedule {

    private ModderSchedule() {
    }

    public static boolean isActive(ModderConfig config, Calendar now) {
        if (config == null || !config.scheduleEnabled) return true;
        if (!dayAllowed(config, now.get(Calendar.DAY_OF_WEEK))) return false;
        return hourAllowed(config, now.get(Calendar.HOUR_OF_DAY));
    }

    public static boolean isActive(ModderConfig config) {
        return isActive(config, Calendar.getInstance());
    }

    static boolean dayAllowed(ModderConfig config, int dayOfWeek) {
        if (config.scheduleDaysMask == 0) return true;
        return ((config.scheduleDaysMask >> dayOfWeek) & 1) == 1;
    }

    static boolean hourAllowed(ModderConfig config, int hourOfDay) {
        if (config.scheduleStartHour <= config.scheduleEndHour) {
            return hourOfDay >= config.scheduleStartHour && hourOfDay < config.scheduleEndHour;
        }
        return hourOfDay >= config.scheduleStartHour || hourOfDay < config.scheduleEndHour;
    }

    public static String describe(ModderConfig config, Calendar now) {
        if (config == null) return "لا يوجد إعداد";
        if (!config.scheduleEnabled) return "غير مجدول: الزر مسموح في كل وقت";
        String window = config.scheduleStartHour + ":00 → " + config.scheduleEndHour + ":00";
        String days = config.scheduleDaysMask == 0
                ? "كل الأيام"
                : config.scheduleDaysMask == 0b10000010 ? "عطلة الأسبوع"
                : config.scheduleDaysMask == 0b01111100 ? "أيام العمل"
                : "قناع " + config.scheduleDaysMask;
        boolean day = dayAllowed(config, now.get(Calendar.DAY_OF_WEEK));
        boolean hour = hourAllowed(config, now.get(Calendar.HOUR_OF_DAY));
        String state = day && hour ? "داخل النافذة" : "خارج النافذة";
        return "مجدول " + window + " / " + days
                + " | الآن " + now.get(Calendar.DAY_OF_WEEK) + " الساعة "
                + now.get(Calendar.HOUR_OF_DAY) + " → " + state;
    }
}
