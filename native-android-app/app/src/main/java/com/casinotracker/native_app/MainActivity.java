package com.casinotracker.native_app;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.splashscreen.SplashScreen;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.casinotracker.native_app.adapter.CasinoAdapter;
import com.casinotracker.native_app.model.Casino;
import com.casinotracker.native_app.model.Timer;
import com.casinotracker.native_app.notification.NotificationHelper;
import com.casinotracker.native_app.repository.CasinoRepository;
import com.casinotracker.native_app.util.PreferencesManager;
import com.casinotracker.native_app.util.TimerUtils;
import com.casinotracker.native_app.util.ChartUtils;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements CasinoAdapter.OnCasinoActionListener {

    public static final String EXTRA_CASINO_ID = "casino_id";
    public static final int REQUEST_EDIT_CASINO = 1001;

    private CasinoRepository repository;
    private PreferencesManager prefs;
    private NotificationHelper notificationHelper;
    private CasinoAdapter adapter;

    private TextView statCollectedValue;
    private TextView statReadyValue;
    private TextView statTotalValue;
    private Button btnSpeedRun;
    private ChipGroup sortChipGroup;

    // Chart components
    private BarChart earningsChart;
    private TextView chartTitle;
    private TextView chartTotal;
    private TextView chartPeak;
    private LinearLayout chartHeader;
    private LinearLayout chartContent;
    private TextView chartToggle;
    private boolean chartExpanded = true;

    private String currentSortMode = "longest-wait";
    private boolean speedRunEnabled = false;

    // Theme tracking to detect changes
    private int currentThemeMode;
    private int currentAccentColor;

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (!isGranted) {
                    Toast.makeText(this, "Notifications disabled", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply theme before super.onCreate()
        applyThemeFromPreferences();

        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeComponents();
        setupViews();
        loadData();
        requestNotificationPermission();
        handleDeepLink(getIntent());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Check if theme or accent color changed while we were away (e.g. in Settings)
        if (prefs != null) {
            int newThemeMode = prefs.getThemeMode();
            int newAccentColor = prefs.getAccentColor();

            if (newThemeMode != currentThemeMode || newAccentColor != currentAccentColor) {
                recreate(); // Restart activity to apply new theme
                return;
            }
        }

        // Refresh data in case changes were made
        if (adapter != null) {
            loadData();
            // Also notify adapter to refresh its accent colors if needed
            adapter.notifyDataSetChanged();
            adapter.startAutoRefresh();
        }
    }

    private void applyThemeFromPreferences() {
        PreferencesManager tempPrefs = new PreferencesManager(this);
        int themeMode = tempPrefs.getThemeMode();
        int accentColor = tempPrefs.getAccentColor();

        // Store current values to check against in onResume
        this.currentThemeMode = themeMode;
        this.currentAccentColor = accentColor;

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
            return; // Dynamic colors override manual accents
        }

        // 3. Resolve and Apply Manual Theme
        boolean isDark = false;
        if (themeMode == PreferencesManager.THEME_MODE_DARK) {
            isDark = true;
        } else if (themeMode == PreferencesManager.THEME_MODE_LIGHT) {
            isDark = false;
        } else {
            // Check system night mode
            int currentNightMode = getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            isDark = currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        }

        int themeId = getThemeId(isDark, accentColor);
        setTheme(themeId);
    }

    private int getThemeId(boolean isDark, int accentColor) {
        if (isDark) {
            switch (accentColor) {
                case PreferencesManager.ACCENT_PURPLE:
                    return R.style.Theme_CasinoTracker_Dark_Purple;
                case PreferencesManager.ACCENT_GREEN:
                    return R.style.Theme_CasinoTracker_Dark_Green;
                case PreferencesManager.ACCENT_GOLD:
                    return R.style.Theme_CasinoTracker_Dark_Gold;
                case PreferencesManager.ACCENT_CYAN:
                default:
                    return R.style.Theme_CasinoTracker_Dark_Cyan;
            }
        } else {
            switch (accentColor) {
                case PreferencesManager.ACCENT_PURPLE:
                    return R.style.Theme_CasinoTracker_Light_Purple;
                case PreferencesManager.ACCENT_GREEN:
                    return R.style.Theme_CasinoTracker_Light_Green;
                case PreferencesManager.ACCENT_GOLD:
                    return R.style.Theme_CasinoTracker_Light_Gold;
                case PreferencesManager.ACCENT_CYAN:
                default:
                    return R.style.Theme_CasinoTracker_Light_Cyan;
            }
        }
    }

    private void initializeComponents() {
        repository = new CasinoRepository(this);
        prefs = new PreferencesManager(this);
        notificationHelper = new NotificationHelper(this);

        currentSortMode = prefs.getSortMode();
        speedRunEnabled = prefs.isSpeedRunEnabled();

        repository.setOnDataChangedListener(casinos -> {
            runOnUiThread(() -> {
                updateList();
                updateDashboard();
                updateChart();
            });
        });
    }

    private void setupViews() {
        // Dashboard stats
        statCollectedValue = findViewById(R.id.stat_collected_value);
        statReadyValue = findViewById(R.id.stat_ready_value);
        statTotalValue = findViewById(R.id.stat_total_value);

        // Chart setup
        setupChart();

        // Quick actions
        Button btnTurboLoop = findViewById(R.id.btn_turbo_loop);
        btnTurboLoop.setOnClickListener(v -> launchTurboLoop());

        btnSpeedRun = findViewById(R.id.btn_speed_run);
        btnSpeedRun.setText(speedRunEnabled ? R.string.speed_run_on : R.string.speed_run_off);
        btnSpeedRun.setOnClickListener(v -> toggleSpeedRun());

        // Sort controls
        sortChipGroup = findViewById(R.id.sort_chip_group);
        setupSortChips();

        // Info button
        ImageButton btnInfo = findViewById(R.id.btn_info);
        btnInfo.setOnClickListener(v -> showInfoDialog());

        // Settings button
        ImageButton btnSettings = findViewById(R.id.btn_settings);
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });

        // RecyclerView
        RecyclerView recyclerView = findViewById(R.id.casino_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CasinoAdapter(this, this);
        recyclerView.setAdapter(adapter);

        // FAB
        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v -> openAddForm());
    }

    private void setupSortChips() {
        Chip chipLongestWait = findViewById(R.id.chip_longest_wait);
        Chip chipAlphabetical = findViewById(R.id.chip_alphabetical);
        Chip chipTier = findViewById(R.id.chip_tier);

        // Set initial selection
        switch (currentSortMode) {
            case "alphabetical":
                chipAlphabetical.setChecked(true);
                break;
            case "tier":
                chipTier.setChecked(true);
                break;
            default:
                chipLongestWait.setChecked(true);
                break;
        }

        sortChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty())
                return;

            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chip_longest_wait) {
                currentSortMode = "longest-wait";
            } else if (checkedId == R.id.chip_alphabetical) {
                currentSortMode = "alphabetical";
            } else if (checkedId == R.id.chip_tier) {
                currentSortMode = "tier";
            }

            prefs.setSortMode(currentSortMode);
            updateList();
        });
    }

    private void loadData() {
        repository.loadCasinos();
    }

    private void updateList() {
        List<Casino> sorted = repository.getSortedCasinos(currentSortMode, speedRunEnabled);
        adapter.updateData(sorted);
    }

    private void updateDashboard() {
        List<Casino> allCasinos = repository.getCasinos();

        int totalCount = allCasinos.size();
        int readyCount = 0;
        double collectedToday = 0.0;

        long todayStart = getTodayStartTimestamp();

        for (Casino casino : allCasinos) {
            // Check if any timer is ready
            boolean anyReady = false;
            for (Timer timer : casino.getTimers()) {
                if (TimerUtils.isReady(timer.getLastCollected(), timer.getFrequency())) {
                    anyReady = true;
                }

                // Check if collected today
                Long lastCollected = timer.getLastCollected();
                if (lastCollected != null && lastCollected >= todayStart) {
                    String bonus = casino.getBonus();
                    if (bonus != null) {
                        try {
                            String cleanBonus = bonus.replace("$", "").replace(",", "").trim();
                            collectedToday += Double.parseDouble(cleanBonus);
                        } catch (NumberFormatException e) {
                            // Ignore parsing errors
                        }
                    }
                }
            }
            if (anyReady)
                readyCount++;
        }

        DecimalFormat df = new DecimalFormat("$#,##0.00");
        statCollectedValue.setText(df.format(collectedToday));
        statReadyValue.setText(String.valueOf(readyCount));
        statTotalValue.setText(String.valueOf(totalCount));
    }

    private long getTodayStartTimestamp() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private void toggleSpeedRun() {
        speedRunEnabled = !speedRunEnabled;
        prefs.setSpeedRunEnabled(speedRunEnabled);
        btnSpeedRun.setText(speedRunEnabled ? R.string.speed_run_on : R.string.speed_run_off);
        updateList();
    }

    private void launchTurboLoop() {
        List<Casino> sorted = repository.getSortedCasinos("longest-wait", false);

        int count = Math.min(5, sorted.size());
        if (count == 0) {
            Toast.makeText(this, "No casinos to launch", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder names = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0)
                names.append("\n");
            names.append(sorted.get(i).getName());
        }

        new AlertDialog.Builder(this)
                .setTitle("🚀 Turbo Loop")
                .setMessage("Launch these " + count + " casinos?\n\n" + names)
                .setPositiveButton("Launch", (dialog, which) -> {
                    for (int i = 0; i < count; i++) {
                        String url = sorted.get(i).getUrl();
                        if (url != null && !url.isEmpty()) {
                            if (!url.startsWith("http")) {
                                url = "https://" + url;
                            }
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                            startActivity(intent);
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openAddForm() {
        Intent intent = new Intent(this, CasinoFormActivity.class);
        startActivityForResult(intent, REQUEST_EDIT_CASINO);
    }

    private void openEditForm(Casino casino) {
        Intent intent = new Intent(this, CasinoFormActivity.class);
        intent.putExtra(EXTRA_CASINO_ID, casino.getId());
        startActivityForResult(intent, REQUEST_EDIT_CASINO);
    }

    private void showInfoDialog() {
        new AlertDialog.Builder(this)
                .setTitle("App Features")
                .setMessage(getString(R.string.info_features))
                .setPositiveButton("Close", null)
                .show();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void handleDeepLink(Intent intent) {
        if (intent == null)
            return;

        // Note: We intentionally do NOT open the edit form when coming from a
        // notification.
        // The notification already brings the user to the main activity where they can
        // see
        // the casino in the list. Opening the edit form was confusing UX.
        // Just consume the intent and let the user see the home screen.
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleDeepLink(intent);
    }

    @Override
    protected void onPause() {
        super.onPause();
        adapter.stopAutoRefresh();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EDIT_CASINO && resultCode == RESULT_OK) {
            // Reload data after edit
            loadData();
        }
    }

    // CasinoAdapter.OnCasinoActionListener implementation

    @Override
    public void onCollect(String casinoId, String timerId, Long customTimestamp) {
        repository.collect(casinoId, timerId, customTimestamp);

        // Schedule notification for next ready time
        Casino casino = repository.findCasino(casinoId);
        if (casino != null) {
            for (Timer timer : casino.getTimers()) {
                if (timer.getId().equals(timerId)) {
                    notificationHelper.scheduleNotification(casino, timer);
                    break;
                }
            }
        }

        Toast.makeText(this, "Collected!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onReset(String casinoId, String timerId) {
        repository.reset(casinoId, timerId);
        notificationHelper.cancelNotification(casinoId, timerId);
        Toast.makeText(this, "Timer reset", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onEdit(Casino casino) {
        openEditForm(casino);
    }

    @Override
    public void onDelete(String casinoId) {
        // Cancel all notifications for this casino
        Casino casino = repository.findCasino(casinoId);
        if (casino != null) {
            for (Timer timer : casino.getTimers()) {
                notificationHelper.cancelNotification(casinoId, timer.getId());
            }
        }

        repository.deleteCasino(casinoId);
        Toast.makeText(this, "Casino deleted", Toast.LENGTH_SHORT).show();
    }

    // ==================== Chart Methods ====================

    private void setupChart() {
        earningsChart = findViewById(R.id.earnings_chart);
        chartTitle = findViewById(R.id.chart_title);
        chartTotal = findViewById(R.id.chart_total);
        chartPeak = findViewById(R.id.chart_peak);
        chartHeader = findViewById(R.id.chart_header);
        chartContent = findViewById(R.id.chart_content);
        chartToggle = findViewById(R.id.chart_toggle);

        // Setup collapse/expand toggle
        chartHeader.setOnClickListener(v -> toggleChart());

        // Configure chart appearance
        earningsChart.setDrawBarShadow(false);
        earningsChart.setDrawValueAboveBar(false);
        earningsChart.getDescription().setEnabled(false);
        earningsChart.setMaxVisibleValueCount(31);
        earningsChart.setPinchZoom(false);
        earningsChart.setDrawGridBackground(false);
        earningsChart.setTouchEnabled(true);
        earningsChart.setDragEnabled(true);
        earningsChart.setScaleEnabled(false);
        earningsChart.getLegend().setEnabled(false);

        // X-Axis
        XAxis xAxis = earningsChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(getResources().getColor(R.color.text_secondary, getTheme()));
        xAxis.setGranularity(3f); // Show every 3rd day
        xAxis.setTextSize(10f);

        // Left Y-Axis
        earningsChart.getAxisLeft().setEnabled(false);
        earningsChart.getAxisRight().setEnabled(false);

        // Update title with month name
        chartTitle.setText("📊 Monthly Harvest (" + ChartUtils.getCurrentMonthName() + ")");
    }

    private void toggleChart() {
        chartExpanded = !chartExpanded;
        if (chartExpanded) {
            chartContent.setVisibility(View.VISIBLE);
            chartToggle.setText("▼");
        } else {
            chartContent.setVisibility(View.GONE);
            chartToggle.setText("▶");
        }
    }

    private void updateChart() {
        if (earningsChart == null)
            return;

        List<Casino> casinos = repository.getCasinos();
        float[] dailyTotals = ChartUtils.calculateDailyTotals(casinos);
        int todayDay = ChartUtils.getTodayDay();

        // Create bar entries
        ArrayList<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < dailyTotals.length; i++) {
            entries.add(new BarEntry(i + 1, dailyTotals[i]));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Earnings");

        // Set colors - gold for today, gray for other days
        int[] colors = new int[dailyTotals.length];
        int goldColor = getResources().getColor(R.color.accent_gold, getTheme());
        int grayColor = getResources().getColor(R.color.text_muted, getTheme());
        for (int i = 0; i < colors.length; i++) {
            colors[i] = (i + 1 == todayDay) ? goldColor : grayColor;
        }
        dataSet.setColors(colors);
        dataSet.setDrawValues(false);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.7f);
        earningsChart.setData(barData);
        earningsChart.invalidate();

        // Update totals
        float total = ChartUtils.calculateMonthlyTotal(dailyTotals);
        float peak = ChartUtils.calculatePeakDay(dailyTotals);
        DecimalFormat df = new DecimalFormat("$#,##0.00");
        chartTotal.setText("Total: " + df.format(total));
        chartPeak.setText("Peak: " + df.format(peak));
    }
}
