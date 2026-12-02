package com.hybridfit.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.hybridfit.app.models.ExerciseRecord;
import com.hybridfit.app.models.WorkoutExercise;

import java.util.List;

@Dao
public interface WorkoutExerciseDao {

    @Insert
    void insertAll(List<WorkoutExercise> exercises);

    @Query("DELETE FROM workout_exercises WHERE workoutId = :workoutId")
    void deleteForWorkout(long workoutId);

    @Query("SELECT * FROM workout_exercises WHERE workoutId = :workoutId ORDER BY position")
    LiveData<List<WorkoutExercise>> observeForWorkout(long workoutId);

    @Query("SELECT * FROM workout_exercises WHERE workoutId = :workoutId ORDER BY position")
    List<WorkoutExercise> getForWorkout(long workoutId);

    @Query("SELECT e.workoutId AS workoutId, e.exerciseName AS exerciseName, e.sets AS sets, "
            + "e.reps AS reps, e.weightKg AS weightKg, w.date AS date "
            + "FROM workout_exercises e INNER JOIN workouts w ON e.workoutId = w.id "
            + "ORDER BY w.date ASC, e.position ASC")
    List<ExerciseRecord> getAllRecords();

    @Query("SELECT DISTINCT exerciseName FROM workout_exercises ORDER BY exerciseName")
    List<String> getExerciseNames();
}
