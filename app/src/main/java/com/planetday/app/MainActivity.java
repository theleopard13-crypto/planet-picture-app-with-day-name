package com.planetday.app;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.time.LocalDate;

public class MainActivity extends Activity {
    private final BroadcastReceiver dateChanged = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            showToday();
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        View add = findViewById(R.id.add_widget);
        AppWidgetManager manager = getSystemService(AppWidgetManager.class);
        if (manager != null && manager.isRequestPinAppWidgetSupported()) {
            add.setOnClickListener(v -> manager.requestPinAppWidget(
                    new ComponentName(this, PlanetWidget.class), null, null));
        } else {
            add.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(Intent.ACTION_DATE_CHANGED);
        filter.addAction(Intent.ACTION_TIME_CHANGED);
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        registerReceiver(dateChanged, filter);
        showToday();
    }

    @Override
    protected void onStop() {
        unregisterReceiver(dateChanged);
        super.onStop();
    }

    private void showToday() {
        LocalDate today = LocalDate.now();
        this.<ImageView>findViewById(R.id.planet).setImageResource(Planets.image(today));
        this.<TextView>findViewById(R.id.day).setText(Planets.dayName(today));
        PlanetWidget.refresh(this);
    }
}
