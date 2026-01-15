package com.casinotracker.native_app.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Receives scheduled notification alarms and shows the notification.
 */
public class NotificationReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String casinoId = intent.getStringExtra(NotificationHelper.EXTRA_CASINO_ID);
        String timerId = intent.getStringExtra(NotificationHelper.EXTRA_TIMER_ID);
        String casinoName = intent.getStringExtra(NotificationHelper.EXTRA_CASINO_NAME);
        boolean isPriority = intent.getBooleanExtra("is_priority", false);

        if (casinoId == null || casinoName == null) {
            return;
        }

        NotificationHelper helper = new NotificationHelper(context);
        helper.showNotification(casinoId, casinoName, timerId, isPriority);
    }
}
