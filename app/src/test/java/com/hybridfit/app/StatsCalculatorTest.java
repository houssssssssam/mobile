package com.hybridfit.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.hybridfit.app.database.DemoData;
import com.hybridfit.app.models.ExerciseRecord;
import com.hybridfit.app.models.Workout;
import com.hybridfit.app.models.WorkoutExercise;
import com.hybridfit.app.stats.Period;
import com.hybridfit.app.stats.StatsCalculator;
import com.hybridfit.app.stats.TrainingStats;
import com.hybridfit.app.stats.WeekSummary;

import org.junit.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class StatsCalculatorTest {

    private static final ZoneId ZONE = ZoneId.of("Africa/Casablanca");
    // Samedi 28 novembre 2026, 20 h
    private static final long NOW = LocalDateTime.of(2026, 11, 28, 20, 0).atZone(ZONE).toInstant().toEpochMilli();
    private static final long DAY = 24L * 3600 * 1000;

    private static Workout workout(long id, String type, long date, int minutes) {
        Workout w = new Workout();
        w.id = id;
        w.type = type;
        w.date = date;
        w.durationMin = minutes;
        return w;
    }

    @Test
    public void countsTimeAndTypes() {
        List<Workout> list = Arrays.asList(
                workout(1, Workout.TYPE_STRENGTH, NOW - DAY, 60),
                workout(2, Workout.TYPE_ENDURANCE, NOW - 2 * DAY, 45),
                workout(3, Workout.TYPE_HYBRID, NOW - 3 * DAY, 75));
        TrainingStats s = StatsCalculator.compute(list, Collections.<ExerciseRecord>emptyList(),
                Period.WEEKS_4, NOW, ZONE);
        assertEquals(3, s.sessionCount);
        assertEquals(180, s.totalMinutes);
        assertEquals(1, s.strengthCount);
        assertEquals(1, s.enduranceCount);
        assertEquals(1, s.hybridCount);
        assertEquals(4, s.weeks.size());
    }

    @Test
    public void volumeIsSetsTimesRepsTimesWeight() {
        Workout w = workout(1, Workout.TYPE_STRENGTH, NOW - DAY, 60);
        List<ExerciseRecord> r = Arrays.asList(
                new ExerciseRecord(1, "Squat", 4, 5, 100, w.date),
                new ExerciseRecord(1, "Squat", 1, 3, 110, w.date));
        TrainingStats s = StatsCalculator.compute(Collections.singletonList(w), r, Period.WEEKS_4, NOW, ZONE);
        assertEquals(4 * 5 * 100 + 3 * 110, s.strengthVolumeKg, 0.01);
        assertEquals(110, s.bestLoads.get("Squat"), 0.01);
        assertEquals(1, s.loadHistory.get("Squat").size());
    }

    @Test
    public void runPaceIsTotalTimeOverTotalDistance() {
        Workout a = workout(1, Workout.TYPE_ENDURANCE, NOW - DAY, 50);
        a.activity = Workout.ACTIVITY_RUN;
        a.distanceKm = 10;
        a.enduranceMin = 50;
        Workout b = workout(2, Workout.TYPE_ENDURANCE, NOW - 2 * DAY, 30);
        b.activity = Workout.ACTIVITY_RUN;
        b.distanceKm = 5;
        b.enduranceMin = 30;
        TrainingStats s = StatsCalculator.compute(Arrays.asList(a, b), Collections.<ExerciseRecord>emptyList(),
                Period.WEEKS_4, NOW, ZONE);
        assertEquals(80.0 / 15.0, s.avgRunPace, 0.001);
        assertEquals(15, s.totalDistanceKm, 0.001);
    }

    @Test
    public void oldSessionsExcludedFromPeriod() {
        List<Workout> list = Arrays.asList(
                workout(1, Workout.TYPE_STRENGTH, NOW - DAY, 60),
                workout(2, Workout.TYPE_STRENGTH, NOW - 60 * DAY, 60));
        TrainingStats s = StatsCalculator.compute(list, Collections.<ExerciseRecord>emptyList(), Period.WEEKS_4, NOW, ZONE);
        assertEquals(1, s.sessionCount);
        TrainingStats all = StatsCalculator.compute(list, Collections.<ExerciseRecord>emptyList(), Period.ALL, NOW, ZONE);
        assertEquals(2, all.sessionCount);
    }

    @Test
    public void weekSummary() {
        List<Workout> list = Arrays.asList(
                workout(1, Workout.TYPE_STRENGTH, NOW - DAY, 60),   // vendredi
                workout(2, Workout.TYPE_ENDURANCE, NOW, 40));       // samedi
        WeekSummary w = StatsCalculator.week(list, Collections.<ExerciseRecord>emptyList(), NOW, ZONE);
        assertEquals(2, w.sessions);
        assertEquals(100, w.minutes);
        assertEquals(5, w.todayIndex);
        assertTrue(w.trainedDays[4]);
        assertTrue(w.trainedDays[5]);
        assertFalse(w.trainedDays[0]);
        assertEquals(-1, w.avgPreviousSessions, 0.001); // historique trop court
    }

    @Test
    public void demoDataIsComplete() {
        List<DemoData.Session> sessions = DemoData.generate(NOW, ZONE);
        List<Workout> workouts = new ArrayList<>();
        List<ExerciseRecord> records = new ArrayList<>();
        long id = 1;
        boolean hybrid = false;
        for (DemoData.Session s : sessions) {
            s.workout.id = id++;
            workouts.add(s.workout);
            if (Workout.TYPE_HYBRID.equals(s.workout.type)) hybrid = true;
            for (WorkoutExercise e : s.exercises) {
                records.add(new ExerciseRecord(s.workout.id, e.exerciseName, e.sets, e.reps, e.weightKg, s.workout.date));
            }
        }
        assertTrue(hybrid);
        TrainingStats s = StatsCalculator.compute(workouts, records, Period.ALL, NOW, ZONE);
        assertTrue(s.sessionCount > 30);
        assertTrue(s.loadHistory.get("Squat").size() >= 6);
        assertTrue(s.avgRunPace > 4 && s.avgRunPace < 7);
        WeekSummary w = StatsCalculator.week(workouts, records, NOW, ZONE);
        assertTrue(w.avgPreviousSessions > 0);
    }
}
