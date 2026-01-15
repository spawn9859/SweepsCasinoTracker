package com.casinotracker.native_app;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.casinotracker.native_app.util.PreferencesManager;

/**
 * Settings Activity for theme and notification customization.
 */
public class SettingsActivity extends AppCompatActivity {

    private PreferencesManager prefsManager;

    private RadioGroup themeModeGroup;
    private RadioGroup accentColorGroup;
    private SwitchMaterial switchNotifications;
    private SwitchMaterial switchVibrate;
    private SwitchMaterial switchLed;
    private SwitchMaterial switchQuietHours;
    private LinearLayout quietHoursContainer;
    private Button btnQuietStart;
    private Button btnQuietEnd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply theme before super.onCreate()
        applyThemeFromPreferences();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefsManager = new PreferencesManager(this);

        initViews();
        loadSettings();
        setupListeners();
    }

    private void initViews() {
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        themeModeGroup = findViewById(R.id.theme_mode_group);
        accentColorGroup = findViewById(R.id.accent_color_group);
        switchNotifications = findViewById(R.id.switch_notifications);
        switchVibrate = findViewById(R.id.switch_vibrate);
        switchLed = findViewById(R.id.switch_led);
        switchQuietHours = findViewById(R.id.switch_quiet_hours);
        quietHoursContainer = findViewById(R.id.quiet_hours_container);
        btnQuietStart = findViewById(R.id.btn_quiet_start);
        btnQuietEnd = findViewById(R.id.btn_quiet_end);

        Button btnExport = findViewById(R.id.btn_export);
        Button btnImport = findViewById(R.id.btn_import);
        Button btnRestart = findViewById(R.id.btn_restart);

        btnExport.setOnClickListener(v -> exportData());
        btnImport.setOnClickListener(v -> importData());
        btnRestart.setOnClickListener(v -> restartApp());
    }

    private void loadSettings() {
        // Theme mode
        int themeMode = prefsManager.getThemeMode();
        switch (themeMode) {
            case PreferencesManager.THEME_MODE_SYSTEM:
                ((RadioButton) findViewById(R.id.theme_system)).setChecked(true);
                break;
            case PreferencesManager.THEME_MODE_LIGHT:
                ((RadioButton) findViewById(R.id.theme_light)).setChecked(true);
                break;
            case PreferencesManager.THEME_MODE_DARK:
                ((RadioButton) findViewById(R.id.theme_dark)).setChecked(true);
                break;
            case PreferencesManager.THEME_MODE_DYNAMIC:
                ((RadioButton) findViewById(R.id.theme_dynamic)).setChecked(true);
                break;
        }

        // Accent color
        int accentColor = prefsManager.getAccentColor();
        switch (accentColor) {
            case PreferencesManager.ACCENT_CYAN:
                ((RadioButton) findViewById(R.id.accent_cyan)).setChecked(true);
                break;
            case PreferencesManager.ACCENT_PURPLE:
                ((RadioButton) findViewById(R.id.accent_purple)).setChecked(true);
                break;
            case PreferencesManager.ACCENT_GREEN:
                ((RadioButton) findViewById(R.id.accent_green)).setChecked(true);
                break;
            case PreferencesManager.ACCENT_GOLD:
                ((RadioButton) findViewById(R.id.accent_gold)).setChecked(true);
                break;
            case PreferencesManager.ACCENT_DYNAMIC:
                ((RadioButton) findViewById(R.id.accent_dynamic)).setChecked(true);
                break;
        }

        // Notifications
        switchNotifications.setChecked(prefsManager.isNotificationsEnabled());
        switchVibrate.setChecked(prefsManager.isNotificationVibrate());
        switchLed.setChecked(prefsManager.isNotificationLed());
        switchQuietHours.setChecked(prefsManager.isQuietHoursEnabled());

        quietHoursContainer.setVisibility(prefsManager.isQuietHoursEnabled() ? View.VISIBLE : View.GONE);

        // Quiet hours time
        btnQuietStart.setText(formatTime(prefsManager.getQuietHoursStart()));
        btnQuietEnd.setText(formatTime(prefsManager.getQuietHoursEnd()));
    }

    private void setupListeners() {
        themeModeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            int mode;
            if (checkedId == R.id.theme_system) {
                mode = PreferencesManager.THEME_MODE_SYSTEM;
            } else if (checkedId == R.id.theme_light) {
                mode = PreferencesManager.THEME_MODE_LIGHT;
            } else if (checkedId == R.id.theme_dark) {
                mode = PreferencesManager.THEME_MODE_DARK;
            } else {
                mode = PreferencesManager.THEME_MODE_DYNAMIC;
            }
            prefsManager.setThemeMode(mode);
            applyTheme(mode);
        });

        accentColorGroup.setOnCheckedChangeListener((group, checkedId) -> {
            int color;
            if (checkedId == R.id.accent_cyan) {
                color = PreferencesManager.ACCENT_CYAN;
            } else if (checkedId == R.id.accent_purple) {
                color = PreferencesManager.ACCENT_PURPLE;
            } else if (checkedId == R.id.accent_green) {
                color = PreferencesManager.ACCENT_GREEN;
            } else if (checkedId == R.id.accent_gold) {
                color = PreferencesManager.ACCENT_GOLD;
            } else {
                color = PreferencesManager.ACCENT_DYNAMIC;
            }
            prefsManager.setAccentColor(color);
            Toast.makeText(this, "Accent color will apply on restart", Toast.LENGTH_SHORT).show();
        });

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsManager.setNotificationsEnabled(isChecked);
        });

        switchVibrate.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsManager.setNotificationVibrate(isChecked);
        });

        switchLed.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsManager.setNotificationLed(isChecked);
        });

        switchQuietHours.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsManager.setQuietHoursEnabled(isChecked);
            quietHoursContainer.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        btnQuietStart.setOnClickListener(v -> showTimePicker(true));
        btnQuietEnd.setOnClickListener(v -> showTimePicker(false));
    }

    private void applyTheme(int mode) {
        switch (mode) {
            case PreferencesManager.THEME_MODE_SYSTEM:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
            case PreferencesManager.THEME_MODE_LIGHT:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case PreferencesManager.THEME_MODE_DARK:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case PreferencesManager.THEME_MODE_DYNAMIC:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                // Dynamic colors are applied at app startup
                break;
        }
    }

    private void showTimePicker(boolean isStart) {
        int currentMinutes = isStart ? prefsManager.getQuietHoursStart() : prefsManager.getQuietHoursEnd();
        int hour = currentMinutes / 60;
        int minute = currentMinutes % 60;

        new TimePickerDialog(this, (view, hourOfDay, minuteOfHour) -> {
            int totalMinutes = hourOfDay * 60 + minuteOfHour;
            if (isStart) {
                prefsManager.setQuietHoursStart(totalMinutes);
                btnQuietStart.setText(formatTime(totalMinutes));
            } else {
                prefsManager.setQuietHoursEnd(totalMinutes);
                btnQuietEnd.setText(formatTime(totalMinutes));
            }
        }, hour, minute, true).show();
    }

    private String formatTime(int minutesFromMidnight) {
        int hours = minutesFromMidnight / 60;
        int minutes = minutesFromMidnight % 60;
        return String.format("%02d:%02d", hours, minutes);
    }

    private void exportData() {
        String json = prefsManager.exportData();
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, json);
        sendIntent.setType("application/json");
        startActivity(Intent.createChooser(sendIntent, "Export Casino Data"));
    }

    private void importData() {
        Toast.makeText(this, "Import from clipboard or file - coming soon", Toast.LENGTH_SHORT).show();
    }

    private void restartApp() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        // Finish this activity and force process restart
        finishAffinity();
        // Optional: Force kill the app for a full restart
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    private void applyThemeFromPreferences() {
        PreferencesManager tempPrefs = new PreferencesManager(this);
        int themeMode = tempPrefs.getThemeMode();
        int accentColor = tempPrefs.getAccentColor();

        // 1. Set Night Mode
        switch (themeMode) {
            case PreferencesManager.THEME_MODE_SYSTEM:
            case PreferencesManager.THEME_MODE_DYNAMIC:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
            case PreferencesManager.THEME_MODE_LIGHT:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case PreferencesManager.THEME_MODE_DARK:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
        }

        // 2. Apply Dynamic Colors if selected
        if ((themeMode == PreferencesManager.THEME_MODE_DYNAMIC || accentColor == PreferencesManager.ACCENT_DYNAMIC)
                && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            com.google.android.material.color.DynamicColors.applyToActivityIfAvailable(this);
            return;
        }

        // 3. Apply Manual Theme
        boolean isDark = false;
        if (themeMode == PreferencesManager.THEME_MODE_DARK) {
            isDark = true;
        } else if (themeMode == PreferencesManager.THEME_MODE_LIGHT) {
            isDark = false;
        } else {
            int currentNightMode = getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            isDark = currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        }

        int themeId;
        if (isDark) {
            switch (accentColor) {
                case PreferencesManager.ACCENT_PURPLE:
                    themeId = R.style.Theme_CasinoTracker_Dark_Purple;
                    break;
                case PreferencesManager.ACCENT_GREEN:
                    themeId = R.style.Theme_CasinoTracker_Dark_Green;
                    break;
                case PreferencesManager.ACCENT_GOLD:
                    themeId = R.style.Theme_CasinoTracker_Dark_Gold;
                    break;
                case PreferencesManager.ACCENT_CYAN:
                default:
                    themeId = R.style.Theme_CasinoTracker_Dark_Cyan;
                    break;
            }
        } else {
            switch (accentColor) {
                case PreferencesManager.ACCENT_PURPLE:
                    themeId = R.style.Theme_CasinoTracker_Light_Purple;
                    break;
                case PreferencesManager.ACCENT_GREEN:
                    themeId = R.style.Theme_CasinoTracker_Light_Green;
                    break;
                case PreferencesManager.ACCENT_GOLD:
                    themeId = R.style.Theme_CasinoTracker_Light_Gold;
                    break;
                case PreferencesManager.ACCENT_CYAN:
                default:
                    themeId = R.style.Theme_CasinoTracker_Light_Cyan;
                    break;
            }
        }
        setTheme(themeId);
    }
}
