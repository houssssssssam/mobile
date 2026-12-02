package com.hybridfit.app.stats;

/** Résumé de la semaine en cours (lundi à aujourd'hui) pour l'accueil. */
public class WeekSummary {
    public int sessions;
    public int minutes;
    public double volumeKg;
    public double distanceKm;
    /** Jours entraînés, index 0 = lundi. */
    public final boolean[] trainedDays = new boolean[7];
    /** Index du jour courant (0 = lundi). */
    public int todayIndex;
    /** Moyenne hebdomadaire des 4 semaines précédentes (minutes), -1 si historique insuffisant. */
    public double avgPreviousMinutes = -1;
    public double avgPreviousSessions = -1;
}
