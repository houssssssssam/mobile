package com.hybridfit.app.stats;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Indicateurs descriptifs calculés sur une période (voir fiche de conception, section 5). */
public class TrainingStats {
    public int sessionCount;
    public int totalMinutes;
    public int strengthCount;
    public int enduranceCount;
    public int hybridCount;
    /** Somme séries x répétitions x charge (kg). */
    public double strengthVolumeKg;
    public double totalDistanceKm;
    /** Allure moyenne course (min/km) = durée totale / distance totale, 0 si non calculable. */
    public double avgRunPace;
    public int runCount;

    public final List<WeekBucket> weeks = new ArrayList<>();
    /** Meilleure charge (kg) par exercice. */
    public final Map<String, Double> bestLoads = new LinkedHashMap<>();
    /** Meilleure charge de chaque séance, par exercice, dans l'ordre chronologique. */
    public final Map<String, List<ChartPoint>> loadHistory = new LinkedHashMap<>();
}
