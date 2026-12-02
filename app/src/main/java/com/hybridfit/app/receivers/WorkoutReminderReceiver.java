package com.hybridfit.app.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.hybridfit.app.R;
import com.hybridfit.app.utils.NotificationHelper;

/** Reçoit l'alarme programmée (rappel de séance ou rappel quotidien) et affiche la notification. */
public class WorkoutReminderReceiver extends BroadcastReceiver {

    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_ID = "id";

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra(EXTRA_TITLE);
        int id = intent.getIntExtra(EXTRA_ID, 1);
        String text = title != null
                ? context.getString(R.string.notif_workout_text, title)
                : context.getString(R.string.notif_daily_text);
        NotificationHelper.show(context, id, context.getString(R.string.notif_title), text);
    }
}
