package com.casinotracker.native_app.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import com.casinotracker.native_app.model.Casino;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manages SharedPreferences for app settings and data persistence.
 */
public class PreferencesManager {
    private static final String PREFS_NAME = "casino_tracker_prefs";

    // Data keys
    private static final String KEY_CASINOS = "casinos";
    private static final String KEY_DELETED_IDS = "deleted_ids";
    private static final String KEY_SORT_MODE = "sort_mode";
    private static final String KEY_SPEED_RUN = "speed_run";

    // Theme keys
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_ACCENT_COLOR = "accent_color";

    // Notification keys
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    private static final String KEY_NOTIFICATION_SOUND = "notification_sound";
    private static final String KEY_NOTIFICATION_VIBRATE = "notification_vibrate";
    private static final String KEY_NOTIFICATION_LED = "notification_led";
    private static final String KEY_QUIET_HOURS_ENABLED = "quiet_hours_enabled";
    private static final String KEY_QUIET_HOURS_START = "quiet_hours_start";
    private static final String KEY_QUIET_HOURS_END = "quiet_hours_end";

    // Theme mode constants
    public static final int THEME_MODE_SYSTEM = 0;
    public static final int THEME_MODE_LIGHT = 1;
    public static final int THEME_MODE_DARK = 2;
    public static final int THEME_MODE_DYNAMIC = 3;

    // Accent color constants
    public static final int ACCENT_CYAN = 0;
    public static final int ACCENT_PURPLE = 1;
    public static final int ACCENT_GREEN = 2;
    public static final int ACCENT_GOLD = 3;
    public static final int ACCENT_DYNAMIC = 4;

    private final SharedPreferences prefs;
    private final Gson gson;

    public PreferencesManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // ========== Casino Data ==========

    public void saveCasinos(List<Casino> casinos) {
        String json = gson.toJson(casinos);
        prefs.edit().putString(KEY_CASINOS, json).apply();
    }

    public List<Casino> loadCasinos() {
        String json = prefs.getString(KEY_CASINOS, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<Casino>>() {
        }.getType();
        return gson.fromJson(json, type);
    }

    public void saveDeletedIds(Set<String> ids) {
        prefs.edit().putStringSet(KEY_DELETED_IDS, ids).apply();
    }

    public Set<String> getDeletedIds() {
        return prefs.getStringSet(KEY_DELETED_IDS, new HashSet<>());
    }

    public void addDeletedId(String id) {
        Set<String> ids = new HashSet<>(getDeletedIds());
        ids.add(id);
        saveDeletedIds(ids);
    }

    public void setSortMode(String mode) {
        prefs.edit().putString(KEY_SORT_MODE, mode).apply();
    }

    public String getSortMode() {
        return prefs.getString(KEY_SORT_MODE, "longest");
    }

    public void setSpeedRunEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SPEED_RUN, enabled).apply();
    }

    public boolean isSpeedRunEnabled() {
        return prefs.getBoolean(KEY_SPEED_RUN, false);
    }

    // ========== Theme Settings ==========

    public void setThemeMode(int mode) {
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply();
    }

    public int getThemeMode() {
        return prefs.getInt(KEY_THEME_MODE, THEME_MODE_DARK);
    }

    public void setAccentColor(int color) {
        prefs.edit().putInt(KEY_ACCENT_COLOR, color).apply();
    }

    public int getAccentColor() {
        return prefs.getInt(KEY_ACCENT_COLOR, ACCENT_CYAN);
    }

    // ========== Notification Settings ==========

    public void setNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply();
    }

    public boolean isNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public void setNotificationSound(String uri) {
        prefs.edit().putString(KEY_NOTIFICATION_SOUND, uri).apply();
    }

    public String getNotificationSound() {
        return prefs.getString(KEY_NOTIFICATION_SOUND, null);
    }

    public void setNotificationVibrate(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATION_VIBRATE, enabled).apply();
    }

    public boolean isNotificationVibrate() {
        return prefs.getBoolean(KEY_NOTIFICATION_VIBRATE, true);
    }

    public void setNotificationLed(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATION_LED, enabled).apply();
    }

    public boolean isNotificationLed() {
        return prefs.getBoolean(KEY_NOTIFICATION_LED, true);
    }

    public void setQuietHoursEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_QUIET_HOURS_ENABLED, enabled).apply();
    }

    public boolean isQuietHoursEnabled() {
        return prefs.getBoolean(KEY_QUIET_HOURS_ENABLED, false);
    }

    public void setQuietHoursStart(int minutesFromMidnight) {
        prefs.edit().putInt(KEY_QUIET_HOURS_START, minutesFromMidnight).apply();
    }

    public int getQuietHoursStart() {
        return prefs.getInt(KEY_QUIET_HOURS_START, 1380); // Default 23:00
    }

    public void setQuietHoursEnd(int minutesFromMidnight) {
        prefs.edit().putInt(KEY_QUIET_HOURS_END, minutesFromMidnight).apply();
    }

    public int getQuietHoursEnd() {
        return prefs.getInt(KEY_QUIET_HOURS_END, 420); // Default 07:00
    }

    public boolean isInQuietHours() {
        if (!isQuietHoursEnabled()) {
            return false;
        }

        java.util.Calendar now = java.util.Calendar.getInstance();
        int currentMinutes = now.get(java.util.Calendar.HOUR_OF_DAY) * 60 + now.get(java.util.Calendar.MINUTE);
        int start = getQuietHoursStart();
        int end = getQuietHoursEnd();

        if (start < end) {
            // Same day range (e.g., 09:00 to 17:00)
            return currentMinutes >= start && currentMinutes < end;
        } else {
            // Overnight range (e.g., 23:00 to 07:00)
            return currentMinutes >= start || currentMinutes < end;
        }
    }

    // ========== Import/Export ==========

    public String exportData() {
        List<Casino> casinos = loadCasinos();
        return gson.toJson(casinos);
    }

    public boolean importData(String json) {
        try {
            Type type = new TypeToken<List<Casino>>() {
            }.getType();
            List<Casino> casinos = gson.fromJson(json, type);
            if (casinos != null) {
                saveCasinos(casinos);
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
