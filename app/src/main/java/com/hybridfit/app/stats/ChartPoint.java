package com.hybridfit.app.stats;

public class ChartPoint {
    public final long timeMillis;
    public final float value;

    public ChartPoint(long timeMillis, float value) {
        this.timeMillis = timeMillis;
        this.value = value;
    }
}
