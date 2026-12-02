package com.hybridfit.app.network;

import android.os.Handler;
import android.os.Looper;

import com.hybridfit.app.models.Exercise;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Chargement de la bibliothèque d'exercices sur un thread secondaire.
 * Version actuelle : catalogue local avec un délai simulé.
 * Étape suivante : requête REST vers l'API wger et parsing JSON.
 */
public class ExerciseService {

    public interface Callback {
        void onSuccess(List<Exercise> exercises);

        void onError(String message);
    }

    private static final long SIMULATED_DELAY_MS = 700;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void loadExercises(Callback callback) {
        executor.execute(() -> {
            try {
                Thread.sleep(SIMULATED_DELAY_MS);
                List<Exercise> result = ExerciseCatalog.all();
                mainHandler.post(() -> callback.onSuccess(result));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Impossible de charger les exercices."));
            }
        });
    }
}
