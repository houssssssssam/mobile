package com.hybridfit.app.stats;

public enum Period {
    WEEKS_4(4), WEEKS_12(12), ALL(0);

    /** Nombre de semaines, 0 = tout l'historique. */
    public final int weeks;

    Period(int weeks) {
        this.weeks = weeks;
    }
}
