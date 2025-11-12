package com.example.powermonitor.services;

import android.app.Service;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import com.example.powermonitor.database.DatabaseHelper;

public class BatteryMonitorService extends Service {

    private static final String TAG = "BatteryMonitorService";
    private Handler handler;
    private Runnable runnable;
    private DatabaseHelper dbHelper;

    @Override
    public void onCreate() {
        super.onCreate();
        dbHelper = new DatabaseHelper(this);
        handler = new Handler();

        runnable = new Runnable() {
            @Override
            public void run() {
                logBatteryData();
                handler.postDelayed(this, 60_000); // log every 1 minute
            }
        };

        handler.post(runnable);
    }

    private void logBatteryData() {
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent batteryStatus = registerReceiver(null, filter);
        int level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        int status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1);

        float batteryPct = level * 100 / (float) scale;
        boolean isCharging = (status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL);

        dbHelper.insertLog((int) batteryPct, isCharging ? 1 : 0);
        Log.d(TAG, "Logged: " + batteryPct + "% | Charging: " + isCharging);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(runnable);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
