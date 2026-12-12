package com.webtoapp.clone.modder;

import java.util.Calendar;

public final class ModderSchedule {

    private ModderSchedule() {
    }

    public static boolean isActive(ModderConfig config, Calendar now) {
        if (config == null || !config.scheduleEnabled) return true;
        int day = now.get(Calendar.DAY_OF_WEEK);
        int hour = now.get(Calendar.HOUR_OF_DAY);
        if (config.scheduleDaysMask != 0 && ((config.scheduleDaysMask >> day) & 1) == 0) return false;
        if (config.scheduleStartHour <= config.scheduleEndHour) {
            return hour >= config.scheduleStartHour && hour < config.scheduleEndHour;
        }
        return hour >= config.scheduleStartHour || hour < config.scheduleEndHour;
    }

    public static boolean isActive(ModderConfig config) {
        return isActive(config, Calendar.getInstance());
    }
}
