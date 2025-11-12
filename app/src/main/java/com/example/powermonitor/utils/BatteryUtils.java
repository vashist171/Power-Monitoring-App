package com.example.powermonitor.utils;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

public class BatteryUtils {

    // ✅ Battery Percentage
    public static float getBatteryPercentage(Context context) {
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent i = context.registerReceiver(null, filter);
        if (i == null) return -1;

        int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, -1);

        return (level * 100f) / scale;
    }

    // ✅ Is Charging?
    public static boolean isCharging(Context context) {
        Intent i = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return false;

        int status = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1);

        return status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL;
    }

    // ✅ Battery Temperature (°C)
    public static float getBatteryTemperature(Context context) {
        Intent i = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return 0;

        int temp = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);

        return temp / 10f; // Android gives tenths of °C
    }

    // ✅ Battery Health (Readable text)
    public static String getBatteryHealth(Context context) {
        Intent i = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return "Unknown";

        int health = i.getIntExtra(BatteryManager.EXTRA_HEALTH, 0);

        switch (health) {
            case BatteryManager.BATTERY_HEALTH_GOOD: return "Good";
            case BatteryManager.BATTERY_HEALTH_OVERHEAT: return "Overheat";
            case BatteryManager.BATTERY_HEALTH_DEAD: return "Dead";
            case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE: return "Over Voltage";
            case BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE: return "Failure";
            default: return "Unknown";
        }
    }

    // ✅ Battery Voltage
    public static int getBatteryVoltage(Context context) {
        Intent i = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return 0;

        return i.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0);
    }

    // ✅ Battery Current Drain (mA) — requires API 21+
    public static int getBatteryCurrent(Context context) {
        BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        if (bm == null) return 0;

        // positive = charging / negative = discharging
        return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) / 1000;
    }

    // ✅ Battery capacity estimate (in mAh)
    public static double getBatteryCapacity(Context context) {
        Intent i = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return 0;

        BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        long chargeCounter = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER);
        long capacity = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);

        if (capacity > 0) {
            return (capacity / 100.0) * chargeCounter;
        }

        return 0;
    }
}
