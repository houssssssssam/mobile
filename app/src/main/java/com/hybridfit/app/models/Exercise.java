package com.hybridfit.app.models;

/** Exercice de la bibliothèque (fourni par l'API ou le catalogue local). */
public class Exercise {
    public final long id;
    public final String name;
    public final String category;
    public final String muscles;
    public final String equipment;
    public final String level;
    /** Identifiant des photos dans Free Exercise DB, null si aucune photo. */
    public final String imageId;
    public final boolean cardio;
    /** Étapes d'exécution, dans l'ordre. */
    public final String[] steps;

    public Exercise(long id, String name, String category, String muscles, String equipment,
                    String level, String imageId, boolean cardio, String[] steps) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.muscles = muscles;
        this.equipment = equipment;
        this.level = level;
        this.imageId = imageId;
        this.cardio = cardio;
        this.steps = steps;
    }

    public boolean hasImages() {
        return imageId != null;
    }
}
