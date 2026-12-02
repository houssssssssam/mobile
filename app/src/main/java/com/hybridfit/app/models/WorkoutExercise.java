package com.hybridfit.app.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Exercice réalisé dans une séance : séries x répétitions x charge. */
@Entity(tableName = "workout_exercises",
        foreignKeys = @ForeignKey(entity = Workout.class,
                parentColumns = "id",
                childColumns = "workoutId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("workoutId"), @Index("exerciseName")})
public class WorkoutExercise {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long workoutId;

    public int position;

    public String exerciseName;

    public String muscleGroup;

    public int sets;

    public int reps;

    /** Charge en kg, 0 pour un exercice au poids du corps. */
    public double weightKg;

    public WorkoutExercise() {
    }

    @Ignore
    public WorkoutExercise(String exerciseName, String muscleGroup, int sets, int reps, double weightKg) {
        this.exerciseName = exerciseName;
        this.muscleGroup = muscleGroup;
        this.sets = sets;
        this.reps = reps;
        this.weightKg = weightKg;
    }

    /** Volume = séries x répétitions x charge. */
    public double volume() {
        return sets * reps * weightKg;
    }
}
