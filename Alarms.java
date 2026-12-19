package com.dawa.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

/** Keeps the dose list the page sends and sets the phone's alarm clock for the next one. */
final class Alarms {
    private static final String PREFS = "dawa";
    private static final String KEY = "list";
    static final String EXTRA_TEXT = "text";
    static final String EXTRA_AT = "at";

    private Alarms() {}

    static void save(Context c, String json) {
        prefs(c).edit().putString(KEY, json == null ? "[]" : json).apply();
        scheduleNext(c);
    }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static void scheduleNext(Context c) {
        long now = System.currentTimeMillis();
        long best = Long.MAX_VALUE;
        String text = "";
        try {
            JSONArray a = new JSONArray(prefs(c).getString(KEY, "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                long at = o.optLong("at", 0);
                if (at > now + 1000 && at < best) {
                    best = at;
                    text = o.optString("n", "");
                }
            }
        } catch (Exception ignored) {
        }

        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(c, AlarmReceiver.class);
        if (best == Long.MAX_VALUE) {
            PendingIntent old = PendingIntent.getBroadcast(c, 0, i, PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
            if (old != null) am.cancel(old);
            return;
        }
        i.putExtra(EXTRA_TEXT, text);
        i.putExtra(EXTRA_AT, best);
        PendingIntent fire = PendingIntent.getBroadcast(c, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent show = PendingIntent.getActivity(c, 1, new Intent(c, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, best, fire);
            } else {
                am.setAlarmClock(new AlarmManager.AlarmClockInfo(best, show), fire);
            }
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, best, fire);
        }
    }
}
