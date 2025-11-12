package com.example.powermonitor.utils;

import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;

import java.util.ArrayList;
import java.util.List;

public class AppUsageUtils {

    public static class AppUsageInfo {
        public String appName;
        public long foregroundTime; // ms

        public AppUsageInfo(String name, long time) {
            appName = name;
            foregroundTime = time;
        }
    }

    public static List<AppUsageInfo> getTopUsedApps(Context context) {
        UsageStatsManager usm =
                (UsageStatsManager) context.getSystemService(Context.USAGE_STATS_SERVICE);

        long end = System.currentTimeMillis();
        long start = end - (1000L * 60 * 60 * 5); // last 5 hours

        List<UsageStats> stats = usm.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY, start, end);

        ArrayList<AppUsageInfo> result = new ArrayList<>();

        PackageManager pm = context.getPackageManager();

        for (UsageStats s : stats) {
            long fg = s.getTotalTimeInForeground();
            if (fg > 0) {
                try {
                    ApplicationInfo ai = pm.getApplicationInfo(s.getPackageName(), 0);
                    String label = pm.getApplicationLabel(ai).toString();
                    result.add(new AppUsageInfo(label, fg));
                } catch (Exception ignored) {}
            }
        }

        return result;
    }
}
