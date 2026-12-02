package com.hybridfit.app.utils;

import android.widget.EditText;

/** Lecture et validation des champs de saisie. */
public final class ValidationUtils {

    public static final int MAX_DURATION_MIN = 600;
    public static final int MAX_SETS = 20;
    public static final int MAX_REPS = 200;
    public static final double MAX_WEIGHT_KG = 500;
    public static final double MAX_DISTANCE_KM = 300;

    private ValidationUtils() {
    }

    public static String text(EditText e) {
        return e.getText() != null ? e.getText().toString().trim() : "";
    }

    public static boolean isEmpty(EditText e) {
        return text(e).isEmpty();
    }

    /** Entier saisi, -1 si vide ou invalide. */
    public static int intValue(EditText e) {
        try {
            return Integer.parseInt(text(e));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    /** Décimal saisi (virgule acceptée), -1 si vide ou invalide. */
    public static double doubleValue(EditText e) {
        try {
            return Double.parseDouble(text(e).replace(',', '.'));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    public static boolean inRange(double value, double min, double max) {
        return value >= min && value <= max;
    }
}
