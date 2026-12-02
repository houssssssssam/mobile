package com.hybridfit.app.stats;

import java.time.LocalDate;

public class WeekBucket {
    public final LocalDate weekStart;
    public int strength;
    public int endurance;
    public int hybrid;
    public int minutes;
    public double distanceKm;

    public WeekBucket(LocalDate weekStart) {
        this.weekStart = weekStart;
    }

    public int sessions() {
        return strength + endurance + hybrid;
    }
}
