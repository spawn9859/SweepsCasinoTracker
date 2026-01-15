package com.casinotracker.native_app.notification;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.casinotracker.native_app.MainActivity;
import com.casinotracker.native_app.R;
import com.casinotracker.native_app.model.Casino;
import com.casinotracker.native_app.model.Timer;
import com.casinotracker.native_app.util.PreferencesManager;
import com.casinotracker.native_app.util.TimerUtils;

/**
 * Helper class for managing notifications.
 * Respects user preferences for notifications.
 */
public class NotificationHelper {
    public static final String CHANNEL_ID_BONUS = "bonus_ready_channel";
    public static final String CHANNEL_ID_PRIORITY = "priority_bonus_channel";

    public static final String EXTRA_CASINO_ID = "casino_id";
    public static final String EXTRA_TIMER_ID = "timer_id";
    public static final String EXTRA_CASINO_NAME = "casino_name";

    private final Context context;
    private final NotificationManager notificationManager;
    private final AlarmManager alarmManager;
    private final PreferencesManager prefs;

    public NotificationHelper(Context context) {
        this.context = context;
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        this.alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        this.prefs = new PreferencesManager(context);
        createNotificationChannels();
    }

    /**
     * Create notification channels (required for Android 8+).
     */
    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Standard bonus channel
            NotificationChannel bonusChannel = new NotificationChannel(
                    CHANNEL_ID_BONUS,
                    "Bonus Ready",
                    NotificationManager.IMPORTANCE_DEFAULT);
            bonusChannel.setDescription("Notifications when a casino bonus is ready to collect");
            notificationManager.createNotificationChannel(bonusChannel);

            // High priority channel for tier A casinos
            NotificationChannel priorityChannel = new NotificationChannel(
                    CHANNEL_ID_PRIORITY,
                    "Priority Bonuses",
                    NotificationManager.IMPORTANCE_HIGH);
            priorityChannel.setDescription("High priority notifications for top tier casinos");
            priorityChannel.enableVibration(true);
            notificationManager.createNotificationChannel(priorityChannel);
        }
    }

    /**
     * Schedule a notification for when a bonus becomes ready.
     */
    public void scheduleNotification(Casino casino, Timer timer) {
        // Don't schedule if notifications are disabled globally
        if (!prefs.isNotificationsEnabled()) {
            return;
        }

        // Don't schedule if this casino has notifications disabled
        if (!casino.isNotifyOnReady()) {
            return;
        }

        if (timer.getLastCollected() == null) {
            return; // Never collected, no need to schedule
        }

        double freqHours = TimerUtils.parseFrequency(timer.getFrequency());
        long freqMs = (long) (freqHours * 60 * 60 * 1000);
        long triggerTime = timer.getLastCollected() + freqMs;

        // Don't schedule if already past
        if (triggerTime <= System.currentTimeMillis()) {
            return;
        }

        int notificationId = generateNotificationId(casino, timer);

        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra(EXTRA_CASINO_ID, casino.getId());
        intent.putExtra(EXTRA_TIMER_ID, timer.getId());
        intent.putExtra(EXTRA_CASINO_NAME, casino.getName());
        intent.putExtra("is_priority", "A".equals(casino.getTier()));

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            pendingIntent);
                } else {
                    // Fallback to inexact alarm
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent);
            }
        } catch (SecurityException e) {
            // Fallback if exact alarms not permitted
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        }
    }

    /**
     * Cancel a scheduled notification.
     */
    public void cancelNotification(String casinoId, String timerId) {
        int notificationId = generateNotificationId(casinoId, timerId);

        Intent intent = new Intent(context, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        alarmManager.cancel(pendingIntent);
        notificationManager.cancel(notificationId);
    }

    /**
     * Show a notification immediately.
     * Respects user preferences for notifications.
     */
    public void showNotification(String casinoId, String casinoName, String timerId, boolean isPriority) {
        // Check if notifications are enabled
        if (!prefs.isNotificationsEnabled()) {
            return;
        }

        // Check quiet hours
        if (prefs.isInQuietHours()) {
            return;
        }

        int notificationId = generateNotificationId(casinoId, timerId);
        String channelId = isPriority ? CHANNEL_ID_PRIORITY : CHANNEL_ID_BONUS;

        // Intent to open app when notification is tapped
        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra(EXTRA_CASINO_ID, casinoId);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String title = isPriority ? "🌟 Priority Bonus Ready!" : "💰 Bonus Ready!";
        String text = casinoName + " bonus is ready to collect";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(isPriority ? NotificationCompat.PRIORITY_HIGH : NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(contentIntent)
                .setAutoCancel(true);

        // Apply vibration preference
        if (prefs.isNotificationVibrate()) {
            builder.setVibrate(new long[] { 0, 250, 250, 250 });
        } else {
            builder.setVibrate(new long[] { 0 });
        }

        // Apply LED preference
        if (prefs.isNotificationLed()) {
            builder.setLights(Color.CYAN, 1000, 1000);
        }

        // Apply sound preference
        String soundUri = prefs.getNotificationSound();
        if (soundUri != null && !soundUri.isEmpty()) {
            builder.setSound(Uri.parse(soundUri));
        } else {
            builder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
        }

        notificationManager.notify(notificationId, builder.build());
    }

    /**
     * Generate a unique notification ID from casino and timer IDs.
     */
    private int generateNotificationId(Casino casino, Timer timer) {
        return generateNotificationId(casino.getId(), timer.getId());
    }

    private int generateNotificationId(String casinoId, String timerId) {
        String combined = casinoId + "_" + timerId;
        return combined.hashCode() & 0x7FFFFFFF; // Ensure positive
    }
}
