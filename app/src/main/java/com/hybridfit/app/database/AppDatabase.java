package com.hybridfit.app.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.hybridfit.app.models.UserProfile;
import com.hybridfit.app.models.Workout;
import com.hybridfit.app.models.WorkoutExercise;

@Database(entities = {Workout.class, WorkoutExercise.class, UserProfile.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract WorkoutDao workoutDao();

    public abstract WorkoutExerciseDao workoutExerciseDao();

    public abstract ProfileDao profileDao();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "hybridfit.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
