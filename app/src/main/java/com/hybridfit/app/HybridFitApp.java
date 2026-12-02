package com.hybridfit.app;

import android.app.Application;
import android.content.SharedPreferences;

import com.hybridfit.app.database.HybridFitRepository;
import com.hybridfit.app.utils.NotificationHelper;
import com.hybridfit.app.utils.Units;

public class HybridFitApp extends Application {

    private static final String PREFS = "hybridfit";
    private static final String KEY_SEEDED = "demo_seeded";

    private HybridFitRepository repository;

    @Override
    public void onCreate() {
        super.onCreate();
        repository = new HybridFitRepository(this);
        NotificationHelper.createChannel(this);
        repository.getProfile(Units::apply);

        // Données de démonstration au tout premier lancement
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (!prefs.getBoolean(KEY_SEEDED, false)) {
            repository.seedIfEmpty();
            prefs.edit().putBoolean(KEY_SEEDED, true).apply();
        }
    }

    public HybridFitRepository getRepository() {
        return repository;
    }
}
