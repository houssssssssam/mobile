package com.hybridfit.app.utils;

import android.content.Context;
import android.net.Uri;

import com.hybridfit.app.models.Exercise;

import java.util.Locale;

/**
 * Médias intégrés à l'application (fonctionnent hors connexion).
 * Photos : Free Exercise DB (domaine public), position de départ (0) et d'arrivée (1),
 * dans res/drawable-nodpi. Vidéo de démonstration : res/raw.
 * Convention de nommage : ex_&lt;identifiant&gt;_0.jpg, ex_&lt;identifiant&gt;_1.jpg, ex_&lt;identifiant&gt;.mp4
 */
public final class ExerciseMedia {

    private ExerciseMedia() {
    }

    private static String key(Exercise e) {
        String s = e.imageId.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
        s = s.replaceAll("^_+|_+$", "");
        return "ex_" + s;
    }

    /** Photo intégrée (0 = départ, 1 = arrivée), 0 si absente. */
    public static int image(Context context, Exercise e, int frame) {
        if (e == null || !e.hasImages()) return 0;
        return context.getResources().getIdentifier(key(e) + "_" + frame, "drawable", context.getPackageName());
    }

    /** Vidéo intégrée, 0 si absente. */
    public static int video(Context context, Exercise e) {
        if (e == null || !e.hasImages()) return 0;
        return context.getResources().getIdentifier(key(e), "raw", context.getPackageName());
    }

    public static Uri videoUri(Context context, int rawRes) {
        return Uri.parse("android.resource://" + context.getPackageName() + "/" + rawRes);
    }
}
