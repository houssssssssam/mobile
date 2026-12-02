package com.hybridfit.app.utils;

import com.hybridfit.app.models.UserProfile;

import java.util.Locale;

/** Unités choisies dans le profil. Les données sont stockées en kg et km, converties à l'affichage. */
public final class Units {

    private static final double KG_PER_LB = 0.45359237;
    private static final double KM_PER_MI = 1.609344;

    private static volatile boolean pounds;
    private static volatile boolean miles;

    private Units() {
    }

    public static void apply(UserProfile profile) {
        if (profile == null) return;
        pounds = "lb".equals(profile.weightUnit);
        miles = "mi".equals(profile.distanceUnit);
    }

    public static String weightUnit() {
        return pounds ? "lb" : "kg";
    }

    public static String distanceUnit() {
        return miles ? "mi" : "km";
    }

    public static double displayWeight(double kg) {
        return pounds ? kg / KG_PER_LB : kg;
    }

    public static double displayDistance(double km) {
        return miles ? km / KM_PER_MI : km;
    }

    public static double weightToKg(double value) {
        return pounds ? value * KG_PER_LB : value;
    }

    public static double distanceToKm(double value) {
        return miles ? value * KM_PER_MI : value;
    }

    public static String weight(double kg) {
        return Format.decimal(displayWeight(kg)) + " " + weightUnit();
    }

    /** Volume en tonnes au-delà de 10 000 kg pour rester lisible. */
    public static String volume(double kg) {
        double v = displayWeight(kg);
        if (v >= 10000) return String.format(Locale.FRANCE, "%.1f t", v / 1000).replace(".0 t", " t");
        return String.format(Locale.FRANCE, "%,d %s", Math.round(v), weightUnit()).replace(' ', ' ');
    }

    public static String distance(double km) {
        return Format.decimal(displayDistance(km)) + " " + distanceUnit();
    }

    public static String pace(double minPerKm) {
        if (minPerKm <= 0) return "-";
        double perUnit = miles ? minPerKm * KM_PER_MI : minPerKm;
        int sec = (int) Math.round(perUnit * 60);
        return String.format(Locale.FRANCE, "%d:%02d /%s", sec / 60, sec % 60, distanceUnit());
    }
}
