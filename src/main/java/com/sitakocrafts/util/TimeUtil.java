package com.sitakocrafts.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TimeUtil {
    private static final Pattern DURATION_PATTERN = Pattern.compile("(\\d+)\\s*([dhms])", 2);

    private TimeUtil() {
    }

    public static long parseDurationMs(String input) {
        if (input == null || input.trim().isEmpty()) {
            return -1L;
        }
        String cleaned = input.trim().toLowerCase();
        if (cleaned.matches("^\\d+$")) {
            try {
                long seconds = Long.parseLong(cleaned);
                return seconds * 1000L;
            }
            catch (NumberFormatException e) {
                return -1L;
            }
        }
        Matcher matcher = DURATION_PATTERN.matcher(cleaned);
        long totalMs = 0L;
        boolean matchedAny = false;
        while (matcher.find()) {
            matchedAny = true;
            try {
                String unit;
                long value = Long.parseLong(matcher.group(1));
                switch (unit = matcher.group(2).toLowerCase()) {
                    case "d": {
                        totalMs += value * 86400000L;
                        break;
                    }
                    case "h": {
                        totalMs += value * 3600000L;
                        break;
                    }
                    case "m": {
                        totalMs += value * 60000L;
                        break;
                    }
                    case "s": {
                        totalMs += value * 1000L;
                    }
                }
            }
            catch (NumberFormatException e) {
                return -1L;
            }
        }
        return matchedAny ? totalMs : -1L;
    }

    public static String formatShort(long millis) {
        if (millis <= 0L) {
            return "Instant";
        }
        long seconds = millis / 1000L;
        long days = seconds / 86400L;
        long hours = (seconds %= 86400L) / 3600L;
        long minutes = (seconds %= 3600L) / 60L;
        seconds %= 60L;
        StringBuilder sb = new StringBuilder();
        if (days > 0L) {
            sb.append(days).append("d ");
        }
        if (hours > 0L) {
            sb.append(hours).append("h ");
        }
        if (minutes > 0L) {
            sb.append(minutes).append("m ");
        }
        if (seconds > 0L || sb.isEmpty()) {
            sb.append(seconds).append("s");
        }
        return sb.toString().trim();
    }

    public static String formatCountdown(long millis) {
        if (millis <= 0L) {
            return "00h 00m 00s";
        }
        long totalSeconds = (millis + 999L) / 1000L;
        long hours = totalSeconds / 3600L;
        long minutes = totalSeconds % 3600L / 60L;
        long seconds = totalSeconds % 60L;
        if (hours > 0L) {
            return String.format("%02dh %02dm %02ds", hours, minutes, seconds);
        }
        return String.format("%02dm %02ds", minutes, seconds);
    }

    public static String getProgressBar(long elapsed, long total, int totalBars) {
        if (total <= 0L) {
            return "<dark_gray>[</dark_gray><gradient:#55FF55:#00FFAA>" + "\u25a0".repeat(totalBars) + "</gradient><dark_gray>]</dark_gray> <yellow>100%</yellow>";
        }
        double percent = Math.min(1.0, Math.max(0.0, (double)elapsed / (double)total));
        int completedBars = (int)Math.round(percent * (double)totalBars);
        int remainingBars = totalBars - completedBars;
        int percentInt = (int)Math.round(percent * 100.0);
        StringBuilder bar = new StringBuilder();
        bar.append("<dark_gray>[</dark_gray>");
        if (completedBars > 0) {
            bar.append("<gradient:#55FF55:#00FFAA>").append("\u25a0".repeat(completedBars)).append("</gradient>");
        }
        if (remainingBars > 0) {
            bar.append("<dark_gray>").append("\u25a0".repeat(remainingBars)).append("</dark_gray>");
        }
        bar.append("<dark_gray>]</dark_gray> <yellow>").append(percentInt).append("%</yellow>");
        return bar.toString();
    }
}

