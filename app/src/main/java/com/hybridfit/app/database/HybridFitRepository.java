package com.hybridfit.app.database;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import com.hybridfit.app.models.ExerciseRecord;
import com.hybridfit.app.models.UserProfile;
import com.hybridfit.app.models.Workout;
import com.hybridfit.app.models.WorkoutExercise;

import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Point d'accès unique aux données locales. Les accès base de données passent par un thread secondaire. */
public class HybridFitRepository {

    public interface Callback<T> {
        void onResult(T result);
    }

    /** Toutes les données nécessaires aux statistiques. */
    public static class History {
        public final List<Workout> workouts;
        public final List<ExerciseRecord> records;

        History(List<Workout> workouts, List<ExerciseRecord> records) {
            this.workouts = workouts;
            this.records = records;
        }
    }

    /** Séance et ses exercices. */
    public static class WorkoutWithExercises {
        public final Workout workout;
        public final List<WorkoutExercise> exercises;

        WorkoutWithExercises(Workout workout, List<WorkoutExercise> exercises) {
            this.workout = workout;
            this.exercises = exercises;
        }
    }

    private final AppDatabase db;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public HybridFitRepository(Context context) {
        db = AppDatabase.get(context);
    }

    // ------------------------------------------------------------ séances

    public LiveData<List<Workout>> observeWorkouts() {
        return db.workoutDao().observeAll();
    }

    public LiveData<Workout> observeWorkout(long id) {
        return db.workoutDao().observeById(id);
    }

    public LiveData<List<WorkoutExercise>> observeExercises(long workoutId) {
        return db.workoutExerciseDao().observeForWorkout(workoutId);
    }

    public void getWorkout(long id, Callback<WorkoutWithExercises> callback) {
        executor.execute(() -> {
            Workout w = db.workoutDao().getById(id);
            List<WorkoutExercise> ex = db.workoutExerciseDao().getForWorkout(id);
            mainHandler.post(() -> callback.onResult(new WorkoutWithExercises(w, ex)));
        });
    }

    /** Crée la séance si id = 0, sinon la met à jour et remplace ses exercices. */
    public void saveWorkout(Workout workout, List<WorkoutExercise> exercises, Callback<Long> onDone) {
        executor.execute(() -> {
            long[] id = new long[1];
            db.runInTransaction(() -> id[0] = writeWorkout(workout, exercises));
            if (onDone != null) mainHandler.post(() -> onDone.onResult(id[0]));
        });
    }

    private long writeWorkout(Workout workout, List<WorkoutExercise> exercises) {
        long id;
        if (workout.id == 0) {
            id = db.workoutDao().insert(workout);
        } else {
            db.workoutDao().update(workout);
            db.workoutExerciseDao().deleteForWorkout(workout.id);
            id = workout.id;
        }
        if (exercises != null && !exercises.isEmpty()) {
            for (int i = 0; i < exercises.size(); i++) {
                WorkoutExercise e = exercises.get(i);
                e.id = 0;
                e.workoutId = id;
                e.position = i;
            }
            db.workoutExerciseDao().insertAll(exercises);
        }
        return id;
    }

    public void deleteWorkout(Workout workout, Runnable onDone) {
        executor.execute(() -> {
            db.workoutDao().delete(workout);
            if (onDone != null) mainHandler.post(onDone);
        });
    }

    public void loadHistory(Callback<History> callback) {
        executor.execute(() -> {
            History h = new History(db.workoutDao().getAll(), db.workoutExerciseDao().getAllRecords());
            mainHandler.post(() -> callback.onResult(h));
        });
    }

    public void getExerciseNames(Callback<List<String>> callback) {
        executor.execute(() -> {
            List<String> names = db.workoutExerciseDao().getExerciseNames();
            mainHandler.post(() -> callback.onResult(names));
        });
    }

    // ------------------------------------------------------------- profil

    public LiveData<UserProfile> observeProfile() {
        return db.profileDao().observe();
    }

    public void getProfile(Callback<UserProfile> callback) {
        executor.execute(() -> {
            UserProfile p = getProfileSync();
            mainHandler.post(() -> callback.onResult(p));
        });
    }

    /** À appeler hors du thread principal. */
    public UserProfile getProfileSync() {
        UserProfile p = db.profileDao().get();
        return p != null ? p : new UserProfile();
    }

    public void saveProfile(UserProfile profile, Runnable onDone) {
        executor.execute(() -> {
            db.profileDao().save(profile);
            if (onDone != null) mainHandler.post(onDone);
        });
    }

    // ------------------------------------------------------- démonstration

    public void loadDemoData(Runnable onDone) {
        executor.execute(() -> {
            insertDemo();
            if (onDone != null) mainHandler.post(onDone);
        });
    }

    /** Premier lancement : remplit la base avec la démo si elle est vide. */
    public void seedIfEmpty() {
        executor.execute(() -> {
            if (db.workoutDao().count() == 0) insertDemo();
        });
    }

    private void insertDemo() {
        List<DemoData.Session> sessions = DemoData.generate(System.currentTimeMillis(), ZoneId.systemDefault());
        db.runInTransaction(() -> {
            db.workoutDao().deleteAll();
            for (DemoData.Session s : sessions) writeWorkout(s.workout, s.exercises);
        });
    }

    public void clearWorkouts(Runnable onDone) {
        executor.execute(() -> {
            db.workoutDao().deleteAll();
            if (onDone != null) mainHandler.post(onDone);
        });
    }
}
