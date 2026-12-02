package com.hybridfit.app.stats;

import com.hybridfit.app.models.ExerciseRecord;
import com.hybridfit.app.models.Workout;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Calcul des statistiques descriptives. Classe Java pure, testable avec JUnit. */
public final class StatsCalculator {

    private static final int MAX_WEEKS = 26;

    private StatsCalculator() {
    }

    public static TrainingStats compute(List<Workout> workouts, List<ExerciseRecord> records,
                                        Period period, long now, ZoneId zone) {
        TrainingStats s = new TrainingStats();
        LocalDate today = toDate(now, zone);
        LocalDate currentMonday = today.with(DayOfWeek.MONDAY);

        int weekCount = period.weeks;
        if (weekCount == 0) {
            LocalDate first = today;
            for (Workout w : workouts) {
                LocalDate d = toDate(w.date, zone);
                if (d.isBefore(first)) first = d;
            }
            weekCount = (int) ChronoUnit.WEEKS.between(first.with(DayOfWeek.MONDAY), currentMonday) + 1;
            weekCount = Math.max(1, Math.min(weekCount, MAX_WEEKS));
        }
        LocalDate firstMonday = currentMonday.minusWeeks(weekCount - 1);
        for (int i = 0; i < weekCount; i++) s.weeks.add(new WeekBucket(firstMonday.plusWeeks(i)));

        LocalDate from = period == Period.ALL ? LocalDate.MIN : firstMonday;
        Set<Long> inPeriod = new HashSet<>();
        double runMinutes = 0;
        double runKm = 0;

        for (Workout w : workouts) {
            LocalDate d = toDate(w.date, zone);
            if (d.isBefore(from) || d.isAfter(today)) continue;
            inPeriod.add(w.id);
            s.sessionCount++;
            s.totalMinutes += w.durationMin;
            if (w.hasEndurance()) s.totalDistanceKm += w.distanceKm;
            if (Workout.TYPE_STRENGTH.equals(w.type)) s.strengthCount++;
            else if (Workout.TYPE_ENDURANCE.equals(w.type)) s.enduranceCount++;
            else s.hybridCount++;

            if (Workout.ACTIVITY_RUN.equals(w.activity) && w.paceMinPerKm() > 0) {
                s.runCount++;
                runKm += w.distanceKm;
                runMinutes += w.paceMinPerKm() * w.distanceKm;
            }

            long idx = ChronoUnit.WEEKS.between(firstMonday, d.with(DayOfWeek.MONDAY));
            if (idx >= 0 && idx < s.weeks.size()) {
                WeekBucket b = s.weeks.get((int) idx);
                b.minutes += w.durationMin;
                if (w.hasEndurance()) b.distanceKm += w.distanceKm;
                if (Workout.TYPE_STRENGTH.equals(w.type)) b.strength++;
                else if (Workout.TYPE_ENDURANCE.equals(w.type)) b.endurance++;
                else b.hybrid++;
            }
        }
        s.avgRunPace = runKm > 0 ? runMinutes / runKm : 0;

        // Musculation : volume, meilleure charge et historique par exercice
        Map<String, LinkedHashMap<Long, ChartPoint>> history = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (ExerciseRecord r : records) {
            if (!inPeriod.contains(r.workoutId)) continue;
            s.strengthVolumeKg += r.sets * r.reps * r.weightKg;
            if (r.weightKg <= 0 || r.exerciseName == null) continue;
            String name = r.exerciseName.trim();
            LinkedHashMap<Long, ChartPoint> perSession = history.get(name);
            if (perSession == null) {
                perSession = new LinkedHashMap<>();
                history.put(name, perSession);
            }
            ChartPoint existing = perSession.get(r.workoutId);
            if (existing == null || r.weightKg > existing.value) {
                perSession.put(r.workoutId, new ChartPoint(r.date, (float) r.weightKg));
            }
        }
        for (Map.Entry<String, LinkedHashMap<Long, ChartPoint>> e : history.entrySet()) {
            List<ChartPoint> points = new ArrayList<>(e.getValue().values());
            points.sort((a, b) -> Long.compare(a.timeMillis, b.timeMillis));
            double best = 0;
            for (ChartPoint p : points) best = Math.max(best, p.value);
            s.loadHistory.put(e.getKey(), points);
            s.bestLoads.put(e.getKey(), best);
        }
        return s;
    }

    public static WeekSummary week(List<Workout> workouts, List<ExerciseRecord> records, long now, ZoneId zone) {
        WeekSummary w = new WeekSummary();
        LocalDate today = toDate(now, zone);
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        w.todayIndex = (int) ChronoUnit.DAYS.between(monday, today);

        Set<Long> thisWeek = new HashSet<>();
        LocalDate prevStart = monday.minusWeeks(4);
        int prevMinutes = 0;
        int prevSessions = 0;
        LocalDate first = null;

        for (Workout wk : workouts) {
            LocalDate d = toDate(wk.date, zone);
            if (first == null || d.isBefore(first)) first = d;
            if (!d.isBefore(monday) && !d.isAfter(today)) {
                thisWeek.add(wk.id);
                w.sessions++;
                w.minutes += wk.durationMin;
                if (wk.hasEndurance()) w.distanceKm += wk.distanceKm;
                w.trainedDays[(int) ChronoUnit.DAYS.between(monday, d)] = true;
            } else if (!d.isBefore(prevStart) && d.isBefore(monday)) {
                prevMinutes += wk.durationMin;
                prevSessions++;
            }
        }
        for (ExerciseRecord r : records) {
            if (thisWeek.contains(r.workoutId)) w.volumeKg += r.sets * r.reps * r.weightKg;
        }
        // Moyenne seulement si l'historique couvre les 4 semaines précédentes
        if (first != null && !first.isAfter(prevStart.plusDays(6))) {
            w.avgPreviousMinutes = prevMinutes / 4.0;
            w.avgPreviousSessions = prevSessions / 4.0;
        }
        return w;
    }

    private static LocalDate toDate(long millis, ZoneId zone) {
        return Instant.ofEpochMilli(millis).atZone(zone).toLocalDate();
    }
}
