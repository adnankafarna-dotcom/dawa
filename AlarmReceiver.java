package com.dawa.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** Fires at the dose time: starts the ringing service, then sets the following alarm. */
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        long at = intent.getLongExtra(Alarms.EXTRA_AT, 0);
        String text = intent.getStringExtra(Alarms.EXTRA_TEXT);
        // Skip a dose that is more than 30 minutes old (for example the phone was off).
        if (at == 0 || System.currentTimeMillis() - at < 30 * 60 * 1000L) {
            Intent s = new Intent(c, AlarmService.class).putExtra(Alarms.EXTRA_TEXT, text == null ? "" : text);
            try {
                if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(s); else c.startService(s);
            } catch (Exception ignored) {
            }
        }
        Alarms.scheduleNext(c);
    }
}
