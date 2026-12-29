package com.planetday.app;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/** Which celestial body belongs to which weekday. */
final class Planets {
    private Planets() {}

    static int image(LocalDate date) {
        return switch (date.getDayOfWeek()) {
            case SUNDAY -> R.drawable.sun;
            case MONDAY -> R.drawable.moon;
            case TUESDAY -> R.drawable.mars;
            case WEDNESDAY -> R.drawable.mercury;
            case THURSDAY -> R.drawable.jupiter;
            case FRIDAY -> R.drawable.venus;
            case SATURDAY -> R.drawable.saturn;
        };
    }

    static String dayName(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day.getDisplayName(TextStyle.FULL_STANDALONE, Locale.getDefault());
    }
}
