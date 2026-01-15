package com.casinotracker.native_app.util;

import com.casinotracker.native_app.model.Casino;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Utility class for chart data calculations.
 */
public class ChartUtils {

    /**
     * Calculate daily totals for the current month from casino collection history.
     * 
     * @param casinos List of casinos with history data
     * @return Array of daily totals indexed by day (0 = day 1, 1 = day 2, etc.)
     */
    public static float[] calculateDailyTotals(List<Casino> casinos) {
        Calendar cal = Calendar.getInstance();
        int currentMonth = cal.get(Calendar.MONTH);
        int currentYear = cal.get(Calendar.YEAR);
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        float[] dailyTotals = new float[daysInMonth];

        for (Casino casino : casinos) {
            if (casino.isHidden())
                continue;

            float bonusValue = parseBonus(casino.getBonus());

            for (Long timestamp : casino.getHistory()) {
                if (timestamp == null)
                    continue;

                Calendar eventCal = Calendar.getInstance();
                eventCal.setTimeInMillis(timestamp);

                if (eventCal.get(Calendar.MONTH) == currentMonth &&
                        eventCal.get(Calendar.YEAR) == currentYear) {
                    int day = eventCal.get(Calendar.DAY_OF_MONTH);
                    dailyTotals[day - 1] += bonusValue;
                }
            }
        }

        return dailyTotals;
    }

    /**
     * Calculate total collected this month.
     */
    public static float calculateMonthlyTotal(float[] dailyTotals) {
        float total = 0;
        for (float val : dailyTotals) {
            total += val;
        }
        return total;
    }

    /**
     * Find peak day value.
     */
    public static float calculatePeakDay(float[] dailyTotals) {
        float peak = 0;
        for (float val : dailyTotals) {
            if (val > peak)
                peak = val;
        }
        return peak;
    }

    /**
     * Parse bonus string to float value.
     */
    public static float parseBonus(String bonus) {
        if (bonus == null || bonus.isEmpty())
            return 0f;
        try {
            String clean = bonus.replace("$", "").replace(",", "").trim();
            return Float.parseFloat(clean);
        } catch (NumberFormatException e) {
            return 0f;
        }
    }

    /**
     * Get current month name.
     */
    public static String getCurrentMonthName() {
        Calendar cal = Calendar.getInstance();
        return new java.text.SimpleDateFormat("MMMM", java.util.Locale.getDefault())
                .format(cal.getTime());
    }

    /**
     * Get today's day of month (1-31).
     */
    public static int getTodayDay() {
        return Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
    }
}
