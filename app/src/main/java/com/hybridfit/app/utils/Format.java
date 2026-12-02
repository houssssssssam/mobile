package com.hybridfit.app.utils;

import com.hybridfit.app.R;
import com.hybridfit.app.models.Workout;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Format {

    private static final Locale FR = Locale.FRANCE;
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("EEE d MMM · HH:mm", FR);
    private static final DateTimeFormatter DATE_LONG = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", FR);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE d MMM yyyy", FR);
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd/MM", FR);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm", FR);

    private Format() {
    }

    private static String fmt(long millis, DateTimeFormatter f) {
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(f);
    }

    public static String dateTime(long millis) {
        return capitalize(fmt(millis, DATE_TIME));
    }

    public static String dateLong(long millis) {
        return capitalize(fmt(millis, DATE_LONG));
    }

    public static String date(long millis) {
        return capitalize(fmt(millis, DATE));
    }

    public static String shortDate(long millis) {
        return fmt(millis, SHORT);
    }

    public static String time(long millis) {
        return fmt(millis, TIME);
    }

    public static String decimal(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.05) return String.format(FR, "%d", Math.round(value));
        return String.format(FR, "%.1f", value);
    }

    public static String duration(int minutes) {
        if (minutes <= 0) return "-";
        if (minutes < 60) return minutes + " min";
        return String.format(FR, "%d h %02d", minutes / 60, minutes % 60);
    }

    public static String typeLabel(String type) {
        if (Workout.TYPE_ENDURANCE.equals(type)) return "Endurance";
        if (Workout.TYPE_HYBRID.equals(type)) return "Hybrid";
        return "Strength";
    }

    public static int typeColor(String type) {
        if (Workout.TYPE_ENDURANCE.equals(type)) return R.color.type_endurance;
        if (Workout.TYPE_HYBRID.equals(type)) return R.color.type_hybrid;
        return R.color.type_strength;
    }

    public static int typeIcon(String type) {
        if (Workout.TYPE_ENDURANCE.equals(type)) return R.drawable.ic_run;
        if (Workout.TYPE_HYBRID.equals(type)) return R.drawable.ic_bolt;
        return R.drawable.ic_dumbbell;
    }

    public static String activityLabel(String activity) {
        if (activity == null) return "Endurance";
        switch (activity) {
            case Workout.ACTIVITY_RUN:
                return "Course";
            case Workout.ACTIVITY_BIKE:
                return "Vélo";
            case Workout.ACTIVITY_SWIM:
                return "Natation";
            case Workout.ACTIVITY_ROW:
                return "Rameur";
            default:
                return "Autre";
        }
    }

    public static String title(Workout w) {
        if (w.title != null && !w.title.trim().isEmpty()) return w.title.trim();
        return w.hasEndurance() && !w.hasStrength() ? activityLabel(w.activity) : typeLabel(w.type);
    }

    /** Ligne de résumé affichée dans les listes. */
    public static String summary(Workout w, int exerciseCount) {
        StringBuilder sb = new StringBuilder();
        sb.append(duration(w.durationMin));
        if (w.hasStrength() && exerciseCount > 0) {
            sb.append(" · ").append(exerciseCount).append(exerciseCount > 1 ? " exercices" : " exercice");
        }
        if (w.hasEndurance() && w.distanceKm > 0) {
            sb.append(" · ").append(Units.distance(w.distanceKm));
            if (w.paceMinPerKm() > 0 && Workout.ACTIVITY_RUN.equals(w.activity)) {
                sb.append(" · ").append(Units.pace(w.paceMinPerKm()));
            }
        }
        return sb.toString();
    }

    public static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase(FR) + s.substring(1);
    }

    public static String initials(String name) {
        if (name == null || name.trim().isEmpty()) return "HF";
        String[] parts = name.trim().split("\\s+");
        String a = parts[0].substring(0, 1);
        String b = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (a + b).toUpperCase(FR);
    }
}
