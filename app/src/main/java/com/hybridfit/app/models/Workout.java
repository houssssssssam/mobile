package com.hybridfit.app.models;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Séance d'entraînement : Strength, Endurance ou Hybrid. */
@Entity(tableName = "workouts", indices = {@Index("date")})
public class Workout {

    public static final String TYPE_STRENGTH = "STRENGTH";
    public static final String TYPE_ENDURANCE = "ENDURANCE";
    public static final String TYPE_HYBRID = "HYBRID";

    public static final String ACTIVITY_RUN = "RUN";
    public static final String ACTIVITY_BIKE = "BIKE";
    public static final String ACTIVITY_SWIM = "SWIM";
    public static final String ACTIVITY_ROW = "ROW";
    public static final String ACTIVITY_OTHER = "OTHER";

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;

    public String type = TYPE_STRENGTH;

    /** Date et heure (epoch millis). */
    public long date;

    /** Durée totale en minutes, 0 si non renseignée. */
    public int durationMin;

    public String notes;

    // Partie endurance (Endurance et Hybrid)
    public String activity;

    /** Distance en km, 0 si non renseignée. */
    public double distanceKm;

    /** Durée de la partie endurance en minutes (sert au calcul de l'allure). */
    public int enduranceMin;

    public boolean hasStrength() {
        return TYPE_STRENGTH.equals(type) || TYPE_HYBRID.equals(type);
    }

    public boolean hasEndurance() {
        return TYPE_ENDURANCE.equals(type) || TYPE_HYBRID.equals(type);
    }

    /** Allure en min/km, 0 si distance ou durée absente. */
    public double paceMinPerKm() {
        int minutes = enduranceMin > 0 ? enduranceMin : (TYPE_ENDURANCE.equals(type) ? durationMin : 0);
        return distanceKm > 0 && minutes > 0 ? minutes / distanceKm : 0;
    }
}
