package com.hybridfit.app.receivers;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.time.LocalDateTime;
import java.time.ZoneId;

/** Programme les alarmes reçues par WorkoutReminderReceiver. */
public final class ReminderScheduler {

    private static final int DAILY_REQUEST = 0;

    private ReminderScheduler() {
    }

    /** Rappel ponctuel pour une séance. */
    public static void scheduleWorkout(Context context, long workoutId, String title, long triggerAt) {
        Intent intent = new Intent(context, WorkoutReminderReceiver.class)
                .putExtra(WorkoutReminderReceiver.EXTRA_TITLE, title)
                .putExtra(WorkoutReminderReceiver.EXTRA_ID, (int) (1000 + workoutId));
        PendingIntent pi = PendingIntent.getBroadcast(context, (int) (1000 + workoutId), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am != null) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
    }

    /** Rappel quotidien à heure fixe, ou annulation. */
    public static void scheduleDaily(Context context, boolean enabled, int hour, int minute) {
        Intent intent = new Intent(context, WorkoutReminderReceiver.class)
                .putExtra(WorkoutReminderReceiver.EXTRA_ID, 1);
        PendingIntent pi = PendingIntent.getBroadcast(context, DAILY_REQUEST, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am == null) return;
        am.cancel(pi);
        if (!enabled) return;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0);
        if (!next.isAfter(now)) next = next.plusDays(1);
        long at = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, at, AlarmManager.INTERVAL_DAY, pi);
    }
}
