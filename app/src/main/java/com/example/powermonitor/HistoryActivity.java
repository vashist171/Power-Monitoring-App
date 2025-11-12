package com.example.powermonitor;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.ArrayAdapter;
import android.database.Cursor;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.components.Description;
import com.example.powermonitor.database.DatabaseHelper;
import com.example.powermonitor.utils.BatteryUsageEstimator;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private LineChart chart;
    private DatabaseHelper dbHelper;
    private ListView usageList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        chart = findViewById(R.id.chart);
        usageList = findViewById(R.id.usageList);
        dbHelper = new DatabaseHelper(this);

        loadChartData();
        loadAppBatteryUsage();
    }

    // ✅ 1. Show battery history graph (from local logs)
    private void loadChartData() {
        ArrayList<Entry> entries = new ArrayList<>();
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT id, level FROM " + DatabaseHelper.TABLE_NAME + " ORDER BY id ASC", null);

        int i = 0;
        while (cursor.moveToNext()) {
            float level = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEVEL));
            entries.add(new Entry(i++, level));
        }
        cursor.close();

        LineDataSet dataSet = new LineDataSet(entries, "Battery Level (%)");
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(3f);
        dataSet.setDrawValues(false);

        LineData lineData = new LineData(dataSet);
        chart.setData(lineData);

        Description desc = new Description();
        desc.setText("Battery Level Over Time");
        chart.setDescription(desc);

        chart.invalidate(); // refresh
    }

    // ✅ 2. Show per-app battery % usage (real-time estimate)
    private void loadAppBatteryUsage() {
        List<BatteryUsageEstimator.AppBatteryUsage> usageListData =
                BatteryUsageEstimator.getPerAppBatteryUsage(this);

        ArrayList<String> displayList = new ArrayList<>();

        if (usageListData.isEmpty()) {
            displayList.add("⚠️ No data available.\nPlease grant 'Usage Access' permission.");
        } else {
            for (BatteryUsageEstimator.AppBatteryUsage app : usageListData) {
                displayList.add(app.appName + " — " +
                        String.format("%.3f", app.batteryPercent) + "% battery used");
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, displayList
        );

        usageList.setAdapter(adapter);
    }
}
