package com.casinotracker.native_app.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.casinotracker.native_app.model.Casino;
import com.casinotracker.native_app.model.Timer;
import com.casinotracker.native_app.repository.CasinoRepository;

/**
 * Reschedules all notifications after device boot.
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }

        // Reload casinos and reschedule all pending notifications
        CasinoRepository repository = new CasinoRepository(context);
        repository.loadCasinos();

        NotificationHelper helper = new NotificationHelper(context);

        for (Casino casino : repository.getAllCasinos()) {
            for (Timer timer : casino.getTimers()) {
                if (timer.getLastCollected() != null) {
                    helper.scheduleNotification(casino, timer);
                }
            }
        }
    }
}
