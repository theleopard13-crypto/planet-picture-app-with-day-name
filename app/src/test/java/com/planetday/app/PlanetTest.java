package com.planetday.app;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.AlarmManager;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.*;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.io.*;
import java.time.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w392dp-h870dp-440dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PlanetTest {
    private final Context context = RuntimeEnvironment.getApplication();

    @Test
    public void everyWeekdayHasItsPlanet() throws Exception {
        int[] images = {R.drawable.sun, R.drawable.moon, R.drawable.mars, R.drawable.mercury,
                R.drawable.jupiter, R.drawable.venus, R.drawable.saturn};
        String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        LocalDate sunday = LocalDate.of(2026, 12, 27);
        for (int i = 0; i < 7; i++) {
            LocalDate date = sunday.plusDays(i);
            assertEquals(images[i], Planets.image(date));
            assertEquals(days[i], Planets.dayName(date));
            FrameLayout parent = new FrameLayout(context);
            View view = PlanetWidget.views(context, date).apply(context, parent);
            assertEquals(days[i], view.<TextView>findViewById(R.id.day).getText().toString());
            save(view, 440, 500, "widget-" + i);
            if (i == 3) save(view, 440, 330, "widget-short");
        }
    }

    @Test
    public void widgetRefreshesAtLocalMidnight() {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int id = shadowOf(manager).createWidget(PlanetWidget.class, R.layout.widget_planet);
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        new PlanetWidget().onReceive(context, new Intent(PlanetWidget.ACTION_NEW_DAY));
        assertEquals(1, shadowOf(alarms).getScheduledAlarms().size());
        ZonedDateTime at = Instant.ofEpochMilli(shadowOf(alarms).getScheduledAlarms().get(0).getTriggerAtMs())
                .atZone(ZoneId.systemDefault());
        assertEquals(LocalTime.MIDNIGHT, at.toLocalTime());
        assertEquals(LocalDate.now().plusDays(1), at.toLocalDate());
        TextView day = shadowOf(manager).getViewFor(id).findViewById(R.id.day);
        assertEquals(Planets.dayName(LocalDate.now()), day.getText().toString());
        new PlanetWidget().onDisabled(context);
        assertEquals(0, shadowOf(alarms).getScheduledAlarms().size());
    }

    @Test
    public void appShowsToday() throws Exception {
        MainActivity activity = Robolectric.setupActivity(MainActivity.class);
        assertEquals(Planets.dayName(LocalDate.now()),
                activity.<TextView>findViewById(R.id.day).getText().toString());
        activity.findViewById(R.id.add_widget).setVisibility(View.VISIBLE);
        save(activity.findViewById(android.R.id.content), 1080, 2392, "app");
    }

    private static void save(View view, int w, int h, String name) throws IOException {
        view.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, w, h);
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.BLACK);
        view.draw(canvas);
        File dir = new File("build/previews");
        dir.mkdirs();
        try (OutputStream out = new FileOutputStream(new File(dir, name + ".png"))) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
    }
}
