package com.hybridfit.app.network;

import com.hybridfit.app.models.Exercise;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Catalogue local d'exercices (données de repli si le réseau est indisponible).
 * Les photos viennent de Free Exercise DB (domaine public) via imageId.
 */
public final class ExerciseCatalog {

    public static final String ALL = "Tous";
    public static final List<String> CATEGORIES = Collections.unmodifiableList(Arrays.asList(
            ALL, "Pectoraux", "Dos", "Jambes", "Épaules", "Bras", "Abdos", "Cardio"));

    private static final String BEG = "Débutant";
    private static final String INT = "Intermédiaire";
    private static final String ADV = "Avancé";

    private static List<Exercise> cache;

    private ExerciseCatalog() {
    }

    private static String[] s(String... steps) {
        return steps;
    }

    public static synchronized List<Exercise> all() {
        if (cache != null) return cache;
        List<Exercise> l = new ArrayList<>();
        long id = 1;

        // Pectoraux
        l.add(new Exercise(id++, "Développé couché", "Pectoraux", "Pectoraux, triceps, deltoïdes antérieurs", "Barre, banc", INT,
                "Barbell_Bench_Press_-_Medium_Grip", false, s(
                "Allonge-toi sur le banc, pieds à plat au sol, omoplates serrées.",
                "Saisis la barre un peu plus large que les épaules et décroche-la bras tendus.",
                "Descends la barre lentement jusqu'au milieu de la poitrine.",
                "Pousse la barre vers le haut jusqu'à l'extension des bras, sans décoller les fesses du banc.")));
        l.add(new Exercise(id++, "Développé incliné haltères", "Pectoraux", "Haut des pectoraux, épaules", "Haltères, banc incliné", INT,
                "Incline_Dumbbell_Press", false, s(
                "Règle le banc entre 30 et 45°, un haltère dans chaque main au niveau des épaules.",
                "Pousse les haltères vers le haut en les rapprochant légèrement.",
                "Redescends sous contrôle jusqu'à sentir l'étirement des pectoraux.")));
        l.add(new Exercise(id++, "Pompes", "Pectoraux", "Pectoraux, triceps, gainage", "Poids du corps", BEG,
                "Pushups", false, s(
                "Place les mains un peu plus larges que les épaules, corps aligné de la tête aux talons.",
                "Descends la poitrine près du sol en gardant les coudes à environ 45° du corps.",
                "Repousse le sol jusqu'à tendre les bras, sans creuser le dos.")));
        l.add(new Exercise(id++, "Dips", "Pectoraux", "Pectoraux inférieurs, triceps", "Barres parallèles", INT,
                "Dips_-_Chest_Version", false, s(
                "En appui sur les barres, bras tendus, penche légèrement le buste vers l'avant.",
                "Descends en pliant les coudes jusqu'à environ 90°.",
                "Remonte en poussant sur les mains jusqu'à l'extension des bras.")));

        // Dos
        l.add(new Exercise(id++, "Tractions", "Dos", "Grand dorsal, biceps", "Barre fixe", INT,
                "Pullups", false, s(
                "Suspends-toi à la barre, mains en pronation un peu plus larges que les épaules.",
                "Tire en ramenant les coudes vers les hanches jusqu'à passer le menton au-dessus de la barre.",
                "Redescends lentement jusqu'à tendre complètement les bras.")));
        l.add(new Exercise(id++, "Rowing barre", "Dos", "Dorsaux, trapèzes, rhomboïdes", "Barre", INT,
                "Bent_Over_Barbell_Row", false, s(
                "Penche le buste à environ 45°, dos plat, genoux légèrement fléchis.",
                "Tire la barre vers le nombril en serrant les omoplates.",
                "Redescends la barre bras tendus sous contrôle.")));
        l.add(new Exercise(id++, "Tirage vertical", "Dos", "Grand dorsal", "Poulie haute", BEG,
                "Wide-Grip_Lat_Pulldown", false, s(
                "Assieds-toi, cuisses calées sous les boudins, prise large sur la barre.",
                "Tire la barre vers le haut de la poitrine en gardant le buste droit.",
                "Laisse remonter la barre lentement jusqu'à tendre les bras.")));
        l.add(new Exercise(id++, "Soulevé de terre", "Dos", "Chaîne postérieure, lombaires, fessiers", "Barre", ADV,
                "Barbell_Deadlift", false, s(
                "Pieds largeur de hanches, barre au-dessus du milieu des pieds.",
                "Saisis la barre, dos neutre, épaules légèrement en avant de la barre.",
                "Pousse dans le sol et tends hanches et genoux ensemble, barre collée aux jambes.",
                "Redescends en reculant les hanches, dos toujours neutre.")));

        // Jambes
        l.add(new Exercise(id++, "Squat", "Jambes", "Quadriceps, fessiers, ischios", "Barre, rack", INT,
                "Barbell_Full_Squat", false, s(
                "Place la barre sur les trapèzes, pieds largeur d'épaules, pointes légèrement ouvertes.",
                "Descends en poussant les hanches en arrière, genoux dans l'axe des pieds.",
                "Va jusqu'à ce que les hanches passent sous les genoux, dos neutre.",
                "Remonte en poussant dans les talons jusqu'à la position debout.")));
        l.add(new Exercise(id++, "Fentes marchées", "Jambes", "Quadriceps, fessiers", "Haltères ou barre", BEG,
                "Barbell_Walking_Lunge", false, s(
                "Debout, buste droit, charge en main ou sur les épaules.",
                "Fais un grand pas en avant et descends jusqu'à ce que le genou arrière frôle le sol.",
                "Pousse sur la jambe avant pour enchaîner avec l'autre jambe.")));
        l.add(new Exercise(id++, "Presse à cuisses", "Jambes", "Quadriceps, fessiers", "Machine", BEG,
                "Leg_Press", false, s(
                "Installe-toi dos bien calé, pieds largeur d'épaules sur la plateforme.",
                "Déverrouille et descends jusqu'à environ 90° aux genoux.",
                "Pousse la plateforme sans verrouiller complètement les genoux.")));
        l.add(new Exercise(id++, "Soulevé de terre roumain", "Jambes", "Ischio-jambiers, fessiers", "Barre", INT,
                "Romanian_Deadlift", false, s(
                "Debout, barre en main, genoux très légèrement fléchis.",
                "Recule les hanches et descends la barre le long des cuisses, dos plat.",
                "Arrête-toi quand tu sens l'étirement des ischios, puis remonte en poussant les hanches.")));
        l.add(new Exercise(id++, "Hip thrust", "Jambes", "Fessiers", "Barre, banc", INT,
                "Barbell_Hip_Thrust", false, s(
                "Appuie le haut du dos sur le banc, barre posée sur les hanches.",
                "Monte le bassin jusqu'à aligner épaules, hanches et genoux.",
                "Serre les fessiers en haut, puis redescends sous contrôle.")));
        l.add(new Exercise(id++, "Mollets debout", "Jambes", "Mollets", "Machine ou haltères", BEG,
                "Standing_Calf_Raises", false, s(
                "Place l'avant des pieds sur une marche, talons dans le vide.",
                "Monte sur la pointe des pieds le plus haut possible et marque une pause.",
                "Redescends lentement sous le niveau de la marche.")));

        // Épaules
        l.add(new Exercise(id++, "Développé militaire", "Épaules", "Deltoïdes, triceps", "Barre", INT,
                "Standing_Military_Press", false, s(
                "Debout, gainé, barre posée en haut de la poitrine.",
                "Pousse la barre au-dessus de la tête en passant la tête légèrement en arrière.",
                "Tends les bras en haut puis redescends la barre sous contrôle.")));
        l.add(new Exercise(id++, "Élévations latérales", "Épaules", "Deltoïdes moyens", "Haltères", BEG,
                "Side_Lateral_Raise", false, s(
                "Debout, un haltère dans chaque main, bras légèrement fléchis.",
                "Monte les haltères sur les côtés jusqu'à l'horizontale.",
                "Redescends lentement sans balancer le buste.")));
        l.add(new Exercise(id++, "Face pull", "Épaules", "Deltoïdes postérieurs, coiffe des rotateurs", "Poulie, corde", BEG,
                "Face_Pull", false, s(
                "Règle la poulie à hauteur du visage et saisis la corde.",
                "Tire la corde vers le visage en écartant les mains, coudes hauts.",
                "Reviens bras tendus sous contrôle.")));

        // Bras
        l.add(new Exercise(id++, "Curl biceps", "Bras", "Biceps", "Haltères", BEG,
                "Dumbbell_Bicep_Curl", false, s(
                "Debout, haltères en main, coudes collés au corps.",
                "Monte les haltères en tournant les paumes vers le haut.",
                "Redescends lentement sans bouger les coudes.")));
        l.add(new Exercise(id++, "Extension triceps poulie", "Bras", "Triceps", "Poulie haute", BEG,
                "Triceps_Pushdown", false, s(
                "Face à la poulie, saisis la barre, coudes collés au corps.",
                "Tends les bras vers le bas jusqu'à l'extension complète.",
                "Remonte la barre sous contrôle sans décoller les coudes.")));
        l.add(new Exercise(id++, "Curl marteau", "Bras", "Biceps, brachial", "Haltères", BEG,
                "Hammer_Curls", false, s(
                "Debout, haltères en main, paumes face à face.",
                "Monte les haltères en gardant la prise neutre.",
                "Redescends lentement sans balancer le buste.")));

        // Abdos
        l.add(new Exercise(id++, "Gainage", "Abdos", "Sangle abdominale", "Poids du corps", BEG,
                "Plank", false, s(
                "Place-toi sur les avant-bras, coudes sous les épaules.",
                "Aligne épaules, hanches et chevilles, abdos et fessiers contractés.",
                "Tiens la position en respirant calmement, sans creuser le dos.")));
        l.add(new Exercise(id++, "Relevés de jambes suspendu", "Abdos", "Abdominaux inférieurs", "Barre fixe", INT,
                "Hanging_Leg_Raise", false, s(
                "Suspends-toi à la barre, bras tendus, corps immobile.",
                "Monte les jambes tendues ou fléchies jusqu'à l'horizontale.",
                "Redescends lentement sans prendre d'élan.")));
        l.add(new Exercise(id++, "Ab wheel", "Abdos", "Sangle abdominale", "Roue abdominale", ADV,
                "Ab_Roller", false, s(
                "À genoux, mains sur la roue sous les épaules.",
                "Roule vers l'avant en gardant le dos neutre, aussi loin que possible.",
                "Reviens en contractant les abdominaux.")));

        // Cardio
        l.add(new Exercise(id++, "Course à pied", "Cardio", "Système cardiovasculaire, jambes", "Aucun", BEG,
                "Running_Treadmill", true, s(
                "Échauffe-toi 10 minutes à allure facile.",
                "Garde le buste droit, foulée courte, pose du pied sous le corps.",
                "Renseigne la distance et la durée pour obtenir l'allure.")));
        l.add(new Exercise(id++, "Vélo", "Cardio", "Système cardiovasculaire, quadriceps", "Vélo ou home-trainer", BEG,
                "Bicycling", true, s(
                "Règle la selle pour que la jambe soit presque tendue en bas du pédalage.",
                "Garde une cadence régulière, buste relâché.",
                "Renseigne la distance et la durée de la sortie.")));
        l.add(new Exercise(id++, "Rameur", "Cardio", "Corps complet, cardio", "Rameur", BEG,
                "Rowing_Stationary", true, s(
                "Pousse d'abord avec les jambes.",
                "Puis bascule légèrement le buste et tire la poignée vers le bas des côtes.",
                "Reviens dans l'ordre inverse : bras, buste, jambes.")));
        l.add(new Exercise(id++, "Natation", "Cardio", "Corps complet, cardio", "Piscine", INT,
                null, true, s(
                "Échauffe-toi quelques longueurs en nage lente.",
                "Garde le corps allongé et la tête dans l'axe.",
                "Renseigne la distance nagée et la durée.")));
        l.add(new Exercise(id++, "Burpees", "Cardio", "Corps complet", "Poids du corps", INT,
                null, true, s(
                "Debout, descends en squat et pose les mains au sol.",
                "Saute les pieds en arrière en planche et fais une pompe.",
                "Ramène les pieds vers les mains puis saute verticalement, bras en l'air.")));
        l.add(new Exercise(id++, "Wall balls", "Cardio", "Jambes, épaules, cardio", "Medecine ball", INT,
                null, true, s(
                "Face au mur, ballon contre la poitrine.",
                "Descends en squat, hanches sous les genoux.",
                "Remonte en lançant le ballon vers la cible, rattrape-le et enchaîne.")));
        l.add(new Exercise(id++, "Sled push", "Cardio", "Jambes, cardio", "Traîneau", ADV,
                "Sled_Push", true, s(
                "Saisis les poignées, bras tendus, buste incliné vers l'avant.",
                "Pousse le traîneau à petits pas rapides en poussant fort dans le sol.",
                "Garde le dos plat et la tête dans l'axe du corps.")));

        cache = Collections.unmodifiableList(l);
        return cache;
    }

    public static Exercise findByName(String name) {
        if (name == null) return null;
        for (Exercise e : all()) {
            if (e.name.equalsIgnoreCase(name.trim())) return e;
        }
        return null;
    }

    public static Exercise findById(long id) {
        for (Exercise e : all()) {
            if (e.id == id) return e;
        }
        return null;
    }
}
