package com.hybridfit.app.database;

import com.hybridfit.app.models.Workout;
import com.hybridfit.app.models.WorkoutExercise;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/** 8 semaines de séances réalistes pour la démonstration (Strength, Endurance et Hybrid). */
public final class DemoData {

    public static class Session {
        public final Workout workout;
        public final List<WorkoutExercise> exercises = new ArrayList<>();

        Session(Workout workout) {
            this.workout = workout;
        }
    }

    private DemoData() {
    }

    public static List<Session> generate(long nowMillis, ZoneId zone) {
        List<Session> out = new ArrayList<>();
        LocalDate today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate();
        LocalDate start = today.with(DayOfWeek.MONDAY).minusWeeks(7);

        for (int week = 0; week < 8; week++) {
            double p = 1 + week * 0.025;
            for (int d = 0; d < 7; d++) {
                LocalDate date = start.plusWeeks(week).plusDays(d);
                Session s = null;
                switch (date.getDayOfWeek()) {
                    case MONDAY:
                        s = workout(date, 18, zone, "Jambes", Workout.TYPE_STRENGTH, 70);
                        add(s, "Squat", "Jambes", 4, 6, 100 * p);
                        add(s, "Soulevé de terre roumain", "Jambes", 3, 8, 80 * p);
                        add(s, "Fentes marchées", "Jambes", 3, 10, 22 * p);
                        break;
                    case TUESDAY:
                        s = endurance(date, 7, zone, "Footing", Workout.ACTIVITY_RUN, 8 + week * 0.25, 5.9 - week * 0.04);
                        break;
                    case WEDNESDAY:
                        s = workout(date, 18, zone, "Haut du corps", Workout.TYPE_STRENGTH, 65);
                        add(s, "Développé couché", "Pectoraux", 4, 6, 75 * p);
                        add(s, "Tractions", "Dos", 4, 8, 10 * p);
                        add(s, "Développé militaire", "Épaules", 3, 8, 45 * p);
                        add(s, "Rowing barre", "Dos", 3, 10, 60 * p);
                        break;
                    case THURSDAY:
                        s = endurance(date, 7, zone, "Fractionné 6 x 1000 m", Workout.ACTIVITY_RUN, 9, 5.1 - week * 0.03);
                        break;
                    case SATURDAY:
                        if (week % 2 == 0) {
                            s = endurance(date, 9, zone, "Sortie longue", Workout.ACTIVITY_RUN, 14 + week * 0.5, 6.0 - week * 0.03);
                        } else {
                            s = workout(date, 10, zone, "Hyrox simulation", Workout.TYPE_HYBRID, 75);
                            s.workout.activity = Workout.ACTIVITY_RUN;
                            s.workout.distanceKm = 5;
                            s.workout.enduranceMin = (int) Math.round(5 * (5.6 - week * 0.03));
                            add(s, "Wall balls", "Cardio", 4, 20, 6);
                            add(s, "Fentes marchées", "Jambes", 4, 12, 20 * p);
                            add(s, "Burpees", "Cardio", 4, 12, 0);
                        }
                        break;
                    case SUNDAY:
                        if (week % 3 == 1) {
                            s = endurance(date, 10, zone, "Vélo récupération", Workout.ACTIVITY_BIKE, 25, 2.4);
                        }
                        break;
                    default:
                        break;
                }
                if (s != null && s.workout.date <= nowMillis) out.add(s);
            }
        }
        return out;
    }

    private static long at(LocalDate date, int hour, ZoneId zone) {
        return date.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli();
    }

    private static Session workout(LocalDate date, int hour, ZoneId zone, String title, String type, int minutes) {
        Workout w = new Workout();
        w.title = title;
        w.type = type;
        w.date = at(date, hour, zone);
        w.durationMin = minutes;
        return new Session(w);
    }

    private static Session endurance(LocalDate date, int hour, ZoneId zone, String title, String activity,
                                     double km, double pace) {
        Session s = workout(date, hour, zone, title, Workout.TYPE_ENDURANCE, (int) Math.round(km * pace));
        s.workout.activity = activity;
        s.workout.distanceKm = Math.round(km * 10) / 10.0;
        s.workout.enduranceMin = s.workout.durationMin;
        return s;
    }

    private static void add(Session s, String name, String group, int sets, int reps, double weight) {
        WorkoutExercise e = new WorkoutExercise(name, group, sets, reps, Math.round(weight / 2.5) * 2.5);
        e.position = s.exercises.size();
        s.exercises.add(e);
    }
}
