# HybridFit

Application Android (Java) de suivi des séances de musculation et d'endurance pour athlètes hybrides.

## Lancer le projet

1. Android Studio : File > Open > dossier `HybridFit`.
2. Gradle JDK : JDK 17 ou 21 (Settings > Build Tools > Gradle).
3. Run sur un émulateur ou un téléphone (Android 8.0 minimum).
4. Au premier lancement, 8 semaines de données de démonstration sont chargées.

## Interfaces

| Écran | Type | Contenu |
|---|---|---|
| Accueil | Fragment (MainActivity) | Semaine en cours, temps, volume, distance, raccourcis, séances récentes |
| Séances | Fragment + ListView | Liste filtrable par type (Strength / Endurance / Hybrid) et par période |
| Formulaire de séance | WorkoutFormActivity | Création et modification, exercices (séries, reps, charge), partie endurance |
| Détail de séance | WorkoutDetailActivity | Indicateurs, exercices, modifier, supprimer (dialog), partager, rappel |
| Exercices | Fragment + ListView | Recherche, catégories, états chargement / erreur / vide |
| Détail exercice | ExerciseDetailActivity | Muscles, matériel, exécution, ajout à une séance |
| Statistiques | Fragment | Filtre de période, 6 indicateurs, 4 graphiques, meilleures charges |
| Profil | Fragment | Nom, âge, niveau, objectif, unités, rappel quotidien |

Navigation : barre du bas (MainActivity) et Intents explicites vers les activités secondaires.

## Organisation du code

```
com.hybridfit.app
├── activities   MainActivity, WorkoutFormActivity, WorkoutDetailActivity, ExerciseDetailActivity
├── fragments    Home, Workouts, Library, Stats, Profile
├── adapters     WorkoutAdapter, ExerciseAdapter (ListView)
├── models       Workout, WorkoutExercise, Exercise, UserProfile
├── database     AppDatabase, DAO, HybridFitRepository, DemoData
├── network      ExerciseService (thread secondaire), ExerciseCatalog (données de repli)
├── receivers    WorkoutReminderReceiver (BroadcastReceiver), ReminderScheduler (AlarmManager)
├── stats        StatsCalculator (indicateurs descriptifs, testé avec JUnit)
└── utils        Format, Units, ValidationUtils, NotificationHelper
```

## Indicateurs

| Indicateur | Calcul |
|---|---|
| Nombre de séances | Séances de la période |
| Temps total | Somme des durées |
| Répartition par type | Strength, Endurance, Hybrid |
| Volume de musculation | Somme séries x répétitions x charge |
| Meilleure charge | Charge maximale saisie par exercice |
| Distance totale | Somme des distances d'endurance |
| Allure moyenne | Durée totale / distance totale (course) |

## Prochaines étapes techniques

- Bibliothèque : remplacer le catalogue local par l'API REST wger (JSON).
- Persistance : version SQLiteOpenHelper si exigée (DatabaseHelper).
