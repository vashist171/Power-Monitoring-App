package com.example.powermonitor;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;
import android.content.Intent;
import android.app.AppOpsManager;
import android.content.Context;
import android.provider.Settings;
import android.widget.Toast;

import com.example.powermonitor.services.BatteryMonitorService;
import com.example.powermonitor.utils.BatteryUtils;

public class MainActivity extends AppCompatActivity {

    private TextView batteryText, statusText;
    private Button startBtn, stopBtn, historyBtn;
    private Handler handler = new Handler();

    private final Runnable updateUI = new Runnable() {
        @Override
        public void run() {
            updateBatteryStatus();
            handler.postDelayed(this, 10_000); // update UI every 10 seconds
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ✅ Check and request "Usage Access" permission
        checkUsagePermission();

        // ✅ Initialize UI components
        batteryText = findViewById(R.id.batteryText);
        statusText = findViewById(R.id.statusText);
        startBtn = findViewById(R.id.startBtn);
        stopBtn = findViewById(R.id.stopBtn);
        historyBtn = findViewById(R.id.historyBtn);

        // ✅ Start/Stop Monitoring Buttons
        startBtn.setOnClickListener(v ->
                startService(new Intent(this, BatteryMonitorService.class)));

        stopBtn.setOnClickListener(v ->
                stopService(new Intent(this, BatteryMonitorService.class)));

        // ✅ Navigate to History Screen
        historyBtn.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        handler.post(updateUI); // start updating UI periodically
    }

    private void updateBatteryStatus() {
        float level = BatteryUtils.getBatteryPercentage(this);
        boolean charging = BatteryUtils.isCharging(this);

        batteryText.setText("Battery Level: " + level + "%");
        statusText.setText("Charging: " + (charging ? "Yes" : "No"));
    }

    private void checkUsagePermission() {
        AppOpsManager appOps = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
        int mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(), getPackageName());

        if (mode != AppOpsManager.MODE_ALLOWED) {
            Toast.makeText(this, "Please enable Usage Access for PowerMonitor", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(updateUI);
        super.onDestroy();
    }
}
