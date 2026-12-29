package com.planetday.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.time.LocalDate;
import java.time.ZoneId;

public class PlanetWidget extends AppWidgetProvider {
    static final String ACTION_NEW_DAY = "com.planetday.app.NEW_DAY";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (ACTION_NEW_DAY.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_LOCALE_CHANGED.equals(action)) {
            refresh(context);
        } else {
            super.onReceive(context, intent);
        }
    }

    /** Also called hourly by the system and after a reboot, in case the midnight alarm is lost. */
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        refresh(context);
    }

    @Override
    public void onDisabled(Context context) {
        context.getSystemService(AlarmManager.class).cancel(newDayIntent(context));
    }

    static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, PlanetWidget.class));
        if (ids.length == 0) return;
        manager.updateAppWidget(ids, views(context, LocalDate.now()));
        scheduleNextDay(context);
    }

    static RemoteViews views(Context context, LocalDate date) {
        String day = Planets.dayName(date);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_planet);
        views.setImageViewResource(R.id.planet, Planets.image(date));
        views.setTextViewText(R.id.day, day);
        views.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(context, 0,
                new Intent(context, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
        return views;
    }

    private static void scheduleNextDay(Context context) {
        ZoneId zone = ZoneId.systemDefault();
        long midnight = LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli();
        context.getSystemService(AlarmManager.class)
                .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, midnight, newDayIntent(context));
    }

    private static PendingIntent newDayIntent(Context context) {
        Intent intent = new Intent(context, PlanetWidget.class).setAction(ACTION_NEW_DAY);
        return PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
