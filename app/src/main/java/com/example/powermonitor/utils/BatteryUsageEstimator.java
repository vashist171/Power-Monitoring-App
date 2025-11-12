package com.example.powermonitor.utils;

import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.os.BatteryManager;
import java.util.*;

public class BatteryUsageEstimator {

    public static class AppBatteryUsage {
        public String appName;
        public double batteryPercent;

        public AppBatteryUsage(String name, double percent) {
            this.appName = name;
            this.batteryPercent = percent;
        }
    }

    public static List<AppBatteryUsage> getPerAppBatteryUsage(Context context) {
        BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        double currentNow = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) / 1000.0; // mA
        if (currentNow < 0) currentNow = -currentNow;

        // Get usage stats for the past hour
        UsageStatsManager usm = (UsageStatsManager) context.getSystemService(Context.USAGE_STATS_SERVICE);
        long end = System.currentTimeMillis();
        long start = end - 1000L * 60 * 60; // 1 hour
        List<UsageStats> stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_BEST, start, end);

        long totalFg = 0;
        Map<String, Long> appTimes = new HashMap<>();
        for (UsageStats s : stats) {
            if (s.getTotalTimeInForeground() > 0) {
                totalFg += s.getTotalTimeInForeground();
                appTimes.put(s.getPackageName(), s.getTotalTimeInForeground());
            }
        }

        // Avoid divide by zero
        if (totalFg == 0) totalFg = 1;

        double totalBatteryPercent = (currentNow / 3000.0) * 100;
        // assumes ~3000 mAh battery — scale for your phone if known

        List<AppBatteryUsage> result = new ArrayList<>();
        for (Map.Entry<String, Long> e : appTimes.entrySet()) {
            double percent = (e.getValue() / (double) totalFg) * totalBatteryPercent;
            result.add(new AppBatteryUsage(e.getKey(), percent));
        }

        // Sort descending
        result.sort((a, b) -> Double.compare(b.batteryPercent, a.batteryPercent));
        return result;
    }
}
