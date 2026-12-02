package com.hybridfit.app.models;

import androidx.room.Ignore;

/** Ligne d'exercice jointe à la date de sa séance (résultat de requête pour les statistiques). */
public class ExerciseRecord {
    public long workoutId;
    public String exerciseName;
    public int sets;
    public int reps;
    public double weightKg;
    public long date;

    public ExerciseRecord() {
    }

    @Ignore
    public ExerciseRecord(long workoutId, String exerciseName, int sets, int reps, double weightKg, long date) {
        this.workoutId = workoutId;
        this.exerciseName = exerciseName;
        this.sets = sets;
        this.reps = reps;
        this.weightKg = weightKg;
        this.date = date;
    }
}
