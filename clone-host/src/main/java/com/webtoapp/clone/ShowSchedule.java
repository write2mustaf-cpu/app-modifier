package com.webtoapp.clone;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class ShowSchedule {

    public static final String MODE_ONCE = "ONCE";
    public static final String MODE_EVERY_LAUNCH = "EVERY_LAUNCH";
    public static final String MODE_INTERVAL = "INTERVAL";

    public static class State {
        public int shownCount = 0;
        public long lastShownAt = 0L;
        public boolean paused = false;
        public int launches = 0;
        public long lastShownDay = 0L;
    }

    public String mode = MODE_EVERY_LAUNCH;
    public int delaySeconds = 0;
    public int maxShows = 0;
    public int intervalMinutes = 0;
    public long startDay = 0L;
    public long endDay = 0L;
    public int weekdaysMask = 0;
    public int timeStartMinute = -1;
    public int timeEndMinute = -1;
    public boolean paused = false;
    public boolean showOnLaunch = true;
    public boolean showOnNoNetwork = false;
    public int networkDelaySeconds = 0;
    public int networkReappearMinutes = 0;
    public boolean bypassIntervalOnLaunch = false;
    public boolean oncePerDay = false;
    public int minLaunches = 0;

    public static ShowSchedule parse(JSONObject json) {
        ShowSchedule schedule = new ShowSchedule();
        if (json == null) return schedule;
        schedule.mode = json.optString("mode", MODE_EVERY_LAUNCH);
        schedule.delaySeconds = Math.max(0, json.optInt("delaySeconds", 0));
        schedule.maxShows = Math.max(0, json.optInt("maxShows", 0));
        schedule.intervalMinutes = Math.max(0, json.optInt("intervalMinutes", 0));
        schedule.startDay = json.optLong("startDay", 0L);
        schedule.endDay = json.optLong("endDay", 0L);
        schedule.weekdaysMask = json.optInt("weekdaysMask", 0);
        schedule.timeStartMinute = json.optInt("timeStartMinute", -1);
        schedule.timeEndMinute = json.optInt("timeEndMinute", -1);
        schedule.paused = json.optBoolean("paused", false);
        schedule.showOnLaunch = json.optBoolean("showOnLaunch", true);
        schedule.showOnNoNetwork = json.optBoolean("showOnNoNetwork", false);
        schedule.networkDelaySeconds = Math.max(0, json.optInt("networkDelaySeconds", 0));
        schedule.networkReappearMinutes = Math.max(0, json.optInt("networkReappearMinutes", 0));
        schedule.bypassIntervalOnLaunch = json.optBoolean("bypassIntervalOnLaunch", false);
        schedule.oncePerDay = json.optBoolean("oncePerDay", false);
        schedule.minLaunches = Math.max(0, json.optInt("minLaunches", 0));
        return schedule;
    }

    public boolean allowsNow(long nowMillis, State state) {
        return allowsNow(nowMillis, state, false);
    }

    public boolean allowsNow(long nowMillis, State state, boolean ignoreInterval) {
        if (paused || state == null || state.paused) return false;

        long day = epochDay(nowMillis);
        if (startDay > 0 && day < startDay) return false;
        if (endDay > 0 && day > endDay) return false;

        if (weekdaysMask != 0) {
            int bit = 1 << (weekdayIndex(nowMillis));
            if ((weekdaysMask & bit) == 0) return false;
        }

        if (timeStartMinute >= 0 && timeEndMinute >= 0) {
            int minute = minuteOfDay(nowMillis);
            boolean inside = timeStartMinute <= timeEndMinute
                    ? minute >= timeStartMinute && minute <= timeEndMinute
                    : minute >= timeStartMinute || minute <= timeEndMinute;
            if (!inside) return false;
        }

        if (minLaunches > 0 && state.launches < minLaunches) return false;

        if (oncePerDay && state.lastShownDay > 0 && state.lastShownDay == epochDay(nowMillis)) return false;

        if (maxShows > 0 && state.shownCount >= maxShows) return false;

        if (MODE_ONCE.equals(mode) && state.shownCount > 0) return false;

        if (!ignoreInterval && MODE_INTERVAL.equals(mode) && intervalMinutes > 0 && state.lastShownAt > 0
                && nowMillis - state.lastShownAt < intervalMinutes * 60000L) {
            return false;
        }

        return true;
    }

    public boolean networkAllows(long nowMillis, State state, long lastNetworkShownAt) {
        if (!showOnNoNetwork || state == null) return false;
        if (networkReappearMinutes > 0 && lastNetworkShownAt > 0
                && nowMillis - lastNetworkShownAt < networkReappearMinutes * 60000L) {
            return false;
        }
        return allowsNow(nowMillis, state);
    }

    public static long epochDay(long millis) {
        Calendar calendar = Calendar.getInstance(TimeZone.getDefault(), Locale.ROOT);
        calendar.setTimeInMillis(millis);
        return calendar.get(Calendar.YEAR) * 1000L + calendar.get(Calendar.DAY_OF_YEAR);
    }

    public static int minuteOfDay(long millis) {
        Calendar calendar = Calendar.getInstance(TimeZone.getDefault(), Locale.ROOT);
        calendar.setTimeInMillis(millis);
        return calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE);
    }

    public static int weekdayIndex(long millis) {
        Calendar calendar = Calendar.getInstance(TimeZone.getDefault(), Locale.ROOT);
        calendar.setTimeInMillis(millis);
        switch (calendar.get(Calendar.DAY_OF_WEEK)) {
            case Calendar.MONDAY: return 0;
            case Calendar.TUESDAY: return 1;
            case Calendar.WEDNESDAY: return 2;
            case Calendar.THURSDAY: return 3;
            case Calendar.FRIDAY: return 4;
            case Calendar.SATURDAY: return 5;
            default: return 6;
        }
    }

    public static class Store {
        private static final String PREFS = "clone_schedule";

        public static State load(Context context, String scope) {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            State state = new State();
            state.shownCount = prefs.getInt(scope + "_count", 0);
            state.lastShownAt = prefs.getLong(scope + "_last", 0L);
            state.paused = prefs.getBoolean(scope + "_paused", false);
            state.launches = prefs.getInt(scope + "_launches", 0);
            state.lastShownDay = prefs.getLong(scope + "_last_day", 0L);
            return state;
        }

        public static void recordShown(Context context, String scope, long nowMillis) {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            int count = prefs.getInt(scope + "_count", 0) + 1;
            prefs.edit()
                    .putInt(scope + "_count", count)
                    .putLong(scope + "_last", nowMillis)
                    .putLong(scope + "_last_day", epochDay(nowMillis))
                    .apply();
        }

        public static int recordLaunch(Context context, String scope) {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            int launches = prefs.getInt(scope + "_launches", 0) + 1;
            prefs.edit().putInt(scope + "_launches", launches).apply();
            return launches;
        }

        public static void setPaused(Context context, String scope, boolean paused) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(scope + "_paused", paused)
                    .apply();
        }

        public static void reset(Context context, String scope) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .remove(scope + "_count")
                    .remove(scope + "_last")
                    .remove(scope + "_last_day")
                    .remove(scope + "_launches")
                    .apply();
        }

        public static long lastNetworkShownAt(Context context, String scope) {
            return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getLong(scope + "_network_last", 0L);
        }

        public static void recordNetworkShown(Context context, String scope, long nowMillis) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(scope + "_network_last", nowMillis)
                    .apply();
        }
    }
}
