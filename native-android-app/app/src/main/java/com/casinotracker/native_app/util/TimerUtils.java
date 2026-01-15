package com.casinotracker.native_app.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for timer calculations and formatting.
 */
public class TimerUtils {

    /**
     * Parse frequency string to hours.
     * Handles formats like "24hr", "6hr", "1hr", "Day", "10min", "30sec"
     */
    public static double parseFrequency(String freq) {
        if (freq == null || freq.isEmpty()) {
            return 24.0;
        }

        String lower = freq.toLowerCase().trim();

        // Handle common formats
        if (lower.contains("day") || lower.contains("24hr")) {
            return 24.0;
        }
        if (lower.contains("6hr")) {
            return 6.0;
        }
        if (lower.contains("1hr") || lower.equals("hour")) {
            return 1.0;
        }

        // Handle minutes format
        if (lower.contains("min")) {
            Pattern pattern = Pattern.compile("(\\d+)");
            Matcher matcher = pattern.matcher(lower);
            if (matcher.find()) {
                int minutes = Integer.parseInt(matcher.group(1));
                return minutes / 60.0;
            }
        }

        // Handle seconds format
        if (lower.contains("sec")) {
            Pattern pattern = Pattern.compile("(\\d+)");
            Matcher matcher = pattern.matcher(lower);
            if (matcher.find()) {
                int seconds = Integer.parseInt(matcher.group(1));
                return seconds / 3600.0;
            }
        }

        // Try to extract a number
        Pattern pattern = Pattern.compile("(\\d+\\.?\\d*)");
        Matcher matcher = pattern.matcher(lower);
        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1));
        }

        return 24.0; // Default to 24 hours
    }

    /**
     * Calculate time remaining until bonus is ready.
     * 
     * @param lastCollected timestamp when bonus was last collected (null = never)
     * @param frequency     frequency string
     * @return milliseconds remaining (0 or negative means ready)
     */
    public static long getTimeRemaining(Long lastCollected, String frequency) {
        if (lastCollected == null) {
            return 0; // Never collected = ready now
        }

        double freqHours = parseFrequency(frequency);
        long freqMs = (long) (freqHours * 60 * 60 * 1000);
        long nextAvailable = lastCollected + freqMs;
        long now = System.currentTimeMillis();

        return nextAvailable - now;
    }

    /**
     * Check if a bonus is ready to collect.
     */
    public static boolean isReady(Long lastCollected, String frequency) {
        return getTimeRemaining(lastCollected, frequency) <= 0;
    }

    /**
     * Format remaining time as a human-readable string.
     * 
     * @param ms milliseconds remaining
     * @return formatted string like "4h 32m" or "Ready"
     */
    public static String formatTimeRemaining(long ms) {
        if (ms <= 0) {
            return "Ready";
        }

        long totalSeconds = ms / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;

        if (hours > 0) {
            return hours + "h " + minutes + "m";
        } else if (minutes > 0) {
            return minutes + "m";
        } else {
            return "<1m";
        }
    }

    /**
     * Calculate hours since last collection (for efficiency alerts).
     */
    public static double getHoursSinceCollection(Long lastCollected) {
        if (lastCollected == null) {
            return Double.MAX_VALUE; // Never collected
        }
        long now = System.currentTimeMillis();
        return (now - lastCollected) / (1000.0 * 60 * 60);
    }

    /**
     * Check if bonus is overdue (more than 4 hours past ready time).
     */
    public static boolean isOverdue(Long lastCollected, String frequency) {
        if (lastCollected == null) {
            return true; // Never collected = overdue
        }

        double freqHours = parseFrequency(frequency);
        double hoursSince = getHoursSinceCollection(lastCollected);

        // Overdue if more than 4 hours past the frequency
        return hoursSince > (freqHours + 4);
    }
}
